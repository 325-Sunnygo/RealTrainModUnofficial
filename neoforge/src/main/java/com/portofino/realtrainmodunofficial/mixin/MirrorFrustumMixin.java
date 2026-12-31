package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 鏡の視錐台ではカメラの後退を止める */
@Mixin(Frustum.class)
public abstract class MirrorFrustumMixin {
    @Inject(method="offsetToFullyIncludeCameraCube",at=@At("HEAD"),cancellable=true)
    private void rtmu$offAxisFrustum(int size,CallbackInfoReturnable<Frustum> callback) {
        if(com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer.rendering())callback.setReturnValue((Frustum)(Object)this);
    }
}
