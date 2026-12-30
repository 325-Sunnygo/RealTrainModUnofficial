package jp.ngt.rtm.modelpack.state;

import net.minecraft.nbt.CompoundTag;

/** 型を残していなかった前の版の保存データ。書き直されるまでは、読む側の型に合わせて答える */
final class DataEntryUntyped extends DataEntryString {
    static final String KEY = "Untyped";

    DataEntryUntyped(String value, int flag) {
        super(value, flag);
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        super.writeToNBT(nbt);
        nbt.putBoolean(KEY, true);
    }

    double number() {
        if ("true".equalsIgnoreCase(this.data)) {
            return 1.0D;
        }
        try {
            return Double.parseDouble(this.data.trim());
        } catch (NumberFormatException e) {
            try {
                return DataEntryHex.decode(this.data.trim());
            } catch (NumberFormatException e2) {
                return 0.0D;
            }
        }
    }

    boolean bool() {
        return "true".equalsIgnoreCase(this.data) || "1".equals(this.data);
    }

    jp.ngt.ngtlib.math.Vec3 vec() {
        try {
            return DataEntryVec.fromString(this.data);
        } catch (IllegalArgumentException e) {
            return jp.ngt.ngtlib.math.Vec3.ZERO;
        }
    }

    java.util.List<Object> list() {
        return this.data.isEmpty() ? java.util.List.of() : java.util.List.of((Object[]) this.data.split("\\|", -1));
    }
}
