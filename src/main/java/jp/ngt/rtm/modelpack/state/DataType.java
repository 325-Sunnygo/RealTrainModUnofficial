package jp.ngt.rtm.modelpack.state;

/** 本家 DataType: DataMap の値の種類 */
public enum DataType {
    BOOLEAN("Boolean"),
    DOUBLE("Double"),
    INT("Int"),
    STRING("String"),
    VEC("Vec"),
    HEX("Hex"),
    LIST("List");

    private static final DataType[] VALUES = values();

    public final String key;

    DataType(String key) {
        this.key = key;
    }

    /** 名前は完全一致。知らない名前は null */
    public static DataType getType(String s) {
        for (DataType type : VALUES) {
            if (type.key.equals(s)) {
                return type;
            }
        }
        return null;
    }
}
