package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** 架線柱・枠 */
public class BlockLinePole extends BlockOrnamentBase {
    public BlockLinePole() {
        super(InstalledObjectCategory.OVERHEAD_LINE_POLE, 2.0F, 10.0F);
    }

    public static boolean isConnected(Object world, int x, int y, int z, int type) {
        if (type != 0 && type != 1 && type != 2) {
            return true;
        }
        BlockGetter level = BlockUtil.toLevel(world);
        if (level == null) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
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
        return !state.isAir() && state.getFluidState().isEmpty();
    }
}
