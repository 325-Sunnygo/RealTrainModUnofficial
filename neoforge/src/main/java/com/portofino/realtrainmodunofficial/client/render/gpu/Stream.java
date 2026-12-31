package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.Arrays;

/** そのフレームだけの頂点 */
final class Stream implements VertexConsumer {
    int[] data = new int[Geometry.VERTEX_INTS * 64];
    int count, instance, vertexBase;
    private int at = -1;

    void clear() {
        count = 0;
        at = -1;
    }

    @Override public VertexConsumer addVertex(float x, float y, float z) {
        at = count++ * Geometry.VERTEX_INTS;
        if (at + Geometry.VERTEX_INTS > data.length) data = Arrays.copyOf(data, data.length * 2);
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
