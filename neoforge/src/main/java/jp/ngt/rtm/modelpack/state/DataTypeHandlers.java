package jp.ngt.rtm.modelpack.state;

import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;

import java.util.Arrays;
import java.util.List;

/** 型ごとの読み取りと検査 */
public final class DataTypeHandlers {
    public static final DataTypeHandlers INSTANCE = new DataTypeHandlers();

    public static final int MAX_LIST_ITEMS = 64;
    public static final int DEFAULT_MAX_LIST_ITEMS = 16;
    public static final int MAX_LIST_ELEMENT_LENGTH = 1024;

    private static final java.util.Map<DataType, DataTypeHandler> HANDLERS = new java.util.concurrent.ConcurrentHashMap<>();

    private DataTypeHandlers() {
    }

    public static DataTypeHandler get(DataType type) {
        return HANDLERS.computeIfAbsent(type, DataTypeHandler::new);
    }

    public static Object parseElementValue(DataType type, String raw) {
        return coerceElementValue(type, raw);
    }

    public static String defaultElementValue(DataType type) {
        return switch (type) {
            case INT -> "0";
            case HEX -> "0x0";
            case DOUBLE -> "0.0";
            case BOOLEAN -> "false";
            case STRING -> "";
            case VEC -> "0.0 0.0 0.0";
            case LIST -> throw new IllegalArgumentException("Nested lists are not supported");
        };
    }

    /** 読めなければ例外 */
    static DataEntry<?> parse(DataType type, String raw, DMInitValue definition, int flag) {
        return type == DataType.LIST
            ? DataEntryList.fromString(raw, DataEntryList.supportedElementType(definition.elementType), flag)
            : createElementEntry(type, raw, flag);
    }

    public static DataEntry<?> createDefault(DataType type, DMInitValue definition, int flag) {
        if (type == DataType.LIST && definition.values != null) {
            return DataEntryList.fromValues(DataEntryList.supportedElementType(definition.elementType),
                Arrays.asList(definition.values), flag);
        }
        if (type == DataType.BOOLEAN && definition.value == null) {
            return new DataEntryBoolean(false, flag);
        }
        return parse(type, definition.value == null && type != DataType.LIST ? "null" : definition.value, definition, flag);
    }

    public static DataTypeValidationResult parseAndValidate(DataType type, String raw, DMInitValue definition, int flag) {
        String error = validateConstraints(type, definition);
        if (error != null) {
            return new DataTypeValidationResult(null, error);
        }
        DataEntry<?> entry;
        try {
            entry = parse(type, raw, definition, flag);
        } catch (RuntimeException e) {
            return new DataTypeValidationResult(null, "Invalid " + type.key + " value");
        }
        error = validate(type, entry, definition, true);
        return new DataTypeValidationResult(error == null ? entry : null, error);
    }

    /** 問題なければ null */
    public static String validateEntry(DataType type, DataEntry<?> entry, DMInitValue definition) {
        String error = validateConstraints(type, definition);
        return error != null ? error : validate(type, entry, definition, false);
    }

    public static boolean validateCandidate(DataType type, Object candidate, DMInitValue definition) {
        if (candidate == null) {
            return false;
        }
        try {
            if (candidate instanceof DataEntry<?> entry) {
                return validateEntry(type, entry, definition) == null;
            }
            if (candidate instanceof String s) {
                return validateEntry(type, parse(type, s, definition, 0), definition) == null;
            }
            return validateConstraints(type, definition) == null && (type == DataType.LIST
                ? candidate instanceof List<?> list && validateList(list, definition, false) == null
                : validateValue(type, candidate, definition, false) == null);
        } catch (RuntimeException e) {
            return false;
        }
    }

    static String validate(DataType type, DataEntry<?> entry, DMInitValue definition, boolean suggestions) {
        if (entry.getType() != type) {
            return "Expected " + type.key + " value";
        }
        if (entry instanceof DataEntryList list) {
            return list.getElementType() == DataEntryList.supportedElementType(definition.elementType)
                ? validateList(list.get(), definition, suggestions) : "List element type does not match the definition";
        }
        return validateValue(type, entry.get(), definition, suggestions);
    }

    /** 定義と初期値の検査。問題なければ null */
    public static String validateDefinition(DataType type, DMInitValue definition) {
        String error = validateConstraints(type, definition);
        if (error != null) return error;
        try {
            return validate(type, createDefault(type, definition, 0), definition, false);
        } catch (RuntimeException broken) {
            return "Invalid " + type.key + " default value";
        }
    }

    static String validateConstraints(DataType type, DMInitValue definition) {
        if (type == DataType.LIST) {
            DataType elementType = DataEntryList.supportedElementType(definition.elementType);
            if (elementType == null) {
                return "Invalid List element type";
            }
            int min = minItems(definition);
            int max = maxItems(definition);
            if (min < 0 || max > MAX_LIST_ITEMS || min > max) {
                return "List item count constraints are invalid";
            }
            return validateConstraints(elementType, definition);
        }
        if (type == DataType.STRING) {
            String[] pattern = definition.pattern;
            return pattern != null && (pattern.length < 3 || pattern[0] == null || pattern[1] == null || pattern[2] == null)
                ? "String pattern must contain start, contains and end values" : null;
        }
        double[] range = definition.minmax;
        if (type == DataType.BOOLEAN || range == null) {
            return null;
        }
        return range.length < 2 || !Double.isFinite(range[0]) || !Double.isFinite(range[1]) || range[0] > range[1]
            ? type.key + " minmax must contain two finite values" : null;
    }

    static String validateList(List<?> values, DMInitValue definition, boolean suggestions) {
        if (values.size() < minItems(definition) || values.size() > maxItems(definition)) {
            return "List item count is outside the configured constraints";
        }
        DataType elementType = DataEntryList.supportedElementType(definition.elementType);
        for (int i = 0; i < values.size(); i++) {
            String error = validateValue(elementType, values.get(i), definition, suggestions);
            if (error != null) {
                return "List element " + i + ": " + error;
            }
            if (formatValue(elementType, values.get(i)).length() > MAX_LIST_ELEMENT_LENGTH) {
                return "List element " + i + " is too long";
            }
        }
        return null;
    }

    static String validateValue(DataType type, Object raw, DMInitValue definition, boolean suggestions) {
        Object value;
        try {
            value = coerceElementValue(type, raw);
        } catch (RuntimeException e) {
            return "Invalid " + type.key + " value";
        }
        double[] range = definition.minmax;
        if (value instanceof Number n && range != null && !(n.doubleValue() >= range[0] && n.doubleValue() <= range[1])) {
            return "Value is outside the configured range";
        }
        if (value instanceof Vec3 v && range != null) {
            for (double d : new double[]{v.getX(), v.getY(), v.getZ()}) {
                if (d < range[0] || d > range[1]) {
                    return "Vec component is outside the configured range";
                }
            }
        }
        String[] pattern = definition.pattern;
        if (value instanceof String s && pattern != null
                && !(s.startsWith(pattern[0]) && s.contains(pattern[1]) && s.endsWith(pattern[2]))) {
            return "String value does not match the configured pattern";
        }
        return suggestions && !matchesSuggestions(type, value, definition.suggestions)
            ? "Value is not one of the configured suggestions" : null;
    }

    private static boolean matchesSuggestions(DataType type, Object value, String[] suggestions) {
        if (suggestions == null || suggestions.length == 0 || suggestions.length == 1 && suggestions[0].startsWith("-")) {
            return true;
        }
        String formatted = formatValue(type, value);
        for (String suggestion : suggestions) {
            try {
                if (formatted.equals(suggestion)
                        || formatted.equals(formatValue(type, coerceElementValue(type, suggestion)))) {
                    return true;
                }
            } catch (RuntimeException ignored) {
                // 合わない候補
            }
        }
        return false;
    }

    /** 合わなければ例外 */
    public static Object coerceElementValue(DataType type, Object value) {
        String s = value instanceof String text ? text : value instanceof CharSequence cs ? cs.toString() : null;
        switch (type) {
            case INT:
                return value instanceof Number n ? n.intValue() : s.isEmpty() ? 0 : Integer.parseInt(s);
            case HEX:
                return value instanceof Number n ? n.intValue() : s.isEmpty() ? 0 : DataEntryHex.decode(s);
            case DOUBLE:
                double d = value instanceof Number n ? n.doubleValue() : s.isEmpty() ? 0.0D : Double.parseDouble(s);
                return requireFinite(d);
            case BOOLEAN:
                if (value instanceof Boolean || "true".equals(s) || "false".equals(s)) {
                    return value instanceof Boolean ? value : (Object) "true".equals(s);
                }
                break;
            case STRING:
                if (s != null) {
                    return s;
                }
                break;
            case VEC:
                Vec3 vec = value instanceof Vec3 v ? v : DataEntryVec.fromString(s);
                requireFinite(vec.getX());
                requireFinite(vec.getY());
                requireFinite(vec.getZ());
                return vec;
            default:
        }
        throw new IllegalArgumentException(type.key + " value is required");
    }

    private static double requireFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Double value must be finite");
        }
        return value;
    }

    public static DataEntry<?> createElementEntry(DataType type, Object raw, int flag) {
        Object value = coerceElementValue(type, raw);
        return switch (type) {
            case INT -> new DataEntryInt((Integer) value, flag);
            case HEX -> new DataEntryHex((Integer) value, flag);
            case DOUBLE -> new DataEntryDouble((Double) value, flag);
            case BOOLEAN -> new DataEntryBoolean((Boolean) value, flag);
            case STRING -> new DataEntryString((String) value, flag);
            case VEC -> new DataEntryVec((Vec3) value, flag);
            case LIST -> throw new IllegalArgumentException("Nested lists are not supported");
        };
    }

    public static String formatValue(DataType type, Object value) {
        return createElementEntry(type, value, 0).toString();
    }

    private static int minItems(DMInitValue definition) {
        return definition.minItems == null ? 0 : definition.minItems;
    }

    private static int maxItems(DMInitValue definition) {
        return definition.maxItems == null ? DEFAULT_MAX_LIST_ITEMS : definition.maxItems;
    }
}
