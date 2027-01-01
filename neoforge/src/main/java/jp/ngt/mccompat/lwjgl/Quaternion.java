package jp.ngt.mccompat.lwjgl;

/** LWJGL 2 の Quaternion */
@SuppressWarnings("unused")
public class Quaternion extends Vector {
    public float x;
    public float y;
    public float z;
    public float w;

    public Quaternion() { this.w = 1.0F; }
    public Quaternion(float x, float y, float z, float w) { this.assign(x, y, z, w); }
    public Quaternion(Vector from) { this.assign(from.values()); }

    @Override
    float[] values() { return new float[]{this.x, this.y, this.z, this.w}; }

    @Override
    void assign(float... v) {
        this.x = v[0];
        this.y = v[1];
        this.z = v[2];
        this.w = v[3];
    }

    public void set(float x, float y) { this.x = x; this.y = y; }
    public void set(float x, float y, float z) { this.set(x, y); this.z = z; }
    public void set(float x, float y, float z, float w) { this.assign(x, y, z, w); }
    public Quaternion set(Quaternion from) { this.assign(from.values()); return this; }
    public float getX() { return this.x; }
    public void setX(float value) { this.x = value; }
    public float getY() { return this.y; }
    public void setY(float value) { this.y = value; }
    public float getZ() { return this.z; }
    public void setZ(float value) { this.z = value; }
    public float getW() { return this.w; }
    public void setW(float value) { this.w = value; }
    public Quaternion negate(Quaternion to) { return put(to, Quaternion::new, -this.x, -this.y, -this.z, -this.w); }
    public Quaternion normalise(Quaternion to) { return (Quaternion) put(to, Quaternion::new, this.values()).normalise(); }
    public static float dot(Quaternion a, Quaternion b) { return Vector.dot(a, b); }

    public Quaternion setIdentity() { return setIdentity(this); }
    public Quaternion setFromMatrix(Matrix4f from) { return setFromMatrix(from, this); }
    public Quaternion setFromMatrix(Matrix3f from) { return setFromMatrix(from, this); }

    /** xyz が軸、w が角度 [rad] */
    public void setFromAxisAngle(Vector4f turn) {
        float length = (float) Math.sqrt(turn.x * turn.x + turn.y * turn.y + turn.z * turn.z);
        float sin = (float) (Math.sin(0.5D * turn.w) / length);
        this.assign(turn.x * sin, turn.y * sin, turn.z * sin, (float) Math.cos(0.5D * turn.w));
    }

    public static Quaternion setIdentity(Quaternion to) { return put(to, Quaternion::new, 0.0F, 0.0F, 0.0F, 1.0F); }
    public static Quaternion normalise(Quaternion from, Quaternion to) { return from.normalise(to); }
    public static Quaternion negate(Quaternion from, Quaternion to) { return put(to, Quaternion::new, -from.x, -from.y, -from.z, from.w); }
    public static Quaternion scale(float value, Quaternion from, Quaternion to) { return put(to, Quaternion::new, from.x * value, from.y * value, from.z * value, from.w * value); }

    public static Quaternion mul(Quaternion a, Quaternion b, Quaternion to) {
        return put(to, Quaternion::new, a.x * b.w + a.w * b.x + a.y * b.z - a.z * b.y, a.y * b.w + a.w * b.y + a.z * b.x - a.x * b.z,
            a.z * b.w + a.w * b.z + a.x * b.y - a.y * b.x, a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z);
    }

    public static Quaternion mulInverse(Quaternion a, Quaternion b, Quaternion to) {
        float n = b.lengthSquared();
        float s = n == 0.0F ? n : 1.0F / n;
        return mul(a, new Quaternion(-b.x * s, -b.y * s, -b.z * s, b.w * s), to);
    }

    public static Quaternion setFromMatrix(Matrix4f m, Quaternion to) { return from(to, m.m00, m.m01, m.m02, m.m10, m.m11, m.m12, m.m20, m.m21, m.m22); }
    public static Quaternion setFromMatrix(Matrix3f m, Quaternion to) { return from(to, m.m00, m.m01, m.m02, m.m10, m.m11, m.m12, m.m20, m.m21, m.m22); }

    private static Quaternion from(Quaternion to, float m00, float m01, float m02, float m10, float m11, float m12, float m20, float m21, float m22) {
        float trace = m00 + m11 + m22;
        if (trace >= 0.0F) {
            float s = (float) Math.sqrt(trace + 1.0D), h = 0.5F / s;
            return put(to, Quaternion::new, (m21 - m12) * h, (m02 - m20) * h, (m10 - m01) * h, s * 0.5F);
        }
        float max = Math.max(Math.max(m00, m11), m22);
        if (max == m00) {
            float s = (float) Math.sqrt(m00 - (m11 + m22) + 1.0D), h = 0.5F / s;
            return put(to, Quaternion::new, s * 0.5F, (m01 + m10) * h, (m20 + m02) * h, (m21 - m12) * h);
        }
        if (max == m11) {
            float s = (float) Math.sqrt(m11 - (m22 + m00) + 1.0D), h = 0.5F / s;
            return put(to, Quaternion::new, (m01 + m10) * h, s * 0.5F, (m12 + m21) * h, (m02 - m20) * h);
        }
        float s = (float) Math.sqrt(m22 - (m00 + m11) + 1.0D), h = 0.5F / s;
        return put(to, Quaternion::new, (m20 + m02) * h, (m12 + m21) * h, s * 0.5F, (m10 - m01) * h);
    }
}
