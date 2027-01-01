package jp.ngt.mccompat.input;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** LWJGL 2 の Mouse。左下が原点で、単位は画面の画素 */
public final class Mouse {
    /** 1 段ぶん */
    private static final int WHEEL = 120;

    private static int lastX, lastY;
    private static int eventButton = -1, eventWheel, eventX, eventY;
    private static boolean eventState;
    /** 読まれていないホイールの量 */
    private static int wheel;
    private static double wheelRest;

    private Mouse() {
    }

    private static Window window() {
        return Minecraft.getInstance().getWindow();
    }

    /** 今の出来事 */
    public static void event(int button, boolean state, int turned) {
        eventButton = button;
        eventState = state;
        eventWheel = turned;
        eventX = getX();
        eventY = getY();
    }

    /** ホイールを旧い単位にして溜める */
    public static int wheel(double turned) {
        wheelRest += turned * WHEEL;
        int whole = (int) wheelRest;
        wheelRest -= whole;
        wheel += whole;
        return whole;
    }

    public static boolean isButtonDown(int button) {
        return button >= 0 && GLFW.glfwGetMouseButton(window().getWindow(), button) == GLFW.GLFW_PRESS;
    }

    /** 前に読んでからの量 */
    public static int getDWheel() {
        int turned = wheel;
        wheel = 0;
        return turned;
    }

    private static double[] position() {
        double[] x = new double[1], y = new double[1];
        GLFW.glfwGetCursorPos(window().getWindow(), x, y);
        return new double[]{x[0] * window().getWidth() / Math.max(window().getScreenWidth(), 1),
            y[0] * window().getHeight() / Math.max(window().getScreenHeight(), 1)};
    }

    public static int getX() {
        return (int) position()[0];
    }

    public static int getY() {
        return window().getHeight() - 1 - (int) position()[1];
    }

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

    public static void setCursorPosition(int x, int y) {
        GLFW.glfwSetCursorPos(window().getWindow(), (double) x * window().getScreenWidth() / Math.max(window().getWidth(), 1),
            (double) (window().getHeight() - 1 - y) * window().getScreenHeight() / Math.max(window().getHeight(), 1));
    }

    public static boolean isGrabbed() { return Minecraft.getInstance().mouseHandler.isMouseGrabbed(); }

    public static void setGrabbed(boolean grab) {
        if (grab) {
            Minecraft.getInstance().mouseHandler.grabMouse();
        } else {
            Minecraft.getInstance().mouseHandler.releaseMouse();
        }
    }

    public static boolean isInsideWindow() { return GLFW.glfwGetWindowAttrib(window().getWindow(), GLFW.GLFW_HOVERED) == GLFW.GLFW_TRUE; }

    public static boolean isCreated() { return true; }

    public static boolean hasWheel() { return true; }

    public static int getButtonCount() { return 3; }

    public static String getButtonName(int button) { return "BUTTON" + button; }

    public static int getButtonIndex(String name) { return name.startsWith("BUTTON") ? Integer.parseInt(name.substring(6)) : -1; }

    /** 出来事は画面が先に読む */
    public static boolean next() { return false; }

    public static int getEventButton() { return eventButton; }

    public static boolean getEventButtonState() { return eventState; }

    public static int getEventDWheel() { return eventWheel; }

    public static int getEventX() { return eventX; }

    public static int getEventY() { return eventY; }

    public static long getEventNanoseconds() { return System.nanoTime(); }

    private static int seenX, seenY;

    public static int getEventDX() {
        int moved = eventX - seenX;
        seenX = eventX;
        return moved;
    }

    public static int getEventDY() {
        int moved = eventY - seenY;
        seenY = eventY;
        return moved;
    }

    /** 用意と片付けはゲームがする */
    public static void create() { }

    public static void destroy() { }

    public static void poll() { }

    public static void updateCursor() { }

    public static void setClipMouseCoordinatesToWindow(boolean clip) { }

    public static boolean isClipMouseCoordinatesToWindow() { return false; }
}
