package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.ClientHooks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** 本家 ItemBlockMarker */
public class MarkerItem extends BlockItem {
    private static final String HEIGHT_KEY = "MarkerHeight";

    private final boolean diagonal;

    public MarkerItem(Block block, boolean diagonal) {
        super(block, new Properties());
        this.diagonal = diagonal;
    }

    public boolean isDiagonal() {
        return diagonal;
    }

    public static int getMarkerHeight(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : Mth.clamp(data.copyTag().getByte(HEIGHT_KEY), 0, 15);
    }

    public static void setMarkerHeight(ItemStack stack, int height) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putByte(HEIGHT_KEY, (byte) Mth.clamp(height, 0, 15)));
    }

    /** 空中で右クリック = 高さの設定 */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            ClientHooks.openMarkerItemScreen();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("item.marker.height").append(": " + getMarkerHeight(stack)).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getMarkerHeight(stack) > 0;
    }
}
