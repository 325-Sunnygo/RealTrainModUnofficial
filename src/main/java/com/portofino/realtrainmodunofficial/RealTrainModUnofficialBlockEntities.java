package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.blockentity.LargeRailCoreBlockEntity;
import com.portofino.realtrainmodunofficial.blockentity.RailCollisionBlockEntity;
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

    /** rail : block1 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeRailCoreBlockEntity>> LARGE_RAIL_CORE =
        BLOCK_ENTITY_TYPES.register("legacy_large_rail_core", () -> BlockEntityType.Builder.of(LargeRailCoreBlockEntity::new,
            RealTrainModUnofficialBlocks.LARGE_RAIL_CORE.get()).build(null));

    /** rail checkblock: rail delete */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RailCollisionBlockEntity>> RAIL_COLLISION =
        BLOCK_ENTITY_TYPES.register("legacy_rail_collision", () -> BlockEntityType.Builder.of(RailCollisionBlockEntity::new,
            RealTrainModUnofficialBlocks.RAIL_COLLISION.get()).build(null));

    /** block: supportrail position keep */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.portofino.realtrainmodunofficial.blockentity.BallastBlockEntity>> BALLAST =
        BLOCK_ENTITY_TYPES.register("legacy_ballast", () -> BlockEntityType.Builder.of(
            com.portofino.realtrainmodunofficial.blockentity.BallastBlockEntity::new,
            RealTrainModUnofficialBlocks.BALLAST.get()).build(null));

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

    /** SignalControllerMod (masa300) : signal */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.masa.signalcontrollermod.TileEntitySignalController>> SIGNAL_CONTROLLER =
        BLOCK_ENTITY_TYPES.register("signal_controller", () -> BlockEntityType.Builder.of(
            jp.masa.signalcontrollermod.TileEntitySignalController::new,
            RealTrainModUnofficialBlocks.SIGNAL_CONTROLLER.get()).build(null));

    /** TileEntitySlot ( ) */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<jp.ngt.rtm.block.tileentity.TileEntitySlot>> SLOT =
        BLOCK_ENTITY_TYPES.register("slot", () -> BlockEntityType.Builder.of(
            jp.ngt.rtm.block.tileentity.TileEntitySlot::new,
            RealTrainModUnofficialBlocks.SLOT.get()).build(null));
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