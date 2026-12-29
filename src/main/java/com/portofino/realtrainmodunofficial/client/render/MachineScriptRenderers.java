package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.ActionPartsPicker;
import com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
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
import jp.ngt.rtm.render.PartsRenderer;
import jp.ngt.rtm.render.RenderPass;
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

    /** パックを読み直した時に呼ぶ。 */
    public static void invalidateAll() {
        CACHE.clear();
        ScriptModels.invalidateAll();
        ObjectMeshCache.clear();
    }

    private MachineScriptRenderers() {
    }

    public static Scripted get(InstalledObjectDefinition def) {
        if (def == null) {
            return null;
        }
        boolean scripted = def.getScriptPath() != null && !def.getScriptPath().isBlank();
        if (!scripted && def.getCategory() != InstalledObjectCategory.SIGNAL) {
            return null;
        }
        Scripted s = CACHE.computeIfAbsent(def.getId(), id -> scripted ? create(def) : createSignal(def));
        return s == INVALID ? null : s;
    }

    /** 本家 ModelSetNPCClient の modelObj */
    public static Scripted get(com.portofino.realtrainmodunofficial.npc.NpcDefinition def) {
        if (def == null || def.getRendererPath().isBlank()) {
            return null;
        }
        Scripted s = CACHE.computeIfAbsent("npc:" + def.getId(), id -> create(def.getId(), def.getId(),
            def.getRendererPath(), def.getModelFile(), def.getTextureOverrides(), jp.ngt.rtm.render.EntityPartsRenderer.class));
        return s == INVALID ? null : s;
    }

    private static Scripted create(InstalledObjectDefinition def) {
        return create(def.getId(), def.getDisplayName(), def.getScriptPath(), def.getModelFile(),
            def.getTextureOverrides(), TileEntityPartsRenderer.class);
    }

    private static Scripted create(String id, String name, String scriptPath, String modelFile,
                                   Map<String, String> textures, Class<? extends PartsRenderer> type) {
        try {
            byte[] bytes = NGTFileLoader.findAsset(scriptPath);
            if (bytes == null) {
                RealTrainModUnofficial.LOGGER.warn("Machine script not found: {} ({})", id, scriptPath);
                return INVALID;
            }
            // Shift_JIS PackTextDecoder ( UTF-…
            String source = com.portofino.realtrainmodunofficial.util.PackTextDecoder.decodeText(bytes);

            source = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, scriptPath);
            ScriptEngine se = ScriptUtil.doScript(source, scriptPath);
            if (se.get("renderClass") == null) {
                return INVALID;
            }
            PartsRenderer renderer = PartsRenderer.getRendererWithScript(se);
            if (!type.isInstance(renderer)) {
                RealTrainModUnofficial.LOGGER.warn("renderClass {} is not a {} ({})", se.get("renderClass"), type.getSimpleName(), id);
                return INVALID;
            }
            renderer.scriptName = id + " (" + scriptPath + ")";
            se.put("renderer", renderer);

            ModelObject mo = initRenderer(renderer, name, modelFile, textures, ScriptModels.mayModify(source));
            return new Scripted(renderer, mo, source.contains("currentMatId"));
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init machine script renderer for {}", id, t);
            return INVALID;
        }
    }

    /** 本家 ModelSetSignalClient: rendererPath の無い信号機は BasicSignalPartsRenderer で描く。 */
    private static Scripted createSignal(InstalledObjectDefinition def) {
        try {
            TileEntityPartsRenderer renderer = new jp.ngt.rtm.render.BasicSignalPartsRenderer(def);
            renderer.scriptName = def.getId();
            return new Scripted(renderer, initRenderer(renderer, def.getDisplayName(), def.getModelFile(), def.getTextureOverrides(), false), false);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init signal renderer for {}", def.getId(), e);
            return INVALID;
        }
    }

    private static ModelObject initRenderer(PartsRenderer renderer, String name, String modelFile,
                                            Map<String, String> textures, boolean mayModify) {
        ModelObject mo = new ModelObject(new TextureSet[0]);
        mo.model = ScriptModels.load(modelFile, jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM, mayModify);
        mo.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(mo.model, textures));
        jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = new jp.ngt.rtm.modelpack.cfg.TrainConfig();
        cfg.trainName = name;
        cfg.init();
        renderer.init(new jp.ngt.rtm.modelpack.modelset.ModelSetCompat(cfg), mo);
        if (mayModify) {
            mo.model = ScriptModels.settle(mo.model, modelFile, jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
        }
        return mo;
    }

    public static final class Scripted {
        private final PartsRenderer renderer;
        private final ModelObject modelObject;
        /** スクリプトが currentMatId を見るなら、本家と同じく材質ごとにも実行する。 */
        private final boolean perMaterial;

        /** 設置物ごとの記録。キーは (パス << 16) | 材質番号 */
        private final Map<Object, Map<Integer, ScriptRecorder.Slot>> recordings = new java.util.WeakHashMap<>();

        Scripted(PartsRenderer renderer, ModelObject modelObject, boolean perMaterial) {
            this.renderer = renderer;
            this.modelObject = modelObject;
            this.perMaterial = perMaterial;
        }

        private GLRecorder record(Object target, net.minecraft.world.phys.Vec3 position, int pass, int material, float partialTick) {
            ScriptRecorder.Body body = recorder -> {
                GLRecorder.activate(recorder);
                try {
                    if (pass >= RenderPass.LIGHT.id) {
                        recorder.brightness(0xF000F0);
                    }
                    this.renderer.currentMatId = material;
                    this.renderer.render(target, pass, partialTick);
                    return true;
                } finally {
                    this.renderer.currentMatId = 0;
                    GLRecorder.deactivate();
                }
            };
            // target が無いのは選択画面のプレビュー。1 tick に 1 回だけ実行する。
            ScriptRecorder.Slot slot = this.recordings.computeIfAbsent(target == null ? this.renderer : target, k -> new java.util.HashMap<>())
                .computeIfAbsent((pass << 16) | material, k -> new ScriptRecorder.Slot());
            return ScriptRecorder.record(slot, ScriptRecorder.currentTick(), partialTick,
                target != null && ScriptRecorder.isNearCamera(position.x, position.y, position.z), body);
        }

        /** 本家 ModelObject.render が回すパス。発光と半透明は、その指定がある材質を持つモデルだけ。 */
        private List<Step> steps(Object target, net.minecraft.world.phys.Vec3 position, float partialTick) {
            List<Step> steps = new ArrayList<>(3);
            this.addSteps(steps, target, position, RenderPass.NORMAL.id, partialTick);
            if (this.modelObject.alphaBlend) {
                this.addSteps(steps, target, position, RenderPass.TRANSPARENT.id, partialTick);
            }
            if (this.modelObject.light) {
                this.addSteps(steps, target, position, RenderPass.LIGHT.id, partialTick);
            }
            return steps;
        }

        private void addSteps(List<Step> steps, Object target, net.minecraft.world.phys.Vec3 position, int pass, float partialTick) {
            GLRecorder all = this.record(target, position, pass, 0, partialTick);
            if (all.hasGeometry()) {
                steps.add(new Step(all, pass, 0));
            }
            // Parts は材質 0 の記録で全材質を描いている。残りの材質は直接描いたポリゴンだけを拾う。
            for (int material = 1; this.perMaterial && material < this.modelObject.textures.length; material++) {
                if (this.modelObject.textures[material] == null) {
                    continue;
                }
                GLRecorder own = this.record(target, position, pass, material, partialTick);
                if (own.hasTess()) {
                    steps.add(new Step(own, pass, material));
                }
            }
        }

        private record Step(GLRecorder recorder, int pass, int material) {
        }

        private void replay(Step step, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                            MqoModelLoader.MqoModel model) {
            if (step.material == 0) {
                VehicleScriptRenderers.replay(step.recorder, poseStack, buffer, packedLight, packedOverlay, model,
                    this.modelObject.model, step.pass, null);
            } else {
                VehicleScriptRenderers.replayTessOnly(step.recorder, poseStack, buffer, packedLight, packedOverlay,
                    model == null ? null : step.pass >= RenderPass.LIGHT.id
                        ? model.lightTextureFor(step.material, step.pass) : model.textureFor(step.material));
            }
        }

        /** model for BlockEntity state script */
        public boolean renderForPreview(PoseStack poseStack, MultiBufferSource buffer,
                                        int packedLight, int packedOverlay,
                                        MqoModelLoader.MqoModel model) {
            return this.renderAs(null, null, 0.0F, poseStack, buffer, packedLight, packedOverlay, model);
        }

        public boolean render(InstalledObjectBlockEntity be, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel model) {
            return this.renderAs(be, be == null ? null : net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos()),
                partialTick, poseStack, buffer, packedLight, packedOverlay, model);
        }

        /** RenderEntityInstalledObject: レール上の設置物 */
        public boolean renderEntity(jp.ngt.rtm.entity.EntityInstalledObject entity, float partialTick,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            return this.renderAs(entity, entity.position(), partialTick, poseStack, buffer, packedLight, packedOverlay, model);
        }

        public boolean renderNpc(jp.ngt.rtm.entity.npc.EntityNPC entity, float partialTick, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            return this.renderAs(entity, entity.position(), partialTick, poseStack, buffer, packedLight, packedOverlay, model);
        }

        /** @return スクリプトが失敗して何も描けなかったら false */
        private boolean renderAs(Object target, net.minecraft.world.phys.Vec3 position, float partialTick, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            Object previous = DeferredTranslucentRenderer.currentVehicle();
            DeferredTranslucentRenderer.setCurrentVehicle(target);
            try {
                if (target != null) {
                    ActionPartsPicker.record(target, null, this.renderer);
                }
                List<Step> steps = this.steps(target, position, partialTick);
                if (steps.isEmpty()) {
                    return !this.renderer.failedInPass(RenderPass.NORMAL.id);
                }
                if (target != null && ActionPartsPicker.shouldCapture(target, this.renderer)) {
                    ActionPartsPickBuffer.begin(this.renderer);
                    try {
                        steps.forEach(step -> this.replay(step, poseStack, buffer, packedLight, packedOverlay, model));
                    } finally {
                        ActionPartsPicker.setHoveredId(target, ActionPartsPickBuffer.finish());
                    }
                    return true;
                }
                this.draw(steps, target, poseStack, buffer, packedLight, packedOverlay, model);
                return true;
            } finally {
                DeferredTranslucentRenderer.setCurrentVehicle(previous);
            }
        }

        /** 毎フレーム変わらないパスは 1 つのメッシュにまとめ、カメラ角度で変わる光だけを直接描く。 */
        private void draw(List<Step> steps, Object target, PoseStack poseStack, MultiBufferSource buffer,
                          int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            List<Step> fixed = steps.stream().filter(step -> !step.recorder.isViewDependent()).toList();
            int key = packedLight;
            for (Step step : fixed) {
                key = 31 * key + GLRecorder.mixKey(step.recorder.contentKey() + step.pass * 31 + step.material);
            }
            boolean baked = target != null && !fixed.isEmpty() && ObjectMeshCache.draw(target, target, poseStack, buffer, key, captured -> {
                PoseStack local = new PoseStack();
                fixed.forEach(step -> this.replay(step, local, captured, packedLight, packedOverlay, model));
            });
            if (!baked) {
                fixed.forEach(step -> this.replay(step, poseStack, buffer, packedLight, packedOverlay, model));
            }
            for (Step step : steps) {
                if (step.recorder.isViewDependent()) {
                    this.replay(step, poseStack, buffer, packedLight, packedOverlay, model);
                }
            }
        }
    }
}
