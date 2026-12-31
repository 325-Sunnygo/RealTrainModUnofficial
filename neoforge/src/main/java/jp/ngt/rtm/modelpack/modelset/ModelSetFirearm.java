package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.FirearmConfig;

/** 火砲の ModelSet */
public class ModelSetFirearm extends ModelSetBase<FirearmConfig> {
    public ModelSetFirearm() { super(); }
    public ModelSetFirearm(FirearmConfig config) { super(config); }

    @Override public FirearmConfig getDummyConfig() { return FirearmConfig.getDummyConfig(); }
}
