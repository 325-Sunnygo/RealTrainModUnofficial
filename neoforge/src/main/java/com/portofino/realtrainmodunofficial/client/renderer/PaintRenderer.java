package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import jp.ngt.ngtlib.util.ColorUtil;
import jp.ngt.rtm.block.tileentity.TileEntityPaint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** 塗装 */
public class PaintRenderer implements BlockEntityRenderer<TileEntityPaint> {
    private static final float PIXEL = 1.0F / 16.0F, NEAR = 1.0F / 64.0F, FAR = 1.0F - NEAR;
    /** 面ごとの明るさ */
    private static final int[] SHADES = {0x808080, 0xFFFFFF, 0xCCCCCC, 0xCCCCCC, 0x999999, 0x999999};

    public PaintRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileEntityPaint tile, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        VertexConsumer out = RailwayRenderer.paint(buffer);
        PoseStack.Pose pose = poseStack.last();
        for (int dir = 0; dir < 6; ++dir) {
            if (!tile.hasColor(dir)) {
                continue;
            }
            for (int i = 0; i < 16; ++i) {
                // 同じ色が続く所は 1 枚にまとめる
                for (int j = 0, end; j < 16; j = end) {
                    int alpha = tile.getAlpha(i, j, dir), color = tile.getColor(i, j, dir);
                    for (end = j + 1; end < 16 && tile.getAlpha(i, end, dir) == alpha && tile.getColor(i, end, dir) == color; ) {
                        end++;
                    }
                    if (alpha != 0) {
                        quad(out, pose, dir, i * PIXEL, j * PIXEL, end * PIXEL, alpha << 24 | ColorUtil.multiplicating(SHADES[dir], color), light);
                    }
                }
            }
        }
        var player = Minecraft.getInstance().player;
        if (player != null && player.getMainHandItem().is(RealTrainModUnofficialItems.CROWBAR_ITEM.get())) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            MissingModels.renderBox(poseStack, buffer, light);
            poseStack.popPose();
        }
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, int dir, float a0, float b0, float b1, int color, int light) {
        float a1 = a0 + PIXEL;
        switch (dir) {
            case 0 -> face(out, pose, color, light, a0, FAR, b1, a0, FAR, b0, a1, FAR, b0, a1, FAR, b1);
            case 1 -> face(out, pose, color, light, a1, NEAR, b1, a1, NEAR, b0, a0, NEAR, b0, a0, NEAR, b1);
            case 2 -> face(out, pose, color, light, a1, b1, FAR, a1, b0, FAR, a0, b0, FAR, a0, b1, FAR);
            case 3 -> face(out, pose, color, light, a0, b1, NEAR, a0, b0, NEAR, a1, b0, NEAR, a1, b1, NEAR);
            case 4 -> face(out, pose, color, light, FAR, a1, b1, FAR, a1, b0, FAR, a0, b0, FAR, a0, b1);
            default -> face(out, pose, color, light, NEAR, a0, b1, NEAR, a0, b0, NEAR, a1, b0, NEAR, a1, b1);
        }
    }

    private static void face(VertexConsumer out, PoseStack.Pose pose, int color, int light, float... p) {
        for (int i = 0; i < 12; i += 3) {
            out.addVertex(pose, p[i], p[i + 1], p[i + 2]).setColor(color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
