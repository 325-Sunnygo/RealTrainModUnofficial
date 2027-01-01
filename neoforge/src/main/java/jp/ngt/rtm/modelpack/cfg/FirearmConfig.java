package jp.ngt.rtm.modelpack.cfg;

/** 火砲の JSON */
public class FirearmConfig extends ModelConfig {
    public static final String TYPE = "ModelFirearm";

    private String firearmName;
    /** 1.12.2 */
    public ModelSource model;
    public String firearmModel;
    public String firearmTexture;
    /** N: 動かない, Y: 旋回, X: 旋回と仰角, Barrel: 砲身 */
    public Parts modelPartsN, modelPartsY, modelPartsX, modelPartsBarrel;
    public float[] muzzlePos;
    public float[] playerPos;
    /** {最大, 最小} */
    public float[] yaw, pitch;
    public float rotationSpeedY;
    public float rotationSpeedX;
    public float recoil;
    /** 1.12.2: 部品を別々に描く */
    public boolean useOldSystem;
    public int rateOfFire, magazineSize;
    /** 1.12.2: コマンドで撃つ弾。0: 40cm, 4: 12.7mm */
    public byte ammoType;
    /** 1.12.2 */
    public String bulletType;
    /** 一人称では描かない */
    public boolean fpvMode;

    @Override
    public void init() {
        super.init();
        if (this.model == null) {
            this.model = single(this.firearmModel, this.firearmTexture);
            this.useOldSystem = true;
        }
        if (this.rateOfFire < 0) this.rateOfFire = 20;
        if (this.magazineSize < 0) this.magazineSize = 1;
        if (this.modelPartsN == null) this.modelPartsN = new Parts();
        if (this.modelPartsY == null) this.modelPartsY = new Parts();
        if (this.modelPartsX == null) this.modelPartsX = new Parts();
        if (this.modelPartsBarrel == null) this.modelPartsBarrel = new Parts();
        this.modelPartsN.initParts();
        this.modelPartsY.initParts();
        this.modelPartsX.initParts();
        this.modelPartsBarrel.initParts();
        if (this.muzzlePos == null || this.muzzlePos.length != 3) this.muzzlePos = new float[]{0.0F, 0.0F, 5.0F};
        if (this.playerPos == null || this.playerPos.length != 3) this.playerPos = new float[]{0.0F, 2.0F, -1.0F};
        if (this.yaw == null || this.yaw.length != 2) this.yaw = new float[]{0.0F, 0.0F};
        if (this.pitch == null || this.pitch.length != 2) this.pitch = new float[]{0.0F, 0.0F};
    }

    @Override public String getName() { return this.firearmName; }
    @Override public String getModelType() { return TYPE; }
    @Override public ModelSource getModel() { return this.model; }

    public static FirearmConfig getDummyConfig() {
        FirearmConfig config = new FirearmConfig();
        config.firearmName = "DummyFirearm";
        config.init();
        return config;
    }
}
