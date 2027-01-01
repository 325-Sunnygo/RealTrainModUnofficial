package jp.ngt.rtm;

import jp.ngt.rtm.rail.RTMRailBlocks;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** 本家のレールブロック名 */
@SuppressWarnings("unused")
public final class RTMRail {
    private RTMRail() {
    }

    public static Block largeRailBase0;
    public static Block largeRailCore0;
    public static Block largeRailSwitchBase0;
    public static Block largeRailSwitchCore0;
    public static Block largeRailSlopeBase0;
    public static Block largeRailSlopeCore0;
    public static Block largeRailBase;
    public static Block largeRailCore;
    public static Block largeRailSwitchBase;
    public static Block largeRailSwitchCore;
    public static Block largeRailSlopeBase;
    public static Block largeRailSlopeCore;
    public static Block TURNTABLE_CORE;

    static {
        try {
            largeRailBase0 = largeRailBase = RTMRailBlocks.LARGE_RAIL_BASE.get();
            largeRailCore0 = largeRailCore = RTMRailBlocks.LARGE_RAIL_NORMAL_CORE.get();
            largeRailSwitchBase0 = largeRailSwitchBase = RTMRailBlocks.LARGE_RAIL_SWITCH_BASE.get();
            largeRailSwitchCore0 = largeRailSwitchCore = RTMRailBlocks.LARGE_RAIL_SWITCH_CORE.get();
            largeRailSlopeBase0 = largeRailSlopeBase = RTMRailBlocks.LARGE_RAIL_SLOPE_BASE.get();
            largeRailSlopeCore0 = largeRailSlopeCore = RTMRailBlocks.LARGE_RAIL_SLOPE_CORE.get();
            TURNTABLE_CORE = RTMRailBlocks.TURNTABLE_CORE.get();
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[RTMRail] block statics not ready: " + t);
        }
    }

    /** 種類と道床が形の番号と模様だった頃の値 */
    public static RailProperty getProperty(byte shape, int texType) {
        String model = switch (texType) {
            case 0 -> switch (shape) {
                case 0 -> "Monorail_StraddleBeam";
                case 1 -> "GuidingRail";
                case 2 -> "1067mm_Abt";
                case 3 -> "1067mm_HP_Wood";
                default -> "1067mm";
            };
            case 5 -> (shape & 1) == 0 ? "1067mm_Tram" : "1435mm_Tram";
            default -> switch (shape) {
                case 0 -> "1067mm_Wood";
                case 1 -> "1435mm_Wood";
                case 2 -> "1067mm_PC";
                case 3 -> "1435mm_PC";
                case 4 -> "1524mm_Wood";
                case 5 -> "762mm_Wood";
                case 6 -> "1524mm_PC";
                case 7 -> "762mm_PC";
                default -> "1067mm";
            };
        };
        Block block = switch (texType) {
            case 0, 1 -> Blocks.AIR;
            case 3 -> Blocks.STONE;
            case 4 -> Blocks.SNOW_BLOCK;
            case 5 -> Blocks.WHITE_WOOL;
            default -> Blocks.GRAVEL;
        };
        return new RailProperty(model, block, texType == 5 ? 7 : 0, texType == 4 ? 0.18125F + 0.0625F : 0.0625F);
    }

    public static Object getProperty(Block block) {
        return block == null ? null : block.defaultBlockState();
    }
}
