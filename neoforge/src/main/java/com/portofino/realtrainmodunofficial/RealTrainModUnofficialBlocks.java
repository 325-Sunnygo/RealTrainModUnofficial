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
    public static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> BRICK_SLAB
        = BLOCKS.register("brick_slab", () -> new net.minecraft.world.level.block.SlabBlock(
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.COLOR_RED)
                .strength(2.0F, 10.0F)
                .sound(net.minecraft.world.level.block.SoundType.STONE)
                .requiresCorrectToolForDrops()));
}
