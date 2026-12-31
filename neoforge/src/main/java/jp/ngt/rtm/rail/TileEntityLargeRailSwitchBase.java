package jp.ngt.rtm.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 分岐レール 1 ブロックの値 */
public class TileEntityLargeRailSwitchBase extends TileEntityLargeRailBase {

    public TileEntityLargeRailSwitchBase(BlockPos pos, BlockState state) {
        super(RTMRailBlockEntities.LARGE_RAIL_SWITCH_BASE.get(), pos, state);
    }
}
