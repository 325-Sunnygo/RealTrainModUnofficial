package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge の「場所ごとの SoundType」: 足音 */
@Mixin(Entity.class)
public abstract class BlockSoundEntityMixin {
    @ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType rtmu$stepSound(SoundType original, BlockPos pos, BlockState state) {
        Entity self = (Entity) (Object) this;
        return IBlockExtension.soundTypeAt(original, state, self.level(), pos, self);
    }
}
