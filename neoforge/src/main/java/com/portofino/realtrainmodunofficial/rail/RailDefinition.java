package com.portofino.realtrainmodunofficial.rail;

import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.rtm.modelpack.cfg.RailConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetRail;

import java.util.List;

/** レールの定義 */
public class RailDefinition {
    /** ブロック・メタ値・厚み */
    public record Ballast(String blockId, int meta, float height) {
    }

    private final String packName;
    private final RailConfig config;
    private final ModelSpec model;
    /** 道床の候補 */
    private final List<Ballast> ballastSets;
    private ModelSetRail modelSet;

    public RailDefinition(String packName, RailConfig config, List<Ballast> ballastSets) {
        this.packName = packName;
        this.config = config;
        this.model = ModelSpec.of(packName, config.model, config);
        this.ballastSets = ballastSets == null ? List.of() : List.copyOf(ballastSets);
    }

    public RailConfig getConfig() { return this.config; }
    public ModelSpec getModel() { return this.model; }

    public synchronized ModelSetRail getModelSet() {
        if (this.modelSet == null) this.modelSet = new ModelSetRail(this.config);
        return this.modelSet;
    }

    public String getId() { return this.config.getName(); }
    public String getDisplayName() { return this.config.getName(); }
    public String getPackName() { return this.packName; }
    public String getButtonTexture() { return this.config.buttonTexture == null ? "" : this.config.buttonTexture; }
    public String getTags() { return this.config.tags == null ? "" : this.config.tags; }
    public int getBallastWidth() { return this.config.ballastWidth; }
    public List<Ballast> getBallastSets() { return this.ballastSets; }
}
