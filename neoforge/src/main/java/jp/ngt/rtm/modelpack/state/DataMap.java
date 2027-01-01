package jp.ngt.rtm.modelpack.state;

import com.portofino.realtrainmodunofficial.network.DataMapChange;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** スクリプトが持たせる値 */
public class DataMap {
    public static final Companion Companion = new Companion();
    public static final int SYNC_FLAG = 1;
    public static final int SAVE_FLAG = 2;

    private static final Pattern VAL_TYPE = Pattern.compile("^\\([a-zA-Z]+(?:<[a-zA-Z]+>)?\\)");

    /** 名前空間:名前 */
    private final Map<String, DataEntry<?>> map = new ConcurrentHashMap<>();
    private Object entity;
    private DataFormatter dataFormatter = DataFormatter.EMPTY;

    private volatile boolean hashDirty = true;
    private int hash;
    /** 同じ値を送り直さない */
    private final Map<String, DataEntry<?>> sentThisTick = new HashMap<>();
    private long sentTick;

    public void setEntity(Object owner) {
        this.entity = owner;
    }

    public Object getEntity() {
        return this.entity;
    }

    public void setFormatter(DataFormatter formatter) {
        this.dataFormatter = formatter == null ? DataFormatter.EMPTY : formatter;
    }

    private Level level() {
        return this.entity instanceof Entity e ? e.level() : this.entity instanceof BlockEntity be ? be.getLevel() : null;
    }

    boolean isClientSide() {
        Level level = this.level();
        return level != null && level.isClientSide();
    }

    /** ワールドに居ない持ち主は送らない */
    private boolean isInWorld(Level level) {
        return this.entity instanceof Entity e ? level.getEntity(e.getId()) == e
            : this.entity instanceof BlockEntity be && level.getBlockEntity(be.getBlockPos()) == be;
    }

    /** 無ければ null */
    public static ResourceState stateOf(Object target) {
        Object state = target instanceof jp.ngt.rtm.modelpack.IModelSelector selector ? selector.getResourceState()
            : target instanceof jp.ngt.rtm.entity.train.parts.EntityCargoWithModel cargo ? cargo.getResourceState() : null;
        return state instanceof ResourceState resourceState ? resourceState : null;
    }

    public static DataMap of(Object target) {
        if (target instanceof jp.ngt.rtm.rail.TileEntityLargeRailCore rail) {
            return rail.getResourceState().getDataMap();
        }
        ResourceState state = stateOf(target);
        return state == null ? null : state.getDataMap();
    }

    // 書き込みと同期
    public void setEntry(String key, DataEntry<?> value, int flag) {
        this.put(parseKey(key), value, flag);
    }

    public void setEntry(String namespace, String key, DataEntry<?> value, int flag) {
        this.put(getNamespacedKey(namespace, key), value, flag);
    }

    private void put(String key, DataEntry<?> value, int flag) {
        if (!this.dataFormatter.check(key, value)) {
            NGTLog.debug("Invalid data : %s=%s", key, value);
            return;
        }
        boolean sync = (flag & SYNC_FLAG) != 0;
        Level level = sync ? this.level() : null;
        if (level != null && level.isClientSide() && this.isInWorld(level)) {
            this.sendToServer(level, key, value, flag);
            return;
        }
        DataEntry<?> previous = this.map.put(key, value);
        boolean changed = !value.sameAs(previous);
        if (changed) {
            this.hashDirty = true;
        }
        // 届いている値は送らない
        if (level != null && !level.isClientSide() && (changed || previous.flag != value.flag)) {
            if (this.entity instanceof BlockEntity be) {
                be.setChanged();
                level.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
            } else {
                DataMapChange.of(this.entity, key, value, flag).sendToTracking(this.entity);
            }
        } else if (changed && this.entity instanceof BlockEntity be && be.getLevel() != null && !be.getLevel().isClientSide()) {
            be.setChanged();
        }
    }

    private void sendToServer(Level level, String key, DataEntry<?> value, int flag) {
        if (this.sentTick != level.getGameTime()) {
            this.sentTick = level.getGameTime();
            this.sentThisTick.clear();
        }
        if (!value.sameAs(this.sentThisTick.put(key, value))) {
            DataMapChange.of(this.entity, key, value, flag).sendToServer();
        }
    }

    public boolean remove(String key, int flag) {
        return this.removeKey(parseKey(key), flag);
    }

    private boolean removeKey(String key, int flag) {
        Level level = (flag & SYNC_FLAG) != 0 ? this.level() : null;
        if (level != null && level.isClientSide() && this.isInWorld(level)) {
            this.sentThisTick.remove(key);
            DataMapChange.of(this.entity, key, null, flag).sendToServer();
            return false;
        }
        boolean removed = this.map.remove(key) != null;
        if (removed) {
            this.hashDirty = true;
            if (this.entity instanceof BlockEntity be && be.getLevel() != null && !be.getLevel().isClientSide()) {
                be.setChanged();
            }
            if (level != null && !level.isClientSide()) {
                DataMapChange.of(this.entity, key, null, flag).sendToTracking(this.entity);
            }
        }
        return removed;
    }

    public void remove(String key) {
        this.remove(key, 0);
    }

    public void clear() {
        this.map.clear();
        this.hashDirty = true;
    }

    /** 届いた変更。送り返さない */
    public void applyChange(String key, DataEntry<?> value, int flag) {
        int applied = this.isClientSide() ? flag & SAVE_FLAG : flag & (SAVE_FLAG | SYNC_FLAG);
        if (value == null) {
            this.removeKey(parseKey(key), applied);
        } else {
            this.put(parseKey(key), value, applied);
        }
    }

    /** 中身が同じなら同じ値 */
    public int contentHash() {
        if (this.hashDirty) {
            this.hashDirty = false;
            int h = 0;
            for (Map.Entry<String, DataEntry<?>> entry : this.map.entrySet()) {
                h += entry.getKey().hashCode() * 31 ^ entry.getValue().toString().hashCode();
            }
            this.hash = h;
        }
        return this.hash;
    }

    public CompoundTag writeToNBT() {
        return this.writeToNBT(false);
    }

    /** all: 保存しない値も含める */
    public CompoundTag writeToNBT(boolean all) {
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        this.map.forEach((key, value) -> {
            if (!all && (value.flag & SAVE_FLAG) == 0) {
                return;
            }
            CompoundTag tag = new CompoundTag();
            int colon = namespaceEnd(key);
            if (colon > 0) {
                tag.putString("Namespace", key.substring(0, colon));
            }
            tag.putString("Name", key.substring(colon > 0 ? colon + 1 : 0));
            tag.putInt("Flag", value.flag & SAVE_FLAG);
            value.writeToNBT(tag);
            list.add(tag);
        });
        root.put("DataList", list);
        return root;
    }

    public void readFromNBT(CompoundTag root) {
        if (root == null) {
            return;
        }
        boolean client = this.isClientSide();
        ListTag list = root.getList("DataList", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            int flag = tag.getInt("Flag");
            if (!client && (flag & SAVE_FLAG) == 0) {
                continue;
            }
            DataEntry<?> entry = DataEntry.fromNBT(tag, flag & SAVE_FLAG);
            if (entry instanceof DataEntryUntyped) {
                this.map.put(getNamespacedKey(tag.getString("Namespace"), tag.getString("Name")), entry);
                this.hashDirty = true;
            } else if (entry != null) {
                this.put(getNamespacedKey(tag.getString("Namespace"), tag.getString("Name")), entry, flag & SAVE_FLAG);
            }
        }
    }

    /** 旧版の値 */
    public void putUntyped(String key, String value) {
        this.map.put(parseKey(key), new DataEntryUntyped(value, SAVE_FLAG));
        this.hashDirty = true;
    }

    /** defaultValues の型に直す */
    void resolveUntyped(String key, DataType type, ResourceConfig.DMInitValue definition) {
        if (!(this.map.get(parseKey(key)) instanceof DataEntryUntyped old)) {
            return;
        }
        try {
            DataEntry<?> entry = type == DataType.LIST
                ? DataEntryList.fromValues(DataEntryList.supportedElementType(definition.elementType), old.list(), old.flag)
                : DataEntry.getEntry(type.key, old.get(), old.flag);
            if (this.dataFormatter.check(key, entry)) {
                this.map.put(parseKey(key), entry);
                this.hashDirty = true;
            }
        } catch (RuntimeException ignored) {
            // 読む型に合わせ続ける
        }
    }

    // 文字列
    public boolean contains(String key) {
        return this.map.containsKey(parseKey(key));
    }

    public boolean contains(String namespace, String key) {
        return this.map.containsKey(getNamespacedKey(namespace, key));
    }

    /** value: "(型)値"。型が無ければ今の型 */
    public boolean set(String key, String value, int flag) {
        return this.setText(parseKey(key), value, flag);
    }

    private boolean setText(String key, String value, int flag) {
        Matcher matcher = VAL_TYPE.matcher(value);
        DataEntry<?> entry = null;
        try {
            if (matcher.find()) {
                entry = DataEntry.getEntry(value.substring(1, matcher.end() - 1), value.substring(matcher.end()), flag);
            } else {
                DataEntry<?> current = this.map.get(key);
                if (current == null) {
                    return false;
                }
                entry = DataEntry.getEntry(current.getTypeName(), value, flag);
            }
        } catch (RuntimeException ignored) {
            // 下で知らせる
        }
        if (entry == null) {
            NGTLog.debug("[DataMap] Invalid Data (Key:%s, Value:%s)", key, value);
            return false;
        }
        this.put(key, entry, flag);
        return true;
    }

    public Map<String, DataEntry<?>> getEntries() {
        return new HashMap<>(this.map);
    }

    public DataEntry<?> getEntry(String key) {
        return this.map.get(parseKey(key));
    }

    public DataEntry<?> getEntry(String namespace, String key) {
        return this.map.get(getNamespacedKey(namespace, key));
    }

    /** key=(型)値,key2=(型)値 */
    public String getArg() {
        StringBuilder sb = new StringBuilder();
        this.map.forEach((key, value) -> sb.append(sb.isEmpty() ? "" : ",").append(key).append("=(")
            .append(value.getTypeName()).append(')').append(value));
        return sb.toString();
    }

    public void setArg(String arg, boolean overwrite) {
        this.setArg(arg, overwrite, SYNC_FLAG | SAVE_FLAG);
    }

    public void setArg(String arg, boolean overwrite, int flag) {
        for (String[] sa : convertArg(arg)) {
            if (overwrite || !this.contains(sa[0])) {
                this.set(sa[0], "(" + sa[1] + ")" + sa[2], flag);
            }
        }
    }

    /** {キー, 型, 値}。読めなければ空 */
    public static String[][] convertArg(String arg) {
        if (arg == null || arg.isEmpty()) {
            return new String[0][];
        }
        List<String> parts = splitArguments(arg);
        String[][] out = new String[parts.size()][];
        for (int i = 0; i < out.length; i++) {
            String s = parts.get(i);
            int eq = s.indexOf('=');
            int br = s.indexOf(')');
            if (eq < 0 || br < eq + 2) {
                NGTLog.debug("Invalid data : %s", s);
                return new String[0][];
            }
            out[i] = new String[]{s.substring(0, eq), s.substring(eq + 2, br), s.substring(br + 1)};
        }
        return out;
    }

    /** 引用符と括弧の中では切らない */
    private static List<String> splitArguments(String value) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        int depth = 0;
        boolean quoted = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (quoted) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    quoted = false;
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == '[' || c == '{') {
                depth++;
            } else if (c == ']' || c == '}') {
                depth = Math.max(0, depth - 1);
            } else if (c == ',' && depth == 0) {
                parts.add(value.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(value.substring(start));
        return parts;
    }

    /** 無ければ null */
    public String getValueText(String key) {
        DataEntry<?> entry = this.getEntry(key);
        return entry == null ? null : entry.toString();
    }

    /** 確かめてから入れる */
    public void setValueText(String key, String text) {
        DataTypeValidationResult result = this.dataFormatter.parseAndValidate(key, text, SYNC_FLAG | SAVE_FLAG);
        if (result.isValid()) {
            this.setEntry(key, result.entry(), SYNC_FLAG | SAVE_FLAG);
        } else {
            NGTLog.debug("[RTM] Rejected data form update: %s (%s)", result.error(), key);
        }
    }

    // 型ごとの読み書き
    public int getInt(String key) {
        return intOf(this.getEntry(key));
    }

    private static int intOf(DataEntry<?> entry) {
        return entry instanceof DataEntryInt i ? i.get() : entry instanceof DataEntryUntyped u ? (int) u.number() : 0;
    }

    public void setInt(String key, int value, int flag) {
        this.put(parseKey(key), new DataEntryInt(value, flag), flag);
    }

    public double getDouble(String key) {
        return doubleOf(this.getEntry(key));
    }

    private static double doubleOf(DataEntry<?> entry) {
        return entry instanceof DataEntryDouble d ? d.get() : entry instanceof DataEntryUntyped u ? u.number() : 0.0D;
    }

    public void setDouble(String key, double value, int flag) {
        this.put(parseKey(key), new DataEntryDouble(value, flag), flag);
    }

    public boolean getBoolean(String key) {
        return booleanOf(this.getEntry(key));
    }

    private static boolean booleanOf(DataEntry<?> entry) {
        return entry instanceof DataEntryBoolean b ? b.get() : entry instanceof DataEntryUntyped u && u.bool();
    }

    public void setBoolean(String key, boolean value, int flag) {
        this.put(parseKey(key), new DataEntryBoolean(value, flag), flag);
    }

    public String getString(String key) {
        return stringOf(this.getEntry(key));
    }

    private static String stringOf(DataEntry<?> entry) {
        return entry instanceof DataEntryString s ? s.get() : "";
    }

    public void setString(String key, String value, int flag) {
        this.put(parseKey(key), new DataEntryString(value == null ? "" : value, flag), flag);
    }

    public Vec3 getVec(String key) {
        return vecOf(this.getEntry(key));
    }

    private static Vec3 vecOf(DataEntry<?> entry) {
        return entry instanceof DataEntryVec v ? v.get() : entry instanceof DataEntryUntyped u ? u.vec() : Vec3.ZERO;
    }

    public void setVec(String key, Vec3 value, int flag) {
        this.put(parseKey(key), new DataEntryVec(value == null ? Vec3.ZERO : value, flag), flag);
    }

    public int getHex(String key) {
        return hexOf(this.getEntry(key));
    }

    private static int hexOf(DataEntry<?> entry) {
        return entry instanceof DataEntryHex h ? h.get() : entry instanceof DataEntryUntyped u ? (int) u.number() : 0;
    }

    public void setHex(String key, int value, int flag) {
        this.put(parseKey(key), new DataEntryHex(value, flag), flag);
    }

    public List<Object> getList(String key) {
        return listOf(this.getEntry(key));
    }

    private static List<Object> listOf(DataEntry<?> entry) {
        return entry instanceof DataEntryList l ? new ArrayList<>(l.get())
            : entry instanceof DataEntryUntyped u ? new ArrayList<>(u.list()) : new ArrayList<>();
    }

    public Object[] getArray(String key) {
        return this.getList(key).toArray();
    }

    public DataType getListElementType(String key) {
        return this.getEntry(key) instanceof DataEntryList list ? list.getElementType() : null;
    }

    public void setList(String key, Object value, DataType type, int flag) {
        this.put(parseKey(key), DataEntryList.fromValues(type, toCollection(value), flag), flag);
    }

    /** 型は最初の要素で決まる */
    public void setList(String key, Object value, int flag) {
        this.setList(key, value, inferElementType(toCollection(value)), flag);
    }

    public void setArray(String key, Object value, DataType type, int flag) {
        this.setList(key, value, type, flag);
    }

    public void setArray(String key, Object value, int flag) {
        this.setList(key, value, flag);
    }

    private static Collection<?> toCollection(Object value) {
        if (value instanceof Collection<?> collection) {
            return collection;
        }
        if (value instanceof Map<?, ?> scriptArray) {
            return scriptArray.values();
        }
        if (value instanceof Object[] array) {
            return Arrays.asList(array);
        }
        if (value != null && value.getClass().isArray()) {
            List<Object> list = new ArrayList<>();
            for (int i = 0; i < java.lang.reflect.Array.getLength(value); i++) {
                list.add(java.lang.reflect.Array.get(value, i));
            }
            return list;
        }
        return List.of();
    }

    private static DataType inferElementType(Collection<?> values) {
        boolean number = false;
        for (Object value : values) {
            if (value instanceof Double || value instanceof Float) {
                return DataType.DOUBLE;
            }
            if (value instanceof Boolean) {
                return DataType.BOOLEAN;
            }
            if (value instanceof Vec3) {
                return DataType.VEC;
            }
            if (!(value instanceof Number)) {
                return DataType.STRING;
            }
            number = true;
        }
        return number ? DataType.INT : DataType.STRING;
    }

    public NamespaceView namespace(String namespace) {
        return new NamespaceView(this, namespace);
    }

    public static String getNamespacedKey(String namespace, String key) {
        String name = normalizeNamespace(namespace);
        return name.isEmpty() ? key : name + ":" + key;
    }

    private static String normalizeNamespace(String namespace) {
        String name = namespace == null ? "" : namespace.trim();
        if (name.indexOf(':') >= 0) {
            throw new IllegalArgumentException("DataMap namespace must not contain ':'");
        }
        return name;
    }

    /** 無ければ -1 */
    private static int namespaceEnd(String key) {
        int index = key.indexOf(':');
        return index > 0 && index < key.length() - 1 ? index : -1;
    }

    private static String parseKey(String key) {
        int colon = namespaceEnd(key);
        return colon < 0 ? key : getNamespacedKey(key.substring(0, colon), key.substring(colon + 1));
    }

    public static final class Companion {
        private Companion() {
        }

        public String getNamespacedKey(String namespace, String key) {
            return DataMap.getNamespacedKey(namespace, key);
        }

        public String[][] convertArg(String arg) {
            return DataMap.convertArg(arg);
        }
    }

    /** 1 つの名前空間だけの窓口 */
    public static final class NamespaceView {
        private final DataMap dataMap;
        private final String namespace;
        private final boolean parse;

        NamespaceView(DataMap dataMap, String namespace) {
            this(dataMap, namespace, false);
        }

        /** parseCompatKey: 名前に入れた名前空間を使う */
        public NamespaceView(DataMap dataMap, String namespace, boolean parseCompatKey) {
            this.dataMap = dataMap;
            this.namespace = normalizeNamespace(namespace);
            this.parse = parseCompatKey;
        }

        public String getNamespace() {
            return this.namespace;
        }

        public String getKey(String key) {
            return this.parse ? parseKey(key) : getNamespacedKey(this.namespace, key);
        }

        private DataEntry<?> entry(String key) {
            return this.dataMap.map.get(this.getKey(key));
        }

        public boolean contains(String key) {
            return this.entry(key) != null;
        }

        /** 消した数 */
        public int clear(int flag) {
            if (this.namespace.isEmpty()) {
                return 0;
            }
            List<String> keys = this.dataMap.map.keySet().stream().filter(k -> k.startsWith(this.namespace + ":")).toList();
            keys.forEach(key -> this.dataMap.removeKey(key, flag));
            return keys.size();
        }

        public boolean remove(String key, int flag) {
            return this.dataMap.removeKey(this.getKey(key), flag);
        }

        public boolean set(String key, String value, int flag) {
            return this.dataMap.setText(this.getKey(key), value, flag);
        }

        public int getInt(String key) {
            return intOf(this.entry(key));
        }

        public void setInt(String key, int value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryInt(value, flag), flag);
        }

        public double getDouble(String key) {
            return doubleOf(this.entry(key));
        }

        public void setDouble(String key, double value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryDouble(value, flag), flag);
        }

        public boolean getBoolean(String key) {
            return booleanOf(this.entry(key));
        }

        public void setBoolean(String key, boolean value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryBoolean(value, flag), flag);
        }

        public String getString(String key) {
            return stringOf(this.entry(key));
        }

        public void setString(String key, String value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryString(value == null ? "" : value, flag), flag);
        }

        public Vec3 getVec(String key) {
            return vecOf(this.entry(key));
        }

        public void setVec(String key, Vec3 value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryVec(value == null ? Vec3.ZERO : value, flag), flag);
        }

        public int getHex(String key) {
            return hexOf(this.entry(key));
        }

        public void setHex(String key, int value, int flag) {
            this.dataMap.put(this.getKey(key), new DataEntryHex(value, flag), flag);
        }

        public List<Object> getList(String key) {
            return listOf(this.entry(key));
        }

        public Object[] getArray(String key) {
            return this.getList(key).toArray();
        }

        public DataType getListElementType(String key) {
            return this.entry(key) instanceof DataEntryList list ? list.getElementType() : null;
        }

        public void setList(String key, Object value, DataType type, int flag) {
            this.dataMap.put(this.getKey(key), DataEntryList.fromValues(type, toCollection(value), flag), flag);
        }

        public void setArray(String key, Object value, DataType type, int flag) {
            this.setList(key, value, type, flag);
        }
    }

    /** DM,種類,ID,キー,型,値,フラグ */
    public static void receivePacket(String msg, Object packet, Object world, boolean onClient) {
        String[] sa = msg == null ? new String[0] : msg.split(",");
        Level level = world instanceof Level l ? l : world instanceof jp.ngt.mccompat.WorldCompat c ? c.getLevel() : null;
        if (sa.length < 7 || !"DM".equals(sa[0]) || level == null) {
            return;
        }
        try {
            Object target = null;
            if ("E".equals(sa[1])) {
                target = level.getEntity(Integer.parseInt(sa[2]));
            } else if ("T".equals(sa[1])) {
                String[] pos = sa[2].split(" ");
                target = level.getBlockEntity(new BlockPos(
                    Integer.parseInt(pos[0]), Integer.parseInt(pos[1]), Integer.parseInt(pos[2])));
            }
            DataMap dataMap = of(target);
            if (dataMap != null) {
                int flag = Integer.parseInt(sa[6]);
                dataMap.set(sa[3], "(" + sa[4] + ")" + sa[5], onClient ? flag & ~SYNC_FLAG : flag);
            }
        } catch (RuntimeException e) {
            NGTLog.debug("[DataMap] Invalid packet : %s", msg);
        }
    }
}
