package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.texture.SignBoardProperty;

/** 看板の設定 (1.12.2) */
public class SignboardConfig extends TextureConfig {
    public int backTexture;
    public int frame;
    public int animationCycle;
    public int color;
    public int lightValue;

    public static SignboardConfig of(SignBoardProperty property) {
        SignboardConfig config = new SignboardConfig();
        config.copy(property);
        config.backTexture = property.backTexture;
        config.frame = property.frame;
        config.animationCycle = property.animationCycle;
        config.color = property.color;
        config.lightValue = property.lightValue;
        config.init();
        return config;
    }

    @Override
    public void init() {
        super.init();
        this.texture = fixName(this.texture);
        this.frame = Math.max(1, this.frame);
        this.animationCycle = Math.max(1, this.animationCycle);
        if (this.color < 0) {
            this.color = 0x101010;
        }
    }

    public static String fixName(String name) {
        return SignBoardProperty.fixName(name);
    }
}
