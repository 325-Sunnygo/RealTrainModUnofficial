package jp.ngt.ngtlib.math;

/** 長さの割合 → 曲線の媒介変数 */
public final class BezierArcLength {
    private final double[] distances;
    private final double length;
    public BezierArcLength(CubicBezier2D curve, int samplesPerUnit) {
        int segments = Math.max(16, (int) Math.ceil(curve.controlPolygonLength * samplesPerUnit));
        this.distances = new double[segments + 1];
        double prevX = 0.0D;
        double prevY = 0.0D;
        double invSegments = 1.0D / segments;
        for (int i = 1; i <= segments; i++) {
            double t = i * invSegments;
            double x = curve.offsetX(t);
            double y = curve.offsetY(t);
            double dx = x - prevX;
            double dy = y - prevY;
            this.distances[i] = this.distances[i - 1] + Math.sqrt(dx * dx + dy * dy);
            prevX = x;
            prevY = y;
        }
        this.length = this.distances[segments];
    }
    public double getLength() {return length;}
    public double parameterAt(double ratio) {
        if(ratio<=0)return 0;if(ratio>=1)return 1;if(length==0)return ratio;double distance=ratio*length;if(distance>=length)return 1;
        int lower=0,upper=distances.length-1;while(upper-lower>1) {int middle=(lower+upper)>>>1;if(distances[middle]<=distance)lower=middle;else upper=middle;}
        double weight=(distance-distances[lower])/(distances[upper]-distances[lower]);return (lower+weight)/(distances.length-1);
    }
}
