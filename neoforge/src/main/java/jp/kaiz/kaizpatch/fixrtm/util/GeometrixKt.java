package jp.kaiz.kaizpatch.fixrtm.util;

/** 線の交わり */
public final class GeometrixKt {
    private GeometrixKt() {
    }

    /** 直線と線分 */
    public static boolean crossStraightLineAndLineSegments(Vec2d straight1, Vec2d straight2, Vec2d segment1, Vec2d segment2) {
        Vec2d straight = straight1.minus(straight2);
        return straight.dot(segment1.minus(straight2)) * straight.dot(segment2.minus(straight2)) < 0;
    }

    /** 線分と線分 */
    public static boolean crossLineSegments(Vec2d line11, Vec2d line12, Vec2d line21, Vec2d line22) {
        return crossStraightLineAndLineSegments(line11, line12, line21, line22)
            && crossStraightLineAndLineSegments(line21, line22, line11, line12);
    }
}
