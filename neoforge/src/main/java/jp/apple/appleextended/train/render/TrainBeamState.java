package jp.apple.appleextended.train.render;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;

/** 前照灯の点灯とハイビーム */
public final class TrainBeamState {
    private TrainBeamState() {
    }

    public static boolean isHigh(EntityTrainBase train) {
        return train.getVehicleState(TrainStateType.HighBeam) != 0;
    }

    public static boolean toggleHigh(EntityTrainBase train) {
        return toggle(train, TrainStateType.HighBeam, !isHigh(train));
    }

    public static boolean isOn(EntityTrainBase train) {
        return train.getVehicleState(TrainStateType.FrontLight) != 0;
    }

    public static boolean toggleOn(EntityTrainBase train) {
        return toggle(train, TrainStateType.FrontLight, !isOn(train));
    }

    private static boolean toggle(EntityTrainBase train, TrainStateType type, boolean next) {
        train.syncVehicleState(type, (byte) (next ? 1 : 0));
        return next;
    }
}
