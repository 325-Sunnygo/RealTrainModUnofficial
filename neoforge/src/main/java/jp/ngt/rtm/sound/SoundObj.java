package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.io.ResourceLocationCustom;
import net.minecraft.sounds.SoundEvent;

/** 音の名前 (1.12.2) */
public class SoundObj {
    private final String name;
    private final ResourceLocationCustom location;
    private final SoundEvent sound;

    public SoundObj(String par1) {
        this.name = par1;
        this.location = new ResourceLocationCustom(par1);
        this.sound = SoundEvent.createVariableRangeEvent(this.location.toReal());
    }

    public SoundEvent getSound() {
        return this.sound;
    }

    public String getName() {
        return this.name;
    }

    public ResourceLocationCustom getResourceLocation() {
        return this.location;
    }
}
