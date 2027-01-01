package com.portofino.realtrainmodunofficial.mixin;

import jp.ngt.rtm.entity.train.StandingRide;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 立ち乗り中は「浮いている」と見なさない */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class StandingFloorMixin {
    @Inject(method = "noBlocksAround", at = @At("HEAD"), cancellable = true)
    private void rtmu$standing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (StandingRide.riding(entity) || jp.ngt.rtm.entity.util.CollisionHelper.INSTANCE.supports(entity)) cir.setReturnValue(false);
    }
}
