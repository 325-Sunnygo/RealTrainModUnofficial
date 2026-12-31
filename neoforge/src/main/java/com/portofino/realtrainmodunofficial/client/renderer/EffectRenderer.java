package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import jp.ngt.rtm.block.tileentity.TileEntityEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** バリアブロックの赤い球 */
public class EffectRenderer implements BlockEntityRenderer<TileEntityEffect> {
    private static final float RADIUS = 0.25F;
    private static final int SPLIT = 12;

    public EffectRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileEntityEffect tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.getMainHandItem().is(RealTrainModUnofficialItems.EFFECT_ITEM.get())) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        VertexConsumer consumer = com.portofino.realtrainmodunofficial.client.render.RailwayRenderer.colors(buffer, RenderType.debugQuads(), false);
        PoseStack.Pose pose = poseStack.last();
        for (int i = 0; i < SPLIT; ++i) {
            for (int j = 0; j < SPLIT; ++j) {
                vertex(consumer, pose, i, j);
                vertex(consumer, pose, i + 1, j);
                vertex(consumer, pose, i + 1, j + 1);
                vertex(consumer, pose, i, j + 1);
            }
        }
        poseStack.popPose();
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, int i, int j) {
        float pitch = Mth.PI * i / SPLIT;
        float yaw = Mth.TWO_PI * j / SPLIT;
        consumer.addVertex(pose, RADIUS * Mth.sin(pitch) * Mth.cos(yaw), RADIUS * Mth.cos(pitch),
            RADIUS * Mth.sin(pitch) * Mth.sin(yaw)).setColor(0xFFFF0000);
    }
}
