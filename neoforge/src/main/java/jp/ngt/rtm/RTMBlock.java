package jp.ngt.rtm;

import net.minecraft.world.level.block.Block;

/** 本家のブロック名 */
@SuppressWarnings("unused")
public final class RTMBlock {
    private RTMBlock() {
    }

    public static Block marker;
    public static Block markerSwitch;
    public static Block markerStraight;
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
    public static final net.minecraft.world.level.block.SoundType soundTypeMetal2 = jp.ngt.rtm.RTMSoundTypes.METAL2;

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
            markerVoid = jp.ngt.rtm.rail.RTMRailBlocks.MARKER_VOID.get();
            fluorescent = find("fluorescent");
            signal = find("signal");
            crossingGate = find("crossing");
            linePole = find("line_pole");
            connector = find("connector");
            railroadSign = find("railroad_sign");
            turnstile = find("turnstile");
            point = find("point");
            signboard = find("signboard");
            ticketVendor = find("ticket_vendor");
            light = find("light_block");
            speaker = find("speaker");
            pipe = find("pipe");
            scaffold = find("scaffold");
            scaffoldStairs = find("scaffold_stairs");
            flag = find("flag");
            plant_ornament = find("plant_ornament");
            mechanism = find("mechanism");
            paint = find("paint");
            framework = find("framework");
            rsWire = find("rs_wire");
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
            slag = find("slag");
            converterCore = find("converter_core");
            converterBase = find("converter_base");
            solidifiedPigIron = find("steel_material");
            steelSlab = find("steel_slab");
            brickSlab = find("brick_slab");
            brickDoubleSlab = find("brick_double_slab");
            steelMaterial = find("steel_material");
            effect = find("effect");
            decoration = find("decoration");
            powerUnit = find("power_unit");
            variableBlock = find("variable");
            insulator = find("insulator");
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[RTMBlock] block statics not ready: " + t);
        }
    }

    private static Block find(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", name));
    }
}
