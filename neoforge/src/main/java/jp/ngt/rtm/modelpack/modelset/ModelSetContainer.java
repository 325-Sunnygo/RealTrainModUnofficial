package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.ContainerConfig;

/** コンテナの ModelSet */
public class ModelSetContainer extends ModelSetBase<ContainerConfig> {
    public ModelSetContainer() { super(); }
    public ModelSetContainer(ContainerConfig config) { super(config); }

    @Override public ContainerConfig getDummyConfig() { return ContainerConfig.getDummy(); }

    /** model: 形だけ */
    @Override
    public Object getModel() {
        var object = this.getModelObject();
        return object == null ? null : object.model;
    }

    /** texture */
    public Object getTexture() {
        return this.cfg.containerTexture == null ? null : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getResource(this.cfg.containerTexture);
    }
}
