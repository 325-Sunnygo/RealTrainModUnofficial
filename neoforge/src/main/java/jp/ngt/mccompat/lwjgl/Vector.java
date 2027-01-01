package jp.ngt.mccompat.lwjgl;

import java.nio.FloatBuffer;

/** LWJGL 2 の Vector */
@SuppressWarnings("unused")
public abstract class Vector {
    abstract float[] values();

    abstract void assign(float... values);

    /** to が null なら新しく作る */
    static <T extends Vector> T put(T to, java.util.function.Supplier<T> maker, float... values) {
        T target = to == null ? maker.get() : to;
        target.assign(values);
        return target;
    }

    static float dot(Vector a, Vector b) {
        float[] p = a.values(), q = b.values();
        float sum = 0;
        for (int i = 0; i < p.length; i++) sum += p[i] * q[i];
        return sum;
    }

    static float angle(Vector a, Vector b) { return (float) Math.acos(Math.clamp(dot(a, b) / (a.length() * b.length()), -1.0F, 1.0F)); }

    public float lengthSquared() { return dot(this, this); }
    public final float length() { return (float) Math.sqrt(this.lengthSquared()); }
    public Vector negate() { return this.scale(-1.0F); }

    public Vector scale(float value) {
        float[] v = this.values();
        for (int i = 0; i < v.length; i++) v[i] *= value;
        this.assign(v);
        return this;
    }

    public final Vector normalise() {
        float length = this.length();
        if (length == 0.0F) throw new IllegalStateException("Zero length vector");
        return this.scale(1.0F / length);
    }

    public Vector load(FloatBuffer from) {
        float[] v = this.values();
        from.get(v);
        this.assign(v);
        return this;
    }

    public Vector store(FloatBuffer to) {
        to.put(this.values());
        return this;
    }

    @Override
    public boolean equals(Object other) { return other != null && other.getClass() == this.getClass() && java.util.Arrays.equals(((Vector) other).values(), this.values()); }

    @Override
    public int hashCode() { return java.util.Arrays.hashCode(this.values()); }

    @Override
    public String toString() { return this.getClass().getSimpleName() + java.util.Arrays.toString(this.values()); }
}
