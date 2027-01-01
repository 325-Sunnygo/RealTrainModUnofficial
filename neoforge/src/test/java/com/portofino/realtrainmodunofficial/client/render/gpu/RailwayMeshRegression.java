package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.Random;

/** エンジンの絵が 1 枚ずつ描いた時と同じかの確認 */
public final class RailwayMeshRegression {
    public static void main(String[] args) {
        indexing();
        for (AlphaTest test : new AlphaTest[]{AlphaTest.OPAQUE, AlphaTest.GLASS, AlphaTest.CUTOUT}) {
            for (int seed = 0; seed < 40; seed++) sameImage(test, new Random(seed));
        }
        for (int seed = 0; seed < 4; seed++) layers(new Random(seed));
        System.out.println("RTMU engine geometry: indexing, alpha classes, draw order and clusters verified");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    /** まとめても順番と継ぎ目が残る */
    private static void indexing() {
        int cells = 256;
        float[][] source = new float[cells * cells * 6][];
        int at = 0;
        for (int z = 0; z < cells; z++)
            for (int x = 0; x < cells; x++)
                for (int[] c : new int[][]{{0, 0}, {1, 0}, {1, 1}, {0, 0}, {1, 1}, {0, 1}})
                    source[at++] = new float[]{x + c[0], 0, z + c[1], (x + c[0]) / 256F, (z + c[1]) / 256F};
        var builder = new Geometry.Builder(64, false);
        builder.piece();
        for (int i = 0; i < source.length; i += 3) builder.triangle(add(builder, source[i]), add(builder, source[i + 1]), add(builder, source[i + 2]));
        var geometry = builder.build();
        check(geometry.vertices.length / Geometry.VERTEX_INTS == 257 * 257 && geometry.triangles.length == source.length, "vertex or index count");
        for (int i = 0; i < source.length; i++)
            for (int j = 0; j < 5; j++)
                check(Float.intBitsToFloat(geometry.vertices[geometry.triangles[i] * Geometry.VERTEX_INTS + j]) == source[i][j], "changed vertex " + i);

        var seams = new Geometry.Builder(64, false);
        seams.piece();
        int base = seams.vertex(0, 0, 0, 0, 0, 0, 1, 0, -1, 0);
        check(seams.vertex(0, 0, 0, 0, 0, 0, 1, 0, -1, 0) == base, "equal vertices were not merged");
        check(seams.vertex(0, 0, 0, 0, 0, 0, 1, 0, 0, 0) != base, "merged colours");
        check(seams.vertex(0, 0, 0, 0, 0, 0, 1, 0, -1, 16) != base, "merged lights");
        check(seams.vertex(0, 0, 0, 1, 0, 0, 1, 0, -1, 0) != base, "merged UVs");
        check(seams.vertex(0, 0, 0, 0, 0, 0, -1, 0, -1, 0) != base, "merged normals");
        seams.piece();
        check(seams.vertex(0, 0, 0, 0, 0, 0, 1, 0, -1, 0) != base, "merged pieces");
    }

    private static int add(Geometry.Builder builder, float[] v) {
        return builder.vertex(v[0], v[1], v[2], v[3], v[4], 0, 1, 0, -1, 0);
    }

    /** 塊に分けても、ほぼ重なった曲面の前後は変わらない */
    private static void layers(Random random) {
        int cells = 40, turns = 3;
        var builder = new Geometry.Builder(64, false);
        builder.piece();
        for (int layer = 0; layer < turns; layer++) {
            float radius = 1.5F + random.nextFloat() * .01F, shift = random.nextFloat() * .1F;
            for (int z = 0; z < cells; z++)
                for (int a = 0; a < cells; a++) {
                    int[] v = new int[4];
                    for (int i = 0; i < 4; i++) {
                        double angle = (a + shift + (i == 1 || i == 2 ? 1 : 0)) * Math.PI * 2 / cells;
                        v[i] = builder.vertex((float) Math.cos(angle) * radius, (float) Math.sin(angle) * radius, (z + shift + i / 2) * .25F,
                            0, 0, (float) Math.cos(angle), (float) Math.sin(angle), 0, -1, 0);
                    }
                    builder.triangle(v[0], v[1], v[2]);
                    builder.triangle(v[0], v[2], v[3]);
                }
        }
        var geometry = builder.build();
        int count = geometry.triangles.length / 3;
        var clusters = geometry.clusters(true);
        check(clusters.size() > 2, "not split");
        int[] place = new int[count];
        for (int i = 0; i < count; i++) place[clusters.order[i]] = i;
        var overlaps = new Overlaps(geometry, 0, count, false);
        int[] pairs = {0};
        for (int t = 0; t < count; t++) {
            int later = t;
            overlaps.find(t, other -> true, other -> {
                pairs[0]++;
                check(place[other] < place[later], "triangle " + later + " moved before " + other);
            });
            overlaps.add(t);
        }
        check(pairs[0] > count, "no overlapping layers");
    }

    /** 上から見て同じ絵になる */
    private static void sameImage(AlphaTest test, Random random) {
        int size = 32;
        int[] pixels = new int[size * size];
        for (int by = 0; by < size; by += 8)
            for (int bx = 0; bx < size; bx += 8) {
                int kind = random.nextInt(4);
                for (int y = by; y < by + 8; y++)
                    for (int x = bx; x < bx + 8; x++)
                        pixels[y * size + x] = (kind == 3 ? random.nextInt(256) : new int[]{0, 128, 255}[kind]) << 24;
            }
        int count = 120;
        float[][] triangles = new float[count][15];
        var builder = new Geometry.Builder(64, false);
        for (int t = 0; t < count; t++) {
            if (t % 7 == 0) builder.piece();
            float cx = random.nextFloat() * 4, cy = random.nextFloat() * 4, cu = random.nextFloat() * 3 - 1, cv = random.nextFloat() * 3 - 1;
            int z = random.nextInt(2);
            for (int i = 0; i < 3; i++) {
                float[] f = triangles[t];
                f[i * 5] = cx + random.nextFloat() * 1.5F;
                f[i * 5 + 1] = cy + random.nextFloat() * 1.5F;
                f[i * 5 + 2] = z;
                f[i * 5 + 3] = cu + random.nextFloat() * .3F;
                f[i * 5 + 4] = cv + random.nextFloat() * .3F;
            }
            int[] v = new int[3];
            for (int i = 0; i < 3; i++) {
                float[] f = triangles[t];
                v[i] = builder.vertex(f[i * 5], f[i * 5 + 1], f[i * 5 + 2], f[i * 5 + 3], f[i * 5 + 4], 0, 0, 1, -1, 0);
            }
            builder.triangle(v[0], v[1], v[2]);
        }
        var geometry = builder.build();
        var view = new View(geometry, 0, geometry.pieces(), surface(test), test);
        var result = view.classify(null, new AlphaImage(size, size, pixels));
        int[] order = new int[result.indices().length / 3];
        for (int i = 0; i < order.length; i++) {
            for (int t = 0; t < count; t++)
                if (geometry.triangles[t * 3] == result.indices()[i * 3] && geometry.triangles[t * 3 + 1] == result.indices()[i * 3 + 1]
                        && geometry.triangles[t * 3 + 2] == result.indices()[i * 3 + 2]) order[i] = t;
        }
        int sure = java.util.Arrays.stream(result.sureCount()).sum() / 3;
        for (int s = 0; s < 4000; s++) {
            float x = random.nextFloat() * 5.5F, y = random.nextFloat() * 5.5F;
            int expected = -1, actual = -1;
            for (int t = 0; t < count; t++) expected = draw(triangles, t, expected, x, y, pixels, size, test, true);
            for (int i = 0; i < order.length; i++) actual = draw(triangles, order[i], actual, x, y, pixels, size, test, i >= sure);
            check(expected == actual, test + ": triangle " + expected + " became " + actual);
        }
    }

    private static Surface surface(AlphaTest test) {
        int function = test == AlphaTest.OPAQUE ? Surface.EQUAL : test == AlphaTest.GLASS ? Surface.LESS : Surface.GREATER;
        return new Surface(null, true, Surface.NO_CULL, function, test == AlphaTest.CUTOUT ? .1F : 1F, Surface.FIXED, true, true,
            false, 770, 771, 770, 771, true, Surface.LEQUAL, true, 0, 0, false, null);
    }

    private static int draw(float[][] triangles, int t, int visible, float x, float y, int[] pixels, int size, AlphaTest test, boolean discard) {
        float[] f = triangles[t];
        float d = (f[6] - f[1]) * (f[10] - f[0]) - (f[5] - f[0]) * (f[11] - f[1]);
        float a = ((f[6] - f[11]) * (x - f[10]) + (f[10] - f[5]) * (y - f[11])) / ((f[6] - f[11]) * (f[0] - f[10]) + (f[10] - f[5]) * (f[1] - f[11]));
        float b = ((f[11] - f[1]) * (x - f[10]) + (f[0] - f[10]) * (y - f[11])) / ((f[6] - f[11]) * (f[0] - f[10]) + (f[10] - f[5]) * (f[1] - f[11]));
        float c = 1 - a - b;
        // 境目は丸めで変わる
        if (Math.abs(d) < 1e-3F || a < 1e-3F || b < 1e-3F || c < 1e-3F) return visible;
        if (visible >= 0 && triangles[visible][2] > f[2]) return visible;
        float u = (a * f[3] + b * f[8] + c * f[13]) * size, v = (a * f[4] + b * f[9] + c * f[14]) * size;
        int alpha = pixels[Math.floorMod((int) Math.floor(v), size) * size + Math.floorMod((int) Math.floor(u), size)] >>> 24;
        boolean passes = test == AlphaTest.OPAQUE ? alpha == 255 : test == AlphaTest.GLASS ? alpha < 255 : alpha > 25;
        return passes || !discard ? t : visible;
    }
}
