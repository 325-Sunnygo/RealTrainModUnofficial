package jp.ngt.rtm.msims;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.block.tileentity.TileEntityStation;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** 駅の情報の置き場 (1.12.2) */
public final class MSIMS {
    public static final MSIMS INSTANCE = new MSIMS();

    private final Map<String, TileEntityStation> stationMap = new HashMap<>();
    private final File dataFolder = new File(NGTFileLoader.getModsDir().get(0), "rtm/msims");

    private MSIMS() {
    }

    public void add(TileEntityStation station) {
        if (NGTUtil.isServer()) {
            this.stationMap.put(station.getName(), station);
        }
    }

    /** 本家もフォルダを作るだけ */
    public void loadData() {
        this.dataFolder.mkdirs();
    }
}
