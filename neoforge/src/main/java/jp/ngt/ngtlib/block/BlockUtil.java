package jp.ngt.ngtlib.block;

import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.WorldCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** ブロックの読み書き */
@SuppressWarnings("unused")
public final class BlockUtil {
    public static final int[][] facing = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    public static final int[][] field_01 = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    public BlockUtil() {
    }

    public static Level toLevel(Object world) {
        if (world instanceof WorldCompat wc) {
            return wc.getLevel();
        }
        if (world instanceof Level l) {
            return l;
        }
        return null;
    }

    private static BlockPos pos(double x, double y, double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    public static boolean setBlock(Object world, double x, double y, double z, Object block, int meta, int flag) {
        return setBlock(world, pos(x, y, z), block, meta, flag);
    }

    public static boolean setBlock(Object world, BlockPos pos, Object block, int meta, int flag) {
        Level level = toLevel(world);
        return level != null && block instanceof Block b && jp.ngt.mccompat.LegacyBlockNames.place(level, pos, jp.ngt.mccompat.init.Blocks.stateFor(b, meta), flag);
    }

    public static boolean setAir(Object world, double x, double y, double z) {
        return setBlock(world, x, y, z, net.minecraft.world.level.block.Blocks.AIR, 0, 3);
    }

    public static BlockState getBlockState(Object world, double x, double y, double z) {
        Level level = toLevel(world);
        return level == null ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : jp.ngt.mccompat.LegacyBlockNames.view(level, pos(x, y, z));
    }

    public static Block getBlock(Object world, double x, double y, double z) {
        return jp.ngt.mccompat.init.Blocks.canonical(getBlockState(world, x, y, z).getBlock());
    }

    public static Block getBlock(Object world, BlockPos pos) {
        return getBlock(world, pos.getX(), pos.getY(), pos.getZ());
    }

    public static int getMetadata(Object world, double x, double y, double z) {
        return jp.ngt.mccompat.init.Blocks.metaOf(getBlockState(world, x, y, z));
    }

    public static int getMetadata(Object world, BlockPos pos) {
        return getMetadata(world, pos.getX(), pos.getY(), pos.getZ());
    }

    public static BlockEntity getTileEntity(Object world, double x, double y, double z) {
        return getTileEntity(world, pos(x, y, z));
    }

    public static BlockEntity getTileEntity(Object world, BlockPos pos) {
        Level level = toLevel(world);
        return level == null ? null : level.getBlockEntity(pos);
    }

    public static void markBlockForUpdate(Object world, int x, int y, int z) {
        markBlockForUpdate(world, new BlockPos(x, y, z));
    }

    public static void markBlockForUpdate(Object world, BlockPos pos) {
        Level level = toLevel(world);
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 2);
    }

    public static int[] toArray(BlockPos pos) {
        return new int[]{pos.getX(), pos.getY(), pos.getZ()};
    }

    public static MovingObjectPosition getMOPFromPlayer(Object player, double distance, boolean liquid) {
        Player p = PlayerCompat.unwrap(player);
        if (p == null) {
            return null;
        }
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(distance));
        HitResult hit = p.level().clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE,
                liquid ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, p));
        return MovingObjectPosition.of(hit);
    }

    public static Block[] getConnectedBlock(Object world, int x, int y, int z) {
        return new Block[]{
            getBlock(world, x + 1, y, z), getBlock(world, x - 1, y, z),
            getBlock(world, x, y + 1, z), getBlock(world, x, y - 1, z),
            getBlock(world, x, y, z + 1), getBlock(world, x, y, z - 1)};
    }

    public static Object[][] getConnectedBlockAndMetadata(Object world, int x, int y, int z) {
        return new Object[][]{
            {getBlock(world, x + 1, y, z), getMetadata(world, x + 1, y, z)},
            {getBlock(world, x - 1, y, z), getMetadata(world, x - 1, y, z)},
            {getBlock(world, x, y + 1, z), getMetadata(world, x, y + 1, z)},
            {getBlock(world, x, y - 1, z), getMetadata(world, x, y - 1, z)},
            {getBlock(world, x, y, z + 1), getMetadata(world, x, y, z + 1)},
            {getBlock(world, x, y, z - 1), getMetadata(world, x, y, z - 1)}};
    }

    /** blocks: ブロックの配列か、{ブロック, メタ} の配列。メタが -1 なら何でも */
    public static boolean[] isConnectedBlock(Object world, Object blocks, int x, int y, int z) {
        boolean[] connected = new boolean[6];
        int count = java.lang.reflect.Array.getLength(blocks);
        for (int i = 0; i < 6; i++) {
            BlockState state = getBlockState(world, x + field_01[i][0], y + field_01[i][1], z + field_01[i][2]);
            Block found = jp.ngt.mccompat.init.Blocks.canonical(state.getBlock());
            for (int j = 0; j < count && !connected[i]; j++) {
                Object entry = java.lang.reflect.Array.get(blocks, j);
                if (entry instanceof Object[] pair) {
                    int meta = ((Number) pair[1]).intValue();
                    connected[i] = pair[0] == found && (meta == -1 || meta == jp.ngt.mccompat.init.Blocks.metaOf(state));
                } else {
                    connected[i] = entry == found;
                }
            }
        }
        return connected;
    }

    public static boolean[] isConnectedSolid(Object world, int x, int y, int z) {
        Level level = toLevel(world);
        if (level == null) {
            return new boolean[6];
        }
        int[][] d = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        net.minecraft.core.Direction[] f = {
            net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST,
            net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.UP,
            net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH};
        boolean[] out = new boolean[6];
        for (int i = 0; i < 6; i++) {
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x + d[i][0], y + d[i][1], z + d[i][2]);
            out[i] = level.getBlockState(pos).isFaceSturdy(level, pos, f[i]);
        }
        return out;
    }

    public static int[] rotateBlockPos(byte rotation, int x, int y, int z) {
        if (rotation == 1) {
            return new int[]{-z, y, x};
        } else if (rotation == 2) {
            return new int[]{-x, y, -z};
        } else if (rotation == 3) {
            return new int[]{z, y, -x};
        }
        return new int[]{x, y, z};
    }

    public static java.util.List<int[]> getBlockList(Object world, int x, int y, int z, Object block, int range) {
        java.util.List<int[]> array = new java.util.ArrayList<>();
        int r2 = range * 2;
        for (int i0 = 0; i0 < r2; ++i0) {
            for (int i1 = 0; i1 < r2; ++i1) {
                for (int i2 = 0; i2 < r2; ++i2) {
                    int bx = x - range + i0, by = y - range + i1, bz = z - range + i2;
                    if (getBlock(world, bx, by, bz) == block && !(i0 == range && i1 == range && i2 == range)) {
                        array.add(new int[]{bx, by, bz});
                    }
                }
            }
        }
        return array;
    }

    public static boolean isAir(Object world, int x, int y, int z) {
        return toLevel(world).getBlockState(new net.minecraft.core.BlockPos(x, y, z)).isAir();
    }

    /** 1.12.2 */
    public static void playBlockBreakSound(Object world, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int meta) {
        net.minecraft.world.level.Level level = toLevel(world);
        net.minecraft.world.level.block.SoundType sound = jp.ngt.mccompat.init.Blocks.stateFor(block, meta).getSoundType();
        level.playSound(null, pos, sound.getBreakSound(), net.minecraft.sounds.SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
    }
}
