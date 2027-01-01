package jp.ngt.mccompat.lwjgl;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;

/** LWJGL 2 の GLContext と opengl.Util */
@SuppressWarnings("unused")
public final class GlContext {
    private GlContext() {
    }

    public static GLCapabilities getCapabilities() { return GL.getCapabilities(); }

    public static void checkGLError() {
        int code = GL11.glGetError();
        if (code != 0) throw new IllegalStateException(Glu.gluErrorString(code));
    }

    public static String translateGLErrorString(int code) { return Glu.gluErrorString(code); }
}
