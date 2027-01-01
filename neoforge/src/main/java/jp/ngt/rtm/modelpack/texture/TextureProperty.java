package jp.ngt.rtm.modelpack.texture;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;

/** 看板・旗・標識の画像 */
public abstract class TextureProperty {
    public String texture;
    public float height, width, depth;
    public String displayName;
    protected ResourceLocation resource;

    protected TextureProperty() {
    }

    /** 1.12.2 の設定から */
    public static TextureProperty of(jp.ngt.rtm.modelpack.cfg.TextureConfig config) {
        return switch (config) {
            case jp.ngt.rtm.modelpack.cfg.SignboardConfig sign -> new SignBoardProperty(sign.texture, sign.width, sign.height, sign.depth,
                sign.backTexture, sign.frame, sign.animationCycle, sign.color, sign.lightValue);
            case jp.ngt.rtm.modelpack.cfg.FlagConfig flag -> new FlagProperty(flag.texture, flag.width, flag.height, flag.resolutionU,
                flag.resolutionV);
            default -> new RRSProperty(config.texture);
        };
    }

    /** JSON から作った後の仕上げ */
    public void init() {
        this.displayName = this.texture == null ? null : this.texture.replace("textures/signboard/", "").replace(".png", "");
    }

    protected TextureProperty(String texture, float width, float height, float depth) {
        this.texture = texture;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.init();
    }

    public ResourceLocation getTexture() {
        if (this.resource == null) {
            this.resource = new ResourceLocation(this.texture);
        }
        return this.resource;
    }

    public abstract TexturePropertyType getType();

    public int getUCountInGui() {
        return 4;
    }

    public int getUWidthInGui() {
        return 100;
    }

    public int getVCountInGui() {
        return 2;
    }

    public int getVHeightInGui() {
        return 100;
    }
}
