package jp.ngt.ngtlib.renderer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** LWJGL2 org.lwjgl.BufferUtils compatibility */
public final class BufferUtilsCompat {

    private BufferUtilsCompat() {
    }

    public static FloatBuffer createFloatBuffer(int size) {
        return ByteBuffer.allocateDirect(Math.max(0, size) * Float.BYTES)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();
    }

    public static ByteBuffer createByteBuffer(int size) {
        return ByteBuffer.allocateDirect(Math.max(0, size)).order(ByteOrder.nativeOrder());
    }

    public static java.nio.IntBuffer createIntBuffer(int size) { return createByteBuffer(size * Integer.BYTES).asIntBuffer(); }

    public static java.nio.ShortBuffer createShortBuffer(int size) { return createByteBuffer(size * Short.BYTES).asShortBuffer(); }

    public static java.nio.CharBuffer createCharBuffer(int size) { return createByteBuffer(size * Character.BYTES).asCharBuffer(); }

    public static java.nio.LongBuffer createLongBuffer(int size) { return createByteBuffer(size * Long.BYTES).asLongBuffer(); }

    public static java.nio.DoubleBuffer createDoubleBuffer(int size) { return createByteBuffer(size * Double.BYTES).asDoubleBuffer(); }
}
