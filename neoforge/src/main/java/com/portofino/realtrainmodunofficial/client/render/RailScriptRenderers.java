package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.render.RailPartsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** レールの描画。固定部分は 1 度だけ作る */
public final class RailScriptRenderers {

    private static final Map<BlockPos, RailState> STATES = new HashMap<>();

    /** 明るさを見直す間隔 (フレーム) */
    private static final int LIGHT_INTERVAL = 30;
    private static final int SWEEP_INTERVAL = 64;
    private static final int RETRY_FRAMES = 200;
    /** 1 フレームで組み立てに使う時間 */
    private static final long BUILD_BUDGET_NANOS = 4_000_000L;

    private static int frame;
    private static long buildNanos;
    private static Level lastLevel;

    private RailScriptRenderers() {
    }

    /** コア 1 個分 */
    private static final class RailState {
        TileEntityLargeRailCore core;
        final List<Part> parts = new ArrayList<>(1);
        int lightFrame = Integer.MIN_VALUE;
        boolean checkLight;

        Part part(int index) {
            while (this.parts.size() <= index) {
                this.parts.add(new Part());
            }
            return this.parts.get(index);
        }

        void markStale() {
            for (Part part : this.parts) {
                part.stale = true;
                part.retryFrame = Integer.MIN_VALUE;
            }
        }

        void close() {
            this.parts.forEach(Part::closeMesh);
            this.parts.clear();
        }
    }

    /** レール 1 本分 */
    private static final class Part {
        RailDefinition definition;
        PackModel model;
        GLRecorder recorder;
        List<MeshCapture.Section> mesh;
        boolean stale = true;
        boolean meshDirty = true;
        int retryFrame = Integer.MIN_VALUE;
        int bakedLight;
        long scriptLight;
        /** 動く部分の記録 */
        ScriptRecorder.Slot dynamic = new ScriptRecorder.Slot();

        void closeMesh() {
            if (this.mesh != null) {
                this.mesh.forEach(RailwayRenderer::retire);
                this.mesh = null;
            }
        }
    }

    public static void clearRenderCaches() {
        STATES.values().forEach(RailState::close);
        STATES.clear();
    }

    /** 線形が変わった時。済むまで今の形を描く */
    public static void invalidate(BlockPos pos) {
        RailState state = STATES.get(pos);
        if (state != null) {
            state.markStale();
        }
    }

    public static void beginFrame() {
        frame++;
        buildNanos = 0L;
        Level level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            clearRenderCaches();
            lastLevel = level;
        }
        if (frame % SWEEP_INTERVAL == 0) {
            STATES.values().removeIf(state -> {
                if (state.core.isRemoved()) {
                    state.close();
                    return true;
                }
                return false;
            });
        }
    }

    /** コアの最初に 1 回 */
    public static void beginCore(TileEntityLargeRailCore core) {
        BlockPos pos = core.getBlockPos();
        RailState state = STATES.computeIfAbsent(pos, k -> new RailState());
        state.core = core;
        if (core.shouldRerenderRail) {
            core.shouldRerenderRail = false;
            state.markStale();
        }
        state.checkLight = state.lightFrame == Integer.MIN_VALUE || frame - state.lightFrame >= LIGHT_INTERVAL;
        if (state.checkLight) {
            // 確認が同じフレームに集中しないよう散らす
            state.lightFrame = state.lightFrame == Integer.MIN_VALUE
                ? frame - Math.floorMod(pos.hashCode(), LIGHT_INTERVAL) : frame;
        }
    }

    /** index: 0 本体、1〜 subRails */
    public static void render(TileEntityLargeRailCore core, RailMap[] maps, int index, RailDefinition definition,
                              PackModel model, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay) {
        RailState state = STATES.get(core.getBlockPos());
        if (state == null) {
            return;
        }
        Part part = state.part(index);
        if (part.definition != definition || part.model != model) {
            part.closeMesh();
            part.definition = definition;
            part.model = model;
            part.recorder = null;
            part.dynamic = new ScriptRecorder.Slot();
            part.stale = true;
            part.retryFrame = Integer.MIN_VALUE;
        }
        if (!(model.renderer instanceof RailPartsRenderer renderer)) return;

        if (part.stale && frame >= part.retryFrame && buildNanos < BUILD_BUDGET_NANOS) {
            long start = System.nanoTime();
            recordStatic(core, maps, index, part, renderer, partialTick);
            buildNanos += System.nanoTime() - start;
        } else if (state.checkLight && part.recorder != null && !part.stale
                && !com.portofino.realtrainmodunofficial.client.ShaderCompat.shadowPass()) {
            refreshLight(core, maps, part);
        }

        if (part.recorder != null && part.recorder.hasGeometry()) {
            drawStatic(part, poseStack, buffer, packedLight, packedOverlay);
        }
        if (model.spec.scripted()) {
            drawDynamic(core, index, part, renderer, partialTick, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    private static void recordStatic(TileEntityLargeRailCore core, RailMap[] maps, int index, Part part,
                                     RailPartsRenderer renderer, float partialTick) {
        GLRecorder recorder = new GLRecorder();
        try {
            renderer.currentRailIndex = index;
            part.model.recordOnce(recorder, MaterialPass.SOLID, true, () -> renderer.renderRailStatic(core, 0.0D, 0.0D, 0.0D, partialTick, 0));
            part.recorder = recorder;
            part.stale = false;
            part.meshDirty = true;
            part.scriptLight = recorder.hasScriptBrightness() ? lightAlong(core.getLevel(), maps) : 0L;
        } catch (Throwable t) {
            // 失敗したら間を空ける
            part.retryFrame = frame + RETRY_FRAMES;
            logFailure(part.definition, core.getBlockPos(), "static", t);
        } finally {
            renderer.currentRailIndex = 0;
        }
    }

    /** 明るさだけ変わった時 */
    private static void refreshLight(TileEntityLargeRailCore core, RailMap[] maps, Part part) {
        Level level = core.getLevel();
        if (part.recorder.resampleBrightness((x, y, z) -> RailPartsRenderer.sampleBrightness(level, x, y, z))) {
            part.meshDirty = true;
        }
        if (part.recorder.hasScriptBrightness()) {
            // スクリプトが読んだ明るさは実行し直す
            long light = lightAlong(level, maps);
            if (light != part.scriptLight) {
                part.stale = true;
            }
        }
    }

    private static long lightAlong(Level level, RailMap[] maps) {
        long hash = 1L;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (RailMap map : maps) {
            if (map == null) {
                continue;
            }
            int split = Mth.clamp((int) map.getLength(), 1, 256);
            for (int i = 0; i <= split; i++) {
                double[] point = map.getRailPos(split, i);
                pos.set(Mth.floor(point[1]), Mth.floor(map.getRailHeight(split, i) + 0.25D), Mth.floor(point[0]));
                hash = hash * 31L + LevelRenderer.getLightColor(level, pos);
            }
        }
        return hash;
    }

    private static void drawStatic(Part part, PoseStack poseStack, MultiBufferSource buffer,
                                   int packedLight, int packedOverlay) {
        boolean lightChanged = part.recorder.usesAmbientBrightness() && part.bakedLight != packedLight
            && !com.portofino.realtrainmodunofficial.client.ShaderCompat.shadowPass();
        if ((part.mesh == null || part.meshDirty || lightChanged) && buildNanos < BUILD_BUDGET_NANOS) {
            long start = System.nanoTime();
            List<MeshCapture.Section> baked = bake(part, packedLight, packedOverlay);
            part.closeMesh();
            part.mesh = baked;
            part.meshDirty = false;
            part.bakedLight = packedLight;
            buildNanos += System.nanoTime() - start;
        }
        if (part.mesh != null) {
            for (MeshCapture.Section section : part.mesh) {
                section.draw(poseStack, buffer);
            }
        }
    }

    private static List<MeshCapture.Section> bake(Part part, int packedLight, int packedOverlay) {
        MeshCapture.Source source = new MeshCapture.Source();
        // エンジンを通さず頂点を受け取る
        boolean previous = RailwayRenderer.bypass(true);
        try {
            part.model.replayOnce(part.recorder, MaterialPass.SOLID, 0, new Brush(new PoseStack(), source, packedLight, packedOverlay));
            return source.upload();
        } catch (RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Rail mesh bake failed for {}", part.definition.getId(), e);
            return List.of();
        } finally {
            RailwayRenderer.bypass(previous);
        }
    }

    /** 変わる物は毎フレーム、止まった分岐は 1 tick に 1 回 */
    private static void drawDynamic(TileEntityLargeRailCore core, int index, Part part, RailPartsRenderer renderer,
                                    float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay) {
        if (!renderer.hasDynamicParts()) {
            return;
        }
        ScriptRecorder.record(part.dynamic, ScriptRecorder.currentTick(), partialTick, ScriptRecorder.samples(core), slot -> {
            try {
                renderer.currentRailIndex = index;
                part.model.recordOnce(slot.next(0), MaterialPass.SOLID, true, () -> renderer.renderRailDynamic(core, 0.0D, 0.0D, 0.0D, partialTick, 0));
            } catch (RuntimeException e) {
                logFailure(part.definition, core.getBlockPos(), "dynamic", e);
            } finally {
                renderer.currentRailIndex = 0;
            }
        });
        if (part.dynamic.count() > 0 && part.dynamic.get(0).hasGeometry()) {
            part.model.replayOnce(part.dynamic.get(0), MaterialPass.SOLID, 0, new Brush(poseStack, buffer, packedLight, packedOverlay));
        }
    }

    private static final java.util.Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private static void logFailure(RailDefinition definition, BlockPos pos, String phase, Throwable t) {
        String id = definition == null ? "?" : definition.getId();
        if (LOGGED.size() < 256 && LOGGED.add(id + '|' + phase + '|' + t)) {
            RealTrainModUnofficial.LOGGER.warn("Rail {} script failed for {} at {}", phase, id, pos, t);
        }
    }

}
