package jp.ngt.rtm.modelpack.texture;

import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;

/** 看板 */
public class SignBoardProperty extends TextureProperty {
    public static final SignBoardProperty DUMMY =
        new SignBoardProperty("textures/signboard/default.png", 1.0F, 1.0F, 0.0F, 0, 1, 1, 0, 0);

    /** 0:裏表同じ 1:裏表別 2:裏なし */
    public int backTexture;
    public int frame;
    public int animationCycle;
    /** 側面の色 */
    public int color;
    /** 0~15:通常 -15~-1:入力で点く -16:点滅 */
    public int lightValue;

    public SignBoardProperty() {
    }

    @Override
    public void init() {
        this.texture = fixName(this.texture);
        super.init();
        if (this.frame <= 0) {
            this.frame = 1;
        }
        if (this.animationCycle <= 0) {
            this.animationCycle = 1;
        }
        if (this.color < 0) {
            this.color = 0x101010;
        }
    }

    public SignBoardProperty(String texture, float width, float height, float depth, int backTexture, int frame,
                             int animationCycle, int color, int lightValue) {
        super(fixName(texture), width, height, depth);
        this.backTexture = backTexture;
        this.frame = frame;
        this.animationCycle = animationCycle;
        this.color = color;
        this.lightValue = lightValue;
    }

    @Override
    public TexturePropertyType getType() {
        return TexturePropertyType.SignBoard;
    }

    public static String fixName(String name) {
        return name.contains("textures") ? name : "textures/signboard/" + name + ".png";
    }
}
