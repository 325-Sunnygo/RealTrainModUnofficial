package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.sound.MovingSoundBase;
import jp.ngt.rtm.RTMConfig;
import net.minecraft.resources.ResourceLocation;

/** 本家 jp.ngt.rtm.sound.MovingSoundCustom */
public abstract class MovingSoundCustom<T> extends MovingSoundBase {
    protected final T entity;
    private float prevVolume = -1.0F;
    private float prevPitch = -1.0F;

    protected MovingSoundCustom(T entity, ResourceLocation sound, boolean repeat, float range) {
        super(sound);
        this.entity = entity;
        this.looping = repeat;
        this.volume = range / 16.0F;
    }

    @Override
    public void func_73660_a() {
        if (this.prevVolume >= 0.0F) {
            this.volume = this.prevVolume;
            this.prevVolume = -1.0F;
        }
        if (this.prevPitch >= 0.0F) {
            this.pitch = this.prevPitch;
            this.prevPitch = -1.0F;
        }
    }

    /** 次の update で反映する。鳴らし始めの音量は可聴距離を決めるので、ここで変えてはいけない。 */
    public void setVolume(float par1) {
        this.prevVolume = Math.max(par1 * RTMConfig.trainSoundVol, 0.0F);
    }

    public void setPitch(float par1) {
        this.prevPitch = Math.max(par1, 0.0F);
    }
}
