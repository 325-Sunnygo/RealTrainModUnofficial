package jp.ngt.rtm.modelpack.texture;

import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;

/** 旗 */
public class FlagProperty extends TextureProperty {
    public static final FlagProperty DUMMY = new FlagProperty("textures/flag/flag_RTM3Anniversary.png", 1.0F, 1.0F, 24, 16);

    /** 縦横の分割数 */
    public int resolutionV, resolutionU;

    public FlagProperty() {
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
    }

    public FlagProperty(String texture, float width, float height, int resolutionU, int resolutionV) {
        super(texture, width, height, 0.0F);
        this.resolutionU = resolutionU;
        this.resolutionV = resolutionV;
    }

    @Override
    public TexturePropertyType getType() {
        return TexturePropertyType.Flag;
    }
}
