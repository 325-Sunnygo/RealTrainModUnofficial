package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.MachineConfig;
import net.minecraft.resources.ResourceLocation;

/** 機械の ModelSet */
public class ModelSetMachine extends ModelSetBase<MachineConfig> {
    public final ResourceLocation sound_OnActivate;
    public final ResourceLocation sound_Running;

    public ModelSetMachine() {
        super();
        this.sound_OnActivate = this.sound_Running = null;
    }

    public ModelSetMachine(MachineConfig config) {
        super(config);
        this.sound_OnActivate = this.getSoundResource(config.sound_OnActivate);
        this.sound_Running = this.getSoundResource(config.sound_Running);
    }

    @Override public MachineConfig getDummyConfig() { return MachineConfig.getDummy(); }
}
