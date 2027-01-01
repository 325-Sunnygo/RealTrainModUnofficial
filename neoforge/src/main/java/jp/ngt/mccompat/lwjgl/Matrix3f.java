package jp.ngt.mccompat.lwjgl;

import java.nio.FloatBuffer;

/** LWJGL 2 の Matrix3f。計算は JOML */
@SuppressWarnings("unused")
public class Matrix3f {
    public float m00, m01, m02, m10, m11, m12, m20, m21, m22;

    public Matrix3f() { this.setIdentity(); }
    public Matrix3f(Matrix3f from) { this.load(from); }

    private org.joml.Matrix3f joml() { return new org.joml.Matrix3f(this.m00, this.m01, this.m02, this.m10, this.m11, this.m12, this.m20, this.m21, this.m22); }

    private Matrix3f assign(org.joml.Matrix3f m) {
        this.m00 = m.m00();
        this.m01 = m.m01();
        this.m02 = m.m02();
        this.m10 = m.m10();
        this.m11 = m.m11();
        this.m12 = m.m12();
        this.m20 = m.m20();
        this.m21 = m.m21();
        this.m22 = m.m22();
        return this;
    }

    private static Matrix3f put(Matrix3f to, org.joml.Matrix3f value) { return (to == null ? new Matrix3f() : to).assign(value); }

    public Matrix3f setIdentity() { return this.assign(new org.joml.Matrix3f()); }
    public Matrix3f setZero() { return this.assign(new org.joml.Matrix3f().zero()); }
    public Matrix3f load(Matrix3f from) { return this.assign(from.joml()); }
    public Matrix3f transpose() { return this.assign(this.joml().transpose()); }
    public Matrix3f transpose(Matrix3f to) { return put(to, this.joml().transpose()); }
    public Matrix3f negate() { return negate(this, this); }
    public Matrix3f negate(Matrix3f to) { return negate(this, to); }
    public float determinant() { return this.joml().determinant(); }

    /** 逆行列が無ければ null */
    public Matrix3f invert() { return invert(this, this); }

    public Matrix3f load(FloatBuffer from) {
        float[] v = new float[9];
        from.get(v);
        return this.assign(new org.joml.Matrix3f().set(v));
    }

    public Matrix3f loadTranspose(FloatBuffer from) { return this.load(from).transpose(); }

    public Matrix3f store(FloatBuffer to) {
        to.put(this.joml().get(new float[9]));
        return this;
    }

    public Matrix3f storeTranspose(FloatBuffer to) {
        to.put(this.joml().transpose().get(new float[9]));
        return this;
    }

    public static Matrix3f setIdentity(Matrix3f to) { return to.setIdentity(); }
    public static Matrix3f setZero(Matrix3f to) { return to.setZero(); }
    public static Matrix3f load(Matrix3f from, Matrix3f to) { return put(to, from.joml()); }
    public static Matrix3f transpose(Matrix3f from, Matrix3f to) { return put(to, from.joml().transpose()); }
    public static Matrix3f invert(Matrix3f from, Matrix3f to) { return from.determinant() == 0.0F ? null : put(to, from.joml().invert()); }
    public static Matrix3f negate(Matrix3f from, Matrix3f to) { return sub(new Matrix3f().setZero(), from, to); }
    public static Matrix3f add(Matrix3f a, Matrix3f b, Matrix3f to) { return put(to, a.joml().add(b.joml())); }
    public static Matrix3f sub(Matrix3f a, Matrix3f b, Matrix3f to) { return put(to, a.joml().sub(b.joml())); }
    public static Matrix3f mul(Matrix3f a, Matrix3f b, Matrix3f to) { return put(to, a.joml().mul(b.joml())); }

    public static Vector3f transform(Matrix3f m, Vector3f v, Vector3f to) {
        var r = m.joml().transform(new org.joml.Vector3f(v.x, v.y, v.z));
        return Vector.put(to, Vector3f::new, r.x, r.y, r.z);
    }

    @Override
    public String toString() { return this.joml().toString(); }
}
