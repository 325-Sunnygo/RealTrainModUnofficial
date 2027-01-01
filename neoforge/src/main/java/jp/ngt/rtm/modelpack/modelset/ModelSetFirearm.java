package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.FirearmConfig;

/** 火砲の ModelSet */
public class ModelSetFirearm extends ModelSetBase<FirearmConfig> {
    public ModelSetFirearm() { super(); }
    public ModelSetFirearm(FirearmConfig config) { super(config); }

    @Override public FirearmConfig getDummyConfig() { return FirearmConfig.getDummyConfig(); }

    /** model: 形だけ */
    @Override
    public Object getModel() {
        var object = this.getModelObject();
        return object == null ? null : object.model;
    }

    /** texture */
    public Object getTexture() {
        return this.cfg.firearmTexture == null ? null : jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getResource(this.cfg.firearmTexture);
    }
}
