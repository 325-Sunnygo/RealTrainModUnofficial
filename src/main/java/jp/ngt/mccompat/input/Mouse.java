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
}
