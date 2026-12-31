package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** NeoForge のメソッドを足す */
@Mixin(net.minecraft.client.renderer.blockentity.BlockEntityRenderer.class)
public interface BlockEntityRendererMixin<T extends BlockEntity>
        extends net.neoforged.neoforge.client.extensions.IBlockEntityRendererExtension<T> {
}
