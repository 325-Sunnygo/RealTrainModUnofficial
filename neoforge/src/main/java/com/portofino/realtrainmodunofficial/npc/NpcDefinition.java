package com.portofino.realtrainmodunofficial.npc;

import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.rtm.modelpack.cfg.NPCConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetNPC;

/** NPC の定義 */
public class NpcDefinition {
    private final String packName;
    private final NPCConfig config;
    private final ModelSpec model;
    private ModelSetNPC modelSet;

    public NpcDefinition(String packName, NPCConfig config) {
        this.packName = packName;
        this.config = config;
        this.model = ModelSpec.of(packName, config.model, config);
    }

    public NPCConfig getConfig() { return this.config; }
    /** 無ければ人の形 */
    public ModelSpec getModel() { return this.model; }
    public boolean hasModel() { return this.model.exists(); }

    public synchronized ModelSetNPC getModelSet() {
        if (this.modelSet == null) this.modelSet = new ModelSetNPC(this.config).from(this);
        return this.modelSet;
    }

    public String getId() { return this.config.getName(); }
    public String getPackName() { return this.packName; }
    public String getButtonTexture() { return text(this.config.buttonTexture); }
    public String getRole() { return text(this.config.role); }
    public String getSkinTexture() { return text(this.config.texture); }
    public String getLightTexture() { return text(this.config.lightTexture); }
    public String getServerScriptPath() { return text(this.config.serverScriptPath); }
    public String getTags() { return text(this.config.tags); }
    public float getHealth() { return this.config.health; }
    public float getSpeed() { return this.config.speed; }
    public float getDamage() { return this.config.damage; }

    private static String text(String value) { return value == null ? "" : value; }
}
