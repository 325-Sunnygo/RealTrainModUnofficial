package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 手を描く前のイベント */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void rtmu$renderHand(net.minecraft.client.player.AbstractClientPlayer player,
                                 float partialTick, float pitch, InteractionHand hand,
                                 float swingProgress, net.minecraft.world.item.ItemStack stack,
                                 float equipProgress, PoseStack poseStack,
                                 net.minecraft.client.renderer.MultiBufferSource buffer,
                                 int packedLight, CallbackInfo ci) {
        RenderHandEvent event = new RenderHandEvent(hand, poseStack, partialTick);
        NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
