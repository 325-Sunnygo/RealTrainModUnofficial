package jp.ngt.rtm.modelpack.cfg;

/** 機械の JSON */
public class MachineConfig extends ModelConfig implements IConfigWithType {
    public static final String TYPE = "ModelMachine";

    private String name;
    public ModelSource model;
    public String machineType;
    public String sound_OnActivate;
    public String sound_Running;
    public boolean rotateByMetadata;
    /** カントに合わせて傾く */
    public boolean followRailAngle;
    /** {入力なし, あり} */
    public int[] brightness;
    public DataFormConfig customForm;

    @Override
    public void init() {
        super.init();
        if (this.brightness == null || this.brightness.length < 2) this.brightness = new int[]{0, 0};
        if (this.customForm != null) this.customForm.initialize(this.defaultValues, this.name);
    }

    @Override public String getName() { return this.name; }
    @Override public String getModelType() { return TYPE; }
    @Override public String getSubType() { return this.machineType; }
    @Override public ModelSource getModel() { return this.model; }

    public static MachineConfig getDummy() {
        MachineConfig cfg = new MachineConfig();
        cfg.name = "dummy";
        cfg.machineType = "N";
        cfg.init();
        return cfg;
    }
}
