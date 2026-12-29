package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/**
 * 1.7.10 / KaizPatchX 互換 型付き DataEntry。
 */
public class DataEntry<T> {
    public final DataType type;
    public final T data;
    public final int flag;

    public DataEntry(DataType type, T data, int flag) {
        this.type = type == null ? DataType.STRING : type;
        this.data = data;
        this.flag = flag;
    }

    public T get() {
        return this.data;
    }

    public DataType getType() {
        return this.type;
    }

    public void writeToNBT(CompoundTag nbt, String key) {
        if (nbt == null || key == null) return;
        CompoundTag entryTag = new CompoundTag();
        entryTag.putString("Type", this.type.key);
        entryTag.putInt("Flag", this.flag);
        switch (this.type) {
            case INT -> entryTag.putInt("Value", this.data instanceof Number n ? n.intValue() : 0);
            case DOUBLE -> entryTag.putDouble("Value", this.data instanceof Number n ? n.doubleValue() : 0.0D);
            case BOOLEAN -> entryTag.putBoolean("Value", this.data instanceof Boolean b && b);
            case HEX -> entryTag.putInt("Value", this.data instanceof Number n ? n.intValue() : 0);
            case VEC -> {
                if (this.data instanceof jp.ngt.ngtlib.math.Vec3 v) {
                    entryTag.putDouble("X", v.getX());
                    entryTag.putDouble("Y", v.getY());
                    entryTag.putDouble("Z", v.getZ());
                }
            }
            default -> entryTag.putString("Value", this.data == null ? "" : String.valueOf(this.data));
        }
        nbt.put(key, entryTag);
    }

    public enum DataType {
        INT("Int"),
        DOUBLE("Double"),
        BOOLEAN("Boolean"),
        STRING("String"),
        VEC("Vec"),
        HEX("Hex");

        public final String key;

        DataType(String key) {
            this.key = key;
        }

        public static DataType fromKey(String key) {
            if (key == null) return STRING;
            for (DataType dt : values()) {
                if (dt.key.equalsIgnoreCase(key)) return dt;
            }
            return STRING;
        }
    }
}
