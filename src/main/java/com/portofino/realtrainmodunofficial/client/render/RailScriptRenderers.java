package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.RailPartsRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import javax.script.ScriptEngine;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** railrendering (Phase 3 / railrendering ) */
public final class RailScriptRenderers {

    /** script GL11 (mozilla_compat i… */
    private static final String PRELUDE =
            "var GL11 = Java.type('jp.ngt.ngtlib.renderer.GL11Facade');\n" +
            "var GL12 = GL11;\n";

    private static final Map<String, Scripted> CACHE = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null, null);

    /** script rail for RailPartsRenderer (shouldRenderObj… */
    private static final RailPartsRenderer PLAIN = new RailPartsRenderer();
    private static final Map<BlockPos, GLRecorder> PLAIN_CACHE = new HashMap<>();

    /** rail ( rail) cache key ( coordinates| rail ID) */
    private static final Map<String, GLRecorder> SUB_CACHE = new ConcurrentHashMap<>();

    public static void invalidateAll() {CACHE.clear();PLAIN_CACHE.clear();SUB_CACHE.clear();LIGHT_SIGNATURES.clear();RailMeshCache.clear();}
    private RailScriptRenderers() {
    }

    public static Scripted get(RailDefinition def) {
        if (def == null || def.getScriptPath() == null || def.getScriptPath().isBlank()) {
            return null;
        }
        Scripted s = CACHE.computeIfAbsent(def.getId(), id -> create(def));
        return s == INVALID ? null : s;
    }

    private static Scripted create(RailDefinition def) {
        try {
            String source = RailPackLoader.readScriptContent(def);
            if (source == null || source.isBlank()) {
                RealTrainModUnofficial.LOGGER.warn("Rail script not readable for {} ({})", def.getId(), def.getScriptPath());
                return INVALID;
            }
            // ★ //include decompress FQN remap common (PackScriptSou…
            ScriptEngine se = ScriptUtil.doScript(PRELUDE + com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, def.getScriptPath()), def.getScriptPath());
            Object rcName = se.get("renderClass");
            if (rcName == null) {
                RealTrainModUnofficial.LOGGER.warn("Rail script has no renderClass: {}", def.getId());
                return INVALID;
            }
            Class<?> rc = Class.forName(rcName.toString(), true, ScriptUtil.class.getClassLoader());
            Object instance = rc.getDeclaredConstructor().newInstance();
            if (!(instance instanceof RailPartsRenderer renderer)) {
                // vehicle for outer (RailPartsRenderer only)
                return INVALID;
            }
            renderer.setScript(se);
            se.put("renderer", renderer);
            ModelObject modelObject = new ModelObject(new TextureSet[]{new TextureSet(new Material(null))});
            byte[] bytes = NGTFileLoader.findAsset("models/" + def.getModelFile());
            if (bytes == null) bytes = NGTFileLoader.findAsset(def.getModelFile());
            modelObject.model = bytes == null ? new jp.ngt.ngtlib.renderer.model.PolygonModel()
                    : jp.ngt.ngtlib.renderer.model.ModelLoader.parse(bytes, def.getModelFile());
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
            return new Scripted(renderer, se);
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init rail script renderer for {}", def.getId(), t);
            return INVALID;
        }
    }

    /** rail brightness previous from check */
    private static final java.util.Map<BlockPos, Long> LIGHT_SIGNATURES = new java.util.concurrent.ConcurrentHashMap<>();

    /** rail brightness previous from brightness (GLRecorder) mesh … */
    /** renderingframenumber brightnesscheck every frame */
    private static int frameCounter;
    /** brightness interval (frame) */
    private static final int LIGHT_PROBE_INTERVAL = 30;

    /** world切替時に位置依存キャッシュをクリア */
    public static void clearRenderCaches() {
        PLAIN_CACHE.clear();
        SUB_CACHE.clear();
        LIGHT_SIGNATURES.clear();
        for (Scripted s : CACHE.values()) {
            if (s != null && s != INVALID) {
                s.staticCache.clear();
            }
        }
    }

    /** rail 1 / call */
    public static void invalidate(BlockPos pos) {
        PLAIN_CACHE.remove(pos);
        LIGHT_SIGNATURES.remove(pos);
        for (Scripted s : CACHE.values()) {
            if (s != null && s != INVALID) {
                s.staticCache.remove(pos);
            }
        }
        RailMeshCache.invalidate(pos);
    }

    /** frame 1 */
    public static void beginFrame() {
        frameCounter++;
    }

    private static boolean lightChanged(BlockPos pos, TileEntityLargeRailCore be, RailMap[] maps) {
        // ★every frame 1 railup 9 LevelRen…
        int slot = Math.floorMod(pos.hashCode(), LIGHT_PROBE_INTERVAL);
        if (LIGHT_SIGNATURES.containsKey(pos)
                && Math.floorMod(frameCounter, LIGHT_PROBE_INTERVAL) != slot) {
            return false;
        }
        long signature = lightSignature(be, maps);
        Long previous = LIGHT_SIGNATURES.put(pos, signature);
        return previous == null || previous != signature;
    }

    /** railup interval from brightness ★ */
    private static long lightSignature(TileEntityLargeRailCore be, RailMap[] maps) {
        net.minecraft.world.level.Level level = be.getLevel();
        if (level == null || maps == null) {
            return 0L;
        }
        // 5点サンプリングで負荷軽減しつつ明るさ変化を検知
        final int probes = 4;
        long signature = 1L;
        for (RailMap map : maps) {
            if (map == null) {
                signature = signature * 31L + 7L;   // null も状態の一部
                continue;
            }
            // length = count (renderStaticParts count)
            signature = signature * 31L + Math.round(map.getLength() * 64.0D);
            for (int i = 0; i <= probes; i++) {
                double[] p = map.getRailPos(probes, i);
                double h = map.getRailHeight(probes, i);
                // 1/64 block
                signature = signature * 31L + Math.round(p[0] * 64.0D);
                signature = signature * 31L + Math.round(p[1] * 64.0D);
                signature = signature * 31L + Math.round(h * 64.0D);
                net.minecraft.core.BlockPos sp = net.minecraft.core.BlockPos.containing(p[1], h + 0.25D, p[0]);
                int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, sp);
                if (light == 0) {
                    light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, sp.above());
                }
                signature = signature * 31L + light;
            }
        }
        return signature;
    }

    /** script rail originaldefaultrendering ( rear path) */
    public static boolean renderPlain(TileEntityLargeRailCore be, RailMap[] maps, PoseStack poseStack,
                                      MultiBufferSource buffer, int packedLight, int packedOverlay,
                                      MqoModelLoader.MqoModel model) {
        if (be instanceof TileEntityLargeRailSwitchCore) {
            return false;
        }
        BlockPos pos = be.getBlockPos();
        GLRecorder rec = PLAIN_CACHE.get(pos);
        boolean rebuilt = false;
        // every frameupdate ( frame 1 )
        boolean lightChanged = lightChanged(pos, be, maps);
        if (rec == null || be.shouldRerenderRail || lightChanged) {
            rec = new GLRecorder();
            GLRecorder.activate(rec);
            try {
                PLAIN.modelGroupNames = model.getOriginalGroupNames();
                PLAIN.renderStaticParts(be, 0.0D, 0.0D, 0.0D);
            } catch (Throwable t) {
                RealTrainModUnofficial.LOGGER.warn("Plain rail render failed at {}", pos, t);
            } finally {
                GLRecorder.deactivate();
            }
            PLAIN_CACHE.put(pos, rec);
            be.shouldRerenderRail = false;
            rebuilt = true;
        }
        if (RailMeshCache.draw(pos, rec, model, poseStack, packedLight, packedOverlay, rebuilt)) {
            return true;
        }
        replay(rec, poseStack, buffer, packedLight, packedOverlay, model);
        return true;
    }

    /** rail ( rail) 1 model+script */
    public static void renderSubRail(TileEntityLargeRailCore be, RailMap[] maps, float partialTick,
                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                                     RailDefinition subDef, MqoModelLoader.MqoModel subModel, int railIndex) {
        // ★ front TileEntityLargeRailSwitchCore …
        if (subDef == null || subModel == null) {
            return;
        }
        BlockPos pos = be.getBlockPos();
        String key = pos.asLong() + "|" + subDef.getId();
        GLRecorder rec = SUB_CACHE.get(key);
        // flag shouldRerenderRail ( false…
        if (rec == null || be.shouldRerenderRail) {
            rec = new GLRecorder();
            GLRecorder.activate(rec);
            try {
                Scripted sc = get(subDef);
                if (sc != null) {
                    sc.renderer.modelGroupNames = subModel.getOriginalGroupNames();
                    // ★original RenderLargeRail rail i currentRailIndex =…
                    sc.renderer.currentRailIndex = railIndex;
                    sc.renderer.renderRailStatic(be, 0.0D, 0.0D, 0.0D, partialTick, 0);
                    sc.renderer.renderRailDynamic(be, 0.0D, 0.0D, 0.0D, partialTick, 0);
                } else {
                    PLAIN.modelGroupNames = subModel.getOriginalGroupNames();
                    PLAIN.renderStaticParts(be, 0.0D, 0.0D, 0.0D);
                }
            } catch (Throwable t) {
                RealTrainModUnofficial.LOGGER.warn("Sub-rail render failed at {} ({})", pos, subDef.getId(), t);
            } finally {
                GLRecorder.deactivate();
            }
            SUB_CACHE.put(key, rec);
        }
        if (!rec.isEmpty()) {
            replay(rec, poseStack, buffer, packedLight, packedOverlay, subModel);
        }
    }

    public static final class Scripted {
        private final RailPartsRenderer renderer;
        private final ScriptEngine engine;
        private final Map<BlockPos, GLRecorder> staticCache = new HashMap<>();

        Scripted(RailPartsRenderer renderer, ScriptEngine engine) {
            this.renderer = renderer;
            this.engine = engine;
        }

        /** railscript group (shouldRenderObject) … */
        public RailPartsRenderer renderer() {
            return this.renderer;
        }

        /** scriptrendering (renderRailStatic → internal renderStaticParts… */
        public boolean render(TileEntityLargeRailCore be, RailMap[] maps, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel model) {
            boolean isSwitch = be instanceof TileEntityLargeRailSwitchCore;
            // ★ model (RTM rail )
            BlockPos pos = be.getBlockPos();
            GLRecorder rec = this.staticCache.get(pos);
            // brightness (lightChanged reference)
            boolean lightChanged = lightChanged(pos, be, maps);
            boolean rebuilt = rec == null || be.shouldRerenderRail || lightChanged;
            if (rebuilt) {
                rec = new GLRecorder();
                GLRecorder.activate(rec);
                try {
                    this.renderer.modelGroupNames = model.getOriginalGroupNames();
                    if (isSwitch) {
                        // ★ rendering 1 renderRailStatic renderer.rend…
                        this.renderer.currentRailIndex = 0;
                        this.renderer.renderRailStatic(be, 0.0D, 0.0D, 0.0D, partialTick, 0);
                    } else {
                        // rail 1 RailCoreBlockEntityRenderer …
                        this.renderer.currentRailIndex = 0;
                        this.renderer.renderRailStatic(be, 0.0D, 0.0D, 0.0D, partialTick, 0);
                        // ★renderRailDynamic
                    }
                } catch (Throwable t) {
                    if (loggedFailures.add(pos)) RealTrainModUnofficial.LOGGER.warn("Rail script render failed at {}", pos, t);
                    this.staticCache.remove(pos);
                    return true;
                } finally {
                    GLRecorder.deactivate();
                    this.renderer.currentRailIndex = 0;
                    this.renderer.renderMapOverride = null;
                }
                this.staticCache.put(pos, rec);
                be.shouldRerenderRail = false;
            }

            // Reference RailPartsRenderer executes dynamic geom…
            GLRecorder dyn = recordDynamic(be, model, partialTick, pos);
            boolean staticDrew = rec.hasGeometry();
            boolean dynDrew = dyn != null && dyn.hasGeometry();
            if (staticDrew) {
                // (rail ) rail 1 = 1 mesh GPU …
                if (!RailMeshCache.draw(pos, rec, model, poseStack, packedLight, packedOverlay, rebuilt)) {
                    replay(rec, poseStack, buffer, packedLight, packedOverlay, model);
                }
            }
            if (dynDrew) {
                replay(dyn, poseStack, buffer, packedLight, packedOverlay, model);
            }
            return true;
        }

        private final java.util.Set<BlockPos> loggedFailures = java.util.concurrent.ConcurrentHashMap.newKeySet();

        /** renderRailDynamic */
        private GLRecorder recordDynamic(TileEntityLargeRailCore be,
                                         com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.MqoModel model,
                                         float partialTick, net.minecraft.core.BlockPos pos) {
            // ★script renderRailDynamic
            if (!jp.ngt.ngtlib.io.ScriptUtil.hasFunction(this.renderer.getScript(), "renderRailDynamic")) {
                return null;
            }
            GLRecorder dyn = new GLRecorder();
            GLRecorder.activate(dyn);
            try {
                this.renderer.modelGroupNames = model.getOriginalGroupNames();
                this.renderer.renderRailDynamic(be, 0.0D, 0.0D, 0.0D, partialTick, 0);
            } catch (Throwable t) {
                if (loggedFailures.add(pos)) RealTrainModUnofficial.LOGGER.warn("Rail dynamic script failed at {}", pos, t);
                return null;
            } finally {
                GLRecorder.deactivate();
            }
            return dyn;
        }


    }

    /** RailMeshCache mesh play ( for MultiBuff… */
    static void replayForCapture(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                                 int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
        replay(rec, poseStack, buffer, packedLight, packedOverlay, model);
    }

    @SuppressWarnings("unchecked")
    private static void replay(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
        VehicleScriptRenderers.replay(rec,poseStack,buffer,packedLight,packedOverlay,model,null,0);
    }
}
