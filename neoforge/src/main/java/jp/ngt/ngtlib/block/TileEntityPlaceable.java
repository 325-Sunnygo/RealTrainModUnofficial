package jp.ngt.ngtlib.block;

/** 向きと位置を変えられる物 */
public interface TileEntityPlaceable extends TileEntityCustom {

    float getRotation();

    void setRotation(float rotation, boolean sync);

    /** プレイヤーの方を向く */
    default void setRotation(Object player, float interval, boolean sync) {
        var entity = jp.ngt.mccompat.PlayerCompat.unwrap(player);
        int step = jp.ngt.ngtlib.math.NGTMath.floor(
            jp.ngt.ngtlib.math.NGTMath.normalizeAngle(-entity.getYRot() + 180.0D + interval / 2.0D) / (double) interval);
        this.setRotation(step * interval, sync);
    }

    float getOffsetX();

    float getOffsetY();

    float getOffsetZ();

    void setOffset(double offsetX, double offsetY, double offsetZ, boolean sync);

    // 1.7.10 と 1.12.2 で名前が違う
    float getRotationPitch();

    float getRotationRoll();

    float getRotationYaw();

    float getScale();

    void setRotationPitch(float pitch, boolean sync);

    void setRotationRoll(float roll, boolean sync);

    void setRotationYaw(float yaw, boolean sync);

    void setScale(float scale, boolean sync);

    default float getRotationX() {
        return this.getRotationPitch();
    }

    default float getRotationZ() {
        return this.getRotationRoll();
    }

    default void setRotationXYZS(float x, float y, float z, float scale, boolean sync) {
        this.setRotationPitch(x, false);
        this.setRotation(y, false);
        this.setRotationRoll(z, false);
        this.setScale(scale, sync);
    }
}
