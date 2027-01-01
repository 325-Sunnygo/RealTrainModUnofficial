package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.player.Player;

/** 旧 PlayerEvent */
public class PlayerEvent extends Event {
    public final Player player, entityPlayer;

    public PlayerEvent(Player player) {
        this.player = player;
        this.entityPlayer = player;
    }

    public Player getEntityPlayer() {
        return this.player;
    }

    public static class PlayerLoggedInEvent extends PlayerEvent {
        public PlayerLoggedInEvent(Player player) {
            super(player);
        }
    }

    public static class PlayerLoggedOutEvent extends PlayerEvent {
        public PlayerLoggedOutEvent(Player player) {
            super(player);
        }
    }
}
