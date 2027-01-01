package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.block.tileentity.MechanismType;

/** 歯車などの JSON (1.12.2) */
public class MechanismConfig extends ModelConfig {
    public static final String TYPE = "ModelMechanism";

    private String name;
    public ModelSource model;
    public MechanismType type;
    /** [上, 南, 西, 北, 東] */
    public float[] transmissionRatioON, transmissionRatioOFF;
    public float maxSpeed;
    public float acceleration;
    public float radius;
    public int teethCount;
    public boolean useRedstonePower;

    @Override
    public void init() {
        super.init();
        if (this.type == null) this.type = MechanismType.GEAR;
        if (this.transmissionRatioON == null || this.transmissionRatioON.length != 5) this.transmissionRatioON = new float[]{1, 0, 0, 0, 0};
        if (this.transmissionRatioOFF == null || this.transmissionRatioOFF.length != 5) this.transmissionRatioOFF = new float[]{1, 0, 0, 0, 0};
        this.useRedstonePower |= !java.util.Arrays.equals(this.transmissionRatioON, this.transmissionRatioOFF);
    }

    @Override public String getName() { return this.name; }
    @Override public String getModelType() { return TYPE; }
    @Override public ModelSource getModel() { return this.model; }

    public static MechanismConfig getDummy() {
        MechanismConfig cfg = new MechanismConfig();
        cfg.name = "dummy";
        cfg.init();
        return cfg;
    }
}
