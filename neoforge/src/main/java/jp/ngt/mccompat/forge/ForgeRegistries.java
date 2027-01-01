package jp.ngt.mccompat.forge;

import jp.ngt.mccompat.LegacyBlockNames;
import jp.ngt.mccompat.LegacyItemForms;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 旧 ForgeRegistries。読むだけ */
@SuppressWarnings("unused")
public final class ForgeRegistries {
    public static final Entries<Block> BLOCKS = new Entries<>(BuiltInRegistries.BLOCK, LegacyBlockNames::block);
    public static final Entries<Item> ITEMS = new Entries<>(BuiltInRegistries.ITEM, LegacyItemForms::item);
    public static final Entries<MobEffect> POTIONS = new Entries<>(BuiltInRegistries.MOB_EFFECT, null);
    public static final Entries<SoundEvent> SOUND_EVENTS = new Entries<>(BuiltInRegistries.SOUND_EVENT, null);
    public static final Entries<EntityType<?>> ENTITIES = new Entries<>(BuiltInRegistries.ENTITY_TYPE, null);

    private ForgeRegistries() {
    }

    /** old: 旧い名前からの探し方 */
    public record Entries<T>(Registry<T> registry, Function<String, T> old) implements Iterable<T> {
        /** 無ければ null */
        public T getValue(Object key) {
            T found = this.old == null ? null : this.old.apply(key.toString());
            return found != null ? found : this.registry.getOptional(net.minecraft.resources.ResourceLocation.tryParse(key.toString())).orElse(null);
        }

        public jp.ngt.mccompat.ResourceLocation getKey(T value) {
            var id = this.registry.getKey(value);
            return id == null ? null : new jp.ngt.mccompat.ResourceLocation(id.toString());
        }

        public boolean containsKey(Object key) { return this.getValue(key) != null; }

        public boolean containsValue(T value) { return this.registry.getKey(value) != null; }

        public Set<jp.ngt.mccompat.ResourceLocation> getKeys() {
            return this.registry.keySet().stream().map(id -> new jp.ngt.mccompat.ResourceLocation(id.toString())).collect(Collectors.toSet());
        }

        public Collection<T> getValuesCollection() { return this.registry.stream().toList(); }

        @Override
        public Iterator<T> iterator() { return this.registry.iterator(); }
    }
}
