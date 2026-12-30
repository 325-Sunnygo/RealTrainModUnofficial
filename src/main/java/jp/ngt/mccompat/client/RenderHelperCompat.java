package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** net.minecraft.client.renderer.RenderHelper */
public final class RenderHelperCompat {
    private RenderHelperCompat() {
    }

    /** disableStandardItemLighting */
    public static void func_74518_a() { GL11Facade.glDisable(GL11Facade.GL_LIGHTING); }

    /** enableStandardItemLighting */
    public static void func_74519_b() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }

    /** enableGUIStandardItemLighting */
    public static void func_74520_c() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }
}
