package com.portofino.realtrainmodunofficial.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** NeoForge のメソッドを足す */
@Mixin(net.minecraft.client.resources.model.BakedModel.class)
public interface BakedModelMixin extends net.neoforged.neoforge.client.extensions.IBakedModelExtension {
}
