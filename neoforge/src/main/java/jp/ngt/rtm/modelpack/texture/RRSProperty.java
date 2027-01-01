package jp.ngt.rtm.modelpack.texture;

import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;

/** 道路標識 */
public class RRSProperty extends TextureProperty {
    public static final RRSProperty DUMMY = new RRSProperty("textures/rrs/rrs_01.png");

    public RRSProperty(String name) {
        super(fixName(name), 0.5F, 0.5F, 0.0F);
    }

    @Override
    public void init() {
        super.init();
        this.width = 0.5F;
        this.height = 0.5F;
    }

    @Override
    public TexturePropertyType getType() {
        return TexturePropertyType.RRS;
    }

    public static String fixName(String name) {
        return name.contains("textures") ? name : "textures/rrs/" + name;
    }

    @Override
    public int getUCountInGui() {
        return 8;
    }

    @Override
    public int getUWidthInGui() {
        return 50;
    }

    @Override
    public int getVCountInGui() {
        return 4;
    }

    @Override
    public int getVHeightInGui() {
        return 50;
    }
}
