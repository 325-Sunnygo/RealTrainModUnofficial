package jp.ngt.rtm.modelpack.state;

import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;

/** 型 1 つ分の読み取りと検査 */
public final class DataTypeHandler {
    private final DataType type;

    DataTypeHandler(DataType type) {
        this.type = type;
    }

    public DataType getType() {
        return this.type;
    }

    public DataEntry<?> parse(String raw, DMInitValue definition, int flag) {
        return DataTypeHandlers.parse(this.type, raw, definition, flag);
    }

    public DataEntry<?> createDefault(DMInitValue definition, int flag) {
        return DataTypeHandlers.createDefault(this.type, definition, flag);
    }

    public String validateConstraints(DMInitValue definition) {
        return DataTypeHandlers.validateConstraints(this.type, definition);
    }

    /** 問題なければ null */
    public String validateEntry(DataEntry<?> entry, DMInitValue definition, boolean suggestions) {
        String error = this.validateConstraints(definition);
        return error != null ? error : DataTypeHandlers.validate(this.type, entry, definition, suggestions);
    }

    public String validateValue(Object value, DMInitValue definition, boolean suggestions) {
        return this.type != DataType.LIST ? DataTypeHandlers.validateValue(this.type, value, definition, suggestions)
            : value instanceof java.util.List<?> list ? DataTypeHandlers.validateList(list, definition, suggestions) : "Invalid List value";
    }

    public String format(Object value) {
        return this.type == DataType.LIST ? value.toString() : DataTypeHandlers.formatValue(this.type, value);
    }

    public Object parseElement(String raw) {
        return DataTypeHandlers.coerceElementValue(this.type, raw);
    }

    public Object coerceElement(Object value) {
        return DataTypeHandlers.coerceElementValue(this.type, value);
    }

    public DataEntry<?> createElementEntry(Object value, int flag) {
        return DataTypeHandlers.createElementEntry(this.type, value, flag);
    }

    public String defaultElementValue() {
        return DataTypeHandlers.defaultElementValue(this.type);
    }
}
