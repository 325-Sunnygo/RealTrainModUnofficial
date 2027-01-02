package com.portofino.realtrainmodunofficial.registry;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/** 本家の死因。中身は data/realtrainmodunofficial/damage_type */
public final class RtmDamageTypes {
    public static final ResourceKey<DamageType> TRAIN = key("train");
    public static final ResourceKey<DamageType> NUCLEAR = key("nuclear");

    private RtmDamageTypes() {
    }

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, name));
    }

    /** 列車に轢かれた */
    public static DamageSource train(Entity train) {
        return new DamageSource(train.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(TRAIN), train);
    }

    /** 核の炎 */
    public static DamageSource nuclear(RegistryAccess registries) {
        return new DamageSource(registries.registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(NUCLEAR));
    }
}
