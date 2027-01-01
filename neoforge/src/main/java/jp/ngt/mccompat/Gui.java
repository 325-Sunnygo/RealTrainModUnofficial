package jp.ngt.mccompat;

import jp.ngt.mccompat.gui.GuiDraw;
import jp.ngt.ngtlib.renderer.GL11Facade;

/** 旧 Gui */
public class Gui implements GuiDraw {
    /** statIcons, icons, optionsBackground */
    public static final ResourceLocation field_110323_l = new ResourceLocation("textures/gui/container/stats_icons.png");
    public static final ResourceLocation field_110324_m = new ResourceLocation("textures/gui/icons.png");
    public static final ResourceLocation field_110325_k = new ResourceLocation("textures/gui/options_background.png");

    /** zLevel */
    public float field_73735_i;

    @Override
    public float depth() {
        return this.field_73735_i;
    }

    public void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
        this.func_73729_b(x, y, u, v, width, height);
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
