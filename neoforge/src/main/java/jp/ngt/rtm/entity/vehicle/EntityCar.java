package jp.ngt.rtm.entity.vehicle;

import jp.ngt.rtm.entity.RTMEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** 自動車 */
public class EntityCar extends EntityVehicle {
    public EntityCar(EntityType<? extends EntityCar> type, Level level) {
        super(type, level);
    }

    public EntityCar(Object world) {
        this(RTMEntities.NGTO_CAR.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }
}
