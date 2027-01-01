package jp.ngt.ngtlib.sound;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** 音が 1 つだけの入れ物 */
public class SoundEventAccessorCustom extends WeighedSoundEvents {
    private final Sound sound;

    public SoundEventAccessorCustom(ResourceLocation location) {
        super(location, null);
        this.sound = new SoundCustom(location);
    }

    @Override
    public Sound getSound(RandomSource random) {
        return this.sound;
    }
}
