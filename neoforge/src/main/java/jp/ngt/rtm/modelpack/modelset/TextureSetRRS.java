package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.RRSConfig;

/** 道路標識 (1.12.2) */
public class TextureSetRRS extends TextureSetBase<RRSConfig> {
    public TextureSetRRS() {
    }

    public TextureSetRRS(RRSConfig config) {
        super(config);
    }

    @Override
    public RRSConfig getDummyConfig() {
        return new RRSConfig("textures/rrs/rrs_01.png");
    }
}
