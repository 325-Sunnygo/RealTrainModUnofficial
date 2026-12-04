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

    private static final String PRELUDE = com.portofino.realtrainmodunofficial.script.PackScriptSource.PRELUDE;

    private static final Map<String, Scripted> CACHE = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null, null, null, "<invalid>");

    public static void invalidateAll() {
        CACHE.clear();
        closeFlatGroupVbos(FLAT_GROUP_CACHE_SMOOTH);
        closeFlatGroupVbos(FLAT_GROUP_CACHE_FLAT);
    }

    private static void closeFlatGroupVbos(java.util.Map<PolygonModel, java.util.Map<String, FlatGroupEntry>> cache) {
        for (var map : cache.values()) {
            for (var entry : map.values()) {
                if (entry.vbo != null && !entry.vbo.isInvalid()) {
                    entry.vbo.close();
                }
                entry.vbo = null;
                entry.vboLight = Integer.MIN_VALUE;
            }
        }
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

    private static Scripted create(VehicleDefinition def) {
        try {
            String source = VehiclePackLoader.readScriptContent(def);
            if (source == null || source.isBlank()) {
                throw new IllegalArgumentException("Vehicle script not readable: " + def.getScriptPath());
            }
            // KaizPatchX ModelObject: script evaluate renderClass…
            String expanded = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, def.getScriptPath());
            ScriptEngine se = ScriptUtil.doScript(PRELUDE + expanded, def.getScriptPath());
            Object rcName = se.get("renderClass");
            if (rcName == null) {
                RealTrainModUnofficial.LOGGER.warn("Vehicle script has no renderClass: {}", def.getId());
                return INVALID;
            }
            Class<?> rc = Class.forName(rcName.toString(), true, ScriptUtil.class.getClassLoader());
            Object instance = newRenderer(rc);
            if (!(instance instanceof VehiclePartsRenderer renderer)) {
                RealTrainModUnofficial.LOGGER.warn("renderClass {} is not a VehiclePartsRenderer ({})", rcName, def.getId());
                return INVALID;
            }
            renderer.setScript(se);
            renderer.scriptName = def.getId() + " (" + def.getScriptPath() + ")";
            se.put("renderer", renderer);

            RealTrainModUnofficial.LOGGER.info("[RTMU] vehicle script init: {} ({})", def.getId(), def.getScriptPath());
            ModelObject modelObject = buildModelObject(def);
            jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> modelSet = def.isCarType()
                    ? jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getVehicleModelSet(def.getId())
                    : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getTrainModelSet(def.getId());
            renderer.init(modelSet, modelObject);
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

    /** Unscripted vehicles need the same terrain-before-… */
    public static boolean deferBakedAlpha(PoseStack pose,
            java.util.function.BiConsumer<PoseStack,MultiBufferSource> draw) {
        if (!levelRenderActive || com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) return false;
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
        if (!levelRenderActive) {
            return false;
        }
        // ★ in use rear (set )
        if (com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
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


    private static Object newRenderer(Class<?> rc) throws ReflectiveOperationException {
        try {
            return rc.getConstructor(String[].class).newInstance(new Object[]{new String[]{"true"}});
        } catch (NoSuchMethodException e) {
            return rc.getDeclaredConstructor().newInstance();
        }
    }

    private static ModelObject buildModelObject(VehicleDefinition def) {
        ModelObject mo = new ModelObject(new TextureSet[0]);
        // model (CustomAnimator setFacesFromParts …
        try {
            String modelFile = def.getModelFile();
            if (modelFile != null && !modelFile.isBlank()) {
                byte[] bytes = NGTFileLoader.findAsset("models/" + modelFile);
                if (bytes == null) {
                    bytes = NGTFileLoader.findAsset(modelFile);
                }
                if (bytes != null) {
                    mo.model = ModelLoader.parse(bytes, modelFile,def.getModelAccuracy(),4);
                }
            }
        } catch (Exception e) {
        }
        if (mo.model == null) {
            mo.model = new PolygonModel();
        }
        mo.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(mo.model, def.getTextureOverrides()));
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

        // --- scriptrenderingresult cache -----------------------------…
        private volatile int[] overlayMatIds;

        /** 1 path ( path or emissivepath or material ) */
        private static final class CachedPass {
            final GLRecorder rec;
            final int pass;
            final Set<String> excluded;
            // null = material tessellator (direction )
            final ResourceLocation overlayTexture;
            CachedPass(GLRecorder rec, int pass, Set<String> excluded) {
                this(rec, pass, excluded, null);
            }
            CachedPass(GLRecorder rec, int pass, Set<String> excluded, ResourceLocation overlayTexture) {
                this.rec = rec;
                this.pass = pass;
                this.excluded = excluded;
                this.overlayTexture = overlayTexture;
            }
        }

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
            // (translucent) delaybuffer for detection rendering vehicle
            com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(entity);
            activeDefaultTexPaths = this.defaultTexPaths;
            try {
                return renderDispatch(entity, partialTick, poseStack, buffer, packedLight, packedOverlay, bodyModel);
            } finally {
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(null);
                activeDefaultTexPaths = java.util.Set.of();
            }
        }

        private boolean renderDispatch(Object entity, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel bodyModel) {
            // ★script execute count RTMU (script )
            return LocalSpaceBatch.run(poseStack, buffer,
                    (localPose, localBuffer) -> renderReal(entity, partialTick, localPose,
                            localBuffer, packedLight, packedOverlay, bodyModel, null));
        }


        private static boolean recordersIdentical(GLRecorder a, GLRecorder b) {
            List<GLRecorder.Cmd> ca = a.getCommands();
            List<GLRecorder.Cmd> cb = b.getCommands();
            if (ca.size() != cb.size()) {
                return false;
            }
            for (int i = 0; i < ca.size(); i++) {
                GLRecorder.Cmd x = ca.get(i);
                GLRecorder.Cmd y = cb.get(i);
                if (x.op != y.op
                        || Float.floatToIntBits(x.a) != Float.floatToIntBits(y.a)
                        || Float.floatToIntBits(x.b) != Float.floatToIntBits(y.b)
                        || Float.floatToIntBits(x.c) != Float.floatToIntBits(y.c)
                        || Float.floatToIntBits(x.d) != Float.floatToIntBits(y.d)
                        || !java.util.Objects.equals(x.name, y.name)
                        || !java.util.Objects.equals(x.state, y.state)
                        || !payloadIdentical(x.payload, y.payload)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean payloadIdentical(Object p, Object q) {
            if (p == q) {
                return true;
            }
            if (p == null || q == null) {
                return false;
            }
            if (p instanceof GLRecorder.TessDraw tp) {
                return q instanceof GLRecorder.TessDraw tq
                        && tp.mode == tq.mode && java.util.Arrays.equals(tp.verts, tq.verts)
                        && java.util.Arrays.equals(tp.normals,tq.normals) && tp.additive==tq.additive && tp.cullFront==tq.cullFront && tp.useCurrentColor==tq.useCurrentColor;
            }
            // Quaternionf / Set<String> / ResourceLocation / Bl…
            return p.equals(q);
        }

        private static final Matrix4f SELECTION_MV_SCRATCH = new Matrix4f();

        /** scriptrendering processing ( RenderVehicleBase.doRender same) */
        private boolean renderReal(Object entity, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   MqoModelLoader.MqoModel bodyModel, List<CachedPass> sink) {
            var window=net.minecraft.client.Minecraft.getInstance().getWindow();
            SELECTION_MV_SCRATCH.set(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose());
            try(var selection=jp.ngt.ngtlib.renderer.LegacySelection.context(SELECTION_MV_SCRATCH,
                    com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(),this.renderer.getPolygonModel(),
                    window==null?1:window.getWidth(),window==null?1:window.getHeight())) {
                return renderRealWithSelection(entity,partialTick,poseStack,buffer,packedLight,packedOverlay,bodyModel,sink);
            }
        }

        private boolean renderRealWithSelection(Object entity, float partialTick, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   MqoModelLoader.MqoModel bodyModel, List<CachedPass> sink) {
            // ActionParts for: model → (original PICK path …
            com.portofino.realtrainmodunofficial.client.ActionPartsPicker.record(entity, null, this.renderer);
            // Legacy behavior.
            GLRecorder normal = record(entity, RenderPass.NORMAL.id, partialTick);
            // ★ isEmpty hasGeometry check
            if (normal == null || !normal.hasGeometry()) {
                return false;
            }
            PolygonModel graph = this.modelObject != null ? this.modelObject.model : null;
            // Legacy behavior.
            java.util.Set<String> excluded = exclusionPartsOf(entity);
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
            if (sink != null) {
                // excluded entityinternal cache
                sink.add(new CachedPass(normal, RenderPass.NORMAL.id, excluded == null ? null : Set.copyOf(excluded)));
            }
            // lightweight optimization vehicle direction : (up NORMAL path) …
            renderMaterialOverlays(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                    bodyModel, sink, RenderPass.NORMAL.id);
            // ★emissivepath (2-4) translucentpath (1= )
            flushBatch(buffer);
            renderBodyLight(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                    bodyModel, graph, sink, preLight0);
            flushBatch(buffer);
            // ★translucentpath (TRANSPARENT=1)
            GLRecorder transparent = record(entity, RenderPass.TRANSPARENT.id, partialTick, true);
            if (transparent != null && transparent.hasGeometry()) {
                // ★ rail (original Forge renderingpath 1 sameposition)
                if (!enqueueTranslucent(transparent, poseStack, packedLight, packedOverlay, bodyModel, graph,
                        excluded, entity, this.defaultTexPaths)) {
                    // worldrendering outer (model )
                    replay(transparent, poseStack, buffer, packedLight, packedOverlay, bodyModel, graph,
                            RenderPass.TRANSPARENT.id, excluded);
                }
                if (sink != null) {
                    sink.add(new CachedPass(transparent, RenderPass.TRANSPARENT.id,
                            excluded == null ? null : Set.copyOf(excluded)));
                }
            }
            return true;
        }

        /** rendering sameorder path buffer */
        /** vehiclerendering BufferSource.endBatch call frame buffer … */
        private static final boolean FLUSH_BETWEEN_PASSES = false;

        private static void flushBatch(MultiBufferSource buffer) {
            if (!FLUSH_BETWEEN_PASSES && !com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
                return;
            }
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
                                     MqoModelLoader.MqoModel bodyModel, PolygonModel graph, List<CachedPass> sink,
                                     GLRecorder preLight0) {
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
                if (sink != null) {
                    sink.add(new CachedPass(rec, pass, null));
                }
                // ★original renderWithTexture same path material
                // script call (MatId path feature )
                renderMaterialOverlays(entity, partialTick, poseStack, buffer, packedLight, packedOverlay,
                        bodyModel, sink, pass);
            }
        }

        /** vehicle ? = speed0 / ( ) */
        private static boolean isFullyStatic(Object entity) {
            if (!(entity instanceof EntityTrainBase train)) {
                return false;
            }
            if (train.getSpeed() != 0.0F) {
                return false;
            }
            if (entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> v) {
                if (!atEndpoint(v.doorMoveL, jp.ngt.rtm.entity.vehicle.EntityVehicleBase.MAX_DOOR_MOVE)
                        || !atEndpoint(v.doorMoveR, jp.ngt.rtm.entity.vehicle.EntityVehicleBase.MAX_DOOR_MOVE)
                        || !atEndpoint(v.pantograph_F, jp.ngt.rtm.entity.vehicle.EntityVehicleBase.MAX_PANTOGRAPH_MOVE)
                        || !atEndpoint(v.pantograph_B, jp.ngt.rtm.entity.vehicle.EntityVehicleBase.MAX_PANTOGRAPH_MOVE)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean atEndpoint(int value, int max) {
            return value <= 0 || value >= max;
        }


        /** renderingresult leftright vehiclestate */
        private long signature(Object entity) {
            EntityTrainBase train = (EntityTrainBase) entity;
            long h = 1125899906842597L;
            h = 31L * h + Float.floatToIntBits(train.wheelRotationR);
            h = 31L * h + Float.floatToIntBits(train.wheelRotationL);
            int dir = train.getTrainDirection();
            h = 31L * h + dir;
            h = 31L * h + train.getTrainStateData(TrainState.TrainStateType.State_Light.id);
            h = 31L * h + train.getTrainStateData(TrainState.TrainStateType.State_Destination.id);
            h = 31L * h + (train.getConnectedTrain(dir) == null ? 0 : 1);
            h = 31L * h + (train.getConnectedTrain(1 - dir) == null ? 0 : 1);
            if (entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> v) {
                h = 31L * h + v.doorMoveL;
                h = 31L * h + v.doorMoveR;
                h = 31L * h + v.pantograph_F;
                h = 31L * h + v.pantograph_B;
            }
            Set<String> ex = exclusionPartsOf(entity);
            h = 31L * h + (ex == null ? 0 : ex.hashCode());
            return h;
        }

        /** script render(entity, pass, partialTick) 1 path … */

        // -------------------------------------------------…

        /** 1 tick to vehicle rendering every frame Nashorn render… */
        private static final int RECORD_QUANTA_PER_TICK = 4;

        /** 1 = (path, material) */
        private static final class RecordSlot {
            final int key;
            GLRecorder rec;
            long quantum = Long.MIN_VALUE;
            boolean failed;

            RecordSlot(int key) {
                this.key = key;
            }
        }

        /** entity reference vehicle (no Integer boxing / HashMap overhead) */
        private final java.util.WeakHashMap<Object, java.util.List<RecordSlot>> recordCache =
            new java.util.WeakHashMap<>();

        /** tick frameinnerposition value */
        private static long recordQuantum(Object entity, float partialTick) {
            long gameTime;
            if (entity instanceof net.minecraft.world.entity.Entity e && e.level() != null) {
                gameTime = e.level().getGameTime();
            } else {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                if (mc.level == null) {
                    return Long.MIN_VALUE;
                }
                gameTime = mc.level.getGameTime();
            }
            if (isFullyStatic(entity)) {
                return gameTime * RECORD_QUANTA_PER_TICK;
            }
            float clamped = partialTick < 0.0F ? 0.0F : (partialTick > 1.0F ? 1.0F : partialTick);
            return gameTime * RECORD_QUANTA_PER_TICK + (long) (clamped * RECORD_QUANTA_PER_TICK);
        }

        /** front */
        private GLRecorder recordCached(Object entity, int pass, int matId, float partialTick) {
            long quantum = recordQuantum(entity, partialTick);
            // entity (model ) / then
            if (entity == null || quantum == Long.MIN_VALUE) {
                return recordFresh(entity, pass, matId, partialTick, new GLRecorder());
            }
            java.util.List<RecordSlot> slots = this.recordCache.get(entity);
            if (slots == null) {
                slots = new java.util.ArrayList<>(4);
                this.recordCache.put(entity, slots);
            }
            int key = (pass << 16) | (matId & 0xFFFF);
            RecordSlot slot = null;
            for (int i = 0, n = slots.size(); i < n; i++) {
                RecordSlot candidate = slots.get(i);
                if (candidate.key == key) {
                    slot = candidate;
                    break;
                }
            }
            if (slot == null) {
                slot = new RecordSlot(key);
                slots.add(slot);
            }
            if (slot.quantum == quantum) {
                // same : result same
                return slot.failed ? null : slot.rec;
            }
            if (slot.rec == null) {
                slot.rec = new GLRecorder();
            }
            GLRecorder result = recordFresh(entity, pass, matId, partialTick, slot.rec);
            slot.quantum = quantum;
            slot.failed = result == null;
            return result;
        }

        /** script target */
        private GLRecorder recordFresh(Object entity, int pass, int matId, float partialTick,
                                       GLRecorder target) {
            target.clear();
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
                return null;
            } finally {
                this.renderer.currentMatId = 0;
                this.renderer.currentPass = 0;
                GLRecorder.deactivate();
            }
            // script (emissivepath vehicle …
            // ★ :
            return target;
        }

        private GLRecorder record(Object entity, int pass, float partialTick) {
            return record(entity, pass, partialTick, false);
        }

        /** framerear to vehicle ( front buffer dedicated … */
        private GLRecorder record(Object entity, int pass, float partialTick, boolean fresh) {
            return recordCached(entity, pass, 0, partialTick);
        }

        /** material tessellator (direction /speed /ATC/ / innerLED)
         * ★original renderWithTexture same path (2..4) material
         * script call (500 MatId path feature ) */
        private void renderMaterialOverlays(Object entity, float partialTick, PoseStack poseStack,
                                            MultiBufferSource buffer, int packedLight, int packedOverlay,
                                            MqoModelLoader.MqoModel bodyModel, List<CachedPass> sink,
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

            int[] ids = this.overlayMatIds;
            if (ids != null) {
                // : matId execute
                for (int matId : ids) {
                    drawOneOverlay(entity, pass, partialTick, matId, bodyModel, sm, poseStack, buffer, packedLight, packedOverlay, sink);
                }
                return;
            }
            // : material render tess rendering matId …
            java.util.List<Integer> found = new ArrayList<>();
            for (int matId = 1; matId < matCount; matId++) {
                if (drawOneOverlay(entity, pass, partialTick, matId, bodyModel, sm, poseStack, buffer, packedLight, packedOverlay, sink)) {
                    found.add(matId);
                }
            }
            int[] arr = new int[found.size()];
            for (int i = 0; i < found.size(); i++) {
                arr[i] = found.get(i);
            }
            this.overlayMatIds = arr;
        }

        /** 1 material tess rendering true */
        private boolean drawOneOverlay(Object entity, int pass, float partialTick, int matId,
                                       MqoModelLoader.MqoModel bodyModel, MqoModelLoader.ScriptModel sm, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight, int packedOverlay, List<CachedPass> sink) {
            GLRecorder rec = recordMat(entity, pass, partialTick, matId);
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
            if (sink != null) {
                sink.add(new CachedPass(rec, pass, null, tex));
            }
            return true;
        }

        /** render matId 1 path (tessellator … */
        private GLRecorder recordMat(Object entity, int pass, float partialTick, int matId) {
            return recordCached(entity, pass, matId, partialTick);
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
                                    (Set<String>) names, null, excluded);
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
        com.mojang.blaze3d.vertex.VertexBuffer vbo;
        int vboLight = Integer.MIN_VALUE;
        boolean vboFailed;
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
            if (entry.vbo != null && !entry.vbo.isInvalid()) {
                entry.vbo.close();
            }
            entry.vbo = null;
            entry.vboLight = Integer.MIN_VALUE;
            entry.vboFailed = false;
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
        var mode=com.portofino.realtrainmodunofficial.client.model.LegacyIrisGeometry.useTriangles(com.portofino.realtrainmodunofficial.client.ShaderCompat.active(), smoothing) ? com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES : com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;
        RenderType groupType = LegacyRenderTypes.select(
            cull ? RtmuRenderTypes.entityCutoutTriangles(tex) : RtmuRenderTypes.entityCutoutNoCullTriangles(tex),
            tex,blend,cull,true,mode);
        if (legacyPass < 2 && com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle() != null) {
            groupType = LegacyRenderTypes.vehicle(groupType,tex,blend,cull,true,
                mode,LegacyColorBuffer.alpha(buffer,(int)(colA*255))/255F);
        }
        if (overlay == net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
                && !com.portofino.realtrainmodunofficial.client.ShaderCompat.isShaderPackInUse()
                && drawFlatGroupWithVbo(entry, groupType, poseStack, light, colR, colG, colB, colA)) {
            return;
        }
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

    private static final Matrix4f FLAT_VBO_MV_SCRATCH = new Matrix4f();

    private static boolean drawFlatGroupWithVbo(FlatGroupEntry entry, RenderType renderType,
                                                PoseStack poseStack, int light,
                                                float r, float g, float b, float a) {
        if (entry.vboFailed || entry.flat.length == 0) {
            return false;
        }
        com.mojang.blaze3d.vertex.VertexBuffer vbo = entry.vbo;
        if (vbo == null || entry.vboLight != light || vbo.isInvalid()) {
            try {
                int[] indices = cachedTriIndices(entry.flat);
                com.mojang.blaze3d.vertex.BufferBuilder bb = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(
                    com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES,
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
                for (int idx : indices) {
                    int p = idx * 8;
                    bb.addVertex(entry.flat[p], entry.flat[p + 1], entry.flat[p + 2])
                        .setColor(255, 255, 255, 255)
                        .setUv(entry.flat[p + 3], entry.flat[p + 4])
                        .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(entry.flat[p + 5], entry.flat[p + 6], entry.flat[p + 7]);
                }
                com.mojang.blaze3d.vertex.MeshData mesh = bb.build();
                if (mesh == null) {
                    return false;
                }
                if (vbo == null || vbo.isInvalid()) {
                    vbo = new com.mojang.blaze3d.vertex.VertexBuffer(
                        com.mojang.blaze3d.vertex.VertexBuffer.Usage.STATIC);
                    entry.vbo = vbo;
                }
                vbo.bind();
                vbo.upload(mesh);
                com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                entry.vboLight = light;
            } catch (Throwable t) {
                entry.vboFailed = true;
                return false;
            }
        }
        Matrix4f poseMat = poseStack.last().pose();
        boolean isIdentity = (poseMat.properties() & org.joml.Matrix4fc.PROPERTY_IDENTITY) != 0;
        boolean tinted = r < 0.999F || g < 0.999F || b < 0.999F || a < 0.999F;
        try {
            if (tinted) {
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(r, g, b, a);
            }
            renderType.setupRenderState();
            try {
                net.minecraft.client.renderer.ShaderInstance shader = com.mojang.blaze3d.systems.RenderSystem.getShader();
                if (shader == null) {
                    return false;
                }
                Matrix4f mv = isIdentity
                    ? com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()
                    : FLAT_VBO_MV_SCRATCH.set(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix()).mul(poseMat);
                vbo.bind();
                vbo.drawWithShader(mv, com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix(), shader);
                com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                return true;
            } finally {
                renderType.clearRenderState();
            }
        } catch (Throwable t) {
            return false;
        } finally {
            if (tinted) {
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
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

    private static Vector3f faceNormal(Face face, int[] idx) {
        Vertex v0 = face.vertices[idx[0]];
        Vertex v1 = face.vertices[idx[1]];
        Vertex v2 = face.vertices[idx[2]];
        float ax = v1.x - v0.x, ay = v1.y - v0.y, az = v1.z - v0.z;
        float bx = v2.x - v0.x, by = v2.y - v0.y, bz = v2.z - v0.z;
        Vector3f n = new Vector3f(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
        // ★ ( up )
        com.portofino.realtrainmodunofficial.client.model.FaceNormals.normalize(n);
        return n;
    }
}
