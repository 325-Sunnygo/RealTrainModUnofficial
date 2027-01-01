package jp.apple.appleextended;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/** AppleExtended の音 */
public final class AppleSound {
    public static final SoundEvent ATS_CHIME = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("rtm", "ats.chime"));

    private AppleSound() {
    }
}
