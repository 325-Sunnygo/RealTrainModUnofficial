package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.FlagConfig;

/** 旗 (1.12.2) */
public class TextureSetFlag extends TextureSetBase<FlagConfig> {
    public TextureSetFlag() {
    }

    public TextureSetFlag(FlagConfig config) {
        super(config);
    }

    @Override
    public FlagConfig getDummyConfig() {
        FlagConfig dummy = new FlagConfig();
        dummy.texture = "textures/flag/flag_RTM3Anniversary.png";
        dummy.width = 1.0F;
        dummy.height = 1.0F;
        return dummy;
    }
}
