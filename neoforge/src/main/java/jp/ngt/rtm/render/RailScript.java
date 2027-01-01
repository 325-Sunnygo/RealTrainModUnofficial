package jp.ngt.rtm.render;

import jp.ngt.rtm.rail.TileEntityLargeRailCore;

/** レールのスクリプトの関数 (1.12.2) */
public interface RailScript {
    void renderRailStatic(TileEntityLargeRailCore tileEntity, double x, double y, double z, float partialTick, int pass);

    void renderRailDynamic(TileEntityLargeRailCore tileEntity, double x, double y, double z, float partialTick, int pass);

    boolean shouldRenderObject(TileEntityLargeRailCore tileEntity, String objName, int len, int pos);
}
