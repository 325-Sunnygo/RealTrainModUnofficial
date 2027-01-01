package jp.ngt.ngtlib.math;

import net.minecraft.util.Mth;

/** ベクトル */
public class Vec3 {
    public static final Vec3 ZERO = new Vec3(0.0D, 0.0D, 0.0D);

    /** xCoord */
    public double field_72450_a;
    /** yCoord */
    public double field_72448_b;
    /** zCoord */
    public double field_72449_c;

    public Vec3(double x, double y, double z) {
        this.set(x, y, z);
    }

    protected void set(double x, double y, double z) {
        this.field_72450_a = x;
        this.field_72448_b = y;
        this.field_72449_c = z;
    }

    public double getX() {
        return this.field_72450_a;
    }

    public double getY() {
        return this.field_72448_b;
    }

    public double getZ() {
        return this.field_72449_c;
    }

    public double length() {
        return Math.sqrt(this.getX() * this.getX() + this.getY() * this.getY() + this.getZ() * this.getZ());
    }

    public NGTVec toNGTVec() {
        return new NGTVec(this.getX(), this.getY(), this.getZ());
    }

    public static Vec3 func_72443_a(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    public static Vec3 createVectorHelper(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    public Vec3 func_72441_c(double x, double y, double z) {
        return this.add(x, y, z);
    }

    public double lengthSq(double px, double py, double pz) {
        double dx = px - this.getX();
        double dy = py - this.getY();
        double dz = pz - this.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    public Vec3 rotateAroundX(float par1) {
        float rad = NGTMath.toRadians(par1);
        float f1 = Mth.cos(rad);
        float f2 = Mth.sin(rad);
        double d0 = this.field_72450_a;
        double d1 = this.field_72448_b * (double) f1 + this.field_72449_c * (double) f2;
        double d2 = this.field_72449_c * (double) f1 - this.field_72448_b * (double) f2;
        return new Vec3(d0, d1, d2);
    }

    public Vec3 rotateAroundY(float par1) {
        float rad = NGTMath.toRadians(par1);
        float f1 = Mth.cos(rad);
        float f2 = Mth.sin(rad);
        double d0 = this.field_72450_a * (double) f1 + this.field_72449_c * (double) f2;
        double d1 = this.field_72448_b;
        double d2 = this.field_72449_c * (double) f1 - this.field_72450_a * (double) f2;
        return new Vec3(d0, d1, d2);
    }

    public Vec3 rotateAroundZ(float par1) {
        float rad = NGTMath.toRadians(par1);
        float f1 = Mth.cos(rad);
        float f2 = Mth.sin(rad);
        double d0 = this.field_72450_a * (double) f1 + this.field_72448_b * (double) f2;
        double d1 = this.field_72448_b * (double) f1 - this.field_72450_a * (double) f2;
        double d2 = this.field_72449_c;
        return new Vec3(d0, d1, d2);
    }

    /** rotateAroundX (1.7.10、ラジアン、自分を回す) */
    public void func_72440_a(float angle) {
        float cos = Mth.cos(angle), sin = Mth.sin(angle);
        this.set(this.field_72450_a, this.field_72448_b * cos + this.field_72449_c * sin, this.field_72449_c * cos - this.field_72448_b * sin);
    }

    public void func_72442_b(float angle) {
        float cos = Mth.cos(angle), sin = Mth.sin(angle);
        this.set(this.field_72450_a * cos + this.field_72449_c * sin, this.field_72448_b, this.field_72449_c * cos - this.field_72450_a * sin);
    }

    public void func_72446_c(float angle) {
        float cos = Mth.cos(angle), sin = Mth.sin(angle);
        this.set(this.field_72450_a * cos + this.field_72448_b * sin, this.field_72448_b * cos - this.field_72450_a * sin, this.field_72449_c);
    }

    public Vec3 add(double x, double y, double z) {
        return new Vec3(this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    public Vec3 add(Vec3 vec) {
        return this.add(vec.getX(), vec.getY(), vec.getZ());
    }

    public Vec3 sub(Vec3 vec) {
        return this.add(-vec.getX(), -vec.getY(), -vec.getZ());
    }

    public Vec3 multi(double num) {
        return new Vec3(this.getX() * num, this.getY() * num, this.getZ() * num);
    }

    public Vec3 crossProduct(Vec3 par1) {
        return new Vec3(
                this.field_72448_b * par1.field_72449_c - this.field_72449_c * par1.field_72448_b,
                this.field_72449_c * par1.field_72450_a - this.field_72450_a * par1.field_72449_c,
                this.field_72450_a * par1.field_72448_b - this.field_72448_b * par1.field_72450_a
        );
    }

    public double dotProduct(Vec3 vec) {
        return this.field_72450_a * vec.field_72450_a + this.field_72448_b * vec.field_72448_b + this.field_72449_c * vec.field_72449_c;
    }

    public Vec3 normalize() {
        double d1 = 1.0D / this.length();
        return new Vec3(this.field_72450_a * d1, this.field_72448_b * d1, this.field_72449_c * d1);
    }

    public float getYaw() {
        return (float) NGTMath.toDegrees(Math.atan2(this.field_72450_a, this.field_72449_c));
    }

    public float getPitch() {
        double xz = Math.sqrt(this.field_72450_a * this.field_72450_a + this.field_72449_c * this.field_72449_c);
        return (float) NGTMath.toDegrees(Math.atan2(this.field_72448_b, xz));
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Vec3) {
            Vec3 vec = (Vec3) obj;
            return vec.getX() == this.getX() && vec.getY() == this.getY() && vec.getZ() == this.getZ();
        }
        return false;
    }

    public double getAngle(Vec3 vec) {
        return Math.acos(this.getAngleCos(vec));
    }

    public double getAngleCos(Vec3 vec) {
        double d0 = this.dotProduct(vec) / (this.length() * vec.length());
        return Math.min(d0, 1.0D);
    }

    public Vec3 scale(double s) {
        return this.multi(s);
    }

    public Vec3 multiply(double s) {
        return this.multi(s);
    }

    public Vec3 subtract(Vec3 other) {
        return this.sub(other);
    }

    public double dot(Vec3 other) {
        return this.dotProduct(other);
    }

    public double lengthSquared() {
        return this.getX() * this.getX() + this.getY() * this.getY() + this.getZ() * this.getZ();
    }

    public double distanceTo(Vec3 other) {
        return this.sub(other).length();
    }

    /** 1.12.2: normal 側から見た角度 (-180〜180) */
    public float getAngle360(Vec3 vec, Vec3 normal) {
        double angle = NGTMath.toDegrees(this.getAngle(vec));
        return NGTMath.wrapAngle((float) angle) * (this.crossProduct(vec).dotProduct(normal) >= 0.0D ? 1.0F : -1.0F);
    }

    /** 1.12.2: axis は単位ベクトル */
    public Vec3 rotateAroundVec(Vec3 axis, float rotation) {
        float rad = NGTMath.toRadians(rotation);
        float sin = net.minecraft.util.Mth.sin(rad);
        float cos = net.minecraft.util.Mth.cos(rad);
        float n = 1.0F - cos;
        double ax = axis.getX(), ay = axis.getY(), az = axis.getZ();
        double x = this.getX(), y = this.getY(), z = this.getZ();
        return new Vec3(
                x * (cos + ax * ax * n) + y * (ax * ay * n - az * sin) + z * (az * ax * n + ay * sin),
                x * (ax * ay * n + az * sin) + y * (cos + ay * ay * n) + z * (ay * az * n - ax * sin),
                x * (az * ax * n - ay * sin) + y * (ay * az * n + ax * sin) + z * (cos + az * az * n));
    }
}
