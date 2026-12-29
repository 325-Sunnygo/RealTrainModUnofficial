package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class BlockScaffoldStairs {

    private static BlockGetter unwrapWorld(Object world) {
        if (world instanceof BlockGetter bg) return bg;
        if (world instanceof jp.ngt.mccompat.WorldCompat wc) return wc.getLevel();
        return null;
    }

    public static byte getConnectionType(Object world, int x, int y, int z, int dir) {
        return getConnectionType(unwrapWorld(world), x, y, z, dir);
    }

    /** :0 / (Z ):1 / (X ):2 / same :3 / :4 */
    public static byte getConnectionType(BlockGetter level, int x, int y, int z, int dir) {
        if (level == null) {
            return 0;
        }
        BlockPos pos = new BlockPos(x, y, z);
        InstalledObjectCategory category = categoryAt(level, pos);
        if (category == InstalledObjectCategory.SCAFFOLD) {
            int d2 = BlockScaffold.dirAt(level, pos);
            return (byte) ((d2 == 0 || d2 == 2) ? 1 : 2);
        }
        if (category == InstalledObjectCategory.STAIR) {
            return sameDir(level, pos, dir);
        }
        // Legacy behavior.
        if (categoryAt(level, pos.below()) == InstalledObjectCategory.STAIR) {
            return sameDir(level, pos.below(), dir);
        }
        if (categoryAt(level, pos.above()) == InstalledObjectCategory.STAIR) {
            return sameDir(level, pos.above(), dir);
        }
        return level.getBlockState(pos).isSolidRender(level, pos) ? (byte) 4 : (byte) 0;
    }

    private static byte sameDir(BlockGetter level, BlockPos pos, int dir) {
        return (byte) (BlockScaffold.dirAt(level, pos) == dir ? 3 : 0);
    }

    private static InstalledObjectCategory categoryAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be ? be.getCategory() : null;
    }

    private BlockScaffoldStairs() {
    }
}
