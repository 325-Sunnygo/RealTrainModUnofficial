package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.signboard.SignboardTextRenderer;
import com.portofino.realtrainmodunofficial.client.signboard.SolidTexture;
import com.portofino.realtrainmodunofficial.client.render.Scene;
import com.portofino.realtrainmodunofficial.client.render.Sight;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.signboard.SignboardText;
import com.portofino.realtrainmodunofficial.signboard.SignboardAnimeType;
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

/** 設置物 */
public class InstalledObjectBlockEntityRenderer implements BlockEntityRenderer<InstalledObjectBlockEntity> {
    public InstalledObjectBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(InstalledObjectBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Scene.draw(blockEntity.drawn, blockEntity.getDefinition(), packedLight, partialTick, poseStack, buffer,
            () -> this.draw(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay));
    }

    private void draw(InstalledObjectBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                      MultiBufferSource buffer, int packedLight, int packedOverlay) {
        InstalledObjectDefinition definition = blockEntity.getDefinition();
        boolean drewConnectionWire = renderConnectionWires(blockEntity, partialTick, poseStack, buffer, packedLight, packedOverlay);
        if (definition == null) {
            return;
        }
        if (blockEntity.getCategory() == InstalledObjectCategory.FLAG
                && definition.getFlagParams() != null) {
            TextureFlagRenderer.render(blockEntity, definition, partialTick, poseStack, buffer, packedLight);
            return;
        }
        if (!drewConnectionWire
                && blockEntity.getWireStart() != null && blockEntity.getWireEnd() != null
                && blockEntity.getWireStart().equals(blockEntity.getBlockPos())) {
            renderWireBetween(blockEntity, null, definition, blockEntity.getWireEnd(), partialTick,
                poseStack, buffer, packedLight, packedOverlay);
        }
        if (blockEntity.getCategory() == InstalledObjectCategory.WIRE) {
            return;
        }
        if (definition.getModel().exists()) {
            var model = com.portofino.realtrainmodunofficial.client.render.PackModels.of(definition);
            if (model != null) {
                boolean pushed = false;
                try {
                    poseStack.pushPose();
                    pushed = true;
                    if (blockEntity.getCategory() == InstalledObjectCategory.FLUORESCENT
                            || blockEntity.getCategory() == InstalledObjectCategory.OVERHEAD_LINE_POLE
                            || blockEntity.getCategory() == InstalledObjectCategory.PIPE) {
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                    } else if (definition.isRotateByMetadata()) {
                        // 本家 RenderMachine: 先に取り付け面へ回し、その中でずらす・回す
                        int mountFace = blockEntity.getMountFace() >= 0 ? blockEntity.getMountFace() : 1;
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        applyLightMetadataRotation(poseStack, mountFace);
                        poseStack.translate(0.0D, -0.5D, 0.0D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        float scale = blockEntity.getAdjustScale();
                        poseStack.scale(scale, scale, scale);
                        poseStack.mulPose(Axis.ZP.rotationDegrees(blockEntity.getAdjustRoll()));
                        poseStack.mulPose(Axis.XP.rotationDegrees(blockEntity.getAdjustPitch()));
                        // 天井付けは向きが逆
                        float yaw = blockEntity.getAdjustYaw() + blockEntity.getYaw();
                        poseStack.mulPose(Axis.YP.rotationDegrees(mountFace == 0 ? -yaw : yaw));
                    } else if (blockEntity.getMountFace() >= 0 || isConnectorCategory(blockEntity.getCategory())) {
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        applyHonkeMountFaceRotation(poseStack,
                            blockEntity.getMountFace() >= 0 ? blockEntity.getMountFace() : 1);
                    } else if (blockEntity.getCategory() == InstalledObjectCategory.SCAFFOLD
                            || blockEntity.getCategory() == InstalledObjectCategory.STAIR
                            || blockEntity.getCategory() == InstalledObjectCategory.PLANT) {
                        poseStack.translate(0.5D, 0.5D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        if (blockEntity.getCategory() == InstalledObjectCategory.PLANT) {
                            poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
                        }
                    } else {
                        poseStack.translate(0.5D, 0.0D, 0.5D);
                        Vec3 renderOffset = blockEntity.getRenderOffset();
                        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
                        applyAdjustments(poseStack, blockEntity);
                        poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
                        if (blockEntity.getMountPitch() != 0.0F) {
                            poseStack.mulPose(Axis.XP.rotationDegrees(blockEntity.getMountPitch()));
                        }
                        if (blockEntity.getMountRoll() != 0.0F) {
                            poseStack.mulPose(Axis.ZP.rotationDegrees(blockEntity.getMountRoll()));
                        }
                    }
                    model.drawObject(blockEntity, definition.getModel().culling(), partialTick,
                        new com.portofino.realtrainmodunofficial.client.render.Brush(poseStack, buffer, packedLight, packedOverlay), true);
                    poseStack.popPose();
                    pushed = false;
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
            if (base.getDefinition() != null && base.getCategory() != InstalledObjectCategory.SIGNAL) {
                this.draw(base, partialTick, poseStack, buffer, packedLight, packedOverlay);
            }
        } catch (Throwable t) {
        }
    }

    /** target が null なら手に持った線 */
    private static void renderWireBetween(InstalledObjectBlockEntity blockEntity,
                                          jp.ngt.rtm.electric.Connection connection,
                                          InstalledObjectDefinition definition, BlockPos target, float partialTick,
                                          PoseStack poseStack, MultiBufferSource buffer,
                                          int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        Vec3 fromWorld = resolveWireAttachPoint(level, blockEntity.getBlockPos());
        net.minecraft.world.entity.player.Player holder = target == null ? connection.getPlayer(level) : null;
        Vec3 toWorld = target != null ? resolveWireAttachPoint(level, target)
            : holder == null ? null : playerHandPos(holder, partialTick);
        if (fromWorld == null || toWorld == null) {
            return;
        }
        // 原点はブロックの角
        Vec3 origin = Vec3.atLowerCornerOf(blockEntity.getBlockPos());
        com.portofino.realtrainmodunofficial.client.render.WireDrawing.draw(definition, blockEntity, connection, target,
            fromWorld.subtract(origin), toWorld.subtract(origin), partialTick, poseStack, buffer, packedLight, packedOverlay);
    }

    private boolean renderConnectionWires(InstalledObjectBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                                          MultiBufferSource buffer, int packedLight, int packedOverlay) {
        List<jp.ngt.rtm.electric.Connection> connections = blockEntity.getConnectionList();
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
            BlockPos target = connection.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER
                ? null : new BlockPos(connection.x, connection.y, connection.z);
            renderWireBetween(blockEntity, connection, wireDef, target, partialTick,
                poseStack, buffer, packedLight, packedOverlay);
            drew = true;
        }
        return drew;
    }

    /** 手元の位置 */
    public static Vec3 playerHandPos(net.minecraft.world.entity.player.Player p, float partialTick) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (p == null) {
            p = mc.player;
        }
        if (p == null) {
            return null;
        }
        double x = net.minecraft.util.Mth.lerp(partialTick, p.xOld, p.getX());
        double y = net.minecraft.util.Mth.lerp(partialTick, p.yOld, p.getY()) + 1.62D;
        double z = net.minecraft.util.Mth.lerp(partialTick, p.zOld, p.getZ());
        if (p != mc.player || !mc.options.getCameraType().isFirstPerson()) {
            float body = (float) Math.toRadians(net.minecraft.util.Mth.lerp(partialTick, p.yBodyRotO, p.yBodyRot));
            double sin = net.minecraft.util.Mth.sin(body);
            double cos = net.minecraft.util.Mth.cos(body);
            return new Vec3(x - cos * 0.35D - sin * 0.85D, y - 0.45D, z - sin * 0.35D + cos * 0.85D);
        }
        float swing = net.minecraft.util.Mth.sin(
            net.minecraft.util.Mth.sqrt(p.getAttackAnim(partialTick)) * (float) Math.PI);
        jp.ngt.ngtlib.math.Vec3 v = new jp.ngt.ngtlib.math.Vec3(-0.46D, -0.2D, 0.65D);
        v = v.rotateAroundX(-net.minecraft.util.Mth.lerp(partialTick, p.xRotO, p.getXRot()));
        v = v.rotateAroundY(-net.minecraft.util.Mth.lerp(partialTick, p.yRotO, p.getYRot()));
        v = v.rotateAroundY(swing * 0.5F);
        v = v.rotateAroundX(-swing * 0.7F);
        return new Vec3(x + v.getX(), y + v.getY(), z + v.getZ());
    }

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

    private static boolean isConnectorCategory(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.INSULATOR
            || category == InstalledObjectCategory.CONNECTOR_INPUT
            || category == InstalledObjectCategory.CONNECTOR_OUTPUT;
    }

    public static Vec3 resolveWireAttachPoint(Level level, BlockPos pos) {
        if (level == null) {
            return null;
        }
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof InstalledObjectBlockEntity endpoint) {
            return endpoint.getDefinition() == null ? null : endpoint.getWireAttachPoint();
        }
        jp.ngt.rtm.entity.EntityElectricalWiring entity = jp.ngt.rtm.entity.EntityElectricalWiring.find(level, pos);
        if (entity != null) {
            return new Vec3(entity.getPreciseRenderPosX(), entity.getPreciseRenderPosY(), entity.getPreciseRenderPosZ());
        }
        // 旧版の直付け
        return be != null ? Vec3.atCenterOf(pos) : null;
    }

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

    private void renderRailroadSign(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        String signTexture = definition.getSignTexture();
        ResourceLocation texture = signTexture == null || signTexture.isBlank()
            ? null
            : com.portofino.realtrainmodunofficial.client.render.PackTextures.find(signTexture);

        boolean hanging = blockEntity.getLevel() != null
            && !blockEntity.getLevel().isEmptyBlock(blockEntity.getBlockPos().above());
        float plateY = hanging ? -0.25F : 1.25F;
        final float w = 0.25F; // 半径
        final float d = 0.0675F; // 奥行き

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        Vec3 renderOffset = blockEntity.getRenderOffset();
        poseStack.translate(renderOffset.x, renderOffset.y, renderOffset.z);
        applyAdjustments(poseStack, blockEntity);

        poseStack.pushPose();
        poseStack.translate(0.0F, plateY, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(blockEntity.getYaw()));
        PoseStack.Pose pose = poseStack.last();
        if (texture != null) {
            VertexConsumer plate = RailwayRenderer.cutout(buffer, texture);
            signVertex(plate, pose, w, -w, d, 1.0F, 1.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, w, w, d, 1.0F, 0.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, -w, w, d, 0.0F, 0.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
            signVertex(plate, pose, -w, -w, d, 0.0F, 1.0F, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);

            final float backD = d - 0.002F;
            signVertex(plate, pose, -w, -w, backD, 0.0F, 1.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, -w, w, backD, 0.0F, 0.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, w, w, backD, 1.0F, 0.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
            signVertex(plate, pose, w, -w, backD, 1.0F, 1.0F, packedLight, packedOverlay, 0x000000, 0.0F, 0.0F, -1.0F);
        }
        poseStack.popPose();

        if (hanging) {
            poseStack.translate(0.0F, -0.5F, 0.0F);
        }
        VertexConsumer solid = RailwayRenderer.cutout(buffer, SolidTexture.white());
        renderPole(solid, poseStack.last(), 0.0625F, 1.5F, 0x404040, packedLight, packedOverlay);
        poseStack.popPose();
    }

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
            : com.portofino.realtrainmodunofficial.client.render.PackTextures.find(signTexture);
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
        VertexConsumer consumer = RailwayRenderer.cutout(buffer, texture);
        float frontMaxU = backTex == 1 ? 0.5F : 1.0F;
        float backMinU = backTex == 1 ? 0.5F : 0.0F;

        signVertex(consumer, pose, halfWidth, -halfHeight, halfDepth, frontMaxU, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, halfWidth, halfHeight, halfDepth, frontMaxU, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, -halfWidth, halfHeight, halfDepth, 0.0F, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);
        signVertex(consumer, pose, -halfWidth, -halfHeight, halfDepth, 0.0F, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, 1.0F);

        if (backTex != 2) {
            signVertex(consumer, pose, -halfWidth, -halfHeight, -halfDepth, 1.0F, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, -halfWidth, halfHeight, -halfDepth, 1.0F, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, halfWidth, halfHeight, -halfDepth, backMinU, minV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
            signVertex(consumer, pose, halfWidth, -halfHeight, -halfDepth, backMinU, maxV, packedLight, packedOverlay, 0xFFFFFF, 0.0F, 0.0F, -1.0F);
        }

        int color = definition.getColor();
        VertexConsumer solid = RailwayRenderer.cutout(buffer, SolidTexture.white());
        if (backTex == 2) {
            signVertex(solid, pose, -halfWidth, -halfHeight, -halfDepth, 0.0F, 1.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, -halfWidth, halfHeight, -halfDepth, 0.0F, 0.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, halfWidth, halfHeight, -halfDepth, 1.0F, 0.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
            signVertex(solid, pose, halfWidth, -halfHeight, -halfDepth, 1.0F, 1.0F, packedLight, packedOverlay, color, 0.0F, 0.0F, -1.0F);
        }
        int edgeColor = Math.max(0, color - 0x101010);
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 0.0F, 1.0F, 0.0F,
            halfWidth, halfHeight, halfDepth, halfWidth, halfHeight, -halfDepth,
            -halfWidth, halfHeight, -halfDepth, -halfWidth, halfHeight, halfDepth);
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 0.0F, -1.0F, 0.0F,
            -halfWidth, -halfHeight, halfDepth, -halfWidth, -halfHeight, -halfDepth,
            halfWidth, -halfHeight, -halfDepth, halfWidth, -halfHeight, halfDepth);
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, 1.0F, 0.0F, 0.0F,
            halfWidth, -halfHeight, -halfDepth, halfWidth, halfHeight, -halfDepth,
            halfWidth, halfHeight, halfDepth, halfWidth, -halfHeight, halfDepth);
        signQuad(solid, pose, packedLight, packedOverlay, edgeColor, -1.0F, 0.0F, 0.0F,
            -halfWidth, -halfHeight, halfDepth, -halfWidth, halfHeight, halfDepth,
            -halfWidth, halfHeight, -halfDepth, -halfWidth, -halfHeight, -halfDepth);

        renderSignboardTexts(blockEntity, definition, poseStack, buffer,
            halfWidth, halfHeight, halfDepth, backTex, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private static void applySignboardMountOffset(PoseStack poseStack, int meta, int dir,
                                                  float halfWidth, float halfHeight, float halfDepth) {
        if (meta < 0) {
            return;
        }
        if (meta == 0) {
            poseStack.translate(0.0F, 0.5F - halfHeight, 0.0F);
        } else if (meta == 1) {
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

    private static void renderSignboardTexts(InstalledObjectBlockEntity blockEntity, InstalledObjectDefinition definition,
                                             PoseStack poseStack, MultiBufferSource buffer,
                                             float halfWidth, float halfHeight, float halfDepth,
                                             int backTex, int packedLight, int packedOverlay) {
        List<SignboardText> texts = blockEntity.getSignTexts();
        if (texts.isEmpty()) {
            return;
        }
        String ttSetting = blockEntity.getSignTtSetting();
        float z = halfDepth + 0.01F;
        float backThreshold = definition.getWidth();

        for (SignboardText text : texts) {
            if (text.animeType != SignboardAnimeType.NONE) Scene.live();
            SignboardTextRenderer.Frame frame = SignboardTextRenderer.frameFor(text, ttSetting);
            if (!frame.shouldDraw()) {
                continue;
            }
            VertexConsumer consumer = RailwayRenderer.translucent(buffer, frame.image().getTexture());
            float w = frame.width();
            float h = text.size;

            boolean onFront = backTex != 1 || text.posU < backThreshold;
            if (onFront) {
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
        VertexConsumer consumer = RailwayRenderer.lines(buffer, RenderType.lines(), 2, false);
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

    @Override
    public @NotNull AABB getRenderBoundingBox(InstalledObjectBlockEntity blockEntity) {
        return Sight.bounds(blockEntity.drawn, blockEntity.getBlockPos(), blockEntity.getRenderBox());
    }

    @Override
    public boolean shouldRender(InstalledObjectBlockEntity blockEntity, Vec3 camera) {
        BlockPos pos = blockEntity.getBlockPos();
        if (!Sight.near(pos, camera, this.getViewDistance())) return false;
        return Sight.visible(blockEntity.drawn, pos.getX(), pos.getY(), pos.getZ(), blockEntity.getRenderBox()) || blockEntity.isHeldByWire();
    }

    /** セクションの外まで伸びる物は、セクションが隠れていても見える */
    @Override
    public boolean shouldRenderOffScreen(InstalledObjectBlockEntity blockEntity) {
        return !Sight.within(blockEntity.drawn, blockEntity.getBlockPos());
    }

    /** 読込距離まで描く (本家) */
    @Override
    public int getViewDistance() {
        return net.minecraft.client.Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }
}
