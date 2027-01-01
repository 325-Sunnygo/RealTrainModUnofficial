package jp.ngt.ngtlib.sound;

import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** 旧 MovingSound */
public abstract class MovingSoundBase extends AbstractSoundInstance implements TickableSoundInstance {

    public boolean isStopped;

    protected MovingSoundBase(ResourceLocation location) {
        super(location, SoundSource.MASTER, RandomSource.create());
        this.attenuation = SoundInstance.Attenuation.LINEAR;
    }

    /** 区分は category で決まる */
    @Override
    public SoundSource getSource() {
        return ExternalSoundPackBridge.categoryOf(this.location);
    }

    /** 可聴距離は 16 × max(最初の音量, 1) */
    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = super.resolve(manager);
        if (events == null) {
            events = this.file();
        }
        Sound s = this.sound;
        if (events != null && s != null && s != SoundManager.EMPTY_SOUND) {
            float played = Math.max(this.volume * s.getVolume().sample(this.random), 1.0F);
            int distance = Math.round(16.0F * Math.max(this.volume, 1.0F) / played);
            this.sound = new Sound(s.getLocation(), s.getVolume(), s.getPitch(), s.getWeight(), s.getType(),
                    s.shouldStream(), s.shouldPreload(), distance);
        }
        return events;
    }

    /** 1.12.2: sounds/~.ogg を直接指す名前 */
    private WeighedSoundEvents file() {
        String path = this.location.getPath();
        if (!path.startsWith("sounds/") || !path.endsWith(".ogg")
                || Minecraft.getInstance().getResourceManager().getResource(this.location).isEmpty()) {
            return null;
        }
        WeighedSoundEvents events = new SoundEventAccessorCustom(this.location);
        this.sound = events.getSound(this.random);
        return events;
    }

    /** update */
    public void func_73660_a() {
    }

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

    public void stop() {
        this.isStopped = true;
    }

    public ResourceLocation getPositionedSoundLocation() {
        return this.location;
    }
}
