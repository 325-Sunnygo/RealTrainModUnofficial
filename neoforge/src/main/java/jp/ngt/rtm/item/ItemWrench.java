package jp.ngt.rtm.item;

import net.minecraft.world.item.Item;

/** レンチ */
public abstract class ItemWrench extends Item {
    protected ItemWrench(Properties properties) {
        super(properties);
    }

    /** ブロックは壊さない */
    public boolean onBlockStartBreak(Object stack, int x, int y, int z, Object player) {
        return true;
    }

    public boolean onBlockStartBreak(Object stack, net.minecraft.core.BlockPos pos, Object player) {
        return true;
    }
}
