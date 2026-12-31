package jp.ngt.rtm.modelpack.state;

import jp.ngt.ngtlib.math.Vec3;
import net.minecraft.nbt.CompoundTag;

/** ベクトル */
public final class DataEntryVec extends DataEntry<Vec3> {
    public DataEntryVec(Vec3 value, int flag) {
        super(value, flag);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        this.data = fromString(nbt.getString("Data"));
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Data", this.toString());
        nbt.putString("Type", this.getType().key);
    }

    @Override
    public DataType getType() {
        return DataType.VEC;
    }

    @Override
    public String toString() {
        return toString(this.data);
    }

    static String toString(Vec3 vec) {
        return vec.getX() + " " + vec.getY() + " " + vec.getZ();
    }

    public static Vec3 fromString(String s) {
        String[] sa = s.trim().split("\\s+");
        if (sa.length != 3) {
            throw new IllegalArgumentException("Vec requires exactly three components");
        }
        return new Vec3(Double.parseDouble(sa[0]), Double.parseDouble(sa[1]), Double.parseDouble(sa[2]));
    }
}
