package jp.ngt.rtm.block;

import jp.ngt.mccompat.EnumFacingCompat;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.ngtlib.block.BlockArgHolder;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

/** Forge が Block に足していたメソッド。引数は (world, x, y, z) でも (state, world, pos) でもよい */
public interface LegacyForgeBlock {
    /** 引数から取り出した場所 */
    final class Place {
        public Level level;
        public BlockPos pos;
        public Player player;
        public Direction side;
        /** 1.12.2 の形 */
        public boolean modern;

        public static Place of(Object... args) {
            Place place = new Place();
            if (args.length > 0 && args[0] instanceof BlockArgHolder holder) {
                place.level = holder.getWorld();
                place.pos = holder.getBlockPos();
                place.player = holder.getPlayer();
                place.side = holder.getFacing();
                place.modern = true;
                return place;
            }
            int[] xyz = new int[3];
            int count = 0;
            for (Object arg : args) {
                if (arg == null) {
                    continue;
                }
                if (arg instanceof BlockPos pos) {
                    place.pos = pos;
                    place.modern = true;
                } else if (arg instanceof Number number) {
                    if (place.level != null && count < 3) {
                        xyz[count++] = number.intValue();
                    }
                } else if (arg instanceof Direction direction) {
                    place.side = direction;
                } else if (arg instanceof EnumFacingCompat facing) {
                    place.side = facing.toDirection();
                } else if (arg instanceof jp.ngt.mccompat.forge.ForgeDirection direction) {
                    place.side = direction.ordinal() < 6 ? Direction.from3DDataValue(direction.ordinal()) : null;
                } else if (arg instanceof PlayerCompat || arg instanceof Player) {
                    place.player = PlayerCompat.unwrap(arg);
                } else if (place.level == null) {
                    place.level = BlockUtil.toLevel(arg);
                }
            }
            if (count == 3) {
                place.pos = new BlockPos(xyz[0], xyz[1], xyz[2]);
            }
            return place;
        }

        public BlockState state() {
            return this.level.getBlockState(this.pos);
        }
    }

    default ItemStack getPickBlock(Object... args) {
        Place at = Place.of(args);
        BlockState state = at.state();
        ItemStack stack = state.getBlock().getCloneItemStack(at.level, at.pos, state);
        return stack.isEmpty() && !at.modern ? null : stack;
    }

    default int getLightValue(Object... args) {
        Place at = Place.of(args);
        BlockState state = at.state();
        return state.getBlock() instanceof IBlockExtension block ? block.getLightEmission(state, at.level, at.pos) : state.getLightEmission();
    }

    /** 壊した時と同じ。消えたら true */
    default boolean removedByPlayer(Object... args) {
        Place at = Place.of(args);
        BlockState state = at.state();
        if (!(state.getBlock() instanceof IBlockExtension block)) {
            return false;
        }
        boolean harvest = args[args.length - 1] instanceof Boolean flag && flag;
        return block.onDestroyedByPlayer(state, at.level, at.pos, at.player, harvest, state.getFluidState());
    }

    default boolean onBlockActivated(BlockArgHolder holder, float hitX, float hitY, float hitZ) {
        Place at = Place.of(holder);
        BlockState state = at.state();
        Direction side = at.side == null ? Direction.UP : at.side;
        BlockHitResult hit = new BlockHitResult(new Vec3(at.pos.getX() + hitX, at.pos.getY() + hitY, at.pos.getZ() + hitZ), side, at.pos, false);
        ItemInteractionResult result = state.useItemOn(at.player.getMainHandItem(), at.level, at.player, InteractionHand.MAIN_HAND, hit);
        return result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            ? state.useWithoutItem(at.level, at.player, hit).consumesAction() : result.consumesAction();
    }

    /** 引数は meta か state */
    default boolean hasTileEntity(Object... args) {
        return this instanceof net.minecraft.world.level.block.EntityBlock;
    }

    default boolean isLadder(Object... args) {
        return this instanceof BlockIronPillar || this instanceof BlockLinePole;
    }

    default boolean isSideSolid(Object... args) {
        Place at = Place.of(args);
        return at.side != null && at.state().isFaceSturdy(at.level, at.pos, at.side);
    }

    /** 無ければ null (1.7.10 は空文字) */
    default String getHarvestTool(Object... stateOrMeta) {
        boolean stone = this instanceof BlockBrickSlab || this instanceof BlockFireBrick || this instanceof BlockPipe || this instanceof BlockSlot;
        return stone ? "pickaxe" : this instanceof BlockMetalSlab ? "" : null;
    }

    default int getHarvestLevel(Object... stateOrMeta) {
        return "pickaxe".equals(this.getHarvestTool(stateOrMeta)) ? 0 : -1;
    }
}
