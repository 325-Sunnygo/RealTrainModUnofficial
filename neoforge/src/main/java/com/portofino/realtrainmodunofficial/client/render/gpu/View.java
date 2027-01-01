package com.portofino.realtrainmodunofficial.client.render.gpu;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryUtil;

/** 1 材質のうち見える三角形。範囲はピースごと、塊に分けた後は塊ごと */
final class View {
    final Geometry geometry;
    final int from, to;
    final ResourceLocation texture;
    final AlphaTest test;
    /** 元の順番のまま描く */
    final boolean ordered;
    /** 画像の範囲が決まらない */
    final boolean offset;
    /** 片面だけ描く */
    final boolean faced;
    int[] sureStart, sureCount, testedStart, testedCount;
    int version;
    /** 分けていなければ null */
    Clusters clusters;
    /** 範囲の最初のピースか塊 */
    int first;
    private int start = -1, count;
    AbstractTexture source;
    private boolean requested, stale;

    View(Geometry geometry, int from, int to, Surface surface, AlphaTest test) {
        this.geometry = geometry;
        this.from = from;
        this.to = to;
        this.texture = surface.texture();
        this.test = test;
        this.ordered = surface.ordered();
        this.offset = surface.offsetU() != 0 || surface.offsetV() != 0 || surface.blur();
        this.faced = surface.cullFace() != Surface.NO_CULL;
        base();
    }

    /** 全部の三角形 */
    private void base() {
        int pieces = to - from;
        clusters = null;
        first = from;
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
        if (requested) return;
        requested = true;
        if (!offset && test.classifies() && geometry.solidColors) engine.images.classify(this, current);
        else if (!ordered && geometry.large()) engine.images.arrange(this, current);
    }

    record Result(View view, AbstractTexture source, Clusters clusters, int[] indices, int[] sureStart, int[] sureCount,
                  int[] testedStart, int[] testedCount) {}

    /** 別スレッドで動く。image が null なら並べ替えるだけ */
    Result classify(AbstractTexture source, AlphaImage image) {
        int first = geometry.offsets[from], total = geometry.offsets[to] - first;
        byte[] kind = new byte[total];
        boolean mixed = false, sure = false;
        for (int t = 0; t < total; t++) {
            int texels = image == null ? 0 : under(image, (first + t) * 3);
            kind[t] = (byte) (image == null ? test == AlphaTest.NONE ? 2 : 1 : test.rejects(texels) ? 0 : test.accepts(texels) ? 2 : 1);
            mixed |= kind[t] == 1;
            sure |= kind[t] == 2;
        }
        if (ordered) {
            for (int t = 0; t < total; t++) if (kind[t] == 2) kind[t] = 1;
        } else if (mixed && sure) {
            keepOrder(first, kind);
        }
        Clusters clusters = ordered ? null : geometry.clusters(faced);
        int[] offsets = clusters == null ? geometry.offsets : clusters.offsets;
        int base = clusters == null ? from : clusters.pieces[from];
        int units = clusters == null ? to - from : clusters.pieces[to] - base;
        int kept = 0;
        for (byte k : kind) if (k != 0) kept++;
        int[] indices = new int[kept * 3];
        int[] sureStart = new int[units], sureCount = new int[units], testedStart = new int[units], testedCount = new int[units];
        int at = 0;
        for (int pass = 2; pass >= 1; pass--) {
            int[] starts = pass == 2 ? sureStart : testedStart, counts = pass == 2 ? sureCount : testedCount;
            for (int p = 0; p < units; p++) {
                starts[p] = at;
                for (int i = offsets[base + p]; i < offsets[base + p + 1]; i++) {
                    int t = clusters == null ? i : clusters.order[i];
                    if (kind[t - first] != pass) continue;
                    System.arraycopy(geometry.triangles, t * 3, indices, at, 3);
                    at += 3;
                }
                counts[p] = at - starts[p];
            }
        }
        return new Result(this, source, clusters, indices, sureStart, sureCount, testedStart, testedCount);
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
        for (int i = 0; i < result.sureStart.length; i++) {
            result.sureStart[i] += start;
            result.testedStart[i] += start;
        }
        sureStart = result.sureStart;
        sureCount = result.sureCount;
        testedStart = result.testedStart;
        testedCount = result.testedCount;
        clusters = result.clusters;
        first = clusters == null ? from : clusters.pieces[from];
        version++;
    }

    /** 確かめる物に重なる面は、確かめる側に移して元の順番を守る */
    private void keepOrder(int first, byte[] kind) {
        var overlaps = new Overlaps(geometry, first, first + kind.length, !faced);
        var work = new IntArrayFIFOQueue();
        for (int t = 0; t < kind.length; t++) {
            if (kind[t] == 2) overlaps.add(first + t);
            else if (kind[t] == 1) work.enqueue(first + t);
        }
        while (!work.isEmpty()) {
            overlaps.find(work.dequeueInt(), other -> kind[other - first] == 2, other -> {
                kind[other - first] = 1;
                work.enqueue(other);
            });
        }
    }
}
