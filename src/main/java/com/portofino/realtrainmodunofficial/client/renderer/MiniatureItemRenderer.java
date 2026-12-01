package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import jp.ngt.mcte.item.ItemMiniature;
import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.NGTObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** item rendering (neo mcte) */
public class MiniatureItemRenderer extends BlockEntityWithoutLevelRenderer {

    /** for renderingblockcountup */
    private static final int MAX_BLOCKS_ICON = 512;

    public MiniatureItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
              Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data != null ? data.copyTag() : null;
        NGTObject obj = tag == null ? null : ItemMiniature.getNGTObject(tag);
        if (obj == null || obj.blockList.isEmpty()) {
            return;
        }

        int size = Math.max(1, Math.max(obj.xSize, Math.max(obj.ySize, obj.zSize)));
        float fit = 0.85F / size;

        var dispatcher = Minecraft.getInstance().getBlockRenderer();

        poseStack.pushPose();
        // item model (0,0,0) center from
        poseStack.translate(0.5D, 0.5D, 0.5D);
        // ( from )
        if (context == ItemDisplayContext.GUI) {
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(30.0F));
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-45.0F));
        }
        poseStack.scale(fit, fit, fit);
        poseStack.translate(-obj.xSize * 0.5D, -obj.ySize * 0.5D, -obj.zSize * 0.5D);

        int drawn = 0;
        for (BlockSet set : obj.blockList) {
            if (set == null || set.state == null || set.state.isAir()) {
                continue;
            }
            if (++drawn > MAX_BLOCKS_ICON) {
                break;
            }
            poseStack.pushPose();
            poseStack.translate(set.x, set.y, set.z);
            try {
                dispatcher.renderSingleBlock(set.state, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
            } catch (Throwable ignored) {
                // block 1 failure
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
