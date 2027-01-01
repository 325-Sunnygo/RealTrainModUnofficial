package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;
import jp.ngt.rtm.modelpack.state.DataEntry;
import jp.ngt.rtm.modelpack.state.DataType;
import jp.ngt.rtm.modelpack.state.DataTypeHandlers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 届いた入力の検査 */
public final class DataFormValidator {
    public static final DataFormValidator INSTANCE = new DataFormValidator();

    private DataFormValidator() {
    }

    public static DataFormValidationResult validate(DataFormConfig form, Map<String, DataEntry<?>> input) {
        if (form == null || !form.isValid()) {
            return DataFormValidationResult.invalid("form definition is not valid");
        }
        List<DataFormField> fields = form.getValueFieldList();
        if (!input.keySet().equals(fields.stream().map(DataFormField::resolvedKey).collect(Collectors.toSet()))) {
            return DataFormValidationResult.invalid("Field keys do not match the form definition");
        }
        List<ValidatedDataFormValue> values = new ArrayList<>();
        for (DataFormField field : fields) {
            String key = field.resolvedKey();
            DataEntry<?> entry = input.get(key);
            String error = validate(form.getDefaultValue(key), entry);
            if (error != null) {
                return DataFormValidationResult.invalid(error + ": " + key);
            }
            values.add(new ValidatedDataFormValue(key, entry));
        }
        return new DataFormValidationResult(values, null);
    }

    private static String validate(DMInitValue definition, DataEntry<?> entry) {
        DataType type = definition == null ? null : DataType.getType(definition.type);
        if (type == null) {
            return "Unknown field type";
        }
        if (entry.getType() != type) {
            return "Field type does not match the form definition";
        }
        return type != DataType.LIST && entry.toString().length() > DataTypeHandlers.MAX_LIST_ELEMENT_LENGTH
            ? "Field value is too long" : DataTypeHandlers.get(type).validateEntry(entry, definition, true);
    }
}
