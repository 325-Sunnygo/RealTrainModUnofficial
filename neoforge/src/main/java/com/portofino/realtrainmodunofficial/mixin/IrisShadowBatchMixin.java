package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Iris の影描画の始まりと終わり */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shadows.ShadowRenderer", remap = false)
public abstract class IrisShadowBatchMixin {
    @Inject(method = "renderShadows", at = @At(value = "FIELD",
        target = "Lnet/irisshaders/iris/shadows/ShadowRenderer;shouldRenderEntities:Z"),
        require = 0)
    private void rtmu$startShadowBatch(CallbackInfo ci) {
        RailwayRenderer.beginShadow();
    }

    @Inject(method = "renderShadows", at = @At(value = "INVOKE",
        target = "Lnet/irisshaders/iris/shadows/ShadowRenderer;copyPreTranslucentDepth(Lnet/irisshaders/iris/mixin/LevelRendererAccessor;)V"),
        require = 0)
    private void rtmu$finishShadowBatch(CallbackInfo ci) {
        RailwayRenderer.finishShadow();
    }
}
