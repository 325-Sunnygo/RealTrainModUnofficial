package jp.ngt.ngtlib.math;

/** ベジェ曲線の傾き */
public final class BezierCurveDirection {
    private BezierCurveDirection() {}
    public static double slopeAt(CubicBezier2D curve, double parameter) {
        if (curve.tangentScale == 0.0D) return 0.0D;
        double t = Math.max(0.0D, Math.min(1.0D, parameter));
        double toleranceSq = (curve.tangentScale * 1E-12D);
        toleranceSq *= toleranceSq;
        double tx = curve.tangentX(t);
        double ty = curve.tangentY(t);
        if (tx * tx + ty * ty > toleranceSq) return Math.atan2(ty, tx);
        double before = Math.max(t - 1E-4D, 0.0D);
        double after = Math.min(t + 1E-4D, 1.0D);
        double cx = curve.meanTangentX(before, after);
        double cy = curve.meanTangentY(before, after);
        if (cx * cx + cy * cy > toleranceSq) return Math.atan2(cy, cx);
        double ox = t < 1.0D ? curve.meanTangentX(t, after) : curve.meanTangentX(before, t);
        double oy = t < 1.0D ? curve.meanTangentY(t, after) : curve.meanTangentY(before, t);
        return Math.atan2(oy, ox);
    }
}
