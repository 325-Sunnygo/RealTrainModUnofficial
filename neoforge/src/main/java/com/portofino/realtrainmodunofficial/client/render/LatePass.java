package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.function.BiConsumer;

/** 半透明の地形より後に描く物 (本家 pass 1)。渡された順 */
public final class LatePass {
    private record Draw(PoseStack pose, Matrix4f view, LegacyRenderState.Snapshot state,
                        BiConsumer<PoseStack, MultiBufferSource> render) {}
    private static final ArrayList<Draw> queue = new ArrayList<>();
    private static boolean collecting;

    private LatePass() {}

    static void begin() {
        queue.clear();
        collecting = true;
    }

    public static void submit(PoseStack pose, MultiBufferSource buffer,
                              BiConsumer<PoseStack, MultiBufferSource> render) {
        if (!collecting || ShaderCompat.shadowPass()) {
            render.accept(pose, buffer);
            return;
        }
        var snapshot = new PoseStack();
        snapshot.last().pose().set(pose.last().pose());
        snapshot.last().normal().set(pose.last().normal());
        queue.add(new Draw(snapshot, new Matrix4f(RenderSystem.getModelViewMatrix()),
            LegacyRenderState.playback(), render));
    }

    static void flush(MultiBufferSource.BufferSource buffer) {
        collecting = false;
        if (queue.isEmpty()) return;
        var view = RenderSystem.getModelViewMatrix();
        var inverse = new Matrix4f(view).invert();
        try {
            for (Draw draw : queue) {
                if (!view.equals(draw.view)) {
                    var correction = new Matrix4f(inverse).mul(draw.view);
                    draw.pose.last().pose().mulLocal(correction);
                    draw.pose.last().normal().mulLocal(new org.joml.Matrix3f(correction).invert().transpose());
                }
                try (var state = LegacyRenderState.use(draw.state)) {
                    draw.render.accept(draw.pose, buffer);
                }
            }
            buffer.endBatch();
        } finally {
            queue.clear();
        }
    }
}
