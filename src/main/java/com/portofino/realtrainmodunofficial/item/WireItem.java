package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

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
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        if (player == null) {
            return InteractionResult.PASS;
        }
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(selectedId);
        if (definition == null || definition.getCategory() != InstalledObjectCategory.WIRE) {
            if (level.isClientSide) {
                ClientHooks.openInstalledObjectSelectScreen(player, stack, InstalledObjectCategory.WIRE);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockPos clickedPos = context.getClickedPos();
        boolean connective = false;
        if (level.getBlockEntity(clickedPos) instanceof InstalledObjectBlockEntity clicked) {
            InstalledObjectCategory cat = clicked.getCategory();
            connective = cat == InstalledObjectCategory.INSULATOR
                || cat == InstalledObjectCategory.OVERHEAD_LINE_POLE
                || cat == InstalledObjectCategory.CONNECTOR_INPUT
                || cat == InstalledObjectCategory.CONNECTOR_OUTPUT;
        } else if (level.getBlockEntity(clickedPos) instanceof jp.ngt.rtm.electric.TileEntitySignalConverter) {
            // signalconvert connectionpossible (original IBlockConnective)
            connective = true;
        }
        if (!connective) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("ワイヤーは碍子・コネクタ・信号変換器にのみ接続できます"), true);
            }
            return InteractionResult.FAIL;
        }

        CompoundTag startTag = stack.get(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
        if (startTag == null || !startTag.contains("X")) {
            if (!level.isClientSide) {
                CompoundTag tag = new CompoundTag();
                tag.putInt("X", clickedPos.getX());
                tag.putInt("Y", clickedPos.getY());
                tag.putInt("Z", clickedPos.getZ());
                stack.set(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get(), tag);
                // ★original TileEntityElectricalWiring.onRightClick: connection …
                if (level.getBlockEntity(clickedPos) instanceof InstalledObjectBlockEntity startBe) {
                    startBe.setConnectionTo(player.getId(), -1, 0,
                        jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER, definition.getId());
                }
                player.displayClientMessage(Component.literal("始点の碍子を記録しました"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockPos startPos = new BlockPos(startTag.getInt("X"), startTag.getInt("Y"), startTag.getInt("Z"));
        if (startPos.equals(clickedPos)) {
            if (!level.isClientSide) {
                clearPendingWire(level, startPos, player);
                stack.remove(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
                player.displayClientMessage(Component.literal("ワイヤー設置を解除しました"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Legacy behavior.
        if (level.getBlockEntity(clickedPos) instanceof InstalledObjectBlockEntity targetBe) {
            if (!level.isClientSide) {
                // (TO_PLAYER) from connection
                clearPendingWire(level, startPos, player);
                targetBe.setConnectionTo(startPos.getX(), startPos.getY(), startPos.getZ(),
                    jp.ngt.rtm.electric.Connection.ConnectionType.WIRE, definition.getId());
                stack.remove(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                player.displayClientMessage(Component.literal("ワイヤーを設置しました"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // outer (signalconvert etc.) block
        if (!level.isClientSide) {
            clearPendingWire(level, startPos, player);
        }
        BlockPos mid = new BlockPos((startPos.getX() + clickedPos.getX()) >> 1, (startPos.getY() + clickedPos.getY()) >> 1, (startPos.getZ() + clickedPos.getZ()) >> 1);
        BlockState state = level.getBlockState(mid);
        if (!state.canBeReplaced()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("ワイヤー中央にブロックがあるため設置できません"), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            level.setBlock(mid, RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState(), 3);
            if (level.getBlockEntity(mid) instanceof InstalledObjectBlockEntity blockEntity) {
                blockEntity.setDefinition(definition.getId(), InstalledObjectCategory.WIRE, player.getYRot());
                blockEntity.setWireEndpoints(startPos, clickedPos);
                level.sendBlockUpdated(mid, blockEntity.getBlockState(), blockEntity.getBlockState(), 3);
            }
            stack.remove(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.displayClientMessage(Component.literal("ワイヤーを設置しました"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** connection (TO_PLAYER) */
    private static void clearPendingWire(Level level, BlockPos startPos, Player player) {
        if (level.getBlockEntity(startPos) instanceof InstalledObjectBlockEntity startBe) {
            startBe.setConnectionTo(player.getId(), -1, 0,
                jp.ngt.rtm.electric.Connection.ConnectionType.NONE, "");
        }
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

    /** TileEntityElectricalWiring.onRightClick: */
    public static InteractionResult handleEntityConnection(
            Level level, Player player, ItemStack stack,
            jp.ngt.rtm.entity.EntityElectricalWiring node) {
        if (level == null || player == null || stack == null || node == null) {
            return InteractionResult.PASS;
        }
        String selectedId = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge
                .getSelectedModelId(stack);
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(selectedId);
        if (definition == null || definition.getCategory() != InstalledObjectCategory.WIRE) {
            if (level.isClientSide) {
                ClientHooks.openInstalledObjectSelectScreen(player, stack, InstalledObjectCategory.WIRE);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        CompoundTag startTag = stack.get(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
        BlockPos nodePos = node.blockPosition();
        if (startTag == null || !startTag.contains("X")) {
            if (!level.isClientSide) {
                CompoundTag tag = new CompoundTag();
                tag.putInt("X", nodePos.getX());
                tag.putInt("Y", nodePos.getY());
                tag.putInt("Z", nodePos.getZ());
                stack.set(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get(), tag);
                // Legacy behavior.
                node.setConnectionTo(player.getId(), -1, 0,
                        jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER, definition.getId());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockPos startPos = new BlockPos(startTag.getInt("X"), startTag.getInt("Y"), startTag.getInt("Z"));
        if (startPos.equals(nodePos)) {
            if (!level.isClientSide) {
                clearEntityPreview(level, player, startPos);
                stack.remove(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            clearEntityPreview(level, player, startPos);
            net.minecraft.world.level.block.entity.BlockEntity startBe = level.getBlockEntity(startPos);
            jp.ngt.rtm.entity.EntityElectricalWiring startEntity =
                    jp.ngt.rtm.entity.EntityElectricalWiring.find(level, startPos);
            if (startBe instanceof InstalledObjectBlockEntity io) {
                io.setConnectionTo(nodePos.getX(), nodePos.getY(), nodePos.getZ(),
                        jp.ngt.rtm.electric.Connection.ConnectionType.WIRE, definition.getId());
            } else if (startEntity != null) {
                startEntity.setConnectionTo(nodePos.getX(), nodePos.getY(), nodePos.getZ(),
                        jp.ngt.rtm.electric.Connection.ConnectionType.TO_ENTITY, definition.getId());
            } else {
                return InteractionResult.FAIL;
            }
            stack.remove(RealTrainModUnofficialComponents.WIRE_PLACEMENT_START.get());
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void clearEntityPreview(Level level, Player player, BlockPos startPos) {
        if (level.getBlockEntity(startPos) instanceof InstalledObjectBlockEntity io) {
            io.setConnectionTo(player.getId(), -1, 0,
                    jp.ngt.rtm.electric.Connection.ConnectionType.NONE, "");
            return;
        }
        jp.ngt.rtm.entity.EntityElectricalWiring start =
                jp.ngt.rtm.entity.EntityElectricalWiring.find(level, startPos);
        if (start != null) {
            start.setConnectionTo(player.getId(), -1, 0,
                    jp.ngt.rtm.electric.Connection.ConnectionType.NONE, "");
        }
    }

    /** model ID script setConnectionTo modelNa… */
    public String getModelName(Object stackLike) {
        ItemStack stack = jp.ngt.mccompat.ItemStackCompat.unwrap(stackLike);
        if (stack == null) {
            return "";
        }
        String id = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        return id == null ? "" : id;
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
