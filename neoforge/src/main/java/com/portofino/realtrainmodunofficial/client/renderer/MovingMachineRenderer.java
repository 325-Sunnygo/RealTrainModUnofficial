package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import com.portofino.realtrainmodunofficial.client.render.NgtoDrawing;
import com.portofino.realtrainmodunofficial.client.render.Placed;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.world.NGTWorld;
import jp.ngt.rtm.block.tileentity.TileEntityMovingMachine;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** ムービングマシン: 案内の線と、動いているブロック */
public class MovingMachineRenderer implements BlockEntityRenderer<TileEntityMovingMachine> {
    public MovingMachineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileEntityMovingMachine tile, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        Placed.met(tile.drawn);
        if (!tile.isCore && tile.hasPair()) return;
        double x = Mth.lerp(partialTick, tile.prevPosX, tile.posX), y = Mth.lerp(partialTick, tile.prevPosY, tile.posY),
            z = Mth.lerp(partialTick, tile.prevPosZ, tile.posZ);
        pose.pushPose();
        if (tile.guideVisibility) {
            LegacyOverlay.object(pose, buffer, light, () -> this.guide(tile, x, y, z));
        }
        NGTWorld world = tile.getDummyWorld();
        if (world != null) {
            pose.translate(x + 1.0D + tile.offsetX, y + 1.0D + tile.offsetY, z + 1.0D + tile.offsetZ);
            BlockPos at = BlockPos.containing(tile.getBlockPos().getX() + x, tile.getBlockPos().getY() + y, tile.getBlockPos().getZ() + z);
            NgtoDrawing.draw(world, pose, buffer, tile.getLevel().isEmptyBlock(at) ? LevelRenderer.getLightColor(tile.getLevel(), at) : light, partialTick, 0);
        }
        pose.popPose();
    }

    private void guide(TileEntityMovingMachine tile, double x, double y, double z) {
        GL11Facade.glTranslatef(0.5D, 0.5D, 0.5D);
        GLHelper.disableLighting();
        GLHelper.setLightmapMaxBrightness();
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(1);
        tessellator.setColorRGBA_I(0xFF0000, 0xFF);
        tessellator.addVertex(0.0D, 0.0D, 0.0D);
        tessellator.addVertex(tile.pairBlockX, tile.pairBlockY, tile.pairBlockZ);
        tessellator.draw();
        NGTRenderer.renderFrame(x + 0.5D + tile.offsetX, y + 0.5D + tile.offsetY, z + 0.5D + tile.offsetZ,
            tile.width, tile.height, tile.depth, 0x00FF00, 0xFF);
    }

    @Override
    public AABB getRenderBoundingBox(TileEntityMovingMachine tile) {
        return AABB.INFINITE;
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMovingMachine tile) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 4096;
    }
}
