package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 画面を開く前のイベント */
@Mixin(Minecraft.class)
public class MinecraftScreenMixin {

    /** 差し替え中は流さない */
    private static boolean rtmu$replacing;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void rtmu$screenOpening(Screen newScreen, CallbackInfo ci) {
        if (rtmu$replacing) {
            return;
        }
        Minecraft mc = (Minecraft) (Object) this;
        ScreenEvent.Opening event = new ScreenEvent.Opening(mc.screen, newScreen);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            ci.cancel();
            return;
        }
        Screen replacement = event.getNewScreen();
        if (replacement != newScreen) {
            ci.cancel();
            rtmu$replacing = true;
            try {
                mc.setScreen(replacement);
            } finally {
                rtmu$replacing = false;
            }
        }
    }
}
