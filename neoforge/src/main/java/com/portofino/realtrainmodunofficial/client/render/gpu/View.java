package com.portofino.realtrainmodunofficial.client.render.gpu;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryUtil;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;

/** 1 材質のうち見える三角形 */
final class View {
    final Geometry geometry;
    final int from, to;
    final ResourceLocation texture;
    final AlphaTest test;
    /** 元の順番のまま描く */
    final boolean ordered;
    /** 画像の範囲が決まらない */
    final boolean offset;
    int[] sureStart, sureCount, testedStart, testedCount;
    int version;
    private int start = -1, count;
    AbstractTexture source;
    private boolean requested, stale;
    /** DrawQueue の作業用 */
    Draw draw;
    int drawScope = -1;

    View(Geometry geometry, int from, int to, Surface surface, AlphaTest test) {
        this.geometry = geometry;
        this.from = from;
        this.to = to;
        this.texture = surface.texture();
        this.test = test;
        this.ordered = surface.ordered();
        this.offset = surface.offsetU() != 0 || surface.offsetV() != 0 || surface.blur();
        base();
    }

    /** 全部の三角形 */
    private void base() {
        int pieces = to - from;
        int[] starts = new int[pieces], counts = new int[pieces];
        for (int i = 0; i < pieces; i++) {
            starts[i] = geometry.indexStart + geometry.offsets[from + i] * 3;
            counts[i] = (geometry.offsets[from + i + 1] - geometry.offsets[from + i]) * 3;
        }
        if (test == AlphaTest.NONE && !ordered) {
            sureStart = starts; sureCount = counts; testedStart = testedCount = null;
        } else {
            testedStart = starts; testedCount = counts; sureStart = sureCount = null;
        }
        version++;
    }

    void forgetBuffers() {
        start = -1;
        requested = false;
        source = null;
        base();
    }

    void release(Arena indices) {
        if (start >= 0) indices.release(start, count);
        start = -1;
    }

    void forgetImage(AbstractTexture texture) { stale |= source == texture; }

    /** 描くビューごとに 1 フレーム 1 回 */
    void track(AbstractTexture current, Engine engine) {
        if (source == current && !stale) return;
        stale = false;
        if (source != null) {
            release(engine.indices);
            base();
            requested = false;
        }
        source = current;
        if (requested || offset || !test.classifies() || !geometry.solidColors) return;
        requested = true;
        engine.images.classify(this, current);
    }

    record Result(View view, AbstractTexture source, int[] indices, int[] sureStart, int[] sureCount,
                  int[] testedStart, int[] testedCount) {}

    /** 別スレッドで動く */
    Result classify(AbstractTexture source, AlphaImage image) {
        int first = geometry.offsets[from], total = geometry.offsets[to] - first;
        byte[] kind = new byte[total];
        boolean mixed = false, sure = false;
        for (int t = 0; t < total; t++) {
            int texels = under(image, (first + t) * 3);
            kind[t] = (byte) (test.rejects(texels) ? 0 : test.accepts(texels) ? 2 : 1);
            mixed |= kind[t] == 1;
            sure |= kind[t] == 2;
        }
        if (ordered) {
            for (int t = 0; t < total; t++) if (kind[t] == 2) kind[t] = 1;
        } else if (mixed && sure) {
            keepCoplanarOrder(first, kind);
        }
        int pieces = to - from;
        int kept = 0;
        for (byte k : kind) if (k != 0) kept++;
        int[] indices = new int[kept * 3];
        int[] sureStart = new int[pieces], sureCount = new int[pieces], testedStart = new int[pieces], testedCount = new int[pieces];
        int at = 0;
        for (int pass = 2; pass >= 1; pass--) {
            int[] starts = pass == 2 ? sureStart : testedStart, counts = pass == 2 ? sureCount : testedCount;
            for (int p = 0; p < pieces; p++) {
                starts[p] = at;
                for (int t = geometry.offsets[from + p]; t < geometry.offsets[from + p + 1]; t++) {
                    if (kind[t - first] != pass) continue;
                    System.arraycopy(geometry.triangles, t * 3, indices, at, 3);
                    at += 3;
                }
                counts[p] = at - starts[p];
            }
        }
        return new Result(this, source, indices, sureStart, sureCount, testedStart, testedCount);
    }

    private int under(AlphaImage image, int triangle) {
        float minU = Float.POSITIVE_INFINITY, minV = minU, maxU = Float.NEGATIVE_INFINITY, maxV = maxU;
        for (int i = triangle; i < triangle + 3; i++) {
            int o = geometry.triangles[i] * Geometry.VERTEX_INTS;
            float u = Float.intBitsToFloat(geometry.vertices[o + 3]), v = Float.intBitsToFloat(geometry.vertices[o + 4]);
            minU = Math.min(minU, u); maxU = Math.max(maxU, u);
            minV = Math.min(minV, v); maxV = Math.max(maxV, v);
        }
        return image.under(minU, minV, maxU, maxV);
    }

    void apply(Result result, Arena indices) {
        if (geometry.closed || geometry.vertexStart < 0 || source != result.source) return;
        release(indices);
        count = result.indices.length;
        start = count == 0 ? -1 : indices.allocate(count);
        if (count > 0) {
            var data = MemoryUtil.memAlloc(count * 4);
            try {
                var ints = data.asIntBuffer();
                for (int i = 0; i < count; i++) ints.put(i, result.indices[i] + geometry.vertexStart);
                indices.upload(start, data);
            } finally {
                MemoryUtil.memFree(data);
            }
        }
        for (int i = 0; i < to - from; i++) {
            result.sureStart[i] += start;
            result.testedStart[i] += start;
        }
        sureStart = result.sureStart;
        sureCount = result.sureCount;
        testedStart = result.testedStart;
        testedCount = result.testedCount;
        version++;
    }

    /** 同じ面に重なる物は元の順番を守る */
    private void keepCoplanarOrder(int first, byte[] kind) {
        var planes = new HashMap<Long, int[]>();
        var work = new ArrayDeque<Integer>();
        float[] plane = new float[4];
        for (int t = 0; t < kind.length; t++) {
            if (kind[t] == 0 || !plane(first + t, plane)) continue;
            if (kind[t] == 1) {
                work.add(t);
                continue;
            }
            long key = key(cell(plane[0], 32), cell(plane[1], 32), cell(plane[2], 32), cell(plane[3], 200));
            int[] list = planes.computeIfAbsent(key, k -> new int[8]);
            if (list[0] + 1 == list.length) planes.put(key, list = Arrays.copyOf(list, list.length * 2));
            list[++list[0]] = t;
        }
        float[] a = new float[9], b = new float[9];
        while (!work.isEmpty()) {
            int t = work.poll();
            if (!plane(first + t, plane)) continue;
            corners(first + t, a);
            for (long key : near(plane)) {
                int[] list = planes.get(key);
                if (list == null) continue;
                for (int i = 1; i <= list[0]; i++) {
                    int other = list[i];
                    if (kind[other] != 2) continue;
                    corners(first + other, b);
                    if (!overlap(a, b, plane)) continue;
                    kind[other] = 1;
                    work.add(other);
                }
            }
        }
    }

    private void corners(int triangle, float[] out) {
        for (int i = 0; i < 3; i++) {
            int o = geometry.triangles[triangle * 3 + i] * Geometry.VERTEX_INTS;
            for (int j = 0; j < 3; j++) out[i * 3 + j] = Float.intBitsToFloat(geometry.vertices[o + j]);
        }
    }

    private boolean plane(int triangle, float[] out) {
        float[] c = new float[9];
        corners(triangle, c);
        float ax = c[3] - c[0], ay = c[4] - c[1], az = c[5] - c[2], bx = c[6] - c[0], by = c[7] - c[1], bz = c[8] - c[2];
        float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx;
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        if (!(length > 1e-12F)) return false;
        out[0] = x / length; out[1] = y / length; out[2] = z / length;
        out[3] = out[0] * c[0] + out[1] * c[1] + out[2] * c[2];
        return true;
    }

    /** 平面の入りうるマス */
    private static long[] near(float[] p) {
        long[] keys = new long[32];
        int size = 0;
        for (int sign = -1; sign <= 1; sign += 2) {
            for (int bits = 0; bits < 16; bits++) {
                boolean repeat = false;
                int[] cells = new int[4];
                for (int i = 0; i < 4; i++) {
                    float scale = i == 3 ? 200 : 32, slack = i == 3 ? .001F : .002F, value = p[i] * sign;
                    int low = cell(value - slack, scale), high = cell(value + slack, scale);
                    boolean upper = (bits >> i & 1) == 1;
                    repeat |= upper && low == high;
                    cells[i] = upper ? high : low;
                }
                if (!repeat) keys[size++] = key(cells[0], cells[1], cells[2], cells[3]);
            }
        }
        return Arrays.copyOf(keys, size);
    }

    private static int cell(float value, float scale) { return (int) Math.floor(value * scale); }
    private static long key(int x, int y, int z, int d) {
        return (x & 127L) | (y & 127L) << 7 | (z & 127L) << 14 | (long) d << 21;
    }

    static boolean overlap(float[] a, float[] b, float[] normal) {
        float nx = Math.abs(normal[0]), ny = Math.abs(normal[1]), nz = Math.abs(normal[2]);
        int main = nx >= ny && nx >= nz ? 0 : ny >= nz ? 1 : 2;
        int u = (main + 1) % 3, v = (main + 2) % 3;
        return !separated(a, b, u, v) && !separated(b, a, u, v);
    }

    private static boolean separated(float[] a, float[] b, int u, int v) {
        for (int i = 0; i < 3; i++) {
            int j = (i + 1) % 3;
            float ex = a[j * 3 + u] - a[i * 3 + u], ey = a[j * 3 + v] - a[i * 3 + v];
            float length = (float) Math.sqrt(ex * ex + ey * ey);
            if (length < 1e-9F) continue;
            float x = -ey / length, y = ex / length;
            float minA = Float.POSITIVE_INFINITY, maxA = Float.NEGATIVE_INFINITY, minB = minA, maxB = maxA;
            for (int k = 0; k < 9; k += 3) {
                float pa = a[k + u] * x + a[k + v] * y, pb = b[k + u] * x + b[k + v] * y;
                minA = Math.min(minA, pa); maxA = Math.max(maxA, pa);
                minB = Math.min(minB, pb); maxB = Math.max(maxB, pb);
            }
            if (Math.min(maxA, maxB) - Math.max(minA, minB) <= 1e-4F) return true;
        }
        return false;
    }
}
