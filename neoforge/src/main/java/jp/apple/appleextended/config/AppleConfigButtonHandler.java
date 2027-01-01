package jp.apple.appleextended.config;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** ポーズ画面の右上に設定のボタンを足す */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class AppleConfigButtonHandler {
    private AppleConfigButtonHandler() {
    }

    @SubscribeEvent
    public static void onInitGui(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof PauseScreen screen && screen.showsPauseMenu()) {
            event.addListener(Button.builder(Component.literal("AppleExtended Config"),
                button -> Minecraft.getInstance().setScreen(new AppleConfigScreen(screen))).bounds(screen.width - 135, 5, 130, 20).build());
            event.addListener(Button.builder(Component.literal("RTMU設定"),
                button -> Minecraft.getInstance().setScreen(new com.portofino.realtrainmodunofficial.client.screen.RtmuSettingsScreen(screen)))
                .bounds(screen.width - 135, 29, 130, 20).build());
        }
    }
}
