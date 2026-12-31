package jp.ngt.rtm.modelpack.cfg;

/** 飾りの JSON */
public class OrnamentConfig extends ModelConfig implements IConfigWithType {
    public static final String TYPE = "ModelOrnament";

    private String name;
    public ModelSource model;
    public String ornamentType;
    /** 階段と足場を動く歩道にする速さ */
    public float conveyorSpeed;
    /** 置いた時の大きさの下限 */
    public float minRandomScale;

    @Override
    public void init() {
        super.init();
        if (this.minRandomScale <= 0.0F) this.minRandomScale = 1.0F;
    }

    @Override public String getName() { return this.name; }
    @Override public String getModelType() { return TYPE; }
    @Override public String getSubType() { return this.ornamentType; }
    @Override public ModelSource getModel() { return this.model; }

    public static OrnamentConfig getDummy() {
        OrnamentConfig cfg = new OrnamentConfig();
        cfg.name = "dummy";
        cfg.ornamentType = "N";
        cfg.init();
        return cfg;
    }
}
