package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 先に作った BlockEntity を後から置く */
@Mixin(BlockEntity.class)
public interface BlockEntityPositionAccessor {
    @Mutable
    @Accessor("worldPosition")
    void rtmu$setWorldPosition(BlockPos pos);
}
