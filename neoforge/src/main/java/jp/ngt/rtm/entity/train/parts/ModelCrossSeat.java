package jp.ngt.rtm.entity.train.parts;

/** 座席の形 */
public final class ModelCrossSeat {
    public static final int TEXTURE_WIDTH = 64;
    public static final int TEXTURE_HEIGHT = 64;

    public static final int SEAT_U = 0, SEAT_V = 31;
    public static final float[] SEAT_BOX = {-7.0F, -5.0F, 0.0F, 14.0F, 5.0F, 10.0F};
    public static final float[] SEAT_POINT = {0.0F, 0.0F, -1.0F};

    public static final int CUSHION_U = 0, CUSHION_V = 16;
    public static final float[] CUSHION_BOX = {-8.0F, -3.0F, 0.0F, 16.0F, 3.0F, 12.0F};
    public static final float[] CUSHION_POINT = {0.0F, -5.0F, -2.0F};

    public static final int BACK_U = 0, BACK_V = 0;
    public static final float[] BACK_BOX = {-8.0F, -27.0F, -1.5F, 16.0F, 13.0F, 3.0F};
    public static final float[] BACK_POINT = {0.0F, 6.0F, 4.0F};
    public static final float BACK_BASE_ANGLE_X = -0.296706F;

    private ModelCrossSeat() {
    }

    public static float width(float[] box) { return box[3]; }

    public static float height(float[] box) { return box[4]; }

    public static float depth(float[] box) { return box[5]; }
}
