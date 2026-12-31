package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.ConnectorConfig;

/** 碍子・コネクターの ModelSet */
public class ModelSetConnector extends ModelSetBase<ConnectorConfig> {
    public ModelSetConnector() { super(); }
    public ModelSetConnector(ConnectorConfig config) { super(config); }

    @Override public ConnectorConfig getDummyConfig() { return ConnectorConfig.getDummy(); }
}
