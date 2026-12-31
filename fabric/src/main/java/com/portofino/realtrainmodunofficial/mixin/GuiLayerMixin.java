package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** HUD のイベント */
@Mixin(Gui.class)
public class GuiLayerMixin {

    /** HUD の手前 */
    @Inject(method = "render", at = @At("HEAD"))
    private void rtmu$beforeGui(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.RenderGuiEvent.Pre(
            graphics, delta.getGameTimeDeltaPartialTick(false)));
    }

    @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
    private void rtmu$hotbarLayer(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (post(graphics, VanillaGuiLayers.HOTBAR)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void rtmu$crosshairLayer(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (post(graphics, VanillaGuiLayers.CROSSHAIR)) {
            ci.cancel();
        }
    }

    /** 取り消されたら true */
    private static boolean post(GuiGraphics graphics, net.minecraft.resources.ResourceLocation name) {
        RenderGuiLayerEvent.Pre event = new RenderGuiLayerEvent.Pre(graphics, name);
        NeoForge.EVENT_BUS.post(event);
        return event.isCanceled();
    }
}
