package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;

import java.awt.image.BufferedImage;

/** 1 枚の絵として映す物 (1.12.2) */
public abstract class ImageBase extends MediaBase {
    private final float[] uv = {0.0F, 0.0F, 1.0F, 1.0F};

    /** まだ無ければ null */
    public abstract BufferedImage getImage();

    public abstract int getTextureId();

    public void setUV(float minU, float minV, float maxU, float maxV) {
        this.uv[0] = minU;
        this.uv[1] = minV;
        this.uv[2] = maxU;
        this.uv[3] = maxV;
    }

    @Override
    public void render(float width, float height, boolean fitAspectRatio) {
        BufferedImage image = this.getImage();
        if (image != null) {
            this.renderImage(width, height, fitAspectRatio, image);
        }
    }

    @Override
    public void exit() {
    }

    protected void renderImage(float width, float height, boolean fitAspectRatio, BufferedImage image) {
        this.bindTexture(this.getTextureId());
        float hw = width * 0.5F, hh = height * 0.5F;
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-hw, hh, 0.0F, this.uv[0], this.uv[1]);
        tessellator.addVertexWithUV(-hw, -hh, 0.0F, this.uv[0], this.uv[3]);
        tessellator.addVertexWithUV(hw, -hh, 0.0F, this.uv[2], this.uv[3]);
        tessellator.addVertexWithUV(hw, hh, 0.0F, this.uv[2], this.uv[1]);
        tessellator.draw();
    }

    /** 新しい番号で絵を登録する */
    protected static int upload(BufferedImage image) {
        return jp.ngt.mccompat.TextureUtil.func_110987_a(GL11Facade.glGenTextures(), image);
    }
}
