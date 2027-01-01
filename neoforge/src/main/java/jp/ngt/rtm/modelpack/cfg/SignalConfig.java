package jp.ngt.rtm.modelpack.cfg;

/** 信号機の JSON */
public class SignalConfig extends ModelConfig {
    public static final String TYPE = "ModelSignal";

    private String signalName;
    public ModelSource model;
    public boolean rotateBody;
    /** 受ける信号の上限。0 なら ModelSetSignal が lights から決める */
    public int maxSignalLevel;
    public DataFormConfig customForm;
    @Deprecated public String signalModel;
    @Deprecated public String signalTexture;
    @Deprecated public String lightTexture;
    /** 動かない部分 */
    @Deprecated public Parts modelPartsFixture;
    @Deprecated public Parts modelPartsBody;
    /** "S(信号) I(点滅の間隔) P(部品 部品 …)" */
    @Deprecated public String[] lights;

    @Override
    public void init() {
        super.init();
        if (this.model == null) {
            this.model = new ModelSource();
            this.model.modelFile = this.signalModel;
            this.model.textures = new String[][]{this.lightTexture == null
                ? new String[]{"default", this.signalTexture, "Light"}
                : new String[]{"default", this.signalTexture, "Light", this.lightTexture}};
        }
        if (this.modelPartsFixture == null) this.modelPartsFixture = new Parts();
        if (this.modelPartsBody == null) this.modelPartsBody = new Parts();
        this.modelPartsFixture.initParts();
        this.modelPartsBody.initParts();
        if (this.customForm != null) this.customForm.initialize(this.defaultValues, this.signalName);
    }

    @Override public String getName() { return this.signalName; }
    @Override public String getModelType() { return TYPE; }
    @Override public ModelSource getModel() { return this.model; }

    public static SignalConfig getDummyConfig() {
        SignalConfig config = new SignalConfig();
        config.signalName = "DummySignal";
        config.init();
        return config;
    }
}
