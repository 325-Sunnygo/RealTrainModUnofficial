package com.portofino.realtrainmodunofficial.installedobject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class InstalledObjectRegistry {
    private static final List<InstalledObjectDefinition> ALL = new ArrayList<>();
    private static final Map<String, InstalledObjectDefinition> BY_ID = new HashMap<>();
    private static final Map<String, InstalledObjectDefinition> FALLBACK_BY_ID = new HashMap<>();
    private static final java.util.Set<String> MISSING_IDS = new java.util.HashSet<>();
    private static final Map<InstalledObjectCategory, List<InstalledObjectDefinition>> BY_CATEGORY =
        new EnumMap<>(InstalledObjectCategory.class);

    /** 定義を入れ替えるたびに増える。設置物が引いた定義を覚えておくため。 */
    private static volatile int revision;

    private InstalledObjectRegistry() {
    }

    public static int revision() {
        return revision;
    }

    public static void setDefinitions(List<InstalledObjectDefinition> definitions) {
        ALL.clear();
        BY_ID.clear();
        FALLBACK_BY_ID.clear();
        MISSING_IDS.clear();
        BY_CATEGORY.clear();
        for (InstalledObjectDefinition definition : definitions) {
            InstalledObjectDefinition previous = BY_ID.put(definition.getId(), definition);
            if (previous != null) {
                ALL.remove(previous);
                List<InstalledObjectDefinition> existing = BY_CATEGORY.get(previous.getCategory());
                if (existing != null) {
                    existing.remove(previous);
                }
            }
            ALL.add(definition);
            BY_CATEGORY.computeIfAbsent(definition.getCategory(), key -> new ArrayList<>()).add(definition);
        }
        ALL.sort(Comparator.comparing(InstalledObjectDefinition::getDisplayName, String.CASE_INSENSITIVE_ORDER));
        for (List<InstalledObjectDefinition> list : BY_CATEGORY.values()) {
            list.sort(Comparator.comparing(InstalledObjectDefinition::getDisplayName, String.CASE_INSENSITIVE_ORDER));
        }
        revision++;
    }

    public static InstalledObjectDefinition getById(String id) {
        if (id == null) return null;
        InstalledObjectDefinition found = BY_ID.get(id);
        if (found != null) return found;
        found = FALLBACK_BY_ID.get(id);
        if (found != null) return found;
        if (MISSING_IDS.contains(id)) return null;
        // 旧 ID の読み替え: 種別は推測で付いていた時期があり、パック名はファイル名の変更で変わる。
        String[] parts = id.split(":", 3);
        if (parts.length == 3) {
            InstalledObjectDefinition samePack = null;
            InstalledObjectDefinition sameCategory = null;
            for (InstalledObjectDefinition def : ALL) {
                String[] own = def.getId().split(":", 3);
                if (own.length != 3 || !own[2].equals(parts[2])) continue;
                if (samePack == null && own[1].equals(parts[1])) samePack = def;
                if (sameCategory == null && own[0].equals(parts[0])) sameCategory = def;
            }
            found = samePack != null ? samePack : sameCategory;
            if (found != null) {
                FALLBACK_BY_ID.put(id, found);
                return found;
            }
        }
        MISSING_IDS.add(id);
        return null;
    }

    public static List<InstalledObjectDefinition> getByCategory(InstalledObjectCategory category) {
        return List.copyOf(BY_CATEGORY.getOrDefault(category, List.of()));
    }

    /** bare name (id "category:pack:name" */
    public static InstalledObjectDefinition getByBareName(String bareName, InstalledObjectCategory preferred) {
        if (bareName == null || bareName.isEmpty()) return null;
        if (preferred != null) {
            for (InstalledObjectDefinition def : BY_CATEGORY.getOrDefault(preferred, List.of())) {
                if (def.getBareName().equalsIgnoreCase(bareName)) return def;
            }
        }
        for (InstalledObjectDefinition def : ALL) {
            if (def.getBareName().equalsIgnoreCase(bareName)) return def;
        }
        return null;
    }

    public static List<InstalledObjectDefinition> getAll() {
        return List.copyOf(ALL);
    }
}
