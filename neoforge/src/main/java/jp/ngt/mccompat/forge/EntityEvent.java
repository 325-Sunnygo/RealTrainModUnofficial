package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.Entity;

/** 旧 EntityEvent */
public class EntityEvent extends Event {
    public final Entity entity;

    public EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }
}
