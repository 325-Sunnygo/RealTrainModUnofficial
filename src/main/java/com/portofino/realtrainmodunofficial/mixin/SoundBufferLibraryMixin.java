package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.audio.SoundBuffer;
import com.portofino.realtrainmodunofficial.client.sound.LegacyStereo;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/** RTM の音のうちステレオの物に印を付ける (LegacyStereo) */
@Mixin(SoundBufferLibrary.class)
public abstract class SoundBufferLibraryMixin {
    @Inject(method = "getCompleteBuffer", at = @At("RETURN"), cancellable = true)
    private void rtmu$markBuffer(ResourceLocation id, CallbackInfoReturnable<CompletableFuture<SoundBuffer>> cir) {
        cir.setReturnValue(LegacyStereo.markBuffer(id, cir.getReturnValue()));
    }

    @Inject(method = "getStream", at = @At("RETURN"), cancellable = true)
    private void rtmu$markStream(ResourceLocation id, boolean loop, CallbackInfoReturnable<CompletableFuture<AudioStream>> cir) {
        cir.setReturnValue(LegacyStereo.markStream(id, cir.getReturnValue()));
    }
}
