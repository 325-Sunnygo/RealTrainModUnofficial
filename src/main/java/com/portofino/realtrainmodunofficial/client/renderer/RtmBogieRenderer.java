package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class RtmBogieRenderer extends EntityRenderer<EntityBogie> {

    public RtmBogieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBogie entity) {
        return ResourceLocation.withDefaultNamespace("missingno");
    }

    @Override
    public boolean shouldRender(EntityBogie bogie, net.minecraft.client.renderer.culling.Frustum frustum,
                                double camX, double camY, double camZ) {
        return super.shouldRender(bogie, frustum, camX, camY, camZ);
    }

    @Override
    public void render(EntityBogie bogie, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        EntityTrainBase train = bogie.getTrain();
        if (train == null) {
            return;
        }
        VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
        int index = bogie.getBogieId();
        VehicleDefinition.BogieDefinition bogieDef = null;
        if (def != null) {
            if (index < 0 || index >= def.getBogies().size()) {
                return;
            }
            bogieDef = def.getBogies().get(index);
            if (bogieDef == null || bogieDef.modelFile() == null || bogieDef.modelFile().isBlank()) {
                return;
            }
        }
        // ★ (/9600 ) rendering
        double bogieFX = Mth.lerp(partialTicks, bogie.xOld, bogie.getX());
        double bogieFY = Mth.lerp(partialTicks, bogie.yOld, bogie.getY());
        double bogieFZ = Mth.lerp(partialTicks, bogie.zOld, bogie.getZ());

        float[][] cfgPos = train.getConfig().getBogiePos();
        Vec3 v31 = new Vec3(cfgPos[index][0], cfgPos[index][1], cfgPos[index][2]);
        v31 = v31.rotateAroundX(Mth.lerp(partialTicks, train.xRotO, train.getXRot()));
        v31 = v31.rotateAroundY(Mth.rotLerp(partialTicks, train.yRotO, train.getYRot()));
        double chordX = v31.getX() + Mth.lerp(partialTicks, train.xOld, train.getX());
        double chordY = v31.getY() + Mth.lerp(partialTicks, train.yOld, train.getY());
        double chordZ = v31.getZ() + Mth.lerp(partialTicks, train.zOld, train.getZ());
        // Legacy behavior.
        // processing
        double targetX = chordX;
        double targetY = chordY;
        double targetZ = chordZ;

        poseStack.pushPose();
        try {
            poseStack.translate(targetX - bogieFX, targetY - bogieFY, targetZ - bogieFZ);

            float roll = Mth.lerp(partialTicks, bogie.prevRotationRoll, bogie.rotationRoll);
            float yaw = Mth.rotLerp(partialTicks, bogie.yRotO, bogie.getYRot());
            float pitch = Mth.lerp(partialTicks, bogie.xRotO, bogie.getXRot());
            // 本家 RenderBogie と同じ yaw → pitch → roll の順
            if (def == null) {
                poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw));
                poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-pitch));
                poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(roll));
                MissingModels.renderBox(poseStack, buffer, packedLight);
                return;
            }
            BogieRenderer.renderEntityBogie(poseStack, bogie, index, bogieDef, def, buffer, packedLight,
                yaw, pitch, roll, partialTicks);
        } finally {
            poseStack.popPose();
        }
    }
}
