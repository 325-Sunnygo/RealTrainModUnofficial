package jp.ngt.mccompat.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** LWJGL2 org.lwjgl.input.Mouse scriptcompatibility (GLFW ) */
public final class Mouse {
    private Mouse() {
    }

    /** button: 0=left, 1=right, 2= (LWJGL2 GLFW ) */
    public static boolean isButtonDown(int button) {
        try {
            long window = Minecraft.getInstance().getWindow().getWindow();
            return GLFW.glfwGetMouseButton(window, button) == GLFW.GLFW_PRESS;
        } catch (Throwable t) {
            return false;
        }
    }

    public static int getDWheel() {
        return 0;
    }

    private static int lastX;
    private static int lastY;

    /** 左下が原点 (LWJGL 2) */
    public static int getX() { return (int) Minecraft.getInstance().mouseHandler.xpos(); }

    public static int getY() { return Minecraft.getInstance().getWindow().getScreenHeight() - 1 - (int) Minecraft.getInstance().mouseHandler.ypos(); }

    public static int getDX() {
        int now = getX();
        int moved = now - lastX;
        lastX = now;
        return moved;
    }

    public static int getDY() {
        int now = getY();
        int moved = now - lastY;
        lastY = now;
        return moved;
    }

    public static boolean isGrabbed() { return Minecraft.getInstance().mouseHandler.isMouseGrabbed(); }

    public static void setGrabbed(boolean grab) {
        if (grab) {
            Minecraft.getInstance().mouseHandler.grabMouse();
        } else {
            Minecraft.getInstance().mouseHandler.releaseMouse();
        }
    }

    public static boolean isInsideWindow() { return Minecraft.getInstance().isWindowActive(); }

    public static boolean isCreated() { return true; }

    public static boolean hasWheel() { return true; }

    public static int getButtonCount() { return 3; }

    public static String getButtonName(int button) { return "BUTTON" + button; }

    public static int getButtonIndex(String name) { return name.startsWith("BUTTON") ? Integer.parseInt(name.substring(6)) : -1; }

    public static boolean next() { return false; }

    public static int getEventButton() { return -1; }

    public static boolean getEventButtonState() { return false; }

    public static int getEventDWheel() { return 0; }

    public static int getEventX() { return getX(); }

    public static int getEventY() { return getY(); }
}
