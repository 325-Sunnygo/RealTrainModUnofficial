package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.RailPartsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import javax.script.ScriptEngine;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * レール描画。本家 RailPartsRenderer と同じく、コア 1 個 × レール (本体・サブレール) ごとに
 * 固定部分を 1 度だけ GPU に置き、動的部分 (renderRailDynamic) だけを毎フレーム実行する。
 */
public final class RailScriptRenderers {

    private static final Map<String, Scripted> SCRIPTS = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null);
    private static final RailPartsRenderer PLAIN = new RailPartsRenderer();

    private static final Map<BlockPos, RailState> STATES = new HashMap<>();

    /** 明るさを見直す間隔 (フレーム)。レールごとに位相をずらす。 */
    private static final int LIGHT_INTERVAL = 30;
    private static final int SWEEP_INTERVAL = 64;
    private static final int RETRY_FRAMES = 200;
    /** 1 フレームで構築に使う時間の上限。超えた分は次のフレームへ回す。 */
    private static final long BUILD_BUDGET_NANOS = 4_000_000L;

    private static int frame;
    private static long buildNanos;
    private static Level lastLevel;

    private RailScriptRenderers() {
    }

    /** レールコア 1 個分。 */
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

    /** 本家 glLists[currentRailIndex] に当たる 1 本分。 */
    private static final class Part {
        RailDefinition definition;
        MqoModelLoader.MqoModel model;
        GLRecorder recorder;
        List<MeshCapture.Section> mesh;
        boolean stale = true;
        boolean meshDirty = true;
        int retryFrame = Integer.MIN_VALUE;
        int bakedLight;
        long scriptLight;
        /** 動的部分 (分岐のトングなど) の記録 */
        ScriptRecorder.Slot dynamic = new ScriptRecorder.Slot();

        void closeMesh() {
            if (this.mesh != null) {
                this.mesh.forEach(MeshCapture.Section::close);
                this.mesh = null;
            }
        }
    }

    public static void invalidateAll() {
        SCRIPTS.clear();
        clearRenderCaches();
    }

    public static void clearRenderCaches() {
        STATES.values().forEach(RailState::close);
        STATES.clear();
    }

    /** 線形が変わった時。今のメッシュは次の構築が済むまで描き続ける。 */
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

    /** コアの描画の最初に 1 回呼ぶ。 */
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
            // 初回は位相を散らし、同じフレームに確認が集中しないようにする。
            state.lightFrame = state.lightFrame == Integer.MIN_VALUE
                ? frame - Math.floorMod(pos.hashCode(), LIGHT_INTERVAL) : frame;
        }
    }

    /** @param index 0 = 本体、1.. = subRails (本家 currentRailIndex) */
    public static void render(TileEntityLargeRailCore core, RailMap[] maps, int index, RailDefinition definition,
                              MqoModelLoader.MqoModel model, float partialTick, PoseStack poseStack,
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
        Scripted scripted = get(definition);
        RailPartsRenderer renderer = scripted == null ? PLAIN : scripted.renderer;

        if (part.stale && frame >= part.retryFrame && buildNanos < BUILD_BUDGET_NANOS) {
            long start = System.nanoTime();
            recordStatic(core, maps, index, part, renderer, scripted != null, partialTick);
            buildNanos += System.nanoTime() - start;
        } else if (state.checkLight && part.recorder != null && !part.stale) {
            refreshLight(core, maps, part);
        }

        if (part.recorder != null && part.recorder.hasGeometry()) {
            drawStatic(part, poseStack, buffer, packedLight, packedOverlay);
        }
        if (scripted != null) {
            drawDynamic(core, index, part, scripted, partialTick, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    private static void recordStatic(TileEntityLargeRailCore core, RailMap[] maps, int index, Part part,
                                     RailPartsRenderer renderer, boolean scripted, float partialTick) {
        GLRecorder recorder = new GLRecorder();
        GLRecorder.activate(recorder);
        try {
            renderer.modelGroupNames = part.model.getOriginalGroupNames();
            renderer.currentRailIndex = index;
            if (scripted) {
                renderer.renderRailStatic(core, 0.0D, 0.0D, 0.0D, partialTick, 0);
            } else {
                renderer.renderStaticParts(core, 0.0D, 0.0D, 0.0D);
            }
            part.recorder = recorder;
            part.stale = false;
            part.meshDirty = true;
            part.scriptLight = recorder.hasScriptBrightness() ? lightAlong(core.getLevel(), maps) : 0L;
        } catch (Throwable t) {
            // 毎フレーム失敗し続けないよう間隔を空けて試す。
            part.retryFrame = frame + RETRY_FRAMES;
            logFailure(part.definition, core.getBlockPos(), "static", t);
        } finally {
            GLRecorder.deactivate();
            renderer.currentRailIndex = 0;
        }
    }

    /** 明るさだけが変わった時は線形計算もスクリプトもやり直さない。 */
    private static void refreshLight(TileEntityLargeRailCore core, RailMap[] maps, Part part) {
        Level level = core.getLevel();
        if (part.recorder.resampleBrightness((x, y, z) -> RailPartsRenderer.sampleBrightness(level, x, y, z))) {
            part.meshDirty = true;
        }
        if (part.recorder.hasScriptBrightness()) {
            // スクリプト自身が明るさを読んで設定している物は、実行し直さないと更新できない。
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
        if (ShaderCompat.active()) {
            replay(part.recorder, poseStack, buffer, packedLight, packedOverlay, part.model);
            return;
        }
        boolean lightChanged = part.recorder.usesAmbientBrightness() && part.bakedLight != packedLight;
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
                RailDrawQueue.enqueue(section.vbo(), section.renderType(), poseStack);
            }
        }
    }

    private static List<MeshCapture.Section> bake(Part part, int packedLight, int packedOverlay) {
        MeshCapture.Source source = new MeshCapture.Source();
        boolean previous = MqoModelLoader.captureMode;
        MqoModelLoader.captureMode = true;
        try {
            replay(part.recorder, new PoseStack(), source, packedLight, packedOverlay, part.model);
            return source.upload();
        } catch (RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Rail mesh bake failed for {}", part.definition.getId(), e);
            return List.of();
        } finally {
            MqoModelLoader.captureMode = previous;
        }
    }

    /** スクリプトは内容が変わる物だけ毎フレーム、止まっている分岐は 1 tick に 1 回だけ実行し、結果はメッシュにまとめる。 */
    private static void drawDynamic(TileEntityLargeRailCore core, int index, Part part, Scripted scripted,
                                    float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay) {
        RailPartsRenderer renderer = scripted.renderer;
        if (!renderer.hasDynamicParts()) {
            return;
        }
        BlockPos pos = core.getBlockPos();
        GLRecorder recorder = ScriptRecorder.record(part.dynamic, ScriptRecorder.currentTick(), partialTick,
            ScriptRecorder.isNearCamera(pos.getX(), pos.getY(), pos.getZ()), target -> {
                GLRecorder.activate(target);
                try {
                    renderer.modelGroupNames = part.model.getOriginalGroupNames();
                    renderer.currentRailIndex = index;
                    renderer.renderRailDynamic(core, 0.0D, 0.0D, 0.0D, partialTick, 0);
                    return true;
                } catch (RuntimeException e) {
                    logFailure(scripted.definition, pos, "dynamic", e);
                    return false;
                } finally {
                    GLRecorder.deactivate();
                    renderer.currentRailIndex = 0;
                }
            });
        if (recorder == null || !recorder.hasGeometry()) {
            return;
        }
        int key = 31 * GLRecorder.mixKey(recorder.contentKey()) + packedLight;
        if (recorder.isViewDependent() || !ObjectMeshCache.draw(part, core, poseStack, key,
                captured -> replay(recorder, new PoseStack(), captured, packedLight, packedOverlay, part.model))) {
            replay(recorder, poseStack, buffer, packedLight, packedOverlay, part.model);
        }
    }

    private static void replay(GLRecorder recorder, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
        VehicleScriptRenderers.replay(recorder, poseStack, buffer, packedLight, packedOverlay, model, null, 0);
    }

    private static final java.util.Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private static void logFailure(RailDefinition definition, BlockPos pos, String phase, Throwable t) {
        String id = definition == null ? "?" : definition.getId();
        if (LOGGED.size() < 256 && LOGGED.add(id + '|' + phase + '|' + t)) {
            RealTrainModUnofficial.LOGGER.warn("Rail {} script failed for {} at {}", phase, id, pos, t);
        }
    }

    // ---- スクリプト読み込み ----

    public static Scripted get(RailDefinition def) {
        if (def == null || def.getScriptPath() == null || def.getScriptPath().isBlank()) {
            return null;
        }
        Scripted s = SCRIPTS.get(def.getId());
        if (s == null) {
            s = create(def);
            SCRIPTS.put(def.getId(), s);
        }
        return s == INVALID ? null : s;
    }

    private static Scripted create(RailDefinition def) {
        try {
            String source = RailPackLoader.readScriptContent(def);
            if (source == null || source.isBlank()) {
                RealTrainModUnofficial.LOGGER.warn("Rail script not readable for {} ({})", def.getId(), def.getScriptPath());
                return INVALID;
            }
            source = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, def.getScriptPath());
            ScriptEngine se = ScriptUtil.doScript(source, def.getScriptPath());
            if (se.get("renderClass") == null) {
                RealTrainModUnofficial.LOGGER.warn("Rail script has no renderClass: {}", def.getId());
                return INVALID;
            }
            jp.ngt.rtm.render.PartsRenderer pr = jp.ngt.rtm.render.PartsRenderer.getRendererWithScript(se);
            if (!(pr instanceof RailPartsRenderer renderer)) {
                return INVALID;
            }
            se.put("renderer", renderer);
            ModelObject modelObject = new ModelObject(new TextureSet[]{new TextureSet(new Material(null))});
            boolean mayModify = ScriptModels.mayModify(source);
            modelObject.model = ScriptModels.load(def.getModelFile(), jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM, mayModify);
            modelObject.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(modelObject.model, def.getTextureOverrides()));
            // Legacy behavior.
            jp.ngt.rtm.modelpack.cfg.RailConfig railCfg = new jp.ngt.rtm.modelpack.cfg.RailConfig();
            railCfg.railName = def.getDisplayName();
            railCfg.ballastWidth = Math.max(1, def.getBallastWidth());
            railCfg.model = new jp.ngt.rtm.modelpack.cfg.ModelConfig.ModelSource();
            railCfg.model.modelFile = def.getModelFile();
            railCfg.model.rendererPath = def.getScriptPath();
            railCfg.scale = def.getModelScale();
            var offset = def.getModelOffset();
            railCfg.offset = new float[]{(float) offset.x, (float) offset.y, (float) offset.z};
            railCfg.init();
            renderer.init(new jp.ngt.rtm.modelpack.modelset.ModelSetRail(railCfg), modelObject);
            if (mayModify) {
                modelObject.model = ScriptModels.settle(modelObject.model, def.getModelFile(), jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
            }
            Scripted scripted = new Scripted(renderer);
            scripted.definition = def;
            return scripted;
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init rail script renderer for {}", def.getId(), t);
            return INVALID;
        }
    }

    public static final class Scripted {
        private final RailPartsRenderer renderer;
        private RailDefinition definition;

        Scripted(RailPartsRenderer renderer) {
            this.renderer = renderer;
        }

        /** railscript group (shouldRenderObject) … */
        public RailPartsRenderer renderer() {
            return this.renderer;
        }
    }
}
