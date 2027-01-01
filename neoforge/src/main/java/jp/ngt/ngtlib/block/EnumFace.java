package jp.ngt.ngtlib.block;

/** 面の向き */
public enum EnumFace {
    BOTTOM(0, new float[]{0.0F, -1.0F, 0.0F}, new float[]{1.0F, -1.0F, 1.0F}),
    TOP(1, new float[]{0.0F, 1.0F, 0.0F}, new float[]{1.0F, -1.0F, 1.0F}),
    BACK(2, new float[]{0.0F, 0.0F, -1.0F}, new float[]{1.0F, 1.0F, -1.0F}),
    FRONT(3, new float[]{0.0F, 0.0F, 1.0F}, new float[]{1.0F, 1.0F, -1.0F}),
    LEFT(4, new float[]{-1.0F, 0.0F, 0.0F}, new float[]{-1.0F, 1.0F, 1.0F}),
    RIGHT(5, new float[]{1.0F, 0.0F, 0.0F}, new float[]{-1.0F, 1.0F, 1.0F}),
    NONE(-1, null, null);

    public final int dir;
    public final float[] normal;
    public final float[] flip;

    EnumFace(int dir, float[] normal, float[] flip) {
        this.dir = dir;
        this.normal = normal;
        this.flip = flip;
    }

    public static EnumFace get(int dir) {
        return dir < 0 || dir > 5 ? NONE : values()[dir];
    }
}
