package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.SoundBuffer;
import com.portofino.realtrainmodunofficial.client.sound.LegacyStereo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.openal.AL10;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ステレオの RTM の音に 1.7.10 と同じ距離減衰 (音量 × (1 - 距離 / 可聴距離)) を掛ける */
@Mixin(Channel.class)
public abstract class LegacyStereoChannelMixin {
    @Shadow @Final private int source;
    @Unique private boolean rtmu$stereo;
    @Unique private float rtmu$volume = 1.0F;
    @Unique private float rtmu$distance;
    @Unique private Vec3 rtmu$pos = Vec3.ZERO;

    @Inject(method = "attachStaticBuffer", at = @At("TAIL"))
    private void rtmu$attachBuffer(SoundBuffer buffer, CallbackInfo ci) {
        this.rtmu$stereo = LegacyStereo.isStereo(buffer);
        this.rtmu$applyGain();
    }

    @Inject(method = "attachBufferStream", at = @At("HEAD"))
    private void rtmu$attachStream(AudioStream stream, CallbackInfo ci) {
        this.rtmu$stereo = stream instanceof LegacyStereo.Stream;
        this.rtmu$applyGain();
    }

    @Inject(method = "setVolume", at = @At("TAIL"))
    private void rtmu$setVolume(float volume, CallbackInfo ci) {
        this.rtmu$volume = volume;
        this.rtmu$applyGain();
    }

    @Inject(method = "setSelfPosition", at = @At("TAIL"))
    private void rtmu$setPosition(Vec3 pos, CallbackInfo ci) {
        this.rtmu$pos = pos;
        this.rtmu$applyGain();
    }

    @Inject(method = "linearAttenuation", at = @At("TAIL"))
    private void rtmu$setDistance(float distance, CallbackInfo ci) {
        this.rtmu$distance = distance;
    }

    @Inject(method = "disableAttenuation", at = @At("TAIL"))
    private void rtmu$noDistance(CallbackInfo ci) {
        this.rtmu$distance = 0.0F;
    }

    /** 毎 tick 呼ばれる。聞く側が動いた分を反映する。 */
    @Inject(method = "updateStream", at = @At("HEAD"))
    private void rtmu$update(CallbackInfo ci) {
        this.rtmu$applyGain();
    }

    @Unique
    private void rtmu$applyGain() {
        if (this.rtmu$stereo && this.rtmu$distance > 0.0F) {
            double d = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(this.rtmu$pos);
            AL10.alSourcef(this.source, AL10.AL_GAIN,
                    this.rtmu$volume * (float) Math.max(0.0D, 1.0D - d / this.rtmu$distance));
        }
    }
}
