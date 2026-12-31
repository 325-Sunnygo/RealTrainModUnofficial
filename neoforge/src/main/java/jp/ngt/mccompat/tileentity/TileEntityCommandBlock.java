package jp.ngt.mccompat.tileentity;

import net.minecraft.world.level.block.entity.CommandBlockEntity;

/** 旧 TileEntityCommandBlock */
@SuppressWarnings("unused")
public final class TileEntityCommandBlock {

    public final CommandBlockEntity blockEntity;

    public TileEntityCommandBlock(CommandBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    /** getCommandBlockLogic */
    public CommandBlockLogic func_145993_a() {
        return new CommandBlockLogic(this.blockEntity.getCommandBlock().getCommand());
    }

    public CommandBlockLogic getCommandBlockLogic() {
        return this.func_145993_a();
    }

    /** getPos */
    public net.minecraft.core.BlockPos func_174877_v() {
        return this.blockEntity.getBlockPos();
    }

    @Override
    public String toString() {
        return "TileEntityCommandBlock" + this.blockEntity.getBlockPos();
    }
}
