package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.block.BallastBlock;
import com.portofino.realtrainmodunofficial.block.CrossingGateBlock;
import com.portofino.realtrainmodunofficial.block.InstalledObjectBlock;
import com.portofino.realtrainmodunofficial.block.LargeRailCoreBlock;
import com.portofino.realtrainmodunofficial.block.RailCollisionBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RealTrainModUnofficialBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RealTrainModUnofficial.MODID);

    public static final DeferredBlock<jp.ngt.rtm.block.BlockMirror> MIRROR = BLOCKS.register("mirror",()->new jp.ngt.rtm.block.BlockMirror(jp.ngt.rtm.block.BlockMirror.MirrorType.Mono_Panel));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMirror> MIRROR_CUBE = BLOCKS.register("mirror_cube",()->new jp.ngt.rtm.block.BlockMirror(jp.ngt.rtm.block.BlockMirror.MirrorType.Hexa_Cube));

    public static final DeferredBlock<CrossingGateBlock> CROSSING_GATE
        = BLOCKS.register("crossing_gate", () -> new CrossingGateBlock());

    /** (neo mcte) */
    public static final net.neoforged.neoforge.registries.DeferredBlock<com.portofino.realtrainmodunofficial.block.MiniatureBlock> MINIATURE
        = BLOCKS.register("miniature", () -> new com.portofino.realtrainmodunofficial.block.MiniatureBlock());
    // Remaster rail block (legacy_*)
    public static final DeferredBlock<jp.ngt.rtm.rail.BlockMarker> MARKER
        = BLOCKS.register("legacy_marker",
            () -> new jp.ngt.rtm.rail.BlockMarker(0, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));
    public static final DeferredBlock<jp.ngt.rtm.rail.BlockMarker> MARKER_SWITCH
        = BLOCKS.register("legacy_marker_switch",
            () -> new jp.ngt.rtm.rail.BlockMarker(1, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));

    /** block rail block */
    public static final DeferredBlock<BallastBlock> BALLAST
        = BLOCKS.register("legacy_ballast", BallastBlock::new);

    /** rail block 1 only MQOmodelrendering */
    public static final DeferredBlock<LargeRailCoreBlock> LARGE_RAIL_CORE
        = BLOCKS.register("legacy_large_rail_core", () -> new LargeRailCoreBlock());

    /** rail checkblock hidden */
    public static final DeferredBlock<RailCollisionBlock> RAIL_COLLISION
        = BLOCKS.register("legacy_rail_collision", () -> new RailCollisionBlock());

    public static final DeferredBlock<InstalledObjectBlock> INSTALLED_OBJECT
        = BLOCKS.register("installed_object", () -> new InstalledObjectBlock());

    /** electric: signalconvert (RSIn/RSOut/Increment/Decremen */
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockSignalConverter> SIGNAL_CONVERTER
        = BLOCKS.register("signal_converter", () -> new jp.ngt.rtm.electric.BlockSignalConverter(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .strength(1.5F).sound(net.minecraft.world.level.block.SoundType.STONE)));

    /** SignalControllerMod (masa300) : signal ( signal … */
    public static final DeferredBlock<jp.masa.signalcontrollermod.SignalController> SIGNAL_CONTROLLER
        = BLOCKS.register("signal_controller", () -> new jp.masa.signalcontrollermod.SignalController(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));

    // ───── original RTM_ block (RTMBlock.init same ) ───…

    /** steel_material: block */
    public static final DeferredBlock<net.minecraft.world.level.block.Block> STEEL_MATERIAL
        = BLOCKS.register("steel_material", () -> new net.minecraft.world.level.block.Block(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.METAL)
                .strength(2.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.METAL)
                .requiresCorrectToolForDrops()));

    /** slot: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockSlot> SLOT
        = BLOCKS.register("slot", jp.ngt.rtm.block.BlockSlot::new);

    /** fire_brick: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFireBrick> FIRE_BRICK
        = BLOCKS.register("fire_brick", () -> new jp.ngt.rtm.block.BlockFireBrick(false));

    /** hot_stove_brick: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFireBrick> HOT_STOVE_BRICK
        = BLOCKS.register("hot_stove_brick", () -> new jp.ngt.rtm.block.BlockFireBrick(true));

    /** steel_slab: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMetalSlab> STEEL_SLAB
        = BLOCKS.register("steel_slab", jp.ngt.rtm.block.BlockMetalSlab::new);
    /** iron_pillar: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockIronPillar> IRON_PILLAR
        = BLOCKS.register("iron_pillar", jp.ngt.rtm.block.BlockIronPillar::new);
    /** station_core: station (station ) */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockStation> STATION_CORE
        = BLOCKS.register("station_core", jp.ngt.rtm.block.BlockStation::new);
    /** train_workbench 0: RTM dedicated */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockTrainWorkBench> TRAIN_WORKBENCH
        = BLOCKS.register("train_workbench", () -> new jp.ngt.rtm.block.BlockTrainWorkBench(false));

    /** train_workbench 1: rail for */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockTrainWorkBench> RAIL_WORKBENCH
        = BLOCKS.register("rail_workbench", () -> new jp.ngt.rtm.block.BlockTrainWorkBench(true));
    /** moving_machine: movement */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMovingMachine> MOVING_MACHINE
        = BLOCKS.register("moving_machine", () -> new jp.ngt.rtm.block.BlockMovingMachine(false));

    /** moving_machine 1: generate */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMovingMachine> VEHICLE_GENERATOR
        = BLOCKS.register("vehicle_generator", () -> new jp.ngt.rtm.block.BlockMovingMachine(true));

    /** RTMFluid pig_iron_l: ( block) */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMeltedMetal> PIG_IRON_L
        = BLOCKS.register("pig_iron_l", () -> new jp.ngt.rtm.block.BlockMeltedMetal(false));
    /** RTMFluid steel_l: ( steel_slab) */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMeltedMetal> STEEL_L
        = BLOCKS.register("steel_l", () -> new jp.ngt.rtm.block.BlockMeltedMetal(true));
    /** RTMFluid furnace_fire: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFurnaceFire> FURNACE_FIRE
        = BLOCKS.register("furnace_fire", () -> new jp.ngt.rtm.block.BlockFurnaceFire(true));
    /** RTMFluid exhaust_gas: */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFurnaceFire> EXHAUST_GAS
        = BLOCKS.register("exhaust_gas", () -> new jp.ngt.rtm.block.BlockFurnaceFire(false));

    /** decoration: block (BER rendering queue ) */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockDecoration> DECORATION
        = BLOCKS.register("decoration", () -> new jp.ngt.rtm.block.BlockDecoration(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.STONE)
                .strength(1.0F)));
    /** brick_slab: */
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> BRICK_SLAB
        = BLOCKS.register("brick_slab", () -> new net.minecraft.world.level.block.SlabBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED)
                .strength(2.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.STONE)
                .requiresCorrectToolForDrops()));
}