package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** 自前シェーダー */
final class Program {
    static final int INSTANCES = 3, TABLE = 4;
    final int id;
    private final int viewProjection, view, base, stride, mode, textureOffset, modulator, diffuse, light0, light1, fogShape,
        lamps, lamp, lampColor, slope, slopeBlock, slopeSky, slopeFrom, textured, lit, fog, fogStart, fogEnd, fogColor, alphaFunction, alphaReference;
    private int lastBase, lastStride, lastMode, lastFlags, lastAlpha;
    private float lastReference, lastU, lastV;
    private Lamps lastLamps;
    int frame = -1;

    /** plain: 室内灯も重ね色も無い物だけ */
    Program(AlphaTest test, boolean plain) throws IOException { this(link(test, plain)); }

    private static int link(AlphaTest test, boolean plain) throws IOException {
        String header = "#version 150\n#define ALPHA " + test.ordinal() + (plain ? "\n#define PLAIN\n" : "\n");
        int vertex = compile(GL20.GL_VERTEX_SHADER, header + source("railway.vsh"));
        int fragment = compile(GL20.GL_FRAGMENT_SHADER, header + source("railway.fsh"));
        int id = GL20.glCreateProgram();
        GL20.glAttachShader(id, vertex);
        GL20.glAttachShader(id, fragment);
        for (int i = 0; i < OldGlsl.ATTRIBUTES.length; i++) GL20.glBindAttribLocation(id, i, OldGlsl.ATTRIBUTES[i]);
        GL30.glBindFragDataLocation(id, 0, "fragColor");
        GL20.glLinkProgram(id);
        GL20.glDeleteShader(vertex);
        GL20.glDeleteShader(fragment);
        if (GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) == 0) {
            String log = GL20.glGetProgramInfoLog(id);
            GL20.glDeleteProgram(id);
            throw new IllegalStateException("Railway shader did not link: " + log);
        }
        return id;
    }

    /** 繋ぎ終わった物 */
    Program(int id) {
        this.id = id;
        viewProjection = at("uViewProjection"); view = at("uView");
        base = at("uBase"); stride = at("uStride"); mode = at("uMode");
        textureOffset = at("uTextureOffset"); modulator = at("uModulator");
        diffuse = at("uDiffuse"); light0 = at("uLight0"); light1 = at("uLight1");
        fogShape = at("uFogShape"); lamps = at("uLamps"); lamp = at("uLamp"); lampColor = at("uLampColor");
        slope = at("uSlope"); slopeBlock = at("uSlopeBlock"); slopeSky = at("uSlopeSky"); slopeFrom = at("uSlopeFrom");
        textured = at("uTextured"); lit = at("uLit"); fog = at("uFog");
        fogStart = at("uFogStart"); fogEnd = at("uFogEnd"); fogColor = at("uFogColor");
        alphaFunction = at("uAlphaFunction"); alphaReference = at("uAlphaReference");
        GL20.glUseProgram(id);
        GL20.glUniform1i(at("uTexture"), 0);
        GL20.glUniform1i(at("uOverlayMap"), 1);
        GL20.glUniform1i(at("uLightMap"), 2);
        GL20.glUniform1i(at("uInstances"), INSTANCES);
        GL20.glUniform1i(at("uTable"), TABLE);
    }

    private int at(String name) { return GL20.glGetUniformLocation(id, name); }

    private static String source(String name) throws IOException {
        var location = ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", "railway/" + name);
        try (var input = Minecraft.getInstance().getResourceManager().open(location)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static int compile(int type, String source) {
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0) {
            String log = GL20.glGetShaderInfoLog(shader);
            GL20.glDeleteShader(shader);
            throw new IllegalStateException("Railway shader did not compile: " + log);
        }
        return shader;
    }

    /** 1 回の描画で共通の値 */
    void begin(int frame, Matrix4f matrix, Matrix4f view, Vector3f[] lights) {
        if (this.frame == frame) return;
        this.frame = frame;
        lastFlags = lastAlpha = -1;
        lastReference = lastU = lastV = Float.NaN;
        lastBase = lastStride = lastMode = Integer.MIN_VALUE;
        lastLamps = null;
        try (var stack = MemoryStack.stackPush()) {
            GL20.glUniformMatrix4fv(viewProjection, false, matrix.get(stack.mallocFloat(16)));
            if (this.view >= 0) GL20.glUniformMatrix4fv(this.view, false, view.get(stack.mallocFloat(16)));
        }
        float[] color = RenderSystem.getShaderColor(), fogged = RenderSystem.getShaderFogColor();
        GL20.glUniform4f(modulator, color[0], color[1], color[2], color[3]);
        GL20.glUniform3f(light0, lights[0].x, lights[0].y, lights[0].z);
        GL20.glUniform3f(light1, lights[1].x, lights[1].y, lights[1].z);
        GL20.glUniform1i(fogShape, RenderSystem.getShaderFogShape() == FogShape.SPHERE ? 0 : 1);
        GL20.glUniform1f(fogStart, RenderSystem.getShaderFogStart());
        GL20.glUniform1f(fogEnd, RenderSystem.getShaderFogEnd());
        GL20.glUniform4f(fogColor, fogged[0], fogged[1], fogged[2], fogged[3]);
        GL20.glUniform1i(lamps, 0);
        GL20.glUniform1i(slope, 0);
    }

    void surface(Surface surface) {
        int flags = (surface.textured() ? 1 : 0) | (surface.fog() ? 2 : 0) | (surface.lit() ? 4 : 0) | surface.light() << 3;
        if (flags != lastFlags) {
            lastFlags = flags;
            GL20.glUniform1i(textured, flags & 1);
            GL20.glUniform1i(fog, flags >> 1 & 1);
            GL20.glUniform1i(lit, flags >> 2 & 1);
            GL20.glUniform1i(diffuse, flags >> 3);
        }
        if (surface.offsetU() != lastU || surface.offsetV() != lastV)
            GL20.glUniform2f(textureOffset, lastU = surface.offsetU(), lastV = surface.offsetV());
        if (alphaFunction >= 0 && (surface.alphaFunction() != lastAlpha || surface.alphaReference() != lastReference)) {
            GL20.glUniform1i(alphaFunction, lastAlpha = surface.alphaFunction());
            GL20.glUniform1f(alphaReference, lastReference = surface.alphaReference());
        }
    }

    void lamps(Lamps value) {
        if (value == lastLamps) return;
        lastLamps = value;
        int count = value == null ? 0 : Math.min(Lamps.MAX, value.positions().length / 3);
        GL20.glUniform1i(lamps, count);
        float[] s = value == null ? null : value.slope();
        GL20.glUniform1i(slope, s == null ? 0 : 1);
        if (s != null) {
            GL20.glUniform4f(slopeBlock, s[0], s[1], s[2], s[3]);
            GL20.glUniform4f(slopeSky, s[4], s[5], s[6], s[7]);
            GL20.glUniform2f(slopeFrom, s[8], s[9]);
        }
        if (count == 0) return;
        GL20.glUniform3fv(lamp, Arrays.copyOf(value.positions(), count * 3));
        GL20.glUniform3f(lampColor, value.red(), value.green(), value.blue());
    }

    /** 表の場所と引き方 */
    void place(Draw draw) {
        if (draw.table != lastBase) GL20.glUniform1i(base, lastBase = draw.table);
        if (draw.stride != lastStride) GL20.glUniform1i(stride, lastStride = draw.stride);
        if (draw.mode != lastMode) GL20.glUniform1i(mode, lastMode = draw.mode);
    }

    void delete() { GL20.glDeleteProgram(id); }
}
