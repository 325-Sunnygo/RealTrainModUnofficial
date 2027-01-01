package jp.ngt.rtm.util;

import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.pathfinder.Path;

/** 歩く道を探す。改札やレールを通れるかはブロックが答える */
public class PathNavigateCustom extends GroundPathNavigation {
    public PathNavigateCustom(Object entity, Object world) {
        super((Mob) EntityCompatUtil.unwrapEntity(entity), BlockUtil.toLevel(world));
        this.setCanPassDoors(true);
    }

    /** setEnterDoors */
    public void func_75490_c(boolean enter) {
        this.setCanPassDoors(enter);
    }

    /** setCanSwim */
    public void func_75495_e(boolean swim) {
        this.setCanFloat(swim);
    }

    /** getPathToXYZ */
    public Path func_75488_a(double x, double y, double z) {
        return this.createPath(x, y, z, 1);
    }

    /** getPathToEntityLiving */
    public Path func_75494_a(Object target) {
        Entity entity = EntityCompatUtil.unwrapEntity(target);
        return entity == null ? null : this.createPath(entity, 1);
    }
}
