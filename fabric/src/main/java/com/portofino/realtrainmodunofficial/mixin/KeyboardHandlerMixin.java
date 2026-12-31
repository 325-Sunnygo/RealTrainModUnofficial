package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.KeyboardHandler;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** キー入力のイベント */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

    @Inject(method = "keyPress", at = @At("HEAD"))
    private void rtmu$postKeyEvent(long window, int key, int scanCode, int action, int modifiers,
                                   CallbackInfo ci) {
        // 自分のウィンドウだけ
        if (window != net.minecraft.client.Minecraft.getInstance().getWindow().getWindow()) {
            return;
        }
        NeoForge.EVENT_BUS.post(new InputEvent.Key(key, scanCode, action, modifiers));
    }
}
