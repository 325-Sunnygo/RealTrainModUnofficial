package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.util.ArrayList;
import java.util.Arrays;

/** 1 モデルの三角形。動かせる単位がピース */
public final class Geometry {
    static final int VERTEX_INTS = 8, VERTEX_BYTES = VERTEX_INTS * 4;
    static final int EXTRA_INTS = 3, EXTRA_BYTES = EXTRA_INTS * 4;
    private static int ids;
    final int id = ++ids;
    final int[] vertices;
    final int[] triangles;
    /** 影パック用: 面の中央の UV と接線 */
    final int[] extra;
    /** 各ピースの最初の三角形と終わり */
    final int[] offsets;
    final int firstPiece;
    /** 頂点の α が全部 255 */
    final boolean solidColors;
    private final Vector4f[] bounds;
    private final Box[] boxes;
    private final ArrayList<View> views = new ArrayList<>(4);
    /** 両面を描く時と片面の時 */
    private final Clusters[] clusters = new Clusters[2];
    int vertexStart = -1, indexStart;
    int epoch;
    boolean closed;
    /** 全ピース */
    final Pieces pieces;

    private Geometry(Builder source, int firstPiece) {
        if (source.shaderPack) {
            var faces = new PackVertices(source.vertices, source.indices, source.indexCount);
            vertices = faces.vertices();
            triangles = faces.triangles();
            extra = faces.extra();
        } else {
            vertices = Arrays.copyOf(source.vertices, source.count * VERTEX_INTS);
            triangles = Arrays.copyOf(source.indices, source.indexCount);
            extra = null;
        }
        offsets = Arrays.copyOf(source.offsets, source.pieces + 1);
        offsets[source.pieces] = source.indexCount / 3;
        this.firstPiece = firstPiece;
        boolean solid = true;
        for (int i = 6; i < vertices.length; i += VERTEX_INTS) solid &= vertices[i] >>> 24 == 255;
        solidColors = solid;
        bounds = new Vector4f[source.pieces];
        boxes = new Box[source.pieces];
        for (int i = 0; i < bounds.length; i++) {
            boxes[i] = box(offsets[i] * 3, offsets[i + 1] * 3);
            bounds[i] = sphere(boxes[i], offsets[i] * 3, offsets[i + 1] * 3);
        }
        int[] all = new int[bounds.length];
        for (int i = 0; i < all.length; i++) all[i] = i;
        pieces = new Pieces(this, 0, all.length, all);
        if (firstPiece != 0)
            for (int i = 7; i < vertices.length; i += VERTEX_INTS) vertices[i] += firstPiece;
    }

    public int pieces() { return offsets.length - 1; }
    public Pieces whole() { return pieces; }

    /** 今の頂点形式で作り直す */
    public Geometry converted() { return copy().build(); }

    /** 同じ形を作る元 */
    public Builder copy() {
        var out = new Builder(vertices.length / VERTEX_INTS);
        for (int piece = 0; piece < pieces(); piece++) {
            out.piece();
            for (int i = offsets[piece] * 3; i < offsets[piece + 1] * 3; i += 3) {
                out.triangle(out.copy(vertices, triangles[i]), out.copy(vertices, triangles[i + 1]), out.copy(vertices, triangles[i + 2]));
            }
        }
        return out;
    }

    public boolean empty() { return triangles.length == 0; }
    public boolean closed() { return closed; }
    /** 今の頂点形式で作ったか */
    public boolean current() { return !closed && (extra != null) == Engine.get().shaderPack; }

    private Box box(int from, int to) {
        if (from == to) return Box.EMPTY;
        float minX = Float.POSITIVE_INFINITY, minY = minX, minZ = minX, maxX = Float.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
        for (int i = from; i < to; i++) {
            int v = triangles[i] * VERTEX_INTS;
            float x = Float.intBitsToFloat(vertices[v]), y = Float.intBitsToFloat(vertices[v + 1]), z = Float.intBitsToFloat(vertices[v + 2]);
            minX = Math.min(minX, x); minY = Math.min(minY, y); minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x); maxY = Math.max(maxY, y); maxZ = Math.max(maxZ, z);
        }
        return Box.between(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private Vector4f sphere(Box box, int from, int to) {
        if (from == to) return new Vector4f(0, 0, 0, 0);
        float cx = box.x(), cy = box.y(), cz = box.z(), radius = 0;
        for (int i = from; i < to; i++) {
            int v = triangles[i] * VERTEX_INTS;
            float x = Float.intBitsToFloat(vertices[v]) - cx, y = Float.intBitsToFloat(vertices[v + 1]) - cy,
                z = Float.intBitsToFloat(vertices[v + 2]) - cz;
            radius = Math.max(radius, x * x + y * y + z * z);
        }
        return new Vector4f(cx, cy, cz, (float) Math.sqrt(radius) + .01F);
    }

    /** 分ける価値のある大きさか */
    boolean large() { return triangles.length / 3 >= Clusters.WORTH; }

    /** 別スレッドから呼ぶ。小さければ null */
    synchronized Clusters clusters(boolean faced) {
        int kind = faced ? 1 : 0;
        if (clusters[kind] == null && large()) clusters[kind] = new Clusters(this, faced);
        return clusters[kind];
    }

    /** 1 材質を 1 つのアルファテストで見た物 */
    View view(int from, int to, Surface surface) {
        AlphaTest test = surface.test();
        for (View view : views)
            if (view.from == from && view.to == to && view.test == test && view.ordered == surface.ordered()
                    && view.faced == (surface.cullFace() != Surface.NO_CULL)
                    && view.offset == (surface.offsetU() != 0 || surface.offsetV() != 0 || surface.blur())
                    && java.util.Objects.equals(view.texture, surface.texture())) return view;
        View view = new View(this, from, to, surface, test);
        views.add(view);
        return view;
    }

    void upload(Arena vertexArena, Arena extraArena, Arena indexArena, int epoch) {
        if (vertexStart >= 0 && this.epoch == epoch) return;
        this.epoch = epoch;
        int count = vertices.length / VERTEX_INTS;
        vertexStart = vertexArena.allocate(count);
        indexStart = indexArena.allocate(triangles.length);
        var data = MemoryUtil.memAlloc(Math.max(vertices.length, triangles.length) * 4);
        try {
            data.asIntBuffer().put(vertices);
            vertexArena.upload(vertexStart, data.limit(vertices.length * 4));
            data.clear();
            if (extraArena != null && extra != null) {
                extraArena.reserve(vertexStart + count);
                data.asIntBuffer().put(extra);
                extraArena.upload(vertexStart, data.limit(extra.length * 4));
                data.clear();
            }
            var ints = data.asIntBuffer();
            for (int i = 0; i < triangles.length; i++) ints.put(i, triangles[i] + vertexStart);
            indexArena.upload(indexStart, data.limit(triangles.length * 4));
        } finally {
            MemoryUtil.memFree(data);
        }
        for (View view : views) view.forgetBuffers();
    }

    void forgetImage(net.minecraft.client.renderer.texture.AbstractTexture texture) {
        for (View view : views) view.forgetImage(texture);
    }

    void close(Arena vertexArena, Arena indexArena, int epoch) {
        if (closed) return;
        closed = true;
        if (vertexStart >= 0 && this.epoch == epoch) {
            vertexArena.release(vertexStart, vertices.length / VERTEX_INTS);
            indexArena.release(indexStart, triangles.length);
            for (View view : views) view.release(indexArena);
        }
        vertexStart = -1;
    }

    /** いつも一緒に描くピース。from から to が材質の範囲 */
    public Pieces pieces(int from, int to, int... ids) { return new Pieces(this, from, to, ids); }

    /** a を b も包む球にする */
    static Vector4f join(Vector4f a, Vector4f b) {
        float x = b.x - a.x, y = b.y - a.y, z = b.z - a.z;
        float distance = (float) Math.sqrt(x * x + y * y + z * z);
        if (distance + b.w <= a.w) return a;
        if (distance + a.w <= b.w) return a.set(b);
        float radius = (distance + a.w + b.w) * .5F, step = (radius - a.w) / distance;
        return a.set(a.x + x * step, a.y + y * step, a.z + z * step, radius + .001F);
    }

    /** ピースの組の、ある設定でのインデックス範囲 (最初と数) */
    static final class Ranges {
        final Surface surface;
        final View view;
        private int version = -1;
        int[] sure, tested, everything;
        /** 塊の番号。分けていなければ null */
        int[] clusters;

        private Ranges(Surface surface, View view) {
            this.surface = surface;
            this.view = view;
        }
    }

    public static final class Pieces {
        private static final int MAX_RANGES = 8;
        public final Geometry geometry;
        final int[] ids;
        /** 材質の範囲 */
        final int from, to;
        final Vector4f bounds;
        final Box box;
        private final ArrayList<Ranges> ranges = new ArrayList<>(2);
        /** DrawQueue の作業用: phase の間に溜めた物 */
        Batch batch;
        int phase;

        private Pieces(Geometry geometry, int from, int to, int[] ids) {
            this.geometry = geometry;
            this.from = from;
            this.to = to;
            this.ids = ids;
            Vector4f sphere = null;
            Box box = Box.EMPTY;
            for (int id : ids) {
                sphere = sphere == null ? new Vector4f(geometry.bounds[id]) : join(sphere, geometry.bounds[id]);
                box = box.join(geometry.boxes[id]);
            }
            this.box = box;
            bounds = sphere == null ? new Vector4f() : sphere;
        }

        boolean empty() { return ids.length == 0 || geometry.empty(); }

        /** エンジンを使わない時。三角形は角を重ねた四角形で書く */
        public void emit(PoseStack.Pose pose, VertexConsumer out, float red, float green, float blue, float alpha, int light, int overlay) {
            emit(pose, out, red, green, blue, alpha, light, overlay, 4);
        }

        /** corners: 書く先が三角形なら 3 */
        public void emit(PoseStack.Pose pose, VertexConsumer out, float red, float green, float blue, float alpha, int light, int overlay,
                         int corners) {
            for (int id : ids) {
                for (int i = geometry.offsets[id] * 3; i < geometry.offsets[id + 1] * 3; i += 3) {
                    for (int corner = 0; corner < corners; corner++) {
                        int[] v = geometry.vertices;
                        int o = geometry.triangles[i + Math.min(corner, 2)] * VERTEX_INTS, color = v[o + 6], normal = v[o + 5];
                        int own = v[o + 7] >>> 16 & 255 | (v[o + 7] >>> 24) << 16;
                        out.addVertex(pose, Float.intBitsToFloat(v[o]), Float.intBitsToFloat(v[o + 1]), Float.intBitsToFloat(v[o + 2]))
                            .setColor((int) ((color & 255) * red), (int) ((color >>> 8 & 255) * green),
                                (int) ((color >>> 16 & 255) * blue), (int) ((color >>> 24) * alpha))
                            .setUv(Float.intBitsToFloat(v[o + 3]), Float.intBitsToFloat(v[o + 4]))
                            .setOverlay(overlay).setLight(own == 0 ? light : own)
                            .setNormal(pose, (byte) normal / 127F, (byte) (normal >> 8) / 127F, (byte) (normal >> 16) / 127F);
                    }
                }
            }
        }

        /** この材質での範囲 */
        Ranges ranges(Surface surface) {
            Ranges found = null;
            for (Ranges known : ranges) if (known.surface == surface) found = known;
            if (found == null) {
                // 画像をずらす物は設定が増え続ける
                if (ranges.size() == MAX_RANGES) ranges.clear();
                ranges.add(found = new Ranges(surface, geometry.view(from, to, surface)));
            }
            View view = found.view;
            if (found.version != view.version) {
                found.version = view.version;
                found.clusters = view.clusters == null ? null : clusters(view.clusters);
                int[] units = found.clusters == null ? ids : found.clusters;
                found.sure = merge(units, view.first, view.sureStart, view.sureCount);
                found.tested = merge(units, view.first, view.testedStart, view.testedCount);
                int[] start = new int[ids.length], count = new int[ids.length];
                for (int i = 0; i < ids.length; i++) {
                    start[i] = geometry.indexStart + geometry.offsets[ids[i]] * 3;
                    count[i] = (geometry.offsets[ids[i] + 1] - geometry.offsets[ids[i]]) * 3;
                }
                found.everything = collect(start, count, start.length);
            }
            return found;
        }

        private int[] clusters(Clusters all) {
            int size = 0;
            for (int id : ids) size += all.pieces[id + 1] - all.pieces[id];
            int[] out = new int[size];
            int at = 0;
            for (int id : ids) for (int c = all.pieces[id]; c < all.pieces[id + 1]; c++) out[at++] = c;
            return out;
        }

        private static int[] merge(int[] units, int first, int[] starts, int[] counts) {
            if (starts == null) return EMPTY;
            int[] start = new int[units.length], count = new int[units.length];
            for (int i = 0; i < units.length; i++) {
                start[i] = starts[units[i] - first];
                count[i] = counts[units[i] - first];
            }
            return collect(start, count, start.length);
        }

        private static int[] collect(int[] start, int[] count, int n) {
            int[] out = new int[n * 2];
            int size = 0;
            for (int i = 0; i < n; i++) {
                if (count[i] == 0) continue;
                if (size > 0 && out[size - 2] + out[size - 1] == start[i]) {
                    out[size - 1] += count[i];
                } else {
                    out[size++] = start[i];
                    out[size++] = count[i];
                }
            }
            return size == 0 ? EMPTY : Arrays.copyOf(out, size);
        }
    }

    static final int[] EMPTY = new int[0];

    /** 同じ頂点をまとめながら集める */
    public static final class Builder {
        private int[] vertices, indices, table;
        private int[] offsets = new int[16];
        private int count, indexCount, pieces;
        private final boolean shaderPack;

        public Builder() { this(256); }
        /** expected: 頂点のおよその数 */
        public Builder(int expected) { this(expected, Engine.get().shaderPack); }
        Builder(int expected, boolean shaderPack) {
            this.shaderPack = shaderPack;
            vertices = new int[VERTEX_INTS * Math.max(16, expected)];
            indices = new int[Math.max(48, expected * 3 / 2)];
            table = new int[Integer.highestOneBit(Math.max(16, expected)) * 4];
        }

        public void piece() {
            if (pieces + 1 >= offsets.length) offsets = Arrays.copyOf(offsets, offsets.length * 2);
            offsets[pieces++] = indexCount / 3;
        }

        private int next() {
            if ((count + 1) * VERTEX_INTS > vertices.length) vertices = Arrays.copyOf(vertices, vertices.length * 2);
            if (count * 2 >= table.length) grow();
            return count * VERTEX_INTS;
        }

        private int copy(int[] from, int index) {
            int o = next();
            System.arraycopy(from, index * VERTEX_INTS, vertices, o, VERTEX_INTS);
            vertices[o + 7] = vertices[o + 7] & 0xFFFF0000 | pieces - 1;
            return shared(o);
        }

        public int vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, int argb, int light) {
            int o = next();
            vertices[o] = Float.floatToIntBits(x + 0F);
            vertices[o + 1] = Float.floatToIntBits(y + 0F);
            vertices[o + 2] = Float.floatToIntBits(z + 0F);
            vertices[o + 3] = Float.floatToIntBits(u + 0F);
            vertices[o + 4] = Float.floatToIntBits(v + 0F);
            vertices[o + 5] = normal(nx) | normal(ny) << 8 | normal(nz) << 16;
            vertices[o + 6] = argb & 0xFF00FF00 | argb >>> 16 & 255 | (argb & 255) << 16;
            vertices[o + 7] = pieces - 1 | (light & 255) << 16 | (light >>> 16 & 255) << 24;
            return shared(o);
        }

        /** 同じ頂点があればそれを使う */
        private int shared(int o) {
            int slot = hash(o) & table.length - 1;
            while (table[slot] != 0) {
                int other = (table[slot] - 1) * VERTEX_INTS;
                if (Arrays.equals(vertices, other, other + VERTEX_INTS, vertices, o, o + VERTEX_INTS)) return table[slot] - 1;
                slot = slot + 1 & table.length - 1;
            }
            table[slot] = ++count;
            return count - 1;
        }

        private static int normal(float value) {
            return Math.round(Math.clamp(value, -1F, 1F) * 127F) & 255;
        }

        private int hash(int offset) {
            int hash = 0;
            for (int i = offset; i < offset + VERTEX_INTS; i++) hash = (hash ^ vertices[i]) * 0x9E3779B1 + (hash >>> 15);
            return hash ^ hash >>> 16;
        }

        private void grow() {
            table = new int[table.length * 2];
            for (int i = 0; i < count; i++) {
                int slot = hash(i * VERTEX_INTS) & table.length - 1;
                while (table[slot] != 0) slot = slot + 1 & table.length - 1;
                table[slot] = i + 1;
            }
        }

        public void triangle(int a, int b, int c) {
            if (indexCount + 3 > indices.length) indices = Arrays.copyOf(indices, indices.length * 2);
            indices[indexCount++] = a;
            indices[indexCount++] = b;
            indices[indexCount++] = c;
        }

        public Geometry build() { return new Geometry(this, 0); }
        Geometry build(int firstPiece) { return new Geometry(this, firstPiece); }
    }
}
