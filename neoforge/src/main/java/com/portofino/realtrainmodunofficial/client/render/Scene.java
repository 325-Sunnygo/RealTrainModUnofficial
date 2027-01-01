package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import com.portofino.realtrainmodunofficial.client.render.gpu.Extent;
import com.portofino.realtrainmodunofficial.client.render.gpu.Stream;
import com.portofino.realtrainmodunofficial.client.render.gpu.Surface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.ArrayList;

/** 置いた物を 1 つずつ描く。スクリプトの番でなければ、前に渡した物をそのまま渡す */
public final class Scene {
    /** スクリプトの番を、1 tick の中で物ごとにずらす数 */
    private static final int PHASES = 16;
    /** その場で書く頂点。entry: 記録の場所 */
    private record Span(Stream stream, int from, Object entry) {}
    private static final ArrayList<Span> spans = new ArrayList<>();
    private static Drawn current;
    private static boolean recording, late;
    /** 記録を全部やり直す印 */
    private static int version;

    private Scene() {}

    /** モデルか描画の設定が変わった */
    public static void invalidate() { version++; }

    /** 世界の時間が止まっていても進む */
    static int tick() { return Minecraft.getInstance().gui.getGuiTicks(); }

    /** 物ごとにずらした時刻 (tick) */
    static double clock(Object owner, float partialTick) {
        Object phase = current == null ? owner : current;
        return tick() + partialTick - (System.identityHashCode(phase) % PHASES) / (double) PHASES;
    }

    /**
     * 止まっている物
     * @param shape 形の元。変わったら記憶を捨てる
     */
    public static void draw(Drawn drawn, Object shape, int light, float partialTick, PoseStack pose, MultiBufferSource buffer, Runnable full) {
        draw(drawn, shape, light, partialTick, pose, buffer, true, full);
    }

    /** 動く物。範囲だけ測る */
    public static void move(Drawn drawn, Object shape, PoseStack pose, Runnable full) {
        draw(drawn, shape, 0, 0, pose, null, false, full);
    }

    private static void draw(Drawn drawn, Object shape, int light, float partialTick, PoseStack pose, MultiBufferSource buffer,
                             boolean still, Runnable full) {
        if (current != null) {
            full.run();
            return;
        }
        var at = pose.last().pose();
        boolean main = Sight.watching();
        current = drawn;
        try {
            if (!RailwayRenderer.meshing() || MirrorRenderer.rendering()) {
                full.run();
                return;
            }
            RailwayRenderer.next();
            int tick = still ? (int) Math.floor(clock(drawn, partialTick)) : 0;
            int state = 31 * version + LegacyRenderTypes.stamp();
            Tape tape = drawn.tape;
            if (still && tape != null && Extent.still(at) && tape.fits(shape, tick, light, state)) {
                tape.place(at);
                if (tape.replay(false)) {
                    if (tape.later()) LatePass.submit(pose, buffer, tape);
                    return;
                }
            }
            if (!main) {
                full.run();
                return;
            }
            drawn.extent.begin(shape, at);
            recording = still && Extent.still(at);
            if (recording) {
                if (tape == null) drawn.tape = tape = new Tape();
                tape.begin(shape, tick, light, state, at);
            }
            RailwayRenderer.measure(drawn.extent);
            full.run();
        } finally {
            finish();
        }
    }

    private static void finish() {
        for (int i = 0; i < spans.size(); i++) {
            Span span = spans.get(i);
            int to = span.stream.size();
            for (int j = spans.size() - 1; j > i; j--) if (spans.get(j).stream == span.stream) to = spans.get(j).from;
            if (to == span.from) continue;
            current.extent.add(span.stream, span.from, to);
            if (recording && span.entry != null) current.tape.write(span.entry, span.stream.copy(span.from, to));
        }
        spans.clear();
        RailwayRenderer.measure(null);
        recording = late = false;
        current = null;
    }

    /** これから stream に書く。upright: カメラの行列のまま */
    static void writes(Stream stream, Surface surface, int layer, boolean upright) {
        if (current() == null) return;
        if (!upright) live();
        spans.add(new Span(stream, stream.size(), recording ? current.tape.reserve(late, surface, layer) : null));
    }

    /** 今描いている物の、次のフレームにも使える記録。無ければ null */
    static Tape tape() { return recording ? current.tape : null; }

    static boolean late() { return late; }

    /** 今描いている物は毎フレーム変わる */
    public static void live() {
        if (recording) current.tape.live();
    }

    static Drawn current() { return Sight.watching() ? current : null; }
    static boolean isRecording() { return recording; }

    /** 後で描く分を、元の物の続きとして描く */
    static void resume(Drawn drawn, boolean record, Runnable draw) {
        current = drawn;
        recording = record;
        late = true;
        RailwayRenderer.measure(drawn == null ? null : drawn.extent);
        try {
            if (record) drawn.tape.next();
            draw.run();
        } finally {
            finish();
        }
    }
}
