package com.portofino.realtrainmodunofficial.installedobject;

import jp.ngt.rtm.modelpack.texture.FlagProperty;
import jp.ngt.rtm.modelpack.texture.RRSProperty;
import jp.ngt.rtm.modelpack.texture.SignBoardProperty;
import jp.ngt.rtm.modelpack.texture.TextureProperty;
import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.rtm.modelpack.cfg.ConnectorConfig;
import jp.ngt.rtm.modelpack.cfg.DataFormConfig;
import jp.ngt.rtm.modelpack.cfg.IConfigWithType;
import jp.ngt.rtm.modelpack.cfg.MachineConfig;
import jp.ngt.rtm.modelpack.cfg.MechanismConfig;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.cfg.OrnamentConfig;
import jp.ngt.rtm.modelpack.cfg.ResourceConfig.DMInitValue;
import jp.ngt.rtm.modelpack.cfg.SignalConfig;
import jp.ngt.rtm.modelpack.cfg.WireConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetConnector;
import jp.ngt.rtm.modelpack.modelset.ModelSetMachine;
import jp.ngt.rtm.modelpack.modelset.ModelSetMechanism;
import jp.ngt.rtm.modelpack.modelset.ModelSetOrnament;
import jp.ngt.rtm.modelpack.modelset.ModelSetSignal;
import jp.ngt.rtm.modelpack.modelset.ModelSetWire;
import jp.ngt.rtm.modelpack.state.DataFormatter;
import jp.ngt.rtm.modelpack.state.DataTypeHandlers;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 設置物の定義 */
public class InstalledObjectDefinition {
    public record FormField(String key, String label, String text, int row, int column, int columnSpan, int rowSpan) {
        public boolean isText() { return this.text != null && !this.text.isEmpty(); }
    }

    public record CustomForm(String title, int columns, List<FormField> fields) {}

    public record DefaultValue(String type, String elementType, String key, String value, List<String> values,
                               int minItems, int maxItems, List<String> suggestions, double[] minmax, List<String> pattern) {}

    public record FlagParams(String texture, float width, float height, int resolutionU, int resolutionV, float poleLength) {}

    private final String id, displayName, packName, buttonTexture, signTexture;
    private final InstalledObjectCategory category;
    /** 本家の JSON。看板・旗・標識は null */
    private final ModelConfig config;
    private final ModelSpec model;
    private final float width, height, depth;
    private final int signFrame, backTexture;
    private final List<DefaultValue> defaultValues = new ArrayList<>();
    private final CustomForm customForm;
    private ModelSetBase<?> modelSet;
    private FlagParams flagParams;
    private TextureProperty textureProperty;
    private int animationCycle = 1, color, lightValue;

    /** モデルのある物 */
    public InstalledObjectDefinition(String id, String packName, InstalledObjectCategory category, ModelConfig config) {
        this(id, config.getName(), packName, category, config, config.buttonTexture, 1.0F, 1.0F, 0.125F, "", 1, 1);
    }

    /** 画像だけの物 */
    public InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                     String texture, float width, float height, float depth, int signFrame, int backTexture) {
        this(id, displayName, packName, category, null, texture, width, height, depth, texture, signFrame, backTexture);
    }

    private InstalledObjectDefinition(String id, String displayName, String packName, InstalledObjectCategory category,
                                      ModelConfig config, String buttonTexture, float width, float height, float depth,
                                      String signTexture, int signFrame, int backTexture) {
        this.id = id;
        this.displayName = displayName;
        this.packName = packName;
        this.category = category;
        this.config = config;
        this.model = config == null ? ModelSpec.NONE : ModelSpec.of(packName, config.getModel(), config);
        this.buttonTexture = buttonTexture == null ? "" : buttonTexture;
        this.width = width <= 0.0F ? 1.0F : width;
        this.height = height <= 0.0F ? 1.0F : height;
        this.depth = depth <= 0.0F ? 0.125F : depth;
        this.signTexture = signTexture == null ? "" : signTexture;
        this.signFrame = Math.max(1, signFrame);
        this.backTexture = backTexture;
        if (config != null && config.defaultValues != null) {
            for (DMInitValue value : config.defaultValues) {
                if (value.key == null || value.key.isBlank()) continue;
                this.defaultValues.add(new DefaultValue(value.type, value.elementType, value.key, value.value, list(value.values),
                    value.minItems == null ? 0 : value.minItems,
                    value.maxItems == null ? DataTypeHandlers.DEFAULT_MAX_LIST_ITEMS : value.maxItems,
                    list(value.suggestions), value.minmax == null ? new double[0] : value.minmax, list(value.pattern)));
            }
        }
        DataFormConfig form = config instanceof MachineConfig machine ? machine.customForm
            : config instanceof SignalConfig signal ? signal.customForm : null;
        // 間違った定義の画面は開かない (本家)
        this.customForm = form == null || !form.isValid() ? null : new CustomForm(form.title, form.columns, form.getFieldList().stream()
            .map(field -> new FormField(field.resolvedKey(), field.label, field.resolvedText(), field.row, field.column,
                field.columnSpan, field.rowSpan)).toList());
    }

    private static List<String> list(String[] values) { return values == null ? List.of() : Arrays.asList(values); }

    public ModelConfig getConfig() { return this.config; }
    public ModelSpec getModel() { return this.model; }

    /** 本家の ModelSet。サーバースクリプトもここ */
    public synchronized ModelSetBase<?> getModelSet() {
        if (this.modelSet == null) {
            this.modelSet = switch (this.config) {
                case MachineConfig machine -> new ModelSetMachine(machine);
                case SignalConfig signal -> new ModelSetSignal(signal);
                case OrnamentConfig ornament -> new ModelSetOrnament(ornament);
                case ConnectorConfig connector -> new ModelSetConnector(connector);
                case WireConfig wire -> new ModelSetWire(wire);
                case MechanismConfig mechanism -> new ModelSetMechanism(mechanism);
                case null, default -> new ModelSetMachine();
            };
            this.modelSet.from(this);
        }
        return this.modelSet;
    }

    public DataFormatter getDataFormatter() { return this.getModelSet().dataFormatter; }
    public CustomForm getCustomForm() { return this.customForm; }
    public List<DefaultValue> getDefaultValues() { return this.defaultValues; }

    public String getId() { return this.id; }
    public String getDisplayName() { return this.displayName; }
    public String getPackName() { return this.packName; }
    public InstalledObjectCategory getCategory() { return this.category; }
    public String getButtonTexture() { return this.buttonTexture; }
    public String getBareName() { return this.id.substring(this.id.lastIndexOf(':') + 1); }
    public String getTags() { return this.config == null || this.config.tags == null ? "" : this.config.tags; }
    public String getCustomIconTexture() {
        return this.config == null || this.config.customIconTexture == null ? "" : this.config.customIconTexture.trim();
    }
    public String getServerScriptPath() {
        return this.config == null || this.config.serverScriptPath == null ? "" : this.config.serverScriptPath;
    }
    public boolean hasServerScript() { return !this.getServerScriptPath().isBlank(); }
    /** machineType, ornamentType, connectorType */
    public String getSubType() {
        return this.config instanceof IConfigWithType typed && typed.getSubType() != null ? typed.getSubType() : "";
    }

    public boolean isRotateByMetadata() { return this.config instanceof MachineConfig machine && machine.rotateByMetadata; }
    public boolean isFollowRailAngle() { return this.config instanceof MachineConfig machine && machine.followRailAngle; }
    public String getActivateSound() { return this.config instanceof MachineConfig machine && machine.sound_OnActivate != null ? machine.sound_OnActivate : ""; }
    public String getRunningSound() { return this.config instanceof MachineConfig machine && machine.sound_Running != null ? machine.sound_Running : ""; }
    /** {入力なし, あり} */
    public int getBrightness(boolean powered) {
        return this.config instanceof MachineConfig machine ? Math.clamp(machine.brightness[powered ? 1 : 0], 0, 15) : 0;
    }
    public float getConveyorSpeed() { return this.config instanceof OrnamentConfig ornament ? ornament.conveyorSpeed : 0.0F; }
    public float getMinRandomScale() { return this.config instanceof OrnamentConfig ornament ? ornament.minRandomScale : 1.0F; }
    public int getMaxSignalLevel() { return this.getModelSet() instanceof ModelSetSignal signal ? signal.maxSignalLevel : 6; }
    /** 架線の高さの補正 */
    public float getWireYOffset() { return this.config instanceof WireConfig wire ? wire.yOffset : 0.0F; }
    public Vec3 getWireAttachPos() {
        return this.config instanceof ConnectorConfig connector
            ? new Vec3(connector.wirePos[0], connector.wirePos[1], connector.wirePos[2]) : Vec3.ZERO;
    }

    public float getWidth() { return this.width; }
    public float getHeight() { return this.height; }
    public float getDepth() { return this.depth; }
    public String getSignTexture() { return this.signTexture; }
    public int getSignFrame() { return this.signFrame; }
    public int getBackTexture() { return this.backTexture; }
    public int getAnimationCycle() { return this.animationCycle; }
    public int getColor() { return this.color; }
    public int getLightValue() { return this.lightValue; }

    public void setSignboardParams(int animationCycle, int color, int lightValue) {
        this.animationCycle = animationCycle <= 0 ? 1 : animationCycle;
        this.color = color < 0 ? 0x101010 : color;
        this.lightValue = lightValue;
    }

    /** 看板・旗・標識でなければ null */
    public synchronized TextureProperty getTextureProperty() {
        if (this.textureProperty == null) {
            this.textureProperty = switch (this.category) {
                case SIGNBOARD -> new SignBoardProperty(this.signTexture, this.width, this.height, this.depth, this.backTexture,
                    this.signFrame, this.animationCycle, this.color, this.lightValue);
                case RAILROAD_SIGN -> new RRSProperty(this.signTexture);
                case FLAG -> this.flagParams == null ? null : new FlagProperty(this.flagParams.texture(), this.flagParams.width(),
                    this.flagParams.height(), this.flagParams.resolutionU(), this.flagParams.resolutionV());
                default -> null;
            };
        }
        return this.textureProperty;
    }

    public FlagParams getFlagParams() { return this.flagParams; }
    public void setFlagParams(FlagParams flagParams) { this.flagParams = flagParams; }
}
