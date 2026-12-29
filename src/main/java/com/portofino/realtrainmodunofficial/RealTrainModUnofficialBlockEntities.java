package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RealTrainModUnofficialBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, RealTrainModUnofficial.MODID);

    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityMirror>> MIRROR =
        BLOCK_ENTITY_TYPES.register("mirror",()->BlockEntityType.Builder.of(jp.ngt.rtm.block.tileentity.TileEntityMirror::new,
            RealTrainModUnofficialBlocks.MIRROR.get(),RealTrainModUnofficialBlocks.MIRROR_CUBE.get()).build(null));

    // Remaster original BlockMarker/TileEntityMarker …

    /** (neo mcte) */
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>,
        net.minecraft.world.level.block.entity.BlockEntityType<com.portofino.realtrainmodunofficial.blockentity.MiniatureBlockEntity>> MINIATURE =
        BLOCK_ENTITY_TYPES.register("miniature", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(
            com.portofino.realtrainmodunofficial.blockentity.MiniatureBlockEntity::new,
            RealTrainModUnofficialBlocks.MINIATURE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InstalledObjectBlockEntity>> INSTALLED_OBJECT =
        BLOCK_ENTITY_TYPES.register("installed_object", () -> BlockEntityType.Builder.of(InstalledObjectBlockEntity::new,
            RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get()).build(null));

    /** decoration: block */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityDecoration>> DECORATION =
        BLOCK_ENTITY_TYPES.register("decoration", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntityDecoration::new,
            RealTrainModUnofficialBlocks.DECORATION.get()).build(null));

    /** electric: signalconvert */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.electric.TileEntitySignalConverter>> SIGNAL_CONVERTER =
        BLOCK_ENTITY_TYPES.register("signal_converter", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.electric.TileEntitySignalConverter::new,
            RealTrainModUnofficialBlocks.SIGNAL_CONVERTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench>> TRAIN_WORKBENCH =
        BLOCK_ENTITY_TYPES.register("train_workbench", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench::new,
            RealTrainModUnofficialBlocks.TRAIN_WORKBENCH.get(), RealTrainModUnofficialBlocks.RAIL_WORKBENCH.get()).build(null));

    /** TileEntitySlot ( ) */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntitySlot>> SLOT =
        BLOCK_ENTITY_TYPES.register("slot", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntitySlot::new,
            RealTrainModUnofficialBlocks.SLOT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityEffect>> EFFECT =
        BLOCK_ENTITY_TYPES.register("effect", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntityEffect::new,
            RealTrainModUnofficialBlocks.EFFECT.get()).build(null));
    /** TileEntityStation (station ) */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityStation>> STATION =
        BLOCK_ENTITY_TYPES.register("station_core", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntityStation::new,
            RealTrainModUnofficialBlocks.STATION_CORE.get()).build(null));
    /** TileEntityMovingMachine (movement ) */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntityMovingMachine>> MOVING_MACHINE =
        BLOCK_ENTITY_TYPES.register("moving_machine", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntityMovingMachine::new,
            RealTrainModUnofficialBlocks.MOVING_MACHINE.get(),
            RealTrainModUnofficialBlocks.VEHICLE_GENERATOR.get()).build(null));
}