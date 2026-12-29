package com.portofino.realtrainmodunofficial.npc;

import java.util.Map;

/** NPC (ModelNPC_*.json) */
public class NpcDefinition {
    private final String id;
    private final String packName;
    private final String buttonTexture;
    private final String role;
    /** MQO case */
    private final String skinTexture;
    /** MQO model case */
    private final String modelFile;
    private final Map<String, String> textureOverrides;

    public NpcDefinition(String id, String packName, String buttonTexture, String role,
                         String skinTexture, String modelFile, Map<String, String> textureOverrides) {
        this.id = id;
        this.packName = packName;
        this.buttonTexture = buttonTexture == null ? "" : buttonTexture;
        this.role = role == null ? "" : role;
        this.skinTexture = skinTexture == null ? "" : skinTexture;
        this.modelFile = modelFile == null ? "" : modelFile;
        this.textureOverrides = textureOverrides == null ? Map.of() : Map.copyOf(textureOverrides);
    }

    /** 本家 ResourceConfig.tags: 選択画面の検索語 */
    private String tags = "";

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags == null ? "" : tags;
    }

    public String getId() { return id; }
    public String getPackName() { return packName; }
    public String getButtonTexture() { return buttonTexture; }
    public String getRole() { return role; }
    public String getSkinTexture() { return skinTexture; }
    public String getModelFile() { return modelFile; }
    public Map<String, String> getTextureOverrides() { return textureOverrides; }
    public boolean hasModel() { return !this.modelFile.isBlank(); }

    // ---- original NPCConfig.serverScriptPath (ModelConfig …
    private String serverScriptPath = "";

    public String getServerScriptPath() { return serverScriptPath; }

    public boolean hasServerScript() {
        return serverScriptPath != null && !serverScriptPath.isBlank();
    }

    public void setServerScriptPath(String path) {
        this.serverScriptPath = path == null ? "" : path;
    }

    // ---- 本家 NPCConfig / ModelConfig の残り
    private String lightTexture = "";
    private String rendererPath = "";
    private boolean smoothing;
    private float health = 40.0F;
    private float speed = 0.45F;
    private float damage = 1.0F;

    public String getLightTexture() { return lightTexture; }
    public String getRendererPath() { return rendererPath; }
    public boolean isSmoothing() { return smoothing; }
    public float getHealth() { return health; }
    public float getSpeed() { return speed; }
    public float getDamage() { return damage; }

    void setRendering(String lightTexture, String rendererPath, boolean smoothing) {
        this.lightTexture = lightTexture;
        this.rendererPath = rendererPath;
        this.smoothing = smoothing;
    }

    /** 0 以下は本家の既定値 */
    void setAbility(float health, float speed, float damage) {
        this.health = health <= 0.0F ? 40.0F : health;
        this.speed = speed <= 0.0F ? 0.45F : speed;
        this.damage = damage <= 0.0F ? 1.0F : damage;
    }
}
