package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** ワールドを出る時のイベント。Fabric API の DISCONNECT は通信のスレッドで来るので、GPU を片付けられない */
@Mixin(Minecraft.class)
public class MinecraftLogoutMixin {
    @Shadow
    public LocalPlayer player;

    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/GameRenderer;resetData()V"))
    private void rtmu$logout(Screen next, boolean keepResourcePacks, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(this.player));
    }
}
