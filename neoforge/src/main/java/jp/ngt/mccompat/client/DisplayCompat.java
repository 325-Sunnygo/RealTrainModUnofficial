package jp.ngt.mccompat.client;

import com.mojang.blaze3d.platform.Window;
import jp.ngt.mccompat.lwjgl.DisplayMode;
import net.minecraft.client.Minecraft;

/** LWJGL 2 の Display */
public final class DisplayCompat {
    private DisplayCompat() {
    }

    private static Window window() { return Minecraft.getInstance().getWindow(); }

    public static boolean isActive() {
        return Minecraft.getInstance().isWindowActive();
    }

    public static int getWidth() {
        return window().getWidth();
    }

    public static int getHeight() {
        return window().getHeight();
    }

    public static boolean isFullscreen() { return window().isFullscreen(); }

    public static boolean isVisible() { return Minecraft.getInstance().isWindowActive(); }

    public static boolean isCreated() { return true; }

    public static boolean isCloseRequested() { return window().shouldClose(); }

    public static int getX() { return window().getX(); }

    public static int getY() { return window().getY(); }

    public static String getTitle() { return "Minecraft"; }

    public static void setTitle(String title) { window().setTitle(title); }

    public static void sync(int fps) { }

    public static void update() { }

    public static void update(boolean messages) { }

    public static void processMessages() { }

    public static boolean isCurrent() { return com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread(); }

    public static boolean isDirty() { return false; }

    public static boolean isResizable() { return true; }

    public static boolean wasResized() { return false; }

    public static float getPixelScaleFactor() { return (float) window().getWidth() / Math.max(1, window().getScreenWidth()); }

    public static void setVSyncEnabled(boolean enabled) { window().updateVsync(enabled); }

    public static void setSwapInterval(int interval) { window().updateVsync(interval != 0); }

    public static void setFullscreen(boolean fullscreen) {
        if (window().isFullscreen() != fullscreen) window().toggleFullScreen();
    }

    public static String getAdapter() { return org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_RENDERER); }

    public static String getVersion() { return org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VERSION); }

    public static DisplayMode getDisplayMode() { return new DisplayMode(getWidth(), getHeight()); }

    /** 今の画面の大きさ */
    public static DisplayMode getDesktopDisplayMode() {
        var monitor = window().findBestMonitor();
        var mode = monitor == null ? null : monitor.getCurrentMode();
        return mode == null ? getDisplayMode() : new DisplayMode(mode.getWidth(), mode.getHeight(), mode.getRedBits() + mode.getGreenBits() + mode.getBlueBits(), mode.getRefreshRate());
    }

    public static DisplayMode[] getAvailableDisplayModes() { return new DisplayMode[]{getDesktopDisplayMode()}; }
}
