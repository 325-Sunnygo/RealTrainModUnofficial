package jp.ngt.ngtlib.renderer.model;

/** OBJ に書く番号を持つ面 (1.12.2) */
public final class FaceWithIndex extends Face {
    public final int[] vtxIndexes, uvIndexes;

    public FaceWithIndex(int size, int material) {
        super(size, material);
        this.vtxIndexes = new int[size];
        this.uvIndexes = new int[size];
    }
}
