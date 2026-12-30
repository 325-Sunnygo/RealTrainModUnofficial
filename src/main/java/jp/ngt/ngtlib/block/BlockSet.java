package jp.ngt.ngtlib.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** jp.ngt.ngtlib.block.BlockSet 1.21 */
public class BlockSet implements Comparable<BlockSet> {
    public static final BlockSet AIR = new BlockSet(Blocks.AIR, 0);

    public final int x;
    public final int y;
    public final int z;
    public final Block block;
    public final byte metadata;
    public final CompoundTag nbt;
    /** Remaster : state */
    public final BlockState state;

    public BlockSet(Block block, int meta) {
        this(0, -1, 0, block, meta, null, block == null ? null : block.defaultBlockState());
    }

    public BlockSet(Block block, int meta, Object nbt) {
        this(0, -1, 0, block, meta, jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt),
                block == null ? null : block.defaultBlockState());
    }

    public BlockSet(int x, int y, int z, Block block, int meta) {
        this(x, y, z, block, meta, null, block == null ? null : block.defaultBlockState());
    }

    public BlockSet(int x, int y, int z, BlockState state, CompoundTag nbt) {
        this(x, y, z, state == null ? Blocks.AIR : state.getBlock(), 0, nbt, state);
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

    /** asKey: coordinates forinstance (y=-1 coordinates ) */
    public BlockSet asKey() {
        return new BlockSet(0, -1, 0, this.block, this.metadata, this.nbt, this.state);
    }

    public boolean hasNBT() {
        return this.nbt != null;
    }

    /** setNBT: NBT new BlockSet return ( ) */
    public BlockSet setNBT(CompoundTag nbt) {
        return new BlockSet(this.x, this.y, this.z, this.block, this.metadata, nbt, this.state);
    }

    /** BlockSet.writeToNBT */
    public jp.ngt.mccompat.nbt.NBTTagCompound writeToNBT() {
        return new jp.ngt.mccompat.nbt.NBTTagCompound(writeToVanillaNBT());
    }

    /** Java tag for */
    public CompoundTag writeToVanillaNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("X", this.x);
        tag.putInt("Y", this.y);
        tag.putInt("Z", this.z);
        tag.putString("Block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
        tag.put("State", net.minecraft.nbt.NbtUtils.writeBlockState(this.state));
        if (this.nbt != null) {
            tag.put("NBT", this.nbt);
        }
        return tag;
    }

    public static BlockSet readFromNBT(CompoundTag tag, net.minecraft.core.HolderGetter<Block> blocks) {
        BlockState state = net.minecraft.nbt.NbtUtils.readBlockState(blocks, tag.getCompound("State"));
        CompoundTag nbt = tag.contains("NBT") ? tag.getCompound("NBT") : null;
        return new BlockSet(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"), state, nbt);
    }

    @Override
    public int hashCode() {
        return this.state.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof BlockSet other)) {
            return false;
        }
        return this.state == other.state;
    }

    @Override
    public String toString() {
        return "BlockSet[" + BuiltInRegistries.BLOCK.getKey(this.block) + "]";
    }

    @Override
    public int compareTo(BlockSet other) {
        int order = Integer.compare(BuiltInRegistries.BLOCK.getId(this.block), BuiltInRegistries.BLOCK.getId(other.block));
        return order != 0 ? order : Byte.compare(this.metadata, other.metadata);
    }

    /** (1.12.2) */
    public static BlockSet toBlockSet(net.minecraft.core.BlockPos pos) {
        return new BlockSet(pos.getX(), pos.getY(), pos.getZ(), null, 0);
    }

    public net.minecraft.core.BlockPos toBlockPos() {
        return new net.minecraft.core.BlockPos(this.x, this.y, this.z);
    }

    public BlockState toBlockState() {
        return this.metadata != 0 && this.state == this.block.defaultBlockState()
            ? jp.ngt.mccompat.init.Blocks.stateFor(this.block, this.metadata) : this.state;
    }

    public static BlockSet getBlockSet(Object world, int x, int y, int z, boolean savePos) {
        net.minecraft.world.level.Level level = BlockUtil.toLevel(world);
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        net.minecraft.world.level.block.entity.BlockEntity tile = level.getBlockEntity(pos);
        CompoundTag tag = tile == null ? null : tile.saveWithFullMetadata(level.registryAccess());
        return new BlockSet(savePos ? x : 0, savePos ? y : -1, savePos ? z : 0, state.getBlock(),
            jp.ngt.mccompat.init.Blocks.metaOf(state), tag, state);
    }
}
