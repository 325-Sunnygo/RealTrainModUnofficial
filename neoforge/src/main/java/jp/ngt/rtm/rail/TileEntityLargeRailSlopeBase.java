package jp.ngt.rtm.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 坂レール 1 ブロックの値 */
public class TileEntityLargeRailSlopeBase extends TileEntityLargeRailBase {

    /** 先に作って後から置く */
    public TileEntityLargeRailSlopeBase() {
        this(BlockPos.ZERO, RTMRailBlocks.LARGE_RAIL_SLOPE_BASE.get().defaultBlockState());
    }

    public TileEntityLargeRailSlopeBase(BlockPos pos, BlockState state) {
        super(RTMRailBlockEntities.LARGE_RAIL_SLOPE_BASE.get(), pos, state);
    }
}
