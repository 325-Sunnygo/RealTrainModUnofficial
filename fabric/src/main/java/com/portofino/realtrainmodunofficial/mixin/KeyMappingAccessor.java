package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 今のキー割り当てを読む */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {

    @Accessor("clickCount")
    int rtmu$getClickCount();

    @Accessor("clickCount")
    void rtmu$setClickCount(int count);

    @Accessor("key")
    com.mojang.blaze3d.platform.InputConstants.Key rtmu$getKey();
}
