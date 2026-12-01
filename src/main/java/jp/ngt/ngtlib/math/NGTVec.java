package jp.ngt.ngtlib.math;

/** jp.ngt.ngtlib.math.NGTVec */
public class NGTVec extends Vec3 {

    public NGTVec(double x, double y, double z) {
        super(x, y, z);
    }

    /** return */
    public Vec3 setValue(double x, double y, double z) {
        this.set(x, y, z);
        return this;
    }

    public Vec3 setValue(Vec3 par1) {
        return this.setValue(par1.getX(), par1.getY(), par1.getZ());
    }

    /** addVector: return */
    public Vec3 addVector(double x, double y, double z) {
        return this.setValue(this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    public Vec3 addVector(Vec3 par1) {
        return this.addVector(par1.getX(), par1.getY(), par1.getZ());
    }

    @Override
    public Vec3 crossProduct(Vec3 par1) {
        return this.setValue(
            this.getY() * par1.getZ() - this.getZ() * par1.getY(),
            this.getZ() * par1.getX() - this.getX() * par1.getZ(),
            this.getX() * par1.getY() - this.getY() * par1.getX());
    }

    @Override
    public Vec3 normalize() {
        double length = this.length();
        if (length < 1.0E-4D) {
            return this.setValue(0.0D, 0.0D, 0.0D);
        }
        double d1 = 1.0D / length;
        return this.setValue(this.getX() * d1, this.getY() * d1, this.getZ() * d1);
    }
}
