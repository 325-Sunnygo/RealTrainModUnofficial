package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.math.Vec3;
import net.minecraft.util.Mth;

/** 頂点 */
public final class Vertex implements Comparable<Vertex> {
    public float x, y, z;
    private final boolean low;

    private Vertex(float x, float y, float z, VecAccuracy accuracy) {
        this.low = accuracy == VecAccuracy.LOW;
        this.setVec(x, y, z);
    }

    public static Vertex create(float x, float y, float z, VecAccuracy accuracy) {
        return new Vertex(x, y, z, accuracy);
    }

    public static Vertex create(Vec3 vec, VecAccuracy accuracy) {
        return new Vertex((float) vec.getX(), (float) vec.getY(), (float) vec.getZ(), accuracy);
    }

    /** 長さ 0 は NaN のまま (本家) */
    static Vertex unit(double x, double y, double z, VecAccuracy accuracy) {
        double scale = 1.0D / Math.sqrt(x * x + y * y + z * z);
        return new Vertex((float) (x * scale), (float) (y * scale), (float) (z * scale), accuracy);
    }

    private float encode(float value) {
        return this.low ? (short) Mth.floor(value * 2000.0F) * 0.0005F : value;
    }

    public float getX() { return this.x; }
    public float getY() { return this.y; }
    public float getZ() { return this.z; }

    public void setVec(float x, float y, float z) {
        this.x = this.encode(x);
        this.y = this.encode(y);
        this.z = this.encode(z);
    }

    public Vertex add(Vertex vertex) {
        this.setVec(this.x + vertex.x, this.y + vertex.y, this.z + vertex.z);
        return this;
    }

    public Vertex expand(float scale) {
        this.setVec(this.x * scale, this.y * scale, this.z * scale);
        return this;
    }

    public void normalize() {
        Vertex unit = unit(this.x, this.y, this.z, VecAccuracy.MEDIUM);
        this.setVec(unit.x, unit.y, unit.z);
    }

    public Vertex copy(VecAccuracy accuracy) {
        return new Vertex(this.x, this.y, this.z, accuracy);
    }

    public Vec3 toVec() {
        return new Vec3(this.x, this.y, this.z);
    }

    @Override
    public boolean equals(Object object) {
        return object == this || object instanceof Vertex v && this.x == v.x && this.y == v.y && this.z == v.z;
    }

    @Override
    public int hashCode() {
        // -0 と 0 は等しい
        int hash = Float.floatToIntBits(this.x + 0.0F);
        hash = hash * 31 + Float.floatToIntBits(this.y + 0.0F);
        hash = (hash * 31 + Float.floatToIntBits(this.z + 0.0F)) * 0x9E3779B1;
        return hash ^ hash >>> 15;
    }

    /** x, y, z の順 */
    @Override
    public int compareTo(Vertex other) {
        int order = Float.compare(this.x, other.x);
        if (order == 0) order = Float.compare(this.y, other.y);
        return order != 0 ? order : Float.compare(this.z, other.z);
    }
}
