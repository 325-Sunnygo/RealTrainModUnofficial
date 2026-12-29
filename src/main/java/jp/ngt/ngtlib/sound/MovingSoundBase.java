package jp.ngt.ngtlib.sound;

import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** net.minecraft.client.audio.MovingSound (1.7.10)。音量の区分と可聴距離も 1.7.10 の決め方に合わせる。 */
public abstract class MovingSoundBase extends AbstractSoundInstance implements TickableSoundInstance {

    /** donePlaying */
    public boolean isStopped;

    protected MovingSoundBase(ResourceLocation location) {
        super(location, SoundSource.MASTER, RandomSource.create());
        this.attenuation = SoundInstance.Attenuation.LINEAR;
    }

    /** 1.7.10 は音量の区分を sounds.json の category で決める */
    @Override
    public SoundSource getSource() {
        return ExternalSoundPackBridge.categoryOf(this.location);
    }

    /**
     * 1.7.10 の可聴距離は 16 × max(鳴らし始めの音量, 1) だけで決まり、sounds.json の音量は関係しない。
     * 今のエンジンは max(音量 × json の音量, 1) × attenuation_distance なので、同じ距離になる値を渡す。
     */
    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = super.resolve(manager);
        Sound s = this.sound;
        if (events != null && s != null && s != SoundManager.EMPTY_SOUND) {
            float played = Math.max(this.volume * s.getVolume().sample(this.random), 1.0F);
            int distance = Math.round(16.0F * Math.max(this.volume, 1.0F) / played);
            this.sound = new Sound(s.getLocation(), s.getVolume(), s.getPitch(), s.getWeight(), s.getType(),
                    s.shouldStream(), s.shouldPreload(), distance);
        }
        return events;
    }

    /** MovingSoundCustom.update */
    public void func_73660_a() {
    }

    /** MovingSound.update() */
    public void update() {
        this.func_73660_a();
    }

    @Override
    public void tick() {
        this.update();
    }

    @Override
    public boolean isStopped() {
        return this.isStopped;
    }

    /** MovingSoundCustom.stop(): donePlaying = true */
    public void stop() {
        this.isStopped = true;
    }

    /** 1.7.10 の ISound.getPositionedSoundLocation */
    public ResourceLocation getPositionedSoundLocation() {
        return this.location;
    }
}
