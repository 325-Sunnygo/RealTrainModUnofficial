package jp.ngt.ngtlib.renderer.model;

/** jp.ngt.ngtlib.renderer.model.TextureSet ( */
public class TextureSet {
    /** (1.12.2) */
    public boolean doLighting = true;

    public Material material;
    /** emissivetexture (***_light0/1/2.png) null */
    public jp.ngt.mccompat.ResourceLocation[] subTextures;
    /** α material */
    public boolean doAlphaBlend;
    public boolean lightOptionDeclared;

    public TextureSet(Material material) {
        this.material = material;
    }

    /** TextureSet(material, subTexturesSize, alpha, a */
    public TextureSet(Material material, int subTexturesSize, boolean doAlphaBlend, String... args) {
        this.material = material;
        this.doAlphaBlend = doAlphaBlend;
        this.lightOptionDeclared = subTexturesSize > 0;
        if (subTexturesSize <= 0) {
            return;
        }
        this.subTextures = new jp.ngt.mccompat.ResourceLocation[subTexturesSize];
        String base = texturePathOf(material);
        int dot = base == null ? -1 : base.indexOf(".png");
        for (int i = 0; i < subTexturesSize; i++) {
            if (args != null && i < args.length && args[i] != null) {
                this.subTextures[i] = new jp.ngt.mccompat.ResourceLocation(args[i]);
            } else if (dot >= 0) {
                this.subTextures[i] = new jp.ngt.mccompat.ResourceLocation(
                        new StringBuilder(base).insert(dot, "_light" + i).toString());
            }
        }
    }

    private static String texturePathOf(Material material) {
        Object tex = material == null ? null : material.texture;
        if (tex instanceof jp.ngt.mccompat.ResourceLocation rl) {
            return rl.func_110623_a();
        }
        if (tex instanceof net.minecraft.resources.ResourceLocation rl) {
            return rl.getPath();
        }
        return tex == null ? null : String.valueOf(tex);
    }
}
