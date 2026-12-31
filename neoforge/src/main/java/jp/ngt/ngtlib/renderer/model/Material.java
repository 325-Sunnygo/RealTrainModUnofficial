package jp.ngt.ngtlib.renderer.model;

import jp.ngt.mccompat.ResourceLocation;

/** 材質 */
public final class Material {
    public final byte id;
    public final ResourceLocation texture;

    public Material(byte id, ResourceLocation texture) {
        this.id = id;
        this.texture = texture;
    }
}
