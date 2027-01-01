package jp.ngt.rtm.modelpack.state;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** 一覧 */
public final class DataEntryList extends DataEntry<List<Object>> {
    public static final Companion Companion = new Companion();
    private static final String DATA_KEY = "Data";
    private static final String ELEMENT_TYPE_KEY = "ElementType";

    private DataType elementType;

    private DataEntryList(DataType elementType, List<Object> values, int flag) {
        super(values, flag);
        this.elementType = requireElementType(elementType);
    }

    public DataType getElementType() {
        return this.elementType;
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        DataType type = supportedElementType(nbt.getString(ELEMENT_TYPE_KEY));
        this.elementType = type == null ? DataType.STRING : type;
        ListTag list = nbt.getList(DATA_KEY, Tag.TAG_COMPOUND);
        List<Object> values = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            DataEntry<?> entry = DataEntry.getEntry(this.elementType.key, "", this.flag);
            entry.readFromNBT(list.getCompound(i));
            values.add(entry.get());
        }
        this.data = values;
    }

    @Override
    public void writeToNBT(CompoundTag nbt) {
        nbt.putString("Type", this.getType().key);
        nbt.putString(ELEMENT_TYPE_KEY, this.elementType.key);
        ListTag list = new ListTag();
        for (Object value : this.data) {
            CompoundTag tag = new CompoundTag();
            DataTypeHandlers.createElementEntry(this.elementType, value, this.flag).writeToNBT(tag);
            list.add(tag);
        }
        nbt.put(DATA_KEY, list);
    }

    @Override
    public DataType getType() {
        return DataType.LIST;
    }

    @Override
    public String getTypeName() {
        return "List<" + this.elementType.key + ">";
    }

    /** JSON の配列 */
    @Override
    public String toString() {
        JsonArray array = new JsonArray();
        for (Object value : this.data) {
            array.add(value instanceof Boolean b ? new JsonPrimitive(b)
                : value instanceof Number n && this.elementType != DataType.HEX ? new JsonPrimitive(n)
                : new JsonPrimitive(DataTypeHandlers.formatValue(this.elementType, value)));
        }
        return array.toString();
    }

    public static DataEntryList fromString(String value, DataType elementType, int flag) {
        requireElementType(elementType);
        List<Object> values = new ArrayList<>();
        if (value != null && !value.isBlank()) {
            JsonElement root = JsonParser.parseString(value);
            if (!root.isJsonArray()) {
                throw new IllegalArgumentException("List value must be a JSON array");
            }
            for (JsonElement element : root.getAsJsonArray()) {
                if (!element.isJsonPrimitive()) {
                    throw new IllegalArgumentException("List elements must be primitive values");
                }
                values.add(DataTypeHandlers.coerceElementValue(elementType, element.getAsString()));
            }
        }
        return new DataEntryList(elementType, values, flag);
    }

    public static DataEntryList fromValues(DataType elementType, Collection<?> values, int flag) {
        requireElementType(elementType);
        List<Object> list = new ArrayList<>(values.size());
        for (Object value : values) {
            list.add(DataTypeHandlers.coerceElementValue(elementType, value));
        }
        return new DataEntryList(elementType, list, flag);
    }

    public static DataType supportedElementType(String typeName) {
        DataType type = DataType.getType(typeName);
        return type == DataType.LIST ? null : type;
    }

    /** "List<Int>" の Int */
    public static DataType elementTypeFromTypeName(String typeName) {
        return typeName != null && typeName.startsWith("List<") && typeName.endsWith(">")
            ? supportedElementType(typeName.substring(5, typeName.length() - 1)) : null;
    }

    private static DataType requireElementType(DataType type) {
        if (type == null || type == DataType.LIST) {
            throw new IllegalArgumentException("Nested lists are not supported");
        }
        return type;
    }

    public static String defaultElementValue(DataType type) {
        return DataTypeHandlers.defaultElementValue(requireElementType(type));
    }

    public static String elementToString(Object value, DataType type) {
        return DataTypeHandlers.formatValue(requireElementType(type), value);
    }

    public static final class Companion {
        private Companion() {
        }

        public DataEntryList fromString(String value, DataType elementType, int flag) { return DataEntryList.fromString(value, elementType, flag); }
        public DataEntryList fromValues(DataType elementType, Collection<?> values, int flag) { return DataEntryList.fromValues(elementType, values, flag); }
        public DataType supportedElementType(String typeName) { return DataEntryList.supportedElementType(typeName); }
        public DataType elementTypeFromTypeName(String typeName) { return DataEntryList.elementTypeFromTypeName(typeName); }
        public String defaultElementValue(DataType type) { return DataEntryList.defaultElementValue(type); }
        public String elementToString(Object value, DataType type) { return DataEntryList.elementToString(value, type); }
    }
}
