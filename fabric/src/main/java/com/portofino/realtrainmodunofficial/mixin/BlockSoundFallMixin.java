package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge の「場所ごとの SoundType」: 着地 */
@Mixin(LivingEntity.class)
public abstract class BlockSoundFallMixin {
    @ModifyExpressionValue(method = "playBlockFallSound", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType rtmu$fallSound(SoundType original) {
        LivingEntity self = (LivingEntity) (Object) this;
        BlockPos pos = BlockPos.containing(self.getX(), self.getY() - 0.2D, self.getZ());
        return IBlockExtension.soundTypeAt(original, self.level().getBlockState(pos), self.level(), pos, self);
    }
}
