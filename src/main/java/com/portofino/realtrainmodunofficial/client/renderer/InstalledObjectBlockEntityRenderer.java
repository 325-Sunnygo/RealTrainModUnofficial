package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.signboard.SignboardTextRenderer;
import com.portofino.realtrainmodunofficial.client.signboard.SolidTexture;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.signboard.SignboardText;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InstalledObjectBlockEntityRenderer implements BlockEntityRenderer<InstalledObjectBlockEntity> {
    /** SignalLevel.HIGH_SPEED_PROCEED.level — up */
    private static final int MAX_SIGNAL_LEVEL = 6;
    /** fortexture color display (color ) */
    private static final int[] SIGNAL_LIT_COLOR = {255, 255, 255, 255};
    private static final Set<String> GREEN_GROUPS = Set.of("light1", "light2");
    private static final Set<String> YELLOW_GROUPS = Set.of("light3", "light5");
    private static final Set<String> RED_GROUPS = Set.of("light4");
    private static final Set<String> CROSSING_SCRIPT_ONLY_GROUPS = Set.of("light_l", "light_r");
    private static final List<String> CROSSING_LIGHT_LEFT = List.of("light_l", "lightl", "light-left", "lightleft", "lighta", "light_a");
    private static final List<String> CROSSING_LIGHT_RIGHT = List.of("light_r", "lightr", "light-right", "lightright", "lightb", "light_b");
    private static final List<String> CROSSING_LIGHT_LEFT_LEGACY = List.of("light1");
    private static final List<String> CROSSING_LIGHT_RIGHT_LEGACY = List.of("light2");
    private static final List<String> CROSSING_LIGHT_COMMON_LEGACY = List.of("light3");
    /** signal fortexture map ( ID → overrides) */
    private static final Map<String, Map<String, String>> LIGHT_TEXTURE_OVERRIDES = new ConcurrentHashMap<>();

    public InstalledObjectBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(InstalledObjectBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(blockEntity.getDefinitionId());
        // Legacy behavior.
        boolean drewConnectionWire = renderConnectionWires(blockEntity, poseStack, buffer, packedLight, packedOverlay);
        if (definition == null) {
            return;
        }
        // Legacy behavior.
        if (blockEntity.getCategory() == InstalledObjectCategory.FLAG
                && definition.getFlagParams() != null) {
            TextureFlagRenderer.render(blockEntity, definition, partialTick, poseStack, buffer, packedLight);
            return;
        }
        Vec3 cameraPos = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 center = blockEntity.getRenderCenter();
        double cameraDistanceSq = cameraPos.distanceToSqr(center);
        // ( block / world )
        if (!drewConnectionWire
                && blockEntity.getWireStart() != null && blockEntity.getWireEnd() != null
                && blockEntity.getWireStart().equals(blockEntity.getBlockPos())) {
            renderWire(blockEntity, definition, poseStack, buffer, cameraDistanceSq, cameraPos, packedLight, packedOverlay);
        }
        // model catenary (original ModelSetWire)
        if (blockEntity.getCategory() == InstalledObjectCategory.WIRE) {
            return;
        }
        if (definition.getModelFile() != null && !definition.getModelFile().isBlank()) {
            MqoModelLoader.MqoModel model = MqoModelLoader.loadModelFromPack(
                definition.getPackName(),
                definition.getModelFile(),
                definition.getTextureOverrides(),
                definition.getScriptPath(),
                definition.isSmoothing()
            );
            if (model != null) {
                boolean pushed = false;
                try {
                    boolean compatibilityHeavy = shouldUseCompatibilityRendering(definition, model);
                    boolean customCrossingGateRendering = shouldUseCustomCrossingGateRendering(blockEntity, definition);
                    double farThreshold = compatibilityHeavy ? 56.0D : 80.0D;
                    double veryFarThreshold = compatibilityHeavy ? 96.0D : 140.0D;
                    double translucentThreshold = compatibilityHeavy ? 44.0D : 72.0D;
                    boolean far = cameraDistanceSq > farThreshold * farThreshold;
                    boolean veryFar = cameraDistanceSq > veryFarThreshold * veryFarThreshold;
                    poseStack.pushPose();
                    pushed = true;
                    if (blockEntity.getCategory() == InstalledObjectCategory.FLUORESCENT
                            || blockEntity.getCategory() == InstalledObjectCategory.OVERHEAD_LINE_POLE
                            || blockEntity.getCategory() == InstalledObjectCategory.PIPE) {
                        // Legacy behavior.
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        poseStack.translate(definition.getModelOffset().x, definition.getModelOffset().y, definition.getModelOffset().z);
                        poseStack.scale(definition.getModelScale(), definition.getModelScale(), definition.getModelScale());
                    } else if (definition.isRotateByMetadata()) {
                        // Legacy behavior.
                        poseStack.translate(0.5D, 0.0D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        poseStack.translate(0.0D, 0.5D, 0.0D);
                        // ( fix front ) original meta=1 (up …
                        int mountFace = blockEntity.getMountFace() >= 0 ? blockEntity.getMountFace() : 1;
                        applyLightMetadataRotation(poseStack, mountFace);
                        poseStack.translate(0.0D, -0.5D, 0.0D);
                        // Legacy behavior.
                        float lightYaw = blockEntity.getYaw();
                        if (mountFace == 0) {
                            lightYaw = -lightYaw;
                        }
                        poseStack.mulPose(Axis.YP.rotationDegrees(lightYaw));
                        poseStack.translate(definition.getModelOffset().x, definition.getModelOffset().y, definition.getModelOffset().z);
                        poseStack.scale(definition.getModelScale(), definition.getModelScale(), definition.getModelScale());
                    } else if (blockEntity.getMountFace() >= 0 || isConnectorCategory(blockEntity.getCategory())) {
                        // Legacy behavior.
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        applyHonkeMountFaceRotation(poseStack,
                            blockEntity.getMountFace() >= 0 ? blockEntity.getMountFace() : 1);
                        poseStack.translate(definition.getModelOffset().x, definition.getModelOffset().y, definition.getModelOffset().z);
                        poseStack.scale(definition.getModelScale(), definition.getModelScale(), definition.getModelScale());
                    } else if (blockEntity.getCategory() == InstalledObjectCategory.SCAFFOLD
                            || blockEntity.getCategory() == InstalledObjectCategory.STAIR
                            || blockEntity.getCategory() == InstalledObjectCategory.PLANT
                            || blockEntity.getCategory() == InstalledObjectCategory.MECHANISM) {
                        // Legacy behavior.
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        if (blockEntity.getCategory() == InstalledObjectCategory.PLANT) {
                            // Legacy behavior.
                            poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
                        } else if (blockEntity.getCategory() == InstalledObjectCategory.MECHANISM) {
                            // Legacy behavior.
                            poseStack.mulPose(Axis.YP.rotationDegrees(
                                net.minecraft.util.Mth.wrapDegrees(blockEntity.getDir() * 90.0F)));
                        }
                        // ★ / original rotation set ( 0) …
                        poseStack.translate(definition.getModelOffset().x, definition.getModelOffset().y, definition.getModelOffset().z);
                        poseStack.scale(definition.getModelScale(), definition.getModelScale(), definition.getModelScale());
                    } else {
                        poseStack.translate(0.5D, 0.0D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        // savevalue original rotationYaw (up same )
                        poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
                        // (mountPitch) 0
                        if (blockEntity.getMountPitch() != 0.0F) {
                            poseStack.mulPose(Axis.XP.rotationDegrees(blockEntity.getMountPitch()));
                        }
                        if (blockEntity.getMountRoll() != 0.0F) {
                            poseStack.mulPose(Axis.ZP.rotationDegrees(blockEntity.getMountRoll()));
                        }
                        poseStack.translate(definition.getModelOffset().x, definition.getModelOffset().y, definition.getModelOffset().z);
                        poseStack.scale(definition.getModelScale(), definition.getModelScale(), definition.getModelScale());
                    }
                    // crossing/ : original scriptrendering (MachinePartsRenderer + Nashorn…
                    boolean machineScriptCategory = blockEntity.getCategory() == InstalledObjectCategory.CROSSING
                            || blockEntity.getCategory() == InstalledObjectCategory.TICKET_GATE
                            || blockEntity.getCategory() == InstalledObjectCategory.SIGNAL
                            || blockEntity.getCategory() == InstalledObjectCategory.FLUORESCENT
                            || blockEntity.getCategory() == InstalledObjectCategory.OVERHEAD_LINE_POLE
                            || blockEntity.getCategory() == InstalledObjectCategory.PIPE
                            || blockEntity.getCategory() == InstalledObjectCategory.POINT
                            // ★ original RenderMirrorBall.js / RenderRevolv…
                            || blockEntity.getCategory() == InstalledObjectCategory.LIGHT
                            // ★ / (catenary include)
                            || blockEntity.getCategory() == InstalledObjectCategory.SCAFFOLD
                            || blockEntity.getCategory() == InstalledObjectCategory.STAIR
                            || blockEntity.getCategory() == InstalledObjectCategory.PLANT
                            || blockEntity.getCategory() == InstalledObjectCategory.FLAG
                            || blockEntity.getCategory() == InstalledObjectCategory.MECHANISM
                            || isConnectorCategory(blockEntity.getCategory());
                    boolean hasMachineScript = definition.getScriptPath() != null && !definition.getScriptPath().isBlank();
                    // block signal json machineType "Light" for…
                    com.portofino.realtrainmodunofficial.client.render.MachineScriptRenderers.Scripted machineScripted =
                        (hasMachineScript && (machineScriptCategory
                            || blockEntity.getCategory() == InstalledObjectCategory.LIGHT))
                            ? com.portofino.realtrainmodunofficial.client.render.MachineScriptRenderers.get(definition)
                            : null;
                    boolean useMachineScript = machineScripted != null
                            && (machineScriptCategory
                                || (blockEntity.getCategory() == InstalledObjectCategory.LIGHT
                                    && machineScripted.isBlockDetection()));
                    if (useMachineScript
                                && machineScripted.render(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay, model)) {
                            // / emissive (script pass2 diffuse …
                            boolean scriptDrivenSignal = blockEntity.getCategory() == InstalledObjectCategory.SIGNAL
                                    && machineScripted.isBlockDetection();
                            // ★crossing overlay Light texture (MachineScr…
                            if (blockEntity.getCategory() == InstalledObjectCategory.SIGNAL
                                    && !scriptDrivenSignal) {
                                renderActiveLights(blockEntity, definition, poseStack, buffer, packedOverlay);
                            }
                            poseStack.popPose();
                            pushed = false;
                            // Legacy behavior.
                            renderSignalBase(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay);
                            return;
                        }
                    MqoModelLoader.GroupPredicate filter = groupName ->
                        shouldRenderDefinedObjectGroup(groupName, definition)
                            && (!(far || compatibilityHeavy || customCrossingGateRendering)
                                || shouldRenderInstalledObjectGroup(groupName, blockEntity, definition, cameraDistanceSq, compatibilityHeavy));
                    MqoModelLoader.GroupTransform transform = customCrossingGateRendering
                        ? (stack, groupName) -> applyCrossingGateTransform(stack, blockEntity, groupName)
                        : null;
                    // ★ script front script transform …
                    boolean takeScriptPath = !customCrossingGateRendering
                        && definition.getScriptPath() != null && !definition.getScriptPath().isBlank();
                    boolean lightsDrawnInBranch = false;
                    if (takeScriptPath) {
                        com.portofino.realtrainmodunofficial.client.render.InstalledObjectScriptCache.render(
                            blockEntity, model, poseStack, buffer, packedLight, packedOverlay);
                    } else if (blockEntity.getCategory() == InstalledObjectCategory.SIGNAL
                            && definition.isRotateBody()) {
                        // Legacy behavior.
                        if (!definition.getFixtureObjects().isEmpty()) {
                            MqoModelLoader.GroupPredicate fixtureFilter =
                                groupName -> matchesAnyRenderObject(groupName, definition.getFixtureObjects());
                            MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight, packedOverlay,
                                false, fixtureFilter, null, blockEntity);
                        }
                        float bodyRot = net.minecraft.util.Mth.wrapDegrees(
                            blockEntity.getSignalBodyYaw() - blockEntity.getYaw());
                        Vec3 bodyPos = definition.getScriptBodyPos();
                        poseStack.pushPose();
                        poseStack.translate(bodyPos.x, bodyPos.y, bodyPos.z);
                        poseStack.mulPose(Axis.YP.rotationDegrees(bodyRot));
                        poseStack.translate(-bodyPos.x, -bodyPos.y, -bodyPos.z);
                        MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight, packedOverlay,
                            false, filter, transform, blockEntity);
                        if (!veryFar && shouldRenderSupplementalActiveLights(blockEntity, definition, false)) {
                            renderActiveLights(blockEntity, definition, poseStack, buffer, packedOverlay);
                            lightsDrawnInBranch = true;
                        }
                        poseStack.popPose();
                    } else {
                        MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight, packedOverlay, false, filter, transform, blockEntity);
                        if (model.hasTranslucentBatches() && cameraDistanceSq < translucentThreshold * translucentThreshold) {
                            MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight, packedOverlay, true, filter, transform, blockEntity);
                        }
                    }
                    if (!lightsDrawnInBranch && !veryFar && shouldRenderSupplementalActiveLights(blockEntity, definition, customCrossingGateRendering)) {
                        renderActiveLights(blockEntity, definition, poseStack, buffer, packedOverlay);
                    }
                    poseStack.popPose();
                    pushed = false;
                    // Legacy behavior.
                    renderSignalBase(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay);
                } catch (Throwable t) {
                    if (pushed) {
                        try { poseStack.popPose(); } catch (Throwable ignored) {}
                    }
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "Installed object render failed for {}.", definition.getId(), t);
                }
                return;
            }
        }
        if (blockEntity.getCategory() == InstalledObjectCategory.RAILROAD_SIGN) {
            renderRailroadSign(blockEntity, definition, poseStack, buffer, packedLight, packedOverlay);
            return;
        }
        if (blockEntity.getCategory() == InstalledObjectCategory.SIGNBOARD) {
            renderSignboard(blockEntity, definition, poseStack, buffer, packedLight, packedOverlay);
        }
    }




    private static final class CachedSignalBase {
        net.minecraft.nbt.CompoundTag origTag;
        net.minecraft.world.level.Level level;
        InstalledObjectBlockEntity base;
    }
    private static final java.util.Map<InstalledObjectBlockEntity, CachedSignalBase> SIGNAL_BASE_CACHE =
        new java.util.WeakHashMap<>();

    /** RenderSignal.renderBaseTileEntity: signal */
    private void renderSignalBase(InstalledObjectBlockEntity signal, float partialTick, PoseStack poseStack,
                                  MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (signal.getCategory() != InstalledObjectCategory.SIGNAL) {
            return;
        }
        net.minecraft.nbt.CompoundTag orig = signal.getSignalOrigTileNbt();
        net.minecraft.world.level.Level level = signal.getLevel();
        if (orig == null || level == null) {
            return;
        }
        try {
            CachedSignalBase cached = SIGNAL_BASE_CACHE.get(signal);
            InstalledObjectBlockEntity base;
            if (cached != null && cached.level == level && cached.origTag == orig && cached.base != null) {
                base = cached.base;
            } else {
                base = com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get()
                        .create(signal.getBlockPos(), signal.getBlockState());
                if (base == null) {
                    return;
                }
                base.setLevel(level);
                base.loadWithComponents(orig, level.registryAccess());
                if (cached == null) {
                    cached = new CachedSignalBase();
                    SIGNAL_BASE_CACHE.put(signal, cached);
                }
                cached.origTag = orig;
                cached.level = level;
                cached.base = base;
            }
            // ( block) / signal ( )
            if (base.getDefinition() != null && base.getCategory() != InstalledObjectCategory.SIGNAL) {
                render(base, partialTick, poseStack, buffer, packedLight, packedOverlay);
            }
        } catch (Throwable t) {
            // then
        }
    }

    private void renderWire(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                            PoseStack poseStack, MultiBufferSource buffer,
                            double cameraDistanceSq, Vec3 cameraPos, int packedLight, int packedOverlay) {
        renderWireBetween(blockEntity, definition, blockEntity.getWireStart(), blockEntity.getWireEnd(),
            poseStack, buffer, cameraDistanceSq, cameraPos, packedLight, packedOverlay);
    }

    private void renderWireBetween(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                            BlockPos startPos, BlockPos endPos, PoseStack poseStack, MultiBufferSource buffer,
                            double cameraDistanceSq, Vec3 cameraPos, int packedLight, int packedOverlay) {
        BlockPos start = startPos;
        BlockPos end = endPos;
        if (start == null || end == null) {
            return;
        }
        // BlockEntityRenderer poseStack block (atLowe…
        Vec3 origin = Vec3.atLowerCornerOf(blockEntity.getBlockPos());
        Vec3 fromWorld = resolveWireAttachPoint(blockEntity.getLevel(), start);
        Vec3 toWorld = resolveWireAttachPoint(blockEntity.getLevel(), end);
        if (fromWorld == null || toWorld == null) {
            return;
        }
        Vec3 from = fromWorld.subtract(origin);
        Vec3 to = toWorld.subtract(origin);

        MqoModelLoader.MqoModel model = hasRenderableWireModel(definition)
            ? MqoModelLoader.loadModelFromPack(definition.getPackName(), definition.getModelFile(),
                definition.getTextureOverrides(), definition.getScriptPath(), definition.isSmoothing())
            : null;

        // ★original RenderElectricalWiring.renderWire same
        com.portofino.realtrainmodunofficial.client.render.WireScriptRenderers.Scripted wire =
            com.portofino.realtrainmodunofficial.client.render.WireScriptRenderers.get(definition);
        if (wire != null) {
            wire.render(blockEntity, from, to, 1.0F, poseStack, buffer, packedLight, packedOverlay, model);
        }
    }









    /** RenderElectricalWiring.renderAllWire */
    private boolean renderConnectionWires(InstalledObjectBlockEntity blockEntity, PoseStack poseStack,
                                          MultiBufferSource buffer, int packedLight, int packedOverlay) {
        java.util.List<jp.ngt.rtm.electric.Connection> connections = blockEntity.getConnectionList();
        if (connections.isEmpty()) {
            return false;
        }
        Vec3 cameraPos = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double cameraDistanceSq = cameraPos.distanceToSqr(blockEntity.getRenderCenter());
        boolean drew = false;
        for (int i = 0; i < connections.size(); i++) {
            jp.ngt.rtm.electric.Connection connection = connections.get(i);
            if (!connection.isRoot || !connection.type.isVisible) {
                continue;
            }
            InstalledObjectDefinition wireDef = resolveWireDefinition(connection.wireName);
            if (wireDef == null) {
                continue;
            }
            // ★original RenderElectricalWiring.getConnectedTarget T…
            if (connection.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER) {
                renderWireToPlayer(blockEntity, wireDef, poseStack, buffer, packedLight, packedOverlay);
                drew = true;
                continue;
            }
            renderWireBetween(blockEntity, wireDef, blockEntity.getBlockPos(),
                new BlockPos(connection.x, connection.y, connection.z),
                poseStack, buffer, cameraDistanceSq, cameraPos, packedLight, packedOverlay);
            drew = true;
        }
        return drew;
    }

    private void renderWireToPlayer(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Vec3 toWorld = localPlayerHandPos();
        Vec3 fromWorld = resolveWireAttachPoint(blockEntity.getLevel(), blockEntity.getBlockPos());
        if (toWorld == null || fromWorld == null) {
            return;
        }
        Vec3 origin = Vec3.atLowerCornerOf(blockEntity.getBlockPos());
        Vec3 from = fromWorld.subtract(origin);
        Vec3 to = toWorld.subtract(origin);
        MqoModelLoader.MqoModel model = hasRenderableWireModel(definition)
            ? MqoModelLoader.loadModelFromPack(definition.getPackName(), definition.getModelFile(),
                definition.getTextureOverrides(), definition.getScriptPath(), definition.isSmoothing())
            : null;
        com.portofino.realtrainmodunofficial.client.render.WireScriptRenderers.Scripted wire =
            com.portofino.realtrainmodunofficial.client.render.WireScriptRenderers.get(definition);
        if (wire != null) {
            wire.render(blockEntity, from, to, 1.0F, poseStack, buffer, packedLight, packedOverlay, model);
        }
    }

    /** RenderElectricalWiring.getConnectedTarget TO */
    public static Vec3 localPlayerHandPos() {
        net.minecraft.client.player.LocalPlayer p =
            net.minecraft.client.Minecraft.getInstance().player;
        if (p == null) {
            return null;
        }
        float partialTick = 1.0F;
        float f9 = p.getAttackAnim(partialTick);
        float f10 = net.minecraft.util.Mth.sin(net.minecraft.util.Mth.sqrt(f9) * (float) Math.PI);
        jp.ngt.ngtlib.math.Vec3 v = new jp.ngt.ngtlib.math.Vec3(-0.46D, -0.2D, 0.65D);
        v = v.rotateAroundX(-net.minecraft.util.Mth.lerp(partialTick, p.xRotO, p.getXRot()));
        v = v.rotateAroundY(-net.minecraft.util.Mth.lerp(partialTick, p.yRotO, p.getYRot()));
        v = v.rotateAroundY(f10 * 0.5F);
        v = v.rotateAroundX(-f10 * 0.7F);
        double x0 = net.minecraft.util.Mth.lerp(partialTick, p.xOld, p.getX()) + v.getX();
        double y0 = net.minecraft.util.Mth.lerp(partialTick, p.yOld, p.getY()) + v.getY();
        double z0 = net.minecraft.util.Mth.lerp(partialTick, p.zOld, p.getZ()) + v.getZ();
        if (!net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            float f11 = (float) Math.toRadians(net.minecraft.util.Mth.lerp(partialTick, p.yBodyRotO, p.yBodyRot));
            double d7 = net.minecraft.util.Mth.sin(f11);
            double d9 = net.minecraft.util.Mth.cos(f11);
            float eye = 1.62F;
            x0 = net.minecraft.util.Mth.lerp(partialTick, p.xOld, p.getX()) - d9 * 0.35D - d7 * 0.85D;
            y0 = net.minecraft.util.Mth.lerp(partialTick, p.yOld, p.getY()) + eye - 0.45D;
            z0 = net.minecraft.util.Mth.lerp(partialTick, p.zOld, p.getZ()) - d7 * 0.35D + d9 * 0.85D;
        }
        return new Vec3(x0, y0, z0);
    }

    /** connection model → ID → */
    public static InstalledObjectDefinition resolveWireDefinition(String wireName) {
        if (wireName == null || wireName.isEmpty()) {
            return null;
        }
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(wireName);
        if (def == null) {
            def = InstalledObjectRegistry.getByBareName(
                wireName.substring(wireName.lastIndexOf(':') + 1), InstalledObjectCategory.WIRE);
        }
        return def;
    }

    /** TileEntityConnectorBase ( output catenary ) */
    private static boolean isConnectorCategory(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.INSULATOR
            || category == InstalledObjectCategory.CONNECTOR_INPUT
            || category == InstalledObjectCategory.CONNECTOR_OUTPUT;
    }

    public static boolean hasRenderableWireModel(InstalledObjectDefinition definition) {
        if (definition == null) {
            return false;
        }
        String modelFile = definition.getModelFile();
        if (modelFile == null || modelFile.isBlank()) {
            return false;
        }
        String normalized = modelFile.toLowerCase(java.util.Locale.ROOT).replace('\\', '/');
        return !normalized.endsWith("model_none.mqo");
    }

    /** connection coordinates null */
    public static Vec3 resolveWireAttachPoint(Level level, BlockPos pos) {
        if (level != null) {
            jp.ngt.rtm.entity.EntityElectricalWiring entityEndpoint =
                    jp.ngt.rtm.entity.EntityElectricalWiring.find(level, pos);
            if (entityEndpoint != null) {
                return new Vec3(entityEndpoint.getPreciseRenderPosX(),
                        entityEndpoint.getPreciseRenderPosY(), entityEndpoint.getPreciseRenderPosZ());
            }
        }
        if (level != null && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity endpoint) {
            InstalledObjectDefinition endpointDef = InstalledObjectRegistry.getById(endpoint.getDefinitionId());
            if (endpointDef != null) {
                // ★ (original TileEntityConnectorBase.wirePos)
                jp.ngt.ngtlib.math.Vec3 tileWirePos = endpoint.getWirePos();
                Vec3 wp = tileWirePos != null
                    ? new Vec3(tileWirePos.getX(), tileWirePos.getY(), tileWirePos.getZ())
                    : endpointDef.getWireAttachPos();

                // ★ ( catenary )
                if (endpoint.getMountFace() >= 0 || endpoint.getMountPitch() == 0.0F) {
                    int face = endpoint.getMountFace() >= 0 ? endpoint.getMountFace() : 1;
                    jp.ngt.ngtlib.math.Vec3 rotated = rotateWirePosByMountFace(
                        new jp.ngt.ngtlib.math.Vec3(wp.x, wp.y, wp.z), face);
                    return Vec3.atLowerCornerOf(pos)
                        .add(0.5D, 0.5D, 0.5D)
                        .add(endpoint.getRenderOffset())
                        .add(rotated.getX(), rotated.getY(), rotated.getZ());
                }

                // (train etc.) model center + (180-yaw) …
                Vec3 tilted = rotateX(new Vec3(wp.x, wp.y, wp.z), endpoint.getMountPitch());
                Vec3 rotated = rotateY(tilted, 180.0D - endpoint.getYaw());
                return Vec3.atLowerCornerOf(pos)
                    .add(0.5D, 0.0D, 0.5D)
                    .add(endpoint.getRenderOffset())
                    .add(rotated);
            }
        }
        // convert etc. block ( )
        if (level != null && level.getBlockEntity(pos) != null) {
            return Vec3.atCenterOf(pos);
        }
        // ( ) — original getConnectedTarget …
        return null;
    }

    /** TileEntityConnectorBase.updateWirePos */
    private static jp.ngt.ngtlib.math.Vec3 rotateWirePosByMountFace(jp.ngt.ngtlib.math.Vec3 vec, int face) {
        switch (face) {
            case 0:
                return vec.rotateAroundZ(180.0F);
            case 2:
                return vec.rotateAroundX(-90.0F).rotateAroundY(180.0F);
            case 3:
                return vec.rotateAroundX(-90.0F);
            case 4:
                return vec.rotateAroundX(-90.0F).rotateAroundY(-90.0F);
            case 5:
                return vec.rotateAroundX(-90.0F).rotateAroundY(90.0F);
            case 1:
            default:
                return vec;
        }
    }

    private static Vec3 rotateY(Vec3 vec, double degrees) {
        if (vec == null || vec.equals(Vec3.ZERO)) {
            return Vec3.ZERO;
        }
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(vec.x * cos + vec.z * sin, vec.y, vec.z * cos - vec.x * sin);
    }

    // Axis.XP.rotationDegrees same +X right rotation(rendering connection …
    private static Vec3 rotateX(Vec3 vec, double degrees) {
        if (degrees == 0.0D || vec == null || vec.equals(Vec3.ZERO)) {
            return vec == null ? Vec3.ZERO : vec;
        }
        double radians = Math.toRadians(degrees);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3(vec.x, vec.y * cos - vec.z * sin, vec.y * sin + vec.z * cos);
    }







    private static boolean shouldRenderInstalledObjectGroup(String groupName, InstalledObjectBlockEntity blockEntity,
                                                            InstalledObjectDefinition definition, double cameraDistanceSq,
                                                            boolean compatibilityHeavy) {
        if (groupName == null || groupName.isBlank()) {
            return true;
        }
        String normalized = groupName.toLowerCase(java.util.Locale.ROOT);
        if (usesBuiltinCrossingGateLayout(definition) && CROSSING_SCRIPT_ONLY_GROUPS.contains(normalized)) {
            return false;
        }
        if (cameraDistanceSq > 140.0D * 140.0D) {
            if (normalized.contains("detail")
                || normalized.contains("under")
                || normalized.contains("inside")
                || normalized.contains("step")
                || normalized.contains("ladder")
                || normalized.contains("handle")
                || normalized.contains("lever")) {
                return false;
            }
        }
        if (cameraDistanceSq > 80.0D * 80.0D) {
            if (normalized.contains("glass")
                || normalized.contains("alpha")
                || normalized.contains("screen")
                || normalized.contains("panel")) {
                return false;
            }
        }
        if (compatibilityHeavy) {
            if (normalized.contains("glass")
                || normalized.contains("alpha")
                || normalized.contains("window")
                || normalized.contains("screen")
                || normalized.contains("display")) {
                return false;
            }
            if (cameraDistanceSq > 56.0D * 56.0D && (normalized.contains("detail")
                || normalized.contains("cover")
                || normalized.contains("frame")
                || normalized.contains("inside")
                || normalized.contains("back"))) {
                return false;
            }
        }
        return true;
    }

    private static boolean shouldUseCustomCrossingGateRendering(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition) {
        return blockEntity != null
            && definition != null
            && blockEntity.getCategory() == InstalledObjectCategory.CROSSING
            && definition.getScriptPath() != null
            && usesBuiltinCrossingGateLayout(definition);
    }

    private static void applyCrossingGateTransform(PoseStack poseStack, InstalledObjectBlockEntity blockEntity, String groupName) {
        if (blockEntity == null || groupName == null) {
            return;
        }
        String normalized = groupName.toLowerCase(java.util.Locale.ROOT);
        if (!normalized.equals("bar0") && !normalized.equals("bar1")
            && !normalized.equals("bar") && !normalized.equals("bar2")) {
            return;
        }
        CrossingTransform transform = resolveCrossingTransform(blockEntity, normalized);
        if (transform == null) {
            return;
        }
        float move = (float) ((blockEntity.getBarMoveCount() / 90.0F) * transform.degrees());
        poseStack.translate(transform.pivotX(), transform.pivotY(), transform.pivotZ());
        poseStack.mulPose(Axis.ZP.rotationDegrees(move));
        poseStack.translate(-transform.pivotX(), -transform.pivotY(), -transform.pivotZ());
    }

    /** (TICKET_GATE) (doorL/doorR) */



    private static CrossingTransform resolveCrossingTransform(InstalledObjectBlockEntity blockEntity, String groupName) {
        String scriptPath = getCrossingScriptPath(InstalledObjectRegistry.getById(blockEntity.getDefinitionId()));
        boolean turnRight = blockEntity.getModelName().endsWith("R");
        if (scriptPath.contains("hi03rendercrossinggate")) {
            double degrees = turnRight ? 85.0D : -85.0D;
            if ("bar2".equals(groupName)) {
                return new CrossingTransform(-0.5303D, 6.0287D, 0.0D, -degrees);
            }
            return new CrossingTransform(0.0D, 0.9056D, 0.0D, degrees);
        }
        if (scriptPath.contains("masacrossinggate")) {
            double degrees = turnRight ? 90.0D : -90.0D;
            return new CrossingTransform(0.02D, 0.92D, 0.0D, degrees);
        }
        if ("bar0".equals(groupName) || "bar1".equals(groupName)) {
            double degrees = turnRight ? 90.0D : -90.0D;
            return new CrossingTransform(0.0D, 0.5337D, -0.24D, degrees);
        }
        return null;
    }

    private static boolean isSupportedCustomCrossingScript(String scriptPath) {
        String normalized = scriptPath == null ? "" : scriptPath.toLowerCase(java.util.Locale.ROOT);
        return normalized.contains("rendercrossinggate")
            || normalized.contains("crossinggate");
    }

    private static boolean usesBuiltinCrossingGateLayout(InstalledObjectDefinition definition) {
        String scriptPath = getCrossingScriptPath(definition);
        return scriptPath.contains("rendercrossinggate01");
    }

    private static String getCrossingScriptPath(InstalledObjectDefinition definition) {
        return definition == null || definition.getScriptPath() == null
            ? ""
            : definition.getScriptPath().toLowerCase(java.util.Locale.ROOT);
    }

    /** GuiChangeOffset (scale → roll → pitch → y */
    private static void applyAdjustments(PoseStack poseStack, InstalledObjectBlockEntity be) {
        float scale = be.getAdjustScale();
        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
        if (be.getAdjustRoll() != 0.0F) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(be.getAdjustRoll()));
        }
        if (be.getAdjustPitch() != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(be.getAdjustPitch()));
        }
        if (be.getAdjustYaw() != 0.0F) {
            poseStack.mulPose(Axis.YP.rotationDegrees(be.getAdjustYaw()));
        }
    }

    /** RenderElectricalWiring meta ( 0-5) rotation */
    /** RenderMachine rotateByMetadata rotation (meta = */
    private static void applyLightMetadataRotation(PoseStack poseStack, int face) {
        switch (face) {
            case 0 -> poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            case 2 -> poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case 3 -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case 4 -> poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            case 5 -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            case 1 -> {
            }
            default -> {
            }
        }
    }

    private static void applyHonkeMountFaceRotation(PoseStack poseStack, int face) {
        switch (face) {
            case 0 -> poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            case 1 -> {
            }
            case 2 -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            case 3 -> poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            case 4 -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            case 5 -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            default -> {
            }
        }
    }

    private static boolean shouldUseCompatibilityRendering(InstalledObjectDefinition definition, MqoModelLoader.MqoModel model) {
        if (definition == null || model == null) {
            return false;
        }
        boolean hasScript = definition.getScriptPath() != null && !definition.getScriptPath().isBlank();
        return model.getTotalVertexCount() >= 12_000
            || model.getBatchCount() >= 96
            || model.getTranslucentBatchCount() >= 16
            || (hasScript && model.getBatchCount() >= 64);
    }

    private static boolean shouldRenderDefinedObjectGroup(String groupName, InstalledObjectDefinition definition) {
        if (definition == null || definition.getRenderObjects().isEmpty()) {
            return true;
        }
        return matchesAnyRenderObject(groupName, definition.getRenderObjects());
    }

    private static boolean matchesAnyRenderObject(String groupName, java.util.List<String> expected) {
        if (expected == null || expected.isEmpty()) {
            return false;
        }
        for (String name : expected) {
            if (groupMatches(groupName, name)) {
                return true;
            }
        }
        return false;
    }

    /** RenderSignBoard */
    /** RenderRailroadSign */
    private void renderRailroadSign(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        String signTexture = definition.getSignTexture();
        ResourceLocation texture = signTexture == null || signTexture.isBlank()
            ? null
            : MqoModelLoader.resolvePackTexture(definition.getPackName(), signTexture);

        // Legacy behavior.
        boolean hanging = blockEntity.getLevel() != null
            && !blockEntity.getLevel().isEmptyBlock(blockEntity.getBlockPos().above());
        // Legacy behavior.
        float plateY = hanging ? -0.25F : 1.25F;
        final float w = 0.25F;      // 板の半径 (本家 w)
        final float d = 0.0675F;    // 板の Z 方向オフセット (本家 d)

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        Vec3 renderOffset = blockEntity.getRenderOffset();
        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
        applyAdjustments(poseStack, blockEntity);

        // ---- ----
        poseStack.pushPose();
        poseStack.translate(0.0F, plateY, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
        PoseStack.Pose pose = poseStack.last();
        // ★ VertexConsumer front
        if (texture != null) {
            VertexConsumer plate = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
            // : texture
            signVertex(plate, pose, w, -w, d, 1.0F, 1.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, w, w, d, 1.0F, 0.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, -w, w, d, 0.0F, 0.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, -w, -w, d, 0.0F, 1.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);

            // : original sametexture color 0 ( ) transparent
            final float backD = d - 0.002F;
            signVertex(plate, pose, -w, -w, backD, 0.0F, 1.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, -w, w, backD, 0.0F, 0.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, w, w, backD, 1.0F, 0.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, w, -w, backD, 1.0F, 1.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
        }
        poseStack.popPose();

        // ---- ---- original: down 0.5 down ( from …
        if (hanging) {
            poseStack.translate(0.0F, -0.5F, 0.0F);
        }
        // Legacy behavior.
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(SolidTexture.white()));
        renderPole(solid, poseStack.last(), 0.0625F, 1.5F, 0x404040, packedLight, packedOverlay);
        poseStack.popPose();
    }

    /** NGTRenderer.renderPole 16 */
    private static void renderPole(VertexConsumer consumer, PoseStack.Pose pose,
                                   float radius, float length, int color,
                                   int packedLight, int packedOverlay) {
        final int sides = 16;
        for (int i = 0; i < sides; i++) {
            double a0 = (Math.PI * 2.0D / sides) * i;
            double a1 = (Math.PI * 2.0D / sides) * (i + 1);
            float x0 = (float) (Math.cos(a0) * radius);
            float z0 = (float) (Math.sin(a0) * radius);
            float x1 = (float) (Math.cos(a1) * radius);
            float z1 = (float) (Math.sin(a1) * radius);
            // normal centerdirection (outer )
            float nx = (float) Math.cos((a0 + a1) * 0.5D);
            float nz = (float) Math.sin((a0 + a1) * 0.5D);
            signVertex(consumer, pose, x0, 0.0F, z0, 0.0F, 1.0F, packedLight, packedOverlay, color, nx, 0.0F, nz);
            signVertex(consumer, pose, x0, length, z0, 0.0F, 0.0F, packedLight, packedOverlay, color, nx, 0.0F, nz);
            signVertex(consumer, pose, x1, length, z1, 1.0F, 0.0F, packedLight, packedOverlay, color, nx, 0.0F, nz);
            signVertex(consumer, pose, x1, 0.0F, z1, 1.0F, 1.0F, packedLight, packedOverlay, color, nx, 0.0F, nz);
        }
    }

    private void renderSignboard(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        String signTexture = definition.getSignTexture();
        ResourceLocation texture = signTexture == null || signTexture.isBlank()
            ? null
            : MqoModelLoader.resolvePackTexture(definition.getPackName(), signTexture);
        if (texture == null) {
            renderSignboardOutline(definition, poseStack, buffer);
            return;
        }

        float halfWidth = definition.getWidth() * 0.5F;
        float halfHeight = definition.getHeight() * 0.5F;
        float halfDepth = Math.max(0.01F, definition.getDepth() * 0.5F);
        int frame = Math.max(1, definition.getSignFrame());
        int cycle = Math.max(1, definition.getAnimationCycle());
        int backTex = definition.getBackTexture();
        int dir = blockEntity.getSignDirection();
        int mountFace = blockEntity.getMountFace();

        // Legacy behavior.
        float minV = 0.0F;
        float maxV = 1.0F;
        if (frame > 1) {
            int f = (blockEntity.getSignCounter() / cycle) % frame;
            minV = (float) f / frame;
            maxV = (float) (f + 1) / frame;
        }

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        Vec3 renderOffset = blockEntity.getRenderOffset();
        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
        applyAdjustments(poseStack, blockEntity);
        poseStack.mulPose(Axis.YP.rotationDegrees(dir * -90.0F));
        applySignboardMountOffset(poseStack, mountFace, dir, halfWidth, halfHeight, halfDepth);

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        // Legacy behavior.
        float frontMaxU = backTex == 1 ? 0.5F : 1.0F;
        float backMinU = backTex == 1 ? 0.5F : 0.0F;

        // (+Z )
        signVertex(consumer, pose, halfWidth, -halfHeight, halfDepth, frontMaxU, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, halfWidth, halfHeight, halfDepth, frontMaxU, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, -halfWidth, halfHeight, halfDepth, 0.0F, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, -halfWidth, -halfHeight, halfDepth, 0.0F, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);

        // (-Z ) backTexture==2 color rear
        if (backTex != 2) {
            signVertex(consumer, pose, -halfWidth, -halfHeight, -halfDepth, 1.0F, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, -halfWidth, halfHeight, -halfDepth, 1.0F, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, halfWidth, halfHeight, -halfDepth, backMinU, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, halfWidth, -halfHeight, -halfDepth, backMinU, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
        }

        // color ( 4 + backTexture==2 )
        int color = definition.getColor();
        VertexConsumer solid = buffer.getBuffer(RenderType.entityCutoutNoCull(SolidTexture.white()));
        if (backTex == 2) {
            signVertex(solid, pose, -halfWidth, -halfHeight, -halfDepth, 0.0F, 1.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, -halfWidth, halfHeight, -halfDepth, 0.0F, 0.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, halfWidth, halfHeight, -halfDepth, 1.0F, 0.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, halfWidth, -halfHeight, -halfDepth, 1.0F, 1.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
        }
        // Legacy behavior.
        int edgeColor = Math.max(0, color - 0x101010);
        // up
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 0.0F, 1.0F, 0.0F,
            halfWidth, halfHeight, halfDepth, halfWidth, halfHeight, -halfDepth,
            -halfWidth, halfHeight, -halfDepth, -halfWidth, halfHeight, halfDepth);
        // down
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 0.0F, -1.0F, 0.0F,
            -halfWidth, -halfHeight, halfDepth, -halfWidth, -halfHeight, -halfDepth,
            halfWidth, -halfHeight, -halfDepth, halfWidth, -halfHeight, halfDepth);
        // right (+X)
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 1.0F, 0.0F, 0.0F,
            halfWidth, -halfHeight, -halfDepth, halfWidth, halfHeight, -halfDepth,
            halfWidth, halfHeight, halfDepth, halfWidth, -halfHeight, halfDepth);
        // left (-X)
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, -1.0F, 0.0F, 0.0F,
            -halfWidth, -halfHeight, halfDepth, -halfWidth, halfHeight, halfDepth,
            -halfWidth, halfHeight, -halfDepth, -halfWidth, -halfHeight, -halfDepth);

        renderSignboardTexts(blockEntity, definition, poseStack, buffer,
            halfWidth, halfHeight, halfDepth, backTex, packedLight, packedOverlay);

        poseStack.popPose();
    }

    /** RenderSignBoard meta/dir : */
    private static void applySignboardMountOffset(PoseStack poseStack, int meta, int dir,
                                                  float halfWidth, float halfHeight, float halfDepth) {
        if (meta < 0) {
            // ( )
            return;
        }
        if (meta == 0) {
            // from
            poseStack.translate(0.0F, 0.5F - halfHeight, 0.0F);
        } else if (meta == 1) {
            // from
            poseStack.translate(0.0F, halfHeight - 0.5F, 0.0F);
        } else if ((dir == 1 && meta == 4) || (dir == 3 && meta == 5)
            || (dir == 0 && meta == 3) || (dir == 2 && meta == 2)) {
            poseStack.translate(0.0F, 0.0F, halfDepth - 0.5F);
        } else if ((dir == 1 && meta == 3) || (dir == 3 && meta == 2)
            || (dir == 0 && meta == 5) || (dir == 2 && meta == 4)) {
            poseStack.translate(halfWidth - 0.5F, 0.0F, 0.0F);
        } else {
            poseStack.translate(0.5F - halfWidth, 0.0F, 0.0F);
        }
    }

    /** backTexture due to */
    private static void renderSignboardTexts(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                             PoseStack poseStack, MultiBufferSource buffer,
                                             float halfWidth, float halfHeight, float halfDepth,
                                             int backTex, int packedLight, int packedOverlay) {
        List<SignboardText> texts = blockEntity.getSignTexts();
        if (texts.isEmpty()) {
            return;
        }
        String ttSetting = blockEntity.getSignTtSetting();
        // front Z avoid (original +0.01)
        float z = halfDepth + 0.01F;
        // backTexture==1 texture left = right =
        float backThreshold = definition.getWidth();

        for (SignboardText text : texts) {
            SignboardTextRenderer.Frame frame = SignboardTextRenderer.frameFor(text, ttSetting);
            if (!frame.shouldDraw()) {
                continue;
            }
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(frame.image().getTexture()));
            float w = frame.width();
            float h = text.size;

            boolean onFront = backTex != 1 || text.posU < backThreshold;
            if (onFront) {
                // posU left from posV up from
                frame.image().render(poseStack.last(), consumer,
                    text.posU - halfWidth, halfHeight - text.posV, z, w, h,
                    frame.minU(), 0.0F, frame.maxU(), 1.0F, packedLight, packedOverlay);
            }

            boolean onBack = backTex == 0 || (backTex == 1 && text.posU >= backThreshold);
            if (onBack) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                float x = text.posU - halfWidth;
                if (backTex == 1) {
                    x -= definition.getWidth();
                }
                frame.image().render(poseStack.last(), consumer,
                    x, halfHeight - text.posV, z, w, h,
                    frame.minU(), 0.0F, frame.maxU(), 1.0F, packedLight, packedOverlay);
                poseStack.popPose();
            }
        }
    }

    private void renderSignboardOutline(InstalledObjectDefinition definition, PoseStack poseStack, MultiBufferSource buffer) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        double halfWidth = definition.getWidth() * 0.5D;
        double height = definition.getHeight();
        double halfDepth = Math.max(0.02D, definition.getDepth() * 0.5D);
        LevelRenderer.renderLineBox(
            poseStack,
            consumer,
            0.5D - halfWidth, 0.0D, 0.5D - halfDepth,
            0.5D + halfWidth, height, 0.5D + halfDepth,
            1.0F, 0.95F, 0.6F, 0.9F
        );
    }

    private static void signQuad(VertexConsumer consumer, PoseStack.Pose pose, int packedLight, int packedOverlay, int color,
                                 float nx, float ny, float nz,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float x3, float y3, float z3, float x4, float y4, float z4) {
        signVertex(consumer, pose, x1, y1, z1, 0.0F, 1.0F, packedLight, packedOverlay, color, nx, ny, nz);
        signVertex(consumer, pose, x2, y2, z2, 1.0F, 1.0F, packedLight, packedOverlay, color, nx, ny, nz);
        signVertex(consumer, pose, x3, y3, z3, 1.0F, 0.0F, packedLight, packedOverlay, color, nx, ny, nz);
        signVertex(consumer, pose, x4, y4, z4, 0.0F, 0.0F, packedLight, packedOverlay, color, nx, ny, nz);
    }

    private static void signVertex(VertexConsumer consumer, PoseStack.Pose pose,
                                   float x, float y, float z, float u, float v,
                                   int packedLight, int packedOverlay, int color,
                                   float nx, float ny, float nz) {
        consumer.addVertex(pose.pose(), x, y, z)
            .setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, 255)
            .setUv(u, v)
            .setOverlay(packedOverlay)
            .setLight(packedLight)
            .setNormal(pose, nx, ny, nz);
    }

    private void renderActiveLights(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedOverlay) {
        List<String> groups = resolveActiveLightGroups(blockEntity, definition);
        if (groups.isEmpty()) {
            return;
        }
        // Legacy behavior.
        String lightTexture = definition.getEmissiveTexture();
        boolean useLightTexture = blockEntity.isSignal() && lightTexture != null && !lightTexture.isBlank();
        // texture map every frame (modelcache key …
        MqoModelLoader.MqoModel emissiveModel = MqoModelLoader.loadModelFromPack(
            definition.getPackName(),
            definition.getModelFile(),
            useLightTexture
                ? LIGHT_TEXTURE_OVERRIDES.computeIfAbsent(definition.getId(), id -> Map.of("default", lightTexture))
                : definition.getTextureOverrides(),
            "",
            definition.isSmoothing()
        );
        if (emissiveModel == null) {
            return;
        }
        // RTM signal scripts treat the active lamp groups as lit in a single pass when they share a color.
        if (groups.size() == 1) {
            String single = groups.get(0);
            int[] color = useLightTexture ? SIGNAL_LIT_COLOR : signalColorForGroup(single);
            MqoModelLoader.renderModelColorOverlay(
                emissiveModel, poseStack, buffer, packedOverlay,
                candidate -> groupMatches(candidate, single),
                color[0], color[1], color[2], color[3]
            );
            return;
        }
        int[] firstColor = useLightTexture ? SIGNAL_LIT_COLOR : signalColorForGroup(groups.get(0));
        boolean uniformColor = useLightTexture;
        if (!uniformColor) {
            uniformColor = true;
            for (int i = 1; i < groups.size(); i++) {
                int[] c = signalColorForGroup(groups.get(i));
                if (c[0] != firstColor[0] || c[1] != firstColor[1] || c[2] != firstColor[2] || c[3] != firstColor[3]) {
                    uniformColor = false;
                    break;
                }
            }
        }
        if (uniformColor) {
            MqoModelLoader.renderModelColorOverlay(
                emissiveModel, poseStack, buffer, packedOverlay,
                candidate -> {
                    for (int i = 0; i < groups.size(); i++) {
                        if (groupMatches(candidate, groups.get(i))) {
                            return true;
                        }
                    }
                    return false;
                },
                firstColor[0], firstColor[1], firstColor[2], firstColor[3]
            );
            return;
        }
        for (String group : groups) {
            int[] color = signalColorForGroup(group);
            MqoModelLoader.renderModelColorOverlay(
                emissiveModel,
                poseStack,
                buffer,
                packedOverlay,
                candidate -> groupMatches(candidate, group),
                color[0], color[1], color[2], color[3]
            );
        }
    }

    private static boolean shouldRenderSupplementalActiveLights(InstalledObjectBlockEntity blockEntity,
                                                                InstalledObjectDefinition definition,
                                                                boolean customCrossingGateRendering) {
        if (blockEntity == null || definition == null) {
            return false;
        }
        if (customCrossingGateRendering) {
            return true;
        }
        // crossing script rendering emissive
        return true;
    }

    private static List<String> resolveActiveLightGroups(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition) {
        if (blockEntity == null || definition == null) {
            return List.of();
        }
        if (blockEntity.isSignal()) {
            int signal = blockEntity.getLegacySignalState();
            // ★ group original group (signal Sign…
            List<String> groups = selectSignalLightGroups(definition.getSignalLightGroups(), signal);
            return groups == null ? List.of() : groups;
        }
        if (blockEntity.getCategory() == InstalledObjectCategory.CROSSING && blockEntity.isPowered()) {
            int state = Math.floorMod(blockEntity.getLightCount(), 2);
            InstalledObjectDefinition crossingDefinition = InstalledObjectRegistry.getById(blockEntity.getDefinitionId());
            String scriptPath = getCrossingScriptPath(crossingDefinition);
            if (scriptPath.contains("rendercrossinggate01")) {
                return state == 0 ? CROSSING_LIGHT_RIGHT : CROSSING_LIGHT_LEFT;
            }
            java.util.ArrayList<String> groups = new java.util.ArrayList<>();
            // originalscript : light=0 → light2+light3 light=1 → ligh…
            groups.addAll(state == 0 ? CROSSING_LIGHT_RIGHT_LEGACY : CROSSING_LIGHT_LEFT_LEGACY);
            groups.addAll(CROSSING_LIGHT_COMMON_LEGACY);
            // (light_l/light_r) support
            groups.addAll(state == 0 ? CROSSING_LIGHT_RIGHT : CROSSING_LIGHT_LEFT);
            return groups;
        }
        // (LIGHT): emissive all
        if (blockEntity.getCategory() == InstalledObjectCategory.LIGHT && blockEntity.isPowered()) {
            java.util.List<String> lit = new java.util.ArrayList<>();
            for (List<String> group : definition.getSignalLightGroups().values()) {
                if (group != null) lit.addAll(group);
            }
            return lit;
        }
        return List.of();
    }

    private record CrossingTransform(double pivotX, double pivotY, double pivotZ, double degrees) {}

    /** group → for name ( + "_"/"-" ) cache */
    private static final Map<String, String> COMPACT_GROUP_NAMES = new ConcurrentHashMap<>();

    private static String compactGroupName(String name) {
        String cached = COMPACT_GROUP_NAMES.get(name);
        if (cached != null) {
            return cached;
        }
        String compact = name.toLowerCase(java.util.Locale.ROOT).replace("_", "").replace("-", "");
        // group (model + ) up keep
        COMPACT_GROUP_NAMES.put(name, compact);
        return compact;
    }

    private static boolean groupMatches(String candidate, String expected) {
        if (candidate == null || expected == null) {
            return false;
        }
        // compact ("_"/"-" …
        return compactGroupName(candidate).equals(compactGroupName(expected));
    }

    /** BasicSignalPartsRenderer */
    private static List<String> selectSignalLightGroups(Map<Integer, List<String>> lights, int signal) {
        if (lights == null || lights.isEmpty() || signal <= 0) {
            return List.of();
        }
        int level = Math.min(signal, MAX_SIGNAL_LEVEL);
        int matched = Integer.MAX_VALUE;
        for (int declared : lights.keySet()) {
            if (level <= declared && declared < matched) {
                matched = declared;
            }
        }
        if (matched == Integer.MAX_VALUE) {
            return List.of();
        }
        List<String> groups = lights.get(matched);
        return groups == null ? List.of() : groups;
    }


    private static int[] signalColorForGroup(String group) {
        String lower = group == null ? "" : group.toLowerCase();
        // α255 = emissive translucent down ( ) signal/crossing …
        if (CROSSING_LIGHT_LEFT.contains(lower) || CROSSING_LIGHT_RIGHT.contains(lower)
            || CROSSING_LIGHT_LEFT_LEGACY.contains(lower) || CROSSING_LIGHT_RIGHT_LEGACY.contains(lower)
            || CROSSING_LIGHT_COMMON_LEGACY.contains(lower)) {
            return new int[] {255, 72, 48, 255};
        }
        if (RED_GROUPS.contains(lower)) {
            return new int[] {255, 56, 32, 255};
        }
        if (YELLOW_GROUPS.contains(lower)) {
            return new int[] {255, 210, 64, 255};
        }
        if (GREEN_GROUPS.contains(lower)) {
            return new int[] {64, 255, 120, 255};
        }
        return new int[] {255, 255, 255, 230};
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(InstalledObjectBlockEntity blockEntity) {
        if (blockEntity.getCategory() == InstalledObjectCategory.WIRE && blockEntity.getWireStart() != null && blockEntity.getWireEnd() != null) {
            Vec3 a = Vec3.atCenterOf(blockEntity.getWireStart());
            Vec3 b = Vec3.atCenterOf(blockEntity.getWireEnd());
            return new AABB(a, b).inflate(2.0D);
        }
        AABB box = new AABB(blockEntity.getBlockPos()).inflate(4.0D);
        // connection (original ) catenary: root connection to
        java.util.List<jp.ngt.rtm.electric.Connection> connections = blockEntity.getConnectionList();
        for (int i = 0; i < connections.size(); i++) {
            jp.ngt.rtm.electric.Connection c = connections.get(i);
            if (c.isRoot && c.type.isVisible) {
                box = box.minmax(new AABB(new BlockPos(c.x, c.y, c.z)).inflate(2.0D));
            }
        }
        return box;
    }

    /** ★catenary false true BlockEntity … */
    @Override
    public boolean shouldRenderOffScreen(InstalledObjectBlockEntity blockEntity) {
        return false;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }
}
