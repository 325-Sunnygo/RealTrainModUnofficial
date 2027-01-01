package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.ngtlib.math.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;

/** 足場 */
public class BlockScaffold extends BlockOrnamentBase {
    public BlockScaffold() {
        super(InstalledObjectCategory.SCAFFOLD, 2.0F, 10.0F);
    }

    /** 歩く歩道の速さ */
    public static float getSpeed(Object world, int x, int y, int z) {
        return unwrapWorld(world).getBlockEntity(new BlockPos(x, y, z)) instanceof InstalledObjectBlockEntity tile && tile.getDefinition() != null
            ? tile.getDefinition().getConveyorSpeed() : 0.0F;
    }

    public static float getSpeed(Object world, Object pos) {
        BlockPos at = (BlockPos) pos;
        return getSpeed(world, at.getX(), at.getY(), at.getZ());
    }

    /** 動く歩道の中 */
    public Boolean isEntityInsideMaterial(Object world, Object pos, Object state, Object entity, double y, Object material, boolean head) {
        return getSpeed(world, pos) != 0.0F;
    }

    public static void addVecToEntity(Object target, Vec3 vec) {
        Entity entity = EntityCompatUtil.unwrapEntity(target);
        if (vec.length() > 0.0D && entity.isPushedByFluid()) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(vec.getX(), vec.getY(), vec.getZ()));
        }
    }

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
        if (categoryAt(level, pos.below()) == InstalledObjectCategory.STAIR) {
            return stairFlag(level, pos.below(), dir);
        }
        return isOpaqueCube(level, pos) ? (byte) 4 : (byte) 0;
    }

    private static byte stairFlag(BlockGetter level, BlockPos pos, int dir) {
        int d2 = dirAt(level, pos);
        boolean flag = dir == 1 ? (d2 == 0 || d2 == 2) : (d2 == 1 || d2 == 3);
        return (byte) (flag ? 3 : 0);
    }

    static boolean isOpaqueCube(BlockGetter level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.canOcclude() && state.isSolidRender(level, pos);
    }

    private static InstalledObjectCategory categoryAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be ? be.getCategory() : null;
    }

    public static int dirAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be ? be.getDir() : 0;
    }
}
