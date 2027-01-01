package com.portofino.realtrainmodunofficial.client.renderer;

import jp.apple.appleextended.config.AppleConfig;
import jp.apple.appleextended.train.render.TrainBodySway;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.Scene;
import com.portofino.realtrainmodunofficial.client.render.Sight;
import com.portofino.realtrainmodunofficial.client.render.VehicleVisibility;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;


/** 列車 */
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
        return inView(entity, frustum, camX, camY, camZ);
    }

    /** 車体に沿った箱が画面内で、壁に隠れていないか */
    static boolean inView(EntityTrainBase train, Frustum frustum, double camX, double camY, double camZ) {
        double half = Math.max(3.0D, train.getConfig().trainDistance + 3.0D);
        float yaw = train.getYRot() * Mth.DEG_TO_RAD;
        double dx = Math.abs(Mth.sin(yaw)) * half + 2.5D;
        double dz = Math.abs(Mth.cos(yaw)) * half + 2.5D;
        AABB bounds = new AABB(train.getX() - dx, train.getY() - 2.0D, train.getZ() - dz,
            train.getX() + dx, train.getY() + 5.0D, train.getZ() + dz);
        if (!Sight.watching()) return frustum.isVisible(bounds);
        double speed = Math.abs(train.getX() - train.xOld) + Math.abs(train.getY() - train.yOld) + Math.abs(train.getZ() - train.zOld);
        return Sight.visible(train.drawn, train.getX(), train.getY(), train.getZ(), bounds, 1 + speed)
            && VehicleVisibility.visible(train, bounds, camX, camY, camZ);
    }

    @Override
    public void render(EntityTrain entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        Scene.move(entity.drawn, entity.getModelName(), poseStack,
            () -> this.renderTrain(entity, entityYaw, partialTicks, poseStack, buffer, packedLight));
    }

    private void renderTrain(EntityTrain entity, float entityYaw, float partialTicks, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight) {
        VehicleDefinition def = VehicleRegistry.getById(entity.getModelName());
        this.renderRidersFirst(entity, partialTicks, poseStack, buffer, packedLight);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.prevRotationRoll, entity.rotationRoll)));
        if (AppleConfig.enableBodySway) {
            TrainBodySway.update(entity);
            poseStack.translate(0.0F, TrainBodySway.ROLL_CENTER, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(TrainBodySway.getRoll(entity, partialTicks)));
            poseStack.mulPose(Axis.XP.rotationDegrees(-TrainBodySway.getPitch(entity, partialTicks)));
            poseStack.translate(0.0F, -TrainBodySway.ROLL_CENTER, 0.0F);
        }
        // パックが無ければ代わりの箱 (本家)
        if (def == null || !com.portofino.realtrainmodunofficial.client.render.VehicleBody.draw(def, entity, partialTicks, poseStack,
                buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)) {
            MissingModels.renderVehicle(poseStack, buffer, packedLight);
        }
        poseStack.popPose();
    }

    private void renderRidersFirst(EntityTrain entity, float partialTicks, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var dispatcher = mc.getEntityRenderDispatcher();
        for (net.minecraft.world.entity.Entity rider : entity.getPassengers()) {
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
            }
        }
    }
}
