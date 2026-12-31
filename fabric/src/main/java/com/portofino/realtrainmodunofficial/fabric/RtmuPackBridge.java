package com.portofino.realtrainmodunofficial.fabric;

import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.RepositorySource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.ArrayList;
import java.util.List;

/** 生成したリソースパックを Fabric へ渡す */
public final class RtmuPackBridge {

    private static final List<RepositorySource> SOURCES = new ArrayList<>();

    private RtmuPackBridge() {
    }

    /** 後で使う */
    public static void install(AddPackFindersEvent event) {
        SOURCES.clear();
        SOURCES.addAll(event.getSources());
        if (!SOURCES.isEmpty()) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.info(
                "[RTMU/Fabric] 追加パック提供元を {} 件受け取りました", SOURCES.size());
        }
    }

    /** 一覧を作る時に呼ばれる */
    public static void collectInto(java.util.function.Consumer<Pack> consumer) {
        for (RepositorySource source : SOURCES) {
            try {
                source.loadPacks(consumer);
            } catch (Throwable t) {
                // 失敗しても残りは足す
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.error(
                    "[RTMU/Fabric] 追加パックの読み込みに失敗", t);
            }
        }
    }

    public static boolean hasSources() {
        return !SOURCES.isEmpty();
    }
}
