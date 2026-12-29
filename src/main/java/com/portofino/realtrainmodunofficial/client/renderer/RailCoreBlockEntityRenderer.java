package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/** 本家 RenderLargeRail。描画の実体は RailScriptRenderers。 */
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

            // 本家 RenderLargeRail: 本体 (index 0) → subRails (index 1..)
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
        }
    }

    private static void renderOne(TileEntityLargeRailCore be, RailMap[] maps, int index, RailDefinition def,
                                  float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, int packedOverlay) {
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForRail(def);
        if (model != null) {
            RailScriptRenderers.render(be, maps, index, def, model, partialTick,
                poseStack, buffer, packedLight, packedOverlay);
        }
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(TileEntityLargeRailCore be) {
        return be.getCachedRenderBounds();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityLargeRailCore blockEntity) {
        // レールはコアのあるセクションの外まで伸びる。判定は上の AABB で行う。
        return true;
    }

    @Override
    public int getViewDistance() {
        // 本家 getMaxRenderDistanceSquared = 読込距離
        return net.minecraft.client.Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }
}
