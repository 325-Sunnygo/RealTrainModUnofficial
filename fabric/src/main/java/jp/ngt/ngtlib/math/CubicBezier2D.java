package jp.ngt.ngtlib.math;
/** KaizPatchX's translation-invariant cubic evaluation. */
public final class CubicBezier2D {
    private final double startX, startY, endX, endY;
    private final double firstX, firstY, middleX, middleY, lastX, lastY;
    private final double c1x, c1y, c2x, c2y, c3x, c3y;
    final double controlPolygonLength, tangentScale;

    public CubicBezier2D(double sx, double sy, double ax, double ay, double bx, double by, double ex, double ey) {
        this.startX = sx;
        this.startY = sy;
        this.endX = ex;
        this.endY = ey;
        this.firstX = ax - sx;
        this.firstY = ay - sy;
        this.middleX = bx - ax;
        this.middleY = by - ay;
        this.lastX = ex - bx;
        this.lastY = ey - by;
        double l1 = Math.hypot(this.firstX, this.firstY);
        double l2 = Math.hypot(this.middleX, this.middleY);
        double l3 = Math.hypot(this.lastX, this.lastY);
        this.controlPolygonLength = l1 + l2 + l3;
        this.tangentScale = 3.0D * Math.max(l1, Math.max(l2, l3));
        this.c1x = 3.0D * this.firstX;
        this.c1y = 3.0D * this.firstY;
        this.c2x = 3.0D * (this.middleX - this.firstX);
        this.c2y = 3.0D * (this.middleY - this.firstY);
        this.c3x = this.lastX - 2.0D * this.middleX + this.firstX;
        this.c3y = this.lastY - 2.0D * this.middleY + this.firstY;
    }

    public double[] pointAt(double parameter) {
        double t = Math.max(0.0D, Math.min(1.0D, parameter));
        if (t == 0.0D) return new double[]{this.startX, this.startY};
        if (t == 1.0D) return new double[]{this.endX, this.endY};
        return new double[]{
                this.startX + t * (this.c1x + t * (this.c2x + t * this.c3x)),
                this.startY + t * (this.c1y + t * (this.c2y + t * this.c3y))
        };
    }

    public void pointAt(double parameter, double[] out) {
        double t = Math.max(0.0D, Math.min(1.0D, parameter));
        if (t == 0.0D) {
            out[0] = this.startX;
            out[1] = this.startY;
            return;
        }
        if (t == 1.0D) {
            out[0] = this.endX;
            out[1] = this.endY;
            return;
        }
        out[0] = this.startX + t * (this.c1x + t * (this.c2x + t * this.c3x));
        out[1] = this.startY + t * (this.c1y + t * (this.c2y + t * this.c3y));
    }

    double pointYAt(double parameter) {
        double t = Math.max(0.0D, Math.min(1.0D, parameter));
        if (t == 0.0D) return this.startY;
        if (t == 1.0D) return this.endY;
        return this.startY + t * (this.c1y + t * (this.c2y + t * this.c3y));
    }

    double offsetX(double t) {
        return t * (this.c1x + t * (this.c2x + t * this.c3x));
    }

    double offsetY(double t) {
        return t * (this.c1y + t * (this.c2y + t * this.c3y));
    }

    double tangentX(double t) {
        double u = 1.0D - t;
        return 3.0D * (this.firstX * (u * u) + this.middleX * (2.0D * t * u) + this.lastX * (t * t));
    }

    double tangentY(double t) {
        double u = 1.0D - t;
        return 3.0D * (this.firstY * (u * u) + this.middleY * (2.0D * t * u) + this.lastY * (t * t));
    }

    double meanTangentX(double from, double to) {
        double width = to - from;
        return this.tangentX((from + to) * 0.5D) + this.c3x * (0.25D * width * width);
    }

    double meanTangentY(double from, double to) {
        double width = to - from;
        return this.tangentY((from + to) * 0.5D) + this.c3y * (0.25D * width * width);
    }
}
