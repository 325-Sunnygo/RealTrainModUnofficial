package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.SignboardConfig;

/** 看板 (1.12.2) */
public class TextureSetSignboard extends TextureSetBase<SignboardConfig> {
    public TextureSetSignboard() {
    }

    public TextureSetSignboard(SignboardConfig config) {
        super(config);
    }

    @Override
    public SignboardConfig getDummyConfig() {
        SignboardConfig dummy = new SignboardConfig();
        dummy.texture = "textures/signboard/default.png";
        dummy.width = 1.0F;
        dummy.height = 1.0F;
        return dummy;
    }
}
