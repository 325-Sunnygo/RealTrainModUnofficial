package com.portofino.realtrainmodunofficial.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** 同じキーの割り当て全部に届ける */
@Mixin(KeyMapping.class)
public class KeyMappingMixin {

    @Shadow
    @Final
    private static Map<String, KeyMapping> ALL;

    @Shadow
    @Final
    private static Map<InputConstants.Key, KeyMapping> MAP;

    /** 押した回数 */
    @Inject(method = "click", at = @At("HEAD"))
    private static void rtmu$clickAll(InputConstants.Key key, CallbackInfo ci) {
        KeyMapping handledByVanilla = MAP.get(key);
        for (KeyMapping mapping : ALL.values()) {
            KeyMappingAccessor accessor = (KeyMappingAccessor) mapping;
            if (mapping == handledByVanilla || !key.equals(accessor.rtmu$getKey())) {
                continue;
            }
            accessor.rtmu$setClickCount(accessor.rtmu$getClickCount() + 1);
        }
    }

    /** 押しっぱなし */
    @Inject(method = "set", at = @At("HEAD"))
    private static void rtmu$setAll(InputConstants.Key key, boolean held, CallbackInfo ci) {
        KeyMapping handledByVanilla = MAP.get(key);
        for (KeyMapping mapping : ALL.values()) {
            if (mapping == handledByVanilla
                || !key.equals(((KeyMappingAccessor) mapping).rtmu$getKey())) {
                continue;
            }
            mapping.setDown(held);
        }
    }
}
