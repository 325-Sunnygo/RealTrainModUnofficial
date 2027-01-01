package jp.ngt.mccompat;

import java.awt.image.BufferedImage;

/** 旧 DynamicTexture */
public class DynamicTexture {
    private final int handle = TextureUtil.func_110996_a();
    private final int width, height;
    private final int[] data;

    public DynamicTexture(BufferedImage image) {
        this(image.getWidth(), image.getHeight());
        image.getRGB(0, 0, this.width, this.height, this.data, 0, this.width);
        this.func_110564_a();
    }

    public DynamicTexture(int width, int height) {
        this.width = width;
        this.height = height;
        this.data = new int[width * height];
    }

    /** getTextureData。書き換えたら updateDynamicTexture */
    public int[] func_110565_c() { return this.data; }

    /** updateDynamicTexture */
    public void func_110564_a() { TextureUtil.upload(this.handle, this.width, this.height, this.data); }

    /** loadTexture */
    public void func_110551_a(Object resources) { }

    /** getGlTextureId, deleteGlTexture */
    public int func_110552_b() { return this.handle; }

    public void func_147631_c() { TextureUtil.func_147942_a(this.handle); }

    public void func_174936_b(boolean blur, boolean mipmap) {
        var texture = TextureUtil.nativeTexture(this.handle);
        if (texture != null) {
            texture.setFilter(blur, false);
        }
    }

    public net.minecraft.resources.ResourceLocation location() {
        if (TextureUtil.getTexture(this.handle) == null) {
            this.func_110564_a();
        }
        return TextureUtil.getTexture(this.handle);
    }
}
