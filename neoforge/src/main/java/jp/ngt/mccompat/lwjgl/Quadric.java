package jp.ngt.mccompat.lwjgl;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** LWJGL 2 の GLU の立体 */
@SuppressWarnings("unused")
public class Quadric {
    public static final int GLU_POINT = 100010, GLU_LINE = 100011, GLU_FILL = 100012, GLU_SILHOUETTE = 100013;
    public static final int GLU_SMOOTH = 100000, GLU_FLAT = 100001, GLU_NONE = 100002, GLU_OUTSIDE = 100020, GLU_INSIDE = 100021;
    private int style = GLU_FILL, normals = GLU_SMOOTH, orientation = GLU_OUTSIDE;
    private boolean textured;

    public void setDrawStyle(int value) { this.style = value; }
    public void setNormals(int value) { this.normals = value; }
    public void setOrientation(int value) { this.orientation = value; }
    public void setTextureFlag(boolean value) { this.textured = value; }
    public int getDrawStyle() { return this.style; }
    public int getNormals() { return this.normals; }
    public int getOrientation() { return this.orientation; }
    public boolean getTextureFlag() { return this.textured; }

    /** (u, v) → {x, y, z, 法線} */
    interface Shape { double[] at(double u, double v); }

    /** u: 周り, v: 高さ。どちらも 0～1 */
    void grid(int around, int up, Shape shape) {
        int mode = this.style == GLU_POINT ? GL11Facade.GL_POINTS : this.style == GLU_FILL ? GL11Facade.GL_QUADS : GL11Facade.GL_LINE_LOOP;
        boolean flip = this.orientation == GLU_INSIDE;
        for (int j = 0; j < up; j++) {
            for (int i = 0; i < around; i++) {
                GL11Facade.glBegin(mode);
                for (int k = 0; k < 4; k++) {
                    int corner = flip ? 3 - k : k;
                    double u = (i + (corner == 1 || corner == 2 ? 1 : 0)) / (double) around, v = (j + (corner > 1 ? 1 : 0)) / (double) up;
                    double[] p = shape.at(u, v), n = this.normals == GLU_FLAT ? shape.at((i + 0.5D) / around, (j + 0.5D) / up) : p;
                    if (this.normals != GLU_NONE) GL11Facade.glNormal3f((float) (flip ? -n[3] : n[3]), (float) (flip ? -n[4] : n[4]), (float) (flip ? -n[5] : n[5]));
                    if (this.textured) GL11Facade.glTexCoord2f((float) u, (float) v);
                    GL11Facade.glVertex3f((float) p[0], (float) p[1], (float) p[2]);
                }
                GL11Facade.glEnd();
            }
        }
    }

    public static final class Sphere extends Quadric {
        public void draw(float radius, int slices, int stacks) {
            this.grid(slices, stacks, (u, v) -> {
                double turn = u * Math.PI * 2.0D, rise = (v - 0.5D) * Math.PI;
                double x = -Math.sin(turn) * Math.cos(rise), y = Math.cos(turn) * Math.cos(rise), z = Math.sin(rise);
                return new double[]{x * radius, y * radius, z * radius, x, y, z};
            });
        }
    }

    public static final class Cylinder extends Quadric {
        public void draw(float base, float top, float height, int slices, int stacks) {
            double slope = (base - top) / height, size = Math.sqrt(slope * slope + 1.0D);
            this.grid(slices, stacks, (u, v) -> {
                double turn = u * Math.PI * 2.0D, x = Math.sin(turn), y = Math.cos(turn), r = base + (top - base) * v;
                // 外が表
                return new double[]{-x * r, y * r, v * height, -x / size, y / size, slope / size};
            });
        }
    }

    public static class PartialDisk extends Quadric {
        /** start, sweep: 度。+Y から時計回り */
        public void draw(float inner, float outer, int slices, int loops, float start, float sweep) {
            this.grid(slices, loops, (u, v) -> {
                double turn = Math.toRadians(start + sweep * u), r = outer + (inner - outer) * v;
                return new double[]{Math.sin(turn) * r, Math.cos(turn) * r, 0.0D, 0.0D, 0.0D, 1.0D};
            });
        }
    }

    public static final class Disk extends PartialDisk {
        public void draw(float inner, float outer, int slices, int loops) { this.draw(inner, outer, slices, loops, 0.0F, 360.0F); }
    }
}
