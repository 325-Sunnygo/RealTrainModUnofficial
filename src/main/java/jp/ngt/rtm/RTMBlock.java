package jp.ngt.rtm;

import net.minecraft.world.level.block.Block;

/** jp.ngt.rtm.RTMBlock scriptcompatibility ( reference ) */
@SuppressWarnings("unused")
public final class RTMBlock {
    private RTMBlock() {
    }

    public static Block marker;
    public static Block markerSwitch;
    public static Block markerStraight;
    // NGTO Builder Wire setBlock(..., RTMBlock.i…
    public static Block insulator;

    public static Block markerVoid;
    public static Block fluorescent;
    public static Block signal;
    public static Block crossingGate;
    public static Block linePole;
    public static Block connector;
    public static Block railroadSign;
    public static Block turnstile;
    public static Block point;
    public static Block signboard;
    public static Block ticketVendor;
    public static Block light;
    public static Block speaker;
    public static Block pipe;
    public static Block scaffold;
    public static Block scaffoldStairs;
    public static Block flag;
    public static Block plant_ornament;
    public static Block mechanism;
    public static Block paint;
    public static Block framework;
    public static Block rsWire;
    public static Block ironPillar;
    public static Block signalConverter;
    public static Block trainWorkBench;
    public static Block mirror;
    public static Block mirrorCube;
    public static Block stationCore;
    public static Block movingMachine;
    public static Block fireBrick;
    public static Block hotStoveBrick;
    public static Block slot;
    public static Block furnaceFire;
    public static Block exhaustGas;
    public static Block liquefiedPigIron;
    public static Block liquefiedSteel;
    public static Block slag;
    public static Block converterCore;
    public static Block converterBase;
    public static Block solidifiedPigIron;
    public static Block steelSlab;
    public static Block brickSlab;
    public static Block brickDoubleSlab;
    public static Block steelMaterial;
    public static Block effect;
    public static Block decoration;
    public static Block powerUnit;
    public static Block variableBlock;
    public static final net.minecraft.world.level.block.SoundType soundTypeMetal2 = net.minecraft.world.level.block.SoundType.METAL;

    // Legacy behavior.
    public static int renderIdBlockRail;
    public static int renderIdLiquid = 1;
    public static int renderIdScaffold = 2;
    public static int renderIdScaffoldStairs = 3;
    public static int renderIdSignalBase = 4;
    public static int renderIdVariableBlock = 5;

    static {
        try {
            marker = jp.ngt.rtm.rail.RTMRailBlocks.MARKER.get();
            markerSwitch = jp.ngt.rtm.rail.RTMRailBlocks.MARKER_SWITCH.get();
            markerStraight = jp.ngt.rtm.rail.RTMRailBlocks.MARKER_STRAIGHT.get();
            markerVoid = marker;
            fluorescent = find("installed_object");
            signal = find("installed_object");
            crossingGate = find("installed_object");
            linePole = find("installed_object");
            connector = find("installed_object");
            railroadSign = find("installed_object");
            turnstile = find("installed_object");
            point = find("installed_object");
            signboard = find("installed_object");
            ticketVendor = find("installed_object");
            light = find("installed_object");
            speaker = find("installed_object");
            pipe = find("installed_object");
            scaffold = find("installed_object");
            scaffoldStairs = find("installed_object");
            flag = find("installed_object");
            plant_ornament = find("installed_object");
            mechanism = find("installed_object");
            paint = find("installed_object");
            framework = find("installed_object");
            rsWire = find("installed_object");
            ironPillar = find("iron_pillar");
            signalConverter = find("signal_converter");
            trainWorkBench = find("train_workbench");
            mirror = find("mirror");
            mirrorCube = find("mirror_cube");
            stationCore = find("station_core");
            movingMachine = find("moving_machine");
            fireBrick = find("fire_brick");
            hotStoveBrick = find("hot_stove_brick");
            slot = find("slot");
            furnaceFire = find("furnace_fire");
            exhaustGas = find("exhaust_gas");
            liquefiedPigIron = find("pig_iron_l");
            liquefiedSteel = find("steel_l");
            slag = find("steel_l");
            converterCore = find("steel_material");
            converterBase = find("steel_material");
            solidifiedPigIron = find("steel_material");
            steelSlab = find("steel_slab");
            brickSlab = find("brick_slab");
            brickDoubleSlab = find("brick_slab");
            steelMaterial = find("steel_material");
            effect = find("effect");
            decoration = find("decoration");
            powerUnit = find("vehicle_generator");
            variableBlock = find("moving_machine");
            insulator = com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get();
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[RTMBlock] block statics not ready: " + t);
        }
    }

    /** 設置物は 1 種類のブロックにまとまっているので、信号や踏切などは同じブロックになる */
    private static Block find(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", name));
    }
}
