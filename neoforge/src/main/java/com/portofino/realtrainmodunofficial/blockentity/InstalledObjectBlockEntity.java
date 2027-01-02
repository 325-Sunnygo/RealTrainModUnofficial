package com.portofino.realtrainmodunofficial.blockentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.signal.SignalAspect;
import com.portofino.realtrainmodunofficial.signal.SignalNetworkSavedData;
import com.portofino.realtrainmodunofficial.signboard.SignboardText;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 設置物の値と動作 */
public class InstalledObjectBlockEntity extends BlockEntity
        implements jp.ngt.rtm.electric.TileEntityInsulator, jp.ngt.ngtlib.block.TileEntityPlaceable,
                   jp.ngt.rtm.modelpack.DataFormProvider, jp.ngt.rtm.electric.WiringNode, jp.ngt.ngtlib.block.TileEntityCustom,
                   LegacyInstalledTile {
    private static final int TICKET_GATE_OPEN_TICKS = 30;
    private String definitionId = "";
    private String wireModel = "";
    private String category = InstalledObjectCategory.LIGHT.name();
    @SuppressWarnings("unused")
    private int signalLevel;
    private transient String brokenFluorescentKey;
    private transient boolean brokenFluorescentVal;
    private float yaw;
    private float mountPitch;
    private float mountRoll;
    private int mountFace = -1;
    private float adjustRoll;
    private float adjustPitch;
    private float adjustYaw;
    private float adjustScale = 1.0F;
    private final java.util.List<jp.ngt.rtm.electric.Connection> connections =
        new java.util.ArrayList<>();

    private BlockPos wireStart;
    private BlockPos wireEnd;
    private boolean powered;
    public int barMoveCount;
    public int lightCount = -1;
    private int tickCountOnActive;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private BlockState signalOrigBlock;
    private CompoundTag signalOrigTileNbt;
    private float signalBodyYaw;
    private int signalChannel = -1;
    private int electricity;
    private BlockPos directTarget;
    private int prevOutputSignal = -1;
    private long lastTopologyRevision = -1L;
    /** 電線を張る相手を待っている */
    public boolean isActivated;
    /** 改札が開いている残り */
    private int gateCount;
    private boolean gateOpen;
    /** 鉄骨として置いた */
    private boolean framework;
    /** クライアントで動かした後は巻き戻さない */
    private boolean simulated;
    private Vec3 wireAttachPoint;
    private jp.ngt.ngtlib.math.Vec3 forcedWirePos;
    private net.minecraft.world.phys.AABB renderBox;
    /** 描画の記憶。描く側だけが書く */
    public final com.portofino.realtrainmodunofficial.client.render.Drawn drawn = new com.portofino.realtrainmodunofficial.client.render.Drawn();
    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
        new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getModelName, this::getModelSet);
    private InstalledObjectDefinition dataFormatterDefinition;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        InstalledObjectDefinition definition = this.getDefinition();
        if (definition != null && definition != this.dataFormatterDefinition) {
            this.dataFormatterDefinition = definition;
            definition.getDataFormatter().initDataMap(this.resourceState.getDataMap());
        }
        return this.resourceState;
    }

    public byte dirF;
    private int fluorescentFlickerTick;
    private int fluorescentLight = 15;

    private boolean pointActivated;
    private float pointMove = 24.0F;

    private final List<SignboardText> signTexts = new ArrayList<>();
    private String signTtSetting = DEFAULT_TT_SETTING;
    private byte signDirection;
    /** 看板の絵を送る */
    public int counter;
    /** 動いた回数 */
    public int tick;
    private int signFlicker;
    private int signLastLight = -1;

    private BlockPos detectorTarget;
    private boolean detectorPlaceOnDetect = true;
    private boolean detectorTrainOnRail;

    private static final String DEFAULT_TT_SETTING = "tt=tt_sample.csv,station=西京,track=-1";
    private static final RandomSource SIGN_RANDOM = RandomSource.create();

    public InstalledObjectBlockEntity(BlockPos pos, BlockState blockState) {
        this(RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get(), pos, blockState);
    }

    protected InstalledObjectBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.field_145851_c = pos.getX();
        this.field_145848_d = pos.getY();
        this.field_145849_e = pos.getZ();
    }

    @Override
    public void onPositionChanged() {
        this.field_145851_c = this.worldPosition.getX();
        this.field_145848_d = this.worldPosition.getY();
        this.field_145849_e = this.worldPosition.getZ();
        this.wireAttachPoint = null;
        this.forgetBounds();
        this.field_70121_D = null;
        this.scriptExecuter = null;
    }

    /** xCoord */
    public int field_145851_c;
    /** yCoord */
    public int field_145848_d;
    /** zCoord */
    public int field_145849_e;

    private jp.ngt.mccompat.WorldCompat worldCompat;

    /** getWorldObj */
    public jp.ngt.mccompat.WorldCompat func_145831_w() {
        if (this.level == null) {
            return null;
        }
        if (this.worldCompat == null || this.worldCompat.level != this.level) {
            this.worldCompat = new jp.ngt.mccompat.WorldCompat(this.level);
        }
        return this.worldCompat;
    }

    /** worldObj */
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    /** posX */
    public double field_70165_t;
    /** posY */
    public double field_70163_u;
    /** posZ */
    public double field_70161_v;
    /** rotationYaw */
    public float field_70177_z;
    /** boundingBox */
    public jp.ngt.mccompat.AxisAlignedBB field_70121_D;

    private jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter;

    public void refreshScriptFields() {
        this.field_70170_p = this.func_145831_w();
        this.field_70165_t = this.worldPosition.getX() + 0.5D;
        this.field_70163_u = getCategory() == InstalledObjectCategory.ATC
                ? this.worldPosition.getY() - 1.0D
                : this.worldPosition.getY();
        this.field_70161_v = this.worldPosition.getZ() + 0.5D;
        this.field_70177_z = this.yaw;
        if (this.field_70121_D == null) {
            this.field_70121_D = new jp.ngt.mccompat.AxisAlignedBB(
                    new net.minecraft.world.phys.AABB(this.worldPosition));
        }
    }

    public jp.ngt.rtm.modelpack.ScriptExecuter getScriptExecuter(net.minecraft.server.level.ServerLevel serverLevel) {
        if (this.scriptExecuter == null) {
            this.scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter(
                    serverLevel,
                    new net.minecraft.world.phys.Vec3(this.worldPosition.getX() + 0.5D,
                            this.worldPosition.getY(), this.worldPosition.getZ() + 0.5D),
                    "RTM Script Executer");
        }
        return this.scriptExecuter;
    }

    /** ブロック中心から */
    @Override
    public jp.ngt.ngtlib.math.Vec3 getWirePos() {
        if (!this.isWiring() || this.getDefinition() == null) {
            return null;
        }
        Vec3 p = this.getWireAttachPoint();
        return new jp.ngt.ngtlib.math.Vec3(p.x - this.worldPosition.getX() - 0.5D,
            p.y - this.worldPosition.getY() - 0.5D, p.z - this.worldPosition.getZ() - 0.5D);
    }

    /** 電線の付く位置を変える。updateWirePos で戻る */
    public void setWirePos(jp.ngt.ngtlib.math.Vec3 pos) {
        this.forcedWirePos = pos;
        this.wireAttachPoint = null;
        this.forgetBounds();
    }

    /** 付く位置を計算し直す。引数の設定は今のモデルと同じ物 */
    public void updateWirePos(Object... config) {
        this.setWirePos(null);
    }

    /** 電線の付く位置 */
    public Vec3 getWireAttachPoint() {
        if (this.forcedWirePos != null) {
            return Vec3.atCenterOf(this.worldPosition).add(this.forcedWirePos.getX(), this.forcedWirePos.getY(), this.forcedWirePos.getZ());
        }
        if (this.wireAttachPoint == null) {
            InstalledObjectDefinition def = this.getDefinition();
            if (def == null) {
                return Vec3.atCenterOf(this.worldPosition);
            }
            Vec3 pos = def.getWireAttachPos();
            jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(pos.x, pos.y, pos.z);
            double centerY = 0.5D;
            if (this.mountFace < 0 && this.mountPitch != 0.0F) {
                // 旧版で斜めに置いた物
                vec = vec.rotateAroundX(-this.mountPitch).rotateAroundY(180.0F - this.yaw);
                centerY = 0.0D;
            } else {
                vec = switch (this.mountFace) {
                    case 0 -> vec.rotateAroundZ(180.0F);
                    case 2 -> vec.rotateAroundX(-90.0F).rotateAroundY(180.0F);
                    case 3 -> vec.rotateAroundX(-90.0F);
                    case 4 -> vec.rotateAroundX(-90.0F).rotateAroundY(-90.0F);
                    case 5 -> vec.rotateAroundX(-90.0F).rotateAroundY(90.0F);
                    default -> vec;
                };
                vec = vec.rotateAroundX(this.adjustPitch).rotateAroundY(this.adjustYaw).rotateAroundZ(this.adjustRoll);
            }
            this.wireAttachPoint = new Vec3(this.worldPosition.getX() + 0.5D + vec.getX() + this.offsetX,
                this.worldPosition.getY() + centerY + vec.getY() + this.offsetY,
                this.worldPosition.getZ() + 0.5D + vec.getZ() + this.offsetZ);
        }
        return this.wireAttachPoint;
    }

    @Override
    public void setChanged() {
        this.wireAttachPoint = null;
        this.forgetBounds();
        super.setChanged();
    }

    private void forgetBounds() {
        this.renderBox = null;
        this.drawn.reset();
    }

    /** 手に持った線の元か */
    public boolean isHeldByWire() {
        for (jp.ngt.rtm.electric.Connection c : this.connections) {
            if (c.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER) return true;
        }
        return false;
    }

    /** 接続か位置が変わった時だけ作り直す */
    public net.minecraft.world.phys.AABB getRenderBox() {
        if (this.renderBox == null) {
            if (this.wireStart != null && this.wireEnd != null) {
                this.renderBox = new net.minecraft.world.phys.AABB(Vec3.atCenterOf(this.wireStart),
                    Vec3.atCenterOf(this.wireEnd)).inflate(2.0D);
            } else {
                net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(this.worldPosition).inflate(4.0D);
                for (jp.ngt.rtm.electric.Connection c : this.connections) {
                    if (!c.isRoot || !c.type.isVisible) {
                        continue;
                    }
                    box = c.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER ? box.inflate(128.0D)
                        : box.minmax(new net.minecraft.world.phys.AABB(new BlockPos(c.x, c.y, c.z)).inflate(2.0D));
                }
                this.renderBox = box;
            }
        }
        return this.renderBox;
    }

    private static final java.util.Set<String> WARNED_MODEL_NAME =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    public void applyScriptModelName(String bareName) {
        InstalledObjectDefinition def = InstalledObjectRegistry.getByBareName(bareName, InstalledObjectCategory.INSULATOR);
        if (def == null && bareName != null) {
            String needle = bareName.substring(bareName.lastIndexOf(':') + 1);
            for (InstalledObjectDefinition d : InstalledObjectRegistry.getAll()) {
                if (d.getBareName().equalsIgnoreCase(needle)) {
                    def = d;
                    break;
                }
            }
        }
        if (def == null) {
            if (WARNED_MODEL_NAME.size() < 32 && WARNED_MODEL_NAME.add(String.valueOf(bareName))) {
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] スクリプトが指定したモデルが見つかりません: \"{}\" (碍子/設置物として解決できず)",
                    bareName);
            }
            return;
        }
        this.setDefinition(def.getId(), def.getCategory(), this.yaw);
        this.sync();
    }

    /** readFromNBT。本家の形式も読む */
    public void func_145839_a(Object nbt) {
        net.minecraft.nbt.CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag == null) {
            return;
        }
        this.loadLegacy(tag);
        this.registerWiring();
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    /** 本家の形式か今の形式を読む。tag に無い値は残る */
    public void loadLegacy(net.minecraft.nbt.CompoundTag tag) {
        this.loadPlain(LegacyTileNbt.toModern(tag, this.savePlain(), this.getCategory(), LegacyTileNbt.meta(this)));
    }

    /** writeToNBT。本家の形式 */
    public void func_145841_b(Object nbt) {
        net.minecraft.nbt.CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag != null) {
            tag.merge(this.saveLegacy());
        }
    }

    public net.minecraft.nbt.CompoundTag saveLegacy() {
        net.minecraft.nbt.CompoundTag tag = this.savePlain();
        tag.putString("id", String.valueOf(BlockEntityType.getKey(this.getType())));
        tag.putInt("x", this.worldPosition.getX());
        tag.putInt("y", this.worldPosition.getY());
        tag.putInt("z", this.worldPosition.getZ());
        return LegacyTileNbt.toLegacy(tag);
    }

    /** 今の形式。レジストリは使わない */
    public net.minecraft.nbt.CompoundTag savePlain() {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        this.saveAdditional(tag, net.minecraft.core.RegistryAccess.EMPTY);
        return tag;
    }

    public void loadPlain(net.minecraft.nbt.CompoundTag tag) {
        this.loadAdditional(tag, net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("DefinitionId", definitionId);
        tag.putFloat("RandomScale", this.getRandomScale());
        tag.putString("WireModelId", wireModel);
        if (this.signalOrigBlock != null) {
            tag.put("SignalOrigBlock", net.minecraft.nbt.NbtUtils.writeBlockState(this.signalOrigBlock));
        }
        if (this.signalOrigTileNbt != null) {
            tag.put("SignalOrigTile", this.signalOrigTileNbt.copy());
        }
        tag.putFloat("SignalBodyYaw", this.signalBodyYaw);
        if (!this.connections.isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (jp.ngt.rtm.electric.Connection c : this.connections) {
                CompoundTag e = new CompoundTag();
                e.putBoolean("Root", c.isRoot);
                e.putInt("X", c.x);
                e.putInt("Y", c.y);
                e.putInt("Z", c.z);
                e.putByte("Type", c.type.id);
                e.putString("Wire", c.wireName);
                list.add(e);
            }
            tag.put("Connections", list);
        }
        tag.putString("Category", category);
        tag.putFloat("Yaw", yaw);
        tag.putFloat("MountPitch", mountPitch);
        tag.putFloat("MountRoll", mountRoll);
        tag.putInt("MountFace", mountFace);
        if (directTarget != null) {
            tag.putInt("DirectX", directTarget.getX());
            tag.putInt("DirectY", directTarget.getY());
            tag.putInt("DirectZ", directTarget.getZ());
        }
        tag.putInt("Color", this.resourceState.color);
        tag.putFloat("AdjustRoll", adjustRoll);
        tag.putFloat("AdjustPitch", adjustPitch);
        tag.putFloat("AdjustYaw", adjustYaw);
        tag.putFloat("AdjustScale", adjustScale);
        if (wireStart != null) {
            tag.putInt("WireStartX", wireStart.getX());
            tag.putInt("WireStartY", wireStart.getY());
            tag.putInt("WireStartZ", wireStart.getZ());
        }
        if (wireEnd != null) {
            tag.putInt("WireEndX", wireEnd.getX());
            tag.putInt("WireEndY", wireEnd.getY());
            tag.putInt("WireEndZ", wireEnd.getZ());
        }
        tag.putBoolean("Powered", powered);
        if (gateOpen) {
            tag.putInt("GateCount", gateCount);
        }
        if (framework) {
            tag.putBoolean("Framework", true);
        }
        tag.putInt("Electricity", electricity);
        tag.putInt("BarMoveCount", barMoveCount);
        tag.putInt("LightCount", lightCount);
        tag.putInt("TickCountOnActive", tickCountOnActive);
        tag.putFloat("offsetX", (float) offsetX);
        tag.putFloat("offsetY", (float) offsetY);
        tag.putFloat("offsetZ", (float) offsetZ);
        tag.putInt("SignalChannel", signalChannel);
        tag.putByte("FluorescentDir", dirF);
        tag.putBoolean("PointActivated", pointActivated);
        tag.putFloat("PointMove", pointMove);
        tag.put("State", this.getResourceState().writeToNBT());
        if (!signTexts.isEmpty()) {
            ListTag list = new ListTag();
            for (SignboardText text : signTexts) {
                list.add(text.save());
            }
            tag.put("Texts", list);
        }
        tag.putString("TimeTableSetting", signTtSetting);
        tag.putByte("SignDir", signDirection);
        if (detectorTarget != null) {
            tag.putInt("DetectorTargetX", detectorTarget.getX());
            tag.putInt("DetectorTargetY", detectorTarget.getY());
            tag.putInt("DetectorTargetZ", detectorTarget.getZ());
        }
        tag.putBoolean("DetectorPlaceOnDetect", detectorPlaceOnDetect);
        tag.putBoolean("DetectorTrainOnRail", detectorTrainOnRail);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        definitionId = tag.getString("DefinitionId");
        this.randomScale = tag.getFloat("RandomScale");
        wireModel = tag.getString("WireModelId");
        if (tag.contains("SignalOrigBlock")) {
            this.signalOrigBlock = net.minecraft.nbt.NbtUtils.readBlockState(
                registries.lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag.getCompound("SignalOrigBlock"));
        }
        if (tag.contains("SignalOrigTile")) {
            this.signalOrigTileNbt = tag.getCompound("SignalOrigTile").copy();
        }
        this.signalBodyYaw = tag.getFloat("SignalBodyYaw");
        this.connections.clear();
        net.minecraft.nbt.ListTag connList =
            tag.getList("Connections", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < connList.size(); i++) {
            CompoundTag e = connList.getCompound(i);
            this.connections.add(new jp.ngt.rtm.electric.Connection(
                e.getBoolean("Root"), e.getInt("X"), e.getInt("Y"), e.getInt("Z"),
                jp.ngt.rtm.electric.Connection.ConnectionType.byId(e.getByte("Type")),
                e.getString("Wire")));
        }
        category = tag.contains("Category") ? tag.getString("Category") : InstalledObjectCategory.LIGHT.name();
        yaw = tag.getFloat("Yaw");
        mountPitch = tag.getFloat("MountPitch");
        mountRoll = tag.getFloat("MountRoll");
        mountFace = tag.contains("MountFace") ? tag.getInt("MountFace") : -1;
        this.resourceState.color = tag.contains("Color") ? tag.getInt("Color") : 0xFFFFFF;
        adjustRoll = tag.getFloat("AdjustRoll");
        adjustPitch = tag.getFloat("AdjustPitch");
        adjustYaw = tag.getFloat("AdjustYaw");
        if (this.isSignal() && adjustYaw != 0.0F) {
            // 旧版は面の向きを 2 回足していた。その見た目を引き継ぐ
            this.signalBodyYaw = (adjustYaw + this.yaw * 2.0F) % 360.0F;
            adjustYaw = 0.0F;
        }
        adjustScale = tag.contains("AdjustScale") ? tag.getFloat("AdjustScale") : 1.0F;
        wireStart = tag.contains("WireStartX") ? new BlockPos(tag.getInt("WireStartX"), tag.getInt("WireStartY"), tag.getInt("WireStartZ")) : null;
        wireEnd = tag.contains("WireEndX") ? new BlockPos(tag.getInt("WireEndX"), tag.getInt("WireEndY"), tag.getInt("WireEndZ")) : null;
        powered = tag.getBoolean("Powered");
        isGettingPower = powered;
        gateOpen = tag.contains("GateCount");
        gateCount = tag.getInt("GateCount");
        framework = tag.getBoolean("Framework");
        isActivated = tag.getBoolean("isActivated");
        electricity = tag.getInt("Electricity");
        if (!simulated) {
            barMoveCount = tag.getInt("BarMoveCount");
            lightCount = tag.contains("LightCount") ? tag.getInt("LightCount") : -1;
            tickCountOnActive = tag.getInt("TickCountOnActive");
        }
        offsetX = tag.contains("offsetX") ? tag.getFloat("offsetX") : tag.getDouble("OffsetX");
        offsetY = tag.contains("offsetY") ? tag.getFloat("offsetY") : tag.getDouble("OffsetY");
        offsetZ = tag.contains("offsetZ") ? tag.getFloat("offsetZ") : tag.getDouble("OffsetZ");
        signalChannel = tag.contains("SignalChannel") ? tag.getInt("SignalChannel") : -1;
        if (getCategory() == InstalledObjectCategory.SIGNAL && !tag.contains("Electricity")) {
            electricity = SignalAspect.byId(tag.getInt("SignalAspect")).getLegacyValue();
        }
        dirF = tag.getByte("FluorescentDir");
        pointActivated = tag.getBoolean("PointActivated");
        pointMove = tag.contains("PointMove") ? tag.getFloat("PointMove") : 24.0F;
        if (tag.contains("ScriptData")) {
            // 旧版の保存形式
            CompoundTag old = tag.getCompound("ScriptData");
            for (String key : old.getAllKeys()) {
                this.resourceState.getDataMap().putUntyped(key.startsWith("SpeakerSound") ? key.substring(12) : key, old.getString(key));
            }
        }
        this.getResourceState().readFromNBT(tag.getCompound("State"));
        signTexts.clear();
        if (tag.contains("Texts")) {
            ListTag list = tag.getList("Texts", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                signTexts.add(SignboardText.load(list.getCompound(i)));
            }
        }
        signTtSetting = tag.contains("TimeTableSetting") ? tag.getString("TimeTableSetting") : DEFAULT_TT_SETTING;
        signDirection = tag.getByte("SignDir");
        detectorTarget = tag.contains("DetectorTargetX")
                ? new BlockPos(tag.getInt("DetectorTargetX"), tag.getInt("DetectorTargetY"), tag.getInt("DetectorTargetZ"))
                : null;
        detectorPlaceOnDetect = !tag.contains("DetectorPlaceOnDetect") || tag.getBoolean("DetectorPlaceOnDetect");
        detectorTrainOnRail = tag.getBoolean("DetectorTrainOnRail");
        directTarget = tag.contains("DirectX")
                ? new BlockPos(tag.getInt("DirectX"), tag.getInt("DirectY"), tag.getInt("DirectZ"))
                : null;
        this.wireAttachPoint = null;
        this.forcedWirePos = null;
        this.forgetBounds();
        if (this.level != null && this.level.isClientSide) {
            jp.ngt.rtm.electric.WireManager.INSTANCE.refresh(this);
        }
    }

    /** 碍子・コネクタ */
    public boolean isWiring() {
        InstalledObjectCategory cat = getCategory();
        return cat == InstalledObjectCategory.INSULATOR || cat == InstalledObjectCategory.CONNECTOR_INPUT
            || cat == InstalledObjectCategory.CONNECTOR_OUTPUT;
    }

    @Override
    public Level wiringLevel() {
        return this.level;
    }

    @Override
    public BlockPos wiringPos() {
        return this.worldPosition;
    }

    @Override
    public boolean isEntityNode() {
        return false;
    }

    @Override
    public boolean isWiringActivated() {
        return this.isActivated;
    }

    @Override
    public void setWiringActivated(boolean activated) {
        this.isActivated = activated;
    }

    @Override
    public void wiringChanged() {
        this.registerWiring();
        this.changed(true);
    }

    @Override
    public void applyToDirectConnection(jp.ngt.rtm.electric.Connection connection, int signal) {
        if (getCategory() == InstalledObjectCategory.CONNECTOR_INPUT) {
            this.sendToDevice(new BlockPos(connection.x, connection.y, connection.z), signal);
        }
    }

    /** 旧版は直付けの相手を座標で持つ */
    @Override
    public void onReceiveSignal(int signal) {
        if (getCategory() == InstalledObjectCategory.CONNECTOR_INPUT && this.directConnection() == null) {
            BlockPos target = this.getDirectTarget();
            if (target != null) {
                this.sendToDevice(target, signal);
            }
        }
    }

    private void sendToDevice(BlockPos target, int signal) {
        BlockEntity be = this.level.isLoaded(target) ? this.level.getBlockEntity(target) : null;
        if (be instanceof jp.ngt.rtm.electric.IProvideElectricity provider) {
            provider.setElectricity(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), signal);
        } else if (be instanceof InstalledObjectBlockEntity io) {
            if (io.isSignal() || io.isSpeaker()) {
                io.setElectricity(signal);
            }
        } else if (be == null) {
            var entity = jp.ngt.rtm.entity.EntityElectricalWiring.find(this.level, target);
            if (entity != null) {
                entity.setElectricity(signal);
            }
        }
    }

    private jp.ngt.rtm.electric.Connection directConnection() {
        for (int i = 0; i < this.connections.size(); i++) {
            if (this.connections.get(i).type == jp.ngt.rtm.electric.Connection.ConnectionType.DIRECT) {
                return this.connections.get(i);
            }
        }
        return null;
    }

    public BlockPos getDirectTarget() {
        jp.ngt.rtm.electric.Connection direct = this.directConnection();
        if (direct != null) {
            return new BlockPos(direct.x, direct.y, direct.z);
        }
        if (this.directTarget != null) {
            return this.directTarget;
        }
        return this.mountFace < 0 || this.mountFace > 5 ? null
            : this.worldPosition.relative(net.minecraft.core.Direction.from3DDataValue(this.mountFace).getOpposite());
    }

    /** 値か配線が変わった時だけ流す */
    private void checkSignalOutput() {
        BlockPos target = this.getDirectTarget();
        if (target == null || !this.level.isLoaded(target)) {
            return;
        }
        BlockEntity be = this.level.getBlockEntity(target);
        int signal;
        if (be instanceof jp.ngt.rtm.electric.IProvideElectricity provider) {
            signal = provider.getElectricity();
        } else if (be instanceof InstalledObjectBlockEntity io) {
            if (!io.isSignal() && !io.isSpeaker()) {
                return;
            }
            signal = 0;
        } else {
            var entity = be == null ? jp.ngt.rtm.entity.EntityElectricalWiring.find(this.level, target) : null;
            if (entity == null) {
                return;
            }
            signal = entity.getElectricity();
        }
        var manager = jp.ngt.rtm.electric.ElectricalWiringManager.get(this.level);
        if (signal != this.prevOutputSignal || manager.getTopologyRevision() != this.lastTopologyRevision) {
            manager.propagateSignal(this, signal);
            this.prevOutputSignal = signal;
            this.lastTopologyRevision = manager.getTopologyRevision();
        }
    }

    /** 本家 BlockElectricalWiring.breakBlock */
    public void onWiringBroken() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        var manager = jp.ngt.rtm.electric.ElectricalWiringManager.get(this.level);
        if (this.isWiring()) {
            manager.propagateSignal(this, 0);
        }
        manager.onNodeRemoved(this.level, this.worldPosition);
    }

    public void registerWiring() {
        if (this.level == null || this.level.isClientSide || this.isRemoved()) {
            return;
        }
        if (getCategory() == InstalledObjectCategory.WIRE) {
            if (this.wireStart != null && this.wireEnd != null) {
                jp.ngt.rtm.electric.ElectricalWiringManager.get(this.level).addOldWire(this);
            }
        } else if (this.isWiring() || !this.connections.isEmpty()) {
            jp.ngt.rtm.electric.ElectricalWiringManager.get(this.level).register(this);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.put("State", this.getResourceState().writeToNBT(true));
        if (this.isActivated) {
            tag.putBoolean("isActivated", true);
        }
        return tag;
    }

    public void setDefinition(String definitionId, InstalledObjectCategory category, float yaw) {
        this.definitionId = definitionId == null ? "" : definitionId;
        this.category = category == null ? InstalledObjectCategory.LIGHT.name() : category.name();
        this.yaw = yaw;
        this.getResourceState();
        setChanged();
        this.registerWiring();
        this.updatePower();
        if (this.level != null) {
            // 明るさは種類とモデルで決まる
            this.level.getLightEngine().checkBlock(this.worldPosition);
        }
    }

    /** 隣が変わった時だけ調べる */
    public void updatePower() {
        if (this.level != null && !this.level.isClientSide && this.isMachine()) {
            boolean power = this.level.hasNeighborSignal(this.worldPosition);
            if (this.powered != power) {
                this.setPowered(power);
                this.sync();
                this.level.getLightEngine().checkBlock(this.worldPosition);
            }
        }
    }

    /** 本家 TileEntityMachineBase の子 */
    public boolean isMachine() {
        return switch (getCategory()) {
            case CROSSING, LIGHT, POINT, TICKET_GATE, SPEAKER, TICKET_VENDOR, MECHANISM -> true;
            default -> false;
        };
    }

    public boolean isFramework() {
        return this.framework;
    }

    public void setFramework(boolean framework) {
        this.framework = framework;
        setChanged();
    }

    public String getWireModelId() {
        if ((this.wireModel == null || this.wireModel.isEmpty())
                && getCategory() == InstalledObjectCategory.WIRE) {
            return this.definitionId;
        }
        return this.wireModel == null ? "" : this.wireModel;
    }

    public String getDefinitionId() {
        return definitionId;
    }

    private String cachedCategoryStr;
    private InstalledObjectCategory cachedCategory = InstalledObjectCategory.LIGHT;

    public InstalledObjectCategory getCategory() {
        String cat = this.category;
        if (cat == null) {
            return InstalledObjectCategory.LIGHT;
        }
        if (cat.equals(this.cachedCategoryStr)) {
            return this.cachedCategory;
        }
        InstalledObjectCategory resolved;
        try {
            resolved = InstalledObjectCategory.valueOf(cat);
        } catch (Exception e) {
            resolved = InstalledObjectCategory.LIGHT;
        }
        this.cachedCategoryStr = cat;
        this.cachedCategory = resolved;
        return resolved;
    }

    public float getYaw() {
        return yaw;
    }

    public float getMountPitch() {
        return mountPitch;
    }

    public void setMountPitch(float mountPitch) {
        this.mountPitch = mountPitch;
        setChanged();
    }

    public float getMountRoll() {
        return mountRoll;
    }

    public void setMountRoll(float mountRoll) {
        this.mountRoll = mountRoll;
        setChanged();
    }

    public int getMountFace() {
        return mountFace;
    }

    /** 本家では付いた面と改札の向きはブロックのメタ値。入れ替えても残る */
    public void takeBlockMeta(BlockEntity replaced) {
        if (replaced != this && replaced instanceof InstalledObjectBlockEntity old && old.getCategory() == this.getCategory()) {
            this.mountFace = old.mountFace;
            this.framework = old.framework;
            if (this.getCategory() == InstalledObjectCategory.TICKET_GATE) {
                this.yaw = old.yaw;
            }
        }
    }

    public void setMountFace(int face) {
        this.mountFace = face;
        setChanged();
    }

    public float getAdjustRoll() {
        return adjustRoll;
    }

    public float getAdjustPitch() {
        return adjustPitch;
    }

    public float getAdjustYaw() {
        return adjustYaw;
    }

    public float getAdjustScale() {
        return adjustScale;
    }

    public void setAdjustments(double offX, double offY, double offZ,
                               float roll, float pitch, float yawAdj, float scale) {
        this.offsetX = offX;
        this.offsetY = offY;
        this.offsetZ = offZ;
        this.adjustRoll = roll;
        this.adjustPitch = pitch;
        if (this.isSignal()) {
            this.signalBodyYaw = yawAdj % 360.0F;
        } else {
            this.adjustYaw = yawAdj;
        }
        this.adjustScale = Math.max(0.01F, Math.min(10.0F, scale));
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void setRenderOffset(double offsetX, double offsetY, double offsetZ) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        setChanged();
    }

    public Vec3 getRenderOffset() {
        return new Vec3(offsetX, offsetY, offsetZ);
    }

    private BlockEntity signalOrigTile;
    private CompoundTag signalOrigTileSource;

    @Override
    public BlockEntity getOrigTileEntity() {
        CompoundTag saved = this.signalOrigTileNbt;
        if (saved != this.signalOrigTileSource) {
            this.signalOrigTileSource = saved;
            this.signalOrigTile = saved == null || this.signalOrigBlock == null ? null : BlockEntity.loadStatic(this.worldPosition,
                this.signalOrigBlock, saved, jp.ngt.mccompat.tileentity.TileEntityCompat.registries(this));
            if (this.signalOrigTile != null && this.level != null) {
                this.signalOrigTile.setLevel(this.level);
            }
        }
        return this.signalOrigTile;
    }

    public void setSignalOrigBlock(BlockState state) {
        this.signalOrigBlock = state;
        setChanged();
    }

    public BlockState getSignalOrigBlock() {
        return this.signalOrigBlock;
    }

    public void setSignalOrigTileNbt(CompoundTag nbt) {
        this.signalOrigTileNbt = nbt;
        setChanged();
    }

    public CompoundTag getSignalOrigTileNbt() {
        return this.signalOrigTileNbt;
    }

    /** 灯器の向き。面の向き (yaw) とは別 */
    public float getSignalBodyYaw() {
        return this.signalBodyYaw;
    }

    public void setSignalBodyYaw(float yaw) {
        this.signalBodyYaw = yaw % 360.0F;
        setChanged();
    }

    public void setWireEndpoints(BlockPos start, BlockPos end) {
        this.wireStart = start;
        this.wireEnd = end;
        setChanged();
        this.registerWiring();
    }

    public int getElectricity() {
        return electricity;
    }

    public void setElectricity(int levelValue) {
        if (isSpeaker()) {
            // 届くたびに鳴らす
            playSpeakerSound(levelValue);
            return;
        }
        if (getCategory() == InstalledObjectCategory.SIGNAL) {
            com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def =
                com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry
                    .getById(this.getDefinitionId());
            if (def != null) {
                int max = def.getMaxSignalLevel();
                if (max > 0 && levelValue > max) {
                    levelValue = max;
                }
            }
        }
        if (this.electricity != levelValue) {
            this.electricity = levelValue;
            setChanged();
            this.sync();
        }
    }

    public BlockPos getWireStart() {
        return wireStart;
    }

    public BlockPos getWireEnd() {
        return wireEnd;
    }

    public Vec3 getRenderCenter() {
        return Vec3.atCenterOf(getBlockPos());
    }

    public void setPowered(boolean powered) {
        if (this.powered != powered) {
            this.powered = powered;
            this.isGettingPower = powered;
            setChanged();
        }
    }

    public boolean isPowered() {
        return powered;
    }

    public List<SignboardText> getSignTexts() {
        return Collections.unmodifiableList(signTexts);
    }

    public String getSignTtSetting() {
        return signTtSetting;
    }

    public void setSignboardData(List<SignboardText> texts, String ttSetting) {
        signTexts.clear();
        if (texts != null) {
            signTexts.addAll(texts);
        }
        signTtSetting = ttSetting == null || ttSetting.isBlank() ? DEFAULT_TT_SETTING : ttSetting;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public byte getSignDirection() {
        return signDirection;
    }

    public void setSignDirection(byte direction) {
        this.signDirection = (byte) (direction & 3);
        setChanged();
    }

    public int getSignCounter() {
        return counter;
    }

    public int getSignboardLightEmission() {
        InstalledObjectDefinition definition = getDefinition();
        if (definition == null) {
            return 0;
        }
        int value = definition.getLightValue();
        if (value >= 0) {
            return Math.min(15, value);
        }
        if (value == -16) {
            return signFlicker;
        }
        return powered ? Math.min(15, -value) : 0;
    }

    @javax.annotation.Nullable
    public BlockPos getDetectorTarget() {
        return detectorTarget;
    }

    public boolean isDetectorPlaceOnDetect() {
        return detectorPlaceOnDetect;
    }

    public boolean isDetectorTrainOnRail() {
        return detectorTrainOnRail;
    }

    public void configureDetector(@javax.annotation.Nullable BlockPos target, boolean placeOnDetect) {
        this.detectorTarget = target == null ? null : target.immutable();
        this.detectorPlaceOnDetect = placeOnDetect;
        setChanged();
        if (level != null && !level.isClientSide) {
            applyDetectorOutput(level, detectorTrainOnRail);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void applyDetectorOutput(Level level, boolean detected) {
        BlockPos target = detectorTarget;
        if (target == null || level.isClientSide || !level.isLoaded(target)) {
            return;
        }
        boolean wantRedstone = detected == detectorPlaceOnDetect;
        BlockState current = level.getBlockState(target);
        if (wantRedstone) {
            if (current.isAir()) {
                level.setBlockAndUpdate(target, Blocks.REDSTONE_BLOCK.defaultBlockState());
            }
        } else if (current.is(Blocks.REDSTONE_BLOCK)) {
            level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        }
    }

    public int getBarMoveCount() {
        return barMoveCount;
    }

    public boolean isTicketGateOpen() {
        return this.gateOpen;
    }

    /** 改札を開けておく残り */
    public void setCount(int count) {
        this.gateCount = count;
        this.gateOpen = count > 0;
        this.changed(true);
    }

    /** 閉じている時だけ開く */
    public void openGate() {
        if (this.gateOpen || this.gateCount > 0) {
            return;
        }
        if (!this.level.isClientSide) {
            this.gateOpen = true;
            this.gateCount = TICKET_GATE_OPEN_TICKS;
            this.changed(true);
        }
        this.onActivate();
    }

    public int getLightCount() {
        if (isSignal()) {
            return getLegacySignalState();
        }
        return lightCount;
    }

    public boolean isSignal() {
        return getCategory() == InstalledObjectCategory.SIGNAL;
    }

    public boolean isSpeaker() {
        return getCategory() == InstalledObjectCategory.SPEAKER;
    }

    /** DataMap に番号をキーにして入れる */
    public void setSpeakerSound(int index, String sound) {
        this.getResourceState().getDataMap().setString(String.valueOf(index), sound, 3);
    }

    public String getSpeakerSound(int index) {
        return this.getResourceState().getDataMap().getString(String.valueOf(index));
    }

    private void playSpeakerSound(int index) {
        if (level == null || level.isClientSide || index <= 0 || index > 64) {
            return;
        }
        String sound = getSpeakerSound(index);
        if (!sound.isEmpty()) {
            jp.ngt.rtm.RTMCore.proxy.playSound(this, sound, 1.0F, 1.0F);
        }
    }

    public int getSignal() {
        return getLegacySignalState();
    }

    public javax.script.ScriptEngine getServerScriptEngine() {
        return this.getModelSet().serverSE;
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        InstalledObjectDefinition def = this.getDefinition();
        return def == null ? jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet("ModelMachine", "") : def.getModelSet();
    }

    @Override
    public String getModelType() {
        return "ModelMachine";
    }

    @Override
    public jp.ngt.rtm.modelpack.cfg.DataFormConfig getDataFormConfig() {
        InstalledObjectDefinition def = this.getDefinition();
        return def == null ? null : def.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.MachineConfig machine ? machine.customForm
            : def.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.SignalConfig signal ? signal.customForm : null;
    }

    @Override
    public String getDataFormPermission() {
        return jp.ngt.rtm.RTMCore.CHANGE_MODEL;
    }

    /** 看板・旗・標識の画像。他は null */
    public jp.ngt.rtm.modelpack.texture.TextureProperty getProperty() {
        InstalledObjectDefinition def = this.getDefinition();
        return def == null ? null : def.getTextureProperty();
    }

    /** name: 画像の場所 */
    public void setTexture(String name) {
        InstalledObjectRegistry.getByCategory(this.getCategory()).stream()
            .filter(def -> def.getTextureProperty() != null && def.getTextureProperty().texture.equals(name))
            .findFirst().ifPresent(def -> this.setModelName(def.getId()));
    }

    @Override
    public void setModelName(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(name);
        if (def == null) {
            def = InstalledObjectRegistry.getByBareName(name, this.getCategory());
        }
        if (def == null) {
            return;
        }
        this.setDefinition(def.getId(), def.getCategory(), this.yaw);
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public float getRotation() {
        // 信号機の Yaw は灯器の向き
        return this.isSignal() ? this.signalBodyYaw : this.yaw;
    }

    @Override
    public void setRotation(float rotation, boolean sync) {
        if (this.isSignal()) {
            this.signalBodyYaw = rotation % 360.0F;
        } else {
            this.yaw = rotation % 360.0F;
        }
        setChanged();
        if (sync && level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public float getOffsetX() {
        return (float) this.offsetX;
    }

    @Override
    public float getOffsetY() {
        return (float) this.offsetY;
    }

    @Override
    public float getOffsetZ() {
        return (float) this.offsetZ;
    }

    @Override
    public float getRotationPitch() {
        return this.adjustPitch;
    }

    @Override
    public float getRotationRoll() {
        return this.adjustRoll;
    }

    @Override
    public float getRotationYaw() {
        return this.isSignal() ? this.signalBodyYaw : this.adjustYaw;
    }

    @Override
    public float getScale() {
        return this.adjustScale;
    }

    @Override
    public void setRotationPitch(float pitch, boolean sync) {
        this.adjustPitch = pitch % 360.0F;
        this.changed(sync);
    }

    @Override
    public void setRotationRoll(float roll, boolean sync) {
        this.adjustRoll = roll % 360.0F;
        this.changed(sync);
    }

    @Override
    public void setRotationYaw(float yawAdj, boolean sync) {
        if (this.isSignal()) {
            this.signalBodyYaw = yawAdj % 360.0F;
        } else {
            this.adjustYaw = yawAdj % 360.0F;
        }
        this.changed(sync);
    }

    @Override
    public void setScale(float scale, boolean sync) {
        this.adjustScale = scale;
        this.changed(sync);
    }

    private void changed(boolean sync) {
        setChanged();
        if (sync) {
            this.sync();
        }
    }

    /** サーチライト等の上下角 */
    public float getPitch() {
        return this.mountPitch;
    }

    public float getMove() {
        return this.getPointMove();
    }

    public void setMove(float move) {
        this.setPointMove(move);
    }

    public void setActivated(boolean activated) {
        this.setPointActivated(activated);
    }

    /** 本家の綴り */
    public java.util.List<jp.ngt.rtm.electric.Connection> getConnnectionList() {
        return this.getConnectionList();
    }

    public byte getDirF() {
        return this.dirF;
    }

    public void setDir(byte dir) {
        if (getCategory() == InstalledObjectCategory.FLUORESCENT) {
            this.setFluorescentDir(dir);
        } else {
            this.yaw = dir * 90.0F;
            this.changed(true);
        }
    }

    /** パイプは 0: x, 1: y, 2: z */
    public void setDirection(byte direction) {
        if (getCategory() == InstalledObjectCategory.PIPE) {
            this.mountFace = direction == 0 ? 4 : direction == 2 ? 2 : 0;
        } else {
            this.signDirection = (byte) (direction & 3);
        }
        this.changed(true);
    }

    public byte getDirection() {
        return getCategory() == InstalledObjectCategory.PIPE ? (byte) this.getAttachedSide() : this.signDirection;
    }

    public boolean canThrough() {
        return this.isTicketGateOpen();
    }

    public String getSound(int index) {
        return this.getSpeakerSound(index);
    }

    public void setSound(int index, String sound) {
        this.setSpeakerSound(index, sound);
    }

    public void setSignal(int value) {
        this.setElectricity(value);
    }

    public void setGettingPower(boolean value) {
        if (this.powered != value) {
            this.setPowered(value);
            this.sync();
        }
    }

    public int[] getPos() {
        return new int[]{this.getX(), this.getY(), this.getZ()};
    }

    public int[] getSelectorPos() {
        return this.getPos();
    }

    /** 0～3 */
    public void setBlockDirection(int direction) {
        if (this.isSignal()) {
            this.yaw = direction * 90.0F;
            this.changed(false);
        }
    }

    /** 信号機を付けた面の向き */
    public float getBlockDirection() {
        return this.isSignal() ? this.yaw : 0.0F;
    }

    public int getSignalChannel() {
        return signalChannel;
    }

    public void setSignalChannel(int signalChannel, boolean updateClient) {
        this.signalChannel = signalChannel;
        setChanged();
        if (updateClient && level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public SignalAspect getSignalAspect() {
        return SignalAspect.byLegacyValue(electricity);
    }

    /** 段階名の無い値もそのまま持つ */
    public int getLegacySignalState() {
        return electricity;
    }

    public void setSignalAspect(SignalAspect aspect, boolean updateClient) {
        this.electricity = (aspect == null ? SignalAspect.STOP : aspect).getLegacyValue();
        setChanged();
        if (updateClient && level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public String getModelName() {
        int index = definitionId.lastIndexOf(':');
        return index >= 0 ? definitionId.substring(index + 1) : definitionId;
    }

    public int getX() { return worldPosition.getX(); }
    public int getY() { return worldPosition.getY(); }
    public int getZ() { return worldPosition.getZ(); }

    public int getDir() {
        if (getCategory() == InstalledObjectCategory.FLUORESCENT) {
            return dirF;
        }
        int dir = Math.floorMod(Math.round(yaw / 90.0F), 4);
        // 足場の向きは 0 (Z) か 1 (X)
        return getCategory() == InstalledObjectCategory.SCAFFOLD ? dir & 1 : dir;
    }

    public void setFluorescentDir(byte dir) {
        this.dirF = dir;
        setChanged();
    }

    public boolean isBrokenFluorescent() {
        if (!definitionId.equals(brokenFluorescentKey)) {
            brokenFluorescentKey = definitionId;
            brokenFluorescentVal = getCategory() == InstalledObjectCategory.FLUORESCENT
                && getModelName().toLowerCase(java.util.Locale.ROOT).contains("broken");
        }
        return brokenFluorescentVal;
    }

    public int getFluorescentLightValue() {
        return isBrokenFluorescent() ? fluorescentLight : 15;
    }

    private static void tickFluorescentFlicker(Level level, BlockPos pos, InstalledObjectBlockEntity be) {
        if (!be.isBrokenFluorescent()) {
            return;
        }
        if (++be.fluorescentFlickerTick < 3) {
            return;
        }
        be.fluorescentFlickerTick = 0;
        int next = switch (level.random.nextInt(4)) {
            case 0 -> 0;
            case 1 -> 4;
            case 2 -> 8;
            default -> 12;
        };
        if (next != be.fluorescentLight) {
            be.fluorescentLight = next;
            level.getLightEngine().checkBlock(pos);
        }
    }

    public boolean isActivated() {
        return this.isWiring() ? this.isActivated : this.isPointActivated();
    }

    public boolean isPointActivated() {
        return pointActivated;
    }

    public void setPointActivated(boolean activated) {
        this.pointActivated = activated;
        setChanged();
        sync();
    }

    public float getPointMove() {
        return pointMove;
    }

    public void setPointMove(float move) {
        this.pointMove = move;
        setChanged();
        sync();
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isConnected(int side) {
        return side >= 0 && side <= 5 && LegacyInstalledTile.pipeConnection(this, side) >= 2;
    }

    public int getAttachedSide() {
        if (getCategory() == InstalledObjectCategory.PIPE) {
            return mountFace >= 0 ? mountFace : 1;
        }
        return 1;
    }

    private float randomScale;

    /** 置いた時に決まる大きさ (本家 TileEntityOrnament) */
    public float getRandomScale() {
        if (this.randomScale <= 0.0F) {
            InstalledObjectDefinition def = this.getDefinition();
            float min = def == null ? 1.0F : def.getMinRandomScale();
            this.randomScale = min + (1.0F - min) * jp.ngt.ngtlib.math.NGTMath.RANDOM.nextFloat();
        }
        return this.randomScale;
    }

    private InstalledObjectDefinition cachedDefinition;
    private String cachedDefinitionId;
    private int cachedDefinitionRevision = -1;

    public InstalledObjectDefinition getDefinition() {
        int revision = InstalledObjectRegistry.revision();
        if (this.cachedDefinitionRevision != revision || !this.definitionId.equals(this.cachedDefinitionId)) {
            this.cachedDefinition = this.lookupDefinition();
            this.cachedDefinitionId = this.definitionId;
            this.cachedDefinitionRevision = revision;
            this.wireAttachPoint = null;
            this.forcedWirePos = null;
        }
        return this.cachedDefinition;
    }

    private InstalledObjectDefinition lookupDefinition() {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(definitionId);
        if (definition != null && !definition.getId().equals(definitionId)) {
            // 旧 ID の種別を本家の規則に揃える
            this.definitionId = definition.getId();
            this.category = definition.getCategory().name();
        }
        return definition;
    }

    public int getWireColor() {
        return this.resourceState.color;
    }

    public void setWireColor(int color) {
        this.resourceState.color = color;
        setChanged();
    }

    @Override
    public void setOffset(double x, double y, double z, boolean sync) {
        this.offsetX = x;
        this.offsetY = y;
        this.offsetZ = z;
        setChanged();
        if (sync && level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public java.util.List<jp.ngt.rtm.electric.Connection> getConnectionList() {
        return this.connections;
    }

    public boolean setConnectionTo(int x, int y, int z, Object connectionType, Object modelState) {
        String wire = modelState instanceof com.portofino.realtrainmodunofficial.item.WireItem.WireModelState state
            ? state.modelId : modelState instanceof String name ? name : "";
        return this.connectTo(x, y, z,
            connectionType instanceof jp.ngt.rtm.electric.Connection.ConnectionType type
                ? type : jp.ngt.rtm.electric.Connection.ConnectionType.WIRE, wire);
    }

    private static final java.util.Set<InstalledObjectBlockEntity> LOADED_OBJECTS =
            java.util.Collections.synchronizedSet(
                    java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    public static java.util.List<InstalledObjectBlockEntity> getLoadedObjects(net.minecraft.world.level.Level level) {
        synchronized (LOADED_OBJECTS) {
            return LOADED_OBJECTS.stream()
                    .filter(o -> o.getLevel() == level && !o.isRemoved())
                    .collect(java.util.stream.Collectors.toList());
        }
    }

    public void onLoad() {
        LOADED_OBJECTS.add(this);
        if (level instanceof ServerLevel serverLevel && isSignal()) {
            SignalNetworkSavedData.get(serverLevel).syncLoadedSignal(serverLevel, this);
        }
        if (level == null || level.isClientSide) {
            com.portofino.realtrainmodunofficial.ClientHooks.warmModel(this.getDefinition());
            com.portofino.realtrainmodunofficial.ClientHooks.placed(this, this.drawn);
            return;
        }
        // 手に持った線は保存しない
        this.connections.removeIf(c -> c.type == jp.ngt.rtm.electric.Connection.ConnectionType.TO_PLAYER);
        this.registerWiring();
    }

    @Override
    public void setRemoved() {
        if (level != null) {
            if (level.isClientSide) {
                jp.ngt.rtm.electric.WireManager.INSTANCE.remove(this);
            } else {
                var manager = jp.ngt.rtm.electric.ElectricalWiringManager.get(level);
                if (this.wireStart != null && this.wireEnd != null) {
                    manager.removeOldWire(this);
                }
                manager.unregister(this);
                if (getCategory() == InstalledObjectCategory.ATC) {
                    setRailSignal(level, worldPosition, 0);
                }
            }
        }
        super.setRemoved();
    }

    private static boolean isLegacyEntityCategory(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.ATC
            || category == InstalledObjectCategory.TRAIN_DETECTOR
            || category == InstalledObjectCategory.TRANSPONDER
            || category == InstalledObjectCategory.BUMPING_POST;
    }

    private void convertToInstalledEntity(Level level, BlockPos pos) {
        jp.ngt.rtm.entity.EntityInstalledObject entity = switch (getCategory()) {
            case ATC -> new jp.ngt.rtm.entity.EntityATC(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ATC.get(), level);
            case TRAIN_DETECTOR -> new jp.ngt.rtm.entity.EntityTrainDetector(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities
                    .TRAIN_DETECTOR.get(), level);
            case BUMPING_POST -> new jp.ngt.rtm.entity.EntityBumpingPost(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities
                    .BUMPING_POST_ENTITY.get(), level);
            case TRANSPONDER -> new jp.ngt.rtm.entity.EntityTransponder(
                com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRANSPONDER.get(), level);
            default -> null;
        };
        if (entity == null) {
            return;
        }
        entity.setModelName(this.getDefinitionId());
        net.minecraft.world.phys.Vec3 off = this.getRenderOffset();
        entity.moveTo(pos.getX() + 0.5D + off.x, pos.getY() - 1.0D + off.y, pos.getZ() + 0.5D + off.z,
            this.getYaw(), 0.0F);
        level.addFreshEntity(entity);
        level.removeBlock(pos, false);
    }

    private void setRailSignal(Level level, BlockPos pos, int value) {
        jp.ngt.rtm.rail.TileEntityLargeRailBase rail =
                jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailFromCoordinates(
                        level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        if (rail != null) {
            jp.ngt.rtm.rail.TileEntityLargeRailCore core = rail.getRailCore();
            if (core != null) {
                core.setSignal(value);
            }
        }
    }

    private jp.ngt.rtm.sound.SoundPlayer soundPlayer;
    private String soundModel = "";

    /** 警報音 */
    private void updateCrossingSound() {
        if (this.soundPlayer == null) {
            this.soundPlayer = jp.ngt.rtm.sound.SoundPlayer.create(true);
        }
        if (this.soundPlayer.isPlaying() && (!this.isGettingPower || !this.soundModel.equals(this.definitionId))) {
            this.soundPlayer.stopSound();
        }
        if (this.isGettingPower && !this.soundPlayer.isPlaying()) {
            InstalledObjectDefinition definition = this.getDefinition();
            net.minecraft.resources.ResourceLocation sound = definition == null ? null
                    : legacySound(definition.getRunningSound());
            if (sound != null) {
                this.soundModel = this.definitionId;
                this.soundPlayer.playSound(this, sound, true);
            }
        }
    }

    /** 操作した本人にだけ鳴らす */
    public void onActivate() {
        InstalledObjectDefinition definition = this.getDefinition();
        if (this.level != null && this.level.isClientSide && definition != null) {
            jp.ngt.rtm.RTMCore.proxy.playSound(this, legacySound(definition.getActivateSound()), 1.0F, 1.0F);
        }
    }

    /** ドメインを省くと rtm */
    private static net.minecraft.resources.ResourceLocation legacySound(String sound) {
        return sound == null || sound.isEmpty() ? null
                : new jp.ngt.mccompat.ResourceLocation(sound.contains(":") ? sound : "rtm:" + sound).toReal();
    }

    public boolean isGettingPower;

    public static void tick(Level level, BlockPos pos, BlockState state, InstalledObjectBlockEntity be) {
        InstalledObjectCategory category = be.getCategory();
        ++be.tick;
        if (level.isClientSide) {
            be.tickClient(level, pos, category);
            return;
        }
        if (isLegacyEntityCategory(category)) {
            be.convertToInstalledEntity(level, pos);
            return;
        }
        if (category == InstalledObjectCategory.MECHANISM) {
            jp.ngt.rtm.block.tileentity.TileEntityMechanism.replace(level, pos, be);
            return;
        }
        InstalledObjectDefinition definition = be.getDefinition();
        if (definition != null && definition.hasServerScript() && level instanceof ServerLevel serverLevel) {
            be.signalLevel = be.electricity;
            be.refreshScriptFields();
            be.getScriptExecuter(serverLevel).execScript(be);
        }
        switch (category) {
            case CONNECTOR_OUTPUT -> be.checkSignalOutput();
            case CROSSING -> be.tickCrossing();
            case FLUORESCENT -> tickFluorescentFlicker(level, pos, be);
            case SIGNBOARD -> be.tickSignboard(level, pos, definition);
            case TICKET_GATE -> {
                if (be.gateCount > 0) {
                    --be.gateCount;
                } else if (be.gateOpen) {
                    be.gateOpen = false;
                    be.changed(true);
                }
            }
            default -> {
            }
        }
    }

    private void tickClient(Level level, BlockPos pos, InstalledObjectCategory category) {
        if (this.isActivated) {
            for (int i = 0; i < 3; i++) {
                level.addParticle(net.minecraft.core.particles.DustParticleOptions.REDSTONE,
                    pos.getX() + level.random.nextFloat(), pos.getY() + level.random.nextFloat(),
                    pos.getZ() + level.random.nextFloat(), 0.0D, 0.0D, 0.0D);
            }
        }
        switch (category) {
            case CROSSING -> {
                this.simulated = true;
                this.tickCrossing();
                this.updateCrossingSound();
            }
            case FLUORESCENT -> tickFluorescentFlicker(level, pos, this);
            case SIGNBOARD -> {
                InstalledObjectDefinition definition = this.getDefinition();
                int period = definition == null ? 1
                    : Math.max(1, definition.getSignFrame() * definition.getAnimationCycle());
                this.counter = (this.counter + 1) % period;
            }
            default -> {
            }
        }
    }

    /** 両側で同じ計算をするので送らない */
    private void tickCrossing() {
        if (this.powered) {
            if (this.barMoveCount < 90) {
                ++this.barMoveCount;
            }
            this.tickCountOnActive = this.tickCountOnActive < 360 ? this.tickCountOnActive + 1 : 0;
            if (this.tickCountOnActive % 10 == 0) {
                this.lightCount = this.lightCount <= 0 ? 1 : 0;
            }
        } else {
            if (this.barMoveCount > 0) {
                --this.barMoveCount;
            }
            this.tickCountOnActive = 0;
            this.lightCount = -1;
        }
    }

    /** 本家 TileEntitySignBoard.updateEntity */
    private void tickSignboard(Level level, BlockPos pos, InstalledObjectDefinition definition) {
        int lightValue = definition == null ? 0 : definition.getLightValue();
        if (lightValue >= 0) {
            return;
        }
        if (lightValue == -16) {
            this.signFlicker = SIGN_RANDOM.nextInt(6) * 3;
        } else {
            this.setPowered(level.hasNeighborSignal(pos));
        }
        int light = this.getSignboardLightEmission();
        if (light != this.signLastLight) {
            boolean first = this.signLastLight < 0;
            this.signLastLight = light;
            level.getLightEngine().checkBlock(pos);
            if (lightValue != -16 && !first) {
                this.sync();
            }
        }
    }

    /** 丸ごと写した時は、電線の相手も同じだけずらす */
    @Override
    public void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
        int dx = x - prevX, dy = y - prevY, dz = z - prevZ;
        for (jp.ngt.rtm.electric.Connection connection : this.connections) {
            connection.x += dx;
            connection.y += dy;
            connection.z += dz;
        }
        this.directTarget = this.directTarget == null ? null : this.directTarget.offset(dx, dy, dz);
        this.wireStart = this.wireStart == null ? null : this.wireStart.offset(dx, dy, dz);
        this.wireEnd = this.wireEnd == null ? null : this.wireEnd.offset(dx, dy, dz);
    }
}
