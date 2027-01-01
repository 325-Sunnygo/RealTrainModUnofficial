package jp.ngt.rtm.entity.train.parts;

/** 貨物の長さと、載せる位置 */
public enum CargoPos {
    C12FT(0.0F, 4.0F, 8.0F, 4.0F, 0.0F, -4.0F, -8.0F),
    C20FT(4.0F, 6.6F, 20.0F, 6.6F, 0.0F, -6.6F, 20.0F),
    C24FT(6.6F, 8.0F, 20.0F, 6.0F, 20.0F, -6.0F, 20.0F),
    C30FT(8.0F, 10.0F, 20.0F, 5.0F, 0.0F, -5.0F, 20.0F),
    C40FT(10.0F, 20.0F, 20.0F, 20.0F, 0.0F, 20.0F, 20.0F);

    public final float min;
    public final float max;
    public final float[] zPos;

    CargoPos(float min, float max, float... zPos) {
        this.min = min;
        this.max = max;
        this.zPos = zPos;
    }

    public static CargoPos getCargoPos(float size) {
        for (CargoPos pos : values()) {
            if (size > pos.min && size <= pos.max) {
                return pos;
            }
        }
        return C40FT;
    }
}
