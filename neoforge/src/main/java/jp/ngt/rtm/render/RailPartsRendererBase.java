package jp.ngt.rtm.render;

/** fixRTM の同名クラス */
public class RailPartsRendererBase extends PartsRenderer {
    public int currentRailIndex;

    public boolean isSwitchRail(Object tile) {
        return tile instanceof jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
    }
}
