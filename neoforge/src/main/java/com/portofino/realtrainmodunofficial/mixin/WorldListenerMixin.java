package com.portofino.realtrainmodunofficial.mixin;

import jp.ngt.mccompat.world.WorldListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 世界の出来事をスクリプトの WorldListener へ */
@Mixin(ServerLevel.class)
public abstract class WorldListenerMixin {
    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void rtmu$block(BlockPos pos, BlockState old, BlockState now, int flags, CallbackInfo info) { WorldListener.block((Level) (Object) this, pos, old, now, flags); }

    @Inject(method = "levelEvent", at = @At("HEAD"))
    private void rtmu$effect(Player except, int type, BlockPos pos, int data, CallbackInfo info) { WorldListener.effect((Level) (Object) this, except, type, pos, data); }

    @Inject(method = "globalLevelEvent", at = @At("HEAD"))
    private void rtmu$broadcast(int type, BlockPos pos, int data, CallbackInfo info) { WorldListener.broadcast((Level) (Object) this, type, pos, data); }

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"))
    private void rtmu$breaking(int breaker, BlockPos pos, int progress, CallbackInfo info) { WorldListener.breaking((Level) (Object) this, breaker, pos, progress); }

    @Inject(method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V", at = @At("HEAD"))
    private void rtmu$sound(Player except, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed, CallbackInfo info) {
        WorldListener.sound((Level) (Object) this, except, x, y, z, sound.value(), source, volume, pitch);
    }
}
