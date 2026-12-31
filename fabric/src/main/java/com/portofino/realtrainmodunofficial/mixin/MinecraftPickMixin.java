package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 中クリック */
@Mixin(Minecraft.class)
public abstract class MinecraftPickMixin {
    @Shadow
    public HitResult hitResult;

    @Redirect(method = "pickBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getPickResult()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack rtmu$pick(Entity entity) {
        return entity.getPickedResult(this.hitResult);
    }
}
