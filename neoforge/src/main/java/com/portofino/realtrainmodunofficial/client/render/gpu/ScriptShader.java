package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** スクリプトやモデルが付けるシェーダー。描くのは後なので値は描画ごとに覚える */
public final class ScriptShader {
    private static final Map<Integer, ScriptShader> PROGRAMS = new HashMap<>();
    /** 今の描画に付ける物。無ければ null */
    private static Use current;

    /** data: float[] か int[]。size: 1～4、行列は -2～-4 */
    public record Uniform(int size, Object data, boolean transpose) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Uniform u && u.size == size && u.transpose == transpose
                && (data instanceof float[] f ? u.data instanceof float[] g && Arrays.equals(f, g)
                : u.data instanceof int[] j && Arrays.equals((int[]) data, j));
        }

        @Override
        public int hashCode() { return size; }

        public void apply(int at, boolean sampler) {
            if (data instanceof int[] v) {
                // 昔の 1 番は明るさの絵
                if (sampler) GL20.glUniform1i(at, v[0] == 1 ? 2 : v[0] < 2 ? v[0] : v[0] + 3);
                else switch (size) {
                    case 1 -> GL20.glUniform1iv(at, v);
                    case 2 -> GL20.glUniform2iv(at, v);
                    case 3 -> GL20.glUniform3iv(at, v);
                    default -> GL20.glUniform4iv(at, v);
                }
                return;
            }
            float[] v = (float[]) data;
            switch (size) {
                case 1 -> GL20.glUniform1fv(at, v);
                case 2 -> GL20.glUniform2fv(at, v);
                case 3 -> GL20.glUniform3fv(at, v);
                case 4 -> GL20.glUniform4fv(at, v);
                case -2 -> GL20.glUniformMatrix2fv(at, transpose, v);
                case -3 -> GL20.glUniformMatrix3fv(at, transpose, v);
                default -> GL20.glUniformMatrix4fv(at, transpose, v);
            }
        }
    }

    /** ある時点の値 */
    public record Use(ScriptShader shader, Map<Integer, Uniform> values) {
    }

    final Program program;
    private final Map<Integer, Boolean> samplers = new HashMap<>();
    private Use latest = new Use(this, Map.of());
    private Use applied;

    private ScriptShader(int id) {
        program = new Program(id);
        try (var stack = org.lwjgl.system.MemoryStack.stackPush()) {
            var size = stack.mallocInt(1);
            var type = stack.mallocInt(1);
            for (int i = GL20.glGetProgrami(id, GL20.GL_ACTIVE_UNIFORMS) - 1; i >= 0; i--) {
                String name = GL20.glGetActiveUniform(id, i, size, type);
                int kind = type.get(0);
                if (kind >= GL20.GL_SAMPLER_1D && kind <= GL20.GL_SAMPLER_2D_SHADOW) samplers.put(GL20.glGetUniformLocation(id, name), true);
            }
        }
    }

    public static Use current() { return current; }

    /** 前の物を返す */
    public static Use activate(Use use) {
        Use previous = current;
        current = use;
        return previous;
    }

    /** 今付いているプログラムの番号 */
    public static int using() { return current == null ? 0 : current.shader.program.id; }

    /** エンジンで描ける物なら true */
    public static boolean use(int program) {
        ScriptShader shader = PROGRAMS.get(program);
        current = shader == null ? null : shader.latest;
        return shader != null || program == 0;
    }

    public static void uniform(int location, Uniform value) {
        if (current == null || location < 0 || value.equals(current.values.get(location))) return;
        var next = new HashMap<>(current.values);
        next.put(location, value);
        current = current.shader.latest = new Use(current.shader, next);
    }

    public static String translate(int type, String source) {
        return type == GL20.GL_VERTEX_SHADER || type == GL20.GL_FRAGMENT_SHADER ? OldGlsl.translate(source, type == GL20.GL_VERTEX_SHADER) : source;
    }

    /** 無い方の段を足してから繋ぐ */
    public static void link(int program) {
        int count = GL20.glGetProgrami(program, GL20.GL_ATTACHED_SHADERS);
        int[] attached = new int[Math.max(1, count)];
        if (count > 0) GL20.glGetAttachedShaders(program, new int[1], attached);
        boolean vertex = false, fragment = false;
        for (int i = 0; i < count; i++) {
            int type = GL20.glGetShaderi(attached[i], GL20.GL_SHADER_TYPE);
            vertex |= type == GL20.GL_VERTEX_SHADER;
            fragment |= type == GL20.GL_FRAGMENT_SHADER;
        }
        int added = vertex && fragment ? 0 : plain(vertex ? GL20.GL_FRAGMENT_SHADER : GL20.GL_VERTEX_SHADER, vertex ? OldGlsl.PLAIN_FRAGMENT : OldGlsl.PLAIN_VERTEX);
        if (added != 0) GL20.glAttachShader(program, added);
        for (int i = 0; i < OldGlsl.ATTRIBUTES.length; i++) GL20.glBindAttribLocation(program, i, OldGlsl.ATTRIBUTES[i]);
        GL30.glBindFragDataLocation(program, 0, "fragColor");
        GL20.glLinkProgram(program);
        if (added != 0) {
            GL20.glDetachShader(program, added);
            GL20.glDeleteShader(added);
        }
        PROGRAMS.remove(program);
        // 自前の書き方のシェーダーはエンジンでは描けない
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) != 0 && GL20.glGetUniformLocation(program, "uInstances") >= 0) {
            int before = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            PROGRAMS.put(program, new ScriptShader(program));
            GL20.glUseProgram(before);
        }
    }

    private static int plain(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, translate(type, source));
        GL20.glCompileShader(shader);
        return shader;
    }

    public static void delete(int program) {
        ScriptShader known = PROGRAMS.remove(program);
        if (known != null && current != null && current.shader == known) current = null;
        GL20.glDeleteProgram(program);
    }

    /** 使っている間に呼ぶ */
    void apply(Use use) {
        if (applied == use) return;
        use.values.forEach((at, value) -> {
            if (applied == null || !value.equals(applied.values.get(at))) value.apply(at, samplers.containsKey(at));
        });
        applied = use;
    }
}
