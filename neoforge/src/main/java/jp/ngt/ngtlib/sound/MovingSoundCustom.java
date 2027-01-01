package jp.ngt.ngtlib.sound;

import jp.ngt.rtm.sound.ClientSounds;

/** 名前で鳴らす音 (1.12.2) */
public class MovingSoundCustom extends MovingSoundBase {
    private float nextVolume = -1.0F, nextPitch = -1.0F;

    public MovingSoundCustom(String sound, boolean repeat) {
        super(ClientSounds.location(sound));
        this.looping = repeat;
    }

    @Override
    public void func_73660_a() {
        if (this.nextVolume >= 0.0F) {
            this.volume = this.nextVolume;
            this.nextVolume = -1.0F;
        }
        if (this.nextPitch >= 0.0F) {
            this.pitch = this.nextPitch;
            this.nextPitch = -1.0F;
        }
    }

    public void setVolume(float par1) {
        this.nextVolume = Math.max(par1, 0.0F);
    }

    public void setVolumeRaw(float par1) {
        this.setVolume(par1);
    }

    public void setPitch(float par1) {
        this.nextPitch = Math.max(par1, 0.0F);
    }

    /** 聞こえる距離は最初の音量で決まる */
    public void setSoundRange(float range) {
        this.volume = range / 16.0F;
    }
}
