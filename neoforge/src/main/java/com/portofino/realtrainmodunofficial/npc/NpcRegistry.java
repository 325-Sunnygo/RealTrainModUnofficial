package com.portofino.realtrainmodunofficial.npc;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** NPC の JSON を読む */
public final class NpcRegistry {

    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();
    private static final Map<String, NpcDefinition> BY_ID = new LinkedHashMap<>();
    private static final List<NpcDefinition> LOADING = new ArrayList<>();

    public static synchronized void begin() {
        LOADING.clear();
    }

    public static synchronized void end() {
        BY_ID.clear();
        for (NpcDefinition def : LOADING) {
            BY_ID.put(def.getId(), def);
        }
        RealTrainModUnofficial.LOGGER.info("[RTMU] NPC パック: {} 件", BY_ID.size());
    }

    public static synchronized boolean tryParse(JsonObject obj, String lowerFile, String packName) {
        if (!lowerFile.startsWith("modelnpc_")) {
            return false;
        }
        var config = GSON.fromJson(obj, jp.ngt.rtm.modelpack.cfg.NPCConfig.class);
        config.init();
        if (config.getName() == null || config.getName().isBlank()) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 名前がありません: {} ({})", lowerFile, packName);
        } else {
            OrderedPackTasks.publish(new NpcDefinition(packName, config), LOADING::add);
        }
        return true;
    }

    public static synchronized NpcDefinition getById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        NpcDefinition def = BY_ID.get(id);
        if (def != null) {
            return def;
        }
        for (NpcDefinition candidate : BY_ID.values()) {
            if (candidate.getId().equalsIgnoreCase(id)) {
                return candidate;
            }
        }
        return null;
    }

    public static synchronized NpcDefinition getDefault() {
        return BY_ID.isEmpty() ? null : BY_ID.values().iterator().next();
    }

    public static synchronized List<NpcDefinition> getAll() {
        return new ArrayList<>(BY_ID.values());
    }

    private NpcRegistry() {
    }
}
