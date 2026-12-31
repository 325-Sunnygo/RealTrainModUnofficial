package jp.ngt.ngtlib.renderer.model;

/** UV */
public final class TextureCoordinate {
    private final float u, v;
    private final VecAccuracy accuracy;

    private TextureCoordinate(float u, float v, VecAccuracy accuracy) {
        this.accuracy = accuracy;
        this.u = this.encode(u);
        this.v = this.encode(v);
    }

    public static TextureCoordinate create(float u, float v, VecAccuracy accuracy) {
        return new TextureCoordinate(u, v, accuracy);
    }

    private float encode(float value) {
        return this.accuracy == VecAccuracy.LOW ? (short) (value * 2000.0F) * 0.0005F : value;
    }

    public float getU() { return this.u; }
    public float getV() { return this.v; }

    public TextureCoordinate copy() {
        return new TextureCoordinate(this.u, this.v, this.accuracy);
    }
}
