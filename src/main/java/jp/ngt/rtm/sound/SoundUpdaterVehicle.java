package jp.ngt.rtm.sound;

import net.minecraft.world.entity.Entity;

/** jp.ngt.rtm.sound.SoundUpdaterVehicle */
public class SoundUpdaterVehicle extends SoundUpdaterTrain {
    public SoundUpdaterVehicle(Entity vehicle) {
        super(vehicle);
    }

    public SoundUpdaterVehicle(Object soundHandler, Entity vehicle) {
        super(soundHandler, vehicle);
    }
}
