package jp.ngt.rtm.modelpack.state;

import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;

/** レールの種類と道床 (1.12.2) */
public class ResourceStateRail extends ResourceStateWithBlock {
    public static final float INIT_HEIGHT = 0.0625F;

    public float blockHeight = INIT_HEIGHT;
    public boolean autoSplit = true;

    public ResourceStateRail(ResourceType type, Object entity) {
        super(type, entity);
    }

    public static ResourceStateRail of(RailProperty property) {
        ResourceStateRail state = new ResourceStateRail(jp.ngt.rtm.RTMResource.RAIL, null);
        state.setResourceName(property.railModel);
        state.setBlock(property.block, property.blockMetadata);
        state.setHeight(property.blockHeight);
        state.autoSplit = property.autoSplit;
        return state;
    }

    /** 敷く時の形 */
    public RailProperty toProperty() {
        return new RailProperty(this.getResourceName(), this.block, this.meta, this.blockHeight, this.autoSplit);
    }

    public void setHeight(float par1) {
        this.blockHeight = par1 <= 0.0F ? INIT_HEIGHT : par1;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        this.setHeight(nbt.getFloat("BlockHeight"));
        this.autoSplit = !nbt.contains("AutoSplit") || nbt.getBoolean("AutoSplit");
    }

    @Override
    public CompoundTag writeToNBT(boolean all) {
        CompoundTag nbt = super.writeToNBT(all);
        nbt.putFloat("BlockHeight", this.blockHeight);
        nbt.putBoolean("AutoSplit", this.autoSplit);
        return nbt;
    }

    @Override
    public void setResourceToDefault() {
        super.setResourceToDefault();
        this.setBlock(Blocks.GRAVEL, 0);
        this.setHeight(INIT_HEIGHT);
        this.autoSplit = true;
    }
}
