package com.portofino.realtrainmodunofficial.pack;

import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/** front vehicle rail script front… */
public final class PackPrerequisiteCheck {

    /** warning count (samefront ) */
    private static final int MAX_LISTED = 40;

    /** reference warning */
    private static final List<String> MISSING = new ArrayList<>();

    private PackPrerequisiteCheck() {
    }

    /** ( warning check) */
    public static synchronized boolean hasMissing() {
        return !MISSING.isEmpty();
    }

    /** list (display for up ) */
    public static synchronized List<String> getMissing() {
        return Collections.unmodifiableList(new ArrayList<>(MISSING));
    }

    /** rear call front ( ) */
    public static void verify() {
        List<String> missing = new ArrayList<>();
        // ★same ( , script)
        Map<String, Boolean> resolved = new HashMap<>();

        for (VehicleDefinition def : VehicleRegistry.getAll()) {
            String path = def == null ? null : def.getScriptPath();
            if (path == null || path.isBlank()) {
                continue;
            }
            boolean ok = resolved.computeIfAbsent(def.getPackName() + '\0' + path,
                k -> resolvable(path, () -> VehiclePackLoader.readScriptContent(def)));
            if (!ok) {
                missing.add(String.format("車両 %s (パック: %s) → %s", def.getId(), def.getPackName(), path));
            }
        }

        for (RailDefinition def : RailRegistry.getAll()) {
            String path = def == null ? null : def.getScriptPath();
            if (path == null || path.isBlank()) {
                continue;
            }
            boolean ok = resolved.computeIfAbsent(def.getPackName() + '\0' + path,
                k -> resolvable(path, () -> RailPackLoader.readScriptContent(def)));
            if (!ok) {
                missing.add(String.format("レール %s (パック: %s) → %s", def.getId(), def.getPackName(), path));
            }
        }

        com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.info(
            "[RTMU] prerequisite check: {} scripts, {} missing", resolved.size(), missing.size());
        synchronized (PackPrerequisiteCheck.class) {
            MISSING.clear();
            MISSING.addAll(missing.size() > MAX_LISTED ? missing.subList(0, MAX_LISTED) : missing);
            if (missing.size() > MAX_LISTED) {
                MISSING.add(String.format("... 他 %d 件", missing.size() - MAX_LISTED));
            }
        }
        if (missing.isEmpty()) {
            return;
        }
        // server from log
        com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
            "[RTMU] {}", buildMessage(missing));
    }

    /** script ( 1 O(1)) */
    private static boolean resolvable(String scriptPath, Supplier<String> fullRead) {
        try {
            if (jp.ngt.ngtlib.io.NGTFileLoader.findAsset(scriptPath) != null) {
                return true;
            }
        } catch (Exception ignored) {
            // down check
        }
        try {
            return fullRead.get() != null;
        } catch (Exception e) {
            return false;
        }
    }

    private static String buildMessage(List<String> missing) {
        StringBuilder sb = new StringBuilder();
        sb.append("前提パックが足りません。以下の定義が参照しているスクリプトが、")
          .append("導入済みのどのパックにも見つかりませんでした。\n")
          .append("(定義だけのパックを入れて、実体を持つ前提パックを入れ忘れているときに起きます)\n\n");
        int shown = Math.min(missing.size(), MAX_LISTED);
        for (int i = 0; i < shown; i++) {
            sb.append("  ").append(missing.get(i)).append('\n');
        }
        if (missing.size() > shown) {
            sb.append("  ... 他 ").append(missing.size() - shown).append(" 件\n");
        }
        return sb.toString();
    }
}
