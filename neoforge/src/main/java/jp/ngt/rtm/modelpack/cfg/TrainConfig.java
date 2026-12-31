package jp.ngt.rtm.modelpack.cfg;

import java.util.Arrays;

/** 列車の JSON */
public class TrainConfig extends VehicleBaseConfig implements IConfigWithType {
    public static final String TYPE = "ModelTrain";

    public String trainName;
    public String trainType;

    private ModelSource trainModel2;
    private ModelSource[] bogieModel3;

    @Deprecated
    private ModelSource bogieModel2;
    @Deprecated
    private String trainModel;
    @Deprecated
    private String bogieModel;
    @Deprecated
    private String trainTexture;
    @Deprecated
    private String bogieTexture;

    public String sound_BrakeRelease;
    public String sound_BrakeRelease2;
    public boolean muteJointSound;
    public float[][] jointDelay; // 車輪は 3 つ以上でもよい

    public boolean isSingleTrain;

    private float[][] bogiePos;
    public float trainDistance;

    public float accelerateion;

    public float[] accelerateions;
    public float[] maxSpeed;
    public float[] deccelerations;

    public float rolling;
    public float[][] pantoPos;

    public float rollSpeedCoefficient;
    public float rollVariationCoefficient;
    public float rollWidthCoefficient;

    public boolean useVariableAcceleration;
    public boolean useVariableDeceleration;

    public String sound_CpFin;
    public String sound_Joint;
    public String sound_JointReverb;
    public String sound_Notch;
    public String sound_Reversal;

    @Override
    public void init() {
        super.init();

        if (this.trainModel2 == null) {
            this.trainModel2 = new ModelSource();
            this.trainModel2.modelFile = this.trainModel;
            this.trainModel2.textures = new String[][]{{"default", this.trainTexture}};
        }

        if (this.bogieModel3 == null) {
            this.bogieModel3 = new ModelSource[2];
            if (this.bogieModel2 != null) {
                this.bogieModel3[0] = this.bogieModel3[1] = this.bogieModel2;
            } else {
                ModelSource model = new ModelSource();
                model.modelFile = this.bogieModel;
                model.textures = new String[][]{{"default", this.bogieTexture}};
                this.bogieModel3[0] = this.bogieModel3[1] = model;
            }
        }

        this.sound_BrakeRelease = this.fixSoundPath(this.sound_BrakeRelease);
        this.sound_BrakeRelease2 = this.fixSoundPath(this.sound_BrakeRelease2);

        this.sound_CpFin = this.fixSoundPath(this.sound_CpFin);
        this.sound_Joint = this.fixSoundPath(this.sound_Joint);
        this.sound_JointReverb = this.fixSoundPath(this.sound_JointReverb);
        this.sound_Notch = this.fixSoundPath(this.sound_Notch);
        this.sound_Reversal = this.fixSoundPath(this.sound_Reversal);

        if (this.bogiePos == null) {
            this.bogiePos = new float[][]{{0.0F, 0.0F, 7.125F}, {0.0F, 0.0F, -7.125F}};
        }

        if (this.trainDistance <= 0.0F) {
            this.trainDistance = 10.125F;
        }

        if (this.accelerateion <= 0.0F) {
            this.accelerateion = 0.001736F;
        }

        if (this.maxSpeed == null || (!this.notDisplayCab && this.maxSpeed.length != 5)) {
            this.maxSpeed = new float[]{0.36F, 0.72F, 1.08F, 1.44F, 1.80F};
        }

        if (this.accelerateions == null || (!this.notDisplayCab && this.accelerateions.length != this.maxSpeed.length)) {
            this.accelerateions = new float[this.maxSpeed.length];
            Arrays.fill(this.accelerateions, this.accelerateion);
        }

        if (this.deccelerations == null || (!this.notDisplayCab && this.deccelerations.length != 9)) {
            this.deccelerations = new float[]{-0.0002F, -0.0005F, -0.001F, -0.0015F, -0.002F, -0.0025F, -0.003F, -0.0035F, -0.01F};
        }

        this.rolling *= 5.0F;

        if (this.jointDelay == null) {
            float f0 = 1.9F;
            this.jointDelay = new float[][]{{0.0F, f0}, {0.0F, f0}};
        }

        if (this.serverScriptPath == null) {
            this.useVariableAcceleration = false;
            this.useVariableDeceleration = false;
        }
    }

    @Override
    public String getName() {
        return this.trainName;
    }

    @Override
    public String getModelType() {
        return TYPE;
    }

    @Override
    public ModelSource getModel() {
        return this.trainModel2;
    }

    public ModelSource getBogieModel(int par1) {
        return this.bogieModel3[par1];
    }

    public void setBogiePos(float[][] positions) {this.bogiePos=positions;}
    public void setSlotPos(float[][] positions) {this.slotPos=positions;}
    public float[][] getBogiePos() {
        return this.bogiePos;
    }

    public static TrainConfig getDummyConfig() {
        TrainConfig config = new TrainConfig();
        config.trainName = "Dummy";
        config.trainType = "N";
        config.init();
        return config;
    }

    public String getSubType() {
        return this.trainType;
    }

    /** 1.12.2 */
    public boolean isNotchInRange(int notch) {
        return notch < 0 ? -notch <= this.deccelerations.length - 1 : notch <= this.maxSpeed.length;
    }
}
