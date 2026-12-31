package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import jp.ngt.rtm.entity.vehicle.EntityVehicle;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 乗車中の視点を 1.7.10 と同じ補間にする */
@Mixin(LocalPlayer.class)
public abstract class RiderViewMixin {
    @Inject(method = "getViewYRot", at = @At("HEAD"), cancellable = true)
    private void rtmu$viewYaw(float partialTick, CallbackInfoReturnable<Float> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (rtmu$ridesVehicle(self)) {
            cir.setReturnValue(Mth.lerp(partialTick, self.yRotO, self.getYRot()));
        }
    }

    @Inject(method = "getViewXRot", at = @At("HEAD"), cancellable = true)
    private void rtmu$viewPitch(float partialTick, CallbackInfoReturnable<Float> cir) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (rtmu$ridesVehicle(self)) {
            cir.setReturnValue(Mth.lerp(partialTick, self.xRotO, self.getXRot()));
        }
    }

    private static boolean rtmu$ridesVehicle(LocalPlayer player) {
        Entity vehicle = player.getVehicle();
        return vehicle instanceof EntityVehicleBase || vehicle instanceof EntityVehiclePart
            || vehicle instanceof EntityVehicle || vehicle instanceof CarEntity;
    }
}
