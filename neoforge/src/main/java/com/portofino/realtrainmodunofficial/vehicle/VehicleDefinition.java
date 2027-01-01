package com.portofino.realtrainmodunofficial.vehicle;

import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/** 車両の定義 */
public class VehicleDefinition {
    /** 元の JSON */
    private jp.ngt.rtm.modelpack.cfg.ModelConfig modelConfig;

    public void setModelConfig(jp.ngt.rtm.modelpack.cfg.ModelConfig config) {this.modelConfig=config;}

    private com.portofino.realtrainmodunofficial.modelpack.ModelSpec model;
    private final com.portofino.realtrainmodunofficial.modelpack.ModelSpec[] bogieModels = new com.portofino.realtrainmodunofficial.modelpack.ModelSpec[2];

    /** 車体のモデル */
    public com.portofino.realtrainmodunofficial.modelpack.ModelSpec getModel() {
        if (this.model == null) {
            this.model = this.modelConfig == null ? com.portofino.realtrainmodunofficial.modelpack.ModelSpec.NONE
                : com.portofino.realtrainmodunofficial.modelpack.ModelSpec.of(this.packName, this.modelConfig.getModel(), this.modelConfig);
        }
        return this.model;
    }

    /** 台車のモデル。index: 0 か 1 */
    public com.portofino.realtrainmodunofficial.modelpack.ModelSpec getBogieModel(int index) {
        if (this.bogieModels[index] == null) {
            var config = this.getTrainConfig();
            this.bogieModels[index] = config == null ? com.portofino.realtrainmodunofficial.modelpack.ModelSpec.NONE
                : com.portofino.realtrainmodunofficial.modelpack.ModelSpec.of(this.packName, config.getBogieModel(index), config);
        }
        return this.bogieModels[index];
    }

    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> modelSet;

    /** 読み込みの時に作った物。スクリプトを動かすのはその 1 回だけ (本家) */
    void setModelSet(jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set) {
        this.modelSet = set.from(this);
    }

    public synchronized jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        if (this.modelSet == null) {
            this.modelSet = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.newVehicleSet(this.modelConfig, this.id).from(this);
        }
        return this.modelSet;
    }
    /** 列車でなければ null */
    public jp.ngt.rtm.modelpack.cfg.TrainConfig getTrainConfig() {
        return modelConfig instanceof jp.ngt.rtm.modelpack.cfg.TrainConfig tc ? tc : null;
    }

    /** 自動車でなければ null */
    public jp.ngt.rtm.modelpack.cfg.VehicleConfig getVehicleConfig() {
        return modelConfig instanceof jp.ngt.rtm.modelpack.cfg.VehicleConfig vc ? vc : null;
    }

    public jp.ngt.ngtlib.renderer.model.VecAccuracy getModelAccuracy() {
        // MEDIUM 以外は LOW (本家)
        String value=modelConfig==null?null:modelConfig.accuracy;
        return value==null || value.equals("MEDIUM")
            ? jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM : jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW;
    }

    public record BogieDefinition(Vec3 position) {
    }

    /** 開度 (0〜1) で動く部品 */
    public record DoorAnimationDefinition(List<String> objects, Vec3 closedPosition, Vec3 openTranslation,
                                          List<float[]> transforms, List<DoorAnimationDefinition> childParts) {
        public DoorAnimationDefinition {
            objects = objects == null ? List.of() : List.copyOf(objects);
            transforms = transforms == null ? List.of() : List.copyOf(transforms);
            childParts = childParts == null ? List.of() : List.copyOf(childParts);
        }
    }

    public record RollsignDefinition(float[] uv, float[][][] pos, boolean doAnimation, boolean disableLighting) {
    }

    public record LightDefinition(byte type, int color, Vec3 position, float radius, boolean reverse) {
    }

    private final String id;
    private final String displayName;
    private final String packName;
    private final String modelFile;
    private final String buttonTexture;
    /** アイテムの絵。空なら既定 */
    private String customIconTexture = "";
    private final Vec3 modelOffset;
    private final float modelScale;
    private final List<BogieDefinition> bogies;
    private final List<Vec3> playerPositions;
    private final String scriptPath;
    private final String soundScriptPath;
    private final String vehicleType;
    private final float trainDistance;
    private final List<DoorAnimationDefinition> leftDoors;
    private final List<DoorAnimationDefinition> rightDoors;
    private final List<Float> notchMaxSpeeds;
    private final float acceleration;
    private final boolean smoothing;
    private final List<String> rollsignNames;
    private final List<String> customButtonNames;
    private final List<List<String>> customButtonOptions;
    private final String rollsignTexture;
    private final List<RollsignDefinition> rollsigns;
    private final List<LightDefinition> headLights;
    private final List<LightDefinition> tailLights;
    private final List<LightDefinition> interiorLights;
    private final boolean doCulling;
    private final boolean notDisplayCab;
    private final boolean singleTrain;

    public VehicleDefinition(
        String id,
        String displayName,
        String packName,
        String modelFile,
        String buttonTexture,
        Vec3 modelOffset,
        float modelScale,
        List<BogieDefinition> bogies,
        List<Vec3> playerPositions,
        String scriptPath,
        String soundScriptPath,
        String vehicleType,
        float trainDistance,
        List<DoorAnimationDefinition> leftDoors,
        List<DoorAnimationDefinition> rightDoors,
        List<Float> notchMaxSpeeds,
        float acceleration,
        boolean smoothing,
        List<String> rollsignNames,
        List<String> customButtonNames,
        List<List<String>> customButtonOptions,
        String rollsignTexture,
        List<RollsignDefinition> rollsigns,
        List<LightDefinition> headLights,
        List<LightDefinition> tailLights,
        List<LightDefinition> interiorLights,
        boolean doCulling,
        boolean notDisplayCab,
        boolean singleTrain
    ) {
        this.id = id;
        this.displayName = displayName;
        this.packName = packName;
        this.modelFile = modelFile;
        this.buttonTexture = buttonTexture == null ? "" : buttonTexture;
        this.modelOffset = modelOffset == null ? Vec3.ZERO : modelOffset;
        this.modelScale = modelScale <= 0 ? 1.0F : modelScale;
        this.bogies = bogies == null ? List.of() : List.copyOf(bogies);
        this.playerPositions = playerPositions == null ? List.of() : List.copyOf(playerPositions);
        this.scriptPath = scriptPath == null ? "" : scriptPath;
        this.soundScriptPath = soundScriptPath == null ? "" : soundScriptPath;
        this.vehicleType = vehicleType == null ? "Train" : vehicleType;
        this.trainDistance = trainDistance > 0 ? trainDistance : 4.5F;
        this.leftDoors = leftDoors == null ? List.of() : List.copyOf(leftDoors);
        this.rightDoors = rightDoors == null ? List.of() : List.copyOf(rightDoors);
        this.notchMaxSpeeds = notchMaxSpeeds == null ? List.of() : List.copyOf(notchMaxSpeeds);
        this.acceleration = acceleration > 0 ? acceleration : 0.00243F;
        this.smoothing = smoothing;
        this.rollsignNames = rollsignNames == null ? List.of() : List.copyOf(rollsignNames);
        this.customButtonNames = customButtonNames == null ? List.of() : List.copyOf(customButtonNames);
        this.customButtonOptions = customButtonOptions == null ? List.of() : toImmutableNestedList(customButtonOptions);
        this.rollsignTexture = rollsignTexture == null ? "" : rollsignTexture;
        this.rollsigns = rollsigns == null ? List.of() : List.copyOf(rollsigns);
        this.headLights = headLights == null ? List.of() : List.copyOf(headLights);
        this.tailLights = tailLights == null ? List.of() : List.copyOf(tailLights);
        this.interiorLights = interiorLights == null ? List.of() : List.copyOf(interiorLights);
        this.doCulling = doCulling;
        this.notDisplayCab = notDisplayCab;
        this.singleTrain = singleTrain;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getPackName() { return packName; }
    public String getModelFile() { return modelFile; }
    public String getButtonTexture() { return buttonTexture; }

    public String getCustomIconTexture() { return customIconTexture; }

    public void setCustomIconTexture(String customIconTexture) {
        this.customIconTexture = customIconTexture == null ? "" : customIconTexture.trim();
    }
    /** 選択画面の検索語 */
    private String tags = "";

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags == null ? "" : tags;
    }

    public Vec3 getModelOffset() { return modelOffset; }
    public float getModelScale() { return modelScale; }
    public List<BogieDefinition> getBogies() { return bogies; }
    public List<Vec3> getBogiePositions() { 
        List<Vec3> positions = new ArrayList<>();
        for (BogieDefinition bogie : bogies) {
            positions.add(bogie.position);
        }
        return positions;
    }
    public List<Vec3> getPlayerPositions() { return playerPositions; }
    public boolean hasScript() {
        return scriptPath != null && !scriptPath.isBlank();
    }

    public String getScriptPath() {
        return scriptPath;
    }

    public String getSoundScriptPath() {
        return soundScriptPath;
    }

    /** 運転台 GUI のスクリプト */
    private String guiScriptPath = "";
    private String guiTexture = "";

    public boolean hasGuiScript() {
        return guiScriptPath != null && !guiScriptPath.isBlank();
    }

    public void setGuiScriptPath(String path) {
        this.guiScriptPath = path == null ? "" : path;
    }

    /** 空なら既定の cab */
    public String getGuiTexture() {
        return guiTexture;
    }

    public void setGuiTexture(String texture) {
        this.guiTexture = texture == null ? "" : texture;
    }

    /** {x, y, z, 座席の種類} */
    private java.util.List<float[]> slotPositions = java.util.List.of();

    public java.util.List<float[]> getSlotPositions() {
        return slotPositions;
    }

    public void setSlotPositions(java.util.List<float[]> slots) {
        this.slotPositions = slots == null ? java.util.List.of() : java.util.List.copyOf(slots);
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public boolean isCarType() {
        return "car".equalsIgnoreCase(vehicleType);
    }

    public float getTrainDistance() {
        return trainDistance;
    }

    public List<DoorAnimationDefinition> getLeftDoors() {
        return leftDoors;
    }

    public List<DoorAnimationDefinition> getRightDoors() {
        return rightDoors;
    }

    /** ノッチごとの加速度 */
    private List<Float> notchAccelerations = List.of();
    private List<Float> decelerations = List.of();
    private boolean useVariableAcceleration;
    private boolean useVariableDeceleration;

    public List<Float> getNotchAccelerations() {
        return notchAccelerations;
    }

    public List<Float> getDecelerations() {
        return decelerations;
    }

    public boolean isUseVariableAcceleration() {
        return useVariableAcceleration;
    }

    public boolean isUseVariableDeceleration() {
        return useVariableDeceleration;
    }

    public void setSpeedProfile(List<Float> notchAccelerations, List<Float> decelerations,
                                boolean useVariableAcceleration, boolean useVariableDeceleration) {
        this.notchAccelerations = notchAccelerations == null ? List.of() : List.copyOf(notchAccelerations);
        this.decelerations = decelerations == null ? List.of() : List.copyOf(decelerations);
        this.useVariableAcceleration = useVariableAcceleration;
        this.useVariableDeceleration = useVariableDeceleration;
    }

    public List<Float> getNotchMaxSpeeds() {
        return notchMaxSpeeds;
    }

    public float getAcceleration() {
        return acceleration;
    }

    public boolean isSmoothing() {
        return smoothing;
    }

    public List<String> getRollsignNames() {
        return rollsignNames;
    }

    public List<String> getCustomButtonNames() {
        return customButtonNames;
    }

    public List<List<String>> getCustomButtonOptions() {
        return customButtonOptions;
    }

    public String getRollsignTexture() {
        return rollsignTexture;
    }

    public List<RollsignDefinition> getRollsigns() {
        return rollsigns;
    }

    public List<LightDefinition> getHeadLights() {
        return headLights;
    }

    public List<LightDefinition> getTailLights() {
        return tailLights;
    }

    public List<LightDefinition> getInteriorLights() {
        return interiorLights;
    }

    public boolean isDoCulling() {
        return doCulling;
    }

    public boolean isNotDisplayCab() {
        return notDisplayCab;
    }

    public boolean isSingleTrain() {
        return singleTrain;
    }

    private static List<List<String>> toImmutableNestedList(List<List<String>> options) {
        if (options.isEmpty()) {
            return List.of();
        }
        List<List<String>> copy = new ArrayList<>(options.size());
        for (List<String> option : options) {
            copy.add(option == null ? List.of() : List.copyOf(option));
        }
        return List.copyOf(copy);
    }
}
