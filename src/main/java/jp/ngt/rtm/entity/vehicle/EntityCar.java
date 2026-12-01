package jp.ngt.rtm.entity.vehicle;

import jp.ngt.rtm.entity.RTMEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** block EntityCar ( ) */
public class EntityCar extends EntityVehicle {
    public EntityCar(EntityType<? extends EntityCar> type, Level level) {
        super(type, level);
    }

    public EntityCar(Level level) {
        this(RTMEntities.NGTO_CAR.get(), level);
    }
}
