package jp.ngt.ngtlib.renderer.model;

import jp.ngt.mccompat.ResourceLocation;

/** 材質と灯の画像 */
public class TextureSet {
    public final Material material;
    /** 無ければ null */
    public final ResourceLocation[] subTextures;
    public final boolean doAlphaBlend;
    /** 1.12.2 */
    public final boolean doLighting;

    public TextureSet(Material material, int subTexturesSize, boolean alpha, String... names) {
        this(material, subTexturesSize, alpha, subTexturesSize > 0, names);
    }

    public TextureSet(Material material, int subTexturesSize, boolean alpha, boolean light, String... names) {
        this.material = material;
        this.doAlphaBlend = alpha;
        this.doLighting = light;
        this.subTextures = subTexturesSize > 0 ? new ResourceLocation[subTexturesSize] : null;
        for (int i = 0; i < subTexturesSize; i++) {
            this.subTextures[i] = new ResourceLocation(names.length > 0 ? names[i] : numbered(material.texture.getResourcePath(), i));
        }
    }

    /** xxx.png → xxx_light0.png */
    private static String numbered(String path, int index) {
        return new StringBuilder(path).insert(path.indexOf(".png"), "_light" + index).toString();
    }

    /** このパスで貼る画像。描かないなら null */
    public ResourceLocation texture(int pass) {
        if (pass == 0 || pass == 1 && this.doAlphaBlend) return this.material.texture;
        if (pass < 2) return null;
        if (this.subTextures == null) return this.doLighting ? this.material.texture : null;
        return pass - 2 < this.subTextures.length ? this.subTextures[pass - 2] : null;
    }
}
