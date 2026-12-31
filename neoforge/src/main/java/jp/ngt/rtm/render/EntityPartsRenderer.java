package jp.ngt.rtm.render;

import net.minecraft.world.entity.Entity;

/** エンティティの描画 */
public abstract class EntityPartsRenderer extends PartsRenderer {

    public EntityPartsRenderer(String... par1) {
        super(par1);
    }

    public int getTick(Object entity) {
        markTimeAccessed();
        return entity instanceof Entity e ? e.tickCount : 0;
    }

    @Override
    public net.minecraft.world.level.Level getWorld(Object entity) {
        return entity instanceof Entity e ? e.level() : null;
    }

    public boolean onGround(Object entity) {
        return !(entity instanceof Entity e) || e.onGround();
    }
}
