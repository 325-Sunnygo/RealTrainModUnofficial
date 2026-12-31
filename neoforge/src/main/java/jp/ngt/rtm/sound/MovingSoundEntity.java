package jp.ngt.rtm.sound;

import net.minecraft.world.entity.Entity;

/** エンティティに付く音 */
public class MovingSoundEntity extends MovingSoundCustom<Entity> {
    public MovingSoundEntity(Entity entity, Object sound, boolean repeat) {
        this(entity, sound, repeat, 16.0F);
    }

    /** 位置は最初の update で決まる */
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
