package jp.ngt.mccompat.lwjgl;

/** LWJGL 2 の Vector3f */
@SuppressWarnings("unused")
public class Vector3f extends Vector {
    public float x;
    public float y;
    public float z;

    public Vector3f() { }
    public Vector3f(float x, float y, float z) { this.assign(x, y, z); }
    public Vector3f(Vector3f from) { this.assign(from.values()); }

    @Override
    float[] values() { return new float[]{this.x, this.y, this.z}; }

    @Override
    void assign(float... v) {
        this.x = v[0];
        this.y = v[1];
        this.z = v[2];
    }

    public void set(float x, float y) { this.x = x; this.y = y; }
    public void set(float x, float y, float z) { this.assign(x, y, z); }
    public Vector3f set(Vector3f from) { this.assign(from.values()); return this; }
    public float getX() { return this.x; }
    public void setX(float value) { this.x = value; }
    public float getY() { return this.y; }
    public void setY(float value) { this.y = value; }
    public float getZ() { return this.z; }
    public void setZ(float value) { this.z = value; }
    public Vector3f negate(Vector3f to) { return put(to, Vector3f::new, -this.x, -this.y, -this.z); }
    public Vector3f normalise(Vector3f to) { return (Vector3f) put(to, Vector3f::new, this.values()).normalise(); }
    public Vector3f translate(float x, float y, float z) { this.assign(this.x + x, this.y + y, this.z + z); return this; }

    public static Vector3f add(Vector3f a, Vector3f b, Vector3f to) { return put(to, Vector3f::new, a.x + b.x, a.y + b.y, a.z + b.z); }
    public static Vector3f sub(Vector3f a, Vector3f b, Vector3f to) { return put(to, Vector3f::new, a.x - b.x, a.y - b.y, a.z - b.z); }
    public static float angle(Vector3f a, Vector3f b) { return Vector.angle(a, b); }
    public static float dot(Vector3f a, Vector3f b) { return Vector.dot(a, b); }

    public static Vector3f cross(Vector3f a, Vector3f b, Vector3f to) {
        return put(to, Vector3f::new, a.y * b.z - a.z * b.y, b.x * a.z - b.z * a.x, a.x * b.y - a.y * b.x);
    }
}
