package jp.ngt.rtm.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 分岐レール 1 ブロックの値 */
public class TileEntityLargeRailSwitchBase extends TileEntityLargeRailBase {

    /** 先に作って後から置く */
    public TileEntityLargeRailSwitchBase() {
        this(BlockPos.ZERO, RTMRailBlocks.LARGE_RAIL_SWITCH_BASE.get().defaultBlockState());
    }

    public TileEntityLargeRailSwitchBase(BlockPos pos, BlockState state) {
        super(RTMRailBlockEntities.LARGE_RAIL_SWITCH_BASE.get(), pos, state);
    }
}
