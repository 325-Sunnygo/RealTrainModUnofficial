package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** jp.ngt.rtm.block.BlockLinePole scriptcompatibility */
public final class BlockLinePole {

    private BlockLinePole() {
    }

    /** BlockLinePole.isConnected coordinates return */
    public static boolean isConnected(Object world, int x, int y, int z, int type) {
        if (type != 0 && type != 1 && type != 2) {
            return true;
        }
        if (!(world instanceof BlockGetter level)) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        // Legacy behavior.
        boolean isPole = false;
        if (level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            InstalledObjectCategory category = be.getCategory();
            isPole = category == InstalledObjectCategory.OVERHEAD_LINE_POLE
                || category == InstalledObjectCategory.SIGNAL;
        }
        if (type == 0) {
            return isPole;
        }
        if (type == 1) {
            return isPole || state.isSolidRender(level, pos);
        }
        // type == 2
        return !state.isAir() && state.getFluidState().isEmpty();
    }
}
