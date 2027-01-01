package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import jp.ngt.rtm.modelpack.cfg.SignalConfig;

/** 信号機のアイテム */
public class ItemSignal extends InstalledObjectItem {
    public ItemSignal() {
        super(InstalledObjectCategory.SIGNAL);
    }

    @Override
    public String getModelType(Object stack) {
        return SignalConfig.TYPE;
    }

    @Override
    public String getDefaultModelName(Object stack) {
        return "4colorB";
    }
}
