package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.block.InstalledObjectBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** 設置物の爆発耐性を種類ごとに決める */
@Mixin(ExplosionDamageCalculator.class)
public abstract class ExplosionResistanceMixin {
    @Inject(method = "getBlockExplosionResistance", at = @At("HEAD"), cancellable = true)
    private void rtmu$installedObject(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state,
                                      FluidState fluid, CallbackInfoReturnable<Optional<Float>> cir) {
        if (state.getBlock() instanceof InstalledObjectBlock block) {
            cir.setReturnValue(Optional.of(block.getExplosionResistance(state, level, pos, explosion)));
        }
    }
}
