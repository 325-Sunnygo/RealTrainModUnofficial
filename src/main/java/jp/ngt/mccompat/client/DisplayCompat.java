package jp.ngt.mccompat.client;

import net.minecraft.client.Minecraft;

/** LWJGL2 の org.lwjgl.opengl.Display */
public final class DisplayCompat {
    private DisplayCompat() {
    }

    public static boolean isActive() {
        return Minecraft.getInstance().isWindowActive();
    }

    public static int getWidth() {
        return Minecraft.getInstance().getWindow().getWidth();
    }

    public static int getHeight() {
        return Minecraft.getInstance().getWindow().getHeight();
    }
}
