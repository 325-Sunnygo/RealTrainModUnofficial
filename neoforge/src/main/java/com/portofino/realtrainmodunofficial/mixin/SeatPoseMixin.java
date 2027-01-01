package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** 寝台 (3) は横になり、立ち席 (4) は立つ */
@Mixin(LivingEntityRenderer.class)
public abstract class SeatPoseMixin {
    @Shadow
    protected EntityModel<?> model;

    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V"))
    private void rtmu$seat(LivingEntityRenderer<?, ?> self, LivingEntity entity, PoseStack pose, float bob, float yaw, float partialTick, float scale,
                           Operation<Void> original) {
        Entity vehicle = entity.getVehicle();
        int seat = vehicle == null ? -1 : EntityFloor.seatTypeOf(entity);
        if (seat == 3 || seat == 4) {
            this.model.riding = false;
        }
        if (seat == 3) {
            // 目の高さで車体の横向きに、顔は上
            float eye = entity.getEyeHeight() / scale;
            pose.translate(0.0F, eye, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot())));
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            pose.translate(0.0F, -eye, 0.0F);
            yaw = 0.0F;
        }
        original.call(self, entity, pose, bob, yaw, partialTick, scale);
    }
}
