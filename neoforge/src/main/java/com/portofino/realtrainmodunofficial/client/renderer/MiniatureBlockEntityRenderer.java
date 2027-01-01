package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.blockentity.MiniatureBlockEntity;
import com.portofino.realtrainmodunofficial.client.render.NgtoDrawing;
import com.portofino.realtrainmodunofficial.client.render.Scene;
import com.portofino.realtrainmodunofficial.client.render.Sight;
import jp.ngt.mcte.item.ItemMiniature;
import jp.ngt.ngtlib.world.NGTWorld;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** ミニチュア */
public class MiniatureBlockEntityRenderer implements BlockEntityRenderer<MiniatureBlockEntity> {
    public MiniatureBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MiniatureBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        NGTWorld world = be.getMiniatureWorld();
        float scale = be.getScale();
        if (world == null || scale <= 0.0F) return;
        Scene.draw(be.drawn, world, light, partialTick, pose, buffer, () -> draw(be, world, scale, partialTick, pose, buffer, light));
    }

    private static void draw(MiniatureBlockEntity be, NGTWorld world, float scale, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        float[] offset = be.getOffset();
        pose.pushPose();
        pose.translate(0.5D, 0.0D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(-be.getRotation()));
        pose.translate(offset[0], offset[1], offset[2]);
        pose.scale(scale, scale, scale);
        pose.translate(-world.blockObject.xSize * 0.5D, 0.0D, -world.blockObject.zSize * 0.5D);
        NgtoDrawing.draw(world, pose, buffer, be.getLightValue() > 0 ? LightTexture.FULL_BRIGHT : light, partialTick,
            be.getMode() == ItemMiniature.MiniatureMode.SCULPTURE ? 1 : 0);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(MiniatureBlockEntity be) {
        return Sight.bounds(be.drawn, be.getBlockPos(), be.getRenderBoundingBox());
    }

    @Override
    public boolean shouldRender(MiniatureBlockEntity be, Vec3 camera) {
        BlockPos pos = be.getBlockPos();
        return Sight.near(pos, camera, this.getViewDistance())
            && Sight.visible(be.drawn, pos.getX(), pos.getY(), pos.getZ(), be.getRenderBoundingBox());
    }

    /** セクションの外まで伸びる物は、セクションが隠れていても見える */
    @Override
    public boolean shouldRenderOffScreen(MiniatureBlockEntity be) {
        return !Sight.within(be.drawn, be.getBlockPos());
    }
}
