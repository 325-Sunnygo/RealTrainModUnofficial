package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.ContainerConfig;

/** コンテナの ModelSet */
public class ModelSetContainer extends ModelSetBase<ContainerConfig> {
    public ModelSetContainer() { super(); }
    public ModelSetContainer(ContainerConfig config) { super(config); }

    @Override public ContainerConfig getDummyConfig() { return ContainerConfig.getDummy(); }
}
