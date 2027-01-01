package jp.ngt.ngtlib.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** 範囲のブロックを写す・消す・置く */
public final class NGTOUtil {
    public NGTOUtil() {
    }

    public static NGTObject copyBlocks(Object world, int x, int y, int z, int width, int height, int depth) {
        List<BlockSet> list = new ArrayList<>(width * height * depth);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (int k = 0; k < depth; k++) list.add(BlockSet.getBlockSet(world, x + i, y + j, z + k, false));
            }
        }
        return NGTObject.createNGTO(list, width, height, depth, x, y, z);
    }

    public static void deleteBlocks(Object world, int x, int y, int z, int width, int height, int depth, int flag) {
        Level level = BlockUtil.toLevel(world);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                for (int k = 0; k < depth; k++) level.setBlock(new BlockPos(x + i, y + j, z + k), Blocks.AIR.defaultBlockState(), flag);
            }
        }
    }

    public static void setBlocks(Object world, int x, int y, int z, NGTObject ngto, int flag) {
        Level level = BlockUtil.toLevel(world);
        int index = 0;
        for (int i = 0; i < ngto.xSize; i++) {
            for (int j = 0; j < ngto.ySize; j++) {
                for (int k = 0; k < ngto.zSize; k++) setBlock(level, new BlockPos(x + i, y + j, z + k), ngto.blockList.get(index++), flag);
            }
        }
    }

    /** 葉は枯れないようにする (本家) */
    public static void setBlock(Level level, BlockPos pos, BlockSet set, int flag) {
        BlockState state = set.state.hasProperty(LeavesBlock.PERSISTENT) ? set.state.setValue(LeavesBlock.PERSISTENT, true) : set.state;
        jp.ngt.mccompat.LegacyBlockNames.place(level, pos, state, flag);
        BlockEntity tile = level.getBlockEntity(pos);
        if (tile == null) return;
        place(tile, set.nbt, level);
        tile.setChanged();
        if (tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object) object.registerWiring();
    }

    /** NBT を読ませて位置を今の所へ直す */
    public static void place(BlockEntity tile, CompoundTag nbt, Level level) {
        BlockPos pos = tile.getBlockPos();
        int x = 0, y = 0, z = 0;
        if (nbt != null) {
            x = nbt.getInt("x");
            y = nbt.getInt("y");
            z = nbt.getInt("z");
            CompoundTag copy = nbt.copy();
            copy.putInt("x", pos.getX());
            copy.putInt("y", pos.getY());
            copy.putInt("z", pos.getZ());
            if (tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object) object.loadLegacy(copy);
            else tile.loadWithComponents(copy, level.registryAccess());
        }
        if (tile instanceof TileEntityCustom custom) custom.setPos(pos.getX(), pos.getY(), pos.getZ(), x, y, z);
    }
}
