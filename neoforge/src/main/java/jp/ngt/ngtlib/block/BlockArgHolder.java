package jp.ngt.ngtlib.block;

import jp.ngt.ngtlib.item.ItemArgHolderBase;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** ブロックに触った時の情報の入れ物 (1.12.2) */
public class BlockArgHolder extends ItemArgHolderBase<BlockArgHolder> {
    private BlockState state;
    private BlockGetter access;

    public BlockState getBlockState() {
        return this.state;
    }

    public BlockArgHolder setBlockState(BlockState par1) {
        this.state = par1;
        return this;
    }

    public BlockGetter getBlockAccess() {
        return this.access;
    }

    public BlockArgHolder setBlockAccess(Object par1) {
        this.access = par1 instanceof BlockGetter getter ? getter : BlockUtil.toLevel(par1);
        return this;
    }
}
