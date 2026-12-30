package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** 本家 DataEntry: DataMap の値 1 つ。型と保存・同期のフラグを持つ */
public abstract class DataEntry<T> {
    protected T data;
    public final int flag;

    protected DataEntry(T value, int flag) {
        this.data = value;
        this.flag = flag;
    }

    public abstract void readFromNBT(CompoundTag nbt);

    public abstract void writeToNBT(CompoundTag nbt);

    public abstract DataType getType();

    public String getTypeName() {
        return this.getType().key;
    }

    public T get() {
        return this.data;
    }

    @Override
    public String toString() {
        return String.valueOf(this.data);
    }

    /** 型も値も同じか */
    boolean sameAs(DataEntry<?> other) {
        return other != null && other.getClass() == this.getClass()
            && other.getTypeName().equals(this.getTypeName()) && other.toString().equals(this.toString());
    }

    /** 型名と文字列から作る。知らない型は null、読めない値は例外 */
    public static DataEntry<?> getEntry(String type, String data, int flag) {
        DataType listElementType = DataEntryList.elementTypeFromTypeName(type);
        if (listElementType != null) {
            return DataEntryList.fromString(data, listElementType, flag);
        }
        DataType dataType = DataType.getType(type);
        if (dataType == null) {
            return null;
        }
        boolean empty = data.isEmpty();
        return switch (dataType) {
            case INT -> new DataEntryInt(empty ? 0 : Integer.parseInt(data), flag);
            case DOUBLE -> new DataEntryDouble(empty ? 0.0D : Double.parseDouble(data), flag);
            case BOOLEAN -> new DataEntryBoolean(Boolean.parseBoolean(data), flag);
            case STRING -> new DataEntryString(data, flag);
            case VEC -> new DataEntryVec(empty ? jp.ngt.ngtlib.math.Vec3.ZERO : DataEntryVec.fromString(data), flag);
            case HEX -> new DataEntryHex(empty ? 0 : DataEntryHex.decode(data), flag);
            case LIST -> DataEntryList.fromString(data, DataType.STRING, flag);
        };
    }

    /** DataList の 1 要素から作る。前の版の "Value" / "Values" も読む。読めなければ null */
    public static DataEntry<?> fromNBT(CompoundTag nbt, int flag) {
        String type = nbt.getString("Type");
        try {
            if (nbt.getBoolean(DataEntryUntyped.KEY)) {
                return new DataEntryUntyped(nbt.getString("Data"), flag);
            }
            if (!nbt.contains("Data")) {
                if (nbt.contains("Values", Tag.TAG_LIST)) {
                    java.util.List<String> values = new java.util.ArrayList<>();
                    nbt.getList("Values", Tag.TAG_STRING).forEach(value -> values.add(value.getAsString()));
                    return DataEntryList.fromValues(DataType.STRING, values, flag);
                }
                if (nbt.contains("Value", Tag.TAG_STRING)) {
                    return getEntry(type, nbt.getString("Value"), flag);
                }
            }
            DataEntry<?> entry = getEntry(type, "", flag);
            if (entry != null) {
                entry.readFromNBT(nbt);
            }
            return entry;
        } catch (RuntimeException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[DataMap] Invalid NBT : %s", nbt);
            return null;
        }
    }
}
