package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.io.ResourceLocationCustom;
import jp.ngt.rtm.modelpack.cfg.TextureConfig;
import jp.ngt.rtm.modelpack.state.DataFormatter;

/** 画像だけの物 (1.12.2) */
public abstract class TextureSetBase<T extends TextureConfig> extends ResourceSet<T> {
    protected final T cfg;
    public final ResourceLocation texture;
    private final boolean dummy;

    protected TextureSetBase() {
        this(null, true);
    }

    protected TextureSetBase(T config) {
        this(config, false);
    }

    private TextureSetBase(T config, boolean dummy) {
        this.cfg = dummy ? this.getDummyConfig() : config;
        this.dummy = dummy;
        this.dataFormatter = new DataFormatter(this.cfg);
        this.texture = new ResourceLocationCustom(this.cfg.texture);
    }

    @Override
    public T getConfig() {
        return this.cfg;
    }

    @Override
    public boolean isDummy() {
        return this.dummy;
    }
}
