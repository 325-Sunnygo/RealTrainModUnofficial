package com.portofino.realtrainmodunofficial.fabric;

import net.neoforged.neoforge.common.NeoForge;

/** @EventBusSubscriber の付いたクラス */
public final class RtmuSubscribers {

    /** 両方 */
    private static final String[] COMMON = {
        "com.portofino.realtrainmodunofficial.TrainCommands",
        "jp.ngt.rtm.entity.RTMEntityAttributes",
    };

    /** 画面側だけ */
    private static final String[] CLIENT = {
        "com.portofino.realtrainmodunofficial.RealTrainModUnofficialClient",
        "com.portofino.realtrainmodunofficial.RealTrainModUnofficialClientModEvents",
        "com.portofino.realtrainmodunofficial.client.TrainControlKeyHandler",
        "com.portofino.realtrainmodunofficial.client.TrainHudOverlay",
        "com.portofino.realtrainmodunofficial.client.RtmViewMode",
        "com.portofino.realtrainmodunofficial.client.renderer.MuzzleFlashRenderer",
        "com.portofino.realtrainmodunofficial.client.camera.CameraClientEvents",
        "com.portofino.realtrainmodunofficial.client.render.BallastModelHook",
        "com.portofino.realtrainmodunofficial.client.render.RailDrawQueue",
        "com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer",
        "jp.ngt.rtm.event.RTMTickHandlerClient",
    };

    private RtmuSubscribers() {
    }

    public static void registerCommon() {
        register(COMMON);
    }

    public static void registerClient() {
        register(CLIENT);
        RtmuFabricInit.MOD_BUS.register(com.portofino.realtrainmodunofficial.RealTrainModUnofficialClient.class);
    }

    /** バスは注釈から読む */
    private static void register(String[] names) {
        for (String name : names) {
            try {
                Class<?> clazz = Class.forName(name);
                net.neoforged.fml.common.EventBusSubscriber annotation =
                    clazz.getAnnotation(net.neoforged.fml.common.EventBusSubscriber.class);
                boolean modBus = annotation != null
                    && annotation.bus() == net.neoforged.fml.common.EventBusSubscriber.Bus.MOD;
                if (modBus) {
                    RtmuFabricInit.MOD_BUS.register(clazz);
                } else {
                    NeoForge.EVENT_BUS.register(clazz);
                }
            } catch (Throwable t) {
                // 失敗しても残りは登録する
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.error(
                    "[RTMU/Fabric] イベント購読の登録に失敗: {}", name, t);
            }
        }
    }
}
