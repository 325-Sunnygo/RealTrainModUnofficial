package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 攻撃・使用のイベント */
@Mixin(Minecraft.class)
public class MinecraftInteractionMixin {

    /** 取り消すなら false */
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void rtmu$attack(CallbackInfoReturnable<Boolean> cir) {
        if (post(0, InteractionHand.MAIN_HAND)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void rtmu$use(CallbackInfo ci) {
        if (post(1, InteractionHand.MAIN_HAND)) {
            ci.cancel();
        }
    }

    @Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
    private void rtmu$pick(CallbackInfo ci) {
        if (post(2, InteractionHand.MAIN_HAND)) {
            ci.cancel();
        }
    }

    /** 取り消されたら true */
    private static boolean post(int button, InteractionHand hand) {
        InputEvent.InteractionKeyMappingTriggered event =
            new InputEvent.InteractionKeyMappingTriggered(button, hand);
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled();
    }
}
