package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import jp.ngt.rtm.entity.train.parts.ModelCrossSeat;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** 座席 (本家の RenderSeat) */
public class RtmFloorRenderer extends EntityRenderer<EntityFloor> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", "textures/train/seat.png");
    private final ModelCrossSeat model = new ModelCrossSeat();

    public RtmFloorRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityFloor entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityFloor entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        byte seatType = entity.getSeatType();
        EntityVehicleBase<?> vehicle = entity.getVehicle();
        if (vehicle == null || seatType != 1 && seatType != 3) {
            return;
        }
        float yaw = Mth.rotLerp(partialTicks, vehicle.yRotO, vehicle.getYRot());
        float pitch = Mth.rotLerp(partialTicks, vehicle.xRotO, vehicle.getXRot());
        float roll = Mth.rotLerp(partialTicks, vehicle.prevRotationRoll, vehicle.rotationRoll);
        // 座席は車体に固定。車体と同じ補間の姿勢から置くので、tick の順番や坂でずれない
        Vec3 at = entity.getPartVec().rotateAroundZ(-roll).rotateAroundX(pitch).rotateAroundY(yaw);
        double x = Mth.lerp(partialTicks, vehicle.xOld, vehicle.getX()) + at.getX() - Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTicks, vehicle.yOld, vehicle.getY()) + at.getY() - Mth.lerp(partialTicks, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTicks, vehicle.zOld, vehicle.getZ()) + at.getZ() - Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        LegacyOverlay.object(poseStack, buffer, packedLight, () -> {
            GL11Facade.glTranslatef(x, y, z);
            GL11Facade.glRotatef(yaw, 0.0D, 1.0D, 0.0D);
            // 本家は符号が逆で、坂では座席だけ車体と逆に傾く。車体と同じ向きにする
            GL11Facade.glRotatef(-pitch, 1.0D, 0.0D, 0.0D);
            GL11Facade.glRotatef(roll, 0.0D, 0.0D, 1.0D);
            GL11Facade.glScalef(1.0D, -1.0D, -1.0D);
            NGTUtilClient.bindTexture(TEXTURE);
            // -17 度 ～ +17 度
            this.model.back.field_78795_f = (float) Math.toRadians(vehicle.seatRotation * 17.0F / EntityVehicleBase.MAX_SEAT_ROTATION);
            this.model.render(entity, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        });
    }
}
