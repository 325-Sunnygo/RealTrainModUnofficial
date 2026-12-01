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
}
