package com.portofino.realtrainmodunofficial.cargo;

import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.rtm.modelpack.cfg.ContainerConfig;
import jp.ngt.rtm.modelpack.cfg.FirearmConfig;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetContainer;
import jp.ngt.rtm.modelpack.modelset.ModelSetFirearm;
import net.minecraft.world.phys.Vec3;

/** コンテナ・火砲の定義 */
public class CargoDefinition {
    public enum Kind { CONTAINER, FIREARM }

    /** パックが無い火砲の代わり */
    public static final CargoDefinition DUMMY_FIREARM = new CargoDefinition("", FirearmConfig.getDummyConfig());

    private final String packName;
    private final ModelConfig config;
    private final ModelSpec model;
    private ModelSetBase<?> modelSet;

    public CargoDefinition(String packName, ModelConfig config) {
        this.packName = packName;
        this.config = config;
        var source = config.getModel();
        // 滑らかさは RTM の設定 (本家)
        this.model = new ModelSpec(packName, source.modelFile, source.textures, null, ModelSpec.accuracy(config),
            jp.ngt.rtm.RTMConfig.smoothing, true, config.scale, source.shaders());
    }

    public ModelConfig getConfig() { return this.config; }
    /** 火砲でなければ例外 */
    public FirearmConfig firearm() { return (FirearmConfig) this.config; }
    public ModelSpec getModel() { return this.model; }

    public synchronized ModelSetBase<?> getModelSet() {
        if (this.modelSet == null) {
            this.modelSet = this.config instanceof FirearmConfig firearm ? new ModelSetFirearm(firearm)
                : new ModelSetContainer((ContainerConfig) this.config);
            this.modelSet.from(this);
        }
        return this.modelSet;
    }

    public String getId() { return this.config.getName(); }
    public String getDisplayName() { return this.config.getName(); }
    public String getPackName() { return this.packName; }
    public Kind getKind() { return this.config instanceof FirearmConfig ? Kind.FIREARM : Kind.CONTAINER; }
    public String getButtonTexture() { return this.config.buttonTexture == null ? "" : this.config.buttonTexture; }
    public String getTags() { return this.config.tags == null ? "" : this.config.tags; }
    public float getContainerHeight() { return this.config instanceof ContainerConfig container ? container.containerHeight : 0.0F; }

    public Vec3 getMuzzlePos() { return vec(this.firearm().muzzlePos); }
    public Vec3 getPlayerPos() { return vec(this.firearm().playerPos); }
    public float[] getYawRange() { return this.firearm().yaw; }
    public float[] getPitchRange() { return this.firearm().pitch; }
    public Vec3 getPartsPosN() { return vec(this.firearm().modelPartsN.pos); }
    public Vec3 getPartsPosY() { return vec(this.firearm().modelPartsY.pos); }
    public Vec3 getPartsPosX() { return vec(this.firearm().modelPartsX.pos); }
    public Vec3 getPartsPosBarrel() { return vec(this.firearm().modelPartsBarrel.pos); }
    public float getRotationSpeedY() { return this.firearm().rotationSpeedY; }
    public float getRotationSpeedX() { return this.firearm().rotationSpeedX; }
    public float getRecoil() { return this.firearm().recoil; }
    public boolean isFpvMode() { return this.firearm().fpvMode; }

    private static Vec3 vec(float[] values) { return new Vec3(values[0], values[1], values[2]); }
}
