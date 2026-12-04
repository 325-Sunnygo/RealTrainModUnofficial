package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.train.EntityTrain;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Locale;

/** jp.ngt.rtm.entity.train.EntityTrain for (Phase… */
public class RtmTrainRenderer extends EntityRenderer<EntityTrain> {

    public RtmTrainRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityTrain entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }

    @Override
    public boolean shouldRender(EntityTrain entity, Frustum frustum, double camX, double camY, double camZ) {
        double half = Math.max(3.0D, entity.getConfig().trainDistance + 3.0D);
        AABB bounds = new AABB(
                entity.getX() - half, entity.getY() - 2.0D, entity.getZ() - half,
                entity.getX() + half, entity.getY() + 5.0D, entity.getZ() + half);
        return frustum.isVisible(bounds);
    }

    @Override
    public void render(EntityTrain entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        renderTrain(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private final java.util.Map<EntityTrain,Integer> poseChecks=new java.util.WeakHashMap<>();
    private void reportInitialPose(EntityTrain entity,VehicleDefinition def,MqoModelLoader.MqoModel model) {
        int checked=poseChecks.getOrDefault(entity,0);
        if(checked>=2 || (checked==1 && entity.tickCount<40))return;
        poseChecks.put(entity,checked+1);
        com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.info(
            "[RTMU] vehicle pose: model={} tick={} yaw={} pitch={} roll={} previousRoll={} scale={} bounds={}",
            def.getId(),entity.tickCount,entity.getYRot(),entity.getXRot(),entity.rotationRoll,entity.prevRotationRoll,def.getModelScale(),java.util.Arrays.toString(model.getSizeBox()));
    }

    private void renderTrain(EntityTrain entity, float entityYaw, float partialTicks, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight) {
        VehicleDefinition def = VehicleRegistry.getById(entity.getModelName());
        if (def == null) {
            return;
        }
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForVehicle(def);
        if (model == null) {
            return;
        }
        reportInitialPose(entity,def,model);
        // Legacy behavior.
        final int interiorLightState = entity.getTrainStateData(
            jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight.id);
        final int bodyLight = applyInteriorLighting(entity.level(),
            entity.getX(), entity.getY(), entity.getZ(),
            !def.getInteriorLights().isEmpty(), interiorLightState, packedLight);

        // rendering translucent (AlphaBlend) train…
        this.renderRidersFirst(entity, partialTicks, poseStack, buffer, packedLight);

        poseStack.pushPose();
        try {
            // Legacy behavior.
            float yaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            float pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
            float roll = Mth.lerp(partialTicks, entity.prevRotationRoll, entity.rotationRoll);
            poseStack.mulPose(Axis.ZP.rotationDegrees(roll));

            poseStack.translate(def.getModelOffset().x, def.getModelOffset().y, def.getModelOffset().z);

            // ★front (original RenderVehicleBase.renderLightEffect…
            renderLightEffect(entity, def, poseStack, buffer);
            // ★ model (.ngto/.ngtz)
            if (!model.isVoxelModel()) {
                poseStack.scale(def.getModelScale(), def.getModelScale(), def.getModelScale());
            }

            // Legacy behavior.
            com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.Scripted scripted =
                    com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.get(def);
            if (scripted != null) {
                scripted.render(entity, partialTicks, poseStack, buffer,
                    bodyLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, model);
            }

            // ★script vehicle model
            if (scripted == null) {
                MqoModelLoader.GroupPredicate filter =
                        groupName -> shouldRenderGroup(groupName);

                // ★ vehicle JSON door_left / door_right ( …
                java.util.Map<String, java.util.List<PartsStep>> leftChains =
                        partsChains(def.getLeftDoors());
                java.util.Map<String, java.util.List<PartsStep>> rightChains =
                        partsChains(def.getRightDoors());
                var partDrawOrder = com.portofino.realtrainmodunofficial.client.model.LegacyVehiclePartOrder.create(
                        def.getLeftDoors(),def.getRightDoors());
                MqoModelLoader.GroupTransform doorTransform = new MqoModelLoader.GroupTransform() {
                    @Override public int drawOrder(String groupName) { return partDrawOrder.getOrDefault(groupName,0); }
                    @Override public void apply(PoseStack stack, String groupName) {
                        if (leftChains.isEmpty() && rightChains.isEmpty()) {
                            applyDoorTransform(stack, def.getLeftDoors(), groupName, entity.doorMoveL, true);
                            applyDoorTransform(stack, def.getRightDoors(), groupName, entity.doorMoveR, false);
                            return;
                        }
                        applyPartsTransform(stack, leftChains, groupName, entity.doorMoveL);
                        applyPartsTransform(stack, rightChains, groupName, entity.doorMoveR);
                    }
                    @Override public boolean mayModify(String groupName) {
                        if (groupName == null || groupName.isEmpty()) return false;
                        if (leftChains.isEmpty() && rightChains.isEmpty()) {
                            // (name )
                            return false;
                        }
                        return hasPartsTransform(leftChains, groupName)
                                || hasPartsTransform(rightChains, groupName);
                    }
                };
                // entity (renderModel 6 argument ) …
                com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(entity);
                try {
                    // entity pass emissivepath check (front / / inner )
                    boolean interiorLightingActive =
                        !def.getInteriorLights().isEmpty()
                        && bodyLight == net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
                    com.portofino.realtrainmodunofficial.client.render.InteriorLighting.begin(
                        interiorLightingActive ? def.getInteriorLights() : null,
                        interiorLightState == 2, entity.level().getGameTime() * 50L);
                    try {
                        // One complete normal pass, then one complete alpha…
                        final int lightForBody = bodyLight;
                        com.portofino.realtrainmodunofficial.client.render.LocalSpaceBatch.run(
                            poseStack, buffer, (localPose, localBuffer) -> {
                                MqoModelLoader.renderModel(model, localPose, localBuffer,
                                    lightForBody, filter, doorTransform, entity);
                                return true;
                            });
                    } finally {
                        com.portofino.realtrainmodunofficial.client.render.InteriorLighting.end();
                    }
                } finally {
                    com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.setCurrentVehicle(null);
                }
            }

            // ★ direction (JSON rollsigns)
            renderConfiguredRollsigns(
                    entity.getTrainStateData(
                            jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination.id),
                    entity.getRollsignAnimation(),
                    def, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderLightEffect(EntityTrain entity, VehicleDefinition def,
                                          PoseStack poseStack, MultiBufferSource buffer) {
        int mode = entity.getTrainStateData(
            jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light.id);
        if (mode <= 0) {
            return;
        }
        int dir = entity.getTrainDirection();
        boolean frontFree = entity.getConnectedTrain(dir) == null;
        boolean rearFree = entity.getConnectedTrain(1 - dir) == null;
        int ambient = ambientLightValue(
            entity.level(), entity.getX(), entity.getY(), entity.getZ());
        com.portofino.realtrainmodunofficial.client.render.VehicleLightEffect.render(
            def, mode, dir, frontFree, rearFree,
            entity.getX(), entity.getY(), entity.getZ(),
            entity.getYRot(), entity.getXRot(),
            ambient, poseStack, buffer);
    }

    /** (driving ) rendering */
    private void renderRidersFirst(EntityTrain entity, float partialTicks, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var dispatcher = mc.getEntityRenderDispatcher();
        for (net.minecraft.world.entity.Entity rider : entity.getPassengers()) {
            // Comment translated.
            if (rider == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) {
                continue;
            }
            double rx = Mth.lerp(partialTicks, rider.xOld, rider.getX())
                    - Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double ry = Mth.lerp(partialTicks, rider.yOld, rider.getY())
                    - Mth.lerp(partialTicks, entity.yOld, entity.getY());
            double rz = Mth.lerp(partialTicks, rider.zOld, rider.getZ())
                    - Mth.lerp(partialTicks, entity.zOld, entity.getZ());
            float riderYaw = Mth.rotLerp(partialTicks, rider.yRotO, rider.getYRot());
            try {
                dispatcher.render(rider, rx, ry, rz, riderYaw, partialTicks, poseStack, buffer,
                        dispatcher.getPackedLightCoords(rider, partialTicks));
            } catch (Throwable ignored) {
                // rendering failure rendering
            }
        }
    }

    /** group script not yetasynccompile / failure all… */
    private static boolean shouldRenderGroup(String groupName) {
        if (groupName == null || groupName.isBlank()) {
            return true;
        }
        String n = groupName.toLowerCase(java.util.Locale.ROOT);
        // shadowpolygon (translucent rail )
        if (n.contains("影") || n.contains("shadow")) {
            return false;
        }
        if (n.endsWith("_ms") || n.endsWith("_kage") || n.contains("_ms_") || n.contains("_kage_")) {
            return false;
        }
        if (n.endsWith("_guide") || n.endsWith("[obj]") || n.endsWith("_atari") || n.endsWith(" atari")) {
            return false;
        }
        // coupling for angle (body-90 / body-180(mx) / bogie1-90…
        return !isAngleBendVariant(n);
    }

    /** "-NN" NN>=10 angle ((mx) ) */
    private static boolean isAngleBendVariant(String normalized) {
        String s = normalized.endsWith("(mx)") ? normalized.substring(0, normalized.length() - 4) : normalized;
        int dash = s.lastIndexOf('-');
        if (dash <= 0 || dash == s.length() - 1) {
            return false;
        }
        for (int i = dash + 1; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        try {
            return Integer.parseInt(s.substring(dash + 1)) >= 10;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static final float MAX_DOOR_MOVE = 60.0F;

    public record PartsStep(float[] pos, java.util.List<float[]> transforms) {
    }

    private static final java.util.Map<java.util.List<VehicleDefinition.DoorAnimationDefinition>,
            java.util.Map<String, java.util.List<PartsStep>>> PARTS_CHAIN_CACHE =
            java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());

    public static int applyInteriorLighting(net.minecraft.world.level.Level level, double x, double y, double z,
                                            boolean hasInteriorLights, int interiorLightState, int packedLight) {
        if (level == null || !hasInteriorLights || interiorLightState <= 0) {
            return packedLight;
        }
        if (ambientLightValue(level, x, y, z) >= 7) {
            return packedLight;
        }
        return net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
    }

    static int ambientLightValue(net.minecraft.world.level.Level level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y + 0.5D, z);
        int skyBrightness = Mth.clamp(15 - level.getSkyDarken(), 0, 15);
        int sky = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) * skyBrightness / 15;
        int block = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
        return Math.max(sky, block);
    }

    public static java.util.Map<String, java.util.List<PartsStep>> partsChains(
            java.util.List<VehicleDefinition.DoorAnimationDefinition> parts) {
        if (parts == null || parts.isEmpty()) {
            return java.util.Map.of();
        }
        return PARTS_CHAIN_CACHE.computeIfAbsent(parts, key -> {
            java.util.Map<String, java.util.List<PartsStep>> out = new java.util.HashMap<>();
            collectPartsChains(key, java.util.List.of(), out);
            return out;
        });
    }

    private static void collectPartsChains(java.util.List<VehicleDefinition.DoorAnimationDefinition> parts,
                                           java.util.List<PartsStep> parent,
                                           java.util.Map<String, java.util.List<PartsStep>> out) {
        for (VehicleDefinition.DoorAnimationDefinition part : parts) {
            java.util.List<PartsStep> chain = new java.util.ArrayList<>(parent);
            net.minecraft.world.phys.Vec3 p = part.closedPosition();
            chain.add(new PartsStep(new float[]{(float) p.x, (float) p.y, (float) p.z}, part.transforms()));
            java.util.List<PartsStep> frozen = java.util.List.copyOf(chain);
            for (String name : part.objects()) {
                out.put(name, frozen);
                out.putIfAbsent(name.toLowerCase(java.util.Locale.ROOT), frozen);
            }
            if (!part.childParts().isEmpty()) {
                collectPartsChains(part.childParts(), frozen, out);
            }
        }
    }

    public static boolean hasPartsTransform(java.util.Map<String, java.util.List<PartsStep>> chains, String groupName) {
        if (chains.isEmpty() || groupName == null) {
            return false;
        }
        return chains.containsKey(groupName)
                || chains.containsKey(groupName.toLowerCase(java.util.Locale.ROOT));
    }

    public static void applyPartsTransform(PoseStack poseStack,
                                           java.util.Map<String, java.util.List<PartsStep>> chains,
                                           String groupName, float progressTicks) {
        if (chains.isEmpty() || groupName == null) {
            return;
        }
        java.util.List<PartsStep> chain = chains.get(groupName);
        if (chain == null) {
            chain = chains.get(groupName.toLowerCase(java.util.Locale.ROOT));
        }
        if (chain == null) {
            return;
        }
        float move = sigmoid(Mth.clamp(progressTicks / MAX_DOOR_MOVE, 0.0F, 1.0F));
        for (PartsStep step : chain) {
            float[] pos = step.pos();
            poseStack.translate(pos[0], pos[1], pos[2]);
            for (float[] t : step.transforms()) {
                if (t.length == 3) {
                    poseStack.translate(t[0] * move, t[1] * move, t[2] * move);
                } else if (t.length == 4) {
                    float angle = t[0] * move;
                    if (angle != 0.0F && (t[1] != 0.0F || t[2] != 0.0F || t[3] != 0.0F)) {
                        poseStack.mulPose(new org.joml.Quaternionf()
                                .rotationAxis(angle * Mth.DEG_TO_RAD, t[1], t[2], t[3]));
                    }
                }
            }
            poseStack.translate(-pos[0], -pos[1], -pos[2]);
        }
    }

    private static float sigmoid(float x) {
        if (x == 1.0F || x == 0.0F) {
            return x;
        }
        float f0 = (x - 0.5F) * 5.0F;
        float f1 = (float) ((double) f0 / Math.sqrt(1.0D + (double) f0 * (double) f0));
        return (f1 + 1.0F) * 0.5F;
    }

    public static void applyDoorTransform(PoseStack poseStack, java.util.List<VehicleDefinition.DoorAnimationDefinition> doors,
                                          String groupName, float progressTicks, boolean leftSide) {
        if (groupName == null || doors == null || doors.isEmpty()) {
            return;
        }
        applyPartsTransform(poseStack, partsChains(doors), groupName, progressTicks);
    }

    static void renderConfiguredRollsigns(int rawDestinationIndex, float animation, VehicleDefinition def, PoseStack poseStack,
                                          MultiBufferSource buffer, int packedLight) {
        if (def == null) {
            return;
        }
        renderSignPanels(rawDestinationIndex, animation, def.getPackName(), def.getRollsignTexture(),
                def.getRollsignNames(), def.getRollsigns(), poseStack, buffer, packedLight);
    }

    private static void renderSignPanels(int rawIndex, float animation, String packName, String texturePath,
                                         List<String> names, List<VehicleDefinition.RollsignDefinition> panels,
                                         PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (panels == null || panels.isEmpty() || texturePath == null || texturePath.isBlank()) {
            return;
        }
        ResourceLocation texture = MqoModelLoader.resolvePackTexture(packName, texturePath);
        int count = Math.max(1, names == null || names.isEmpty() ? 1 : names.size());
        int discreteIndex = Math.floorMod(rawIndex, count);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        Matrix3f normalMatrix = pose.normal();

        for (VehicleDefinition.RollsignDefinition rollsign : panels) {
            float[] uv = rollsign.uv();
            if (uv == null || uv.length < 4) {
                continue;
            }
            float uMin = uv[0];
            float uMax = uv[1];
            float baseVMin = uv[2];
            float baseVMax = uv[3];
            float f1 = rollsign.doAnimation() ? animation : (float) discreteIndex;
            float segment = (baseVMax - baseVMin) / (float) count;
            float vMin = baseVMin + segment * f1;
            float vMax = baseVMin + segment * (f1 + 1.0F);
            int signLight = rollsign.disableLighting() ? packedLight : 0x00F000F0;

            for (float[][] quad : rollsign.pos()) {
                if (quad == null || quad.length < 4) {
                    continue;
                }
                emitRollsignQuad(mat, normalMatrix, consumer, signLight,
                    toPoint(quad[3]), toPoint(quad[2]), toPoint(quad[1]), toPoint(quad[0]),
                    uMin, vMin, uMin, vMax, uMax, vMax, uMax, vMin);
            }
        }
    }

    private static Vector3f toPoint(float[] point) {
        return new Vector3f(point[0], point[1], point[2]);
    }

    private static void emitRollsignQuad(Matrix4f mat, Matrix3f normalMatrix, VertexConsumer consumer, int packedLight,
                                         Vector3f p0, Vector3f p1, Vector3f p2, Vector3f p3,
                                         float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3) {
        Vector3f edge1 = new Vector3f(p1).sub(p0);
        Vector3f edge2 = new Vector3f(p2).sub(p0);
        Vector3f normal = edge1.cross(edge2);
        if (normal.lengthSquared() <= 1.0E-8F) {
            return;
        }
        normal.normalize();

        Vector3f offset = new Vector3f(normal).mul(0.0015F);
        float nx = normalMatrix.m00() * normal.x + normalMatrix.m10() * normal.y + normalMatrix.m20() * normal.z;
        float ny = normalMatrix.m01() * normal.x + normalMatrix.m11() * normal.y + normalMatrix.m21() * normal.z;
        float nz = normalMatrix.m02() * normal.x + normalMatrix.m12() * normal.y + normalMatrix.m22() * normal.z;

        putRollsignVertex(consumer, mat, p0, offset, u0, v0, packedLight, nx, ny, nz);
        putRollsignVertex(consumer, mat, p1, offset, u1, v1, packedLight, nx, ny, nz);
        putRollsignVertex(consumer, mat, p2, offset, u2, v2, packedLight, nx, ny, nz);
        putRollsignVertex(consumer, mat, p3, offset, u3, v3, packedLight, nx, ny, nz);
    }

    private static void putRollsignVertex(VertexConsumer consumer, Matrix4f mat, Vector3f point, Vector3f offset,
                                          float u, float v, int packedLight, float nx, float ny, float nz) {
        consumer.addVertex(mat, point.x + offset.x, point.y + offset.y, point.z + offset.z)
            .setColor(255, 255, 255, 255)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(nx, ny, nz);
    }
}
