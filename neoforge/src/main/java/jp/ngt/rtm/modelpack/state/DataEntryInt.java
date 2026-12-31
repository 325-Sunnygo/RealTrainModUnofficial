package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/** 整数 */
public class DataEntryInt extends DataEntry<Integer> {
    public DataEntryInt(Integer value, int flag) {
        super(value, flag);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.data = nbt.getInt("Data");
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Type", this.getType().key);
        nbt.putInt("Data", this.data);
    }

    @Override
    public DataType getType() {
        return DataType.INT;
    }
}
