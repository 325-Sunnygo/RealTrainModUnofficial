package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** 旧 EntityInteractEvent */
@Cancelable
public class EntityInteractEvent extends PlayerEvent {
    public final Entity target;

    public EntityInteractEvent(Player player, Entity target) {
        super(player);
        this.target = target;
    }
}
