package jp.ngt.mccompat.lwjgl;

/** LWJGL 2 の Vector4f */
@SuppressWarnings("unused")
public class Vector4f extends Vector {
    public float x;
    public float y;
    public float z;
    public float w;

    public Vector4f() { }
    public Vector4f(float x, float y, float z, float w) { this.assign(x, y, z, w); }
    public Vector4f(Vector4f from) { this.assign(from.values()); }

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
    public Vector4f set(Vector4f from) { this.assign(from.values()); return this; }
    public float getX() { return this.x; }
    public void setX(float value) { this.x = value; }
    public float getY() { return this.y; }
    public void setY(float value) { this.y = value; }
    public float getZ() { return this.z; }
    public void setZ(float value) { this.z = value; }
    public float getW() { return this.w; }
    public void setW(float value) { this.w = value; }
    public Vector4f negate(Vector4f to) { return put(to, Vector4f::new, -this.x, -this.y, -this.z, -this.w); }
    public Vector4f normalise(Vector4f to) { return (Vector4f) put(to, Vector4f::new, this.values()).normalise(); }
    public Vector4f translate(float x, float y, float z, float w) { this.assign(this.x + x, this.y + y, this.z + z, this.w + w); return this; }

    public static Vector4f add(Vector4f a, Vector4f b, Vector4f to) { return put(to, Vector4f::new, a.x + b.x, a.y + b.y, a.z + b.z, a.w + b.w); }
    public static Vector4f sub(Vector4f a, Vector4f b, Vector4f to) { return put(to, Vector4f::new, a.x - b.x, a.y - b.y, a.z - b.z, a.w - b.w); }
    public static float angle(Vector4f a, Vector4f b) { return Vector.angle(a, b); }
    public static float dot(Vector4f a, Vector4f b) { return Vector.dot(a, b); }
}
