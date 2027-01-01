package jp.ngt.mccompat.lwjgl;

import java.nio.FloatBuffer;

/** LWJGL 2 の Matrix4f。計算は JOML */
@SuppressWarnings("unused")
public class Matrix4f {
    public float m00, m01, m02, m03, m10, m11, m12, m13, m20, m21, m22, m23, m30, m31, m32, m33;

    public Matrix4f() { this.setIdentity(); }
    public Matrix4f(Matrix4f from) { this.load(from); }

    public org.joml.Matrix4f joml() { return new org.joml.Matrix4f(this.m00, this.m01, this.m02, this.m03, this.m10, this.m11, this.m12, this.m13, this.m20, this.m21, this.m22, this.m23, this.m30, this.m31, this.m32, this.m33); }

    private Matrix4f assign(org.joml.Matrix4f m) {
        this.m00 = m.m00();
        this.m01 = m.m01();
        this.m02 = m.m02();
        this.m03 = m.m03();
        this.m10 = m.m10();
        this.m11 = m.m11();
        this.m12 = m.m12();
        this.m13 = m.m13();
        this.m20 = m.m20();
        this.m21 = m.m21();
        this.m22 = m.m22();
        this.m23 = m.m23();
        this.m30 = m.m30();
        this.m31 = m.m31();
        this.m32 = m.m32();
        this.m33 = m.m33();
        return this;
    }

    private static Matrix4f put(Matrix4f to, org.joml.Matrix4f value) { return (to == null ? new Matrix4f() : to).assign(value); }

    public Matrix4f setIdentity() { return this.assign(new org.joml.Matrix4f()); }
    public Matrix4f setZero() { return this.assign(new org.joml.Matrix4f().zero()); }
    public Matrix4f load(Matrix4f from) { return this.assign(from.joml()); }
    public Matrix4f transpose() { return this.assign(this.joml().transpose()); }
    public Matrix4f transpose(Matrix4f to) { return put(to, this.joml().transpose()); }
    public Matrix4f negate() { return negate(this, this); }
    public Matrix4f negate(Matrix4f to) { return negate(this, to); }
    public float determinant() { return this.joml().determinant(); }

    /** 逆行列が無ければ null */
    public Matrix4f invert() { return invert(this, this); }

    public Matrix4f load(FloatBuffer from) {
        float[] v = new float[16];
        from.get(v);
        return this.assign(new org.joml.Matrix4f().set(v));
    }

    public Matrix4f loadTranspose(FloatBuffer from) { return this.load(from).transpose(); }

    public Matrix4f store(FloatBuffer to) {
        to.put(this.joml().get(new float[16]));
        return this;
    }

    public Matrix4f storeTranspose(FloatBuffer to) {
        to.put(this.joml().transpose().get(new float[16]));
        return this;
    }

    public static Matrix4f setIdentity(Matrix4f to) { return to.setIdentity(); }
    public static Matrix4f setZero(Matrix4f to) { return to.setZero(); }
    public static Matrix4f load(Matrix4f from, Matrix4f to) { return put(to, from.joml()); }
    public static Matrix4f transpose(Matrix4f from, Matrix4f to) { return put(to, from.joml().transpose()); }
    public static Matrix4f invert(Matrix4f from, Matrix4f to) { return from.determinant() == 0.0F ? null : put(to, from.joml().invert()); }
    public static Matrix4f negate(Matrix4f from, Matrix4f to) { return sub(new Matrix4f().setZero(), from, to); }
    public static Matrix4f add(Matrix4f a, Matrix4f b, Matrix4f to) { return put(to, a.joml().add(b.joml())); }
    public static Matrix4f sub(Matrix4f a, Matrix4f b, Matrix4f to) { return put(to, a.joml().sub(b.joml())); }
    public static Matrix4f mul(Matrix4f a, Matrix4f b, Matrix4f to) { return put(to, a.joml().mul(b.joml())); }

    public static Vector4f transform(Matrix4f m, Vector4f v, Vector4f to) {
        var r = m.joml().transform(new org.joml.Vector4f(v.x, v.y, v.z, v.w));
        return Vector.put(to, Vector4f::new, r.x, r.y, r.z, r.w);
    }

    /** 左上の 3x3 */
    public Matrix4f store3f(FloatBuffer to) {
        to.put(new float[]{this.m00, this.m01, this.m02, this.m10, this.m11, this.m12, this.m20, this.m21, this.m22});
        return this;
    }

    public Matrix4f translate(Vector2f v) { return translate(v, this, this); }
    public Matrix4f translate(Vector3f v) { return translate(v, this, this); }
    public Matrix4f translate(Vector2f v, Matrix4f to) { return translate(v, this, to); }
    public Matrix4f translate(Vector3f v, Matrix4f to) { return translate(v, this, to); }
    public Matrix4f scale(Vector3f v) { return scale(v, this, this); }
    public Matrix4f rotate(float angle, Vector3f axis) { return rotate(angle, axis, this, this); }
    public Matrix4f rotate(float angle, Vector3f axis, Matrix4f to) { return rotate(angle, axis, this, to); }

    public static Matrix4f translate(Vector2f v, Matrix4f from, Matrix4f to) { return put(to, from.joml().translate(v.x, v.y, 0.0F)); }
    public static Matrix4f translate(Vector3f v, Matrix4f from, Matrix4f to) { return put(to, from.joml().translate(v.x, v.y, v.z)); }
    public static Matrix4f scale(Vector3f v, Matrix4f from, Matrix4f to) { return put(to, from.joml().scale(v.x, v.y, v.z)); }
    /** angle: rad */
    public static Matrix4f rotate(float angle, Vector3f axis, Matrix4f from, Matrix4f to) { return put(to, from.joml().rotate(angle, axis.x, axis.y, axis.z)); }

    @Override
    public String toString() { return this.joml().toString(); }
}
