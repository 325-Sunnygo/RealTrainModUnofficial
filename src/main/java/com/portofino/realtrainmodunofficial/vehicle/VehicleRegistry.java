package com.portofino.realtrainmodunofficial.vehicle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class VehicleRegistry {
    private static final List<VehicleDefinition> DEFINITIONS = new ArrayList<>();
    private static final Map<String, VehicleDefinition> BY_ID = new HashMap<>();
    private static int selectedIndex = 0;

    private VehicleRegistry() {
    }

    public static void setDefinitions(List<VehicleDefinition> defs) {
        DEFINITIONS.clear();
        BY_ID.clear();
        // model ModelSet (serverSE/guiSE) set …
        jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.clearModelSetCache();
        jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter.clearCache();
        jp.ngt.rtm.modelpack.cfg.VehicleConfigAdapter.clearCache();
        Map<String, VehicleDefinition> unique = new LinkedHashMap<>();
        for (VehicleDefinition d : defs) {
            if (d == null) {
                continue;
            }
            unique.put(d.getId(), d);
        }
        for (VehicleDefinition d : unique.values()) {
            DEFINITIONS.add(d);
            BY_ID.put(d.getId(), d);
        }
        if (selectedIndex >= DEFINITIONS.size()) {
            selectedIndex = 0;
        }
    }

    public static List<VehicleDefinition> getAll() {
        return List.copyOf(DEFINITIONS);
    }

    public static VehicleDefinition getById(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static VehicleDefinition getSelected() {
        if (DEFINITIONS.isEmpty()) return null;
        if (selectedIndex < 0 || selectedIndex >= DEFINITIONS.size()) selectedIndex = 0;
        return DEFINITIONS.get(selectedIndex);
    }

    public static void setSelectedIndex(int i) {
        if (i >= 0 && i < DEFINITIONS.size()) selectedIndex = i;
    }
}
