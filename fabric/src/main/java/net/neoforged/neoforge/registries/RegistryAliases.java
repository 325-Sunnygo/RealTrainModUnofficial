package net.neoforged.neoforge.registries;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** 旧 ID → 新 ID。書き込みは mod の初期化中 (単一スレッド) だけなので、読み出しに同期は要らない。 */
public final class RegistryAliases {
    private static final Map<Object, Map<ResourceLocation, ResourceLocation>> ALIASES = new IdentityHashMap<>();

    private RegistryAliases() {
    }

    static void add(Object registry, ResourceLocation from, ResourceLocation to) {
        ALIASES.computeIfAbsent(registry, key -> new HashMap<>()).put(from, to);
    }

    public static ResourceLocation resolve(Object registry, ResourceLocation id) {
        Map<ResourceLocation, ResourceLocation> aliases = ALIASES.get(registry);
        return aliases == null || id == null ? id : aliases.getOrDefault(id, id);
    }
}
