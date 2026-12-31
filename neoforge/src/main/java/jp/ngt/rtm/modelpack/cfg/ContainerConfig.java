package jp.ngt.rtm.modelpack.cfg;

/** コンテナの JSON */
public class ContainerConfig extends ModelConfig {
    public static final String TYPE = "ModelContainer";

    private String containerName;
    /** 1.12.2 */
    public ModelSource model;
    public String containerModel;
    public String containerTexture;
    public float containerWidth;
    public float containerHeight;
    public float containerLength;

    @Override
    public void init() {
        super.init();
        if (this.model == null) this.model = single(this.containerModel, this.containerTexture);
        if (this.containerWidth <= 0.0F) this.containerWidth = 1.0F;
        if (this.containerHeight <= 0.0F) this.containerHeight = 1.0F;
        if (this.containerLength <= 0.0F) this.containerLength = 1.0F;
    }

    @Override public String getName() { return this.containerName; }
    @Override public String getModelType() { return TYPE; }
    @Override public ModelSource getModel() { return this.model; }

    public static ContainerConfig getDummy() {
        ContainerConfig cfg = new ContainerConfig();
        cfg.containerName = "dummy";
        cfg.init();
        return cfg;
    }
}
