package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** マウス入力のイベント */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private double xpos;
    @Shadow private double ypos;

    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void rtmu$press(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (window == this.minecraft.getWindow().getWindow() && this.minecraft.getOverlay() == null) {
            var event = new InputEvent.MouseButton.Pre(button, action, modifiers);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void rtmu$scroll(long window, double dx, double dy, CallbackInfo ci) {
        if (window == this.minecraft.getWindow().getWindow() && this.minecraft.getOverlay() == null
                && this.minecraft.screen == null && this.minecraft.player != null) {
            var event = new InputEvent.MouseScrollingEvent(dx, dy, this.xpos, this.ypos);
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }
}
