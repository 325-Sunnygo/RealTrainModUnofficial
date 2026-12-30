package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.block.InstalledObjectBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** 架線柱は梯子として扱う */
@Mixin(LivingEntity.class)
public abstract class LadderMixin {
    @Shadow
    private Optional<BlockPos> lastClimbablePos;

    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void rtmu$linePole(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        BlockState state = self.getInBlockState();
        if (state.getBlock() instanceof InstalledObjectBlock block && !self.isSpectator()
                && block.isLadder(state, self.level(), self.blockPosition(), self)) {
            this.lastClimbablePos = Optional.of(self.blockPosition());
            cir.setReturnValue(true);
        }
    }
}
