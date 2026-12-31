package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge のメソッドを足す */
@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExtension {
    @Unique
    private static final String RTMU$KEY = "RtmuPersistentData";
    @Unique
    private CompoundTag rtmu$persistentData;

    @Override
    public CompoundTag getPersistentData() {
        if (rtmu$persistentData == null) {
            rtmu$persistentData = new CompoundTag();
        }
        return rtmu$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void rtmu$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (rtmu$persistentData != null && !rtmu$persistentData.isEmpty()) {
            tag.put(RTMU$KEY, rtmu$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void rtmu$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(RTMU$KEY)) {
            rtmu$persistentData = tag.getCompound(RTMU$KEY);
        }
    }
}
