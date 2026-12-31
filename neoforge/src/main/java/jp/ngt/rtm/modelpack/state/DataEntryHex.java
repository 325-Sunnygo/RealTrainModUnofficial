package jp.ngt.rtm.modelpack.state;

/** 16 進数 */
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

    /** 0xffffffff まで読む */
    static int decode(String s) {
        long value = Long.decode(s);
        if (value < Integer.MIN_VALUE || value > 0xFFFFFFFFL) {
            throw new NumberFormatException(s);
        }
        return (int) value;
    }
}
