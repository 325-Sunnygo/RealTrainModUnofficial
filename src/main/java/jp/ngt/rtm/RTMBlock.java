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
            markerStraight = marker;
            insulator = com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get();
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[RTMBlock] block statics not ready: " + t);
        }
    }

    // Legacy behavior.
}
