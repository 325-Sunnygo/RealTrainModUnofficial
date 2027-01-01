package jp.ngt.mccompat.lwjgl;

/** LWJGL 2 の Vector2f */
@SuppressWarnings("unused")
public class Vector2f extends Vector {
    public float x;
    public float y;

    public Vector2f() { }
    public Vector2f(float x, float y) { this.assign(x, y); }
    public Vector2f(Vector2f from) { this.assign(from.values()); }

    @Override
    float[] values() { return new float[]{this.x, this.y}; }

    @Override
    void assign(float... v) {
        this.x = v[0];
        this.y = v[1];
    }

    public void set(float x, float y) { this.assign(x, y); }
    public Vector2f set(Vector2f from) { this.assign(from.values()); return this; }
    public float getX() { return this.x; }
    public void setX(float value) { this.x = value; }
    public float getY() { return this.y; }
    public void setY(float value) { this.y = value; }
    public Vector2f negate(Vector2f to) { return put(to, Vector2f::new, -this.x, -this.y); }
    public Vector2f normalise(Vector2f to) { return (Vector2f) put(to, Vector2f::new, this.values()).normalise(); }
    public Vector2f translate(float x, float y) { this.assign(this.x + x, this.y + y); return this; }

    public static Vector2f add(Vector2f a, Vector2f b, Vector2f to) { return put(to, Vector2f::new, a.x + b.x, a.y + b.y); }
    public static Vector2f sub(Vector2f a, Vector2f b, Vector2f to) { return put(to, Vector2f::new, a.x - b.x, a.y - b.y); }
    public static float angle(Vector2f a, Vector2f b) { return Vector.angle(a, b); }
    public static float dot(Vector2f a, Vector2f b) { return Vector.dot(a, b); }
}
