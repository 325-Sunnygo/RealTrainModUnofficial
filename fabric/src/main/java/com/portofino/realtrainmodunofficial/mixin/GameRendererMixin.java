package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** フレーム開始と画角のイベント */
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    /** 1 フレームに 1 回 */
    @Inject(method = "render", at = @At("HEAD"))
    private void rtmu$beforeFrame(net.minecraft.client.DeltaTracker delta, boolean renderLevel,
                                  org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.RenderFrameEvent.Pre());
    }

    /** getFov は double */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void rtmu$computeFov(Camera camera, float partialTick, boolean useConfigured,
                                 CallbackInfoReturnable<Double> cir) {
        ViewportEvent.ComputeFov event = new ViewportEvent.ComputeFov(
            camera, partialTick, cir.getReturnValue(), useConfigured);
        NeoForge.EVENT_BUS.post(event);
        cir.setReturnValue(event.getFOV());
    }
}
