package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge の「場所ごとの SoundType」: 叩く音 */
@Mixin(MultiPlayerGameMode.class)
public abstract class BlockSoundHitMixin {
    @ModifyExpressionValue(method = "continueDestroyBlock", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType rtmu$hitSound(SoundType original, BlockPos pos, Direction side) {
        Minecraft mc = Minecraft.getInstance();
        return IBlockExtension.soundTypeAt(original, mc.level.getBlockState(pos), mc.level, pos, mc.player);
    }
}
