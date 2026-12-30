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

    public static boolean isFullscreen() { return Minecraft.getInstance().getWindow().isFullscreen(); }

    public static boolean isVisible() { return Minecraft.getInstance().isWindowActive(); }

    public static boolean isCreated() { return true; }

    public static boolean isCloseRequested() { return Minecraft.getInstance().getWindow().shouldClose(); }

    public static int getX() { return Minecraft.getInstance().getWindow().getX(); }

    public static int getY() { return Minecraft.getInstance().getWindow().getY(); }

    public static String getTitle() { return "Minecraft"; }

    public static void setTitle(String title) { Minecraft.getInstance().getWindow().setTitle(title); }

    public static void sync(int fps) { }

    public static void update() { }
}
