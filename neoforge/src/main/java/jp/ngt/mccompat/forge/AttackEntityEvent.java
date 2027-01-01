package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** 旧 AttackEntityEvent */
@Cancelable
public class AttackEntityEvent extends PlayerEvent {
    public final Entity target;

    public AttackEntityEvent(Player player, Entity target) {
        super(player);
        this.target = target;
    }

    public Entity getTarget() {
        return this.target;
    }
}
