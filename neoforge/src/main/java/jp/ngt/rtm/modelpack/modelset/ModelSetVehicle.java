package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.VehicleConfig;

/** 自動車などの ModelSet */
public class ModelSetVehicle extends ModelSetVehicleBase<VehicleConfig> {
    public ModelSetVehicle() {
        super();
    }

    public ModelSetVehicle(VehicleConfig config) {
        super(config);
    }

    @Override
    public VehicleConfig getDummyConfig() {
        return VehicleConfig.getDummy();
    }
}
