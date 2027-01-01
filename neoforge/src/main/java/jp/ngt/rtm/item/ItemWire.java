package jp.ngt.rtm.item;

import jp.ngt.rtm.modelpack.cfg.WireConfig;

/** 電線のアイテム */
public abstract class ItemWire extends ItemWithModel {
    protected ItemWire(Properties properties) {
        super(properties);
    }

    @Override
    public String getModelType(Object stack) {
        return WireConfig.TYPE;
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return "BasicWireBlack";
    }
}
