package jp.ngt.rtm.rail;

import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.world.entity.Entity;

/** 線形を持つ物 */
public interface ILargeRail {
    RailMap getRailMap(Entity entity);
}
