package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 場所ごとの音: 壊す */
@Mixin(LevelRenderer.class)
public abstract class BlockSoundBreakMixin {
    @ModifyExpressionValue(method = "levelEvent", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType rtmu$breakSound(SoundType original, int type, BlockPos pos, int data) {
        return IBlockExtension.soundTypeAt(original, Block.stateById(data), Minecraft.getInstance().level, pos, null);
    }
}
