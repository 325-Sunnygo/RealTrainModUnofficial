package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.ngtlib.renderer.GL11Facade;

import java.util.List;

/** 旧 Gui のうちオブジェクトが持つ描き方 */
public interface GuiDraw {
    /** 持っている奥行き */
    float depth();

    /** drawTexturedModalRect */
    default void func_73729_b(int x, int y, int u, int v, int width, int height) {
        quad(x, y, width, height, this.depth(), u / 256.0D, v / 256.0D, (u + width) / 256.0D, (v + height) / 256.0D);
    }

    default void func_175174_a(float x, float y, int u, int v, int width, int height) {
        quad(x, y, width, height, this.depth(), u / 256.0D, v / 256.0D, (u + width) / 256.0D, (v + height) / 256.0D);
    }

    /** drawTexturedModelRectFromIcon */
    default void func_94065_a(int x, int y, Object icon, int width, int height) {
        float[] uv = uv(icon);
        quad(x, y, width, height, this.depth(), uv[0], uv[1], uv[2], uv[3]);
    }

    default void func_175175_a(int x, int y, Object icon, int width, int height) { this.func_94065_a(x, y, icon, width, height); }

    static float[] uv(Object icon) {
        return icon instanceof net.minecraft.client.renderer.texture.TextureAtlasSprite s ? new float[]{s.getU0(), s.getV0(), s.getU1(), s.getV1()}
            : icon instanceof jp.ngt.mccompat.IconCompat i ? new float[]{i.func_94209_e(), i.func_94206_g(), i.func_94212_f(), i.func_94210_h()} : new float[]{0.0F, 0.0F, 1.0F, 1.0F};
    }

    /** drawHorizontalLine */
    default void func_73730_a(int x1, int x2, int y, int color) {
        Gui.func_73734_a(Math.min(x1, x2), y, Math.max(x1, x2) + 1, y + 1, color);
    }

    /** drawVerticalLine */
    default void func_73728_b(int x, int y1, int y2, int color) {
        Gui.func_73734_a(x, Math.min(y1, y2) + 1, x + 1, Math.max(y1, y2), color);
    }

    /** drawString */
    default void func_73731_b(Object font, String text, int x, int y, int color) {
        Minecraft.func_71410_x().field_71466_p.func_78261_a(text, x, y, color);
    }

    /** drawCenteredString */
    default void func_73732_a(Object font, String text, int x, int y, int color) {
        this.func_73731_b(font, text, x - Minecraft.func_71410_x().field_71466_p.func_78256_a(text) / 2, y, color);
    }

    /** drawGradientRect */
    default void func_73733_a(int left, int top, int right, int bottom, int upper, int lower) {
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        GL11Facade.glShadeModel(GL11Facade.GL_SMOOTH);
        GL11Facade.glBegin(GL11Facade.GL_QUADS);
        color(upper);
        GL11Facade.glVertex3f(right, top, this.depth());
        GL11Facade.glVertex3f(left, top, this.depth());
        color(lower);
        GL11Facade.glVertex3f(left, bottom, this.depth());
        GL11Facade.glVertex3f(right, bottom, this.depth());
        GL11Facade.glEnd();
        GL11Facade.glShadeModel(GL11Facade.GL_FLAT);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
    }

    private static void color(int argb) {
        GL11Facade.glColor4f((argb >> 16 & 255) / 255.0D, (argb >> 8 & 255) / 255.0D, (argb & 255) / 255.0D, (argb >>> 24) / 255.0D);
    }

    static void quad(double x, double y, double width, double height, double z, double u0, double v0, double u1, double v1) {
        GL11Facade.glBegin(GL11Facade.GL_QUADS);
        GL11Facade.glTexCoord2f(u0, v1);
        GL11Facade.glVertex3f(x, y + height, z);
        GL11Facade.glTexCoord2f(u1, v1);
        GL11Facade.glVertex3f(x + width, y + height, z);
        GL11Facade.glTexCoord2f(u1, v0);
        GL11Facade.glVertex3f(x + width, y, z);
        GL11Facade.glTexCoord2f(u0, v0);
        GL11Facade.glVertex3f(x, y, z);
        GL11Facade.glEnd();
    }

    /** 吹き出し。width, height は画面の大きさ */
    default void tooltip(List<?> lines, int x, int y, int width, int height) {
        if (lines.isEmpty()) {
            return;
        }
        var font = Minecraft.func_71410_x().field_71466_p;
        int w = lines.stream().mapToInt(line -> font.func_78256_a(String.valueOf(line))).max().orElse(0);
        int h = lines.size() > 1 ? 8 + 2 + (lines.size() - 1) * 10 : 8;
        int left = x + 12 + w > width ? x - 16 - w : x + 12;
        int top = Math.min(y - 12, height - h - 6);
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        int back = 0xF0100010, edge = 0x505000FF, edgeEnd = 0x5028007F;
        this.func_73733_a(left - 3, top - 4, left + w + 3, top - 3, back, back);
        this.func_73733_a(left - 3, top + h + 3, left + w + 3, top + h + 4, back, back);
        this.func_73733_a(left - 3, top - 3, left + w + 3, top + h + 3, back, back);
        this.func_73733_a(left - 4, top - 3, left - 3, top + h + 3, back, back);
        this.func_73733_a(left + w + 3, top - 3, left + w + 4, top + h + 3, back, back);
        this.func_73733_a(left - 3, top - 2, left - 2, top + h + 2, edge, edgeEnd);
        this.func_73733_a(left + w + 2, top - 2, left + w + 3, top + h + 2, edge, edgeEnd);
        this.func_73733_a(left - 3, top - 3, left + w + 3, top - 2, edge, edge);
        this.func_73733_a(left - 3, top + h + 2, left + w + 3, top + h + 3, edgeEnd, edgeEnd);
        int line = top;
        for (int i = 0; i < lines.size(); i++) {
            font.func_78261_a(String.valueOf(lines.get(i)), left, line, -1);
            line += i == 0 ? 12 : 10;
        }
        GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
    }
}
