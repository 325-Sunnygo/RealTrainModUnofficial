package jp.ngt.rtm.modelpack.cfg;

/** 架線の JSON */
public class WireConfig extends ModelConfig {
    public static final String TYPE = "ModelWire";

    private String name;
    public ModelSource model;
    /** たわみ */
    public float deflectionCoefficient;
    /** 長いほど大きく効く */
    public float lengthCoefficient;
    public float sectionLength;
    public float yOffset;

    @Override public String getName() { return this.name; }
    @Override public String getModelType() { return TYPE; }
    @Override public ModelSource getModel() { return this.model; }

    public static WireConfig getDummy() {
        WireConfig cfg = new WireConfig();
        cfg.name = "dummy";
        cfg.init();
        return cfg;
    }
}
