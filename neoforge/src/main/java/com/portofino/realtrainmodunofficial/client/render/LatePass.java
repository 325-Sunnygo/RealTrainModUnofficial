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
    private static final class Draw {
        final PoseStack pose = new PoseStack();
        final Matrix4f view = new Matrix4f();
        LegacyRenderState.Snapshot state;
        Drawn drawn;
        boolean recording;
        /** どちらか */
        BiConsumer<PoseStack, MultiBufferSource> render;
        Tape tape;
    }
    private static final ArrayList<Draw> draws = new ArrayList<>();
    private static int count;
    private static boolean collecting;

    private LatePass() {}

    static void begin() {
        count = 0;
        collecting = true;
    }

    private static boolean now() { return !collecting || ShaderCompat.shadowPass(); }

    public static void submit(PoseStack pose, MultiBufferSource buffer,
                              BiConsumer<PoseStack, MultiBufferSource> render) {
        if (now()) {
            render.accept(pose, buffer);
            return;
        }
        add(pose).render = render;
    }

    /** 前の記録の続き */
    static void submit(PoseStack pose, MultiBufferSource buffer, Tape tape) {
        if (now()) tape.replay(true);
        else add(pose).tape = tape;
    }

    private static Draw add(PoseStack pose) {
        if (count == draws.size()) draws.add(new Draw());
        Draw draw = draws.get(count++);
        draw.pose.last().pose().set(pose.last().pose());
        draw.pose.last().normal().set(pose.last().normal());
        draw.view.set(RenderSystem.getModelViewMatrix());
        draw.state = LegacyRenderState.playback();
        draw.drawn = Scene.current();
        draw.recording = Scene.isRecording();
        draw.render = null;
        draw.tape = null;
        return draw;
    }

    static void flush(MultiBufferSource.BufferSource buffer) {
        collecting = false;
        if (count == 0) return;
        var view = RenderSystem.getModelViewMatrix();
        var inverse = new Matrix4f(view).invert();
        try {
            for (int i = 0; i < count; i++) {
                Draw draw = draws.get(i);
                if (!view.equals(draw.view)) {
                    var correction = new Matrix4f(inverse).mul(draw.view);
                    draw.pose.last().pose().mulLocal(correction);
                    draw.pose.last().normal().mulLocal(new org.joml.Matrix3f(correction).invert().transpose());
                    draw.recording = false;
                }
                RailwayRenderer.next();
                if (draw.tape != null) {
                    draw.tape.replay(true);
                    continue;
                }
                try (var state = LegacyRenderState.use(draw.state)) {
                    Scene.resume(draw.drawn, draw.recording, () -> draw.render.accept(draw.pose, buffer));
                }
            }
            buffer.endBatch();
        } finally {
            for (int i = 0; i < count; i++) {
                Draw draw = draws.get(i);
                draw.render = null;
                draw.tape = null;
                draw.drawn = null;
            }
            count = 0;
        }
    }
}
