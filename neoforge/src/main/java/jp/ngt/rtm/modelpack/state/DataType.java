package jp.ngt.rtm.modelpack.state;

/** DataMap の型 */
public enum DataType {
    BOOLEAN("Boolean", Boolean.class),
    DOUBLE("Double", Double.class),
    INT("Int", Integer.class),
    STRING("String", String.class),
    VEC("Vec", jp.ngt.ngtlib.math.Vec3.class),
    HEX("Hex", null),
    LIST("List", java.util.List.class);

    public static final Companion Companion = new Companion();

    private static final DataType[] VALUES = values();

    public final String key;
    private final Class<?> klass;

    DataType(String key, Class<?> klass) {
        this.key = key;
        this.klass = klass;
    }

    /** 中身の型。HEX は null */
    public Class<?> getKlass() {
        return this.klass;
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

    /** 一覧の中身にできるか */
    public boolean isValidListElement() {
        return this != LIST;
    }

    public static java.util.List<DataType> getEntries() {
        return java.util.List.of(VALUES);
    }

    public static final class Companion {
        private Companion() {
        }

        public DataType getType(String s) {
            return DataType.getType(s);
        }
    }
}
