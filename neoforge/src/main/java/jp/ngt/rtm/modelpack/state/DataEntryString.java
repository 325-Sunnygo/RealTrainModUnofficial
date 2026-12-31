package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/** 文字列 */
public class DataEntryString extends DataEntry<String> {
    public DataEntryString(String value, int flag) {
        super(value, flag);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.data = nbt.getString("Data");
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Type", this.getType().key);
        nbt.putString("Data", this.data);
    }

    @Override
    public DataType getType() {
        return DataType.STRING;
    }
}
