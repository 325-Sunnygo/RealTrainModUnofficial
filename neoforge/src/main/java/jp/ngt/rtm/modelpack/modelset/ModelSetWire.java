package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.WireConfig;

/** 架線の ModelSet */
public class ModelSetWire extends ModelSetBase<WireConfig> {
    public ModelSetWire() { super(); }
    public ModelSetWire(WireConfig config) { super(config); }

    @Override public WireConfig getDummyConfig() { return WireConfig.getDummy(); }
}
