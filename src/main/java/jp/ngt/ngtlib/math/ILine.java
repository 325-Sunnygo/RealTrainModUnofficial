package jp.ngt.ngtlib.math;

public interface ILine {
    
    double[] getPoint(int par1, int par2);

    /** position(0.0 1.0) fromcoordinates get */
    default double[] getPoint(double ratio) {
        double value = Math.max(0.0D, Math.min(1.0D, ratio));
        int split = 1000000;
        return this.getPoint(split, (int) Math.round(value * (double) split));
    }

    default void getPoint(int split, int index, double[] out) {
        double[] pt = this.getPoint(split, index);
        out[0] = pt[0];
        out[1] = pt[1];
    }

    default void getPoint(double ratio, double[] out) {
        double[] pt = this.getPoint(ratio);
        out[0] = pt[0];
        out[1] = pt[1];
    }

    default double getPointY(double ratio) {
        return this.getPoint(ratio)[1];
    }

    
    int getNearlestPoint(int par1, double par2, double par3);

    
    double getSlope(int par1, int par2);

    /** position(0.0 1.0) from get */
    default double getSlope(double ratio) {
        double value = Math.max(0.0D, Math.min(1.0D, ratio));
        int split = 1000000;
        return this.getSlope(split, (int) Math.round(value * (double) split));
    }

    
    double getLength();
}
