package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** 旧 RenderHelper */
public final class RenderHelperCompat {
    private RenderHelperCompat() {
    }

    /** disableStandardItemLighting */
    public static void func_74518_a() { GL11Facade.glDisable(GL11Facade.GL_LIGHTING); }

    /** enableStandardItemLighting */
    public static void func_74519_b() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }

    /** enableGUIStandardItemLighting */
    public static void func_74520_c() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }

    /** setColorBuffer */
    public static java.nio.FloatBuffer func_74521_a(float a, float b, float c, float d) { return java.nio.FloatBuffer.wrap(new float[]{a, b, c, d}); }
}
