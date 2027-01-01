package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.ArrayDeque;

/** 旧イベントの中で描いた物を出す */
public final class LegacyOverlay {
    private static final LegacyRenderState.Snapshot GUI = new LegacyRenderState.Snapshot(false, true, true, true, true, true, false,
        770, 771, 770, 771, true, 515, 516, .1F, 1029, LegacyRenderState.FLAT, 1, 1, 0, 0);

    private static final ArrayDeque<GLRecorder> FREE = new ArrayDeque<>();

    private LegacyOverlay() {
    }

    public static void gui(GuiGraphics graphics, Runnable body) {
        graphics.flush();
        flat(graphics.pose(), graphics.bufferSource(), GUI, body);
        graphics.flush();
    }

    public static void world(PoseStack pose, Runnable body) {
        var buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        flat(pose, buffer, LegacyRenderState.Snapshot.WORLD, body);
        buffer.endBatch();
    }

    /** TileEntity や Entity の描画の中で使う */
    public static void object(PoseStack pose, MultiBufferSource buffer, int light, Runnable body) {
        draw(new Brush(pose, buffer, light), MaterialPass.SOLID.state(true, false), body);
    }

    private static void flat(PoseStack pose, MultiBufferSource buffer, LegacyRenderState.Snapshot state, Runnable body) {
        boolean bypass = RailwayRenderer.bypass(true);
        try {
            draw(new Brush(pose, buffer, LightTexture.FULL_BRIGHT), state, body);
        } finally {
            RailwayRenderer.bypass(bypass);
        }
    }

    /** 再生の中でまた呼ばれても良い */
    private static void draw(Brush brush, LegacyRenderState.Snapshot state, Runnable body) {
        GLRecorder outer = GLRecorder.active();
        GLRecorder recorder = FREE.isEmpty() ? new GLRecorder() : FREE.pop();
        recorder.clear();
        recorder.state().begin(state);
        try {
            GLRecorder.activate(recorder);
            try {
                body.run();
            } finally {
                GLRecorder.deactivate();
            }
            ScriptReplay.replay(recorder, ScriptReplay.Target.plain(MaterialPass.SOLID), brush);
        } finally {
            recorder.clear();
            FREE.push(recorder);
            if (outer != null) GLRecorder.activate(outer);
        }
    }
}
