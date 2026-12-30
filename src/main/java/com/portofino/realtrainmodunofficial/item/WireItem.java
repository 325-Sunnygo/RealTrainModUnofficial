package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WireItem extends Item implements ModelSelectableItem {
    /** KaizPatchX customIconTexture for rendering */
    @Override
    public void initializeClient(java.util.function.Consumer<
            net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer();
                }
                return renderer;
            }
        });
    }

    public WireItem() {
        super(new Properties());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            ClientHooks.openInstalledObjectSelectScreen(player, player.getItemInHand(hand), InstalledObjectCategory.WIRE);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        if (selectedId != null && !selectedId.isBlank()) {
            InstalledObjectDefinition def = InstalledObjectRegistry.getById(selectedId);
            String name = def != null ? def.getDisplayName() : selectedId;
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.selected", name).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.realtrainmodunofficial.model.none").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public List<SelectableModelInfo> getSelectableModels() {
        return InstalledObjectRegistry.getByCategory(InstalledObjectCategory.WIRE).stream()
            .map(def -> new SelectableModelInfo(def.getId(), def.getDisplayName(), def.getPackName(), def.getButtonTexture()))
            .toList();
    }

    // --- NGTO Builder Wire compatibility (original ItemWithModel …

    /** 張る電線のモデル。選んでいなければ本家と同じ BasicWireBlack。 */
    public String wireModelOf(ItemStack stack) {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(
            com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack));
        if (definition == null || definition.getCategory() != InstalledObjectCategory.WIRE) {
            definition = InstalledObjectItem.defaultDefinition(InstalledObjectCategory.WIRE);
        }
        return definition == null ? "BasicWireBlack" : definition.getId();
    }

    /** model ID script setConnectionTo modelNa… */
    public String getModelName(Object stackLike) {
        ItemStack stack = jp.ngt.mccompat.ItemStackCompat.unwrap(stackLike);
        if (stack == null) {
            return "";
        }
        return this.wireModelOf(stack);
    }

    /** model state script .type.subType setConnectionTo… */
    public WireModelState getModelState(Object stackLike) {
        return new WireModelState(getModelName(stackLike));
    }

    /** model ( check use "Relay" outer) */
    public String getSubType(Object stackLike) {
        return getModelName(stackLike);
    }

    /** ResourceState .type.subType Nashorn from */
    public static final class WireModelState {
        public final String modelId;
        public final WireModelType type;
        public WireModelState(String modelId) {
            this.modelId = modelId == null ? "" : modelId;
            this.type = new WireModelType(this.modelId);
        }
    }

    public static final class WireModelType {
        public final String subType;
        public WireModelType(String subType) {
            this.subType = subType == null ? "" : subType;
        }
    }
}
