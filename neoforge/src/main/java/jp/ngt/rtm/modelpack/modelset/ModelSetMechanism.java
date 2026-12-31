package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.MechanismConfig;

/** 歯車などの ModelSet */
public class ModelSetMechanism extends ModelSetBase<MechanismConfig> {
    public ModelSetMechanism() { super(); }
    public ModelSetMechanism(MechanismConfig config) { super(config); }

    @Override public MechanismConfig getDummyConfig() { return MechanismConfig.getDummy(); }
}
