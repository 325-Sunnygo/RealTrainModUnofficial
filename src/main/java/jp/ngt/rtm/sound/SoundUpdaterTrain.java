package jp.ngt.rtm.sound;

import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.EnumNotch;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.modelpack.modelset.ModelSetVehicleBaseClient;
import net.minecraft.resources.ResourceLocation;

/** 本家 jp.ngt.rtm.sound.SoundUpdaterTrain */
public class SoundUpdaterTrain extends SoundUpdaterVehicle {
    private final EntityTrainBase theTrain;

    /** {警報, ベル} */
    private final MovingSoundEntity[] atsSound = new MovingSoundEntity[2];
    private int currentSignal;

    public SoundUpdaterTrain(EntityTrainBase train) {
        super(train);
        this.theTrain = train;
    }

    public SoundUpdaterTrain(Object soundHandler, EntityTrainBase train) {
        this(train);
    }

    @Override
    public void update() {
        EntityBogie bogie = this.theTrain.getBogie(this.theTrain.getTrainDirection());
        if (bogie == null) {
            return;
        }

        int signal = this.theTrain.getSignal();
        if (this.theTrain.isControlCar() && Math.abs(this.theTrain.getSpeed()) > 0.0F) {
            if (signal == 1 && this.currentSignal != 1) {
                this.stopAts(0);
                this.stopAts(1);
                ModelSetVehicleBaseClient<?> modelSet = this.modelSet();
                if (modelSet != null) {
                    this.atsSound[0] = new MovingSoundEntity(bogie, modelSet.sound_ATSChime, true);
                    soundManager().play(this.atsSound[0]);
                    this.atsSound[1] = new MovingSoundEntity(bogie, modelSet.sound_ATSBell, true);
                    soundManager().play(this.atsSound[1]);
                }
                this.currentSignal = 1;
            } else if (signal == -1 && this.currentSignal != -1) {
                this.stopAts(1);
                this.currentSignal = -1;
            }
        } else if (signal != -1 && this.currentSignal != 0) {
            this.stopAts(0);
            this.stopAts(1);
            this.currentSignal = 0;
        }

        super.update();
    }

    private void stopAts(int index) {
        if (this.atsSound[index] != null) {
            this.atsSound[index].stop();
        }
    }

    @Override
    protected ResourceLocation getSound(ModelSetVehicleBaseClient<?> modelset) {
        float speed = Math.abs(this.theTrain.getSpeed());
        if (speed > 0) {
            float acceleration = EnumNotch.getAcceleration(this.getNotch(), speed);
            if (speed < this.theTrain.getConfig().maxSpeed[0]) {
                return acceleration > 0.0F ? modelset.sound_S_A : modelset.sound_D_S;
            }
            return acceleration > 0.0F ? modelset.sound_Acceleration : modelset.sound_Deceleration;
        }
        return modelset.sound_Stop;
    }

    @Override
    protected boolean changePitch() {
        float speed = Math.abs(this.theTrain.getSpeed());
        return speed > 0 && speed >= this.theTrain.getConfig().maxSpeed[0];
    }

    @Override
    public float getSpeed() {
        return Math.abs(this.theTrain.getSpeed()) * 72.0F;
    }

    public float getMaxSpeed() {
        float[] maxSpeed = this.theTrain.getConfig().maxSpeed;
        return maxSpeed[maxSpeed.length - 1] * 72.0F;
    }

    public int getNotch() {
        Formation formation = this.theTrain.getFormation();
        return formation == null ? this.theTrain.isControlCar() ? this.theTrain.getNotch() : 0 : formation.getNotch();
    }

    public byte getState(int id) {
        return (byte) this.theTrain.getTrainStateData(id);
    }

    public boolean isComplessorActive() {
        return this.theTrain.complessorActive;
    }

    public int complessorCount() {
        return this.theTrain.brakeAirCount - EntityTrainBase.MIN_AIR_COUNT;
    }
}
