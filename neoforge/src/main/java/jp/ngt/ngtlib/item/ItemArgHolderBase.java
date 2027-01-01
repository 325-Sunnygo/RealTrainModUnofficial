package jp.ngt.ngtlib.item;

import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 使った時の情報の入れ物 (1.12.2) */
@SuppressWarnings("unchecked")
public abstract class ItemArgHolderBase<T extends ItemArgHolderBase<T>> {
    private Level world;
    private BlockPos pos;
    private Player player;
    private Direction facing;

    public Level getWorld() {
        return this.world;
    }

    public T setWorld(Object par1) {
        this.world = BlockUtil.toLevel(par1);
        return (T) this;
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    public T setBlockPos(BlockPos par1) {
        this.pos = par1;
        return (T) this;
    }

    public Player getPlayer() {
        return this.player;
    }

    public T setPlayer(Object par1) {
        this.player = PlayerCompat.unwrap(par1);
        return (T) this;
    }

    public Direction getFacing() {
        return this.facing;
    }

    public T setFacing(Direction par1) {
        this.facing = par1;
        return (T) this;
    }

    public static class ItemArgHolder extends ItemArgHolderBase<ItemArgHolder> {
        private ItemStack itemStack;
        private InteractionHand hand = InteractionHand.MAIN_HAND;

        /** 無ければ手に持っている物 */
        public ItemStack getItemStack() {
            if (this.itemStack == null) {
                this.itemStack = this.getPlayer().getItemInHand(this.hand);
            }
            return this.itemStack;
        }

        public ItemArgHolder setItemStack(Object par1) {
            this.itemStack = ItemStackCompat.unwrap(par1);
            return this;
        }

        public InteractionHand getHand() {
            return this.hand;
        }

        public ItemArgHolder setHand(InteractionHand par1) {
            this.hand = par1;
            return this;
        }

        public InteractionResultHolder<ItemStack> pass() {
            return InteractionResultHolder.pass(this.getItemStack());
        }

        public InteractionResultHolder<ItemStack> success() {
            return InteractionResultHolder.success(this.getItemStack());
        }

        public InteractionResultHolder<ItemStack> fail() {
            return InteractionResultHolder.fail(this.getItemStack());
        }
    }
}
