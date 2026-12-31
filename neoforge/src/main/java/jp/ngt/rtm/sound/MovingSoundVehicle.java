package jp.ngt.rtm.sound;

import net.minecraft.world.entity.Entity;

/** 乗り物の音 */
public class MovingSoundVehicle extends MovingSoundEntity {
    protected boolean changePitch;

    public MovingSoundVehicle(Entity vehicle, Object sound, boolean repeat, boolean changePitch) {
        this(vehicle, sound, repeat, changePitch, 16.0F);
    }

    public MovingSoundVehicle(Entity vehicle, Object sound, boolean repeat, boolean changePitch, float range) {
        super(vehicle, sound, repeat, range);
        this.changePitch = changePitch;
    }
}
