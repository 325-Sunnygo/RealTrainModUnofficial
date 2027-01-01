package jp.ngt.ngtlib.block;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 1 マスのブロックと NBT。y が負なら位置は無い */
public class BlockSet implements Comparable<BlockSet> {
    public static final BlockSet AIR = new BlockSet(Blocks.AIR, 0);

    public final int x, y, z;
    public final Block block;
    public final byte metadata;
    public final CompoundTag nbt;
    public final BlockState state;

    public BlockSet(Block block, int meta) {
        this(0, -1, 0, block, meta, null);
    }

    public BlockSet(Block block, int meta, Object nbt) {
        this(0, -1, 0, block, meta, nbt);
    }

    public BlockSet(int x, int y, int z, Block block, int meta) {
        this(x, y, z, block, meta, null);
    }

    public BlockSet(int x, int y, int z, Block block, int meta, Object nbt) {
        this(x, y, z, block, meta, NBTTagCompound.unwrap(nbt), jp.ngt.mccompat.init.Blocks.stateFor(block, meta));
    }

    public BlockSet(BlockState state, CompoundTag nbt) {
        this(0, -1, 0, state, nbt);
    }

    public BlockSet(int x, int y, int z, BlockState state, CompoundTag nbt) {
        this(x, y, z, state == null ? Blocks.AIR : state.getBlock(), state == null ? 0 : jp.ngt.mccompat.init.Blocks.metaOf(state), nbt, state);
    }

    public BlockSet(int x, int y, int z, Block block, int meta, CompoundTag nbt, BlockState state) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.block = block == null ? Blocks.AIR : block;
        this.metadata = (byte) meta;
        this.nbt = nbt;
        this.state = state == null ? this.block.defaultBlockState() : state;
    }

    public BlockState getState() {
        return this.state;
    }

    public BlockState toBlockState() {
        return this.state;
    }

    /** Map のキーにする。位置は消える */
    public BlockSet asKey() {
        return this.y < 0 ? this : this.setNBT(this.nbt);
    }

    public boolean hasNBT() {
        return this.nbt != null;
    }

    public BlockSet setNBT(Object nbt) {
        return new BlockSet(0, -1, 0, this.block, this.metadata, NBTTagCompound.unwrap(nbt), this.state);
    }

    /** 位置は保存しない */
    public NBTTagCompound writeToNBT() {
        return new NBTTagCompound(this.save());
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Block", jp.ngt.mccompat.LegacyBlockNames.name(this.block));
        tag.putByte("Meta", this.metadata);
        tag.put("State", NbtUtils.writeBlockState(this.state));
        if (this.nbt != null) tag.put("TagData", this.nbt);
        return tag;
    }

    public static BlockSet readFromNBT(Object nbt) {
        CompoundTag tag = NBTTagCompound.unwrap(nbt);
        CompoundTag data = tag.contains("TagData") ? tag.getCompound("TagData") : null;
        int meta = tag.contains("Meta", Tag.TAG_INT) ? tag.getInt("Meta") : tag.getByte("Meta");
        BlockState state = tag.contains("State")
            ? NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("State"))
            : LegacyBlockStates.toState(tag.getString("Block"), meta);
        return state.isAir() ? AIR : new BlockSet(0, -1, 0, state.getBlock(), meta, data, state);
    }

    @Override
    public int hashCode() {
        return this.block.hashCode();
    }

    /** NBT が無ければどの NBT とも同じ (本家) */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BlockSet set) || this.state != set.state || this.metadata != set.metadata) return false;
        if (this.nbt != null && set.nbt != null && !this.nbt.equals(set.nbt)) return false;
        return this.y < 0 && set.y < 0 || this.x == set.x && this.y == set.y && this.z == set.z;
    }

    @Override
    public String toString() {
        return "BlockSet[" + this.state + "]";
    }

    @Override
    public int compareTo(BlockSet other) {
        int order = Integer.compare(BuiltInRegistries.BLOCK.getId(this.block), BuiltInRegistries.BLOCK.getId(other.block));
        return order != 0 ? order : Byte.compare(this.metadata, other.metadata);
    }

    public static BlockSet toBlockSet(BlockPos pos) {
        return new BlockSet(pos.getX(), pos.getY(), pos.getZ(), null, 0);
    }

    public BlockPos toBlockPos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    public static BlockSet getBlockSet(Object world, int x, int y, int z, boolean savePos) {
        Level level = BlockUtil.toLevel(world);
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = jp.ngt.mccompat.LegacyBlockNames.view(level, pos);
        BlockEntity tile = level.getBlockEntity(pos);
        CompoundTag tag = tile == null ? null : tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object
            ? object.saveLegacy() : tile.saveWithFullMetadata(level.registryAccess());
        return new BlockSet(savePos ? x : 0, savePos ? y : -1, savePos ? z : 0, state, tag);
    }
}
