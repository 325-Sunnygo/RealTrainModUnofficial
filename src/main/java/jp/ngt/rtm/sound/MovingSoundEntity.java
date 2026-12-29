package jp.ngt.rtm.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** 本家 jp.ngt.rtm.sound.MovingSoundEntity */
public class MovingSoundEntity extends MovingSoundCustom<Entity> {
    public MovingSoundEntity(Entity entity, Object sound, boolean repeat) {
        this(entity, sound, repeat, 16.0F);
    }

    /** 位置は最初の update で決まる (本家と同じ。それまでは可聴距離ぶんの音量なので、ここで置くと一瞬大きく鳴る)。 */
    public MovingSoundEntity(Entity entity, Object sound, boolean repeat, float range) {
        super(entity, ClientSounds.location(sound), repeat, range);
    }

    @Override
    public void func_73660_a() {
        if (this.entity.isRemoved()) {
            this.stop();
            return;
        }
        this.x = (float) this.entity.getX();
        this.y = (float) this.entity.getY();
        this.z = (float) this.entity.getZ();
        super.func_73660_a();
    }
}
