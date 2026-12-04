package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.sound.MovingSoundBase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/** jp.ngt.rtm.sound.MovingSoundCustom<T> */
public abstract class MovingSoundCustom<T> extends MovingSoundBase {

    protected final T entity;
    private float prevVolume = -1.0F;
    private float prevPitch = -1.0F;

    protected MovingSoundCustom(T entity, ResourceLocation sound, boolean repeat, float range) {
        super(sound, SoundSource.BLOCKS);
        this.entity = entity;
        this.looping = repeat;
        // Legacy behavior.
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
        this.updatePosition();
    }

    /** positionupdate (TileEntity/Entity up ) */
    protected void updatePosition() {
    }

    public void setVolume(float par1) {
        float v = Math.max(par1 * jp.ngt.rtm.RTMConfig.trainSoundVol, 0.0F);
        this.prevVolume = v;
        this.volume = v;
    }

    public void setPitch(float par1) {
        float p = Math.max(par1, 0.0F);
        this.prevPitch = p;
        this.pitch = p;
    }
}
