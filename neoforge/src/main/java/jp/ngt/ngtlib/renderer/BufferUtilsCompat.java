package jp.ngt.ngtlib.renderer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** LWJGL 2 の BufferUtils */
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

    public static void zeroBuffer(java.nio.Buffer buffer) {
        org.lwjgl.system.MemoryUtil.memSet(org.lwjgl.system.MemoryUtil.memAddress(buffer), 0, (long) buffer.remaining() * size(buffer));
    }

    private static int size(java.nio.Buffer buffer) {
        return switch (buffer) {
            case java.nio.ShortBuffer s -> Short.BYTES;
            case java.nio.CharBuffer c -> Character.BYTES;
            case java.nio.IntBuffer i -> Integer.BYTES;
            case FloatBuffer f -> Float.BYTES;
            case java.nio.LongBuffer l -> Long.BYTES;
            case java.nio.DoubleBuffer d -> Double.BYTES;
            default -> 1;
        };
    }
}
