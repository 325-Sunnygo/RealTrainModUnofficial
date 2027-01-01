package jp.ngt.mccompat.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.TextComponentCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** 今は無い net.minecraft.util の小物 */
@SuppressWarnings("unused")
public final class LegacyUtil {
    private LegacyUtil() {
    }

    /** 1.7.10: 水平の向き 0 南 1 西 2 北 3 東 */
    public static final class Direction {
        public static final int[] field_71583_a = {0, -1, 0, 1}, field_71581_b = {1, 0, -1, 0};
        public static final String[] field_82373_c = {"SOUTH", "WEST", "NORTH", "EAST"};
        public static final int[] field_71582_c = {3, 4, 2, 5}, field_71579_d = {-1, -1, 2, 0, 1, 3}, field_71580_e = {2, 3, 0, 1}, field_71577_f = {1, 2, 3, 0}, field_71578_g = {3, 0, 1, 2};
        public static final int[][] field_71584_h = {{1, 0, 3, 2, 5, 4}, {1, 0, 5, 4, 2, 3}, {1, 0, 2, 3, 4, 5}, {1, 0, 4, 5, 3, 2}};

        /** getMovementDirection */
        public static int func_82372_a(double x, double z) { return Math.abs(x) > Math.abs(z) ? x > 0.0D ? 1 : 3 : z > 0.0D ? 2 : 0; }
    }

    /** 1.7.10: 面 0 下 1 上 2 北 3 南 4 西 5 東 */
    public static final class Facing {
        public static final int[] field_71588_a = {1, 0, 3, 2, 5, 4}, field_71586_b = {0, 0, 0, 0, -1, 1}, field_71587_c = {-1, 1, 0, 0, 0, 0}, field_71585_d = {0, 0, -1, 1, 0, 0};
        public static final String[] field_82374_e = {"DOWN", "UP", "NORTH", "SOUTH", "WEST", "EAST"};
    }

    public static final class IntHashMap {
        private final Map<Integer, Object> map = new HashMap<>();
        public Object func_76041_a(int key) { return this.map.get(key); }
        public boolean func_76037_b(int key) { return this.map.containsKey(key); }
        public void func_76038_a(int key, Object value) { this.map.put(key, value); }
        public Object func_76049_d(int key) { return this.map.remove(key); }
        public void func_76046_c() { this.map.clear(); }
    }

    public static final class LongHashMap {
        private final Map<Long, Object> map = new HashMap<>();
        public int func_76162_a() { return this.map.size(); }
        public Object func_76164_a(long key) { return this.map.get(key); }
        public boolean func_76161_b(long key) { return this.map.containsKey(key); }
        public void func_76163_a(long key, Object value) { this.map.put(key, value); }
        public Object func_76159_d(long key) { return this.map.remove(key); }
    }

    // ---- 重み付きのくじ

    public static class WeightedItem extends WeightedEntry.IntrusiveBase {
        public int field_76292_a;
        public WeightedItem(int weight) { super(weight); this.field_76292_a = weight; }
    }

    public static final class WeightedRandom {
        private static int weight(Object item) { return item instanceof WeightedItem old ? old.field_76292_a : ((WeightedEntry) item).getWeight().asInt(); }
        private static List<?> list(Object items) { return items instanceof Object[] array ? Arrays.asList(array) : new ArrayList<>((Collection<?>) items); }
        public static int func_76272_a(Collection<?> items) { return items.stream().mapToInt(WeightedRandom::weight).sum(); }
        public static int func_76270_a(Object[] items) { return func_76272_a(Arrays.asList(items)); }
        public static Object func_180166_a(List<?> items, int at) { for (Object each : items) { at -= weight(each); if (at < 0) return each; } return null; }
        public static Object func_76273_a(Random random, Collection<?> items, int total) {
            if (total <= 0) throw new IllegalArgumentException();
            return func_180166_a(list(items), random.nextInt(total));
        }
        public static Object func_76271_a(Random random, Collection<?> items) { return func_76273_a(random, items, func_76272_a(items)); }
        public static Object func_76269_a(Random random, Object[] items, int total) { return func_76273_a(random, Arrays.asList(items), total); }
        public static Object func_76274_a(Random random, Object[] items) { return func_76271_a(random, Arrays.asList(items)); }
    }

    /** 宝箱に入る物 */
    public static final class WeightedRandomChestContent extends WeightedItem {
        public ItemStack field_76297_b;
        public int field_76295_d, field_76296_e;
        public WeightedRandomChestContent(Object stack, int min, int max, int weight) { super(weight); this.field_76297_b = ItemStackCompat.unwrap(stack); this.field_76295_d = min; this.field_76296_e = max; }
        public WeightedRandomChestContent(Object item, int meta, int min, int max, int weight) { this(jp.ngt.mccompat.LegacyItemForms.stack((net.minecraft.world.item.Item) item, 1, meta), min, max, weight); }

        public static void func_76293_a(Random random, Object[] items, Container box, int rolls) {
            for (int i = 0; i < rolls; i++) {
                WeightedRandomChestContent item = (WeightedRandomChestContent) WeightedRandom.func_76274_a(random, items);
                int count = item.field_76295_d + random.nextInt(item.field_76296_e - item.field_76295_d + 1);
                // 重ねられない数は 1 つずつ
                int size = item.field_76297_b.getMaxStackSize() >= count ? count : 1;
                for (int put = 0; put < count; put += size) box.setItem(random.nextInt(box.getContainerSize()), item.field_76297_b.copyWithCount(size));
            }
        }
        public static void func_150706_a(Random random, Object[] items, Container box, int rolls) { func_76293_a(random, items, box, rolls); }
        public static Object[] func_92080_a(Object[] items, Object... added) {
            WeightedRandomChestContent[] result = new WeightedRandomChestContent[items.length + added.length];
            System.arraycopy(items, 0, result, 0, items.length);
            System.arraycopy(added, 0, result, items.length, added.length);
            return result;
        }
    }

    /** 釣れる物 */
    public static final class WeightedRandomFishable extends WeightedItem {
        private final ItemStack stack;
        private float damage;
        private boolean enchant;
        public WeightedRandomFishable(Object stack, int weight) { super(weight); this.stack = ItemStackCompat.unwrap(stack); }
        public WeightedRandomFishable func_150709_a(float damage) { this.damage = damage; return this; }
        public WeightedRandomFishable func_150707_a() { this.enchant = true; return this; }
        public Object func_150708_a(Random random) {
            ItemStack made = this.stack.copy();
            if (this.damage > 0.0F) {
                int limit = Math.max(1, (int) (this.damage * made.getMaxDamage()));
                made.setDamageValue(Math.clamp(made.getMaxDamage() - random.nextInt(random.nextInt(limit) + 1), 1, limit));
            }
            var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            if (this.enchant && server != null) made = net.minecraft.world.item.enchantment.EnchantmentHelper.enchantItem(net.minecraft.util.RandomSource.create(random.nextLong()), made, 30, server.registryAccess(), java.util.Optional.empty());
            return new ItemStackCompat(made);
        }
    }

    // ---- 文字

    /** IChatComponent.Serializer */
    public static final class TextSerializer {
        private static Component text(Object value) { return value instanceof TextComponentCompat old ? old.component : (Component) value; }
        public static String func_150696_a(Object text) { return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text(text)).getOrThrow().toString(); }
        public static Object func_150699_a(String json) {
            JsonElement read = JsonParser.parseString(json);
            // 旧い形の押せる文字も今の形で読める
            return new TextComponentCompat(ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, read).getOrThrow());
        }
        public static Object func_186877_b(String json) { return func_150699_a(json); }
    }

    /** 呪文の言葉 */
    public static final class EnchantmentNameParts {
        private static final EnchantmentNameParts INSTANCE = new EnchantmentNameParts();
        private static final String[] WORDS = "the elder scrolls klaatu berata niktu xyzzy bless curse light darkness fire air earth water hot dry cold wet ignite snuff embiggen twist shorten stretch fiddle destroy imbue galvanize enchant free limited range of towards inside sphere cube self other ball mental physical grow shrink demon elemental spirit animal creature beast humanoid undead fresh stale".split(" ");
        private final Random random = new Random();
        public static EnchantmentNameParts getField_148338_a() { return INSTANCE; }
        public static EnchantmentNameParts func_178176_a() { return INSTANCE; }
        public void func_148335_a(long seed) { this.random.setSeed(seed); }
        public String func_148334_a() {
            StringBuilder name = new StringBuilder();
            for (int i = this.random.nextInt(2) + 3; i > 0; i--) name.append(name.isEmpty() ? "" : " ").append(WORDS[this.random.nextInt(WORDS.length)]);
            return name.toString();
        }
        public String func_148334_a(Object font, int width) { String name = this.func_148334_a(); return name.length() * 6 > width ? name.substring(0, Math.max(0, width / 6)) : name; }
    }

    // ---- そのほか

    public static final class IntegerCache {
        public static Integer func_181756_a(int value) { return value; }
    }

    public static final class MapPopulator {
        public static Map<Object, Object> func_179400_b(Iterable<?> keys, Iterable<?> values) { return func_179399_a(keys, values, new java.util.LinkedHashMap<>()); }
        public static Map<Object, Object> func_179399_a(Iterable<?> keys, Iterable<?> values, Map<Object, Object> map) {
            Iterator<?> value = values.iterator();
            for (Object key : keys) map.put(key, value.next());
            if (value.hasNext()) throw new java.util.NoSuchElementException();
            return map;
        }
    }

    /** 全部の組み合わせ */
    public static final class Cartesian {
        public static Iterable<Object> func_179321_a(Iterable<? extends Iterable<?>> lists) {
            List<List<?>> all = new ArrayList<>();
            for (Iterable<?> each : lists) { List<Object> list = new ArrayList<>(); each.forEach(list::add); all.add(list); }
            return new ArrayList<>(com.google.common.collect.Lists.cartesianProduct(all));
        }
        public static Iterable<Object> func_179318_a(Class<?> type, Iterable<? extends Iterable<?>> lists) {
            List<Object> result = new ArrayList<>();
            for (Object each : func_179321_a(lists)) result.add(((List<?>) each).toArray((Object[]) java.lang.reflect.Array.newInstance(type, 0)));
            return result;
        }
    }

    public static final class MouseFilter {
        private float sum, now, last;
        public float func_76333_a(float value, float factor) {
            this.sum += value;
            float step = (this.sum - this.now) * factor;
            this.last += (step - this.last) * 0.5F;
            if (step > 0.0F && step > this.last || step < 0.0F && step < this.last) step = this.last;
            this.now += step;
            return step;
        }
        public void func_180179_a() { this.sum = this.now = this.last = 0.0F; }
    }

    /** 1 秒に 20 回の刻み */
    public static final class Timer {
        private final float ticks;
        private long last = System.nanoTime();
        public float field_74278_d = 1.0F;
        public int field_74280_b;
        public float field_74281_c, field_74279_e, field_194147_b, field_194148_c;
        public Timer(float ticks) { this.ticks = ticks; }
        public void func_74275_a() {
            long now = System.nanoTime();
            this.field_194148_c = (float) ((now - this.last) / 1.0E9D * this.ticks * this.field_74278_d);
            this.last = now;
            this.field_74279_e += this.field_194148_c;
            this.field_74280_b = Math.min((int) this.field_74279_e, 10);
            this.field_74279_e -= (int) this.field_74279_e;
            this.field_74281_c = this.field_194147_b = this.field_74279_e;
        }
    }

    public static final class FrameTimer {
        private final long[] frames = new long[240];
        private int first, count, next;
        public void func_181747_a(long nanos) {
            this.frames[this.next] = nanos;
            this.next = (this.next + 1) % 240;
            if (this.count < 240) { this.first = 0; this.count++; } else { this.first = this.func_181751_b(this.next + 1); }
        }
        /** 1 枚分足して返す */
        public FrameTimer at(long nanos) {
            this.func_181747_a(nanos);
            return this;
        }
        public int func_181748_a(long nanos, int scale) { return (int) (nanos / 16666666.0D * scale); }
        public int func_181749_a() { return this.first; }
        public int func_181750_b() { return this.next; }
        public int func_181751_b(int index) { return index % 240; }
        public long[] func_181746_c() { return this.frames; }
    }

    public static final class TupleIntJsonSerializable {
        private int value;
        private Object extra;
        public int func_151189_a() { return this.value; }
        public void func_151188_a(int value) { this.value = value; }
        public Object func_151187_b() { return this.extra; }
        public void func_151190_a(Object extra) { this.extra = extra; }
    }

    /** 文字の集まりを JSON に */
    public static final class JsonSerializableSet extends java.util.HashSet<String> {
        public void func_152753_a(JsonElement json) { if (json.isJsonArray()) json.getAsJsonArray().forEach(each -> this.add(each.getAsString())); }
        public JsonElement func_151003_a() { com.google.gson.JsonArray json = new com.google.gson.JsonArray(); this.forEach(each -> json.add(new JsonPrimitive(each))); return json; }
    }

    /** PlayerUsageSnooper, Snooper: どこへも送らない */
    public static final class Snooper {
        private final Map<String, Object> stats = new java.util.HashMap<>();
        private final String id = java.util.UUID.randomUUID().toString();
        private final long start;
        private boolean running;

        public Snooper(String side, Object owner, long start) { this.start = start; }

        /** startSnooper, stopSnooper, isSnooperRunning */
        public void func_76463_a() { this.running = true; }
        public void func_76470_e() { this.running = false; }
        public boolean func_76468_d() { return this.running; }
        /** addClientStat, addStatToSnooper, addMemoryStatsToSnooper */
        public void func_152768_a(String name, Object value) { this.stats.put(name, value); }
        public void func_152767_b(String name, Object value) { this.stats.put(name, value); }
        public void func_76471_b() {
            Runtime runtime = Runtime.getRuntime();
            this.stats.put("memory_total", runtime.totalMemory());
            this.stats.put("memory_max", runtime.maxMemory());
            this.stats.put("memory_free", runtime.freeMemory());
            this.stats.put("cpu_cores", runtime.availableProcessors());
        }
        /** getCurrentStats, getUniqueID, getMinecraftStartTimeMillis */
        public Map<String, Object> func_76465_c() { return this.stats; }
        public String func_80006_f() { return this.id; }
        public long func_130105_g() { return this.start; }
    }

    /** EnchantmentProtection.Type: 名前, 始まり, 1 段ごと */
    public enum ProtectionType {
        ALL("all", 1, 11), FIRE("fire", 10, 8), FALL("fall", 5, 6), EXPLOSION("explosion", 5, 8), PROJECTILE("projectile", 3, 6);

        private final String title;
        private final int base, step;

        ProtectionType(String title, int base, int step) {
            this.title = title;
            this.base = base;
            this.step = step;
        }

        /** getTypeName, getMinimalEnchantability, getEnchantIncreasePerLevel */
        public String func_185314_a() { return this.title; }
        public int func_185316_b() { return this.base; }
        public int func_185315_c() { return this.step; }
    }

    /** IItemPropertyGetter */
    public interface ItemProperty {
        float func_185085_a(Object stack, Object world, Object entity);
    }

    /** IJsonSerializable */
    public interface Json {
        void func_152753_a(com.google.gson.JsonElement json);

        com.google.gson.JsonElement func_151003_a();
    }

    /** ThreadedFileIOBase */
    public static final class FileQueue {
        private static final FileQueue INSTANCE = new FileQueue();

        /** getThreadedIOInstance, queueIO, waitForFinish */
        public static FileQueue func_178779_a() { return INSTANCE; }
        public void func_75735_a(FileTask task) {
            while (task.func_75814_c()) Thread.onSpinWait();
        }
        public void func_75734_a() { }
    }

    /** IThreadedFileIO: 残っていれば true */
    public interface FileTask {
        boolean func_75814_c();
    }
}
