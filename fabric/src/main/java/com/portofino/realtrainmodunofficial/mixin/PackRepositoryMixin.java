package com.portofino.realtrainmodunofficial.mixin;

import com.portofino.realtrainmodunofficial.fabric.RtmuPackBridge;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 生成したリソースパックを一覧に足す */
@Mixin(PackRepository.class)
public class PackRepositoryMixin {

    @Inject(method = "reload", at = @At("HEAD"))
    private void rtmu$addPacks(CallbackInfo ci) {
        // 反映は discoverPacks で
    }

    @Inject(method = "discoverAvailable", at = @At("RETURN"), cancellable = true)
    private void rtmu$discover(
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<
                java.util.Map<String, Pack>> cir) {
        if (!RtmuPackBridge.hasSources()) {
            return;
        }
        java.util.Map<String, Pack> map = new java.util.LinkedHashMap<>(cir.getReturnValue());
        RtmuPackBridge.collectInto(pack -> map.put(pack.getId(), pack));
        cir.setReturnValue(map);
    }
}
