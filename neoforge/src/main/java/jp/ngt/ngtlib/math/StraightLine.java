package jp.ngt.ngtlib.math;

/** 直線 */
public final class StraightLine implements ILine {
    public final double startX;
    public final double startY;
    public final double endX;
    public final double endY;
    private final double length;
    private final double slopeAngle;
    private final double slope;
    private final double intercept;

    public StraightLine(double p1, double p2, double p3, double p4) {
        this.startX = p1;
        this.startY = p2;
        this.endX = p3;
        this.endY = p4;
        double dx = p3 - p1;
        double dy = p4 - p2;
        if (dx == 0.0D) {
            this.slope = Double.NaN;
            this.intercept = p1;
        } else {
            this.slope = dy / dx;
            this.intercept = p2 - this.slope * p1;
        }
        this.length = Math.sqrt(dx * dx + dy * dy);
        this.slopeAngle = Math.atan2(dy, dx);
    }

    @Override
    public double[] getPoint(int par1, int par2) {
        int i0 = par2 < 0 ? 0 : (par2 > par1 ? par1 : par2);
        double d0 = par1 == 0 ? 0.0D : (double) i0 / (double) par1;
        double x = this.startX + (this.endX - this.startX) * d0;
        double y = this.startY + (this.endY - this.startY) * d0;
        return new double[]{x, y};
    }

    @Override
    public void getPoint(int par1, int par2, double[] out) {
        int i0 = par2 < 0 ? 0 : (par2 > par1 ? par1 : par2);
        double d0 = par1 == 0 ? 0.0D : (double) i0 / (double) par1;
        out[0] = this.startX + (this.endX - this.startX) * d0;
        out[1] = this.startY + (this.endY - this.startY) * d0;
    }

    @Override
    public void getPoint(double ratio, double[] out) {
        double d0 = ratio < 0.0D ? 0.0D : (ratio > 1.0D ? 1.0D : ratio);
        out[0] = this.startX + (this.endX - this.startX) * d0;
        out[1] = this.startY + (this.endY - this.startY) * d0;
    }

    @Override
    public double getPointY(double ratio) {
        double d0 = ratio < 0.0D ? 0.0D : (ratio > 1.0D ? 1.0D : ratio);
        return this.startY + (this.endY - this.startY) * d0;
    }

    @Override
    public int getNearlestPoint(int par1, double y, double x) {
        double t;
        if (Double.isNaN(this.slope)) {
            t = (y - this.startY) / (this.endY - this.startY);
        } else {
            double a21 = 1.0D / (this.slope * this.slope + 1.0D);
            double x0 = (x + this.slope * y - this.slope * this.intercept) * a21;
            t = (x0 - this.startX) / (this.endX - this.startX);
        }
        return NGTMath.floor(t * (double) par1);
    }

    @Override
    public double getSlope(int par1, int par2) {
        return this.slopeAngle;
    }

    @Override
    public double getLength() {
        return this.length;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof StraightLine line && this.startX == line.startX && this.startY == line.startY
            && this.endX == line.endX && this.endY == line.endY;
    }

    @Override
    public int hashCode() {
        return NGTMath.floor(this.length);
    }
}
