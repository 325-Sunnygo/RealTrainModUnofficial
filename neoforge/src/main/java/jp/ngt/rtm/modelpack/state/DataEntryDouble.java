package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/** 小数 */
public final class DataEntryDouble extends DataEntry<Double> {
    public DataEntryDouble(Double value, int flag) {
        super(value, flag);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.data = nbt.getDouble("Data");
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Type", this.getType().key);
        nbt.putDouble("Data", this.data);
    }

    @Override
    public DataType getType() {
        return DataType.DOUBLE;
    }
}
