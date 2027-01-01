package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;

/** 大きいピースを、近くにあって同じ向きの三角形の塊に分けた物 */
final class Clusters {
    /** これより小さいモデルは分けない */
    static final int WORTH = 1024;
    private static final int SPLIT = 768, FULL = 3072, GROUPS = 6, SMALL = 128;
    private static final float WIDE = 16;
    /** 同じ組に入れる向きの近さ */
    private static final float ALIKE = .9F;
    /** 箱の中心と半分の幅、向き、向きに沿った一番手前、向きのばらつきの sin と cos */
    static final int FLOATS = 12;

    /** 三角形の新しい順番 */
    final int[] order;
    /** 各塊の最初の三角形 */
    final int[] offsets;
    /** 各ピースの最初の塊 */
    final int[] pieces;
    final float[] bounds;

    private record Group(int[] triangles, int count, float[] bounds) {}

    private final Geometry geometry;
    /** 向きでも分けるか。両面を描く物は分けても減らない */
    private final boolean faced;
    private final ArrayList<Group> groups = new ArrayList<>();

    Clusters(Geometry geometry, boolean faced) {
        this.geometry = geometry;
        this.faced = faced;
        pieces = new int[geometry.pieces() + 1];
        for (int p = 0; p < geometry.pieces(); p++) {
            pieces[p] = groups.size();
            split(geometry.offsets[p], geometry.offsets[p + 1]);
        }
        pieces[geometry.pieces()] = groups.size();
        order = new int[geometry.triangles.length / 3];
        offsets = new int[groups.size() + 1];
        bounds = new float[groups.size() * FLOATS];
        int at = 0;
        for (int i = 0; i < groups.size(); i++) {
            Group group = groups.get(i);
            offsets[i] = at;
            System.arraycopy(group.triangles, 0, order, at, group.count);
            System.arraycopy(group.bounds, 0, bounds, i * FLOATS, FLOATS);
            at += group.count;
        }
        offsets[groups.size()] = at;
        groups.clear();
    }

    int size() { return offsets.length - 1; }

    /** 元の順番のまま区切る。重なった面の前後は変わらない */
    private void split(int from, int to) {
        int start = from;
        float[] box = empty(), corner = new float[3];
        for (int t = from; t < to; t++) {
            if (t - start >= SPLIT) {
                float wide = Math.max(box[3] - box[0], Math.max(box[4] - box[1], box[5] - box[2]));
                if (t - start >= FULL || wide > WIDE) {
                    face(start, t);
                    start = t;
                    box = empty();
                }
            }
            for (int i = 0; i < 3; i++) include(box, corner(t, i, corner));
        }
        face(start, to);
    }

    /** 向きごとに分ける。ほぼ重なった面の前後は変えない */
    private void face(int from, int to) {
        int count = to - from;
        if (!faced || count < SPLIT) {
            int[] all = new int[count];
            for (int i = 0; i < count; i++) all[i] = from + i;
            groups.add(group(all, count, null));
            return;
        }
        float[][] axes = new float[GROUPS][], normals = new float[count][];
        int[][] members = new int[GROUPS][];
        int[] sizes = new int[GROUPS], rest = new int[count];
        int used = 0, left = 0;
        int[] owner = new int[count];
        for (int i = 0; i < count; i++) {
            float[] n = normals[i] = normal(from + i);
            owner[i] = -1;
            if (n == null) continue;
            float best = ALIKE;
            for (int g = 0; g < used; g++) {
                float near = dot(axes[g], n);
                if (near > best) {
                    best = near;
                    owner[i] = g;
                }
            }
            if (owner[i] < 0 && used < GROUPS) {
                axes[used] = n;
                owner[i] = used++;
            }
            if (owner[i] >= 0) sizes[owner[i]]++;
        }
        // 小さい組と向きの無い物は 1 つに
        for (int i = 0; i < count; i++) if (owner[i] < 0 || sizes[owner[i]] < SMALL) owner[i] = GROUPS;
        keepOrder(from, to, owner);
        Arrays.fill(sizes, 0);
        for (int g : owner) if (g < GROUPS) sizes[g]++;
        for (int g = 0; g < used; g++) members[g] = new int[sizes[g]];
        int[] filled = new int[used];
        for (int i = 0; i < count; i++) {
            int g = owner[i];
            if (g == GROUPS) rest[left++] = from + i;
            else members[g][filled[g]++] = from + i;
        }
        var made = new ArrayList<Group>();
        for (int g = 0; g < used; g++) {
            if (sizes[g] == 0) continue;
            float[] axis = new float[3];
            for (int i = 0; i < sizes[g]; i++) {
                float[] n = normals[members[g][i] - from];
                for (int k = 0; k < 3; k++) axis[k] += n[k];
            }
            float length = (float) Math.sqrt(dot(axis, axis));
            for (int k = 0; k < 3; k++) axis[k] /= length;
            made.add(group(members[g], sizes[g], length > 1e-6F ? axis : null));
        }
        // 一緒に見える組を隣に置く: 下、横を 1 周、上
        made.sort(Comparator.comparingDouble(Clusters::place));
        groups.addAll(made);
        if (left > 0) groups.add(group(rest, left, null));
    }

    /** ほぼ重なった三角形は同じ組に移す。組の中では元の順番が残る */
    private void keepOrder(int from, int to, int[] owner) {
        int[] first = new int[owner.length];
        var overlaps = new Overlaps(geometry, from, to, false);
        for (int t = from; t < to; t++) {
            int mine = t - from;
            first[mine] = mine;
            overlaps.find(t, other -> root(first, other - from) != root(first, mine), other -> {
                int a = root(first, other - from), b = root(first, mine);
                // 向きのある組を残す
                if (owner[a] == GROUPS) owner[a] = owner[b];
                first[b] = a;
            });
            overlaps.add(t);
        }
        for (int i = 0; i < owner.length; i++) owner[i] = owner[root(first, i)];
    }

    private static int root(int[] first, int i) {
        while (first[i] != i) i = first[i] = first[first[i]];
        return i;
    }

    private static double place(Group group) {
        float x = group.bounds[6], y = group.bounds[7], z = group.bounds[8];
        return y < -.7F ? -10 : y > .7F ? 10 : Math.atan2(z, x);
    }

    private Group group(int[] triangles, int count, float[] axis) {
        float[] box = empty(), corner = new float[3], out = new float[FLOATS];
        float low = Float.POSITIVE_INFINITY, near = 1;
        for (int i = 0; i < count; i++) {
            for (int k = 0; k < 3; k++) {
                include(box, corner(triangles[i], k, corner));
                if (axis != null) low = Math.min(low, dot(axis, corner));
            }
            if (axis != null) near = Math.min(near, dot(axis, normal(triangles[i])));
        }
        for (int k = 0; k < 3; k++) {
            out[k] = (box[k] + box[k + 3]) * .5F;
            out[k + 3] = (box[k + 3] - box[k]) * .5F;
        }
        if (axis != null) {
            System.arraycopy(axis, 0, out, 6, 3);
            out[9] = low;
            out[10] = (float) Math.sqrt(Math.max(0, 1 - near * near));
            out[11] = near;
        }
        return new Group(triangles, count, out);
    }

    private static float[] empty() {
        float[] box = new float[6];
        Arrays.fill(box, 0, 3, Float.POSITIVE_INFINITY);
        Arrays.fill(box, 3, 6, Float.NEGATIVE_INFINITY);
        return box;
    }

    private static void include(float[] box, float[] p) {
        for (int k = 0; k < 3; k++) {
            box[k] = Math.min(box[k], p[k]);
            box[k + 3] = Math.max(box[k + 3], p[k]);
        }
    }

    private float[] corner(int triangle, int i, float[] out) {
        int o = geometry.triangles[triangle * 3 + i] * Geometry.VERTEX_INTS;
        for (int k = 0; k < 3; k++) out[k] = Float.intBitsToFloat(geometry.vertices[o + k]);
        return out;
    }

    /** 表の向き。つぶれた物は null */
    private float[] normal(int triangle) {
        float[] a = corner(triangle, 0, new float[3]), b = corner(triangle, 1, new float[3]), c = corner(triangle, 2, new float[3]);
        for (int k = 0; k < 3; k++) {
            b[k] -= a[k];
            c[k] -= a[k];
        }
        a[0] = b[1] * c[2] - b[2] * c[1];
        a[1] = b[2] * c[0] - b[0] * c[2];
        a[2] = b[0] * c[1] - b[1] * c[0];
        float length = (float) Math.sqrt(dot(a, a));
        if (!(length > 1e-12F)) return null;
        for (int k = 0; k < 3; k++) a[k] /= length;
        return a;
    }

    private static float dot(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
}
