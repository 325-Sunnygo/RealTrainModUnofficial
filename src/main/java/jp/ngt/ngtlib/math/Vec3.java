package jp.ngt.ngtlib.math;

import net.minecraft.util.Mth;

public class Vec3 {
    public static final Vec3 ZERO = new Vec3(0.0D, 0.0D, 0.0D);

    private double x;
    private double y;
    private double z;

    // === 1.7.10 net.minecraft.util.Vec3 SRG ( …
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
        this.x = x;
        this.y = y;
        this.z = z;
        this.field_72450_a = x;
        this.field_72448_b = y;
        this.field_72449_c = z;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public double length() {
        return Math.sqrt(this.getX() * this.getX() + this.getY() * this.getY() + this.getZ() * this.getZ());
    }

    /** Vec3.toNGTVec: NGTVec convert */
    public NGTVec toNGTVec() {
        return new NGTVec(this.getX(), this.getY(), this.getZ());
    }

    /** 1.7.10 net.minecraft.util.Vec3.func_72443_a (= cr… */
    public static Vec3 func_72443_a(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /** up (SRG name) */
    public static Vec3 createVectorHelper(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /** 1.7.10 net.minecraft.util.Vec3.func_72441_c (= ad… */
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
        double d0 = this.x;
        double d1 = this.y * (double) f1 + this.z * (double) f2;
        double d2 = this.z * (double) f1 - this.y * (double) f2;
        return new Vec3(d0, d1, d2);
    }

    
    public Vec3 rotateAroundY(float par1) {
        float rad = NGTMath.toRadians(par1);
        float f1 = Mth.cos(rad);
        float f2 = Mth.sin(rad);
        double d0 = this.x * (double) f1 + this.z * (double) f2;
        double d1 = this.y;
        double d2 = this.z * (double) f1 - this.x * (double) f2;
        return new Vec3(d0, d1, d2);
    }

    
    public Vec3 rotateAroundZ(float par1) {
        float rad = NGTMath.toRadians(par1);
        float f1 = Mth.cos(rad);
        float f2 = Mth.sin(rad);
        double d0 = this.x * (double) f1 + this.y * (double) f2;
        double d1 = this.y * (double) f1 - this.x * (double) f2;
        double d2 = this.z;
        return new Vec3(d0, d1, d2);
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

    /** outer */
    public Vec3 crossProduct(Vec3 par1) {
        return new Vec3(
                this.y * par1.z - this.z * par1.y,
                this.z * par1.x - this.x * par1.z,
                this.x * par1.y - this.y * par1.x
        );
    }

    /** inner */
    public double dotProduct(Vec3 vec) {
        return this.x * vec.x + this.y * vec.y + this.z * vec.z;
    }

    public Vec3 normalize() {
        double d1 = 1.0D / this.length();
        return new Vec3(this.x * d1, this.y * d1, this.z * d1);
    }

    public float getYaw() {
        return (float) NGTMath.toDegrees(Math.atan2(this.x, this.z));
    }

    public float getPitch() {
        double xz = Math.sqrt(this.x * this.x + this.z * this.z);
        return (float) NGTMath.toDegrees(Math.atan2(this.y, xz));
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

    // NOTE: original toNGTVec NGTVec (MC Vec3 ) required …

    // or less original RTMU JS name …

    /** #multi(double) */
    public Vec3 scale(double s) {
        return this.multi(s);
    }

    public Vec3 multiply(double s) {
        return this.multi(s);
    }

    /** #sub(Vec3) */
    public Vec3 subtract(Vec3 other) {
        return this.sub(other);
    }

    /** #dotProduct(Vec3) */
    public double dot(Vec3 other) {
        return this.dotProduct(other);
    }

    /** length 2 ( lengthSq calculate ) */
    public double lengthSquared() {
        return this.getX() * this.getX() + this.getY() * this.getY() + this.getZ() * this.getZ();
    }

    public double distanceTo(Vec3 other) {
        return this.sub(other).length();
    }

    /** (1.12.2) normal の側から見た角度 (-180〜180) */
    public float getAngle360(Vec3 vec, Vec3 normal) {
        double angle = NGTMath.toDegrees(this.getAngle(vec));
        return NGTMath.wrapAngle((float) angle) * (this.crossProduct(vec).dotProduct(normal) >= 0.0D ? 1.0F : -1.0F);
    }

    /** (1.12.2) axis (単位ベクトル) まわりの回転 */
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
