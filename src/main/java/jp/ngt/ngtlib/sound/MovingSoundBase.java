package jp.ngt.ngtlib.sound;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** net.minecraft.client.audio.MovingSound (+ Movi */
public abstract class MovingSoundBase extends AbstractSoundInstance implements TickableSoundInstance {

    /** donePlaying */
    public boolean isStopped;

    protected MovingSoundBase(ResourceLocation location, SoundSource source) {
        super(location, source, RandomSource.create());
        this.looping = true;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
    }

    /** MovingSoundCustom.update / MovingSoundTileEnti */
    public void func_73660_a() {
    }

    /** MovingSound.update() */
    public void update() {
        this.func_73660_a();
    }

    @Override
    public void tick() {
        this.func_73660_a();
    }

    @Override
    public boolean isStopped() {
        return this.isStopped;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    /** MovingSoundCustom.stop(): donePlaying = true */
    public void stop() {
        this.isStopped = true;
    }
}
