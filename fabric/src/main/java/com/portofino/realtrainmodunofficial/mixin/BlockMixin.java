package com.portofino.realtrainmodunofficial.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** NeoForge のメソッドを足す */
@Mixin(net.minecraft.world.level.block.Block.class)
public abstract class BlockMixin implements net.neoforged.neoforge.common.extensions.IBlockExtension {
}
