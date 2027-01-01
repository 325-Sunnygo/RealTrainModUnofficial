package com.portofino.realtrainmodunofficial.script.legacy;

import com.portofino.realtrainmodunofficial.client.render.ScriptGl;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GL13Facade;
import jp.ngt.ngtlib.renderer.GL14Facade;
import jp.ngt.ngtlib.renderer.OpenGlHelperCompat;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** LWJGL 2 の名前 → 今の名前。ARB / EXT は本体の機能に読み替える */
final class LegacyGl {
    private static final List<Class<?>> FACADES = List.of(GL11Facade.class, GL13Facade.class, GL14Facade.class);
    private static final List<Class<?>> CORE = List.of(GL11Facade.class, GL13Facade.class, GL14Facade.class,
        GL12.class, GL13.class, GL14.class, GL15.class, GL20.class, GL30.class, GL31.class, GL32.class, GL33.class);
    /** glUniform1(FloatBuffer) → glUniform1fv */
    private static final String[] SUFFIXES = {"fv", "iv", "dv", "i64v", "i", "f"};
    private static final Map<String, String> ARB = Map.of("glUseProgramObject", "glUseProgram", "glCreateShaderObject", "glCreateShader",
        "glCreateProgramObject", "glCreateProgram", "glAttachObject", "glAttachShader", "glDetachObject", "glDetachShader");
    private static final Map<String, Integer> CONSTANTS = new HashMap<>();
    /** OpenGlHelper の SRG 名 */
    private static final Map<String, String> HELPER = new HashMap<>();
    private static final Map<String, Object> HELPER_FIELDS = new HashMap<>();

    static {
        read("""
            GL_SHADER_OBJECT 35656 GL_DEPTH_BUFFER 33315 GL_STENCIL_BUFFER 33316 GL_SAMPLER_BUFFER 36290 GL_INT_SAMPLER_2D_RECT 36301
            GL_INT_SAMPLER_BUFFER 36304 GL_UNSIGNED_INT_SAMPLER_2D_RECT 36309 GL_UNSIGNED_INT_SAMPLER_BUFFER 36312 GL_ALPHA32F 34838 GL_ALPHA16F 34844
            GL_RGBA_INTEGER_MODE 36254 GL_ALPHA32UI 36210 GL_ALPHA16UI 36216 GL_ALPHA8UI 36222 GL_ALPHA32I 36228 GL_ALPHA16I 36234 GL_ALPHA8I 36240
            GL_COMPARE_REF_DEPTH_TO_TEXTURE 34894 GL_FRAMEBUFFER_SRGB_CAPABLE 36282 GL_RED_SNORM 36752 GL_RG_SNORM 36753 GL_RGB_SNORM 36754 GL_RGBA_SNORM 36755
            GL_COPY_READ_BUFFER_BINDING 36662 GL_COPY_WRITE_BUFFER_BINDING 36663 GL_TEXTURE_BUFFER_FORMAT 35886 GL_MAX_TEXTURE_COORDS_ARB 34929
            GL_MAX_TEXTURE_IMAGE_UNITS_ARB 34930 GL_SRGB 35904 GL_BGR_EXT 32992 GL_BGRA_EXT 32993 GL_RESCALE_NORMAL_EXT 32826
            GL_MAX_TEXTURE_LOD_BIAS_EXT 34045 GL_TEXTURE_FILTER_CONTROL_EXT 34048 GL_TEXTURE_LOD_BIAS_EXT 34049
            """, (name, value) -> CONSTANTS.put(name, Integer.valueOf(value)));
        read("""
            func_153180_a glDeleteShader func_153175_a glGetProgrami func_153186_a glRenderbufferStorage func_153188_a glFramebufferTexture2D
            func_153194_a glGetUniformLocation func_153169_a glShaderSource func_176071_a glBufferData func_153168_a glUniform1
            func_153181_a glUniform1 func_153173_a glUniformMatrix2 func_153195_b glCreateShader func_153178_b glAttachShader
            func_153190_b glFramebufferRenderbuffer func_153164_b glGetAttribLocation func_153177_b glUniform2 func_153182_b glUniform2
            func_153189_b glUniformMatrix3 func_153170_c glCompileShader func_153157_c glGetShaderi func_153191_c glUniform3
            func_153192_c glUniform3 func_153160_c glUniformMatrix4 func_153183_d glCreateProgram func_153161_d glUseProgram
            func_153158_d glGetShaderInfoLog func_153159_d glUniform4 func_153162_d glUniform4 func_176073_e glGenBuffers
            func_153187_e glDeleteProgram func_153166_e glGetProgramInfoLog func_153179_f glLinkProgram func_153163_f glUniform1i
            func_153165_e glGenFramebuffers func_176074_g glDeleteBuffers func_176072_g glBindBuffer func_153185_f glGenRenderbuffers
            func_153184_g glDeleteRenderbuffers func_153171_g glBindFramebuffer func_153174_h glDeleteFramebuffers func_153176_h glBindRenderbuffer
            func_153167_i glCheckFramebufferStatus
            """, HELPER::put);
        read("""
            field_153198_e 36160 field_153199_f 36161 field_153200_g 36064 field_153201_h 36096 field_153202_i 36053 field_153203_j 36054
            field_153204_k 36055 field_153205_l 36059 field_153206_m 36060 field_153207_o 35714 field_153208_p 35713 field_153209_q 35633
            field_153210_r 35632 field_176096_r 33986 field_176095_s 34160 field_176094_t 34165 field_176093_u 34167 field_176092_v 34166
            field_176091_w 34168 field_176099_x 34161 field_176098_y 34176 field_176097_z 34177 field_176080_A 34178 field_176081_B 34192
            field_176082_C 34193 field_176076_D 34194 field_176077_E 34162 field_176078_F 34184 field_176079_G 34185 field_176084_H 34186
            field_176085_I 34200 field_176086_J 34201 field_176087_K 34202 field_176089_P 34962 field_148826_e 35044
            """, (name, value) -> HELPER_FIELDS.put(name, Integer.valueOf(value)));
        read("""
            field_153211_u true field_148825_d true field_153213_x true field_153197_d false field_181063_b false field_181062_Q false field_153214_y false
            field_153215_z false field_176088_V false field_176090_Y false
            """, (name, value) -> HELPER_FIELDS.put(name, Boolean.valueOf(value)));
        HELPER_FIELDS.put("field_153196_B", "");
        HELPER_FIELDS.put("field_183030_aa", "");
    }

    private LegacyGl() {
    }

    private static void read(String table, java.util.function.BiConsumer<String, String> out) {
        String[] words = table.trim().split("\\s+");
        for (int i = 0; i < words.length; i += 2) {
            out.accept(words[i], words[i + 1]);
        }
    }

    static boolean owns(Class<?> type) {
        return type.getName().startsWith("org.lwjgl.opengl.") || FACADES.contains(type) || type == OpenGlHelperCompat.class;
    }

    /** そのままで良ければ空のまま */
    static void collect(LegacyMember member, Class<?> owner, String name) {
        if (owner == OpenGlHelperCompat.class) {
            Object value = HELPER_FIELDS.get(name);
            String actual = HELPER.get(name);
            if (value != null) {
                member.addConstant(value);
            } else if (actual != null) {
                find(member, GL20.class, actual);
                if (member.isEmpty()) {
                    add(member, GL20.class, actual);
                }
            }
            return;
        }
        Integer constant = CONSTANTS.get(name);
        if (constant != null && !has(owner, name)) {
            member.addConstant(constant);
        } else if (name.startsWith("gl")) {
            find(member, owner, name);
        }
    }

    private static void find(LegacyMember member, Class<?> owner, String name) {
        boolean core = owner.getSimpleName().startsWith("GL");
        String plain = core ? name : name.replaceFirst("(ARB|EXT|APPLE|ATI|NV)$", "");
        plain = core ? plain : ARB.getOrDefault(plain, plain);
        if (add(member, ScriptGl.class, plain) || core && has(owner, name)) {
            return;
        }
        for (Class<?> type : CORE) {
            if (add(member, type, plain)) {
                return;
            }
        }
        for (Class<?> type : CORE) {
            boolean found = false;
            for (String suffix : SUFFIXES) {
                found |= add(member, type, plain + suffix);
            }
            if (found) {
                return;
            }
        }
        if (!core || member.isEmpty()) {
            for (String suffix : SUFFIXES) {
                add(member, owner, plain + suffix);
            }
        }
    }

    private static boolean add(LegacyMember member, Class<?> type, String name) {
        boolean found = false;
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && Modifier.isStatic(method.getModifiers()) && Modifier.isPublic(method.getModifiers())) {
                member.addInstance(method);
                found = true;
            }
        }
        return found;
    }

    private static boolean has(Class<?> type, String name) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        try {
            return type.getField(name) != null;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
