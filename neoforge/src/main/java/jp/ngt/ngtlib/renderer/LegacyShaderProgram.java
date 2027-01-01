package jp.ngt.ngtlib.renderer;

import com.portofino.realtrainmodunofficial.client.render.ScriptGl;
import jp.ngt.ngtlib.io.NGTLog;
import org.lwjgl.opengl.GL20;

/** 頂点と画素の組からプログラムを作る */
public final class LegacyShaderProgram {
    private LegacyShaderProgram() {
    }

    /** 作れなければ -1 (本家) */
    public static int create(String vertexSource, String fragmentSource) {
        int program = GL20.glCreateProgram();
        int[] shaders = {compile(GL20.GL_VERTEX_SHADER, vertexSource), compile(GL20.GL_FRAGMENT_SHADER, fragmentSource)};
        for (int shader : shaders) {
            GL20.glAttachShader(program, shader);
        }
        ScriptGl.glLinkProgram(program);
        for (int shader : shaders) {
            GL20.glDetachShader(program, shader);
            GL20.glDeleteShader(shader);
        }
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) != 0) {
            return program;
        }
        NGTLog.debug("[Shader] %s", GL20.glGetProgramInfoLog(program));
        ScriptGl.glDeleteProgram(program);
        return -1;
    }

    private static int compile(int type, String source) {
        int shader = GL20.glCreateShader(type);
        ScriptGl.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
            NGTLog.debug("[Shader] %s", GL20.glGetShaderInfoLog(shader));
        }
        return shader;
    }
}
