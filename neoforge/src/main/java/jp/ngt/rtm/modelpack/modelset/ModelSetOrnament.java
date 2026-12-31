package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.OrnamentConfig;

/** 飾りの ModelSet */
public class ModelSetOrnament extends ModelSetBase<OrnamentConfig> {
    public ModelSetOrnament() { super(); }
    public ModelSetOrnament(OrnamentConfig config) { super(config); }

    @Override public OrnamentConfig getDummyConfig() { return OrnamentConfig.getDummy(); }
}
