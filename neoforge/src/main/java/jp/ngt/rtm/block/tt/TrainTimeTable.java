package jp.ngt.rtm.block.tt;

import com.portofino.realtrainmodunofficial.client.signboard.tt.TimeTable;
import com.portofino.realtrainmodunofficial.client.signboard.tt.TimeTableManager;

/** 1 本の列車の時刻表 (1.12.2) */
public class TrainTimeTable {
    public final TimeTable timeTable;
    public final String train;
    /** 無ければ -1 */
    public final int colIndex;

    public TrainTimeTable(String train) {
        this.timeTable = TimeTableManager.INSTANCE.getTimeTableByTrainName(train);
        this.train = train;
        this.colIndex = this.timeTable == null ? -1 : this.timeTable.trainAxis.getOrDefault(train, -1);
    }
}
