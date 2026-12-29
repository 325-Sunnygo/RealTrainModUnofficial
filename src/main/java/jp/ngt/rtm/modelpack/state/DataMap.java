package jp.ngt.rtm.modelpack.state;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** jp.ngt.rtm.modelpack.state.DataMap scriptcompatibility */
public class DataMap {
    /** server→client sync */
    public static final byte SYNC_FLAG = 1;
    /** world save */
    public static final byte SAVE_FLAG = 2;

    private final Map<String, Object> map = new ConcurrentHashMap<>();
    /** SYNC_FLAG sync (server only ) */
    private final Map<String, Object> pendingSync = new ConcurrentHashMap<>();
    /** map (entity / blockentity) setEntity */
    private Object entity;

    /** sync flag == SYNC_FLAG */
    private boolean shouldSync(int flag) {
        return (flag & SYNC_FLAG) != 0;
    }

    public int getInt(String key) {
        Object v = this.map.get(key);
        return v instanceof Number n ? n.intValue() : 0;
    }

    private static final Object[] EMPTY_ARRAY = new Object[0];
    private static final java.util.regex.Pattern SPACES_PATTERN = java.util.regex.Pattern.compile(" +");

    public void setInt(String key, int value, int flag) {
        Integer boxed = value;
        Object prev = this.map.put(key, boxed);
        if (this.shouldSync(flag) && !boxed.equals(prev)) {
            this.pendingSync.put(key, boxed);
        }
    }

    public boolean getBoolean(String key) {
        Object v = this.map.get(key);
        return v instanceof Boolean b && b;
    }


    public void setBoolean(String key, boolean value, int flag) {
        Boolean boxed = value;
        Object prev = this.map.put(key, boxed);
        if (this.shouldSync(flag) && !boxed.equals(prev)) {
            this.pendingSync.put(key, boxed);
        }
    }

    public double getDouble(String key) {
        Object v = this.map.get(key);
        return v instanceof Number n ? n.doubleValue() : 0.0D;
    }


    public void setDouble(String key, double value, int flag) {
        Double boxed = value;
        Object prev = this.map.put(key, boxed);
        if (this.shouldSync(flag) && !boxed.equals(prev)) {
            this.pendingSync.put(key, boxed);
        }
    }

    public String getString(String key) {
        Object v = this.map.get(key);
        return v instanceof String s ? s : "";
    }

    public void setString(String key, String value, int flag) {
        String normalized = value == null ? "" : value;
        Object prev = this.map.put(key, normalized);
        if (this.shouldSync(flag) && !normalized.equals(prev)) {
            this.pendingSync.put(key, normalized);
        }
    }

    /** getVec: 3 set ZERO */
    public jp.ngt.ngtlib.math.Vec3 getVec(String key) {
        Object v = this.map.get(key);
        return v instanceof jp.ngt.ngtlib.math.Vec3 vec ? vec : jp.ngt.ngtlib.math.Vec3.ZERO;
    }

    public void setVec(String key, jp.ngt.ngtlib.math.Vec3 value, int flag) {
        jp.ngt.ngtlib.math.Vec3 normalized = value == null ? jp.ngt.ngtlib.math.Vec3.ZERO : value;
        Object prev = this.map.put(key, normalized);
        if (this.shouldSync(flag) && !normalized.equals(prev)) {
            this.pendingSync.put(key, normalized);
        }
    }

    /** (1.12 ) DataMap: array set array */
    public Object[] getArray(String key) {
        Object v = this.map.get(key);
        if (v instanceof Object[] arr) {
            return arr;
        }
        if (v instanceof java.util.Collection<?> col) {
            return col.toArray();
        }
        return EMPTY_ARRAY;
    }

    public void setArray(String key, Object value, int flag) {
        Object stored = value;
        if (value instanceof java.util.Collection<?> col) {
            stored = col.toArray();
        }
        this.map.put(key, stored);
        if (this.shouldSync(flag)) {
            this.pendingSync.put(key, stored);
        }
    }

    /** getHex: 16 count ( color) */
    /** (1.12) getList: array */
    public Object[] getList(String key) {
        return this.getArray(key);
    }

    /** (1.12) setList: array */
    public void setList(String key, Object value, int flag) {
        this.setArray(key, value, flag);
    }

    /** remove: key delete */
    public void remove(String key) {
        this.map.remove(key);
        this.pendingSync.remove(key);
        this.hexKeys.remove(key);
    }

    /** clear */
    public void clear() {
        this.map.clear();
        this.pendingSync.clear();
        this.hexKeys.clear();
    }

    public int getHex(String key) {
        Object v = this.map.get(key);
        return v instanceof Number n ? n.intValue() : 0;
    }


    public void setHex(String key, int value, int flag) {
        Integer boxed = value;
        Object prev = this.map.put(key, boxed);
        this.hexKeys.add(key);
        if (this.shouldSync(flag) && !boxed.equals(prev)) {
            this.pendingSync.put(key, boxed);
        }
    }

    /** setHex key (getArg "Hex" ) */
    private final java.util.Set<String> hexKeys = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** setEntity: map */
    public void setEntity(Object entity) {
        this.entity = entity;
    }

    public Object getEntity() {
        return this.entity;
    }

    /** setFormatter: value verify RTMU verify */
    public void setFormatter(Object formatter) {
    }

    /** set(key, "(Type)value", flag): string 1 */
    public boolean set(String key, String value, int flag) {
        if (key == null || value == null) {
            return false;
        }
        java.util.regex.Matcher m = VAL_TYPE.matcher(value);
        String type;
        String body;
        if (m.find()) {
            type = m.group().replace("(", "").replace(")", "");
            body = m.replaceAll("");
        } else {
            type = this.typeKeyOf(key);
            body = value;
        }
        return this.putTyped(key, type, body, flag);
    }

    private static final java.util.regex.Pattern VAL_TYPE = java.util.regex.Pattern.compile("\\([a-zA-Z]+\\)");

    private boolean putTyped(String key, String type, String body, int flag) {
        try {
            switch (type) {
                case "Int" -> this.setInt(key, body.isEmpty() ? 0 : Integer.parseInt(body.trim()), flag);
                case "Double" -> this.setDouble(key, body.isEmpty() ? 0.0D : Double.parseDouble(body.trim()), flag);
                case "Boolean" -> this.setBoolean(key, !body.isEmpty() && Boolean.parseBoolean(body.trim()), flag);
                case "String" -> this.setString(key, body, flag);
                case "Hex" -> this.setHex(key, body.isEmpty() ? 0 : Integer.decode(body.trim()), flag);
                case "Vec" -> {
                    String[] sa = SPACES_PATTERN.split(body.trim());
                    if (sa.length < 3) {
                        return false;
                    }
                    this.setVec(key, new jp.ngt.ngtlib.math.Vec3(
                            Double.parseDouble(sa[0]), Double.parseDouble(sa[1]), Double.parseDouble(sa[2])), flag);
                }
                default -> {
                    return false;
                }
            }
            return true;
        } catch (NumberFormatException e) {
            jp.ngt.ngtlib.io.NGTLog.debug("[DataMap] Invalid Data (Key:%s, Value:%s)", key, body);
            return false;
        }
    }

    /** value fromoriginal DataType key */
    private String typeKeyOf(String key) {
        if (this.hexKeys.contains(key)) {
            return "Hex";
        }
        Object v = this.map.get(key);
        if (v instanceof Integer) {
            return "Int";
        }
        if (v instanceof Double || v instanceof Float) {
            return "Double";
        }
        if (v instanceof Boolean) {
            return "Boolean";
        }
        if (v instanceof jp.ngt.ngtlib.math.Vec3) {
            return "Vec";
        }
        return "String";
    }

    /** value DataEntry.toString same */
    private static String bodyOf(Object v) {
        if (v instanceof jp.ngt.ngtlib.math.Vec3 vec) {
            return vec.getX() + " " + vec.getY() + " " + vec.getZ();
        }
        return String.valueOf(v);
    }

    /** getArg: key=(Type)value,key2=(Type)valu */
    public String getArg() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> e : this.map.entrySet()) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(e.getKey()).append("=(").append(this.typeKeyOf(e.getKey())).append(')')
                    .append(bodyOf(e.getValue()));
        }
        return sb.toString();
    }

    /** setArg: getArg string */
    public void setArg(String arg, boolean overwrite) {
        if (arg == null || arg.isEmpty()) {
            return;
        }
        for (String[] sa : convertArg(arg)) {
            if (sa == null || sa.length < 3) {
                continue;
            }
            if (!overwrite && this.map.containsKey(sa[0])) {
                continue;
            }
            this.putTyped(sa[0], sa[1], sa[2], SYNC_FLAG | SAVE_FLAG);
        }
    }

    /** convertArg: key=(Type)value,... */
    public static String[][] convertArg(String arg) {
        if (arg == null || arg.isEmpty()) {
            return new String[0][0];
        }
        String[] sa = arg.split(",");
        String[][] out = new String[sa.length][];
        for (int i = 0; i < sa.length; i++) {
            String s = sa[i];
            int eq = s.indexOf('=');
            int br = s.indexOf(')');
            if (eq < 0 || br < 0 || br < eq + 2) {
                jp.ngt.ngtlib.io.NGTLog.debug("Invalid data : %s", s);
                return new String[0][0];
            }
            out[i] = new String[]{s.substring(0, eq), s.substring(eq + 2, br), s.substring(br + 1)};
        }
        return out;
    }

    public boolean contains(String key) {
        return this.map.containsKey(key);
    }

    /** (DataMapEditor for) */
    public Map<String, Object> getEntries() {
        return new HashMap<>(this.map);
    }

    /** DataMap.writeToNBT: DataList save */
    public net.minecraft.nbt.CompoundTag writeToNBT() {
        net.minecraft.nbt.CompoundTag root = new net.minecraft.nbt.CompoundTag();
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (Map.Entry<String, Object> entry : this.map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("Name", key);
            tag.putInt("Flag", SAVE_FLAG);
            if (value instanceof Integer i) {
                tag.putString("Type", this.hexKeys.contains(key) ? "Hex" : "Int");
                tag.putString("Value", Integer.toString(i));
            } else if (value instanceof Double d) {
                tag.putString("Type", "Double");
                tag.putString("Value", Double.toString(d));
            } else if (value instanceof Boolean b) {
                tag.putString("Type", "Boolean");
                tag.putString("Value", Boolean.toString(b));
            } else if (value instanceof jp.ngt.ngtlib.math.Vec3 vec) {
                tag.putString("Type", "Vec");
                tag.putString("Value", vec.getX() + " " + vec.getY() + " " + vec.getZ());
            } else if (value instanceof Object[] array) {
                tag.putString("Type", "List");
                net.minecraft.nbt.ListTag values = new net.minecraft.nbt.ListTag();
                for (Object element : array) {
                    values.add(net.minecraft.nbt.StringTag.valueOf(String.valueOf(element)));
                }
                tag.put("Values", values);
            } else {
                tag.putString("Type", "String");
                tag.putString("Value", String.valueOf(value));
            }
            list.add(tag);
        }
        root.put("DataList", list);
        return root;
    }

    /** DataMap.readFromNBT: DataList from */
    public void readFromNBT(net.minecraft.nbt.CompoundTag root) {
        if (root == null || !root.contains("DataList", net.minecraft.nbt.Tag.TAG_LIST)) {
            return;
        }
        net.minecraft.nbt.ListTag list = root.getList("DataList", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            net.minecraft.nbt.CompoundTag tag = list.getCompound(i);
            String key = tag.getString("Name");
            if (key == null || key.isEmpty()) {
                continue;
            }
            String type = tag.getString("Type");
            int flag = tag.getInt("Flag");
            try {
                switch (type) {
                    case "Int" -> this.setInt(key, Integer.parseInt(tag.getString("Value")), flag);
                    case "Hex" -> this.setHex(key, Integer.decode(tag.getString("Value")), flag);
                    case "Double" -> this.setDouble(key, Double.parseDouble(tag.getString("Value")), flag);
                    case "Boolean" -> this.setBoolean(key, Boolean.parseBoolean(tag.getString("Value")), flag);
                    case "Vec" -> {
                        String[] parts = tag.getString("Value").trim().split("\\s+");
                        if (parts.length >= 3) {
                            this.setVec(key, new jp.ngt.ngtlib.math.Vec3(
                                    Double.parseDouble(parts[0]), Double.parseDouble(parts[1]),
                                    Double.parseDouble(parts[2])), flag);
                        }
                    }
                    case "List" -> {
                        net.minecraft.nbt.ListTag values = tag.getList("Values", net.minecraft.nbt.Tag.TAG_STRING);
                        Object[] array = new Object[values.size()];
                        for (int k = 0; k < values.size(); k++) {
                            array[k] = values.getString(k);
                        }
                        this.setArray(key, array, flag);
                    }
                    default -> this.setString(key, tag.getString("Value"), flag);
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    /** sync clear (server processing for) map */
    public Map<String, Object> drainPendingSync() {
        if (this.pendingSync.isEmpty()) {
            return Map.of();
        }
        Map<String, Object> out = new HashMap<>(this.pendingSync);
        this.pendingSync.clear();
        return out;
    }

    /** syncpacket apply (client ) string from */
    public void applySyncedValue(String key, String encoded) {
        if (encoded == null || encoded.length() < 2) {
            return;
        }
        char type = encoded.charAt(0);
        String body = encoded.substring(2);
        try {
            switch (type) {
                case 'I' -> this.map.put(key, Integer.parseInt(body));
                case 'D' -> this.map.put(key, Double.parseDouble(body));
                case 'B' -> this.map.put(key, Boolean.parseBoolean(body));
                default -> this.map.put(key, body);
            }
        } catch (NumberFormatException ignored) {
        }
    }

    /** DataForm の入力欄に出す文字列。無ければ空。 */
    public String getValueText(String key) {
        Object value = this.map.get(key);
        if (value instanceof jp.ngt.ngtlib.math.Vec3 vec) {
            return vec.getX() + " " + vec.getY() + " " + vec.getZ();
        }
        if (value instanceof Object[] array) {
            return String.join("|", java.util.Arrays.stream(array).map(String::valueOf).toList());
        }
        return value == null ? "" : value.toString();
    }

    /** DataForm の入力を今の値と同じ型で書き込む。型に合わない入力は無視する。 */
    public void setValueText(String key, String text) {
        Object current = this.map.get(key);
        try {
            if (current instanceof Integer) {
                this.map.put(key, Integer.decode(text.trim()));
            } else if (current instanceof Double) {
                this.map.put(key, Double.parseDouble(text.trim()));
            } else if (current instanceof Boolean) {
                this.map.put(key, Boolean.parseBoolean(text.trim()));
            } else if (current instanceof jp.ngt.ngtlib.math.Vec3) {
                String[] parts = text.trim().split("\\s+");
                if (parts.length >= 3) {
                    this.map.put(key, new jp.ngt.ngtlib.math.Vec3(Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1]), Double.parseDouble(parts[2])));
                }
            } else if (current instanceof Object[]) {
                this.map.put(key, text.isEmpty() ? EMPTY_ARRAY : text.split("\\|", -1));
            } else {
                this.map.put(key, text);
            }
        } catch (NumberFormatException ignored) {
        }
    }

    /** syncpacket for value string ("I:5" / "D:1.5" / "B:tru… */
    public static String encodeSyncedValue(Object value) {
        if (value instanceof Integer i) {
            return "I:" + i;
        }
        if (value instanceof Double d) {
            return "D:" + d;
        }
        if (value instanceof Boolean b) {
            return "B:" + b;
        }
        return "S:" + value;
    }

    /** receivePacket: syncpacket "DM, ,ID,key, ,value,flag" */
    public static void receivePacket(String msg, Object packet, Object world, boolean onClient) {
        if (msg == null) {
            return;
        }
        String[] sa = msg.split(",");
        if (sa.length < 7 || !"DM".equals(sa[0])) {
            return;
        }
        net.minecraft.world.level.Level level = world instanceof net.minecraft.world.level.Level l ? l
                : world instanceof jp.ngt.mccompat.WorldCompat c ? c.getLevel() : null;
        if (level == null) {
            return;
        }
        DataMap target = null;
        if ("E".equals(sa[1])) {
            try {
                net.minecraft.world.entity.Entity e = level.getEntity(Integer.parseInt(sa[2]));
                if (e instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase v) {
                    target = v.getResourceState().getDataMap();
                }
            } catch (NumberFormatException ignored) {
                return;
            }
        } else if ("T".equals(sa[1])) {
            String[] pos = sa[2].split(" ");
            if (pos.length < 3) {
                return;
            }
            try {
                Object be = level.getBlockEntity(new net.minecraft.core.BlockPos(
                        Integer.parseInt(pos[0]), Integer.parseInt(pos[1]), Integer.parseInt(pos[2])));
                if (be != null) {
                    Object state = be.getClass().getMethod("getResourceState").invoke(be);
                    if (state instanceof ResourceState rs) {
                        target = rs.getDataMap();
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                return;
            }
        }
        if (target == null) {
            return;
        }
        int flag;
        try {
            flag = Integer.parseInt(sa[6]);
        } catch (NumberFormatException e) {
            flag = SAVE_FLAG;
        }
        // client value sync
        if (onClient) {
            flag &= ~SYNC_FLAG;
        }
        target.putTyped(sa[3], sa[4], sa[5], flag);
    }

    // ==== 型付き DataEntry / namespace 互換 API ====

    public boolean contains(String namespace, String key) {
        return contains(namespacedKey(namespace, key));
    }

    public static String namespacedKey(String namespace, String key) {
        if (namespace == null || namespace.isEmpty()) {
            return key;
        }
        return namespace + ":" + key;
    }

    public DataEntry<?> getEntry(String key) {
        Object v = this.map.get(key);
        if (v == null) return null;
        if (v instanceof Integer i) return new DataEntry<>(DataEntry.DataType.INT, i, SAVE_FLAG);
        if (v instanceof Double d) return new DataEntry<>(DataEntry.DataType.DOUBLE, d, SAVE_FLAG);
        if (v instanceof Boolean b) return new DataEntry<>(DataEntry.DataType.BOOLEAN, b, SAVE_FLAG);
        if (v instanceof jp.ngt.ngtlib.math.Vec3 vec) return new DataEntry<>(DataEntry.DataType.VEC, vec, SAVE_FLAG);
        return new DataEntry<>(DataEntry.DataType.STRING, String.valueOf(v), SAVE_FLAG);
    }

    public DataEntry<?> getEntry(String namespace, String key) {
        return getEntry(namespacedKey(namespace, key));
    }

    public void setEntry(String key, DataEntry<?> entry) {
        if (key == null || entry == null) return;
        switch (entry.type) {
            case INT, HEX -> setInt(key, entry.data instanceof Number n ? n.intValue() : 0, entry.flag);
            case DOUBLE -> setDouble(key, entry.data instanceof Number n ? n.doubleValue() : 0.0D, entry.flag);
            case BOOLEAN -> setBoolean(key, entry.data instanceof Boolean b && b, entry.flag);
            case VEC -> setVec(key, entry.data instanceof jp.ngt.ngtlib.math.Vec3 v ? v : jp.ngt.ngtlib.math.Vec3.ZERO, entry.flag);
            default -> setString(key, entry.data == null ? "" : String.valueOf(entry.data), entry.flag);
        }
    }

    public void setEntry(String namespace, String key, DataEntry<?> entry) {
        setEntry(namespacedKey(namespace, key), entry);
    }

    public Map<String, DataEntry<?>> getTypedEntries() {
        Map<String, DataEntry<?>> out = new HashMap<>();
        for (String key : this.map.keySet()) {
            DataEntry<?> entry = getEntry(key);
            if (entry != null) {
                out.put(key, entry);
            }
        }
        return out;
    }

}
