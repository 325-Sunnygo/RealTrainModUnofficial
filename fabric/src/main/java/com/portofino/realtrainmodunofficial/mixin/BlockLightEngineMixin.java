package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 設置物の明るさを場所ごとに決める */
@Mixin(BlockLightEngine.class)
public abstract class BlockLightEngineMixin {

    @Inject(method = "getEmission", at = @At("RETURN"), cancellable = true)
    private void rtmu$dynamicEmission(long packedPos, BlockState state,
                                      CallbackInfoReturnable<Integer> cir) {
        // RTMU のブロックだけ
        if (!(state.getBlock()
                instanceof com.portofino.realtrainmodunofficial.block.InstalledObjectBlock) && !(state.getBlock() instanceof com.portofino.realtrainmodunofficial.block.MiniatureBlock)) {
            return;
        }
        try {
            LightChunkGetter chunkSource = ((LightEngineAccessor) (Object) this).rtmu$getChunkSource();
            BlockGetter level = chunkSource == null ? null : chunkSource.getLevel();
            if (level == null) {
                return;
            }
            BlockPos pos = BlockPos.of(packedPos);
            // 読み込み前なら null。標準の値のまま
            if (state.getBlock() instanceof com.portofino.realtrainmodunofficial.block.MiniatureBlock miniature) {
                cir.setReturnValue(miniature.getLightEmission(state,level,pos));
                return;
            }
            if (level.getBlockEntity(pos)
                    instanceof com.portofino.realtrainmodunofficial.blockentity
                        .InstalledObjectBlockEntity be) {
                int emission = com.portofino.realtrainmodunofficial.block.InstalledObjectBlock
                    .dynamicLightEmission(be);
                if (emission > cir.getReturnValueI()) {
                    cir.setReturnValue(emission);
                }
            }
        } catch (Throwable ignored) {
            // 光源計算は止めない
        }
    }
}
