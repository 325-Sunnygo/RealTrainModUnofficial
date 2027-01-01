package jp.ngt.rtm.modelpack.state;

import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** モデルとブロックの組 (1.12.2) */
public class ResourceStateWithBlock extends ResourceState {
    public Block block = Blocks.AIR;
    public byte meta;
    public String unlocalizedName = Blocks.AIR.getDescriptionId();

    public ResourceStateWithBlock(ResourceType type, Object entity) {
        super(type, entity);
    }

    public void setBlock(Block par1, int par2) {
        this.block = par1;
        this.meta = (byte) par2;
        this.unlocalizedName = par1.getDescriptionId();
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.setBlock(RailProperty.getBlock(nbt.getString("BlockName")), nbt.getInt("BlockMetadata"));
    }

    @Override
    public CompoundTag writeToNBT(boolean all) {
        CompoundTag nbt = super.writeToNBT(all);
        nbt.putString("BlockName", BuiltInRegistries.BLOCK.getKey(this.block).toString());
        nbt.putByte("BlockMetadata", this.meta);
        return nbt;
    }

    public BlockState getBlockState() {
        return new RailProperty("", this.block, this.meta, 0.0F).blockState();
    }
}
