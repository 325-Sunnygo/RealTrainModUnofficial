package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 1 回の描画の行き先・明るさ・色 */
public final class Brush {
    public final PoseStack pose;
    public final MultiBufferSource buffer;
    public final int overlay;
    public int light;
    public float red = 1, green = 1, blue = 1, alpha = 1;

    public Brush(PoseStack pose, MultiBufferSource buffer, int light) {
        this(pose, buffer, light, OverlayTexture.NO_OVERLAY);
    }

    public Brush(PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        this.pose = pose;
        this.buffer = buffer;
        this.light = light;
        this.overlay = overlay;
    }

    public Brush color(float red, float green, float blue, float alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
        return this;
    }
}
