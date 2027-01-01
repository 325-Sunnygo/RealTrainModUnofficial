package jp.apple.appleextended.reloader;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** タイトル画面の右上のボタン */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class ReloadGuiHandler {
    private static Button button;

    private ReloadGuiHandler() {
    }

    @SubscribeEvent
    public static void onGuiInit(ScreenEvent.Init.Post event) {
        button = null;
        if (event.getScreen() instanceof TitleScreen screen) {
            button = Button.builder(Component.empty(), pressed -> PackReloader.startReload())
                .bounds(screen.width - 105, 5, 100, 20).build();
            update();
            event.addListener(button);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (button != null && button.active == PackReloader.isSystemBusy()) {
            update();
        }
    }

    private static void update() {
        boolean busy = PackReloader.isSystemBusy();
        button.active = !busy;
        button.setMessage(Component.literal(busy ? "§7Loading..." : "§bReLoad Packs"));
    }
}
