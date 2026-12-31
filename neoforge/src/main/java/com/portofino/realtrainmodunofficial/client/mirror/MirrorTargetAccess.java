package com.portofino.realtrainmodunofficial.client.mirror;

/** 描画先の差し替え */
public interface MirrorTargetAccess {
    com.mojang.blaze3d.pipeline.RenderTarget rtmu$getMainTarget();
    void rtmu$setMainTarget(com.mojang.blaze3d.pipeline.RenderTarget target);
}
