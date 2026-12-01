package com.portofino.realtrainmodunofficial;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** DataComponents addclass DataComponents 1.20.5 NB… */
public class RealTrainModUnofficialComponents {
    public static final DeferredRegister.DataComponents REGISTRAR = DeferredRegister.createDataComponents(
        Registries.DATA_COMPONENT_TYPE,
        RealTrainModUnofficial.MODID
    );

    /** train railitem modelID */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SELECTED_MODEL_ID
        = REGISTRAR.registerComponentType(
        "selected_model_id",
        builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
    );

    /** model datamap argument */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SELECTED_MODEL_DATA_MAP
        = REGISTRAR.registerComponentType(
        "selected_model_data_map",
        builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
    );

    /** railitem block ("minecraft:gravel" etc.) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SELECTED_BALLAST
        = REGISTRAR.registerComponentType(
        "selected_ballast",
        builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> RAIL_PREVIEW_START
        = REGISTRAR.registerComponentType(
        "rail_preview_start",
        builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );

    /** 1.20.5+ DataComponent: TRAIN_FORMATION Stores tra… */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> TRAIN_FORMATION
        = REGISTRAR.registerComponentType(
        "train_formation",
        builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> WIRE_PLACEMENT_START
        = REGISTRAR.registerComponentType(
        "wire_placement_start",
        builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ITEM_VARIANT
        = REGISTRAR.registerComponentType(
        "item_variant",
        builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    );
    /** ( NBT type / temperture ) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> FLUID_DATA
        = REGISTRAR.registerComponentType(
        "fluid_data",
        builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );
    /** item ( model id / / state) */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> CARGO_DATA
        = REGISTRAR.registerComponentType(
        "cargo_data",
        builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );
    /** blockitem model ( NBT "ModelName") */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> DECORATION_MODEL
        = REGISTRAR.registerComponentType(
        "decoration_model",
        builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
    );
}