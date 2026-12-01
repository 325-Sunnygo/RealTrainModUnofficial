package jp.ngt.ngtlib.renderer.model;

/** jp.ngt.ngtlib.renderer.model.Material ( */
public class Material {
    public final byte id;
    public Object texture;

    public Material(Object texture) {
        this((byte) 0, texture);
    }

    public Material(byte id, Object texture) {
        this.id = id;
        this.texture = texture;
    }
}
