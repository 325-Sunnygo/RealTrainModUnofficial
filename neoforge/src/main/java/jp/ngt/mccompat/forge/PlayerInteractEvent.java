package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 旧 PlayerInteractEvent */
@Cancelable
public class PlayerInteractEvent extends PlayerEvent {
    public enum Action {RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK, LEFT_CLICK_BLOCK}

    public final Action action;
    public final int x, y, z, face;
    public final Level world;

    public PlayerInteractEvent(Player player, Action action, int x, int y, int z, int face, Level world) {
        super(player);
        this.action = action;
        this.x = x;
        this.y = y;
        this.z = z;
        this.face = face;
        this.world = world;
    }
}
