package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.network.MarkerAnchorPayload;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.RTMSoundTypes;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.RTMRailBlocks;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** レンチ */
public class RtmWrenchItem extends jp.ngt.rtm.item.ItemWrench {
    /** 3〜5 は欠番 */
    private static final int[] MODES = {0, 1, 2, 6, 7, 8, 9, 10, 11};
    /** 向き → マーカーのメタ値 */
    private static final int[] DIRECTION_META = {2, 5, 1, 4, 0, 7, 3, 6};

    /** 側 + 人 → つかんでいるマーカー */
    private final Map<String, WeakReference<TileEntityMarker>> held = new ConcurrentHashMap<>();

    public RtmWrenchItem() {
        super(new Properties().stacksTo(1));
    }

    public static int getMode(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("WrenchMode");
    }

    /** 欠番や範囲の外は 0 */
    public static void setMode(ItemStack stack, int mode) {
        int valid = java.util.Arrays.stream(MODES).anyMatch(known -> known == mode) ? mode : 0;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("WrenchMode", valid));
    }

    // 本家のメソッド
    public boolean isModeLocked(Object stack) {
        return locked(jp.ngt.mccompat.ItemStackCompat.unwrap(stack));
    }

    public void toggleModeLock(Object stack, Object player) {
        toggleLock(jp.ngt.mccompat.ItemStackCompat.unwrap(stack), jp.ngt.mccompat.PlayerCompat.unwrap(player));
    }

    public void revertRailToMarker(Object world, int x, int y, int z) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (!level.isClientSide) {
            revertRailToMarker(level, new BlockPos(x, y, z));
        }
    }

    public void onRightClickMarker(Object stack, Object world, Object player, TileEntityMarker marker) {
        this.onRightClickMarker(jp.ngt.mccompat.ItemStackCompat.unwrap(stack), jp.ngt.ngtlib.block.BlockUtil.toLevel(world),
            jp.ngt.mccompat.PlayerCompat.unwrap(player), marker);
    }

    private static boolean locked(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("ModeLocked");
    }

    private static MutableComponent modeName(int mode) {
        return Component.translatable("description.wrench.mode_" + mode);
    }

    private static MutableComponent coloredName(int mode) {
        return modeName(mode).withStyle(switch (mode) {
            case 0 -> ChatFormatting.RED;
            case 1 -> ChatFormatting.AQUA;
            case 2 -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.WHITE;
        });
    }

    /** ブロックは壊さない */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.releaseAnchor(player)) {
            this.changeMode(level, stack, player);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        int mode = getMode(context.getItemInHand());
        if (context.getClickedFace() != Direction.UP || mode > 5 && mode < 11) {
            this.releaseAnchor(player);
        } else if (!level.isClientSide) {
            BlockPos pos = context.getClickedPos();
            switch (mode) {
                case 0 -> placeMarker(player, level, pos.above(), RTMRailBlocks.MARKER.get());
                case 1 -> placeMarker(player, level, pos.above(), RTMRailBlocks.MARKER_SWITCH.get());
                case 2 -> placeMarker(player, level, pos.above(), RTMRailBlocks.MARKER_STRAIGHT.get());
                case 11 -> revertRailToMarker(level, pos);
                default -> {
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void changeMode(Level level, ItemStack stack, Player player) {
        int mode = getMode(stack);
        if (locked(stack)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Mode change is locked!").withStyle(ChatFormatting.RED), false);
                player.displayClientMessage(Component.literal("Current mode: ").withStyle(ChatFormatting.GOLD)
                        .append(coloredName(mode)), false);
            }
            return;
        }

        int next = (mode + 1) % 12;
        if (next >= 3 && next <= 5) {
            next = 6;
        }
        setMode(stack, next);
        if (level.isClientSide) {
            RTMCore.proxy.playSound(player, "minecraft:ui.button.click", 1.0F, 1.0F);
        } else {
            player.displayClientMessage(Component.translatable("message.wrench.mode", coloredName(next)), false);
        }
    }

    /** ブロックを左クリックで切り替える */
    public static void toggleLock(ItemStack stack, Player player) {
        boolean locked = !locked(stack);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean("ModeLocked", locked));
        player.displayClientMessage(locked
                ? Component.literal("Wrench mode change locked!").withStyle(ChatFormatting.GOLD)
                : Component.literal("Wrench mode change unlocked!").withStyle(ChatFormatting.GREEN), false);
    }

    private static void placeMarker(Player player, Level level, BlockPos pos, BlockMarker block) {
        int meta = block.markerType == 10
                ? Mth.floor(NGTMath.normalizeAngle(player.getYRot() + 180.0D) / 90.0D + 0.5D) & 3
                : BlockMarker.getFacing(player, false);
        BlockState state = block.defaultBlockState().setValue(BlockMarker.META, meta);
        level.setBlock(pos, state, 3);
        RTMSoundTypes.playPlace(level, pos, state.getSoundType());
    }

    /** レールを消して、端にマーカーを戻す */
    private static void revertRailToMarker(Level level, BlockPos pos) {
        TileEntityLargeRailCore core = level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail ? rail.getRailCore() : null;
        if (core == null) {
            return;
        }
        RailPosition[] positions = core.getLogicalRailPositions();
        level.removeBlock(pos, false);
        for (RailPosition rp : positions) {
            if (rp == null) {
                continue;
            }
            BlockMarker block = rp.switchType == 0 ? RTMRailBlocks.MARKER.get() : RTMRailBlocks.MARKER_SWITCH.get();
            BlockPos markerPos = new BlockPos(rp.blockX, rp.blockY, rp.blockZ);
            level.setBlock(markerPos, block.defaultBlockState().setValue(BlockMarker.META, DIRECTION_META[rp.direction & 7]), 2);
            if (level.getBlockEntity(markerPos) instanceof TileEntityMarker marker) {
                marker.setMarkerRP(rp);
                marker.setChanged();
            }
        }
    }

    /** マーカーを右クリックした時。両側で呼ばれる */
    public void onRightClickMarker(ItemStack stack, Level level, Player player, TileEntityMarker marker) {
        switch (getMode(stack)) {
            case 6 -> marker.displayDistance ^= true;
            case 7 -> marker.changeDisplayMode();
            case 8 -> changeMarkerHeight(level, player, marker);
            case 9 -> this.changeMarkerAnchor(player, marker);
            case 10 -> {
                marker.fitNeighbor ^= true;
                if (level.isClientSide) {
                    player.displayClientMessage(Component.literal("Set fit neighbor rail: " + marker.fitNeighbor), false);
                }
            }
            default -> {
            }
        }
    }

    private static void changeMarkerHeight(Level level, Player player, TileEntityMarker marker) {
        marker.setDisplayMode((byte) 2);
        byte height = marker.increaseHeight();
        if (!level.isClientSide) {
            marker.updateMarkerRM(player);
            player.displayClientMessage(Component.literal("Set height : " + height), false);
        }
    }

    /** つかんでいれば放す */
    private boolean releaseAnchor(Player player) {
        WeakReference<TileEntityMarker> reference = this.held.get(key(player));
        TileEntityMarker marker = reference == null ? null : reference.get();
        if (marker == null || marker.getLevel() != player.level()) {
            return false;
        }
        this.changeMarkerAnchor(player, marker);
        return true;
    }

    private static String key(Player player) {
        return (player.level().isClientSide ? "C" : "S") + player.getUUID();
    }

    /** アンカーをつかむ・放す */
    private void changeMarkerAnchor(Player player, TileEntityMarker marker) {
        if (marker.followMouseMoving) {
            marker.followingPlayer = null;
            marker.followMouseMoving = false;
            marker.editMode = 0;
            this.held.remove(key(player));
            if (player.level().isClientSide && marker.getCoreMarker() != null) {
                MarkerAnchorPayload.send(marker.getCoreMarker());
            }
        } else {
            marker.setDisplayMode((byte) 2);
            marker.followingPlayer = player;
            marker.followMouseMoving = true;
            this.held.put(key(player), new WeakReference<>(marker));
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.empty().append(super.getName(stack)).append(" (").append(modeName(getMode(stack))).append(")");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean locked = locked(stack);
        tooltip.add(Component.literal("Mode Change: " + (locked ? "LOCKED" : "UNLOCKED"))
                .withStyle(locked ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        tooltip.add(Component.literal("Left-click a block to " + (locked ? "unlock" : "lock")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        for (int mode : MODES) {
            tooltip.add(Component.translatable("usage.wrench").append(mode + " : ").append(modeName(mode))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
