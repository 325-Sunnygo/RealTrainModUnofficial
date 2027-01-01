package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.NgtoDrawing;
import jp.ngt.mcte.item.ItemMiniature;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.world.NGTWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Map;
import java.util.WeakHashMap;

/** ミニチュア (アイテム) */
public class MiniatureItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** 中身のデータ → ワールド */
    private static final Map<CustomData, NGTWorld> WORLDS = new WeakHashMap<>();

    public MiniatureItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static NGTWorld world(CustomData data) {
        NGTWorld known = WORLDS.get(data);
        var level = Minecraft.getInstance().level;
        if (known != null && known.world == level || level == null) return known;
        NGTObject ngto = ItemMiniature.getNGTObject(data.copyTag());
        NGTWorld made = ngto == null ? null : new NGTWorld(level, ngto);
        WORLDS.put(data, made);
        return made;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        NGTWorld world = data == null ? null : world(data);
        if (world == null) return;
        NGTObject ngto = world.blockObject;
        float fit = 0.85F / Math.max(ngto.xSize, Math.max(ngto.ySize, ngto.zSize));
        pose.pushPose();
        pose.translate(0.5D, 0.5D, 0.5D);
        if (context == ItemDisplayContext.GUI) {
            pose.mulPose(Axis.XP.rotationDegrees(30.0F));
            pose.mulPose(Axis.YP.rotationDegrees(-45.0F));
        }
        pose.scale(fit, fit, fit);
        pose.translate(-ngto.xSize * 0.5D, -ngto.ySize * 0.5D, -ngto.zSize * 0.5D);
        NgtoDrawing.draw(world, pose, buffer, light, 0.0F, ItemMiniature.getMode(data.copyTag()) == ItemMiniature.MiniatureMode.SCULPTURE ? 1 : 0);
        pose.popPose();
    }
}
