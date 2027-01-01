package jp.ngt.ngtlib.block;

import net.minecraft.core.BlockPos;

/** RTM の TileEntity */
public interface TileEntityCustom {
    BlockPos getBlockPos();

    /** 別の場所へ写した時に呼ぶ。位置は決まっている */
    default void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
    }

    default int getX() {
        return this.getBlockPos().getX();
    }

    default int getY() {
        return this.getBlockPos().getY();
    }

    default int getZ() {
        return this.getBlockPos().getZ();
    }
}
