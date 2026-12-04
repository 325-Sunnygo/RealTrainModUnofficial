package jp.ngt.ngtlib.math;
import net.minecraft.util.Mth;

public final class BezierCurve implements ILine {
    public static final int QUANTIZE = 32;
    /** max max > split due to prevent */
    public static final int MAX_CURVE_RENDER_SPLIT = 384;

    /** interval count rendering for up */
    public static int tableSplitForLength(double arcLength) {
        if (arcLength < 1.0e-4) {
            return 64;
        }
        return Mth.clamp((int) (arcLength * 128.0), 64, 32768);
    }

    /** rendering for count max prevent */
    public static int splitForLength(double arcLength) {
        if (arcLength < 1.0e-4) {
            return 32;
        }
        int raw = (int) (arcLength * 32.0);
        int s = Mth.clamp(Math.max(raw, 8), 8, 4096);
        return Math.min(s, MAX_CURVE_RENDER_SPLIT);
    }



    public final double[] sp;// StartPoint
    public final double[] cpS;// ControlPoint
    public final double[] cpE;// ControlPoint
    public final double[] ep;// EndPoint
    private final CubicBezier2D curve;
    private final BezierArcLength arcLength;

    /** */
    public BezierCurve(double p1, double p2, double p3, double p4, double p5, double p6, double p7, double p8) {
        this.sp = new double[]{p1, p2};
        this.cpS = new double[]{p3, p4};
        this.cpE = new double[]{p5, p6};
        this.ep = new double[]{p7, p8};
        this.curve = new CubicBezier2D(p1, p2, p3, p4, p5, p6, p7, p8);
        this.arcLength = new BezierArcLength(this.curve, QUANTIZE);
    }

    @Override
    public double[] getPoint(int split, int index) {
        return this.getPoint(split == 0 ? 0.0D : (double) index / split);
    }

    @Override
    public double[] getPoint(double ratio) {
        return this.curve.pointAt(this.arcLength.parameterAt(ratio));
    }

    @Override
    public void getPoint(int split, int index, double[] out) {
        this.curve.pointAt(this.arcLength.parameterAt(split == 0 ? 0.0D : (double) index / split), out);
    }

    @Override
    public void getPoint(double ratio, double[] out) {
        this.curve.pointAt(this.arcLength.parameterAt(ratio), out);
    }

    @Override
    public double getPointY(double ratio) {
        return this.curve.pointYAt(this.arcLength.parameterAt(ratio));
    }

    @Override
    public double getSlope(int split, int index) {
        return this.getSlope(split == 0 ? 0.0D : (double) index / split);
    }

    @Override
    public double getSlope(double ratio) {
        return BezierCurveDirection.slopeAt(this.curve, this.arcLength.parameterAt(ratio));
    }

    @Override
    public double getLength() {
        return this.arcLength.getLength();
    }

    @Override
    public int getNearlestPoint(int split, double y, double x) {
        if (split <= 0) {
            return -1;
        }
        double[] pt = new double[2];
        double invSplit = 1.0D / split;
        int nearest = -1;
        double shortest = Double.MAX_VALUE;
        if (split <= 64) {
            for (int index = 0; index < split; index++) {
                this.curve.pointAt(this.arcLength.parameterAt(index * invSplit), pt);
                double dx = x - pt[0];
                double dy = y - pt[1];
                double distance = dx * dx + dy * dy;
                if (distance < shortest) {
                    shortest = distance;
                    nearest = index;
                }
            }
            return nearest;
        }
        int step = Math.max(1, split / 64);
        for (int index = 0; index < split; index += step) {
            this.curve.pointAt(this.arcLength.parameterAt(index * invSplit), pt);
            double dx = x - pt[0];
            double dy = y - pt[1];
            double distance = dx * dx + dy * dy;
            if (distance < shortest) {
                shortest = distance;
                nearest = index;
            }
        }
        int start = Math.max(0, nearest - step);
        int end = Math.min(split - 1, nearest + step);
        for (int index = start; index <= end; index++) {
            this.curve.pointAt(this.arcLength.parameterAt(index * invSplit), pt);
            double dx = x - pt[0];
            double dy = y - pt[1];
            double distance = dx * dx + dy * dy;
            if (distance < shortest) {
                shortest = distance;
                nearest = index;
            }
        }
        return nearest;
    }
}
