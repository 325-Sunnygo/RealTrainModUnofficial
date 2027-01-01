package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.nio.IntBuffer;
import java.util.Arrays;

/** 影パック用の追加頂点データ */
final class PackVertices {
    private static final int V = Geometry.VERTEX_INTS, E = Geometry.EXTRA_INTS, ALL = V + E;
    private final int[] source;
    private final int[] triangles;
    private int[] data;
    private int[] table;
    private int count;

    PackVertices(int[] vertices, int[] indices, int indexCount) {
        source = vertices;
        triangles = new int[indexCount];
        data = new int[Math.max(16, indexCount) * ALL];
        table = new int[Integer.highestOneBit(Math.max(16, indexCount)) * 4];
        int[] face = new int[E];
        for (int t = 0; t < indexCount; t += 3) {
            boolean quad = t + 5 < indexCount && indices[t + 3] == indices[t + 2] && indices[t + 5] == indices[t];
            face(source, indices[t], indices[t + 1], indices[t + 2], quad ? indices[t + 4] : -1, face);
            int end = t + (quad ? 6 : 3);
            for (int i = t; i < end; i++) triangles[i] = vertex(indices[i], face);
            if (quad) t += 3;
        }
    }

    int[] vertices() {
        int[] out = new int[count * V];
        for (int i = 0; i < count; i++) System.arraycopy(data, i * ALL, out, i * V, V);
        return out;
    }

    int[] extra() {
        int[] out = new int[count * E];
        for (int i = 0; i < count; i++) System.arraycopy(data, i * ALL + V, out, i * E, E);
        return out;
    }

    int[] triangles() { return triangles; }

    /** 四角形の並びの 1 頂点分: 中央の UV、接線、赤みの位置 */
    static final int STREAM_INTS = E + 1;

    static void quads(int[] vertices, int count, IntBuffer out) {
        int[] face = new int[E];
        for (int i = 0; i + 3 < count; i += 4) {
            face(vertices, i, i + 1, i + 2, i + 3, face);
            for (int corner = i; corner < i + 4; corner++) {
                int overlay = vertices[corner * V + 7];
                out.put(face).put(overlay & 15 | (overlay >> 4 & 15) << 16);
            }
        }
    }

    private static float at(int[] source, int vertex, int field) { return Float.intBitsToFloat(source[vertex * V + field]); }

    private static void face(int[] s, int a, int b, int c, int d, int[] out) {
        float u = at(s, a, 3) + at(s, b, 3) + at(s, c, 3), v = at(s, a, 4) + at(s, b, 4) + at(s, c, 4);
        int corners = 3;
        if (d >= 0) {
            u += at(s, d, 3);
            v += at(s, d, 4);
            corners = 4;
        }
        out[0] = Float.floatToIntBits(u / corners);
        out[1] = Float.floatToIntBits(v / corners);
        out[2] = tangent(s, a, b, c);
    }

    private static int tangent(int[] s, int a, int b, int c) {
        float x1 = at(s, b, 0) - at(s, a, 0), y1 = at(s, b, 1) - at(s, a, 1), z1 = at(s, b, 2) - at(s, a, 2);
        float x2 = at(s, c, 0) - at(s, a, 0), y2 = at(s, c, 1) - at(s, a, 1), z2 = at(s, c, 2) - at(s, a, 2);
        float u1 = at(s, b, 3) - at(s, a, 3), v1 = at(s, b, 4) - at(s, a, 4), u2 = at(s, c, 3) - at(s, a, 3), v2 = at(s, c, 4) - at(s, a, 4);
        float area = u1 * v2 - u2 * v1, f = area == 0 ? 1 : 1 / area;
        float tx = f * (v2 * x1 - v1 * x2), ty = f * (v2 * y1 - v1 * y2), tz = f * (v2 * z1 - v1 * z2);
        float bx = f * (u1 * x2 - u2 * x1), by = f * (u1 * y2 - u2 * y1), bz = f * (u1 * z2 - u2 * z1);
        float length = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (length > 0) {
            tx /= length;
            ty /= length;
            tz /= length;
        }
        int packed = s[a * V + 5];
        float nx = (byte) packed / 127F, ny = (byte) (packed >> 8) / 127F, nz = (byte) (packed >> 16) / 127F;
        float side = bx * (ty * nz - tz * ny) + by * (tz * nx - tx * nz) + bz * (tx * ny - ty * nx);
        return pack(tx) | pack(ty) << 8 | pack(tz) << 16 | (side < 0 ? -127 & 255 : 127) << 24;
    }

    private static int pack(float value) { return Math.round(Math.clamp(value, -1F, 1F) * 127F) & 255; }

    private int vertex(int from, int[] face) {
        int o = count * ALL;
        System.arraycopy(source, from * V, data, o, V);
        System.arraycopy(face, 0, data, o + V, E);
        int hash = from * 0x9E3779B1;
        for (int value : face) hash = (hash ^ value) * 0x9E3779B1 + (hash >>> 15);
        int slot = (hash ^ hash >>> 16) & table.length - 1;
        while (table[slot] != 0) {
            int other = (table[slot] - 1) * ALL;
            if (Arrays.equals(data, other, other + ALL, data, o, o + ALL)) return table[slot] - 1;
            slot = slot + 1 & table.length - 1;
        }
        table[slot] = ++count;
        return count - 1;
    }
}
