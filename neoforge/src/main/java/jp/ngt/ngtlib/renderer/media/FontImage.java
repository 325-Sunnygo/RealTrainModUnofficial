package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.renderer.NGTTessellator;

import java.awt.Font;
import java.awt.image.BufferedImage;

/** 文字の絵 (1.12.2)。絵は看板の文字と共有する */
public class FontImage {
    private final String text, font;
    private final int style, color, size;
    private final boolean client;
    private int width;

    private FontImage(String text, String font, int style, int color, int size, boolean client) {
        this.text = text;
        this.font = font;
        this.style = style;
        this.color = color;
        this.size = size;
        this.client = client;
    }

    public static FontImage create(String text, String font, int style, int color, int size, boolean isClient) {
        return new FontImage(text, font, style, color, size, isClient);
    }

    public String getText() {
        return this.text;
    }

    public String getFont() {
        return this.font;
    }

    public int getStyle() {
        return this.style;
    }

    public int getColor() {
        return this.color;
    }

    public int getHeight() {
        return this.size;
    }

    public int getWidth() {
        if (this.width <= 0) {
            var graphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
            this.width = Math.max(1, graphics.getFontMetrics(new Font(this.font, this.style, this.size)).stringWidth(this.text));
            graphics.dispose();
        }
        return this.width;
    }

    public void render(float x, float y, float z, float w, float h, float minU, float minV, float maxU, float maxV) {
        if (!this.client) {
            return;
        }
        this.bindTexture();
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x + w, y + h, z, maxU, maxV);
        tessellator.addVertexWithUV(x + w, y, z, maxU, minV);
        tessellator.addVertexWithUV(x, y, z, minU, minV);
        tessellator.addVertexWithUV(x, y + h, z, minU, maxV);
        tessellator.draw();
    }

    protected void bindTexture() {
        jp.ngt.ngtlib.util.NGTUtilClient.bindTexture(com.portofino.realtrainmodunofficial.client.signboard.FontImage
            .create(this.text, this.font, this.style, this.color, this.size).getTexture());
    }
}
