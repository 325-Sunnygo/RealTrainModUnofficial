package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.NgtoDrawing;
import jp.ngt.rtm.entity.vehicle.EntityVehicle;
import jp.ngt.rtm.entity.vehicle.VehicleNGTO;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** NGTO の乗り物 */
public class NgtoVehicleRenderer extends EntityRenderer<EntityVehicle> {

    public NgtoVehicleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(EntityVehicle entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        VehicleNGTO obj = entity.getNGTO();
        if (obj == null || obj.ngto == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(
            Mth.lerp(partialTicks, entity.prevRotationRoll, entity.rotationRoll)));
        draw(obj, entity.level(), partialTicks, poseStack, buffer, packedLight);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /** 向きを付けた後に描く */
    static void draw(VehicleNGTO obj, Level level, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float scale = obj.scale <= 0.0F ? 1.0F : obj.scale;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-obj.ngto.xSize / 2.0D + obj.offsetX,
            obj.offsetY, -obj.ngto.zSize / 2.0D + obj.offsetZ);
        NgtoDrawing.draw(obj.world(level), poseStack, buffer, packedLight, partialTicks, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityVehicle entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }
}
