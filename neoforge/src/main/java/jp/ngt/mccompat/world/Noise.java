package jp.ngt.mccompat.world;

import java.util.Arrays;
import java.util.Random;

/** 旧バニラの地形ノイズ */
@SuppressWarnings("unused")
public final class Noise {
    private static final int[][] EDGES = {{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}, {1, 1, 0}, {0, -1, 1}, {-1, 1, 0}, {0, -1, -1}};

    private Noise() {
    }

    private static int floor(double value) { int whole = (int) value; return value < whole ? whole - 1 : whole; }
    private static double fade(double t) { return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D); }
    private static double[] zero(double[] out, int size) { if (out == null || out.length < size) return new double[size]; Arrays.fill(out, 0.0D); return out; }

    /** ずらす量と並べ替えの表 */
    private abstract static class Table {
        protected final double x, y, z;
        protected final int[] p = new int[512];

        Table(Random random) {
            this.x = random.nextDouble() * 256.0D;
            this.y = random.nextDouble() * 256.0D;
            this.z = random.nextDouble() * 256.0D;
            for (int i = 0; i < 256; i++) this.p[i] = i;
            for (int i = 0; i < 256; i++) {
                int other = random.nextInt(256 - i) + i;
                int now = this.p[i];
                this.p[i] = this.p[other];
                this.p[other] = now;
                this.p[i + 256] = this.p[i];
            }
        }
    }

    /** NoiseGeneratorImproved */
    public static final class Improved extends Table {
        public final double field_76315_a = this.x, field_76313_b = this.y, field_76314_c = this.z;

        public Improved() { this(new Random()); }
        public Improved(Random random) { super(random); }

        public double func_76311_b(double t, double from, double to) { return from + t * (to - from); }
        public double func_76309_a(int hash, double x, double z) { int[] edge = EDGES[hash & 15]; return edge[0] * x + edge[2] * z; }
        public double func_76310_a(int hash, double x, double y, double z) { int[] edge = EDGES[hash & 15]; return edge[0] * x + edge[1] * y + edge[2] * z; }

        /** populateNoiseArray: 足し込む */
        public void func_76308_a(double[] out, double x0, double y0, double z0, int sizeX, int sizeY, int sizeZ, double stepX, double stepY, double stepZ, double scale) {
            int at = 0;
            double power = 1.0D / scale;
            for (int i = 0; i < sizeX; i++) {
                double x = x0 + i * stepX + this.x;
                int cellX = floor(x);
                x -= cellX;
                cellX &= 255;
                double u = fade(x);
                for (int k = 0; k < sizeZ; k++) {
                    double z = z0 + k * stepZ + this.z;
                    int cellZ = floor(z);
                    z -= cellZ;
                    cellZ &= 255;
                    double w = fade(z);
                    if (sizeY == 1) {
                        int a = this.p[this.p[cellX]] + cellZ, b = this.p[this.p[cellX + 1]] + cellZ;
                        double near = this.func_76311_b(u, this.func_76309_a(this.p[a], x, z), this.func_76310_a(this.p[b], x - 1.0D, 0.0D, z));
                        double far = this.func_76311_b(u, this.func_76310_a(this.p[a + 1], x, 0.0D, z - 1.0D), this.func_76310_a(this.p[b + 1], x - 1.0D, 0.0D, z - 1.0D));
                        out[at++] += this.func_76311_b(w, near, far) * power;
                        continue;
                    }
                    int last = -1;
                    double d0 = 0.0D, d1 = 0.0D, d2 = 0.0D, d3 = 0.0D;
                    for (int j = 0; j < sizeY; j++) {
                        double y = y0 + j * stepY + this.y;
                        int cellY = floor(y);
                        y -= cellY;
                        cellY &= 255;
                        double v = fade(y);
                        // 同じ段の間は勾配を使い回す (本家と同じ形になる)
                        if (j == 0 || cellY != last) {
                            last = cellY;
                            int a = this.p[cellX] + cellY, b = this.p[cellX + 1] + cellY;
                            int a0 = this.p[a] + cellZ, a1 = this.p[a + 1] + cellZ, b0 = this.p[b] + cellZ, b1 = this.p[b + 1] + cellZ;
                            d0 = this.func_76311_b(u, this.func_76310_a(this.p[a0], x, y, z), this.func_76310_a(this.p[b0], x - 1.0D, y, z));
                            d1 = this.func_76311_b(u, this.func_76310_a(this.p[a1], x, y - 1.0D, z), this.func_76310_a(this.p[b1], x - 1.0D, y - 1.0D, z));
                            d2 = this.func_76311_b(u, this.func_76310_a(this.p[a0 + 1], x, y, z - 1.0D), this.func_76310_a(this.p[b0 + 1], x - 1.0D, y, z - 1.0D));
                            d3 = this.func_76311_b(u, this.func_76310_a(this.p[a1 + 1], x, y - 1.0D, z - 1.0D), this.func_76310_a(this.p[b1 + 1], x - 1.0D, y - 1.0D, z - 1.0D));
                        }
                        out[at++] += this.func_76311_b(w, this.func_76311_b(v, d0, d1), this.func_76311_b(v, d2, d3)) * power;
                    }
                }
            }
        }
    }

    /** NoiseGeneratorOctaves */
    public static final class Octaves {
        private final Improved[] levels;

        public Octaves(Random random, int octaves) {
            this.levels = new Improved[octaves];
            for (int i = 0; i < octaves; i++) this.levels[i] = new Improved(random);
        }

        private static double wrap(double value) { long whole = net.minecraft.util.Mth.lfloor(value); return value - whole + whole % 16777216L; }

        public double[] func_76304_a(double[] out, int x, int y, int z, int sizeX, int sizeY, int sizeZ, double stepX, double stepY, double stepZ) {
            double[] result = zero(out, sizeX * sizeY * sizeZ);
            double scale = 1.0D;
            for (Improved level : this.levels) {
                level.func_76308_a(result, wrap(x * scale * stepX), y * scale * stepY, wrap(z * scale * stepZ), sizeX, sizeY, sizeZ, stepX * scale, stepY * scale, stepZ * scale, scale);
                scale /= 2.0D;
            }
            return result;
        }
        public double[] func_76305_a(double[] out, int x, int z, int sizeX, int sizeZ, double stepX, double stepZ, double unused) { return this.func_76304_a(out, x, 10, z, sizeX, 1, sizeZ, stepX, 1.0D, stepZ); }
    }

    /** NoiseGeneratorSimplex */
    public static final class Simplex extends Table {
        public static final double field_151614_a = Math.sqrt(3.0D);
        private static final double SKEW = 0.5D * (field_151614_a - 1.0D), UNSKEW = (3.0D - field_151614_a) / 6.0D;
        public final double field_151612_b = this.x, field_151613_c = this.y, field_151610_d = this.z;

        public Simplex() { this(new Random()); }
        public Simplex(Random random) { super(random); }

        private double corner(int hash, double x, double y) { double left = 0.5D - x * x - y * y; int[] edge = EDGES[hash % 12]; return left < 0.0D ? 0.0D : left * left * left * left * (edge[0] * x + edge[1] * y); }

        public double func_151605_a(double x, double y) {
            double skew = (x + y) * SKEW;
            int i = floor(x + skew), j = floor(y + skew);
            double back = (i + j) * UNSKEW;
            double x0 = x - (i - back), y0 = y - (j - back);
            int stepX = x0 > y0 ? 1 : 0, stepY = 1 - stepX;
            int ci = i & 255, cj = j & 255;
            return 70.0D * (this.corner(this.p[ci + this.p[cj]], x0, y0)
                + this.corner(this.p[ci + stepX + this.p[cj + stepY]], x0 - stepX + UNSKEW, y0 - stepY + UNSKEW)
                + this.corner(this.p[ci + 1 + this.p[cj + 1]], x0 - 1.0D + 2.0D * UNSKEW, y0 - 1.0D + 2.0D * UNSKEW));
        }
        /** add: 足し込む */
        public void func_151606_a(double[] out, double x, double y, int sizeX, int sizeY, double stepX, double stepY, double scale) {
            int at = 0;
            for (int j = 0; j < sizeY; j++) for (int i = 0; i < sizeX; i++) out[at++] += this.func_151605_a(x + i * stepX + this.x, y + j * stepY + this.y) * scale;
        }
    }

    /** NoiseGeneratorPerlin */
    public static final class Perlin {
        private final Simplex[] levels;

        public Perlin(Random random, int levels) {
            this.levels = new Simplex[levels];
            for (int i = 0; i < levels; i++) this.levels[i] = new Simplex(random);
        }

        public double func_151601_a(double x, double z) {
            double result = 0.0D, scale = 1.0D;
            for (Simplex level : this.levels) {
                result += level.func_151605_a(x * scale, z * scale) / scale;
                scale /= 2.0D;
            }
            return result;
        }
        public double[] func_151599_a(double[] out, double x, double z, int sizeX, int sizeZ, double stepX, double stepZ, double lacunarity) { return this.func_151600_a(out, x, z, sizeX, sizeZ, stepX, stepZ, lacunarity, 0.5D); }
        public double[] func_151600_a(double[] out, double x, double z, int sizeX, int sizeZ, double stepX, double stepZ, double lacunarity, double persistence) {
            double[] result = zero(out, sizeX * sizeZ);
            double power = 1.0D, scale = 1.0D;
            for (Simplex level : this.levels) {
                level.func_151606_a(result, x, z, sizeX, sizeZ, stepX * scale * power, stepZ * scale * power, 0.55D / power);
                scale *= lacunarity;
                power *= persistence;
            }
            return result;
        }
    }
}
