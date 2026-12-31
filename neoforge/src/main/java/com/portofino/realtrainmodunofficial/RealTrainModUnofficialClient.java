package com.portofino.realtrainmodunofficial;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** 画面側の mod 本体 */
@Mod(value = RealTrainModUnofficial.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public class RealTrainModUnofficialClient {
    public RealTrainModUnofficialClient(ModContainer container) {
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        com.portofino.realtrainmodunofficial.client.SodiumCompat.report();
        jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.clearModelSetCache();
        com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader.reload();
    }

    @SubscribeEvent
    static void onLoggingIn(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        com.portofino.realtrainmodunofficial.client.ServerPackClient.begin();
    }

    @SubscribeEvent
    static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        com.portofino.realtrainmodunofficial.client.render.RailwayRenderer.reset();
        com.portofino.realtrainmodunofficial.client.render.VehicleVisibility.clear();
        com.portofino.realtrainmodunofficial.client.ServerPackClient.end();
        jp.ngt.rtm.entity.train.util.FormationManager.getInstance(true).clearFormations();
        com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer.clear();
        com.portofino.realtrainmodunofficial.client.signboard.FontImage.clearCache();
    }
}
