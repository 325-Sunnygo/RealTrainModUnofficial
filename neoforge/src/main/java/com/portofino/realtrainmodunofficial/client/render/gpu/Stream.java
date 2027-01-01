package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

import java.util.Arrays;

/** その場で書く頂点。1 フレームだけ */
public final class Stream implements VertexConsumer {
    private static final int V = Geometry.VERTEX_INTS;
    int[] data = new int[V * 64];
    int count, vertexBase;
    private int at = -1;
    private boolean sorted;

    void begin(boolean sorted) {
        this.sorted = sorted;
        count = 0;
        at = -1;
    }

    /** 四角を奥から順に (Minecraft と同じ並べ方) */
    void sort() {
        int quads = count / 4, step = V * 4;
        if (!sorted || quads < 2) return;
        var centers = new Vector3f[quads];
        for (int i = 0; i < quads; i++) {
            int a = i * step, b = a + V * 2;
            centers[i] = new Vector3f(middle(a, b), middle(a + 1, b + 1), middle(a + 2, b + 2));
        }
        int[] order = RenderSystem.getVertexSorting().sort(centers), out = new int[data.length];
        for (int i = 0; i < quads; i++) System.arraycopy(data, order[i] * step, out, i * step, step);
        data = out;
    }

    private float middle(int a, int b) { return (Float.intBitsToFloat(data[a]) + Float.intBitsToFloat(data[b])) / 2F; }

    public int size() { return count; }

    /** 書いた頂点の写し */
    public int[] copy(int from, int to) { return Arrays.copyOfRange(data, from * V, to * V); }

    /** 写しをずらして足す */
    public void append(int[] vertices, float x, float y, float z) {
        int o = count * V;
        room(o + vertices.length);
        System.arraycopy(vertices, 0, data, o, vertices.length);
        for (int i = o; i < o + vertices.length; i += V) {
            data[i] = Float.floatToRawIntBits(Float.intBitsToFloat(data[i]) + x);
            data[i + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(data[i + 1]) + y);
            data[i + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(data[i + 2]) + z);
        }
        count += vertices.length / V;
    }

    Box box(int from, int to) {
        float minX = Float.POSITIVE_INFINITY, minY = minX, minZ = minX, maxX = Float.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
        for (int i = from * V; i < to * V; i += V) {
            float x = Float.intBitsToFloat(data[i]), y = Float.intBitsToFloat(data[i + 1]), z = Float.intBitsToFloat(data[i + 2]);
            minX = Math.min(minX, x); minY = Math.min(minY, y); minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x); maxY = Math.max(maxY, y); maxZ = Math.max(maxZ, z);
        }
        return Box.between(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private void room(int ints) {
        if (ints > data.length) data = Arrays.copyOf(data, Math.max(ints, data.length * 2));
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        at = count++ * V;
        room(at + V);
        data[at] = Float.floatToRawIntBits(x);
        data[at + 1] = Float.floatToRawIntBits(y);
        data[at + 2] = Float.floatToRawIntBits(z);
        data[at + 3] = data[at + 4] = 0;
        data[at + 5] = 127 << 8;
        data[at + 6] = -1;
        data[at + 7] = 10 << 4 | 240 << 16 | 240 << 24;
        return this;
    }

    @Override public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        data[at + 6] = red & 255 | (green & 255) << 8 | (blue & 255) << 16 | alpha << 24;
        return this;
    }

    @Override public VertexConsumer setUv(float u, float v) {
        data[at + 3] = Float.floatToRawIntBits(u);
        data[at + 4] = Float.floatToRawIntBits(v);
        return this;
    }

    @Override public VertexConsumer setUv1(int u, int v) {
        data[at + 7] = data[at + 7] & 0xFFFF0000 | u & 15 | (v & 15) << 4;
        return this;
    }

    @Override public VertexConsumer setUv2(int u, int v) {
        data[at + 7] = data[at + 7] & 0xFFFF | (u & 255) << 16 | v << 24;
        return this;
    }

    @Override public VertexConsumer setNormal(float x, float y, float z) {
        data[at + 5] = pack(x) | pack(y) << 8 | pack(z) << 16;
        return this;
    }

    private static int pack(float value) { return (int) (Math.clamp(value, -1F, 1F) * 127F) & 255; }
}
