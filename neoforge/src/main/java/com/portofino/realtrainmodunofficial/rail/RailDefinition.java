package com.portofino.realtrainmodunofficial.rail;

import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.rtm.modelpack.cfg.RailConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetRail;

/** レールの定義 */
public class RailDefinition {
    private final String packName;
    private final RailConfig config;
    private final ModelSpec model;
    private ModelSetRail modelSet;

    public RailDefinition(String packName, RailConfig config) {
        this.packName = packName;
        this.config = config;
        this.model = ModelSpec.of(packName, config.model, config);
    }

    public RailConfig getConfig() { return this.config; }
    public ModelSpec getModel() { return this.model; }

    public synchronized ModelSetRail getModelSet() {
        if (this.modelSet == null) this.modelSet = new ModelSetRail(this.config).from(this);
        return this.modelSet;
    }

    public String getId() { return this.config.getName(); }
    public String getDisplayName() { return this.config.getName(); }
    public String getPackName() { return this.packName; }
    public String getButtonTexture() { return this.config.buttonTexture == null ? "" : this.config.buttonTexture; }
    public String getTags() { return this.config.tags == null ? "" : this.config.tags; }
}
