package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.texture.TextureProperty;

/** 画像だけの物の設定 (1.12.2) */
public abstract class TextureConfig extends ResourceConfig {
    public String texture;
    public float height, width, depth;

    @Override
    public String getName() {
        return this.texture;
    }

    protected final void copy(TextureProperty property) {
        this.texture = property.texture;
        this.width = property.width;
        this.height = property.height;
        this.depth = property.depth;
    }

    public int getUCountInGui() {
        return 4;
    }

    public int getVCountInGui() {
        return 2;
    }
}
