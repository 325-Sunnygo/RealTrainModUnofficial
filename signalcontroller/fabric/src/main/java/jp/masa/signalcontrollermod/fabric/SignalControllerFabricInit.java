package jp.masa.signalcontrollermod.fabric;

import jp.masa.signalcontrollermod.SignalControllerMod;
import net.fabricmc.api.ModInitializer;
import net.neoforged.bus.ShimEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Fabric の入口。NeoForge のローダーが行う生成とイベント送出を代わりに行う。 */
public final class SignalControllerFabricInit implements ModInitializer {
    @Override
    public void onInitialize() {
        ShimEventBus bus = new ShimEventBus();
        new SignalControllerMod(bus);
        bus.post(new RegisterPayloadHandlersEvent());
    }
}
