package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers;
import com.portofino.realtrainmodunofficial.client.render.Scene;
import com.portofino.realtrainmodunofficial.client.render.Sight;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityTurnTableCore;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/** レール */
public class RailCoreBlockEntityRenderer implements BlockEntityRenderer<TileEntityLargeRailCore> {

    public RailCoreBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    private static int maxPackedLight(int a, int b) {
        int blockA = a & 0xFFFF;
        int blockB = b & 0xFFFF;
        int skyA = (a >> 16) & 0xFFFF;
        int skyB = (b >> 16) & 0xFFFF;
        return (Math.max(skyA, skyB) << 16) | Math.max(blockA, blockB);
    }

    @Override
    public void render(TileEntityLargeRailCore be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Scene.draw(be.drawn, be.getRailDefinitionId(), packedLight, partialTick, poseStack, buffer, () -> draw(be, partialTick, poseStack, buffer, packedLight, packedOverlay));
    }

    private static void draw(TileEntityLargeRailCore be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        try {
            if (!be.isLoaded()) return;
            if (be.getLevel() != null) {
                int blockL = packedLight & 0xFFFF;
                int skyL = (packedLight >> 16) & 0xFFFF;
                if (blockL <= 16 && skyL <= 16) {
                    net.minecraft.core.BlockPos bp = be.getBlockPos();
                    int above1 = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), bp.above());
                    int above2 = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), bp.above(2));
                    packedLight = maxPackedLight(packedLight, maxPackedLight(above1, above2));
                }
            }
            RailMap[] maps = be.getAllRailMaps();
            if (maps == null || maps.length == 0) return;
            RailDefinition def = RailRegistry.getById(be.getRailDefinitionId());
            if (def == null) def = RailRegistry.getSelected();

            if (be instanceof TileEntityTurnTableCore table) {
                if (table.getPrevRotation() != table.getRotation()) Scene.live();
                poseStack.rotateAround(Axis.YP.rotationDegrees(
                    Mth.rotLerp(partialTick, table.getPrevRotation(), table.getRotation())), 0.5F, 0.0F, 0.5F);
            }
            // 本体 → subRails
            RailScriptRenderers.beginCore(be);
            renderOne(be, maps, 0, def, partialTick, poseStack, buffer, packedLight, packedOverlay);
            for (int i = 0; i < be.subRails.size(); i++) {
                jp.ngt.rtm.rail.util.RailProperty sub = be.subRails.get(i);
                if (sub != null && sub.railModel != null && !sub.railModel.isBlank()) {
                    renderOne(be, maps, i + 1, RailRegistry.getById(sub.railModel), partialTick,
                        poseStack, buffer, packedLight, packedOverlay);
                }
            }
        } catch (RuntimeException e) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                "Skipping rail render at {} after renderer failure", be.getBlockPos(), e);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderOne(TileEntityLargeRailCore be, RailMap[] maps, int index, RailDefinition def,
                                  float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, int packedOverlay) {
        if (def == null) return;
        var model = com.portofino.realtrainmodunofficial.client.render.PackModels.of(def, def.getModel(), def::getModelSet,
            com.portofino.realtrainmodunofficial.client.render.PackModels.Kind.RAIL);
        if (model != null) {
            RailScriptRenderers.render(be, maps, index, def, model, partialTick,
                poseStack, buffer, packedLight, packedOverlay);
        }
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(TileEntityLargeRailCore be) {
        return Sight.bounds(be.drawn, be.getBlockPos(), be.getCachedRenderBounds());
    }

    @Override
    public boolean shouldRender(TileEntityLargeRailCore be, net.minecraft.world.phys.Vec3 camera) {
        var pos = be.getBlockPos();
        return Sight.near(pos, camera, this.getViewDistance())
            && Sight.visible(be.drawn, pos.getX(), pos.getY(), pos.getZ(), be.getCachedRenderBounds());
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityLargeRailCore blockEntity) {
        // コアの外まで伸びる
        return true;
    }

    @Override
    public int getViewDistance() {
        // 読込距離まで描く (本家)
        return net.minecraft.client.Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }
}
