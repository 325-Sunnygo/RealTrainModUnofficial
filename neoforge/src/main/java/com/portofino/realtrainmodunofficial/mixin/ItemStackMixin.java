package com.portofino.realtrainmodunofficial.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import jp.apple.appleextended.log.BlockLogHandler;
import jp.ngt.mccompat.ItemStackCompat;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

/** ダメージ値で種類が変わる旧アイテム */
@Mixin(ItemStack.class)
public class ItemStackMixin implements ItemStackCompat.Transmutable {
    @Shadow @Final @Mutable
    private Item item;
    @Shadow @Final @Mutable
    PatchedDataComponentMap components;

    @Override
    public void rtmu$become(ItemStack other) {
        this.item = other.getItem();
        this.components = PatchedDataComponentMap.fromPatch(this.item.components(), other.getComponentsPatch());
    }

    /** 設置の記録 */
    @WrapMethod(method = "useOn")
    private InteractionResult rtmu$log(UseOnContext context, Operation<InteractionResult> original) {
        return BlockLogHandler.watchPlace(context, () -> original.call(context));
    }
}
