package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;
import jp.ngt.rtm.modelpack.state.DataType;
import jp.ngt.rtm.modelpack.state.DataTypeHandlers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 設定画面の JSON */
public class DataFormConfig {
    private static final int MAX_COLUMNS = 8, MAX_ROWS = 64, MAX_FIELDS = 64, MAX_KEY = 128, MAX_LABEL = 128, MAX_TEXT = 512;

    public String title = "";
    public int columns = 1;
    public DataFormField[] fields = new DataFormField[0];
    private transient String validationError;
    private transient Map<String, DMInitValue> defaults = new HashMap<>();

    void initialize(DMInitValue[] defaultValues, String modelName) {
        this.defaults = new HashMap<>();
        if (defaultValues != null) {
            for (DMInitValue value : defaultValues) if (value.key != null && !value.key.isEmpty()) this.defaults.put(value.key, value);
        }
        this.validationError = this.validate();
        if (this.validationError != null) NGTLog.debug("[RTM] Invalid data form (" + modelName + "): " + this.validationError);
    }

    private String validate() {
        List<DataFormField> list = this.getFieldList();
        if (this.columns < 1 || this.columns > MAX_COLUMNS) return "columns must be between 1 and " + MAX_COLUMNS;
        if (list.size() > MAX_FIELDS) return "too many fields";
        if (this.title != null && this.title.length() > MAX_LABEL) return "title is too long";
        Set<String> keys = new HashSet<>();
        Set<Long> cells = new HashSet<>();
        for (DataFormField field : list) {
            String error = this.validate(field, keys);
            if (error != null) return error;
            for (int row = field.row; row < field.row + field.rowSpan; row++) {
                for (int column = field.column; column < field.column + field.columnSpan; column++) {
                    if (!cells.add((long) row << 32 | column)) return "multiple fields use row " + row + ", column " + column;
                }
            }
        }
        return null;
    }

    private String validate(DataFormField field, Set<String> keys) {
        String key = field.resolvedKey();
        boolean text = field.isTextElement();
        String name = key.isEmpty() ? "text at row " + field.row + ", column " + field.column : key;
        if (field.row < 0 || field.row >= MAX_ROWS) return "row is out of range: " + name;
        if (field.rowSpan < 1 || field.rowSpan > MAX_ROWS) return "rowSpan is out of range: " + name;
        if (field.row + field.rowSpan > MAX_ROWS) return "rowSpan exceeds the grid: " + name;
        if (field.column < 0 || field.column >= this.columns) return "column is out of range: " + name;
        if (field.columnSpan < 1 || field.columnSpan > this.columns) return "columnSpan is out of range: " + name;
        if (field.column + field.columnSpan > this.columns) return "columnSpan exceeds the grid: " + name;
        if (text) {
            if (!key.isEmpty()) return "text field cannot have a key: " + key;
            return field.text.length() > MAX_TEXT ? "field text is too long: " + name : null;
        }
        if (key.isEmpty()) return "field key is empty";
        if (key.length() > MAX_KEY) return "field key is too long: " + key;
        if (field.label != null && field.label.length() > MAX_LABEL) return "field label is too long: " + key;
        if (!keys.add(key)) return "duplicate field key: " + key;
        DMInitValue definition = this.defaults.get(key);
        if (definition == null) return "field does not exist in defaultValues: " + key;
        DataType type = definition.type == null ? null : DataType.getType(definition.type);
        if (type == null) return "unknown field type: " + key;
        String error = DataTypeHandlers.validateDefinition(type, definition);
        return error == null ? null : error + ": " + key;
    }

    public List<DataFormField> getFieldList() { return this.fields == null ? List.of() : Arrays.asList(this.fields); }
    public DMInitValue getDefaultValue(String key) { return this.defaults.get(key); }
    public String getValidationError() { return this.validationError; }
    public boolean isValid() { return this.validationError == null; }
}
