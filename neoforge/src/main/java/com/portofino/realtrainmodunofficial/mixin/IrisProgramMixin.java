package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.client.render.gpu.PackShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/** 影パックのシェーダーに手を入れる入口 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.transform.TransformPatcher", remap = false)
public abstract class IrisProgramMixin {
    @Inject(method = "patchVanilla", at = @At("RETURN"), cancellable = true, require = 0)
    private static void rtmu$instances(CallbackInfoReturnable<Map<Object, String>> cir) {
        var sources = cir.getReturnValue();
        if (sources == null) return;
        var patched = PackShader.patch("entity", sources);
        if (patched != sources) cir.setReturnValue(patched);
    }
}
