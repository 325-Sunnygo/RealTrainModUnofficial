package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class BlockScaffold {

    private static BlockGetter unwrapWorld(Object world) {
        if (world instanceof BlockGetter bg) return bg;
        if (world instanceof jp.ngt.mccompat.WorldCompat wc) return wc.getLevel();
        return null;
    }

    public static byte getConnectionType(Object world, int x, int y, int z, Object tile) {
        return getConnectionType(unwrapWorld(world), x, y, z, tile);
    }

    public static byte getConnectionType(Object world, int x, int y, int z, int dir) {
        return getConnectionType(unwrapWorld(world), x, y, z, dir);
    }

    public static byte getConnectionType(Object world, int x, int y, int z) {
        return getConnectionType(unwrapWorld(world), x, y, z);
    }

    public static byte getConnectionType(BlockGetter level, int x, int y, int z, Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be && be.getCategory() == InstalledObjectCategory.STAIR) {
            return getConnectionType(level, x, y, z, be.getDir());
        }
        return getConnectionType(level, x, y, z);
    }

    public static byte getConnectionType(BlockGetter level, int x, int y, int z) {
        if (level == null) return 0;
        BlockPos pos = new BlockPos(x, y, z);
        InstalledObjectCategory category = categoryAt(level, pos);
        if (category == InstalledObjectCategory.SCAFFOLD) {
            int d2 = dirAt(level, pos);
            return (byte) ((d2 == 0 || d2 == 2) ? 1 : 2);
        }
        if (category == InstalledObjectCategory.STAIR || categoryAt(level, pos.below()) == InstalledObjectCategory.STAIR) {
            return 3;
        }
        return isOpaqueCube(level, pos) || isOpaqueCube(level, pos.below()) ? (byte) 4 : 0;
    }

    /** :0 / (Z ):1 / (X ):2 / :3 / :4 */
    public static byte getConnectionType(BlockGetter level, int x, int y, int z, int dir) {
        if (level == null) {
            return 0;
        }
        BlockPos pos = new BlockPos(x, y, z);
        InstalledObjectCategory category = categoryAt(level, pos);
        if (category == InstalledObjectCategory.SCAFFOLD) {
            int d2 = dirAt(level, pos);
            return (byte) ((d2 == 0 || d2 == 2) ? 1 : 2);
        }
        if (category == InstalledObjectCategory.STAIR) {
            return stairFlag(level, pos, dir);
        }
        // Legacy behavior.
        if (categoryAt(level, pos.below()) == InstalledObjectCategory.STAIR) {
            return stairFlag(level, pos.below(), dir);
        }
        return isOpaqueCube(level, pos) ? (byte) 4 : (byte) 0;
    }

    private static byte stairFlag(BlockGetter level, BlockPos pos, int dir) {
        int d2 = dirAt(level, pos);
        // Legacy behavior.
        boolean flag = dir == 1 ? (d2 == 0 || d2 == 2) : (d2 == 1 || d2 == 3);
        return (byte) (flag ? 3 : 0);
    }

    /** 1.7.10 Block.isOpaqueCube */
    static boolean isOpaqueCube(BlockGetter level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.canOcclude() && state.isSolidRender(level, pos);
    }

    private static InstalledObjectCategory categoryAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be ? be.getCategory() : null;
    }

    /** ★ InstalledObjectBlockEntity.getDir() from */
    public static int dirAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be ? be.getDir() : 0;
    }

    private BlockScaffold() {
    }
}
