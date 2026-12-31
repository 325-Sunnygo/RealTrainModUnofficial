package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import org.spongepowered.asm.mixin.Mixin;

/** NeoForge のメソッドを足す */
@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExtension {
}
