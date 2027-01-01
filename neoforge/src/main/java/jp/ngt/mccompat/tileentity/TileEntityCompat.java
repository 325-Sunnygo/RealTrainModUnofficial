package jp.ngt.mccompat.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 旧 TileEntity */
public final class TileEntityCompat {

    /** worldObj */
    public static jp.ngt.mccompat.WorldCompat field_145850_b(Object tile) {
        if (tile instanceof net.minecraft.world.level.block.entity.BlockEntity be && be.getLevel() != null) {
            return new jp.ngt.mccompat.WorldCompat(be.getLevel());
        }
        return null;
    }

    /** xCoord */
    public static int field_145851_c(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getX() : 0;
    }

    /** yCoord */
    public static int field_145848_d(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getY() : 0;
    }

    /** zCoord */
    public static int field_145849_e(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getZ() : 0;
    }

    private TileEntityCompat() {
    }

    /** 置く前でも読み書きできる */
    public static HolderLookup.Provider registries(BlockEntity tile) {
        return tile.getLevel() != null ? tile.getLevel().registryAccess()
            : net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
    }

    /** 位置だけ変える。world.setTileEntity は先に作った物をその位置へ移す */
    public static void moveTo(BlockEntity tile, BlockPos pos) {
        if (!tile.getBlockPos().equals(pos)) {
            ((com.portofino.realtrainmodunofficial.mixin.BlockEntityPositionAccessor) tile).rtmu$setWorldPosition(pos.immutable());
            if (tile instanceof LegacyTile legacy) {
                legacy.onPositionChanged();
            }
        }
    }

    public static void setTile(Level level, BlockPos pos, BlockEntity tile) {
        if (tile != null) {
            moveTo(tile, pos);
            if (tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object) {
                object.takeBlockMeta(level.getBlockEntity(pos));
            }
            level.setBlockEntity(tile);
        }
    }

    static void read(BlockEntity tile, CompoundTag tag) {
        if (tag != null) {
            tile.loadWithComponents(tag, registries(tile));
        }
    }

    /** readFromNBT */
    public static void func_145839_a(Object tileObj, Object nbt) {
        if (!(tileObj instanceof BlockEntity tile)) {
            return;
        }
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag == null) {
            return;
        }
        if (tile.getLevel() == null && tag.contains("x") && tag.contains("y") && tag.contains("z")) {
            moveTo(tile, new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")));
        }
        if (tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object) {
            object.func_145839_a(tag);
            return;
        }
        read(tile, tag);
        tile.setChanged();
    }

    /** writeToNBT */
    public static Object func_145841_b(Object tileObj, Object nbt) {
        if (!(tileObj instanceof BlockEntity tile)) {
            return nbt;
        }
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag == null) {
            return nbt;
        }
        tag.merge(tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object
            ? object.saveLegacy() : tile.saveWithFullMetadata(registries(tile)));
        return nbt;
    }
}
