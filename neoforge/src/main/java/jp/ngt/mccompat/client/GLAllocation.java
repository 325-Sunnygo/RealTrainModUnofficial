package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.BufferUtilsCompat;
import jp.ngt.ngtlib.renderer.GL11Facade;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/** 旧 GLAllocation */
@SuppressWarnings("unused")
public final class GLAllocation {
    private GLAllocation() {
    }

    /** generateDisplayLists, deleteDisplayLists */
    public static int func_74526_a(int range) { return GL11Facade.glGenLists(range); }
    public static void func_178874_a(int list, int range) { GL11Facade.glDeleteLists(list, range); }
    public static void func_74523_b(int list) { GL11Facade.glDeleteLists(list, 1); }

    /** createDirectByteBuffer, Int, Float */
    public static ByteBuffer func_74524_c(int size) { return BufferUtilsCompat.createByteBuffer(size); }
    public static IntBuffer func_74527_f(int size) { return BufferUtilsCompat.createIntBuffer(size); }
    public static FloatBuffer func_74529_h(int size) { return BufferUtilsCompat.createFloatBuffer(size); }
}
