package jp.ngt.mccompat.forge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** 旧 EntityJoinWorldEvent */
@Cancelable
public class EntityJoinWorldEvent extends EntityEvent {
    public final Level world;

    public EntityJoinWorldEvent(Entity entity, Level world) {
        super(entity);
        this.world = world;
    }

    public Level getWorld() {
        return this.world;
    }
}
