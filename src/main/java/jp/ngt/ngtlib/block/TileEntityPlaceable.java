package jp.ngt.ngtlib.block;

/** jp.ngt.ngtlib.block.TileEntityPlaceable */
public interface TileEntityPlaceable {

    /** current ( ) */
    float getRotation();

    /** set sync=true client reflect */
    void setRotation(float rotation, boolean sync);

    float getOffsetX();

    float getOffsetY();

    float getOffsetZ();

    /** setOffset: modelposition set */
    void setOffset(double offsetX, double offsetY, double offsetZ, boolean sync);

    // ---- 1.7.10 (KaizPatchX) と 1.12.2 で名前が違う回転・拡大 ----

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
