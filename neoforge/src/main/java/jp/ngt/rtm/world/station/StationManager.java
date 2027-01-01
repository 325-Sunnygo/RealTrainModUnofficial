package jp.ngt.rtm.world.station;

import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** 駅の一覧の入口 */
public final class StationManager {
    public static final StationManager INSTANCE = new StationManager();
    public static final String NAME = "rtm_stations";

    public StationCollection stationCollection;

    private StationManager() {
    }

    /** サーバーのワールドで呼ぶ */
    public void loadData(Object world) {
        ServerLevel level = (ServerLevel) BlockUtil.toLevel(world);
        this.stationCollection = level.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(StationCollection::new, StationCollection::load, null), NAME);
        this.stationCollection.setWorld(level);
    }

    public String getNewName() {
        int i = 0;
        while (this.stationCollection.stations.containsKey("station" + i)) {
            ++i;
        }
        return "station" + i;
    }
}
