package com.portofino.realtrainmodunofficial.installedobject;

import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

public class InstalledObjectDefinition {
    private final String id;
    private final String displayName;
    private final String packName;
    private final InstalledObjectCategory category;
    private final String modelFile;
    private final String scriptPath;
    private final String buttonTexture;
    /** KaizPatchX customIconTexture (ModelConfig) */
    private String customIconTexture = "";
    private final Map<String, String> textureOverrides;
    private final Vec3 modelOffset;
    private final float modelScale;
    private final boolean smoothing;
    private final float width;
    private final float height;
    private final float depth;
    private final String signTexture;
    private final String runningSound;
    private final List<LightParts> signalLights;
    private final List<String> renderObjects;
    private final Vec3 scriptBodyPos;
    private final int signFrame;
    private final int backTexture;
    private Vec3 wireAttachPos = Vec3.ZERO;
    // WireConfig parameters.
    private float sectionLength = 0.5F;
    private float deflectionCoefficient = 0.0F;
    /** WireConfig.lengthCoefficient 0 = length due to */
    private float lengthCoefficient = 0.0F;
    // SignboardConfig parameters.
    private int animationCycle = 1;
    private int color = 0;
    private int lightValue = 0;
    // Server script path.
    private String serverScriptPath = "";

    /** ModelConfig.customForm: right DataMap */
    public record FormField(String key, String label, String text, int row, int column, int columnSpan, int rowSpan) {
        public boolean isText() {
            return this.text != null && !this.text.isEmpty();
        }
    }

    public record CustomForm(String title, int columns, java.util.List<FormField> fields) {
    }

    private CustomForm customForm;

    public CustomForm getCustomForm() {
        return this.customForm;
    }

    public void setCustomForm(CustomForm form) {
        this.customForm = form;
    }

    /** ModelConfig.defaultValues: DataMap value */
    public record DefaultValue(String type, String elementType, String key, String value,
                               java.util.List<String> values, int minItems, int maxItems,
                               java.util.List<String> suggestions, double[] minmax, java.util.List<String> pattern) {
    }

    private final java.util.List<DefaultValue> defaultValues = new java.util.ArrayList<>();

    public java.util.List<DefaultValue> getDefaultValues() {
        return this.defaultValues;
    }

    private jp.ngt.rtm.modelpack.state.DataFormatter dataFormatter;

    /** 本家 ModelSetBase.dataFormatter: defaultValues の初期値と制限 */
    public jp.ngt.rtm.modelpack.state.DataFormatter getDataFormatter() {
        if (this.dataFormatter == null) {
            this.dataFormatter = new jp.ngt.rtm.modelpack.state.DataFormatter(this.defaultValues.stream().map(value -> {
                var init = new jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue();
                init.type = value.type();
                init.elementType = value.elementType();
                init.key = value.key();
                init.value = value.value();
                init.values = value.values().isEmpty() && value.value() != null ? null : value.values().toArray(String[]::new);
                init.minItems = value.minItems();
                init.maxItems = value.maxItems();
                init.suggestions = value.suggestions().isEmpty() ? null : value.suggestions().toArray(String[]::new);
                init.minmax = value.minmax().length == 0 ? null : value.minmax();
                init.pattern = value.pattern().isEmpty() ? null : value.pattern().toArray(String[]::new);
                return init;
            }).toArray(jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue[]::new));
        }
        return this.dataFormatter;
    }
    // Model culling; false disables culling.
    private boolean doCulling = false;
    // Rotate by metadata.
    private boolean rotateByMetadata = false;
    /** MachineConfig.followRailAngle: rail model */
    private boolean followRailAngle = false;
    /** FlagConfig (textures/flag/Flag_*.json) */
    public record FlagParams(String texture, float width, float height,
                             int resolutionU, int resolutionV, float poleLength) {}

    /** SignalConfig.maxSignalLevel signal up */
    private int maxSignalLevel = -1;

    /** 本家 ModelSetSignal.LightParts */
    public record LightParts(int signalLevel, int interval, List<String> parts) {
    }

    public int getMaxSignalLevel() {
        if (this.maxSignalLevel >= 0) {
            return this.maxSignalLevel;
        }
        // 本家 ModelSetSignal: lights が無ければ 6
        int max = this.signalLights.isEmpty() ? 6 : 0;
        for (LightParts light : this.signalLights) {
            max = Math.max(max, light.signalLevel());
        }
        this.maxSignalLevel = max;
        return max;
    }

    public void setMaxSignalLevel(int maxSignalLevel) {
        this.maxSignalLevel = maxSignalLevel;
    }

    private FlagParams flagParams;

    public FlagParams getFlagParams() {
        return this.flagParams;
    }

    public void setFlagParams(FlagParams flagParams) {
        this.flagParams = flagParams;
    }

    /** OrnamentConfig.conveyorSpeed */
    private float conveyorSpeed = 0.0F;

    public float getConveyorSpeed() {
        return this.conveyorSpeed;
    }

    public void setConveyorSpeed(float conveyorSpeed) {
        this.conveyorSpeed = conveyorSpeed;
    }

    public boolean isRotateByMetadata() {
        return rotateByMetadata;
    }

    public void setRotateByMetadata(boolean rotateByMetadata) {
        this.rotateByMetadata = rotateByMetadata;
    }

    public boolean isFollowRailAngle() {
        return this.followRailAngle;
    }

    public void setFollowRailAngle(boolean followRailAngle) {
        this.followRailAngle = followRailAngle;
    }

    public String getServerScriptPath() {
        return serverScriptPath;
    }

    public void setServerScriptPath(String serverScriptPath) {
        this.serverScriptPath = serverScriptPath == null ? "" : serverScriptPath;
    }

    /** ModelConfig.doCulling false = rendering */
    public boolean isDoCulling() {
        return doCulling;
    }

    public void setDoCulling(boolean doCulling) {
        this.doCulling = doCulling;
    }

    public boolean hasServerScript() {
        return !this.serverScriptPath.isBlank();
    }

    public int getAnimationCycle() {
        return animationCycle;
    }

    public int getColor() {
        return color;
    }

    public int getLightValue() {
        return lightValue;
    }

    /** SignboardConfig.init value */
    public void setSignboardParams(int animationCycle, int color, int lightValue) {
        this.animationCycle = animationCycle <= 0 ? 1 : animationCycle;
        this.color = color < 0 ? 0x101010 : color;
        this.lightValue = lightValue;
    }

    public float getSectionLength() {
        return sectionLength;
    }

    public float getDeflectionCoefficient() {
        return deflectionCoefficient;
    }

    /** WireConfig.lengthCoefficient */
    public float getLengthCoefficient() {
        return lengthCoefficient;
    }

    public void setWireParams(float sectionLength, float deflectionCoefficient) {
        setWireParams(sectionLength, deflectionCoefficient, this.lengthCoefficient);
    }

    public void setWireParams(float sectionLength, float deflectionCoefficient, float lengthCoefficient) {
        if (sectionLength > 0.0F) {
            this.sectionLength = sectionLength;
        }
        this.deflectionCoefficient = Math.max(0.0F, deflectionCoefficient);
        this.lengthCoefficient = Math.max(0.0F, lengthCoefficient);
    }

    private float wireYOffset;
    private int brightnessOff;
    private int brightnessOn;

    /** WireConfig.yOffset: 架線の高さの補正 */
    public float getWireYOffset() {
        return this.wireYOffset;
    }

    public void setWireYOffset(float yOffset) {
        this.wireYOffset = yOffset;
    }

    /** MachineConfig.brightness: {赤石入力なし, あり} */
    public int getBrightness(boolean powered) {
        return powered ? this.brightnessOn : this.brightnessOff;
    }

    public void setBrightness(int off, int on) {
        this.brightnessOff = Math.clamp(off, 0, 15);
        this.brightnessOn = Math.clamp(on, 0, 15);
    }

    public Vec3 getWireAttachPos() {
        return wireAttachPos;
    }

    public void setWireAttachPos(Vec3 wireAttachPos) {
        this.wireAttachPos = wireAttachPos == null ? Vec3.ZERO : wireAttachPos;
    }

    // ---- signal for (original SignalConfig.modelPartsFixture / rot…
    private List<String> fixtureObjects = List.of();
    private Vec3 fixturePos = Vec3.ZERO;
    private boolean rotateBody = false;

    public List<String> getFixtureObjects() {
        return fixtureObjects;
    }

    public Vec3 getFixturePos() {
        return fixturePos;
    }

    public boolean isRotateBody() {
        return rotateBody;
    }

    public void setSignalParts(List<String> fixtureObjects, Vec3 fixturePos, boolean rotateBody) {
        this.fixtureObjects = fixtureObjects == null ? List.of() : List.copyOf(fixtureObjects);
        this.fixturePos = fixturePos == null ? Vec3.ZERO : fixturePos;
        this.rotateBody = rotateBody;
    }

    // Legacy behavior.
    private String subType = "";

    public String getSubType() {
        return subType;
    }

    /** #customIconTexture */
    public String getCustomIconTexture() {
        return customIconTexture;
    }

    public void setCustomIconTexture(String customIconTexture) {
        this.customIconTexture = customIconTexture == null ? "" : customIconTexture.trim();
    }

    public void setSubType(String subType) {
        this.subType = subType == null ? "" : subType;
    }

    public String getBareName() {
        int idx = id.lastIndexOf(':');
        return idx >= 0 ? id.substring(idx + 1) : id;
    }

    public InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                     String modelFile, String scriptPath, Map<String, String> textureOverrides,
                                     Vec3 modelOffset, float modelScale, boolean smoothing,
                                     float width, float height, float depth, String signTexture) {
        this(id, displayName, packName, category, modelFile, scriptPath, "", textureOverrides, modelOffset, modelScale,
            smoothing, width, height, depth, signTexture, "", List.of(), Vec3.ZERO, 1, 1);
    }

    public InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                     String modelFile, String scriptPath, String buttonTexture, Map<String, String> textureOverrides,
                                     Vec3 modelOffset, float modelScale, boolean smoothing,
                                     float width, float height, float depth, String signTexture,
                                     String runningSound, List<LightParts> signalLights,
                                     Vec3 scriptBodyPos) {
        this(id, displayName, packName, category, modelFile, scriptPath, buttonTexture, textureOverrides, modelOffset,
            modelScale, smoothing, width, height, depth, signTexture, runningSound,
            signalLights, List.of(), scriptBodyPos, 1, 1);
    }

    public InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                     String modelFile, String scriptPath, String buttonTexture, Map<String, String> textureOverrides,
                                     Vec3 modelOffset, float modelScale, boolean smoothing,
                                     float width, float height, float depth, String signTexture,
                                     String runningSound, List<LightParts> signalLights,
                                     Vec3 scriptBodyPos, int signFrame, int backTexture) {
        this(id, displayName, packName, category, modelFile, scriptPath, buttonTexture, textureOverrides, modelOffset,
            modelScale, smoothing, width, height, depth, signTexture, runningSound,
            signalLights, List.of(), scriptBodyPos, signFrame, backTexture);
    }

    public InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                     String modelFile, String scriptPath, String buttonTexture, Map<String, String> textureOverrides,
                                     Vec3 modelOffset, float modelScale, boolean smoothing,
                                     float width, float height, float depth, String signTexture,
                                     String runningSound, List<LightParts> signalLights,
                                     List<String> renderObjects, Vec3 scriptBodyPos, int signFrame, int backTexture) {
        this.id = id;
        this.displayName = displayName;
        this.packName = packName;
        this.category = category;
        this.modelFile = modelFile;
        this.scriptPath = scriptPath;
        this.buttonTexture = buttonTexture == null ? "" : buttonTexture;
        this.textureOverrides = textureOverrides == null ? Map.of() : Map.copyOf(textureOverrides);
        this.modelOffset = modelOffset == null ? Vec3.ZERO : modelOffset;
        this.modelScale = modelScale <= 0.0F ? 1.0F : modelScale;
        this.smoothing = smoothing;
        this.width = width <= 0.0F ? 1.0F : width;
        this.height = height <= 0.0F ? 1.0F : height;
        this.depth = depth <= 0.0F ? 0.125F : depth;
        this.signTexture = signTexture == null ? "" : signTexture;
        this.runningSound = runningSound == null ? "" : runningSound;
        this.signalLights = signalLights == null ? List.of() : List.copyOf(signalLights);
        this.renderObjects = renderObjects == null ? List.of() : List.copyOf(renderObjects);
        this.scriptBodyPos = scriptBodyPos == null ? Vec3.ZERO : scriptBodyPos;
        this.signFrame = Math.max(1, signFrame);
        this.backTexture = backTexture;
    }

    /** 本家 ResourceConfig.tags: 選択画面の検索語 */
    private String tags = "";

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags == null ? "" : tags;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPackName() {
        return packName;
    }

    public InstalledObjectCategory getCategory() {
        return category;
    }

    public String getModelFile() {
        return modelFile;
    }

    public String getScriptPath() {
        return scriptPath;
    }

    public String getButtonTexture() {
        return buttonTexture;
    }

    public Map<String, String> getTextureOverrides() {
        return textureOverrides;
    }

    public Vec3 getModelOffset() {
        return modelOffset;
    }

    public float getModelScale() {
        return modelScale;
    }

    public boolean isSmoothing() {
        return smoothing;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getDepth() {
        return depth;
    }

    public String getSignTexture() {
        return signTexture;
    }

    /** sound_OnActivate (Loader が JSON 読込後に設定) */
    private String activateSound = "";

    public String getActivateSound() {
        return activateSound;
    }

    public void setActivateSound(String sound) {
        this.activateSound = sound == null ? "" : sound;
    }

    public String getRunningSound() {
        return runningSound;
    }

    public List<LightParts> getSignalLights() {
        return signalLights;
    }

    public List<String> getRenderObjects() {
        return renderObjects;
    }

    public int getSignFrame() {
        return signFrame;
    }

    public int getBackTexture() {
        return backTexture;
    }

    public Vec3 getScriptBodyPos() {
        return scriptBodyPos;
    }
}
