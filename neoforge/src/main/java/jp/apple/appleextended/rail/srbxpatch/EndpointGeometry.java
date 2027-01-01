package jp.apple.appleextended.rail.srbxpatch;

/** レールの端の計算 */
public final class EndpointGeometry {
    private EndpointGeometry() {
    }

    public static boolean finite(double value) {
        return Double.isFinite(value);
    }

    /** 2 つの端の間か */
    public static boolean interior(double x, double z, double sx, double sz, double ex, double ez, double startYaw, double endYaw) {
        double s = Math.toRadians(startYaw), e = Math.toRadians(endYaw);
        return (x - sx) * Math.sin(s) + (z - sz) * Math.cos(s) >= -1.0E-7 && (x - ex) * Math.sin(e) + (z - ez) * Math.cos(e) <= 1.0E-7;
    }

    /** ブロックの境目に無い端か */
    public static boolean freeInteriorEndpoint(double x, double z, double yaw) {
        double angle = Math.toRadians(yaw);
        boolean xFace = Math.abs(Math.sin(angle)) > 1.0E-6 && Math.abs(x - Math.rint(x)) <= 1.0E-7;
        boolean zFace = Math.abs(Math.cos(angle)) > 1.0E-6 && Math.abs(z - Math.rint(z)) <= 1.0E-7;
        return !xFace && !zFace;
    }
}
