package jp.ngt.mccompat;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Iterator;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** 旧 RegistryNamespaced。名前と番号は旧版の物 */
public final class LegacyRegistry<T> implements Iterable<T> {
    private final net.minecraft.core.Registry<T> registry;
    private final Function<String, T> byName;
    private final Function<T, String> name;
    private final java.util.function.IntFunction<T> byId;
    private final ToIntFunction<T> id;

    public LegacyRegistry(net.minecraft.core.Registry<T> registry, Function<String, T> byName, Function<T, String> name,
                          java.util.function.IntFunction<T> byId, ToIntFunction<T> id) {
        this.registry = registry;
        this.byName = byName;
        this.name = name;
        this.byId = byId;
        this.id = id;
    }

    /** getObject */
    public T func_82594_a(Object name) {
        return this.byName.apply(String.valueOf(name));
    }

    public T getObject(Object name) { return this.func_82594_a(name); }
    public T getValue(Object name) { return this.func_82594_a(name); }

    /** getNameForObject */
    public String func_148750_c(Object value) { return value == null ? null : this.name.apply(this.cast(value)); }
    public String getNameForObject(Object value) { return this.func_148750_c(value); }

    /** getNameForObject (1.12.2) */
    public ResourceLocation func_177774_c(Object value) { return new ResourceLocation(this.func_148750_c(value).toLowerCase(java.util.Locale.ROOT)); }
    public ResourceLocation getKey(Object value) { return this.func_177774_c(value); }

    /** getIDForObject */
    public int func_148757_b(Object value) { return this.id.applyAsInt(this.cast(value)); }
    public int getIDForObject(Object value) { return this.func_148757_b(value); }

    /** getObjectById */
    public T func_148754_a(int id) { return this.byId.apply(id); }
    public T getObjectById(int id) { return this.func_148754_a(id); }

    /** containsKey */
    public boolean func_148741_d(Object name) { return this.byName.apply(String.valueOf(name)) != null; }
    public boolean containsKey(Object name) { return this.func_148741_d(name); }
    public boolean func_148753_b(int id) { return this.byId.apply(id) != null; }
    public boolean containsId(int id) { return this.func_148753_b(id); }

    /** getKeys */
    public java.util.Set<String> func_148742_b() {
        java.util.Set<String> keys = new java.util.LinkedHashSet<>();
        this.registry.forEach(value -> keys.add(this.name.apply(value)));
        return keys;
    }

    public java.util.Set<String> getKeys() { return this.func_148742_b(); }

    @SuppressWarnings("unchecked")
    private T cast(Object value) {
        return (T) value;
    }

    @Override
    public Iterator<T> iterator() {
        return this.registry.iterator();
    }

    public static final LegacyRegistry<Block> BLOCKS = new LegacyRegistry<>(net.minecraft.core.registries.BuiltInRegistries.BLOCK, LegacyBlockNames::block, LegacyBlockNames::name,
            LegacyBlockIds::block, LegacyBlockIds::id);
    public static final LegacyRegistry<Item> ITEMS = new LegacyRegistry<>(net.minecraft.core.registries.BuiltInRegistries.ITEM, LegacyItemForms::item, LegacyItemForms::name,
            LegacyItemForms::item, LegacyItemForms::id);
}
