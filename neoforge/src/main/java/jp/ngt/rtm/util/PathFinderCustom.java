package jp.ngt.rtm.util;

import jp.ngt.mccompat.EntityCompatUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Path;

/** 1 回だけ道を探す */
public final class PathFinderCustom {
    private PathFinderCustom() {
    }

    /** 道が無ければ null */
    public static Path getPathEntityToEntity(Object entity, Object target, float range, boolean door, boolean breakDoor, boolean avoidWater, boolean swim) {
        return search(entity, EntityCompatUtil.unwrapEntity(target).blockPosition(), range, door, breakDoor, swim);
    }

    public static Path getEntityPathToXYZ(Object entity, int x, int y, int z, float range, boolean door, boolean breakDoor, boolean avoidWater, boolean swim) {
        return search(entity, new BlockPos(x, y, z), range, door, breakDoor, swim);
    }

    private static Path search(Object entity, BlockPos target, float range, boolean door, boolean breakDoor, boolean swim) {
        Mob mob = (Mob) EntityCompatUtil.unwrapEntity(entity);
        PathNavigateCustom navigation = new PathNavigateCustom(mob, mob.level());
        navigation.setCanPassDoors(door);
        navigation.setCanOpenDoors(breakDoor);
        navigation.setCanFloat(swim);
        return navigation.createPath(target, 1, (int) range);
    }
}
