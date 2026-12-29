package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;

/**
 * 1.12.2 net.minecraft.client.renderer.GlStateManager 互換クラス。
 * すべての状態変更を GL11Facade 経由で GLRecorder / LegacyRenderState へ接続する。
 */
public final class GlStateManagerCompat {
    private GlStateManagerCompat() {}

    public static void pushMatrix() { GL11Facade.glPushMatrix(); }
    public static void popMatrix() { GL11Facade.glPopMatrix(); }
    public static void pushAttrib() { GL11Facade.glPushAttrib(GL11Facade.GL_ALL_ATTRIB_BITS); }
    public static void popAttrib() { GL11Facade.glPopAttrib(); }

    public static void translate(float x, float y, float z) { GL11Facade.glTranslatef(x, y, z); }
    public static void translate(double x, double y, double z) { GL11Facade.glTranslated(x, y, z); }
    public static void rotate(float angle, float x, float y, float z) { GL11Facade.glRotatef(angle, x, y, z); }
    public static void scale(float x, float y, float z) { GL11Facade.glScalef(x, y, z); }
    public static void scale(double x, double y, double z) { GL11Facade.glScaled(x, y, z); }

    public static void color(float r, float g, float b) { GL11Facade.glColor3f(r, g, b); }
    public static void color(float r, float g, float b, float a) { GL11Facade.glColor4f(r, g, b, a); }
    public static void resetColor() { GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F); }

    public static void enableBlend() { GL11Facade.glEnable(GL11Facade.GL_BLEND); }
    public static void disableBlend() { GL11Facade.glDisable(GL11Facade.GL_BLEND); }
    public static void blendFunc(int srcFactor, int dstFactor) { GL11Facade.glBlendFunc(srcFactor, dstFactor); }
    public static void tryBlendFuncSeparate(int srcFactor, int dstFactor, int srcFactorAlpha, int dstFactorAlpha) {
        jp.ngt.ngtlib.renderer.LegacyRenderState.current().blendSeparate(srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha);
    }

    public static void enableLighting() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }
    public static void disableLighting() { GL11Facade.glDisable(GL11Facade.GL_LIGHTING); }
    public static void enableDepth() { GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST); }
    public static void disableDepth() { GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST); }
    public static void depthMask(boolean flag) { GL11Facade.glDepthMask(flag); }
    public static void depthFunc(int func) { GL11Facade.glDepthFunc(func); }

    public static void enableCull() { GL11Facade.glEnable(GL11Facade.GL_CULL_FACE); }
    public static void disableCull() { GL11Facade.glDisable(GL11Facade.GL_CULL_FACE); }
    public static void cullFace(int mode) { GL11Facade.glCullFace(mode); }
    public static void cullFace(CullFace mode) { if (mode != null) GL11Facade.glCullFace(mode.mode); }

    public static void enableAlpha() { GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST); }
    public static void disableAlpha() { GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST); }
    public static void alphaFunc(int func, float ref) { GL11Facade.glAlphaFunc(func, ref); }

    public static void enableTexture2D() { GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D); }
    public static void disableTexture2D() { GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D); }
    public static void bindTexture(int texture) { GL11Facade.glBindTexture(GL11Facade.GL_TEXTURE_2D, texture); }
    public static void shadeModel(int mode) { GL11Facade.glShadeModel(mode); }
    public static void glLineWidth(float width) { GL11Facade.glLineWidth(width); }

    public enum CullFace {
        FRONT(GL11Facade.GL_FRONT),
        BACK(GL11Facade.GL_BACK),
        FRONT_AND_BACK(GL11Facade.GL_FRONT_AND_BACK);
        public final int mode;
        CullFace(int mode) { this.mode = mode; }
    }
}
