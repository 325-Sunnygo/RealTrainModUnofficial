package jp.ngt.mccompat.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

/** 旧 TileEntityCommandBlock */
@SuppressWarnings("unused")
public final class TileEntityCommandBlock {
    public final CommandBlockEntity blockEntity;

    public TileEntityCommandBlock(CommandBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    /** getCommandBlockLogic */
    public CommandBlockLogic func_145993_a() { return new CommandBlockLogic(this.blockEntity.getCommandBlock()); }
    public CommandBlockLogic getCommandBlockLogic() { return this.func_145993_a(); }

    /** getPos */
    public BlockPos func_174877_v() { return this.blockEntity.getBlockPos(); }

    /** 1.12.2 の動力・自動・条件 */
    public void func_184250_a(boolean powered) { this.blockEntity.setPowered(powered); }
    public boolean func_184255_d() { return this.blockEntity.isPowered(); }
    public boolean func_184254_e() { return this.blockEntity.isAutomatic(); }
    public void func_184253_b(boolean auto) { this.blockEntity.setAutomatic(auto); }
    public boolean func_184256_g() { return this.blockEntity.wasConditionMet(); }
    public boolean func_184249_c() { return this.blockEntity.markConditionMet(); }
    public Object func_184251_i() { return this.blockEntity.getMode(); }
    public boolean func_184258_j() { return this.blockEntity.isConditional(); }

    @Override
    public String toString() { return "TileEntityCommandBlock" + this.blockEntity.getBlockPos(); }
}
