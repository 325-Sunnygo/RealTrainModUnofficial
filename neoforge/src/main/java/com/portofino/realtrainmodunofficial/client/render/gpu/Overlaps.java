package com.portofino.realtrainmodunofficial.client.render.gpu;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

/** ほぼ同じ面に重なる三角形を探す。遠くでは同じ深さになるので、描く順番を変えると見た目が変わる */
final class Overlaps {
    /** 重なりとみなす隙間 */
    private static final float GAP = .03F;
    /** 同じ向きとみなす近さ */
    private static final float ALIKE = .966F;
    private static final float CELL = .25F;
    private static final int CELLS = 32;

    private final int from;
    /** 裏向きの面も重なりとみなすか。両面を描く時だけ */
    private final boolean backs;
    private final float[] corners, normals, heights, boxes;
    private final Long2ObjectOpenHashMap<IntArrayList> cells = new Long2ObjectOpenHashMap<>();
    private final int[] seen;
    private final float cell;
    private int round;

    Overlaps(Geometry geometry, int from, int to, boolean backs) {
        this.from = from;
        this.backs = backs;
        int count = to - from;
        corners = new float[count * 9];
        normals = new float[count * 3];
        heights = new float[count];
        boxes = new float[count * 6];
        seen = new int[count];
        float[] all = {Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY};
        for (int t = 0; t < count; t++) {
            for (int i = 0; i < 3; i++) {
                int o = geometry.triangles[(from + t) * 3 + i] * Geometry.VERTEX_INTS;
                for (int k = 0; k < 3; k++) corners[t * 9 + i * 3 + k] = Float.intBitsToFloat(geometry.vertices[o + k]);
            }
            face(t, all);
        }
        float wide = Math.max(all[3] - all[0], Math.max(all[4] - all[1], all[5] - all[2]));
        cell = Math.max(CELL, wide / CELLS);
    }

    private void face(int t, float[] all) {
        int c = t * 9, n = t * 3, b = t * 6;
        for (int k = 0; k < 3; k++) {
            boxes[b + k] = Math.min(corners[c + k], Math.min(corners[c + 3 + k], corners[c + 6 + k]));
            boxes[b + 3 + k] = Math.max(corners[c + k], Math.max(corners[c + 3 + k], corners[c + 6 + k]));
            all[k] = Math.min(all[k], boxes[b + k]);
            all[3 + k] = Math.max(all[3 + k], boxes[b + 3 + k]);
        }
        float ax = corners[c + 3] - corners[c], ay = corners[c + 4] - corners[c + 1], az = corners[c + 5] - corners[c + 2];
        float bx = corners[c + 6] - corners[c], by = corners[c + 7] - corners[c + 1], bz = corners[c + 8] - corners[c + 2];
        float x = ay * bz - az * by, y = az * bx - ax * bz, z = ax * by - ay * bx;
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        if (!(length > 1e-12F)) return;
        normals[n] = x / length;
        normals[n + 1] = y / length;
        normals[n + 2] = z / length;
        heights[t] = height(t, c);
    }

    /** 面の向きに測った、角の高さ */
    private float height(int t, int corner) {
        int n = t * 3;
        return normals[n] * corners[corner] + normals[n + 1] * corners[corner + 1] + normals[n + 2] * corners[corner + 2];
    }

    private boolean flat(int t) { return normals[t * 3] == 0 && normals[t * 3 + 1] == 0 && normals[t * 3 + 2] == 0; }

    /** 探される側に入れる */
    void add(int triangle) {
        int t = triangle - from;
        if (!flat(t)) cells(t, key -> cells.computeIfAbsent(key, k -> new IntArrayList()).add(t));
    }

    /** triangle に重なる物のうち、wanted の物 */
    void find(int triangle, IntPredicate wanted, IntConsumer found) {
        int t = triangle - from;
        if (flat(t)) return;
        round++;
        cells(t, key -> {
            var list = cells.get(key);
            if (list == null) return;
            for (int i = 0; i < list.size(); i++) {
                int other = list.getInt(i);
                if (seen[other] == round) continue;
                seen[other] = round;
                if (other != t && wanted.test(from + other) && touches(t, other)) found.accept(from + other);
            }
        });
    }

    private interface Visitor { void cell(long key); }

    /** 面が通るマス */
    private void cells(int t, Visitor visitor) {
        int b = t * 6, n = t * 3;
        int x0 = at(boxes[b] - GAP), y0 = at(boxes[b + 1] - GAP), z0 = at(boxes[b + 2] - GAP);
        int x1 = at(boxes[b + 3] + GAP), y1 = at(boxes[b + 4] + GAP), z1 = at(boxes[b + 5] + GAP);
        float reach = cell * .5F * (Math.abs(normals[n]) + Math.abs(normals[n + 1]) + Math.abs(normals[n + 2])) + GAP;
        for (int x = x0; x <= x1; x++)
            for (int y = y0; y <= y1; y++)
                for (int z = z0; z <= z1; z++) {
                    float middle = normals[n] * (x + .5F) + normals[n + 1] * (y + .5F) + normals[n + 2] * (z + .5F);
                    if (Math.abs(middle * cell - heights[t]) <= reach) visitor.cell((x & 0x1FFFFFL) << 42 | (y & 0x1FFFFFL) << 21 | z & 0x1FFFFFL);
                }
    }

    private int at(float value) { return (int) Math.floor(value / cell); }

    private boolean touches(int a, int b) {
        int n = a * 3, m = b * 3;
        float alike = normals[n] * normals[m] + normals[n + 1] * normals[m + 1] + normals[n + 2] * normals[m + 2];
        if (backs ? Math.abs(alike) < ALIKE : alike < ALIKE) return false;
        for (int k = 0; k < 3; k++)
            if (boxes[a * 6 + k] > boxes[b * 6 + 3 + k] + GAP || boxes[b * 6 + k] > boxes[a * 6 + 3 + k] + GAP) return false;
        return (close(a, b) || close(b, a)) && overlap(a, b);
    }

    /** a の角が b の面に近いか、面を横切る */
    private boolean close(int a, int b) {
        float low = Float.POSITIVE_INFINITY, high = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 3; i++) {
            float away = height(b, a * 9 + i * 3) - heights[b];
            low = Math.min(low, away);
            high = Math.max(high, away);
        }
        return low <= GAP && high >= -GAP;
    }

    /** 面に沿って見て重なるか。辺だけで接する物は違う */
    private boolean overlap(int a, int b) {
        float x = Math.abs(normals[a * 3]), y = Math.abs(normals[a * 3 + 1]), z = Math.abs(normals[a * 3 + 2]);
        int main = x >= y && x >= z ? 0 : y >= z ? 1 : 2, u = (main + 1) % 3, v = (main + 2) % 3;
        return !separated(a * 9, b * 9, u, v) && !separated(b * 9, a * 9, u, v);
    }

    private boolean separated(int a, int b, int u, int v) {
        for (int i = 0; i < 3; i++) {
            int p = a + i * 3, q = a + (i + 1) % 3 * 3;
            float ex = corners[q + u] - corners[p + u], ey = corners[q + v] - corners[p + v];
            float length = (float) Math.sqrt(ex * ex + ey * ey);
            if (length < 1e-9F) continue;
            float x = -ey / length, y = ex / length;
            float minA = Float.POSITIVE_INFINITY, maxA = Float.NEGATIVE_INFINITY, minB = minA, maxB = maxA;
            for (int k = 0; k < 9; k += 3) {
                float s = corners[a + k + u] * x + corners[a + k + v] * y, t = corners[b + k + u] * x + corners[b + k + v] * y;
                minA = Math.min(minA, s); maxA = Math.max(maxA, s);
                minB = Math.min(minB, t); maxB = Math.max(maxB, t);
            }
            if (Math.min(maxA, maxB) - Math.max(minA, minB) <= 1e-4F) return true;
        }
        return false;
    }
}
