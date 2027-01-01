package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.texture.FlagProperty;

/** 旗の設定 (1.12.2) */
public class FlagConfig extends TextureConfig {
    public int resolutionV, resolutionU;
    public float poleLength;

    public static FlagConfig of(FlagProperty property) {
        FlagConfig config = new FlagConfig();
        config.copy(property);
        config.resolutionU = property.resolutionU;
        config.resolutionV = property.resolutionV;
        config.init();
        return config;
    }

    @Override
    public void init() {
        super.init();
        if (this.resolutionU <= 0) {
            this.resolutionU = 24;
        }
        if (this.resolutionV <= 0) {
            this.resolutionV = 16;
        }
        if (this.poleLength <= 0.0F) {
            this.poleLength = 1.0F;
        }
    }
}
