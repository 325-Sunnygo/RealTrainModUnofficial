package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/** 真偽値 */
public final class DataEntryBoolean extends DataEntry<Boolean> {
    public DataEntryBoolean(Boolean value, int flag) {
        super(value, flag);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.data = nbt.getBoolean("Data");
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Type", this.getType().key);
        nbt.putBoolean("Data", this.data);
    }

    @Override
    public DataType getType() {
        return DataType.BOOLEAN;
    }
}
