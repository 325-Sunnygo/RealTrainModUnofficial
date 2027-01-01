package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** コネクタ */
public class BlockConnector extends BlockElectricalWiring {
    public BlockConnector() {
        this(InstalledObjectCategory.CONNECTOR_INPUT);
    }

    protected BlockConnector(InstalledObjectCategory category) {
        super(category, 1.0F, 5.0F);
    }
}
