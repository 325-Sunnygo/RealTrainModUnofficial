package com.portofino.realtrainmodunofficial.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** NeoForge のメソッドを足す */
@Mixin(net.minecraft.world.item.Item.class)
public abstract class ItemMixin implements net.neoforged.neoforge.common.extensions.IItemExtension {
}
