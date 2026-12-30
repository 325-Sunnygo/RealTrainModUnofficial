package jp.ngt.rtm.render;

/** fixRTM script legacy path reference class (RailPartsRende… */
public class RailPartsRendererBase extends PartsRenderer {
    public int currentRailIndex;

    /** (1.12.2) */
    public boolean isSwitchRail(Object tile) {
        return tile instanceof jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
    }
}
