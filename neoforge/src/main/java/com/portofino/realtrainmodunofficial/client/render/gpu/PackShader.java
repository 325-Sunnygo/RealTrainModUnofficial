package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** 影パックのシェーダーに一括描画を教える */
public final class PackShader {
    private static final String[][] VALUES = {
        {"ModelViewMat", "mat4", "uniform"}, {"ModelViewMatInverse", "mat4", "uniform"}, {"NormalMat", "mat3", "uniform"},
        {"Color", "vec4", "in"}, {"UV2", "ivec2", "in"}, {"Entity", "ivec3", "in"}};
    private static final Map<Integer, PackShader> programs = new HashMap<>();
    private static final String[] ATTRIBUTES = {"iris_Position", "iris_UV0", "iris_Normal", "iris_Color", "iris_UV1", "iris_UV2",
        "iris_Entity", "mc_midTexCoord", "at_tangent", "rtmu_Piece", "rtmu_Light"};
    static final int POSITION = 0, UV = 1, NORMAL = 2, COLOR = 3, OVERLAY = 4, LIGHT = 5, ENTITY = 6, MIDDLE = 7, TANGENT = 8,
        PIECE = 9, PIECE_LIGHT = 10;
    private static final Map<Integer, java.util.List<Integer>> attributes = new HashMap<>();
    private static int instanceUnit = -1;

    final int id;
    private final int place;

    private PackShader(int id) {
        this.id = id;
        place = GL20.glGetUniformLocation(id, "rtmu_Place");
    }

    /** Iris が使わない最後の 2 つ */
    static int instanceUnit() {
        if (instanceUnit < 0) instanceUnit = GL11.glGetInteger(GL20.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS) - 2;
        return instanceUnit;
    }

    static int tableUnit() { return instanceUnit() + 1; }

    /** 読まない属性は -1 */
    static java.util.List<Integer> attributes(int program) {
        return attributes.computeIfAbsent(program, id -> {
            Integer[] at = new Integer[ATTRIBUTES.length];
            for (int i = 0; i < at.length; i++) {
                at[i] = GL20.glGetAttribLocation(id, ATTRIBUTES[i]);
                // Minecraft 標準の名前も見る
                if (at[i] < 0 && i < MIDDLE) at[i] = GL20.glGetAttribLocation(id, ATTRIBUTES[i].substring(5));
            }
            return java.util.List.of(at);
        });
    }

    static PackShader of(int program) { return programs.get(program); }

    public static <K> Map<K, String> patch(String name, Map<K, String> sources) {
        try {
            K vertex = null, fragment = null;
            boolean direct = true;
            for (var entry : sources.entrySet()) {
                if (entry.getValue() == null) continue;
                switch (String.valueOf(entry.getKey())) {
                    case "VERTEX" -> vertex = entry.getKey();
                    case "FRAGMENT" -> fragment = entry.getKey();
                    default -> direct = false;
                }
            }
            String patched = vertex == null ? null : patch(sources.get(vertex));
            if (patched == null) return sources;
            var result = new LinkedHashMap<>(sources);
            result.put(vertex, patched);
            String[] smooth = direct && fragment != null ? PackNormals.smooth(patched, sources.get(fragment)) : null;
            if (smooth != null && links(name, smooth[0], smooth[1])) {
                result.put(vertex, smooth[0]);
                result.put(fragment, smooth[1]);
                return result;
            }
            return links(name, patched, null) ? result : sources;
        } catch (RuntimeException ex) {
            RealTrainModUnofficial.LOGGER.warn("Shader pack program {} keeps single draws", name, ex);
        }
        return sources;
    }

    /** 失敗してパックを壊さないよう先に試す。fragment は無くてもいい */
    private static boolean links(String name, String vertex, String fragment) {
        if (!RenderSystem.isOnRenderThread()) return false;
        int program = GL20.glCreateProgram(), first = 0, second = 0;
        try {
            first = compile(name, GL20.GL_VERTEX_SHADER, vertex);
            if (first == 0 || fragment == null) return first != 0;
            second = compile(name, GL20.GL_FRAGMENT_SHADER, fragment);
            if (second == 0) return false;
            GL20.glAttachShader(program, first);
            GL20.glAttachShader(program, second);
            GL20.glLinkProgram(program);
            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) != 0) return true;
            RealTrainModUnofficial.LOGGER.warn("Shader pack program {} is not changed: {}", name, GL20.glGetProgramInfoLog(program));
            return false;
        } finally {
            GL20.glDeleteProgram(program);
            GL20.glDeleteShader(first);
            GL20.glDeleteShader(second);
        }
    }

    /** 失敗なら 0 */
    private static int compile(String name, int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) != 0) return shader;
        RealTrainModUnofficial.LOGGER.warn("Shader pack program {} is not changed: {}", name, GL20.glGetShaderInfoLog(shader));
        GL20.glDeleteShader(shader);
        return 0;
    }

    /** リンクのたびに呼ばれる */
    public static void linked(int program) {
        programs.remove(program);
        attributes.remove(program);
        int instances = GL20.glGetUniformLocation(program, "rtmu_Instances");
        if (instances < 0) return;
        // 型の違うサンプラーは別のユニットに
        int current = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL20.glUseProgram(program);
        GL20.glUniform1i(instances, instanceUnit());
        GL20.glUniform1i(GL20.glGetUniformLocation(program, "rtmu_Table"), tableUnit());
        GL20.glUseProgram(current);
        programs.put(program, new PackShader(program));
    }

    void end() { GL20.glUniform3i(place, 0, 0, 0); }

    /** 1 ならピースごと、2 なら全部同じ行 */
    void place(Draw draw) { GL20.glUniform3i(place, draw.mode == Draw.PIECES ? 1 : 2, draw.table, draw.stride); }

    /** エンティティ用でなければ null */
    static String patch(String source) {
        var main = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(void)?\\s*\\)\\s*\\{").matcher(source);
        if (!main.find() || !declares(source, VALUES[0]) || !declares(source, new String[]{"Position", "vec3", "in"})
                || !source.contains("iris_UV1") && !source.contains("iris_Entity")) return null;
        boolean[] used = new boolean[VALUES.length];
        for (int i = 0; i < VALUES.length; i++) used[i] = declares(source, VALUES[i]);
        String body = source.substring(0, main.end()) + "\nrtmu_begin();\n" + source.substring(main.end());
        var globals = new StringBuilder("uniform samplerBuffer rtmu_Instances;\nuniform isamplerBuffer rtmu_Table;\nuniform ivec3 rtmu_Place;\n")
            .append("in float rtmu_Piece;\nin vec2 rtmu_Light;\n");
        for (int i = 0; i < VALUES.length; i++) {
            if (!used[i]) continue;
            globals.append(VALUES[i][1]).append(" rtmu_").append(VALUES[i][0]).append(";\n");
            body = redirect(body, VALUES[i]);
            if (body == null) return null;
        }
        // 宣言は #version の後、関数は最後
        int top = 0;
        var directive = Pattern.compile("(?m)^[ \\t]*#(version|extension)\\b.*$").matcher(body);
        while (directive.find()) top = directive.end();
        body = body.substring(0, top) + "\n" + globals + body.substring(top);
        main = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(void)?\\s*\\)\\s*\\{").matcher(body);
        if (!main.find()) return null;
        return body.substring(0, main.start()) + function(used) + body.substring(main.start());
    }

    private static boolean declares(String source, String[] value) {
        return Pattern.compile("\\b" + value[2] + "\\s+" + value[1] + "\\s+iris_" + value[0] + "\\s*;").matcher(source).find();
    }

    /** 入力をグローバル変数に置き換える */
    private static String redirect(String source, String[] value) {
        var out = new StringBuilder(source.length() + 256);
        var name = Pattern.compile("\\biris_" + value[0] + "\\b").matcher(source);
        var declaration = Pattern.compile("\\b" + value[2] + "\\s+" + value[1] + "\\s+$");
        int depth = 0, at = 0;
        while (name.find()) {
            for (int i = at; i < name.start(); i++) {
                char c = source.charAt(i);
                if (c == '{') depth++;
                else if (c == '}') depth--;
            }
            out.append(source, at, name.start());
            boolean declared = declaration.matcher(source.substring(Math.max(0, name.start() - 64), name.start())).find();
            if (!declared && depth == 0) return null;
            out.append(declared ? "iris_" : "rtmu_").append(value[0]);
            at = name.end();
        }
        return out.append(source, at, source.length()).toString();
    }

    private static String function(boolean[] used) {
        var out = new StringBuilder("void rtmu_begin() {\n");
        for (int i = 0; i < VALUES.length; i++)
            if (used[i]) out.append("  rtmu_").append(VALUES[i][0]).append(" = iris_").append(VALUES[i][0]).append(";\n");
        out.append("""
              if (rtmu_Place.x == 0) return;
              int rtmu_i = (texelFetch(rtmu_Table, rtmu_Place.y + (rtmu_Place.x == 1 ? int(rtmu_Piece + 0.5) : 0) + gl_InstanceID * rtmu_Place.z).r - 1) * 5;
              vec4 rtmu_look = texelFetch(rtmu_Instances, rtmu_i + 3);
              rtmu_ModelViewMat = iris_ModelViewMat * transpose(mat4(texelFetch(rtmu_Instances, rtmu_i),
                texelFetch(rtmu_Instances, rtmu_i + 1), texelFetch(rtmu_Instances, rtmu_i + 2), vec4(0.0, 0.0, 0.0, 1.0)));
            """);
        if (used[1]) out.append("  rtmu_ModelViewMatInverse = inverse(rtmu_ModelViewMat);\n");
        if (used[2]) out.append("""
              mat3 rtmu_m = mat3(rtmu_ModelViewMat);
              mat3 rtmu_c = mat3(cross(rtmu_m[1], rtmu_m[2]), cross(rtmu_m[2], rtmu_m[0]), cross(rtmu_m[0], rtmu_m[1]));
              float rtmu_d = dot(rtmu_m[0], rtmu_c[0]);
              rtmu_NormalMat = abs(rtmu_d) < 1.0e-24 ? rtmu_c : rtmu_c * (1.0 / rtmu_d);
            """);
        if (used[3]) out.append("""
              float rtmu_b = floor(rtmu_look.x / 65536.0);
              float rtmu_g = floor((rtmu_look.x - rtmu_b * 65536.0) / 256.0);
              rtmu_Color *= vec4(rtmu_look.x - rtmu_b * 65536.0 - rtmu_g * 256.0, rtmu_g, rtmu_b, rtmu_look.y) / 255.0;
            """);
        if (used[4]) out.append("  rtmu_UV2 = ivec2(max(rtmu_look.zw, rtmu_Light) + 0.5);\n");
        if (used[5]) out.append("  rtmu_Entity = ivec3(texelFetch(rtmu_Instances, rtmu_i + 4).xyz + 0.5);\n");
        return out.append("}\n").toString();
    }
}
