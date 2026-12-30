package jp.ngt.rtm.modelpack.state;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;

import java.util.HashMap;
import java.util.Map;

/** 本家 DataFormatter: defaultValues の初期値と、書き込まれる値の検査 */
public final class DataFormatter {
    static final DataFormatter EMPTY = new DataFormatter((ResourceConfig) null);

    private final Map<String, DataType> typeMap = new HashMap<>();
    private final Map<String, DMInitValue> definitionMap = new HashMap<>();
    private final DMInitValue[] initValues;

    public DataFormatter(ResourceConfig config) {
        this(config == null ? null : config.defaultValues);
    }

    public DataFormatter(DMInitValue[] values) {
        this.initValues = values == null ? new DMInitValue[0] : values;
        for (DMInitValue value : this.initValues) {
            DataType type = value == null || value.key == null ? null : DataType.getType(value.type);
            if (type != null) {
                this.typeMap.put(value.key, type);
                this.definitionMap.put(value.key, value);
                expandSuggestions(type, value);
            }
        }
    }

    private static void expandSuggestions(DataType type, DMInitValue value) {
        if ((type == DataType.LIST ? DataEntryList.supportedElementType(value.elementType) : type) == DataType.BOOLEAN) {
            value.suggestions = new String[]{"false", "true"};
        } else if (value.suggestions != null && value.suggestions.length > 0 && "-value".equals(value.suggestions[0])
                && value.minmax != null && value.minmax.length >= 2 && value.minmax[1] >= value.minmax[0]) {
            int min = (int) value.minmax[0];
            value.suggestions = java.util.stream.IntStream.rangeClosed(min, (int) value.minmax[1])
                .mapToObj(String::valueOf).toArray(String[]::new);
        }
    }

    /** まだ無いキーに初期値を入れる */
    public void initDataMap(DataMap dataMap) {
        dataMap.setFormatter(this);
        int flag = DataMap.SAVE_FLAG | (dataMap.isClientSide() ? 0 : DataMap.SYNC_FLAG);
        for (DMInitValue value : this.initValues) {
            if (value == null || value.key == null) {
                continue;
            }
            DataType type = DataType.getType(value.type);
            if (type == null) {
                NGTLog.debug("Failed to set value with invalid type : %s", value.key);
                continue;
            }
            if (dataMap.contains(value.key)) {
                dataMap.resolveUntyped(value.key, type, value);
                continue;
            }
            try {
                dataMap.setEntry(value.key, DataTypeHandlers.createDefault(type, value, flag), flag);
            } catch (RuntimeException e) {
                NGTLog.debug("Failed to set value : %s=%s", value.key, value.value);
            }
        }
    }

    public boolean check(String key, DataEntry<?> value) {
        DMInitValue definition = this.definitionMap.get(key);
        return definition == null || DataTypeHandlers.validateEntry(this.typeMap.get(key), value, definition) == null;
    }

    public DataTypeValidationResult parseAndValidate(String key, String rawValue, int flag) {
        DMInitValue definition = this.definitionMap.get(key);
        return definition == null ? new DataTypeValidationResult(null, "Missing data definition")
            : DataTypeHandlers.parseAndValidate(this.typeMap.get(key), rawValue, definition, flag);
    }

    public IDataFilter getFilter(String key) {
        DMInitValue definition = this.definitionMap.get(key);
        return definition == null ? null
            : data -> DataTypeHandlers.validateCandidate(this.typeMap.get(key), data, definition);
    }

    public String[] getSuggestions(String key) {
        DMInitValue definition = this.definitionMap.get(key);
        return definition == null ? null : definition.suggestions;
    }
}
