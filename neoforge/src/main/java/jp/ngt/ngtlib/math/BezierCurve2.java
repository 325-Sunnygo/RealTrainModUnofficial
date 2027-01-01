package jp.ngt.ngtlib.math;

/** 点は始点との差で持つ。本家でも計算は未完成 */
public final class BezierCurve2 implements ILine {
    public final double[] sp;
    public final float[] cpS, cpE, ep;

    public BezierCurve2(double x0, double y0, double x1, double y1, double x2, double y2, double x3, double y3) {
        this.sp = new double[]{x0, y0};
        this.cpS = new float[]{(float) (x1 - x0), (float) (y1 - y0)};
        this.cpE = new float[]{(float) (x2 - x0), (float) (y2 - y0)};
        this.ep = new float[]{(float) (x3 - x0), (float) (y3 - y0)};
    }

    @Override
    public double[] getPoint(int split, int index) {
        return null;
    }

    @Override
    public int getNearlestPoint(int split, double x, double z) {
        return 0;
    }

    @Override
    public double getSlope(int split, int index) {
        return 0.0D;
    }

    @Override
    public double getLength() {
        return 0.0D;
    }
}
