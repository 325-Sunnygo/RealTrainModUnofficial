package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.rtm.render.TileEntityPartsRenderer;
import jp.ngt.rtm.render.ModelObject;
import net.minecraft.client.renderer.MultiBufferSource;

import javax.script.ScriptEngine;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** (crossing ) scriptrendering */
public final class MachineScriptRenderers {


    private static final Map<String, Scripted> CACHE = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null, null, false);

    private MachineScriptRenderers() {
    }

    public static Scripted get(InstalledObjectDefinition def) {
        if (def == null || def.getScriptPath() == null || def.getScriptPath().isBlank()) {
            return null;
        }
        Scripted s = CACHE.computeIfAbsent(def.getId(), id -> create(def));
        return s == INVALID ? null : s;
    }

    private static Scripted create(InstalledObjectDefinition def) {
        try {
            byte[] bytes = NGTFileLoader.findAsset(def.getScriptPath());
            if (bytes == null) {
                RealTrainModUnofficial.LOGGER.warn("Machine script not found: {} ({})", def.getId(), def.getScriptPath());
                return INVALID;
            }
            // Shift_JIS PackTextDecoder ( UTF-…
            String source = com.portofino.realtrainmodunofficial.util.PackTextDecoder.decodeText(bytes);

            // /signalscript train same + compatibility map
            ScriptEngine se = ScriptUtil.doScript(
                    com.portofino.realtrainmodunofficial.script.PackScriptSource.PRELUDE
                        + com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, def.getScriptPath()));
            Object rcName = se.get("renderClass");
            if (rcName == null) {
                return INVALID;
            }
            Class<?> rc = Class.forName(rcName.toString(), true, ScriptUtil.class.getClassLoader());
            Object instance;
            try {
                instance = rc.getConstructor(String[].class).newInstance(new Object[]{new String[0]});
            } catch (NoSuchMethodException e) {
                instance = rc.getDeclaredConstructor().newInstance();
            }
            // crossing/ (MachinePartsRenderer) signal (SignalPartsR…
            if (!(instance instanceof TileEntityPartsRenderer renderer)) {
                RealTrainModUnofficial.LOGGER.warn("renderClass {} is not a TileEntityPartsRenderer ({})", rcName, def.getId());
                return INVALID;
            }
            renderer.setScript(se);
            // script name
            renderer.scriptName = def.getId() + " (" + def.getScriptPath() + ")";
            se.put("renderer", renderer);

            // ModelObject: texture + model
            ModelObject mo = new ModelObject(new TextureSet[0]);
            byte[] modelBytes = NGTFileLoader.findAsset("models/" + def.getModelFile());
            if (modelBytes == null) {
                modelBytes = NGTFileLoader.findAsset(def.getModelFile());
            }
            mo.model = modelBytes != null ? ModelLoader.parse(modelBytes, def.getModelFile()) : new PolygonModel();
            mo.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(mo.model, def.getTextureOverrides()));

            // getModelName original config.getName model ("C…
            jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = new jp.ngt.rtm.modelpack.cfg.TrainConfig();
            cfg.trainName = def.getDisplayName();
            cfg.init();
            renderer.init(new jp.ngt.rtm.modelpack.modelset.ModelSetCompat(cfg), mo);

            return new Scripted(renderer, mo, source.contains("searchBlockAndMeta"));
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init machine script renderer for {}", def.getId(), t);
            return INVALID;
        }
    }

    public static final class Scripted {
        private final TileEntityPartsRenderer renderer;
        private final ModelObject modelObject;
        /** script searchBlockAndMeta down block from block … */
        private final boolean blockDetection;

        /** ( path / path / emissivepath) */
        private static final ThreadLocal<GLRecorder> SCRATCH0 = ThreadLocal.withInitial(GLRecorder::new);
        private static final ThreadLocal<GLRecorder> SCRATCH1 = ThreadLocal.withInitial(GLRecorder::new);
        private static final ThreadLocal<GLRecorder> SCRATCH2 = ThreadLocal.withInitial(GLRecorder::new);

        // ★ cache ObjectMeshCache (original te.glLists …

        Scripted(TileEntityPartsRenderer renderer, ModelObject modelObject, boolean blockDetection) {
            this.renderer = renderer;
            this.modelObject = modelObject;
            this.blockDetection = blockDetection;
        }

        /** block (searchBlockAndMeta) signal */
        public boolean isBlockDetection() {
            return this.blockDetection;
        }

        
        /** model for BlockEntity state script */
        public boolean renderForPreview(PoseStack poseStack, MultiBufferSource buffer,
                                        int packedLight, int packedOverlay,
                                        MqoModelLoader.MqoModel model) {
            return renderInner(null, 0.0F, poseStack, buffer, packedLight, packedOverlay, model);
        }

        public boolean render(InstalledObjectBlockEntity be, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel model) {
            // replay renderNamedGroups entity delay…
            com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(be);
            try {
                // ActionParts ID for list (color renderInner…
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.record(be, null, this.renderer);
                return renderInner(be, partialTick, poseStack, buffer, packedLight, packedOverlay, model);
            } finally {
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(null);
            }
        }

        /** RenderEntityInstalledObject : railup entity */
        public boolean renderEntity(jp.ngt.rtm.entity.EntityInstalledObject entity, float partialTick,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            PolygonModel graph = this.modelObject != null ? this.modelObject.model : null;
            com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(entity);
            try {
                GLRecorder rec0 = SCRATCH0.get();
                rec0.clear();
                GLRecorder.activate(rec0);
                try {
                    this.renderer.currentMatId = 0;
                    this.renderer.render(entity, jp.ngt.rtm.render.RenderPass.NORMAL.id, partialTick);
                } finally {
                    GLRecorder.deactivate();
                }
                // script then isEmpty hasGeometry (…
                if (!rec0.hasGeometry()) {
                    return false;
                }

                GLRecorder rec1 = SCRATCH1.get();
                rec1.clear();
                GLRecorder.activate(rec1);
                try {
                    this.renderer.currentMatId = 0;
                    this.renderer.render(entity, jp.ngt.rtm.render.RenderPass.TRANSPARENT.id, partialTick);
                } finally {
                    GLRecorder.deactivate();
                    // ★ :
                }

                // ★ActionParts : original PartsRenderer rendering
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.record(entity, null, this.renderer);
                boolean pick = com.portofino.realtrainmodunofficial.client.ActionPartsPicker
                        .shouldCapture(entity, this.renderer);
                if (pick) {
                    com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.begin(this.renderer);
                }
                try {
                    VehicleScriptRenderers.replay(rec0, poseStack, buffer, packedLight, packedOverlay, model, graph,
                            jp.ngt.rtm.render.RenderPass.NORMAL.id, null);
                    if (rec1.hasGeometry()) {
                        // pass1 = replay window/α enabled
                        VehicleScriptRenderers.replay(rec1, poseStack, buffer, packedLight, packedOverlay, model, graph,
                                jp.ngt.rtm.render.RenderPass.TRANSPARENT.id, null);
                    }
                } finally {
                    if (pick) {
                        int pickedId = com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.finish();
                        com.portofino.realtrainmodunofficial.client.ActionPartsPicker.setHoveredId(entity, pickedId);
                    }
                }
                return true;
            } finally {
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(null);
            }
        }

        private boolean renderInner(InstalledObjectBlockEntity be, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel model) {
            PolygonModel graph = this.modelObject != null ? this.modelObject.model : null;

            // ★script execute count RTMU (script )

            // Legacy behavior.
            GLRecorder rec0 = SCRATCH0.get();
            rec0.clear();
            GLRecorder.activate(rec0);
            try {
                this.renderer.currentMatId = 0;
                this.renderer.render(be, 0, partialTick);
            } finally {
                GLRecorder.deactivate();
            }
            GLRecorder rec2 = SCRATCH2.get();
            rec2.clear();
            GLRecorder.activate(rec2);
            try {
                // Legacy behavior.
                rec2.brightness(0xF000F0);
                this.renderer.render(be, 2, partialTick);
            } finally {
                GLRecorder.deactivate();
                // ★ :
            }
            // ★ isEmpty hasGeometry
            boolean drew = rec0.hasGeometry();
            if (!drew) {
                return false;
            }

            // ★color : original PartsRenderer rendering
            com.portofino.realtrainmodunofficial.client.ActionPartsHost pickHost =
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.hostOf(be);
            if (pickHost != null && com.portofino.realtrainmodunofficial.client.ActionPartsPicker.shouldCapture(be)) {
                com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.begin(pickHost);
                try {
                    VehicleScriptRenderers.replay(rec0, poseStack, buffer, packedLight, packedOverlay, model, graph);
                    if (rec2.hasGeometry()) {
                        VehicleScriptRenderers.replay(rec2, poseStack, buffer, packedLight, packedOverlay, model, graph,
                                jp.ngt.rtm.render.RenderPass.LIGHT.id, null);
                    }
                } finally {
                    int pickedId = com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.finish();
                    com.portofino.realtrainmodunofficial.client.ActionPartsPicker.setHoveredId(be, pickedId);
                }
                return true;
            }

            // ★ (normal renderLightEffect) …
            if (rec2.isViewDependent()) {
                int key0 = jp.ngt.ngtlib.renderer.GLRecorder.mixKey(rec0.contentKey());
                boolean baked0 = ObjectMeshCache.draw(be, poseStack, key0, buf -> {
                    PoseStack local = new PoseStack();
                    VehicleScriptRenderers.replay(rec0, local, buf, packedLight, packedOverlay, model, graph);
                });
                if (!baked0) {
                    VehicleScriptRenderers.replay(rec0, poseStack, buffer, packedLight, packedOverlay, model, graph);
                }
                if (rec2.hasGeometry()) {
                    VehicleScriptRenderers.replay(rec2, poseStack, buffer, packedLight, packedOverlay, model,
                            graph, jp.ngt.rtm.render.RenderPass.LIGHT.id, null);
                }
                return true;
            }

            // ★original RailPartsRenderer.renderRailStatic same : inner …
            int key = 31 * (31 * jp.ngt.ngtlib.renderer.GLRecorder.mixKey(rec0.contentKey())
                    + jp.ngt.ngtlib.renderer.GLRecorder.mixKey(rec2.contentKey()))
                    + packedLight;
            boolean baked = ObjectMeshCache.draw(be, poseStack, key, buf -> {
                // play ( pose )
                PoseStack local = new PoseStack();
                VehicleScriptRenderers.replay(rec0, local, buf, packedLight, packedOverlay, model, graph);
                if (rec2.hasGeometry()) {
                    VehicleScriptRenderers.replay(rec2, local, buf, packedLight, packedOverlay, model,
                            graph, jp.ngt.rtm.render.RenderPass.LIGHT.id, null);
                }
            });
            if (!baked) {
                // in use etc. CPU
                VehicleScriptRenderers.replay(rec0, poseStack, buffer, packedLight, packedOverlay, model, graph);
                if (rec2.hasGeometry()) {
                    VehicleScriptRenderers.replay(rec2, poseStack, buffer, packedLight, packedOverlay, model,
                            graph, jp.ngt.rtm.render.RenderPass.LIGHT.id, null);
                }
            }
            return true;
        }
    }
}
