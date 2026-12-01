package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.client.PackRequirementWarnings;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

// class dedicatedserver
@Mod(value = RealTrainModUnofficial.MODID, dist = Dist.CLIENT)
// EventBusSubscriber use @SubscribeEvent …
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public class RealTrainModUnofficialClient {
    public RealTrainModUnofficialClient(ModContainer container) {
        // RTM.cfg inner register (file directly )
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // client set
        com.portofino.realtrainmodunofficial.script.TrainScriptSystem.getInstance().initialize();
        com.portofino.realtrainmodunofficial.client.SodiumCompat.report();
        // KaizPatchX processing (ModelPackManager) due tomodel
        jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.clearModelSetCache();
        com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader.reload();
        PackRequirementWarnings.refresh();
        com.portofino.realtrainmodunofficial.client.VehicleVisualSettings.load();
        // (GitHub check) execute
        com.portofino.realtrainmodunofficial.online.RtmuOnlineServices.init();
        // RTMU set ( / height) file from
    }

    /** world RTMU set server sync ( up server reference ) */
    @SubscribeEvent
    static void onLoggingIn(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        com.portofino.realtrainmodunofficial.client.ServerPackClient.begin();
    }

    /** world cache */
    @SubscribeEvent
    static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        com.portofino.realtrainmodunofficial.client.ServerPackClient.end();
        com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer.clear();
        com.portofino.realtrainmodunofficial.client.signboard.FontImage.clearCache();
        com.portofino.realtrainmodunofficial.client.signboard.tt.TimeTableManager.INSTANCE.invalidate();
    }
}
