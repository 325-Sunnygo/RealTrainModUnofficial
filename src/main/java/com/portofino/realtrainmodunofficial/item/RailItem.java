package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class RailItem extends Item {
    public RailItem() {
        super(new Properties());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.get(RealTrainModUnofficialComponents.RAIL_PREVIEW_START.get()) != null) {
            // / rail right UI keep
            return InteractionResultHolder.pass(stack);
        }

        // 本家 guiIdRailItemSettings
        if (player.isShiftKeyDown() && player.getAbilities().instabuild && hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide) {
                player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                    (id, inventory, p) -> new com.portofino.realtrainmodunofficial.menu.RailItemMenu(id, inventory),
                    Component.empty()));
            }
            return InteractionResultHolder.success(stack);
        }

        if (level.isClientSide) {
            ClientHooks.openRailSelectScreen(player, stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        // rail right → rail model item model …
        if (level.getBlockEntity(context.getClickedPos()) instanceof TileEntityLargeRailBase railBase) {
            TileEntityLargeRailCore core = railBase.getRailCore();
            if (core != null) {
                if (!level.isClientSide) {
                    changeRailModel(core, stack, player);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        // ★ rail feature original RTMU (MarkerBl…
        return InteractionResult.PASS;
    }

    private static void changeRailModel(TileEntityLargeRailCore core, ItemStack stack, Player player) {
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge
            .getSelectedModelId(stack);
        if (selectedId == null || selectedId.isBlank()) {
            player.displayClientMessage(
                Component.translatable("message.realtrainmodunofficial.rail_model_none"), true);
            return;
        }
        RailDefinition def = RailRegistry.getById(selectedId);
        String name = def != null ? def.getDisplayName() : selectedId;

        // Legacy behavior.
        RailProperty next = jp.ngt.rtm.item.ItemRail.getProperty((Object)stack);
        if(next == null) return;

        // Legacy behavior.
        if (!player.isShiftKeyDown()) {
            // same model ( unregister)
            boolean had = core.subRails.stream()
                .anyMatch(p -> p.railModel.equals(selectedId));
            core.addSubRail(next);
            player.displayClientMessage(Component.translatable(
                had ? "message.realtrainmodunofficial.rail_subrail_removed"
                    : "message.realtrainmodunofficial.rail_subrail_added", name), true);
            return;
        }

        core.replaceRail(next);
        player.displayClientMessage(
            Component.translatable("message.realtrainmodunofficial.rail_model_changed", name), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        String selectedId = stack.get(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get());
        if (selectedId != null && !selectedId.isBlank()) {
            RailDefinition def = RailRegistry.getById(selectedId);
            String name = def != null ? def.getDisplayName() : selectedId;
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.selected", name)
                .withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.none")
                .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** ItemRail.getItemStackDisplayName same */
    @Override
    public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
        net.minecraft.network.chat.Component base = super.getName(stack);
        String railId = stack.get(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get());
        if (railId == null || railId.isBlank()) {
            return base;
        }
        RailDefinition def = RailRegistry.getById(railId);
        String railName = def != null && def.getDisplayName() != null && !def.getDisplayName().isBlank()
            ? def.getDisplayName() : railId;

        StringBuilder sb = new StringBuilder(base.getString()).append(" (").append(railName);
        String ballast = stack.get(RealTrainModUnofficialComponents.SELECTED_BALLAST.get());
        if (ballast != null && !ballast.isBlank()) {
            net.minecraft.resources.ResourceLocation rl =
                net.minecraft.resources.ResourceLocation.tryParse(ballast);
            net.minecraft.world.level.block.Block block = rl == null ? null
                : net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(rl);
            if (block != null && block != net.minecraft.world.level.block.Blocks.AIR) {
                sb.append(", ").append(block.getName().getString());
            }
        }
        sb.append(')');
        return net.minecraft.network.chat.Component.literal(sb.toString());
    }
}
