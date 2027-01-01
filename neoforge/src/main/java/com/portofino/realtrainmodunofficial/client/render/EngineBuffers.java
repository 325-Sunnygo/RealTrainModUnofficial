package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Minecraft の描画に渡す書き込み先。同じ絵になる物はエンジンへ、他は outside へ */
record EngineBuffers(MultiBufferSource outside) implements MultiBufferSource {
    @Override
    public VertexConsumer getBuffer(RenderType type) { return RailwayRenderer.open(outside, type); }
}
