package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.TrainConfig;

/** 列車の ModelSet */
public class ModelSetTrain extends ModelSetVehicleBase<TrainConfig> {
    public ModelSetTrain() {
        super();
    }

    public ModelSetTrain(TrainConfig config) {
        super(config);
    }

    @Override
    public TrainConfig getDummyConfig() {
        return TrainConfig.getDummyConfig();
    }
}
