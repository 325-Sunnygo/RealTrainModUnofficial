package jp.ngt.ngtlib.math;

/** 3 本の軸 (1.12.2) */
public class Mat3 {
    public static final Mat3 IDENTITY = new Mat3(new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D));

    private final Vec3 x, y, z;

    public Mat3(Vec3 px, Vec3 py, Vec3 pz) {
        this.x = px;
        this.y = py;
        this.z = pz;
    }

    public Vec3 getX() {
        return this.x;
    }

    public Vec3 getY() {
        return this.y;
    }

    public Vec3 getZ() {
        return this.z;
    }

    public Mat3 rotateAroundX(float rotation) {
        return this.rotateAroundVec(this.x, rotation);
    }

    public Mat3 rotateAroundY(float rotation) {
        return this.rotateAroundVec(this.y, rotation);
    }

    public Mat3 rotateAroundZ(float rotation) {
        return this.rotateAroundVec(this.z, rotation);
    }

    public Mat3 rotateAroundVec(Vec3 axis, float rotation) {
        return new Mat3(this.x.rotateAroundVec(axis, rotation), this.y.rotateAroundVec(axis, rotation), this.z.rotateAroundVec(axis, rotation));
    }
}
