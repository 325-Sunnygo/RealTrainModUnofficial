package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.texture.RRSProperty;

/** 道路標識の設定 (1.12.2) */
public class RRSConfig extends TextureConfig {
    public RRSConfig(String name) {
        this.texture = fixName(name);
    }

    public static RRSConfig of(RRSProperty property) {
        RRSConfig config = new RRSConfig(property.texture);
        config.init();
        return config;
    }

    @Override
    public void init() {
        super.init();
        this.width = 0.5F;
        this.height = 0.5F;
    }

    public static String fixName(String name) {
        return RRSProperty.fixName(name);
    }

    @Override
    public int getUCountInGui() {
        return 8;
    }

    @Override
    public int getVCountInGui() {
        return 4;
    }
}
