package com.portofino.realtrainmodunofficial;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 効果音の登録 */
public final class RealTrainModUnofficialSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(Registries.SOUND_EVENT, RealTrainModUnofficial.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GUN = register("item.gun");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
            ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, name)));
    }

    private RealTrainModUnofficialSounds() {
    }
}
