package com.portofino.realtrainmodunofficial.client.render.gpu;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

/** 影パックでの材質 */
final class PackSurface {
    private static final int TRIANGLES = 4, PATCHES = 14;
    private final RenderType type;
    private final ShaderInstance shader;
    /** 表を読めないプログラムなら null */
    final PackShader instanced;
    final int primitive;
    private final Matrix4f view, projection, pose = new Matrix4f(), work = new Matrix4f();
    private final boolean iris;
    private final int light, entity;

    PackSurface(RenderType type, Matrix4f view) {
        this.type = type;
        this.view = view;
        projection = RenderSystem.getProjectionMatrix();
        type.setupRenderState();
        shader = RenderSystem.getShader();
        if (shader == null) {
            type.clearRenderState();
            throw new IllegalStateException("Missing entity shader");
        }
        iris = shader.getClass().getName().equals("net.irisshaders.iris.pipeline.programs.ExtendedShader");
        color(1, 1, 1, 1);
        apply(view);
        instanced = PackShader.of(shader.getId());
        light = PackShader.attributes(shader.getId()).get(PackShader.LIGHT);
        entity = PackShader.attributes(shader.getId()).get(PackShader.ENTITY);
        primitive = ShaderCompat.tessellated() ? PATCHES : TRIANGLES;
    }

    int program() { return shader.getId(); }

    private void apply(Matrix4f modelView) {
        shader.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, modelView, projection, Minecraft.getInstance().getWindow());
        shader.apply();
    }

    private void color(float red, float green, float blue, float alpha) {
        if (shader.COLOR_MODULATOR == null) return;
        float[] base = RenderSystem.getShaderColor();
        shader.COLOR_MODULATOR.set(red * base[0], green * base[1], blue * base[2], alpha * base[3]);
    }

    /** 表なしで 1 つ描く */
    void single(float[] instances, int at) {
        pose.set(instances[at], instances[at + 4], instances[at + 8], 0, instances[at + 1], instances[at + 5], instances[at + 9], 0,
            instances[at + 2], instances[at + 6], instances[at + 10], 0, instances[at + 3], instances[at + 7], instances[at + 11], 1);
        pose.mulLocal(view);
        int color = (int) instances[at + 12];
        color((color & 255) / 255F, (color >> 8 & 255) / 255F, (color >> 16 & 255) / 255F, instances[at + 13] / 255F);
        if (iris && shader.MODEL_VIEW_MATRIX != null) {
            shader.MODEL_VIEW_MATRIX.set(pose);
            shader.MODEL_VIEW_MATRIX.upload();
            upload(shader.getUniform("ModelViewMatInverse"), work.set(pose).invert());
            Uniform normal = shader.getUniform("NormalMat");
            if (normal != null) {
                normal.set(new Matrix3f(pose).invert().transpose());
                normal.upload();
            }
            if (shader.COLOR_MODULATOR != null) shader.COLOR_MODULATOR.upload();
        } else {
            apply(pose);
        }
        if (light >= 0) GL30.glVertexAttribI2i(light, (int) instances[at + 14], (int) instances[at + 15]);
        if (entity >= 0) GL30.glVertexAttribI3i(entity, (int) instances[at + 16], (int) instances[at + 17], (int) instances[at + 18]);
    }

    private static void upload(Uniform uniform, Matrix4f value) {
        if (uniform == null) return;
        uniform.set(value);
        uniform.upload();
    }

    void close() {
        if (instanced != null) instanced.end();
        shader.clear();
        type.clearRenderState();
    }
}
