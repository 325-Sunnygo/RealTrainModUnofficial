package jp.ngt.ngtlib.renderer.model;

/** OBJ のモデル */
public final class ObjModel extends PolygonModel {
    public static final float SMOOTHING = 60.0F;

    ObjModel(String fileName, int drawMode, VecAccuracy accuracy) {
        super(fileName, drawMode, accuracy);
    }
}
