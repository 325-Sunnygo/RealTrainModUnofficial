package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.shaders.Shader;
import com.portofino.realtrainmodunofficial.client.render.gpu.PackShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** シェーダーのリンク直後の通知 */
@Mixin(ProgramManager.class)
public abstract class ProgramLinkMixin {
    @Inject(method = "linkShader", at = @At("RETURN"))
    private static void rtmu$linked(Shader shader, CallbackInfo ci) {
        PackShader.linked(shader.getId());
    }
}
