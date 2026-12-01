package jp.ngt.rtm;

import jp.ngt.rtm.rail.RTMRailBlocks;
import net.minecraft.world.level.block.Block;

/** jp.ngt.rtm.RTMRail scriptcompatibility (SRB3 railgenerate use) */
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
    // 1.12 (isOldVer=false for )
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

    /** getProperty: railblock property (rail check ) */
    public static Object getProperty(Block block) {
        return block == null ? null : block.defaultBlockState();
    }
}
