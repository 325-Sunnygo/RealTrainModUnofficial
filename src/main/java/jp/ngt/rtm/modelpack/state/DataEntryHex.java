package jp.ngt.rtm.modelpack.state;

public final class DataEntryHex extends DataEntryInt {
    public DataEntryHex(Integer value, int flag) {
        super(value, flag);
    }

    @Override
    public DataType getType() {
        return DataType.HEX;
    }

    @Override
    public String toString() {
        return "0x" + Integer.toHexString(this.data);
    }

    /** Integer.decode と同じ。toString が出す 0xffffffff までの値も読む */
    static int decode(String s) {
        long value = Long.decode(s);
        if (value < Integer.MIN_VALUE || value > 0xFFFFFFFFL) {
            throw new NumberFormatException(s);
        }
        return (int) value;
    }
}
