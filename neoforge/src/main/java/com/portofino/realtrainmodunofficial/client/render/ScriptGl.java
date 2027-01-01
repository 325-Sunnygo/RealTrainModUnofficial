package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader;
import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader.Uniform;
import jp.ngt.ngtlib.renderer.BufferUtilsCompat;
import jp.ngt.ngtlib.renderer.GL11Facade;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

/** スクリプトの GL のうち、そのままでは今の OpenGL で動かない物 */
@SuppressWarnings("unused")
public final class ScriptGl {
    /** エンジンの外のプログラム */
    private static int raw;

    private ScriptGl() {
    }

    public static void glShaderSource(int shader, Object source) {
        String text;
        if (source instanceof ByteBuffer bytes) {
            byte[] data = new byte[bytes.remaining()];
            bytes.duplicate().get(data);
            text = new String(data, StandardCharsets.UTF_8);
        } else if (source instanceof Object[] parts) {
            var joined = new StringBuilder();
            for (Object part : parts) joined.append(part);
            text = joined.toString();
        } else {
            text = String.valueOf(source);
        }
        GL20.glShaderSource(shader, ScriptShader.translate(GL20.glGetShaderi(shader, GL20.GL_SHADER_TYPE), text));
    }

    public static void glLinkProgram(int program) { ScriptShader.link(program); }

    public static void glUseProgram(int program) {
        raw = ScriptShader.use(program) ? 0 : program;
        GlStateManager._glUseProgram(raw);
    }

    public static void glDeleteProgram(int program) { ScriptShader.delete(program); }

    // ARB_shader_objects はプログラムとシェーダーを区別しない
    public static int glGetHandle(int kind) { return ScriptShader.using() != 0 ? ScriptShader.using() : raw; }

    public static void glDeleteObject(int object) {
        if (GL20.glIsProgram(object)) ScriptShader.delete(object);
        else GL20.glDeleteShader(object);
    }

    public static int glGetObjectParameteri(int object, int name) {
        int key = switch (name) {
            case 0x8B4E -> GL20.GL_SHADER_TYPE;
            case 0x8B81 -> GL20.GL_COMPILE_STATUS;
            case 0x8B82 -> GL20.GL_LINK_STATUS;
            default -> name;
        };
        return GL20.glIsProgram(object) ? GL20.glGetProgrami(object, key) : GL20.glGetShaderi(object, key);
    }

    public static void glGetObjectParameter(int object, int name, IntBuffer out) { out.put(out.position(), glGetObjectParameteri(object, name)); }

    public static String glGetInfoLog(int object, int length) { return GL20.glIsProgram(object) ? GL20.glGetProgramInfoLog(object, length) : GL20.glGetShaderInfoLog(object, length); }
    public static String glGetInfoLog(int object) { return GL20.glIsProgram(object) ? GL20.glGetProgramInfoLog(object) : GL20.glGetShaderInfoLog(object); }

    // 値
    public static void glUniform1f(int at, float x) { set(at, 1, new float[]{x}); }
    public static void glUniform2f(int at, float x, float y) { set(at, 2, new float[]{x, y}); }
    public static void glUniform3f(int at, float x, float y, float z) { set(at, 3, new float[]{x, y, z}); }
    public static void glUniform4f(int at, float x, float y, float z, float w) { set(at, 4, new float[]{x, y, z, w}); }
    public static void glUniform1i(int at, int x) { set(at, 1, new int[]{x}); }
    public static void glUniform2i(int at, int x, int y) { set(at, 2, new int[]{x, y}); }
    public static void glUniform3i(int at, int x, int y, int z) { set(at, 3, new int[]{x, y, z}); }
    public static void glUniform4i(int at, int x, int y, int z, int w) { set(at, 4, new int[]{x, y, z, w}); }
    public static void glUniform1(int at, Object data) { set(at, 1, numbers(data, false)); }
    public static void glUniform2(int at, Object data) { set(at, 2, numbers(data, false)); }
    public static void glUniform3(int at, Object data) { set(at, 3, numbers(data, false)); }
    public static void glUniform4(int at, Object data) { set(at, 4, numbers(data, false)); }
    public static void glUniform1fv(int at, Object data) { set(at, 1, numbers(data, false)); }
    public static void glUniform2fv(int at, Object data) { set(at, 2, numbers(data, false)); }
    public static void glUniform3fv(int at, Object data) { set(at, 3, numbers(data, false)); }
    public static void glUniform4fv(int at, Object data) { set(at, 4, numbers(data, false)); }
    public static void glUniform1iv(int at, Object data) { set(at, 1, numbers(data, true)); }
    public static void glUniform2iv(int at, Object data) { set(at, 2, numbers(data, true)); }
    public static void glUniform3iv(int at, Object data) { set(at, 3, numbers(data, true)); }
    public static void glUniform4iv(int at, Object data) { set(at, 4, numbers(data, true)); }
    public static void glUniformMatrix2(int at, boolean transpose, Object data) { set(at, new Uniform(-2, numbers(data, false), transpose)); }
    public static void glUniformMatrix3(int at, boolean transpose, Object data) { set(at, new Uniform(-3, numbers(data, false), transpose)); }
    public static void glUniformMatrix4(int at, boolean transpose, Object data) { set(at, new Uniform(-4, numbers(data, false), transpose)); }
    public static void glUniformMatrix2fv(int at, boolean transpose, Object data) { glUniformMatrix2(at, transpose, data); }
    public static void glUniformMatrix3fv(int at, boolean transpose, Object data) { glUniformMatrix3(at, transpose, data); }
    public static void glUniformMatrix4fv(int at, boolean transpose, Object data) { glUniformMatrix4(at, transpose, data); }

    private static void set(int at, int size, Object data) { set(at, new Uniform(size, data, false)); }

    private static void set(int at, Uniform value) {
        if (ScriptShader.using() != 0) ScriptShader.uniform(at, value);
        else if (raw != 0 && at >= 0) value.apply(at, false);
    }

    /** 昔の API はバッファだけ。配列も受ける */
    private static Object numbers(Object data, boolean whole) {
        if (data instanceof IntBuffer ints) {
            int[] out = new int[ints.remaining()];
            ints.duplicate().get(out);
            return out;
        }
        if (data instanceof int[] ints && whole) return ints.clone();
        float[] out;
        if (data instanceof FloatBuffer floats) {
            floats.duplicate().get(out = new float[floats.remaining()]);
        } else if (data instanceof float[] floats) {
            out = floats.clone();
        } else {
            Object[] values = data instanceof Object[] array ? array
                : data instanceof org.openjdk.nashorn.api.scripting.JSObject js ? js.values().toArray() : ((Collection<?>) data).toArray();
            out = new float[values.length];
            for (int i = 0; i < out.length; i++) out[i] = ((Number) values[i]).floatValue();
        }
        if (!whole) return out;
        int[] ints = new int[out.length];
        for (int i = 0; i < ints.length; i++) ints[i] = (int) out[i];
        return ints;
    }

    // 名前・大きさ・型が別々のメソッドだった
    public static String glGetActiveUniform(int program, int index, int length) { return active(program, index, true, null); }
    public static int glGetActiveUniformSize(int program, int index) { return value(program, index, true, 0); }
    public static int glGetActiveUniformType(int program, int index) { return value(program, index, true, 1); }
    public static String glGetActiveAttrib(int program, int index, int length) { return active(program, index, false, null); }
    public static int glGetActiveAttribSize(int program, int index) { return value(program, index, false, 0); }
    public static int glGetActiveAttribType(int program, int index) { return value(program, index, false, 1); }

    private static int value(int program, int index, boolean uniform, int which) {
        int[] out = new int[2];
        active(program, index, uniform, out);
        return out[which];
    }

    private static String active(int program, int index, boolean uniform, int[] out) {
        try (var stack = MemoryStack.stackPush()) {
            IntBuffer size = stack.mallocInt(1), type = stack.mallocInt(1);
            String name = uniform ? GL20.glGetActiveUniform(program, index, size, type) : GL20.glGetActiveAttrib(program, index, size, type);
            if (out != null) {
                out[0] = size.get(0);
                out[1] = type.get(0);
            }
            return name;
        }
    }

    // 固定機能
    public static void glLoadTransposeMatrix(Object data) { GL11Facade.glLoadMatrix(transposed(data)); }
    public static void glMultTransposeMatrix(Object data) { GL11Facade.glMultMatrix(transposed(data)); }

    private static FloatBuffer transposed(Object data) {
        FloatBuffer out = BufferUtilsCompat.createFloatBuffer(16);
        for (int i = 0; i < 16; i++) {
            int from = i % 4 * 4 + i / 4;
            out.put(i, data instanceof DoubleBuffer d ? (float) d.get(d.position() + from) : ((FloatBuffer) data).get(((FloatBuffer) data).position() + from));
        }
        return out;
    }

    public static void glMultiDrawArrays(int mode, IntBuffer first, IntBuffer count) {
        for (int i = 0; i < first.remaining(); i++) GL11Facade.glDrawArrays(mode, first.get(first.position() + i), count.get(count.position() + i));
    }

    /** 光沢の色と窓の座標は RTM の描画では見えない */
    public static void glSecondaryColor3f(float r, float g, float b) { }
    public static void glSecondaryColor3d(double r, double g, double b) { }
    public static void glSecondaryColor3b(byte r, byte g, byte b) { }
    public static void glSecondaryColor3ub(byte r, byte g, byte b) { }
    public static void glWindowPos2d(double x, double y) { }
    public static void glWindowPos3d(double x, double y, double z) { }
    public static void glWindowPos3f(float x, float y, float z) { }
    public static void glWindowPos3i(int x, int y, int z) { }
}
