package jp.ngt.ngtlib.io;

import jp.ngt.mccompat.TextureUtil;
import jp.ngt.ngtlib.renderer.GL11Facade;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** 色と縮小画像 */
public final class NGTImage {
    public NGTImage() {
    }

    public static int[] getARGBFromInt(int argb) {
        return new int[]{argb >> 24, argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF};
    }

    public static int getIntFromARGB(int a, int r, int g, int b) {
        return a << 24 | r << 16 | g << 8 | b;
    }

    /** 明度 */
    public static int getColorValue(int argb) {
        int[] color = getARGBFromInt(argb);
        return Math.max(color[1], Math.max(color[2], color[3]));
    }

    /** 補色 */
    public static int getComplementaryColor(int argb) {
        int[] color = getARGBFromInt(argb);
        int sum = Math.max(color[1], Math.max(color[2], color[3])) + Math.min(color[1], Math.min(color[2], color[3]));
        return getIntFromARGB(color[0], sum - color[1], sum - color[2], sum - color[3]);
    }

    public static class Thumbnail {
        private final int glID;

        public Thumbnail(BufferedImage source, int width, int height) {
            BufferedImage small = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = small.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, width, height, null);
            graphics.dispose();
            this.glID = GL11Facade.glGenTextures();
            TextureUtil.func_110987_a(this.glID, small);
        }

        public void bindTexture() {
            GL11Facade.glBindTexture(GL11Facade.GL_TEXTURE_2D, this.glID);
        }

        public void deleteTexture() {
            GL11Facade.glDeleteTextures(this.glID);
        }
    }
}
