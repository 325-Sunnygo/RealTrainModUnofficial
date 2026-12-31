package jp.ngt.ngtlib.renderer;

/** 旧 OpenGlHelper */
public final class OpenGlHelperCompat {

    private OpenGlHelperCompat() {
    }

    /** glBlendFunc */
    public static void func_148821_a(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha) {
        LegacyRenderState.current().blendSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);
    }

    /** glBlendFunc */
    public static void func_148824_a() {
        LegacyRenderState.current().blendSeparate(770,771,1,0);
    }

    /** defaultTexUnit */
    public static int field_77478_a = GL13Facade.GL_TEXTURE0;
    public static int field_77476_b = GL13Facade.GL_TEXTURE1;
    public static float lastBrightnessX = 240.0F;
    public static float lastBrightnessY = 240.0F;
    public static final boolean field_148823_f = true;
    public static final boolean field_148824_g = true;
    public static final boolean field_148828_i = true;
    public static final boolean field_148827_a = true;
    public static final boolean field_176083_O = true;

    /** setLightmapTextureCoords */
    public static void func_77475_a(int unit, float u, float v) {
        if (unit == field_77476_b) {
            lastBrightnessX = u;
            lastBrightnessY = v;
            GLHelper.setLightmapCoords(u, v);
        }
    }

    /** setActiveTexture */
    public static void func_77473_a(int unit) { GL13Facade.glActiveTexture(unit); }

    public static void func_77472_b(int unit) { GL13Facade.glClientActiveTexture(unit); }

    /** isFramebufferEnabled */
    public static boolean func_148822_b() { return true; }
}
