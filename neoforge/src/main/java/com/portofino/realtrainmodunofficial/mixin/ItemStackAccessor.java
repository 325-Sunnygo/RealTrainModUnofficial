package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.7.10 の setItem 用 */
@Mixin(ItemStack.class)
public interface ItemStackAccessor {
    @Mutable
    @Final
    @Accessor("item")
    void rtmu$setItem(Item item);
}
