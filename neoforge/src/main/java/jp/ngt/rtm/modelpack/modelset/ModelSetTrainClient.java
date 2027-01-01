package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.TrainConfig;

/** 列車の ModelSet (画面側) */
public class ModelSetTrainClient extends ModelSetVehicleBaseClient<TrainConfig> {
    public final String sound_brakeRelease_s;
    public final String sound_brakeRelease_w;

    public ModelSetTrainClient() {
        super();
        this.sound_brakeRelease_s = null;
        this.sound_brakeRelease_w = null;
    }

    public ModelSetTrainClient(TrainConfig config) {
        super(config);
        this.sound_brakeRelease_s = config.sound_BrakeRelease == null ? null
                : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getResource(config.sound_BrakeRelease).toString();
        this.sound_brakeRelease_w = config.sound_BrakeRelease2 == null ? null
                : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getResource(config.sound_BrakeRelease2).toString();
    }

    /** bogieModels */
    public jp.ngt.rtm.render.ModelObject[] getBogieModels() {
        return bogies(this);
    }

    @Override
    public TrainConfig getDummyConfig() {
        return TrainConfig.getDummyConfig();
    }
}
