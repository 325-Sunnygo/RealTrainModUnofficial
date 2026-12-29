package jp.ngt.rtm.sound;

import jp.ngt.rtm.entity.train.EntityTrainBase;

/** 本家 jp.ngt.rtm.sound.MovingSoundTrain */
public class MovingSoundTrain extends MovingSoundVehicle {
    public MovingSoundTrain(EntityTrainBase train, Object sound, boolean repeat, boolean changePitch) {
        this(train, sound, repeat, changePitch, 16.0F);
    }

    public MovingSoundTrain(EntityTrainBase train, Object sound, boolean repeat, boolean changePitch, float range) {
        super(train, sound, repeat, changePitch, range);
    }

    @Override
    public void func_73660_a() {
        super.func_73660_a();
        if (this.changePitch) {
            EntityTrainBase train = (EntityTrainBase) this.entity;
            float[] maxSpeed = train.getConfig().maxSpeed;
            float f0 = maxSpeed[0];
            this.pitch = (Math.abs(train.getSpeed()) - f0) / (maxSpeed[maxSpeed.length - 1] - f0) + 1.0F;
        }
    }
}
