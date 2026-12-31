package jp.ngt.rtm.modelpack.state;

/** DataMap の型 */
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

    /** 知らなければ null */
    public static DataType getType(String s) {
        for (DataType type : VALUES) {
            if (type.key.equals(s)) {
                return type;
            }
        }
        return null;
    }
}
