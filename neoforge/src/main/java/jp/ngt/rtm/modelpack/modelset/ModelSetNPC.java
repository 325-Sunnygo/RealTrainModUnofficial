package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.NPCConfig;

/** NPC の ModelSet */
public class ModelSetNPC extends ModelSetBase<NPCConfig> {
    public final ResourceLocation texture;
    public final ResourceLocation lightTexture;

    public ModelSetNPC() {
        super();
        this.texture = ModelPackManager.INSTANCE.getResource("textures/container/19g_JRF_0.png");
        this.lightTexture = null;
    }

    public ModelSetNPC(NPCConfig config) {
        super(config);
        this.texture = config.texture == null ? null : ModelPackManager.INSTANCE.getResource(config.texture);
        this.lightTexture = config.lightTexture == null ? null : ModelPackManager.INSTANCE.getResource(config.lightTexture);
    }

    @Override public NPCConfig getDummyConfig() { return NPCConfig.getDummy(); }
}
