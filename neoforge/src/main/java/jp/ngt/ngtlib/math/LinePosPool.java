package jp.ngt.ngtlib.math;

/** 線の上の点 (1.12.2) */
public final class LinePosPool {
    private LinePosPool() {
    }

    public static double[] get(double x, double y) {
        return new double[]{x, y};
    }
}
