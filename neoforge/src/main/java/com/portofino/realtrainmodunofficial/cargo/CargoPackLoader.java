package com.portofino.realtrainmodunofficial.cargo;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;
import jp.ngt.rtm.modelpack.cfg.ContainerConfig;
import jp.ngt.rtm.modelpack.cfg.FirearmConfig;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;

import java.util.ArrayList;
import java.util.List;

/** コンテナ・火砲の JSON を読む */
public final class CargoPackLoader {
    private static final Gson GSON = new Gson();
    private static final List<CargoDefinition> LOADED = new ArrayList<>();

    private CargoPackLoader() {
    }

    public static synchronized void begin() {
        LOADED.clear();
    }

    public static synchronized void end() {
        CargoRegistry.setDefinitions(LOADED);
        long container = LOADED.stream().filter(d -> d.getKind() == CargoDefinition.Kind.CONTAINER).count();
        RealTrainModUnofficial.LOGGER.info("[RTMU] 貨物パック: コンテナ {} / 火砲 {}", container, LOADED.size() - container);
    }

    public static synchronized boolean tryParse(JsonObject obj, String lowerFile, String packName) {
        boolean container = lowerFile.startsWith("modelcontainer_");
        if (!container && !lowerFile.startsWith("modelfirearm_")) return false;
        ModelConfig config = GSON.fromJson(obj, container ? ContainerConfig.class : FirearmConfig.class);
        config.init();
        if (config.getName() == null || config.getName().isBlank() || config.getModel().modelFile == null) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 名前かモデルがありません: {} ({})", lowerFile, packName);
        } else {
            OrderedPackTasks.publish(new CargoDefinition(packName, config), LOADED::add);
        }
        return true;
    }
}
