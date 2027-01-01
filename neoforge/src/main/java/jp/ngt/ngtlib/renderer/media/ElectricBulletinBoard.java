package jp.ngt.ngtlib.renderer.media;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;

/** LED の電光掲示板 (1.12.2)。1 点が 1 つの四角 */
public class ElectricBulletinBoard extends MediaBase {
    private static final ResourceLocation TEXTURE = new ResourceLocation("ngtlib", "textures/ebb/electric_bulletin_board.png");

    private final String name;
    private int offsetU, offsetV, resolution = 16;
    private GIF source;
    private boolean loaded;

    public ElectricBulletinBoard(String par1) {
        this.name = par1;
    }

    public void setParameter(int resolution, int offsetU, int offsetV) {
        this.offsetU = offsetU;
        this.offsetV = offsetV;
        this.resolution = Math.max(1, resolution);
    }

    @Override
    public void render(float width, float height, boolean fitAspectRatio) {
        if (!this.loaded) {
            this.loaded = true;
            this.source = GIF.load(this.name);
        }
        if (this.source == null) {
            return;
        }
        NGTUtilClient.bindTexture(TEXTURE);
        var image = this.source.getImage(this.source.getCurrentFrameIndex());
        int sizeX = (int) (this.resolution * width), sizeY = (int) (this.resolution * height);
        float dot = 1.0F / this.resolution, hw = width * 0.5F, hh = height * 0.5F;
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        for (int u = 0; u < sizeX; u++) {
            float x = u * dot - hw;
            for (int v = 0; v < sizeY; v++) {
                float y = hh - v * dot;
                int color = image.getRGB(Math.floorMod(u + this.offsetU, this.source.width), Math.floorMod(v + this.offsetV, this.source.height)) & 0xFFFFFF;
                // 右半分が点いている絵
                float lit = color > 0 ? 0.5F : 0.0F;
                tessellator.setColorRGBA_I(color, 0xFF);
                tessellator.addVertexWithUV(x, y, 0.0F, lit, 0.0F);
                tessellator.addVertexWithUV(x, y - dot, 0.0F, lit, 1.0F);
                tessellator.addVertexWithUV(x + dot, y - dot, 0.0F, lit + 0.5F, 1.0F);
                tessellator.addVertexWithUV(x + dot, y, 0.0F, lit + 0.5F, 0.0F);
            }
        }
        tessellator.draw();
    }

    @Override
    public void exit() {
    }
}
