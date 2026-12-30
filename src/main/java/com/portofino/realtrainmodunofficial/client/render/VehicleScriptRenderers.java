package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.ngtlib.renderer.model.Vertex;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.RenderPass;
import jp.ngt.rtm.render.VehiclePartsRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.script.ScriptEngine;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** vehiclescriptrendering (Phase 3 vehicle ) */
public final class VehicleScriptRenderers {

    private static final Map<String, Scripted> CACHE = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null, null, null, "<invalid>");

    public static void invalidateAll() {
        CACHE.clear();
        BOGIES.clear();
        closeFlatGroups(FLAT_GROUP_CACHE_SMOOTH);
        closeFlatGroups(FLAT_GROUP_CACHE_FLAT);
    }

    private static void closeFlatGroups(java.util.Map<PolygonModel, java.util.Map<String, FlatGroupEntry>> cache) {
        cache.values().forEach(groups -> groups.values().forEach(entry -> entry.mesh.close()));
        cache.clear();
    }

    private VehicleScriptRenderers() {
    }

    public static Scripted get(VehicleDefinition def) {
        if (def == null || !def.hasScript()) {
            return null;
        }
        Scripted cached = CACHE.get(def.getId());
        if (cached != null) {
            return cached == INVALID ? null : cached;
        }
        Scripted result;
        try {
            result = CACHE.computeIfAbsent(def.getId(), id -> create(def));
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to compile vehicle script {} ({})",
                    def.getId(), def.getScriptPath(), t);
            CACHE.put(def.getId(), INVALID);
            result = INVALID;
        }
        return result == INVALID ? null : result;
    }

    /** same syncload asynccompile */
    public static boolean isLoading(VehicleDefinition def) {
        return false;
    }

    /** 台車定義 → レンダラー。スクリプトが無い・読めない台車は INVALID。 */
    private static final Map<VehicleDefinition.BogieDefinition, Scripted> BOGIES = new java.util.IdentityHashMap<>();

    /** 本家 ModelSetTrainClient.bogieModels[index] の rendererPath。 */
    public static Scripted getBogie(VehicleDefinition def, int index, VehicleDefinition.BogieDefinition bogie) {
        if (bogie.scriptPath() == null || bogie.scriptPath().isBlank()) {
            return null;
        }
        Scripted scripted = BOGIES.get(bogie);
        if (scripted == null) {
            scripted = createBogie(def, index, bogie);
            BOGIES.put(bogie, scripted);
        }
        return scripted == INVALID ? null : scripted;
    }

    private static Scripted createBogie(VehicleDefinition def, int index, VehicleDefinition.BogieDefinition bogie) {
        String id = def.getId() + "#bogie" + index;
        try {
            String source = VehiclePackLoader.readScriptContent(def, bogie.scriptPath());
            if (source == null || source.isBlank()) {
                RealTrainModUnofficial.LOGGER.warn("Bogie script not readable: {} ({})", id, bogie.scriptPath());
                return INVALID;
            }
            source = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, bogie.scriptPath());
            ScriptEngine se = ScriptUtil.doScript(source, bogie.scriptPath());
            // 本家 ModelObject: 台車のレンダラーには "false" (車体ではない) を渡す
            if (se.get("renderClass") == null
                    || !(jp.ngt.rtm.render.PartsRenderer.getRendererWithScript(se, "false") instanceof VehiclePartsRenderer renderer)) {
                return INVALID;
            }
            renderer.scriptName = id + " (" + bogie.scriptPath() + ")";
            boolean mayModify = ScriptModels.mayModify(source);
            ModelObject model = buildModelObject(bogie.modelFile(), def.getModelAccuracy(), bogie.textureOverrides(), mayModify);
            renderer.init(jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getTrainModelSet(def.getId()), model);
            if (mayModify) {
                model.model = ScriptModels.settle(model.model, bogie.modelFile(), def.getModelAccuracy());
            }
            return new Scripted(renderer, se, model, id);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init bogie script renderer for {}", id, e);
            return INVALID;
        }
    }

    private static Scripted create(VehicleDefinition def) {
        try {
            String source = VehiclePackLoader.readScriptContent(def);
            if (source == null || source.isBlank()) {
                throw new IllegalArgumentException("Vehicle script not readable: " + def.getScriptPath());
            }
            // KaizPatchX ModelObject と同一経路: ScriptUtil.doScript + PartsRenderer.getRendererWithScript
            source = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, def.getScriptPath());
            ScriptEngine se = ScriptUtil.doScript(source, def.getScriptPath());
            if (se.get("renderClass") == null) {
                RealTrainModUnofficial.LOGGER.warn("Vehicle script has no renderClass: {}", def.getId());
                return INVALID;
            }
            jp.ngt.rtm.render.PartsRenderer pr = jp.ngt.rtm.render.PartsRenderer.getRendererWithScript(se);
            if (!(pr instanceof VehiclePartsRenderer renderer)) {
                RealTrainModUnofficial.LOGGER.warn("renderClass {} is not a VehiclePartsRenderer ({})", se.get("renderClass"), def.getId());
                return INVALID;
            }
            renderer.scriptName = def.getId() + " (" + def.getScriptPath() + ")";
            se.put("renderer", renderer);

            RealTrainModUnofficial.LOGGER.info("[RTMU] vehicle script init: {} ({})", def.getId(), def.getScriptPath());
            boolean mayModify = ScriptModels.mayModify(source);
            ModelObject modelObject = buildModelObject(def.getModelFile(), def.getModelAccuracy(), def.getTextureOverrides(), mayModify);
            jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> modelSet = def.isCarType()
                    ? jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getVehicleModelSet(def.getId())
                    : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getTrainModelSet(def.getId());
            renderer.init(modelSet, modelObject);
            if (mayModify) {
                modelObject.model = ScriptModels.settle(modelObject.model, def.getModelFile(), def.getModelAccuracy());
            }
            RealTrainModUnofficial.LOGGER.info("[RTMU] vehicle script init done: {}", def.getId());

            return new Scripted(renderer, se, modelObject, def.getId());
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init vehicle script renderer for {}", def.getId(), t);
            return INVALID;
        }
    }

    /** rendering vehiclemodel texturepath ( ) */
    private static java.util.Set<String> activeDefaultTexPaths = java.util.Set.of();

    // ---- vehicle translucentpath (original Forge renderingpath 1) delayrendering ---- ★original Re…
    private record DeferredTranslucent(GLRecorder rec, org.joml.Matrix4f pose, org.joml.Matrix3f normal,
                                       org.joml.Matrix4f modelViewAtCapture,
                                       int packedLight, int packedOverlay,
                                       MqoModelLoader.MqoModel model, PolygonModel graph,
                                       java.util.Set<String> excluded, Object entity,
                                       java.util.Set<String> defaultTexPaths) {
    }

    private static final java.util.List<DeferredTranslucent> TRANSLUCENT_QUEUE = new java.util.ArrayList<>();

    /** worldrendering model etc.worldrendering outer Scripted.render… */
    private static boolean levelRenderActive;

    private record BakedAlpha(Matrix4f modelView, PoseStack pose,
            java.util.function.BiConsumer<PoseStack,MultiBufferSource> draw,
            jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot state, Vector3f[] lights,
            InteriorLighting.Snapshot interior) {}
    private static final java.util.List<BakedAlpha> BAKED_ALPHA_QUEUE = new java.util.ArrayList<>();

    /** 窓は、車両を全部描いた後にまとめて描く。 */
    private static boolean deferGlass() {
        return levelRenderActive && !com.portofino.realtrainmodunofficial.client.ShaderCompat.shadowPass();
    }

    private static boolean drawingGlass;

    /** 溜めた窓を描いている最中か。並びは決まっているので、影 mod 使用中でもメッシュで描ける。 */
    public static boolean drawingGlass() {
        return drawingGlass;
    }

    /** Unscripted vehicles need the same terrain-before-… */
    public static boolean deferBakedAlpha(PoseStack pose,
            java.util.function.BiConsumer<PoseStack,MultiBufferSource> draw) {
        if (!deferGlass()) return false;
        PoseStack copy=new PoseStack();
        copy.last().pose().set(pose.last().pose());
        copy.last().normal().set(pose.last().normal());
        BAKED_ALPHA_QUEUE.add(new BakedAlpha(new Matrix4f(
                com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()),copy,draw,
                jp.ngt.ngtlib.renderer.LegacyRenderState.playback(),RailDrawQueue.currentShaderLights(),
                InteriorLighting.snapshot()));
        return true;
    }

    /** worldrendering start (RailDrawQueue call) */
    static void beginLevelRender() {
        levelRenderActive = true;
    }

    private static boolean enqueueTranslucent(GLRecorder rec, PoseStack poseStack, int packedLight, int packedOverlay,
                                           MqoModelLoader.MqoModel model, PolygonModel graph,
                                           java.util.Set<String> excluded, Object entity,
                                           java.util.Set<String> defaultTexPaths) {
        if (!deferGlass()) {
            return false;
        }
        PoseStack.Pose pose = poseStack.last();
        TRANSLUCENT_QUEUE.add(new DeferredTranslucent(
            rec,
            new org.joml.Matrix4f(pose.pose()),
            new org.joml.Matrix3f(pose.normal()),
            // play (down flush reference)
            new org.joml.Matrix4f(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()),
            packedLight, packedOverlay, model, graph,
            excluded == null ? null : java.util.Set.copyOf(excluded),
            entity,
            defaultTexPaths));
        return true;
    }

    /** vehicle translucentpath RailDrawQueue rail rear call */
    static void flushDeferredTranslucent() {
        levelRenderActive = false;
        drawingGlass = true;
        try {
            drawDeferredTranslucent();
        } finally {
            drawingGlass = false;
        }
    }

    private static void drawDeferredTranslucent() {
        if (TRANSLUCENT_QUEUE.isEmpty() && BAKED_ALPHA_QUEUE.isEmpty()) {
            return;
        }
        net.minecraft.client.renderer.MultiBufferSource.BufferSource buffer =
            net.minecraft.client.Minecraft.getInstance().renderBuffers().bufferSource();
        try {
            // Flush each draw before restoring its captured glo…
            for (BakedAlpha d : BAKED_ALPHA_QUEUE) {
                var mv=com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
                Vector3f[] savedLights=RailDrawQueue.currentShaderLights();
                var savedInterior=InteriorLighting.snapshot();
                mv.pushMatrix();
                mv.set(d.modelView());
                com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
                try(var scope=jp.ngt.ngtlib.renderer.LegacyRenderState.use(d.state())) {
                    if(d.lights()!=null) com.mojang.blaze3d.systems.RenderSystem.setShaderLights(d.lights()[0],d.lights()[1]);
                    InteriorLighting.restore(d.interior());
                    d.draw().accept(d.pose(),buffer);
                    buffer.endBatch();
                } finally {
                    InteriorLighting.restore(savedInterior);
                    if(savedLights!=null) com.mojang.blaze3d.systems.RenderSystem.setShaderLights(savedLights[0],savedLights[1]);
                    mv.popMatrix();
                    com.mojang.blaze3d.systems.RenderSystem.applyModelViewMatrix();
                }
            }
            for (DeferredTranslucent d : TRANSLUCENT_QUEUE) {
                // ★ play ModelView position
                org.joml.Matrix4f mvNow = new org.joml.Matrix4f(
                    com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix());
                org.joml.Matrix4f corrected = new org.joml.Matrix4f(d.pose());
                if (!mvNow.equals(d.modelViewAtCapture(), 1.0e-6F)) {
                    corrected = mvNow.invert(new org.joml.Matrix4f())
                        .mul(d.modelViewAtCapture())
                        .mul(d.pose());
                }
                PoseStack ps = new PoseStack();
                ps.last().pose().set(corrected);
                ps.last().normal().set(d.normal());
                activeDefaultTexPaths = d.defaultTexPaths();
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer
                    .setCurrentVehicle(d.entity());
                try {
                    replay(d.rec(), ps, buffer, d.packedLight(), d.packedOverlay(),
                        d.model(), d.graph(), RenderPass.TRANSPARENT.id, d.excluded());
                } finally {
                    com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer
                        .setCurrentVehicle(null);
                    activeDefaultTexPaths = java.util.Set.of();
                }
            }
            buffer.endBatch();
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Deferred vehicle translucent draw failed", t);
        } finally {
            TRANSLUCENT_QUEUE.clear();
            BAKED_ALPHA_QUEUE.clear();
        }
    }

    /** bind path model texture true (=up unregister) */
    static boolean isDefaultTexturePath(String rawPath) {
        return rawPath != null && activeDefaultTexPaths.contains(rawPath);
    }


    private static ModelObject buildModelObject(String modelFile, jp.ngt.ngtlib.renderer.model.VecAccuracy accuracy,
                                                Map<String, String> textures, boolean mayModify) {
        ModelObject mo = new ModelObject(new TextureSet[0]);
        mo.model = ScriptModels.load(modelFile, accuracy, mayModify);
        mo.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(mo.model, textures));
        return mo;
    }

    public static final class Scripted {
        private final VehiclePartsRenderer renderer;
        private final ScriptEngine engine;
        private final ModelObject modelObject;
        /** log for vehicle ID vehicle script */
        private final String defId;
        /** alreadylog failure failure type 1 (vehicle 1 ) */
        private final java.util.Set<String> loggedFailures = new java.util.HashSet<>();

        /** model texturepath ( ) bind check */
        private final java.util.Set<String> defaultTexPaths = new java.util.HashSet<>();

        // ★ front vehicle

        Scripted(VehiclePartsRenderer renderer, ScriptEngine engine, ModelObject modelObject, String defId) {
            this.defId = defId;
            this.renderer = renderer;
            this.engine = engine;
            this.modelObject = modelObject;
            if (modelObject != null && modelObject.textures != null) {
                for (TextureSet set : modelObject.textures) {
                    if (set == null || set.material == null
                            || !(set.material.texture instanceof jp.ngt.mccompat.ResourceLocation rl)) {
                        continue;
                    }
                    String p = rl.func_110623_a();
                    if (p != null) {
                        defaultTexPaths.add(p.replace('\\', '/').replaceFirst("^/+", "")
                            .toLowerCase(java.util.Locale.ROOT));
                    }
                }
            }
        }

        /** every frame: script render play */
        public boolean render(Object entity, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel bodyModel) {
            // (translucent) delaybuffer for detection rendering vehicle (ネスト時も親の状態を復元)
            Object prevVehicle = com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle();
            java.util.Set<String> prevTexPaths = activeDefaultTexPaths;
            com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(entity);
            activeDefaultTexPaths = this.defaultTexPaths;
            try {
                return renderDispatch(entity, partialTick, poseStack, buffer, packedLight, packedOverlay, bodyModel);
            } finally {
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(prevVehicle);
                activeDefaultTexPaths = prevTexPaths;
            }
        }

        private boolean renderDispatch(Object entity, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel bodyModel) {
            // ★script execute count RTMU (script )
            return LocalSpaceBatch.run(poseStack, buffer,
                    (localPose, localBuffer) -> renderReal(entity, partialTick, localPose,
                            localBuffer, packedLight, packedOverlay, bodyModel));
        }


        private static final Matrix4f SELECTION_MV_SCRATCH = new Matrix4f();

        /** scriptrendering processing ( RenderVehicleBase.doRender same) */
        private boolean renderReal(Object entity, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   MqoModelLoader.MqoModel bodyModel) {
            var window=net.minecraft.client.Minecraft.getInstance().getWindow();
            SELECTION_MV_SCRATCH.set(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose());
            try(var selection=jp.ngt.ngtlib.renderer.LegacySelection.context(SELECTION_MV_SCRATCH,
                    com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(),this.renderer.getPolygonModel(),
                    window==null?1:window.getWidth(),window==null?1:window.getHeight())) {
                return renderRealWithSelection(entity,partialTick,poseStack,buffer,packedLight,packedOverlay,bodyModel);
            }
        }

        private boolean renderRealWithSelection(Object entity, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   MqoModelLoader.MqoModel bodyModel) {
            boolean shadow = com.portofino.realtrainmodunofficial.client.ShaderCompat.shadowPass();
            // ActionParts for: model → (original PICK path …
            if (!shadow) {
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.record(entity, null, this.renderer);
            }
            // Legacy behavior.
            GLRecorder normal = record(entity, RenderPass.NORMAL.id, partialTick);
            MqoModelLoader.verticesQueued = false;
            // 通常パスで何も描かないスクリプトも、発光・半透明パスは実行する。
            if (normal == null || !normal.hasGeometry() && this.renderer.failedInPass(RenderPass.NORMAL.id)) {
                return false;
            }
            PolygonModel graph = this.modelObject != null ? this.modelObject.model : null;
            // Legacy behavior.
            java.util.Set<String> excluded = exclusionPartsOf(entity);
            if (shadow) {
                // 灯火・行先・計器は車体に重なっていて影の形を変えないので、車体と窓だけを描く。
                replay(normal, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph,
                        RenderPass.NORMAL.id, excluded);
                GLRecorder glass = record(entity, RenderPass.TRANSPARENT.id, partialTick);
                if (glass != null && glass.hasGeometry()) {
                    replay(glass, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph,
                            RenderPass.TRANSPARENT.id, excluded);
                }
                return true;
            }
            // ★emissivepath (RenderPass.LIGHT)
            GLRecorder preLight0 = recordLight0IfNeeded(entity, partialTick, bodyModel);
            java.util.Set<String> coveredGroups = groupsDrawnBy(preLight0);
            MqoModelLoader.setLightCoveredGroups(coveredGroups);
            // ★ (VBO cache) original 1.7.10 vehicle every frame
            boolean pick = com.portofino.realtrainmodunofficial.client.ActionPartsPicker
                .shouldCapture(entity, this.renderer);
            if (pick) {
                com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.begin(this.renderer);
            }
            try {
                replay(normal, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph,
                        RenderPass.NORMAL.id, excluded);
            } finally {
                MqoModelLoader.setLightCoveredGroups(null);
            }
            if (pick) {
                // color center from ID
                int pickedId = com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.finish();
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.setHoveredId(entity, pickedId);
            }
            // lightweight optimization vehicle direction : (up NORMAL path) …
            renderMaterialOverlays(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                    bodyModel, RenderPass.NORMAL.id);
            // ★emissivepath (2-4) translucentpath (1= )
            boolean hasLightPass = preLight0 != null && preLight0.hasGeometry();
            if (hasLightPass) {
                flushBatch(buffer);
            }
            renderBodyLight(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                    bodyModel, graph, preLight0);
            if (hasLightPass) {
                flushBatch(buffer);
            }
            // ★translucentpath (TRANSPARENT=1)
            GLRecorder transparent = record(entity, RenderPass.TRANSPARENT.id, partialTick);
            if (transparent != null && transparent.hasGeometry()) {
                // ★ rail (original Forge renderingpath 1 sameposition)
                if (!enqueueTranslucent(transparent, poseStack, packedLight, packedOverlay, bodyModel, graph,
                        excluded, entity, this.defaultTexPaths)) {
                    // worldrendering outer (model )
                    replay(transparent, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph,
                            RenderPass.TRANSPARENT.id, excluded);
                }
            }
            return true;
        }

        /** rendering sameorder path buffer */
        /** vehiclerendering BufferSource.endBatch call frame buffer … */
        private static final boolean FLUSH_BETWEEN_PASSES = false;

        private static void flushBatch(MultiBufferSource buffer) {
            if (!FLUSH_BETWEEN_PASSES && !(com.portofino.realtrainmodunofficial.client.ShaderCompat.active()
                    && MqoModelLoader.verticesQueued)) {
                return;
            }
            MqoModelLoader.verticesQueued = false;
            if (buffer instanceof MultiBufferSource.BufferSource source) {
                source.endBatch();
            }
        }

        /** emissivepath (i==0 = RenderPass.LIGHT) */
        private GLRecorder recordLight0IfNeeded(Object entity, float partialTick,
                                                MqoModelLoader.MqoModel bodyModel) {
            if (bodyModel == null) {
                return null;
            }
            if (!(bodyModel.hasLightOption() || bodyModel.hasEmissiveBatches())) {
                return null;
            }
            if (!(entity instanceof EntityTrainBase train)) {
                return null;
            }
            int mode = train.getTrainStateData(TrainState.TrainStateType.State_Light.id);
            // Legacy behavior.
            if (mode != 0 && mode != 1) {
                return null;
            }
            GLRecorder rec = record(entity, RenderPass.LIGHT.id, partialTick);
            if (rec == null) {
                return null;
            }
            if (!rec.hasGeometry()) {
                return null;
            }
            return rec;
        }

        /** rendering group ( ) */
        private static java.util.Set<String> groupsDrawnBy(GLRecorder rec) {
            if (rec == null) {
                return null;
            }
            java.util.Set<String> out = new java.util.HashSet<>();
            for (GLRecorder.Cmd c : rec.getCommands()) {
                if ((c.op == GLRecorder.Op.RENDER_PARTS || c.op == GLRecorder.Op.RENDER_GROUPS)
                        && c.payload instanceof java.util.Set<?> names) {
                    for (Object n : names) {
                        out.add(String.valueOf(n));
                    }
                }
            }
            return out.isEmpty() ? null : out;
        }

        private static java.util.Set<String> exclusionPartsOf(Object entity) {
            if (entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle) {
                jp.ngt.rtm.modelpack.state.ResourceState state = vehicle.getResourceState();
                if (state != null) {
                    return state.getExclusionParts();
                }
            }
            return null;
        }

        /** RenderVehicleBase.renderBodyLight */
        private void renderBodyLight(Object entity, float partialTick, PoseStack poseStack,
                                     MultiBufferSource buffer, int packedLight, int packedOverlay,
                                     MqoModelLoader.MqoModel bodyModel, PolygonModel graph,
                                     GLRecorder preLight0) {
            if (entity == null && bodyModel != null && bodyModel.hasLightOption()) {
                // 本家 renderModelInGui: 発光は最初のライト画像だけ
                GLRecorder light = record(null, RenderPass.LIGHT.id, partialTick);
                if (light != null && light.hasGeometry()) {
                    replay(light, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph, RenderPass.LIGHT.id);
                }
                return;
            }
            if (!(entity instanceof EntityTrainBase train)) {
                return;
            }
            // ★original renderVehicleMain `if (modelSet.modelObj.li…
            if (bodyModel == null || !(bodyModel.hasLightOption() || bodyModel.hasEmissiveBatches())) {
                return;
            }
            int dir = train.getTrainDirection();
            int mode = train.getTrainStateData(TrainState.TrainStateType.State_Light.id);
            boolean frontEmpty = train.getConnectedTrain(dir) == null;
            boolean backEmpty = train.getConnectedTrain(1 - dir) == null;
            // Legacy behavior.
            jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = train.getConfig();
            boolean single = cfg != null && cfg.isSingleTrain && frontEmpty && backEmpty;

            for (int i = 0; i < 3; i++) {
                boolean doRender = switch (i) {
                    case 0 -> mode == 0 || mode == 1;
                    case 1 -> single ? (mode == 1 && dir == 0) || mode == 2
                                     : (mode == 1 && frontEmpty) || mode == 2;
                    default -> single ? (mode == 1 && dir == 1) || mode == 2
                                      : (mode == 1 && !frontEmpty && backEmpty) || mode == 2;
                };
                if (!doRender) {
                    continue;
                }
                int pass = RenderPass.LIGHT.id + i;
                // i==0 NORMAL front script
                GLRecorder rec = (i == 0 && preLight0 != null) ? preLight0 : record(entity, pass, partialTick);
                // script emissivepath to
                if (rec == null || !rec.hasGeometry()) {
                    continue;
                }
                // emissivepath same original pass0 → emissive → translucent order flushBa…
                replay(rec, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph, pass);
                // ★original renderWithTexture same path material
                // script call (MatId path feature )
                renderMaterialOverlays(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                        bodyModel, pass);
            }
        }

        /** 描画対象 → (パス, 材質) ごとの記録 */
        private final java.util.WeakHashMap<Object, java.util.Map<Integer, ScriptRecorder.Slot>> recordings =
            new java.util.WeakHashMap<>();

        private GLRecorder record(Object entity, int pass, int matId, float partialTick) {
            ScriptRecorder.Body body = target -> recordFresh(entity, pass, matId, partialTick, target);
            // entity が無いのは選択画面のプレビュー。1 tick に 1 回だけ実行する。
            ScriptRecorder.Slot slot = this.recordings.computeIfAbsent(entity == null ? this.renderer : entity, k -> new java.util.HashMap<>())
                .computeIfAbsent((pass << 16) | matId, k -> new ScriptRecorder.Slot());
            return ScriptRecorder.record(slot, ScriptRecorder.currentTick(), partialTick,
                entity instanceof net.minecraft.world.entity.Entity e && ScriptRecorder.isNearCamera(e.getX(), e.getY(), e.getZ()), body);
        }

        /** script target */
        private boolean recordFresh(Object entity, int pass, int matId, float partialTick,
                                       GLRecorder target) {
            target.state().baseline(jp.ngt.ngtlib.renderer.GL11Facade.GL_BLEND,pass!=0);
            target.state().alpha(pass==0?514:pass==1?513:516,pass<2?1.0F:0.1F);
            target.state().depthWrite(pass!=1);
            target.state().baseline(jp.ngt.ngtlib.renderer.GL11Facade.GL_LIGHTING,pass<2);
            target.state().baseline(jp.ngt.ngtlib.renderer.GL11Facade.GL_CULL_FACE,MqoModelLoader.shouldCullModelFaces(entity));
            GLRecorder.activate(target);
            try {
                this.renderer.currentMatId = matId;
                this.renderer.currentPass = pass;
                this.renderer.render(entity, pass, partialTick);
            } catch (Throwable t) {
                // front vehicle 1 log rear 1 rear failure all…
                String logKey = pass + "|" + String.valueOf(t);
                if (matId == 0 && this.loggedFailures.size() < 32 && this.loggedFailures.add(logKey)) {
                    RealTrainModUnofficial.LOGGER.warn("[RTMU] スクリプト描画に失敗: {} (pass={})",
                            this.defId, pass, t);
                }
                return false;
            } finally {
                this.renderer.currentMatId = 0;
                this.renderer.currentPass = 0;
                GLRecorder.deactivate();
            }
            // script (emissivepath vehicle …
            // ★ :
            return true;
        }

        private GLRecorder record(Object entity, int pass, float partialTick) {
            return record(entity, pass, 0, partialTick);
        }

        /** material tessellator (direction /speed /ATC/ / innerLED)
         * ★original renderWithTexture same path (2..4) material
         * script call (500 MatId path feature ) */
        private void renderMaterialOverlays(Object entity, float partialTick, PoseStack poseStack,
                                            MultiBufferSource buffer, int packedLight, int packedOverlay,
                                            MqoModelLoader.MqoModel bodyModel,
                                            int passOverride) {
            if (bodyModel == null) {
                return;
            }
            MqoModelLoader.ScriptModel sm = bodyModel.getScriptModel();
            if (sm == null || sm.textures == null || sm.textures.length <= 1) {
                return;
            }
            int matCount = sm.textures.length;
            int pass = passOverride;

            // 本家は全材質で毎回 render を呼ぶ。何も描かない材質は 1 tick に 1 つずつ順に試し、
            // 後から表示される物 (方向幕・LED など) も拾う。
            if (this.overlayMaterials == null) {
                this.overlayMaterials = new java.util.BitSet(matCount);
                this.overlayMaterials.set(1, matCount);
            }
            long tick = Math.max(0L, ScriptRecorder.currentTick());
            int probe = 1 + (int) (tick % (matCount - 1));
            for (int matId = 1; matId < matCount; matId++) {
                if (matId != probe && !this.overlayMaterials.get(matId)) {
                    continue;
                }
                boolean drew = drawOneOverlay(entity, pass, partialTick, matId, bodyModel, sm,
                    poseStack, buffer, packedLight, packedOverlay);
                if (drew) {
                    this.overlayMaterials.set(matId);
                    this.overlayDrawnTick[matId & 63] = tick;
                } else if (tick - this.overlayDrawnTick[matId & 63] > OVERLAY_IDLE_TICKS) {
                    this.overlayMaterials.clear(matId);
                }
            }
        }

        /** 直近に tessellator 描画があった材質 */
        private java.util.BitSet overlayMaterials;
        private final long[] overlayDrawnTick = new long[64];
        private static final long OVERLAY_IDLE_TICKS = 200L;

        /** 1 material tess rendering true */
        private boolean drawOneOverlay(Object entity, int pass, float partialTick, int matId,
                                       MqoModelLoader.MqoModel bodyModel, MqoModelLoader.ScriptModel sm, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
            GLRecorder rec = record(entity, pass, matId, partialTick);
            if (rec == null || !rec.hasTess()) {
                return false;
            }
            // Legacy behavior.
            ResourceLocation tex = pass >= RenderPass.LIGHT.id
                ? materialLightTexture(bodyModel, matId, pass) : materialTexture(sm, matId);
            if (tex == null) {
                tex = materialTexture(sm, matId);
            }
            replayTessOnly(rec, poseStack, buffer, packedLight, packedOverlay, tex);
            return true;
        }

        /** material matId texture (MqoModel matId keep) */
        private static ResourceLocation materialTexture(MqoModelLoader.ScriptModel sm, int matId) {
            if (sm == null || sm.textures == null || matId < 0 || matId >= sm.textures.length) {
                return null;
            }
            MqoModelLoader.ScriptMaterialTexture smt = sm.textures[matId];
            if (smt == null || smt.material == null) {
                return null;
            }
            Object tex = smt.material.texture;
            if (tex instanceof ResourceLocation rl) {
                return rl;
            }
            // ScriptMaterial.texture ScriptTexture …
            if (tex instanceof MqoModelLoader.ScriptTexture st) {
                try {
                    return ResourceLocation.fromNamespaceAndPath(st.namespace, st.path);
                } catch (Exception e) {
                    return null;
                }
            }
            return null;
        }

        /** material matId texture ( subTextures[pass-2] ) */
        private static ResourceLocation materialLightTexture(MqoModelLoader.MqoModel bodyModel, int matId, int pass) {
            return bodyModel == null ? null : bodyModel.lightTextureFor(matId, pass);
        }
    }

    static void replay(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay, MqoModelLoader.MqoModel model,
                       PolygonModel bodyGraph) {
        replay(rec, poseStack, buffer, packedLight, packedOverlay, model, bodyGraph, RenderPass.NORMAL.id, null);
    }

    static void replayTessOnly(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay, ResourceLocation defaultTex) {
        // direction /speed /ATC/ / innerLED emissive display (JSON "Light" …
        final int fullBright = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
        int light = fullBright;
        float colR=1,colG=1,colB=1,colA=1;
        ResourceLocation tex = defaultTex;
        int depth = 0;
        jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot prevPlayback = jp.ngt.ngtlib.renderer.LegacyRenderState.playback();
        jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot lastState = prevPlayback;
        try(var matrices=new LegacyMatrixPlayback(poseStack,buffer)) {
        for (GLRecorder.Cmd cmd : rec.getCommands()) {
            if (cmd.state != lastState) {
                jp.ngt.ngtlib.renderer.LegacyRenderState.setPlayback(cmd.state);
                lastState = cmd.state;
            }
            switch (cmd.op) {
                case PUSH -> {
                    poseStack.pushPose();
                    depth++;
                }
                case POP -> {
                    if (depth > 0) {
                        poseStack.popPose();
                        depth--;
                    }
                }
                case TRANSLATE -> poseStack.translate(cmd.a, cmd.b, cmd.c);
                case ROTATE -> {
                    if (cmd.payload instanceof org.joml.Quaternionf quat) {
                        poseStack.mulPose(quat);
                    }
                }
                case SCALE -> poseStack.scale(cmd.a, cmd.b, cmd.c);
                case COLOR_MASK -> matrices.colorMask(cmd.a!=0,cmd.b!=0,cmd.c!=0,cmd.d!=0);
                case LOAD_MATRIX -> {if(cmd.payload instanceof float[] matrix)matrices.load(matrix);}
                case PROJECTION -> {if(cmd.payload instanceof float[] matrix)matrices.projection(matrix);}
                case DRAW_TEXT -> {
                    if(cmd.payload instanceof GLRecorder.TextDraw text) {
                        var font=net.minecraft.client.Minecraft.getInstance().font;
                        font.drawInBatch(text.text(),text.x(),text.y(),text.color(),text.shadow(),poseStack.last().pose(),buffer,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
                    }
                }
                case MULT_MATRIX -> {
                    // glMultMatrix: 16 JOML
                    if (cmd.payload instanceof float[] m && m.length >= 16) {
                        poseStack.mulPose(new Matrix4f().set(m));
                    }
                }
                case BRIGHTNESS -> light = cmd.a < 0 ? fullBright : (int) cmd.a;
                case BIND_TEXTURE -> {
                    if (cmd.payload instanceof GLRecorder.TexBind tb) {
                        tex = (tb.location() == null || isDefaultTexturePath(tb.rawPath())) ? defaultTex : tb.location();
                    } else {
                        tex = cmd.payload instanceof ResourceLocation rl ? rl : defaultTex;
                    }
                }
                case COLOR -> { colR=cmd.a; colG=cmd.b; colB=cmd.c; colA=cmd.d; }
                case DRAW_TESS -> {
                    if (cmd.payload instanceof GLRecorder.TessDraw draw) {
                        drawTess(draw, poseStack, draw.useCurrentColor ? LegacyColorBuffer.tint(buffer,colR,colG,colB,colA) : buffer, light, packedOverlay, tex);
                    }
                }
                default -> {
                    // RENDER_GROUPS/RENDER_PARTS/DRAW_MODEL_GROUP/COLOR…
                }
            }
        }
        } finally {
            if (lastState != prevPlayback) {
                jp.ngt.ngtlib.renderer.LegacyRenderState.setPlayback(prevPlayback);
            }
        }
        while (depth > 0) {
            poseStack.popPose();
            depth--;
        }
    }

    static void replay(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay, MqoModelLoader.MqoModel model,
                       PolygonModel bodyGraph, int legacyPass) {
        replay(rec, poseStack, buffer, packedLight, packedOverlay, model, bodyGraph, legacyPass, null);
    }

    /** script group ***_light0/1/2.png (original M… */
    static void replay(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay, MqoModelLoader.MqoModel model,
                       PolygonModel bodyGraph, int legacyPass, java.util.Set<String> excluded) {
        replay(rec, poseStack, buffer, packedLight, packedOverlay, model, bodyGraph, legacyPass, excluded, null);
    }

    /** texture (model "default") */
    @SuppressWarnings("unchecked")
    static void replay(GLRecorder rec, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay, MqoModelLoader.MqoModel model,
                               PolygonModel bodyGraph, int legacyPass, java.util.Set<String> excluded,
                               ResourceLocation defaultTessTex) {
        int light = legacyPass > RenderPass.LIGHT.id ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
        ResourceLocation overrideTex = null;
        // script glColor4f (emissive use)
        float colR = 1.0F, colG = 1.0F, colB = 1.0F, colA = 1.0F;
        int depth = 0;
        jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot prevPlayback = jp.ngt.ngtlib.renderer.LegacyRenderState.playback();
        jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot lastState = prevPlayback;
        try(var matrices=new LegacyMatrixPlayback(poseStack,buffer)) {
        StaticMesh.beginScope();
        try {
        for (GLRecorder.Cmd cmd : rec.getCommands()) {
            if (cmd.state != lastState) {
                jp.ngt.ngtlib.renderer.LegacyRenderState.setPlayback(cmd.state);
                lastState = cmd.state;
            }
            switch (cmd.op) {
                case COLOR_MASK, PROJECTION, DRAW_TEXT, RENDER_GUI_ITEM, RENDER_ITEM, DRAW_TESS, RENDER_BLOCK -> StaticMesh.closeRun();
                default -> { }
            }
            switch (cmd.op) {
                case PUSH -> {
                    poseStack.pushPose();
                    depth++;
                }
                case POP -> {
                    if (depth > 0) {
                        poseStack.popPose();
                        depth--;
                    }
                }
                case TRANSLATE -> poseStack.translate(cmd.a, cmd.b, cmd.c);
                case ROTATE -> {
                    if (cmd.payload instanceof org.joml.Quaternionf quat) {
                        poseStack.mulPose(quat);
                    }
                }
                case SCALE -> poseStack.scale(cmd.a, cmd.b, cmd.c);
                case COLOR_MASK -> matrices.colorMask(cmd.a!=0,cmd.b!=0,cmd.c!=0,cmd.d!=0);
                case LOAD_MATRIX -> {if(cmd.payload instanceof float[] matrix)matrices.load(matrix);}
                case PROJECTION -> {if(cmd.payload instanceof float[] matrix)matrices.projection(matrix);}
                case DRAW_TEXT -> {
                    if(cmd.payload instanceof GLRecorder.TextDraw text) {
                        var font=net.minecraft.client.Minecraft.getInstance().font;
                        font.drawInBatch(text.text(),text.x(),text.y(),text.color(),text.shadow(),poseStack.last().pose(),buffer,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
                    }
                }
                case MULT_MATRIX -> {
                    if(cmd.payload instanceof float[] matrix && matrix.length>=16) {
                        org.joml.Matrix4f transform=new org.joml.Matrix4f().set(matrix);
                        poseStack.mulPose(transform);
                    }
                }
                case RENDER_GUI_ITEM -> {
                    if(cmd.payload instanceof GLRecorder.GuiItemDraw item) jp.ngt.ngtlib.renderer.LegacyItemRenderer.replayGui(item,poseStack,buffer);
                }
                case LOAD_NAME -> {}
                case RENDER_ITEM -> {
                    if(cmd.payload instanceof GLRecorder.ItemDraw item) {
                        var minecraft=net.minecraft.client.Minecraft.getInstance();
                        minecraft.getItemRenderer().renderStatic(item.stack(),net.minecraft.world.item.ItemDisplayContext.FIXED,
                                light,packedOverlay,poseStack,buffer,minecraft.level,item.seed());
                    }
                }
                // value = return (script inneremissiveblock )
                case BRIGHTNESS -> light = cmd.a < 0 ? (legacyPass > RenderPass.LIGHT.id ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight) : (int) cmd.a;
                case COLOR -> {
                    colR = cmd.a;
                    colG = cmd.b;
                    colB = cmd.c;
                    colA = cmd.d;
                }
                case BIND_TEXTURE -> {
                    // texture bind (CustomLightParts renderingrearprocessing ) up …
                    if (cmd.payload instanceof GLRecorder.TexBind tb) {
                        overrideTex = (tb.location() == null || isDefaultTexturePath(tb.rawPath())) ? null : tb.location();
                    } else {
                        overrideTex = cmd.payload instanceof ResourceLocation rl ? rl : null;
                    }
                }
                case RENDER_PARTS, RENDER_GROUPS -> {
                    if (cmd.payload instanceof Set<?> names) {
                        // color FBO for: ActionParts ID color dedicatedbuffer
                        if (cmd.partsRef instanceof jp.ngt.rtm.render.ActionParts apRef) {
                            com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.emitParts(
                                apRef, poseStack, packedLight, packedOverlay);
                        } else {
                            com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.emitGroups(
                                (Set<String>) names, poseStack, packedLight, packedOverlay);
                        }
                        if (overrideTex != null && bodyGraph != null) {
                            // texture (emissive/ ): model from group …
                            for (Object name : names) {
                                drawModelGroup(bodyGraph, String.valueOf(name), poseStack, buffer,
                                        light, packedOverlay, overrideTex, colR, colG, colB, colA, true,
                                        legacyPass);
                            }
                        } else if (model != null && legacyPass >= RenderPass.LIGHT.id) {
                            // emissivepath: Light material ***_light0/1/2.png (…
                            model.renderNamedGroupsEmissive(poseStack, LegacyColorBuffer.tint(buffer,colR,colG,colB,colA), light, packedOverlay,
                                    (Set<String>) names, legacyPass);
                        } else if (model != null) {
                            // Legacy behavior.
                            boolean translucentPass = legacyPass == RenderPass.TRANSPARENT.id;
                            model.renderNamedGroups(poseStack, LegacyColorBuffer.tint(buffer,colR,colG,colB,colA), light, packedOverlay, translucentPass,
                                    (Set<String>) names, excluded);
                        }
                    }
                }
                case DRAW_TESS -> {
                    if (cmd.payload instanceof GLRecorder.TessDraw draw) {
                        // script bind model default texture (catenary …
                        drawTess(draw, poseStack, draw.useCurrentColor ? LegacyColorBuffer.tint(buffer,colR,colG,colB,colA) : buffer, light, packedOverlay,
                                overrideTex != null ? overrideTex : defaultTessTex);
                    }
                }
                case DRAW_MODEL_GROUP -> {
                    if (cmd.payload instanceof PolygonModel pm) {
                        // a = original renderPart(smoothing, ...)
                        drawModelGroup(pm, cmd.name, poseStack, buffer, light, packedOverlay, overrideTex,
                                colR, colG, colB, colA, cmd.a != 0.0F, legacyPass);
                    }
                }
                case RENDER_BLOCK -> {
                    // NGTO Builder : BlockState …
                    if (cmd.payload instanceof net.minecraft.world.level.block.state.BlockState st
                            && !st.isAir()) {
                        poseStack.pushPose();
                        poseStack.translate(cmd.a, cmd.b, cmd.c);
                        net.minecraft.client.Minecraft.getInstance().getBlockRenderer()
                            .renderSingleBlock(st, poseStack, buffer, light, packedOverlay);
                        poseStack.popPose();
                    }
                }
            }
        }
        } finally {
            StaticMesh.endScope();
        }
        } finally {
            if (lastState != prevPlayback) {
                jp.ngt.ngtlib.renderer.LegacyRenderState.setPlayback(prevPlayback);
            }
        }
        while (depth > 0) {
            poseStack.popPose();
            depth--;
        }
    }

    private static final int GL_TRIANGLES = 4;
    private static final int GL_TRIANGLE_FAN = 6;
    private static final int GL_QUADS = 7;

    /** front /rotation for RenderType */
    public static final RenderType ADDITIVE_TESS = RenderType.create(
        "rtmu_additive_light",
        com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
        com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,
        256,
        false,
        true,
        RenderType.CompositeState.builder()
            .setShaderState(net.minecraft.client.renderer.RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(net.minecraft.client.renderer.RenderStateShard.NO_TEXTURE)
            .setTransparencyState(net.minecraft.client.renderer.RenderStateShard.ADDITIVE_TRANSPARENCY)
            .setCullState(net.minecraft.client.renderer.RenderStateShard.NO_CULL)
            .setLightmapState(net.minecraft.client.renderer.RenderStateShard.LIGHTMAP)
            .setOverlayState(net.minecraft.client.renderer.RenderStateShard.OVERLAY)
            .setWriteMaskState(net.minecraft.client.renderer.RenderStateShard.COLOR_WRITE)
            .createCompositeState(false));

    /** ActionParts for RenderType */
    public static final RenderType OUTLINE_TESS = RenderType.create(
        "rtmu_outline_light",
        com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY,
        com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,
        256,
        false,
        true,
        RenderType.CompositeState.builder()
            .setShaderState(net.minecraft.client.renderer.RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
            .setTextureState(net.minecraft.client.renderer.RenderStateShard.NO_TEXTURE)
            .setTransparencyState(net.minecraft.client.renderer.RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setCullState(net.minecraft.client.renderer.RenderStateShard.CULL)
            .setLightmapState(net.minecraft.client.renderer.RenderStateShard.LIGHTMAP)
            .setOverlayState(net.minecraft.client.renderer.RenderStateShard.OVERLAY)
            .setWriteMaskState(net.minecraft.client.renderer.RenderStateShard.COLOR_WRITE)
            .createCompositeState(false));

    private static final ThreadLocal<float[]> TESS_NORMALS = new ThreadLocal<>();

    private static void drawTess(GLRecorder.TessDraw draw, PoseStack poseStack, MultiBufferSource buffer,
                                 int light, int overlay, ResourceLocation texture) {
        ResourceLocation tex = texture != null ? texture
                : ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        // Legacy behavior.
        if (draw.cullFront) {
            com.mojang.blaze3d.systems.RenderSystem.enableCull();
            org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_FRONT);
        }
        RenderType tessType = draw.cullFront ? OUTLINE_TESS : draw.additive ? ADDITIVE_TESS : RenderType.entityTranslucent(tex);
        boolean lineMode=draw.mode>=1 && draw.mode<=3;
        tessType = LegacyRenderTypes.select(tessType,tex,true,draw.cullFront,!draw.additive,
                lineMode ? com.mojang.blaze3d.vertex.VertexFormat.Mode.DEBUG_LINES : com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,
                770,draw.additive ? 1 : 771);
        if(draw.mode==0) tessType=LegacyRenderTypes.points(tex,draw.additive);
        VertexConsumer vc = buffer.getBuffer(tessType);
        int stride = 9;
        int count = draw.verts.length / stride;
        float[] previousNormals = TESS_NORMALS.get();
        TESS_NORMALS.set(draw.normals);
        try {
        switch (draw.mode) {
            case 0 -> {
                Vector3f normal=new Vector3f(0,0,1);
                for(int index=0;index<count;index++) for(int corner=0;corner<4;corner++)
                    emitVertex(vc,poseStack.last(),draw.verts,index,normal,light,overlay);
            }
            case 1,2,3 -> {
                int edges=draw.mode==1 ? count/2 : draw.mode==2 ? count : Math.max(0,count-1);
                Vector3f normal=new Vector3f(0,0,1);
                for(int edge=0;edge<edges;edge++) {
                    int first=draw.mode==1 ? edge*2 : edge;
                    int second=draw.mode==2 ? (edge+1)%count : first+1;
                    emitVertex(vc,poseStack.last(),draw.verts,first,normal,light,overlay);
                    emitVertex(vc,poseStack.last(),draw.verts,second,normal,light,overlay);
                }
            }
            case GL_QUADS -> {
                for (int q = 0; q + 4 <= count; q += 4) {
                    emitQuad(vc, poseStack, draw.verts, q, q + 1, q + 2, q + 3, light, overlay);
                }
            }
            case GL_TRIANGLES -> {
                for (int t = 0; t + 3 <= count; t += 3) {
                    emitQuad(vc, poseStack, draw.verts, t, t + 1, t + 2, t + 2, light, overlay);
                }
            }
            case 5 -> {
                for (int t=0;t+2<count;t++) {
                    int a=(t&1)==0 ? t : t+1, b=(t&1)==0 ? t+1 : t;
                    emitQuad(vc,poseStack,draw.verts,a,b,t+2,t+2,light,overlay);
                }
            }
            case 8 -> {
                for(int t=0;t+3<count;t+=2) emitQuad(vc,poseStack,draw.verts,t,t+1,t+3,t+2,light,overlay);
            }
            case 9, GL_TRIANGLE_FAN -> {
                for (int t = 1; t + 2 <= count; t++) {
                    emitQuad(vc, poseStack, draw.verts, 0, t, t + 1, t + 1, light, overlay);
                }
            }
            default -> {
                // Unsupported primitive modes do not produce triang…
            }
        }
        } finally {
            if(previousNormals==null) TESS_NORMALS.remove(); else TESS_NORMALS.set(previousNormals);
        }
        if (draw.cullFront) {
            // front flush GL state
            if (buffer instanceof MultiBufferSource.BufferSource bs) {
                bs.endBatch(OUTLINE_TESS);
            }
            org.lwjgl.opengl.GL11.glCullFace(org.lwjgl.opengl.GL11.GL_BACK);
        }
    }

    private static void emitQuad(VertexConsumer vc, PoseStack poseStack, float[] v,
                                 int i0, int i1, int i2, int i3, int light, int overlay) {
        Vector3f normal = quadNormal(v, i0, i1, i2);
        PoseStack.Pose pose = poseStack.last();
        emitVertex(vc, pose, v, i0, normal, light, overlay);
        emitVertex(vc, pose, v, i1, normal, light, overlay);
        emitVertex(vc, pose, v, i2, normal, light, overlay);
        emitVertex(vc, pose, v, i3, normal, light, overlay);
    }

    private static final ThreadLocal<Vector3f> QUAD_NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);

    private static Vector3f quadNormal(float[] v, int i0, int i1, int i2) {
        int a = i0 * 9, b = i1 * 9, c = i2 * 9;
        float ax = v[b] - v[a], ay = v[b + 1] - v[a + 1], az = v[b + 2] - v[a + 2];
        float bx = v[c] - v[a], by = v[c + 1] - v[a + 1], bz = v[c + 2] - v[a + 2];
        Vector3f n = QUAD_NORMAL_SCRATCH.get().set(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
        // ★ ( up )
        com.portofino.realtrainmodunofficial.client.model.FaceNormals.normalize(n);
        return n;
    }

    private static void emitVertex(VertexConsumer vc, PoseStack.Pose pose, float[] v, int index,
                                   Vector3f normal, int light, int overlay) {
        int o = index * 9;
        Matrix4f mat = pose.pose();
        // addVertex(Matrix4f,..)/setNormal(Pose,..) …
        VertexConsumer written = VertexWriter.addVertex(vc, mat, v[o], v[o + 1], v[o + 2])
                .setColor(v[o + 5], v[o + 6], v[o + 7], v[o + 8])
                .setUv(v[o + 3], v[o + 4])
                .setOverlay(overlay)
                .setLight(light);
        float[] normals = TESS_NORMALS.get();
        if(normals!=null && index*3+2<normals.length) {
            VertexWriter.setNormal(written,pose,normals[index*3],normals[index*3+1],normals[index*3+2]);
        } else VertexWriter.setNormal(written, pose, normal.x, normal.y, normal.z);
    }

    private static final java.util.Map<float[], int[]> FLAT_TRI_INDICES_CACHE =
        new java.util.WeakHashMap<>();

    private static int[] cachedTriIndices(float[] flat) {
        int[] cached = FLAT_TRI_INDICES_CACHE.get(flat);
        if (cached == null) {
            cached = com.portofino.realtrainmodunofficial.client.model.LegacyTriangleSubmission.indices(flat);
            FLAT_TRI_INDICES_CACHE.put(flat, cached);
        }
        return cached;
    }

    private static final class FlatGroupEntry {
        GroupObject group;
        float[] flat;
        long verifiedTick = Long.MIN_VALUE;
        final StaticMesh mesh = new StaticMesh();
        private FlatGroupSource source;

        FlatGroupSource source(boolean smoothing) {
            if (this.source == null || this.source.flat() != this.flat || this.source.smoothing() != smoothing) {
                this.source = new FlatGroupSource(this.flat, smoothing);
            }
            return this.source;
        }
    }

    /** drawModelGroup for vertexcache (smoothing/flat separated, verified at most once per tick) */
    private static final java.util.Map<PolygonModel, java.util.Map<String, FlatGroupEntry>> FLAT_GROUP_CACHE_SMOOTH =
        new java.util.WeakHashMap<>();
    private static final java.util.Map<PolygonModel, java.util.Map<String, FlatGroupEntry>> FLAT_GROUP_CACHE_FLAT =
        new java.util.WeakHashMap<>();
    private static final float[] FLAT_EMPTY = new float[0];

    private static FlatGroupEntry flatGroupEntry(PolygonModel pm, String groupName, boolean smoothing) {
        var cache = smoothing ? FLAT_GROUP_CACHE_SMOOTH : FLAT_GROUP_CACHE_FLAT;
        java.util.Map<String, FlatGroupEntry> byName = cache.get(pm);
        if (byName == null) {
            byName = new java.util.HashMap<>();
            cache.put(pm, byName);
        }
        String key = groupName == null ? "" : groupName;
        FlatGroupEntry entry = byName.get(key);
        long tick = currentClientTick();
        if (entry != null && entry.verifiedTick == tick) {
            return entry;
        }
        GroupObject group = null;
        for (GroupObject candidate : pm.groupObjects) {
            if (candidate.name.equalsIgnoreCase(groupName)) {
                group = candidate;
                break;
            }
        }
        if (entry == null) {
            entry = new FlatGroupEntry();
            byName.put(key, entry);
        }
        if (entry.group != group || !com.portofino.realtrainmodunofficial.client.model.LegacyModelGeometry.matches(group, smoothing, entry.flat)) {
            entry.group = group;
            entry.flat = buildFlatGroup(group, smoothing);
            entry.mesh.close();
        }
        entry.verifiedTick = tick;
        return entry;
    }

    private static float[] flatGroupVerts(PolygonModel pm, String groupName, boolean smoothing) {
        return flatGroupEntry(pm, groupName, smoothing).flat;
    }

    private static long currentClientTick() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        return level != null ? level.getGameTime() : Long.MIN_VALUE;
    }

    /** drawModelGroup decompress ( / … */
    private static float[] buildFlatGroup(GroupObject group, boolean smoothing) {
        return com.portofino.realtrainmodunofficial.client.model.LegacyModelGeometry.flatten(group, smoothing);
    }

    private static void drawModelGroup(PolygonModel pm, String groupName, PoseStack poseStack,
                                       MultiBufferSource buffer, int light, int overlay, ResourceLocation texture,
                                       float colR, float colG, float colB, float colA, boolean smoothing) {
        drawModelGroup(pm, groupName, poseStack, buffer, light, overlay, texture,
                colR, colG, colB, colA, smoothing, RenderPass.NORMAL.id);
    }

    private static void drawModelGroup(PolygonModel pm, String groupName, PoseStack poseStack,
                                       MultiBufferSource buffer, int light, int overlay, ResourceLocation texture,
                                       float colR, float colG, float colB, float colA, boolean smoothing,
                                       int legacyPass) {
        FlatGroupEntry entry = flatGroupEntry(pm, groupName, smoothing);
        float[] flat = entry.flat;
        if (flat.length == 0) {
            return;
        }
        ResourceLocation tex = texture != null ? texture
                : ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        // ModelObject binds the original image for every pa…
        boolean normalPass = legacyPass == RenderPass.NORMAL.id;
        boolean cull = MqoModelLoader.shouldCullModelFaces(null);
        boolean blend = !normalPass;
        boolean vehicle = legacyPass < 2
            && com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle() != null;
        if (!vehicle && overlay == net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
                && !com.portofino.realtrainmodunofficial.client.ShaderCompat.active()
                && !MqoModelLoader.captureMode) {
            float[] tint = new float[4];
            LegacyColorBuffer.modulate(buffer, colR, colG, colB, colA, tint);
            if (entry.mesh.draw(entry.source(smoothing), LegacyRenderTypes.mesh(tex, blend, cull),
                    poseStack, light, tint[0], tint[1], tint[2], tint[3])) {
                return;
            }
        }
        var mode=com.portofino.realtrainmodunofficial.client.model.LegacyIrisGeometry.useTriangles(com.portofino.realtrainmodunofficial.client.ShaderCompat.active(), smoothing) ? com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES : com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;
        RenderType groupType = LegacyRenderTypes.select(
            cull ? RtmuRenderTypes.entityCutoutTriangles(tex) : RtmuRenderTypes.entityCutoutNoCullTriangles(tex),
            tex,blend,cull,true,mode);
        if (vehicle) {
            groupType = LegacyRenderTypes.vehicle(groupType,tex,blend,cull,true,
                mode,LegacyColorBuffer.alpha(buffer,(int)(colA*255))/255F);
        }
        if (overlay == net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
                && StaticMesh.usable()
                && !(com.portofino.realtrainmodunofficial.client.ShaderCompat.active()
                    && !LegacyRenderTypes.isOpaque(groupType)
                    && !drawingGlass
                    && !com.portofino.realtrainmodunofficial.client.ShaderCompat.shadowPass())
                && !MqoModelLoader.captureMode) {
            float[] tint = new float[4];
            LegacyColorBuffer.modulate(buffer, colR, colG, colB, colA, tint);
            if (entry.mesh.draw(entry.source(smoothing),
                    vehicle || com.portofino.realtrainmodunofficial.client.ShaderCompat.active() ? groupType : LegacyRenderTypes.mesh(tex, blend, cull),
                    poseStack, light, tint[0], tint[1], tint[2], tint[3])) {
                return;
            }
        }
        StaticMesh.closeRun();
        MqoModelLoader.verticesQueued = true;
        VertexConsumer vc = LegacyShaderAttributes.wrap(buffer.getBuffer(groupType));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        org.joml.Matrix3f nm = pose.normal();
        // color setColor(float×4) (int)(f*255.0F) 1 …
        int cr = (int) (colR * 255.0F);
        int cg = (int) (colG * 255.0F);
        int cb = (int) (colB * 255.0F);
        int ca = (int) (colA * 255.0F);
        // ★normal convert vertex 1 buildFlatGroup …
        boolean useQuads = mode == com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;
        int[] indices = useQuads ? null : cachedTriIndices(flat);
        int submitCount = useQuads ? flat.length / 8 : indices.length;
        for (int submitted = 0; submitted < submitCount; submitted++) {
            int index = useQuads ? submitted : indices[submitted];
            emitVertex(vc, mat, nm, flat, index * 8, cr, cg, cb, ca, overlay, light);
        }
    }

    private record FlatGroupSource(float[] flat, boolean smoothing) implements StaticMesh.Source {
        @Override
        public void emit(StaticMesh.Writer out) {
            for (int index : cachedTriIndices(this.flat)) {
                this.vertex(out, index * 8);
            }
        }

        @Override
        public void emitForShaderPack(StaticMesh.Writer out, boolean quads) {
            if (quads == this.smoothing) {
                return;
            }
            if (!quads) {
                this.emit(out);
                return;
            }
            for (int p = 0; p < this.flat.length; p += 8) {
                this.vertex(out, p);
            }
        }

        private void vertex(StaticMesh.Writer out, int p) {
            out.vertex(this.flat[p], this.flat[p + 1], this.flat[p + 2], this.flat[p + 3], this.flat[p + 4],
                this.flat[p + 5], this.flat[p + 6], this.flat[p + 7]);
        }
    }

    /** flat array 1 vertex ( / from same ) */
    private static void emitVertex(VertexConsumer vc, Matrix4f mat, org.joml.Matrix3f nm,
                                   float[] flat, int p, int cr, int cg, int cb, int ca,
                                   int overlay, int light) {
        float nx = flat[p + 5], ny = flat[p + 6], nz = flat[p + 7];
        float tnx = nm.m00() * nx + nm.m10() * ny + nm.m20() * nz;
        float tny = nm.m01() * nx + nm.m11() * ny + nm.m21() * nz;
        float tnz = nm.m02() * nx + nm.m12() * ny + nm.m22() * nz;
        VertexWriter.addVertex(vc, mat, flat[p], flat[p + 1], flat[p + 2])
                .setColor(cr, cg, cb, ca)
                .setUv(flat[p + 3], flat[p + 4])
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(tnx, tny, tnz);
    }


}
