package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/** 実際に描いた範囲。物の位置から測り、一度描いた所は含めたままにする */
public final class Extent {
    private Object shape;
    private boolean drawn, unknown;
    private float minX, minY, minZ, maxX, maxY, maxZ;
    /** カメラから見た物の位置 */
    private float x, y, z;

    public Extent() { reset(); }

    /** 形か置き方が変わった */
    public void reset() {
        drawn = unknown = false;
        minX = minY = minZ = Float.POSITIVE_INFINITY;
        maxX = maxY = maxZ = Float.NEGATIVE_INFINITY;
    }

    /** 位置だけの行列か */
    public static boolean still(Matrix4fc at) {
        return at.m00() == 1 && at.m11() == 1 && at.m22() == 1 && at.m01() == 0 && at.m02() == 0 && at.m10() == 0
            && at.m12() == 0 && at.m20() == 0 && at.m21() == 0;
    }

    public void begin(Object shape, Matrix4fc at) {
        if (this.shape != shape) reset();
        this.shape = shape;
        // 回った物の中では測れない
        if (!still(at)) unknown = true;
        x = at.m30();
        y = at.m31();
        z = at.m32();
    }

    /** 範囲の分からない物を描いた */
    void unknown() { unknown = true; }

    /** false なら、見えないとは言えない */
    public boolean known() { return drawn && !unknown; }

    void add(Matrix4f m, Box box) {
        if (box.empty()) return;
        drawn = true;
        Box at = box.transform(m);
        if (!Float.isFinite(at.x() + at.y() + at.z() + at.halfX() + at.halfY() + at.halfZ())) {
            unknown = true;
            return;
        }
        float cx = at.x() - x, cy = at.y() - y, cz = at.z() - z;
        minX = Math.min(minX, cx - at.halfX()); maxX = Math.max(maxX, cx + at.halfX());
        minY = Math.min(minY, cy - at.halfY()); maxY = Math.max(maxY, cy + at.halfY());
        minZ = Math.min(minZ, cz - at.halfZ()); maxZ = Math.max(maxZ, cz + at.halfZ());
    }

    /** その場で書いた頂点 */
    public void add(Stream stream, int from, int to) { add(new Matrix4f(), stream.box(from, to)); }

    public float minX() { return minX; }
    public float minY() { return minY; }
    public float minZ() { return minZ; }
    public float maxX() { return maxX; }
    public float maxY() { return maxY; }
    public float maxZ() { return maxZ; }
}
