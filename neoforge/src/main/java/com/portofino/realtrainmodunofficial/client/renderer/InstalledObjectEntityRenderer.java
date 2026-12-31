package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** レール上の設置物 */
public class InstalledObjectEntityRenderer<T extends jp.ngt.rtm.entity.EntityInstalledObject>
        extends EntityRenderer<T> {

    private static final ResourceLocation WHITE =
        ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public InstalledObjectEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private void renderConnectionWires(jp.ngt.rtm.entity.EntityElectricalWiring wiring,
                                       float partialTick, PoseStack poseStack,
                                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        var connections = wiring.getConnectionList();
        if (connections.isEmpty()) {
            return;
        }
        Vec3 entityPos = new Vec3(wiring.getPreciseRenderPosX(),
                wiring.getPreciseRenderPosY(), wiring.getPreciseRenderPosZ());
        for (jp.ngt.rtm.electric.Connection connection : connections) {
            if (!connection.isRoot || !connection.type.isVisible) {
                continue;
            }
            InstalledObjectDefinition wireDef =
                    InstalledObjectBlockEntityRenderer.resolveWireDefinition(connection.wireName);
            if (wireDef == null) {
                continue;
            }
            net.minecraft.core.BlockPos target =
                    connection.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER
                    ? null : new net.minecraft.core.BlockPos(connection.x, connection.y, connection.z);
            var holder = target == null ? connection.getPlayer(wiring.level()) : null;
            if (target == null && holder == null) {
                continue;
            }
            Vec3 toWorld = target == null
                    ? InstalledObjectBlockEntityRenderer.playerHandPos(holder, partialTick)
                    : InstalledObjectBlockEntityRenderer.resolveWireAttachPoint(wiring.level(), target);
            if (toWorld == null && target != null) {
                toWorld = Vec3.atCenterOf(target);
            }
            if (toWorld == null) {
                continue;
            }
            com.portofino.realtrainmodunofficial.client.render.WireDrawing.draw(wireDef, wiring, connection, target, Vec3.ZERO,
                toWorld.subtract(entityPos), partialTick, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    @Override
    public boolean shouldRender(T entity, net.minecraft.client.renderer.culling.Frustum frustum,
                                double camX, double camY, double camZ) {
        if (entity instanceof jp.ngt.rtm.entity.EntityElectricalWiring wiring
                && !wiring.getConnectionList().isEmpty()) {
            net.minecraft.world.phys.AABB box = entity.getBoundingBox().inflate(2.0D);
            for (jp.ngt.rtm.electric.Connection connection : wiring.getConnectionList()) {
                if (!connection.isRoot || !connection.type.isVisible) {
                    continue;
                }
                if (connection.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER) {
                    box = box.inflate(32.0D);
                } else {
                    box = box.minmax(new net.minecraft.world.phys.AABB(
                            new net.minecraft.core.BlockPos(connection.x, connection.y, connection.z))
                            .inflate(2.0D));
                }
            }
            if (frustum.isVisible(box)) {
                return true;
            }
        }
        return super.shouldRender(entity, frustum, camX, camY, camZ);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return WHITE;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(entity.getModelId());
        if (def != null && def.getModel().exists()) {
            var model = com.portofino.realtrainmodunofficial.client.render.PackModels.of(def);
            if (model != null) {
                poseStack.pushPose();
                poseStack.translate(
                        entity.getPreciseRenderPosX() - entity.getX(),
                        entity.getPreciseRenderPosY() - entity.getY(),
                        entity.getPreciseRenderPosZ() - entity.getZ());
                float renderYaw = entity.getPreciseRenderYaw();
                float renderPitch = entity.getPreciseRenderPitch();
                if (entity instanceof jp.ngt.rtm.entity.EntityElectricalWiring wiring) {
                    renderConnectionWires(wiring, partialTick, poseStack, buffer,
                            packedLight, OverlayTexture.NO_OVERLAY);
                }
                poseStack.mulPose(Axis.YP.rotationDegrees(renderYaw));
                if (def.isFollowRailAngle()) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(renderPitch));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(entity.rotationRoll));
                }
                model.drawObject(entity, def.getModel().culling(), partialTick,
                    new com.portofino.realtrainmodunofficial.client.render.Brush(poseStack, buffer, packedLight), true);
                poseStack.popPose();
            }
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
