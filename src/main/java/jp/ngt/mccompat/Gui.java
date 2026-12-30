package jp.ngt.mccompat;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** The instantiable 1.7.10 Gui drawing helper, disti… */
public class Gui {
    public float zLevel;

    public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
        func_73729_b(x, y, u, v, width, height);
    }

    public void func_73729_b(int x, int y, int u, int v, int width, int height) {
        GL11Facade.glBegin(GL11Facade.GL_QUADS);
        GL11Facade.glTexCoord2f(u / 256.0, (v + height) / 256.0);
        GL11Facade.glVertex3f(x, y + height, zLevel);
        GL11Facade.glTexCoord2f((u + width) / 256.0, (v + height) / 256.0);
        GL11Facade.glVertex3f(x + width, y + height, zLevel);
        GL11Facade.glTexCoord2f((u + width) / 256.0, v / 256.0);
        GL11Facade.glVertex3f(x + width, y, zLevel);
        GL11Facade.glTexCoord2f(u / 256.0, v / 256.0);
        GL11Facade.glVertex3f(x, y, zLevel);
        GL11Facade.glEnd();
    }

    /** drawRect */
    public static void func_73734_a(int left, int top, int right, int bottom, int color) {
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        GL11Facade.glColor4f((color >> 16 & 255) / 255.0D, (color >> 8 & 255) / 255.0D, (color & 255) / 255.0D, (color >>> 24) / 255.0D);
        GL11Facade.glBegin(GL11Facade.GL_QUADS);
        GL11Facade.glVertex3f(Math.min(left, right), Math.max(top, bottom), 0.0D);
        GL11Facade.glVertex3f(Math.max(left, right), Math.max(top, bottom), 0.0D);
        GL11Facade.glVertex3f(Math.max(left, right), Math.min(top, bottom), 0.0D);
        GL11Facade.glVertex3f(Math.min(left, right), Math.min(top, bottom), 0.0D);
        GL11Facade.glEnd();
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
    }

    /** drawHorizontalLine / drawVerticalLine */
    public void func_73730_a(int x1, int x2, int y, int color) { func_73734_a(Math.min(x1, x2), y, Math.max(x1, x2) + 1, y + 1, color); }

    public void func_73728_b(int x, int y1, int y2, int color) { func_73734_a(x, Math.min(y1, y2) + 1, x + 1, Math.max(y1, y2), color); }

    /** drawString / drawCenteredString */
    public void func_73731_b(Object font, String text, int x, int y, int color) { Minecraft.func_71410_x().field_71466_p.func_78261_a(text, x, y, color); }

    public void func_73732_a(Object font, String text, int x, int y, int color) {
        func_73731_b(font, text, x - Minecraft.func_71410_x().field_71466_p.func_78256_a(text) / 2, y, color);
    }

    /** drawModalRectWithCustomSizedTexture / drawScaledCustomSizeModalRect */
    public static void func_146110_a(int x, int y, float u, float v, int width, int height, float textureWidth, float textureHeight) {
        func_152125_a(x, y, u, v, width, height, width, height, textureWidth, textureHeight);
    }

    public static void func_152125_a(int x, int y, float u, float v, int uWidth, int vHeight, int width, int height, float tileWidth, float tileHeight) {
        GL11Facade.glBegin(GL11Facade.GL_QUADS);
        GL11Facade.glTexCoord2f(u / tileWidth, (v + vHeight) / tileHeight);
        GL11Facade.glVertex3f(x, y + height, 0.0D);
        GL11Facade.glTexCoord2f((u + uWidth) / tileWidth, (v + vHeight) / tileHeight);
        GL11Facade.glVertex3f(x + width, y + height, 0.0D);
        GL11Facade.glTexCoord2f((u + uWidth) / tileWidth, v / tileHeight);
        GL11Facade.glVertex3f(x + width, y, 0.0D);
        GL11Facade.glTexCoord2f(u / tileWidth, v / tileHeight);
        GL11Facade.glVertex3f(x, y, 0.0D);
        GL11Facade.glEnd();
    }
}
