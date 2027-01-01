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

    /** initializeTextures */
    public static void func_77474_a() { }

    /** areShadersSupported */
    public static boolean func_153193_b() { return true; }

    /** useVbo */
    public static boolean func_176075_f() { return true; }

    /** getLogText */
    public static String func_153172_c() { return ""; }

    /** getCpu */
    public static String func_183029_j() { return System.getProperty("os.arch"); }

    /** renderDirections: 3 本の軸 */
    public static void func_188785_m(int length) {
        NGTTessellator t = NGTTessellator.instance;
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        t.startDrawing(1);
        int[] colors = {0xFF0000, 0x00FF00, 0x7F7FFF};
        for (int i = 0; i < 3; i++) {
            t.setColorOpaque_I(colors[i]);
            t.addVertex(0.0F, 0.0F, 0.0F);
            t.addVertex(i == 0 ? length : 0.0F, i == 1 ? length : 0.0F, i == 2 ? length : 0.0F);
        }
        t.draw();
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
    }

    /** openFile */
    public static void func_188786_a(java.io.File file) { net.minecraft.Util.getPlatform().openFile(file); }
}
