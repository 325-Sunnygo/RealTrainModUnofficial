package jp.ngt.rtm.util;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** 車内灯の光源 */
public final class RenderUtil {
    private static final int LIGHT0 = 0x4000, AMBIENT = 0x1200, DIFFUSE = 0x1201, SPECULAR = 0x1202, POSITION = 0x1203;

    private RenderUtil() {
    }

    /** id: 0-3。r が負なら時間で色が変わる */
    public static void enableCustomLighting(int id, float x, float y, float z, float r, float g, float b) {
        if (id < 0 || id > 3) {
            return;
        }
        GL11Facade.glDisable(LIGHT0);
        GL11Facade.glDisable(LIGHT0 + 1);
        if (r < 0.0F) {
            int color = java.awt.Color.HSBtoRGB(time() * 15L % 360L / 360.0F, 1.0F, 1.0F);
            r = (color >> 16 & 255) / 255.0F;
            g = (color >> 8 & 255) / 255.0F;
            b = (color & 255) / 255.0F;
        }
        int light = LIGHT0 + 4 + id;
        GL11Facade.glEnable(light);
        GL11Facade.glLight(light, POSITION, new float[]{x, y, z, 1.0F});
        GL11Facade.glLight(light, DIFFUSE, new float[]{r, g, b, 1.0F});
        GL11Facade.glLight(light, AMBIENT, new float[]{0.0F, 0.0F, 0.0F, 1.0F});
        GL11Facade.glLight(light, SPECULAR, new float[]{0.0F, 0.0F, 0.0F, 1.0F});
    }

    private static long time() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        return level == null ? 0L : level.getDayTime();
    }

    public static void disableCustomLighting(int id) {
        if (id < 0 || id > 3) {
            return;
        }
        GL11Facade.glDisable(LIGHT0 + 4 + id);
        GL11Facade.glEnable(LIGHT0);
        GL11Facade.glEnable(LIGHT0 + 1);
    }

    /** hue: 0-1。計算は本家のまま */
    public static float[] convertHueToRGB(float hue) {
        int h = (int) (hue * 360.0F);
        return switch (h / 60) {
            case 0 -> new float[]{1.0F, h / 60.0F, 0.0F};
            case 1 -> new float[]{(120 - h) / 60.0F, 1.0F, 0.0F};
            case 2 -> new float[]{0.0F, 1.0F, (120 - h) / 60.0F};
            case 3 -> new float[]{0.0F, (240 - h) / 60.0F, 1.0F};
            case 4 -> new float[]{(h - 240) / 60.0F, 0.0F, 1.0F};
            case 5 -> new float[]{1.0F, 0.0F, (360 - h) / 60.0F};
            default -> new float[]{0.0F, 0.0F, 0.0F};
        };
    }
}
