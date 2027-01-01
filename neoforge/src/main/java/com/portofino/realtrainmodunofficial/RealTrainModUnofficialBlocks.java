package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.block.InstalledObjectBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** ブロックの登録 */
public class RealTrainModUnofficialBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RealTrainModUnofficial.MODID);

    public static final DeferredBlock<jp.ngt.rtm.block.BlockMirror> MIRROR = BLOCKS.register("mirror",()->new jp.ngt.rtm.block.BlockMirror(jp.ngt.rtm.block.BlockMirror.MirrorType.Mono_Panel));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMirror> MIRROR_CUBE = BLOCKS.register("mirror_cube",()->new jp.ngt.rtm.block.BlockMirror(jp.ngt.rtm.block.BlockMirror.MirrorType.Hexa_Cube));

    public static final net.neoforged.neoforge.registries.DeferredBlock<com.portofino.realtrainmodunofficial.block.MiniatureBlock> MINIATURE
        = BLOCKS.register("miniature", () -> new com.portofino.realtrainmodunofficial.block.MiniatureBlock());
    public static final DeferredBlock<jp.ngt.rtm.rail.BlockMarker> MARKER
        = BLOCKS.register("legacy_marker",
            () -> new jp.ngt.rtm.rail.BlockMarker(0, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));
    public static final DeferredBlock<jp.ngt.rtm.rail.BlockMarker> MARKER_SWITCH
        = BLOCKS.register("legacy_marker_switch",
            () -> new jp.ngt.rtm.rail.BlockMarker(1, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));

    public static final DeferredBlock<InstalledObjectBlock> INSTALLED_OBJECT
        = BLOCKS.register("installed_object", () -> new InstalledObjectBlock());

    public static final DeferredBlock<jp.ngt.rtm.electric.BlockSignalConverter> SIGNAL_CONVERTER
        = BLOCKS.register("signal_converter", () -> new jp.ngt.rtm.electric.BlockSignalConverter(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .strength(0.0F).requiresCorrectToolForDrops().sound(net.minecraft.world.level.block.SoundType.STONE)));

    public static final DeferredBlock<net.minecraft.world.level.block.Block> STEEL_MATERIAL
        = BLOCKS.register("steel_material", () -> new net.minecraft.world.level.block.Block(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.METAL)
                .strength(2.0F, 10.0F)
                .sound(jp.ngt.rtm.RTMSoundTypes.METAL2)
                .requiresCorrectToolForDrops()));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockSlot> SLOT
        = BLOCKS.register("slot", jp.ngt.rtm.block.BlockSlot::new);

    public static final DeferredBlock<jp.ngt.rtm.block.BlockEffect> EFFECT
        = BLOCKS.register("effect", jp.ngt.rtm.block.BlockEffect::new);

    public static final DeferredBlock<jp.ngt.rtm.block.BlockFireBrick> FIRE_BRICK
        = BLOCKS.register("fire_brick", () -> new jp.ngt.rtm.block.BlockFireBrick(false));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockFireBrick> HOT_STOVE_BRICK
        = BLOCKS.register("hot_stove_brick", () -> new jp.ngt.rtm.block.BlockFireBrick(true));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockMetalSlab> STEEL_SLAB
        = BLOCKS.register("steel_slab", jp.ngt.rtm.block.BlockMetalSlab::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockIronPillar> IRON_PILLAR
        = BLOCKS.register("iron_pillar", jp.ngt.rtm.block.BlockIronPillar::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockStation> STATION_CORE
        = BLOCKS.register("station_core", jp.ngt.rtm.block.BlockStation::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockTrainWorkBench> TRAIN_WORKBENCH
        = BLOCKS.register("train_workbench", () -> new jp.ngt.rtm.block.BlockTrainWorkBench(false));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockTrainWorkBench> RAIL_WORKBENCH
        = BLOCKS.register("rail_workbench", () -> new jp.ngt.rtm.block.BlockTrainWorkBench(true));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMovingMachine> MOVING_MACHINE
        = BLOCKS.register("moving_machine", () -> new jp.ngt.rtm.block.BlockMovingMachine(false));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockMovingMachine> VEHICLE_GENERATOR
        = BLOCKS.register("vehicle_generator", () -> new jp.ngt.rtm.block.BlockMovingMachine(true));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockMeltedMetal> PIG_IRON_L
        = BLOCKS.register("pig_iron_l", () -> new jp.ngt.rtm.block.BlockMeltedMetal(false));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMeltedMetal> STEEL_L
        = BLOCKS.register("steel_l", () -> new jp.ngt.rtm.block.BlockMeltedMetal(true));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFurnaceFire> FURNACE_FIRE
        = BLOCKS.register("furnace_fire", () -> new jp.ngt.rtm.block.BlockFurnaceFire(true));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFurnaceFire> EXHAUST_GAS
        = BLOCKS.register("exhaust_gas", () -> new jp.ngt.rtm.block.BlockFurnaceFire(false));

    public static final DeferredBlock<jp.ngt.rtm.block.BlockDecoration> DECORATION
        = BLOCKS.register("decoration", () -> new jp.ngt.rtm.block.BlockDecoration(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.STONE)
                .strength(1.0F)));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockBrickSlab> BRICK_SLAB
        = BLOCKS.register("brick_slab", () -> new jp.ngt.rtm.block.BlockBrickSlab(false));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockBrickSlab> BRICK_DOUBLE_SLAB
        = BLOCKS.register("brick_double_slab", () -> new jp.ngt.rtm.block.BlockBrickSlab(true));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMeltedMetal> SLAG
        = BLOCKS.register("slag", () -> new jp.ngt.rtm.block.BlockMeltedMetal(false));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockConverter> CONVERTER_CORE
        = BLOCKS.register("converter_core", () -> new jp.ngt.rtm.block.BlockConverter(true));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockConverter> CONVERTER_BASE
        = BLOCKS.register("converter_base", () -> new jp.ngt.rtm.block.BlockConverter(false));
    public static final DeferredBlock<jp.ngt.rtm.block.BlockPaint> PAINT = BLOCKS.register("paint", jp.ngt.rtm.block.BlockPaint::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockRSWire> RS_WIRE = BLOCKS.register("rs_wire", jp.ngt.rtm.block.BlockRSWire::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockVariable> VARIABLE = BLOCKS.register("variable", jp.ngt.rtm.block.BlockVariable::new);
    public static final DeferredBlock<jp.ngt.ngtlib.block.BlockDummy> POWER_UNIT = BLOCKS.register("power_unit", () -> new jp.ngt.ngtlib.block.BlockDummy());

    // 設置物を本家のブロックとして見せる型。置くと INSTALLED_OBJECT になる
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFluorescent> FLUORESCENT = BLOCKS.register("fluorescent", jp.ngt.rtm.block.BlockFluorescent::new);
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockInsulator> INSULATOR = BLOCKS.register("insulator", jp.ngt.rtm.electric.BlockInsulator::new);
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockSignal> SIGNAL = BLOCKS.register("signal", jp.ngt.rtm.electric.BlockSignal::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockCrossingGate> CROSSING = BLOCKS.register("crossing", jp.ngt.rtm.block.BlockCrossingGate::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockLinePole> LINE_POLE = BLOCKS.register("line_pole", jp.ngt.rtm.block.BlockLinePole::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockLinePole> FRAMEWORK = BLOCKS.register("framework", jp.ngt.rtm.block.BlockLinePole::new);
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockConnector> CONNECTOR = BLOCKS.register("connector", jp.ngt.rtm.electric.BlockConnector::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockRailroadSign> RAILROAD_SIGN = BLOCKS.register("railroad_sign", jp.ngt.rtm.block.BlockRailroadSign::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockTurnstile> TURNSTILE = BLOCKS.register("turnstile", jp.ngt.rtm.block.BlockTurnstile::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockPoint> POINT = BLOCKS.register("point", jp.ngt.rtm.block.BlockPoint::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockSignBoard> SIGNBOARD = BLOCKS.register("signboard", jp.ngt.rtm.block.BlockSignBoard::new);
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockTicketVendor> TICKET_VENDOR = BLOCKS.register("ticket_vendor", jp.ngt.rtm.electric.BlockTicketVendor::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockLight> LIGHT = BLOCKS.register("light_block", jp.ngt.rtm.block.BlockLight::new);
    public static final DeferredBlock<jp.ngt.rtm.electric.BlockSpeaker> SPEAKER = BLOCKS.register("speaker", jp.ngt.rtm.electric.BlockSpeaker::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockPipe> PIPE = BLOCKS.register("pipe", jp.ngt.rtm.block.BlockPipe::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockScaffold> SCAFFOLD = BLOCKS.register("scaffold", jp.ngt.rtm.block.BlockScaffold::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockScaffoldStairs> SCAFFOLD_STAIRS = BLOCKS.register("scaffold_stairs", jp.ngt.rtm.block.BlockScaffoldStairs::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockFlag> FLAG = BLOCKS.register("flag", jp.ngt.rtm.block.BlockFlag::new);
    public static final DeferredBlock<jp.ngt.rtm.block.BlockPlant> PLANT = BLOCKS.register("plant_ornament", jp.ngt.rtm.block.BlockPlant::new);

    /** AE の機構 */
    public static final DeferredBlock<jp.ngt.rtm.block.BlockMechanism> MECHANISM = BLOCKS.register("mechanism", () -> new jp.ngt.rtm.block.BlockMechanism());
}
