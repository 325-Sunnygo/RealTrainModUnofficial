package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** スクリプトが変えた投影と色マスク。その間はその場で描く */
final class ScriptScreen implements AutoCloseable {
    private final MultiBufferSource buffer;
    private final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
    private final VertexSorting sorting = RenderSystem.getVertexSorting();
    private final boolean bypass = RailwayRenderer.bypass(true);
    private boolean screen;
    private boolean[] mask;

    ScriptScreen(MultiBufferSource buffer) { this.buffer = buffer; }

    void apply(GLRecorder.Cmd command) {
        flush();
        if (command.op == GLRecorder.Op.PROJECTION) project(new Matrix4f().set((float[]) command.payload));
        else mask(command.a != 0, command.b != 0, command.c != 0, command.d != 0);
    }

    /** 単位行列ならワールドに戻る */
    private void project(Matrix4f matrix) {
        boolean leave = matrix.equals(new Matrix4f());
        if (screen == leave) {
            var stack = RenderSystem.getModelViewStack();
            if (leave) stack.popMatrix();
            else stack.pushMatrix().identity();
            RenderSystem.applyModelViewMatrix();
        }
        screen = !leave;
        RenderSystem.setProjectionMatrix(leave ? projection : matrix, leave ? sorting : VertexSorting.ORTHOGRAPHIC_Z);
    }

    private void mask(boolean red, boolean green, boolean blue, boolean alpha) {
        if (mask == null) {
            var values = BufferUtils.createByteBuffer(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, values);
            mask = new boolean[]{values.get(0) != 0, values.get(1) != 0, values.get(2) != 0, values.get(3) != 0};
        }
        RenderSystem.colorMask(red, green, blue, alpha);
    }

    private void flush() {
        if (LegacyColorBuffer.root(buffer) instanceof MultiBufferSource.BufferSource source) source.endBatch();
    }

    @Override public void close() {
        flush();
        if (mask != null) RenderSystem.colorMask(mask[0], mask[1], mask[2], mask[3]);
        if (screen) project(new Matrix4f());
        RailwayRenderer.bypass(bypass);
    }
}
