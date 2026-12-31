package net.neoforged.neoforge.client.event;

import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.Event;

/** ログイン・ログアウト */
public class ClientPlayerNetworkEvent extends Event {

    private final LocalPlayer player;

    protected ClientPlayerNetworkEvent(LocalPlayer player) {
        this.player = player;
    }

    public LocalPlayer getPlayer() {
        return this.player;
    }

    public static class LoggingIn extends ClientPlayerNetworkEvent {
        public LoggingIn(LocalPlayer player) {
            super(player);
        }
    }

    /** player は null もある */
    public static class LoggingOut extends ClientPlayerNetworkEvent {
        public LoggingOut(LocalPlayer player) {
            super(player);
        }
    }

    public static class Clone extends ClientPlayerNetworkEvent {
        public Clone(LocalPlayer player) {
            super(player);
        }
    }
}
