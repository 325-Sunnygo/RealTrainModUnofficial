package com.portofino.realtrainmodunofficial.blockentity;

import com.portofino.realtrainmodunofficial.ClientHooks;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstalledObjectBlockEntity extends BlockEntity
        implements jp.ngt.rtm.electric.TileEntityInsulator, jp.ngt.ngtlib.block.TileEntityPlaceable,
                   jp.ngt.rtm.modelpack.IModelSelector, jp.ngt.rtm.electric.WiringNode {
    /** BlockTurnstile.openGate: tile.setCount(30) */
    private static final int TICKET_GATE_OPEN_TICKS = 30;
    private String definitionId = "";
    private String wireModel = "";
    private String category = InstalledObjectCategory.LIGHT.name();
    // ATS up (server_ATS_Beacon.js) signal NG…
    @SuppressWarnings("unused")
    private int signalLevel;
    // --- valuecache (definitionId from value every tick/ fra…
    private transient String brokenFluorescentKey;
    private transient boolean brokenFluorescentVal;
    private float yaw;
    // ( ) ( ) 0= ( )
    private float mountPitch;
    // yaw rear ( ) train rail ( )
    private float mountRoll;
    // Legacy behavior.
    private int mountFace = -1;
    // Legacy behavior.
    // Legacy behavior.
    private float adjustRoll;
    private float adjustPitch;
    private float adjustYaw;
    private float adjustScale = 1.0F;
    /** TileEntityElectricalWiring.connections */
    private final java.util.List<jp.ngt.rtm.electric.Connection> connections =
        new java.util.ArrayList<>();

    private BlockPos wireStart;
    private BlockPos wireEnd;
    private boolean powered;
    private int barMoveCount;
    private int lightCount = -1;
    private int tickCountOnActive;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    /** TileEntitySignal.setOrigBlock for: signal */
    private BlockState signalOrigBlock;
    /** TileEntitySignal.origTileEntity: NB */
    private CompoundTag signalOrigTileNbt;
    /** TileEntitySignal (rotation) */
    private float signalBodyYaw;
    private int signalChannel = -1;
    // Legacy behavior.
    private int electricity;
    /** Connection(DIRECT): block */
    private BlockPos directTarget;
    /** TileEntityConnector.prevOutputSignal / lastTopologyRevision */
    private int prevOutputSignal = -1;
    private long lastTopologyRevision = -1L;
    /** TileEntityElectricalWiring.isActivated: 電線を張る相手を待っている */
    private boolean wiringActivated;
    /** 改札が開いている残り (本家 TileEntityTurnstile.count と meta 4) */
    private int gateCount;
    private boolean gateOpen;
    /** RTMBlock.framework で置いた鉄骨 */
    private boolean framework;
    /** クライアントで動かし始めた後は、サーバーの途中の値で巻き戻さない */
    private boolean simulated;
    private Vec3 wireAttachPoint;
    private net.minecraft.world.phys.AABB renderBox;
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

    // ---- (original TileEntityFluorescent) ---- original dirF:…
    private byte fluorescentDir;
    // Legacy behavior.
    private int fluorescentFlickerTick;
    private int fluorescentLight = 15;

    // ---- (original TileEntityPoint) ---- activated: …
    private boolean pointActivated;
    // move: original 24.0 / (leftright )
    private float pointMove = 24.0F;

    // ---- (original TileEntitySignBoard / ResourceStateSi…
    /** (SignboardScreen) */
    private final List<SignboardText> signTexts = new ArrayList<>();
    /** referenceset "tt=<file>,station=<station >,track=< >" */
    private String signTtSetting = DEFAULT_TT_SETTING;
    /** direction (0-3) player */
    private byte signDirection;
    /** client: frame for (frame * animationCycle 1 ) */
    private int signCounter;
    /** server: lightValue == -16 ( ) for current brightness */
    private int signFlicker;
    /** server: last brightness */
    private int signLastLight = -1;

    // ---- train (original EntityTrainDetector) ----
    /** block / coordinates set null ( if ) */
    private BlockPos detectorTarget;
    /** true = train ( ) false = train … */
    private boolean detectorPlaceOnDetect = true;
    /** down rail train client sync GUI */
    private boolean detectorTrainOnRail;

    private static final String DEFAULT_TT_SETTING = "tt=tt_sample.csv,station=西京,track=-1";
    private static final RandomSource SIGN_RANDOM = RandomSource.create();


    public InstalledObjectBlockEntity(BlockPos pos, BlockState blockState) {
        super(RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get(), pos, blockState);
        // originalscriptcompatibility (1.7.10 TileEntity coordinates )
        this.field_145851_c = pos.getX();
        this.field_145848_d = pos.getY();
        this.field_145849_e = pos.getZ();
    }

    // ---- originalscriptcompatibility (SRG ) ---- catenary script RTMCore…

    /** 1.7.10 TileEntity.xCoord */
    public int field_145851_c;
    /** 1.7.10 TileEntity.yCoord */
    public int field_145848_d;
    /** 1.7.10 TileEntity.zCoord */
    public int field_145849_e;

    private jp.ngt.mccompat.WorldCompat worldCompat;

    /** func_145831_w = getWorldObj */
    public jp.ngt.mccompat.WorldCompat func_145831_w() {
        if (this.level == null) {
            return null;
        }
        if (this.worldCompat == null || this.worldCompat.level != this.level) {
            this.worldCompat = new jp.ngt.mccompat.WorldCompat(this.level);
        }
        return this.worldCompat;
    }

    // ---- original EntityInstalledObject compatibility (serverscript for) ---…

    /** 1.7.10 Entity.worldObj */
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    /** posX (block ) */
    public double field_70165_t;
    /** posY */
    public double field_70163_u;
    /** posZ (block ) */
    public double field_70161_v;
    /** rotationYaw train proceeddirection passdirection check */
    public float field_70177_z;
    /** boundingBox updown train 1 block */
    public jp.ngt.mccompat.AxisAlignedBB field_70121_D;

    private jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter;

    /** serverscript call front up SRG value */
    public void refreshScriptFields() {
        this.field_70170_p = this.func_145831_w();
        this.field_70165_t = this.worldPosition.getX() + 0.5D;
        // ATC up rail rail 1 up block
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

    /** serverscript 2 argument 1 (count ) */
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

    /** 本家 TileEntityConnectorBase.wirePos (ブロック中心から) */
    @Override
    public jp.ngt.ngtlib.math.Vec3 getWirePos() {
        if (!this.isWiring() || this.getDefinition() == null) {
            return null;
        }
        Vec3 p = this.getWireAttachPoint();
        return new jp.ngt.ngtlib.math.Vec3(p.x - this.worldPosition.getX() - 0.5D,
            p.y - this.worldPosition.getY() - 0.5D, p.z - this.worldPosition.getZ() - 0.5D);
    }

    /** 本家 updateWirePos + 座標。電線の付く位置。 */
    public Vec3 getWireAttachPoint() {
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
        this.renderBox = null;
        super.setChanged();
    }

    /** 描画範囲。接続か位置が変わった時だけ作り直す。 */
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

    /** NGTO Builder Wire compatibility: script setModelName (N… */
    /** from model 1 */
    private static final java.util.Set<String> WARNED_MODEL_NAME =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    public void applyScriptModelName(String bareName) {
        InstalledObjectDefinition def = InstalledObjectRegistry.getByBareName(bareName, InstalledObjectCategory.INSULATOR);
        if (def == null && bareName != null) {
            // from ("pack:Name" …
            String needle = bareName.substring(bareName.lastIndexOf(':') + 1);
            for (InstalledObjectDefinition d : InstalledObjectRegistry.getAll()) {
                if (d.getBareName().equalsIgnoreCase(needle)) {
                    def = d;
                    break;
                }
            }
        }
        if (def == null) {
            // ★ return block model ( ) …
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

    // ---- 1.7.10 srg (NGTO Builder script directly …

    /** TileEntity.readFromNBT */
    public void func_145839_a(Object nbt) {
        net.minecraft.nbt.CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag == null || this.level == null) {
            return;
        }
        // ★ NBT (ModelName/offset )
        String prevDefinition = this.definitionId;
        String prevCategory = this.category;
        String prevWireModel = this.wireModel;
        int prevMountFace = this.mountFace;
        float prevYaw = this.yaw;
        net.minecraft.core.BlockPos prevWireStart = this.wireStart;
        net.minecraft.core.BlockPos prevWireEnd = this.wireEnd;
        java.util.List<jp.ngt.rtm.electric.Connection> prevConnections =
            new java.util.ArrayList<>(this.connections);
        this.loadAdditional(tag, this.level.registryAccess());
        if (!tag.contains("DefinitionId")) {
            this.definitionId = prevDefinition;
        }
        if (!tag.contains("Category")) {
            this.category = prevCategory;
        }
        if (!tag.contains("WireModelId")) {
            this.wireModel = prevWireModel;
        }
        if (!tag.contains("Yaw")) {
            this.yaw = prevYaw;
        }
        if (!tag.contains("MountFace")) {
            // Legacy behavior.
            this.mountFace = prevMountFace >= 0 ? prevMountFace : 1;
        }
        if (!tag.contains("WireStartX")) {
            this.wireStart = prevWireStart;
        }
        if (!tag.contains("WireEndX")) {
            this.wireEnd = prevWireEnd;
        }
        if (!tag.contains("Connections")) {
            this.connections.clear();
            this.connections.addAll(prevConnections);
        }
        this.registerWiring();
        // 1.7.10 key (RTMU save )
        if (tag.contains("ModelName")) {
            this.applyScriptModelName(tag.getString("ModelName"));
        }
        if (tag.contains("offsetX") || tag.contains("offsetY") || tag.contains("offsetZ")) {
            this.setRenderOffset(tag.getFloat("offsetX"), tag.getFloat("offsetY"), tag.getFloat("offsetZ"));
        }
        this.setChanged();
        if (!this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    /** TileEntity.writeToNBT */
    public void func_145841_b(Object nbt) {
        net.minecraft.nbt.CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        if (tag == null || this.level == null) {
            return;
        }
        this.saveAdditional(tag, this.level.registryAccess());
        tag.putInt("x", this.worldPosition.getX());
        tag.putInt("y", this.worldPosition.getY());
        tag.putInt("z", this.worldPosition.getZ());
        // 1.7.10 key
        tag.putString("ModelName", bareModelName(this.definitionId));
        net.minecraft.world.phys.Vec3 off = this.getRenderOffset();
        tag.putFloat("offsetX", (float) off.x);
        tag.putFloat("offsetY", (float) off.y);
        tag.putFloat("offsetZ", (float) off.z);
    }

    /** "insulator:pack:Name" → "Name" ( name) */
    private static String bareModelName(String id) {
        if (id == null || id.isEmpty()) {
            return "";
        }
        int i = id.lastIndexOf(':');
        return i >= 0 ? id.substring(i + 1) : id;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("DefinitionId", definitionId);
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
            // Legacy behavior.
            tag.putInt("DirectX", directTarget.getX());
            tag.putInt("DirectY", directTarget.getY());
            tag.putInt("DirectZ", directTarget.getZ());
        }
        // Legacy behavior.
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
        // Legacy behavior.
        tag.putFloat("offsetX", (float) offsetX);
        tag.putFloat("offsetY", (float) offsetY);
        tag.putFloat("offsetZ", (float) offsetZ);
        tag.putInt("SignalChannel", signalChannel);
        // / (original TileEntityFluorescent.dir, TileEnti…
        tag.putByte("FluorescentDir", fluorescentDir);
        tag.putBoolean("PointActivated", pointActivated);
        tag.putFloat("PointMove", pointMove);
        tag.put("State", this.getResourceState().writeToNBT());
        // : original ResourceStateSignboard samekey originalworld …
        if (!signTexts.isEmpty()) {
            ListTag list = new ListTag();
            for (SignboardText text : signTexts) {
                list.add(text.save());
            }
            tag.put("Texts", list);
        }
        tag.putString("TimeTableSetting", signTtSetting);
        tag.putByte("SignDir", signDirection);
        // train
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
        // set original ResourceState.color (0xFFFFFF = )
        this.resourceState.color = tag.contains("Color") ? tag.getInt("Color") : 0xFFFFFF;
        adjustRoll = tag.getFloat("AdjustRoll");
        adjustPitch = tag.getFloat("AdjustPitch");
        adjustYaw = tag.getFloat("AdjustYaw");
        if (this.isSignal() && adjustYaw != 0.0F) {
            // 以前は面の向きを 2 回足して描いていた。手で直してある信号機は、その見た目のまま引き継ぐ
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
        wiringActivated = tag.getBoolean("isActivated");
        electricity = tag.getInt("Electricity");
        if (!simulated) {
            barMoveCount = tag.getInt("BarMoveCount");
            lightCount = tag.contains("LightCount") ? tag.getInt("LightCount") : -1;
            tickCountOnActive = tag.getInt("TickCountOnActive");
        }
        // originalkey ( float) RTMU ("OffsetX" doubl…
        offsetX = tag.contains("offsetX") ? tag.getFloat("offsetX") : tag.getDouble("OffsetX");
        offsetY = tag.contains("offsetY") ? tag.getFloat("offsetY") : tag.getDouble("OffsetY");
        offsetZ = tag.contains("offsetZ") ? tag.getFloat("offsetZ") : tag.getDouble("OffsetZ");
        signalChannel = tag.contains("SignalChannel") ? tag.getInt("SignalChannel") : -1;
        if (getCategory() == InstalledObjectCategory.SIGNAL && !tag.contains("Electricity")) {
            electricity = SignalAspect.byId(tag.getInt("SignalAspect")).getLegacyValue();
        }
        fluorescentDir = tag.getByte("FluorescentDir");
        pointActivated = tag.getBoolean("PointActivated");
        // Legacy behavior.
        pointMove = tag.contains("PointMove") ? tag.getFloat("PointMove") : 24.0F;
        if (tag.contains("ScriptData")) {
            // 前の版は値を文字列だけで保存していた。スピーカーは独自のキー
            CompoundTag old = tag.getCompound("ScriptData");
            for (String key : old.getAllKeys()) {
                this.resourceState.getDataMap().putUntyped(key.startsWith("SpeakerSound") ? key.substring(12) : key, old.getString(key));
            }
        }
        this.getResourceState().readFromNBT(tag.getCompound("State"));
        // Comment translated.
        signTexts.clear();
        if (tag.contains("Texts")) {
            ListTag list = tag.getList("Texts", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                signTexts.add(SignboardText.load(list.getCompound(i)));
            }
        }
        signTtSetting = tag.contains("TimeTableSetting") ? tag.getString("TimeTableSetting") : DEFAULT_TT_SETTING;
        signDirection = tag.getByte("SignDir");
        // train
        detectorTarget = tag.contains("DetectorTargetX")
                ? new BlockPos(tag.getInt("DetectorTargetX"), tag.getInt("DetectorTargetY"), tag.getInt("DetectorTargetZ"))
                : null;
        detectorPlaceOnDetect = !tag.contains("DetectorPlaceOnDetect") || tag.getBoolean("DetectorPlaceOnDetect");
        detectorTrainOnRail = tag.getBoolean("DetectorTrainOnRail");
        directTarget = tag.contains("DirectX")
                ? new BlockPos(tag.getInt("DirectX"), tag.getInt("DirectY"), tag.getInt("DirectZ"))
                : null;
        this.wireAttachPoint = null;
        this.renderBox = null;
        if (this.level != null && this.level.isClientSide) {
            jp.ngt.rtm.electric.WireManager.INSTANCE.refresh(this);
        }
    }

    // ───── 本家 TileEntityConnector / TileEntityElectricalWiring ─────

    /** 碍子・入力コネクタ・出力コネクタ */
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
        return this.wiringActivated;
    }

    @Override
    public void setWiringActivated(boolean activated) {
        this.wiringActivated = activated;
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

    /** 旧版は直付けの相手を接続ではなく座標で持っていた */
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

    /** 本家 checkSignalOutput: 直付けの相手の値か配線が変わった時だけ流す。 */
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
            signal = 0;   // 本家 TileEntitySignal / TileEntitySpeaker.getElectricity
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

    /** 本家 BlockElectricalWiring.breakBlock + invalidate */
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

    private void registerWiring() {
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
        if (this.wiringActivated) {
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

    /** 本家 BlockMachineBase.updateBlockState: 隣が変わった時だけ調べる。 */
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

    /** 本家 TileEntityMachineBase の子クラス */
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


    /** catenary model ID */
    public String getWireModelId() {
        // worldcompatibility: definitionId save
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

    /** yaw rear ( ) train for */
    public float getMountRoll() {
        return mountRoll;
    }

    public void setMountRoll(float mountRoll) {
        this.mountRoll = mountRoll;
        setChanged();
    }

    /** ItemInstalledObject meta ( 0-5) */
    public int getMountFace() {
        return mountFace;
    }

    public void setMountFace(int face) {
        this.mountFace = face;
        setChanged();
    }

    // ===== original GuiChangeOffset (addrotation/ ) =====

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

    /** TileEntitySignal.renderBlock: signal block */
    public void setSignalOrigBlock(BlockState state) {
        this.signalOrigBlock = state;
        setChanged();
    }

    public BlockState getSignalOrigBlock() {
        return this.signalOrigBlock;
    }

    /** TileEntitySignal.origTileEntity: NB */
    public void setSignalOrigTileNbt(CompoundTag nbt) {
        this.signalOrigTileNbt = nbt;
        setChanged();
    }

    public CompoundTag getSignalOrigTileNbt() {
        return this.signalOrigTileNbt;
    }

    /** 灯器の向き。取り付けた面の向き (yaw) とは別に持つ。 */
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

    /** electric: signal */
    public int getElectricity() {
        return electricity;
    }

    public void setElectricity(int levelValue) {
        if (isSpeaker()) {
            // 本家 TileEntitySpeaker: 届くたびに鳴らし、値は持たない
            playSpeakerSound(levelValue);
            return;
        }
        // ★original TileEntitySignal.setElectricity: model up …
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

    // ---- ----

    /** rendering from change return */
    public List<SignboardText> getSignTexts() {
        return Collections.unmodifiableList(signTexts);
    }

    public String getSignTtSetting() {
        return signTtSetting;
    }

    /** (SignboardScreen) save server */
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

    /** direction (0-3) */
    public byte getSignDirection() {
        return signDirection;
    }

    public void setSignDirection(byte direction) {
        this.signDirection = (byte) (direction & 3);
        setChanged();
    }

    /** client: frame currentposition (0 .. */
    public int getSignCounter() {
        return signCounter;
    }

    /** BlockSignBoard.getLightValue */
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

    // ---- train ----

    /** block coordinates set null */
    @javax.annotation.Nullable
    public BlockPos getDetectorTarget() {
        return detectorTarget;
    }

    /** true = / false = */
    public boolean isDetectorPlaceOnDetect() {
        return detectorPlaceOnDetect;
    }

    /** down rail train (GUI display for) */
    public boolean isDetectorTrainOnRail() {
        return detectorTrainOnRail;
    }

    /** set (GUI from) server */
    public void configureDetector(@javax.annotation.Nullable BlockPos target, boolean placeOnDetect) {
        this.detectorTarget = target == null ? null : target.immutable();
        this.detectorPlaceOnDetect = placeOnDetect;
        setChanged();
        if (level != null && !level.isClientSide) {
            // set block state
            applyDetectorOutput(level, detectorTrainOnRail);
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** result coordinates block reflect */
    private void applyDetectorOutput(Level level, boolean detected) {
        BlockPos target = detectorTarget;
        if (target == null || level.isClientSide || !level.isLoaded(target)) {
            return;
        }
        // mode: = block / mode: =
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

    /** 本家 BlockTurnstile.openGate: 閉じている時だけ開く。 */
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

    /** 本家 TileEntitySpeaker.setSound: DataMap に番号をキーにして入る */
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

    /** Legacy RTM signal scripts read the current aspect… */
    public int getSignal() {
        return getLegacySignalState();
    }

    /** Legacy 1.7-style scripts sometimes access modelSe… */
    public javax.script.ScriptEngine getServerScriptEngine() {
        return this.getModelSet().serverSE;
    }

    /** IModelSelector.getModelSet */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        InstalledObjectDefinition def = this.getDefinition();
        String key = "machine:" + (def == null ? "" : def.getId());
        float[] offset = null;
        float[] bodyPos = null;
        if (def != null) {
            var mo = def.getModelOffset();
            offset = new float[]{(float) mo.x, (float) mo.y, (float) mo.z};
            var bp = def.getScriptBodyPos();
            bodyPos = new float[]{(float) bp.x, (float) bp.y, (float) bp.z};
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set =
                jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScriptOnlyModelSet(
                        key,
                        def == null ? "" : def.getBareName(),
                        "ModelMachine",
                        def == null ? null : def.getServerScriptPath(),
                        null, null, def == null ? null : def.getButtonTexture(),
                        offset, bodyPos);
        if (def != null && set instanceof jp.ngt.rtm.modelpack.modelset.ModelSetScriptOnly scriptOnly) {
            var config = scriptOnly.getConfig();
            scriptOnly.dataFormatter = def.getDataFormatter();
            config.machineType = def.getSubType();
            config.followRailAngle = def.isFollowRailAngle();
            config.smoothing = def.isSmoothing();
            config.doCulling = def.isDoCulling();
        }
        return set;
    }

    /** EntityInstalledObject.getModelType "M */
    @Override
    public String getModelType() {
        return "ModelMachine";
    }

    /** IModelSelector.setModelName: model */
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

    /** The installed-object renderer already applies blo… */
    @Override
    public float getRotation() {
        // 本家 TileEntitySignal: Yaw は灯器の向きで、面の向きは blockDirection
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

    // ---- 本家の各 TileEntity にあるメソッド ----

    /** TileEntityMachineBase.getPitch (サーチライト等の上下角) */
    public float getPitch() {
        return this.mountPitch;
    }

    /** TileEntityPoint */
    public float getMove() {
        return this.getPointMove();
    }

    public void setMove(float move) {
        this.setPointMove(move);
    }

    public void setActivated(boolean activated) {
        this.setPointActivated(activated);
    }

    /** TileEntityElectricalWiring (本家の綴りのまま) */
    public java.util.List<jp.ngt.rtm.electric.Connection> getConnnectionList() {
        return this.getConnectionList();
    }

    /** TileEntityFluorescent.dirF */
    public byte getDirF() {
        return this.fluorescentDir;
    }

    /** TileEntityFluorescent / TileEntityScaffold */
    public void setDir(byte dir) {
        if (getCategory() == InstalledObjectCategory.FLUORESCENT) {
            this.setFluorescentDir(dir);
        } else {
            this.yaw = dir * 90.0F;
            this.changed(true);
        }
    }

    /** TileEntityPipe / TileEntitySignBoard */
    public byte getDirection() {
        return getCategory() == InstalledObjectCategory.PIPE ? (byte) this.getAttachedSide() : this.signDirection;
    }

    /** TileEntityTurnstile */
    public boolean canThrough() {
        return this.isTicketGateOpen();
    }

    /** TileEntitySpeaker */
    public String getSound(int index) {
        return this.getSpeakerSound(index);
    }

    public void setSound(int index, String sound) {
        this.setSpeakerSound(index, sound);
    }

    /** TileEntitySignal */
    public void setSignal(int value) {
        this.setElectricity(value);
    }

    /** TileEntityMachineBase */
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

    /** 本家 TileEntitySignal.getBlockDirection: 信号機を取り付けた面の向き */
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

    /** 本家 TileEntitySignal.signalLevel。段階名の無い値もそのまま持つ。 */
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

    // ---- Legacy RTM script position/direction accesso…

    public int getX() { return worldPosition.getX(); }
    public int getY() { return worldPosition.getY(); }
    public int getZ() { return worldPosition.getZ(); }

    /** 0–3 facing direction derived from yaw (0=south,1=… */
    public int getDir() {
        if (getCategory() == InstalledObjectCategory.FLUORESCENT) {
            return fluorescentDir;
        }
        int dir = Math.floorMod(Math.round(yaw / 90.0F), 4);
        // 本家 BlockScaffold.onBlockPlacedBy: 足場の向きは 0 (Z) と 1 (X) だけ
        return getCategory() == InstalledObjectCategory.SCAFFOLD ? dir & 1 : dir;
    }

    // ---- (original TileEntityFluorescent) ----

    public void setFluorescentDir(byte dir) {
        this.fluorescentDir = dir;
        setChanged();
    }

    /** ( meta==2 / model *Broken) */
    public boolean isBrokenFluorescent() {
        if (!definitionId.equals(brokenFluorescentKey)) {
            brokenFluorescentKey = definitionId;
            brokenFluorescentVal = getCategory() == InstalledObjectCategory.FLUORESCENT
                && getModelName().toLowerCase(java.util.Locale.ROOT).contains("broken");
        }
        return brokenFluorescentVal;
    }

    /** BlockFluorescent.getLightValue: 0/4/8/ */
    public int getFluorescentLightValue() {
        return isBrokenFluorescent() ? fluorescentLight : 15;
    }

    /** 3tick brightness */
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
            // Legacy behavior.
            level.getLightEngine().checkBlock(pos);
        }
    }

    // ---- (original TileEntityPoint) ----

    /** (1.12 ) TileEntityPoint.isActivated */
    public boolean isActivated() {
        return this.isWiring() ? this.wiringActivated : this.isPointActivated();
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

    /** direction (RTM side 0-5) connection */
    public boolean isConnected(int side) {
        if (level == null || side < 0 || side > 5 || getCategory() != InstalledObjectCategory.PIPE) {
            return false;
        }
        net.minecraft.core.BlockPos neighbor = worldPosition.relative(net.minecraft.core.Direction.from3DDataValue(side));
        return level.getBlockEntity(neighbor) instanceof InstalledObjectBlockEntity io
            && io.getCategory() == InstalledObjectCategory.PIPE;
    }

    /** block (0=down,1=up,2-5=NSWE) */
    public int getAttachedSide() {
        if (getCategory() == InstalledObjectCategory.PIPE) {
            return mountFace >= 0 ? mountFace : 1;
        }
        return 1;
    }

    /** Random decorative scale factor (used by RenderPal… */
    public float getRandomScale() { return 1.0F; }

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
        }
        return this.cachedDefinition;
    }

    private InstalledObjectDefinition lookupDefinition() {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(definitionId);
        if (definition != null && !definition.getId().equals(definitionId)) {
            // 旧 ID で保存された設置物。種別も本家の規則で決まった物に揃える。
            this.definitionId = definition.getId();
            this.category = definition.getCategory().name();
        }
        return definition;
    }

    /** ResourceState.color */
    public int getWireColor() {
        return this.resourceState.color;
    }

    public void setWireColor(int color) {
        this.resourceState.color = color;
        setChanged();
    }

    // --- NGTO Builder Wire compatibility ---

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

    /** getConnectionList rendering root */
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

    /** (WebCTC signal API use */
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

    // ★@Override : NeoForge method
    public void onLoad() {
        // super.onLoad; — BlockEntity onLoad
        LOADED_OBJECTS.add(this);
        if (level instanceof ServerLevel serverLevel && isSignal()) {
            SignalNetworkSavedData.get(serverLevel).syncLoadedSignal(serverLevel, this);
        }
        if (level == null || level.isClientSide) {
            return;
        }
        // 手に持った線は保存をまたがない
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

    /** entityimplementation category (ATC / train / ) */
    private static boolean isLegacyEntityCategory(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.ATC
            || category == InstalledObjectCategory.TRAIN_DETECTOR
            || category == InstalledObjectCategory.TRANSPONDER
            || category == InstalledObjectCategory.BUMPING_POST;
    }

    /** world block sameentity convert ( processing) */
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
        // Legacy behavior.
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

    /** 本家 TileEntityCrossingGate.updateEntity の警報音 */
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

    /** 本家 TileEntityMachineBase.onActivate: 操作した本人にだけ sound_OnActivate を鳴らす。 */
    public void onActivate() {
        InstalledObjectDefinition definition = this.getDefinition();
        if (this.level != null && this.level.isClientSide && definition != null) {
            jp.ngt.rtm.RTMCore.proxy.playSound(this, legacySound(definition.getActivateSound()), 1.0F, 1.0F);
        }
    }

    /** 本家 ModelSetBase.getSoundResource: ドメインを省くと rtm */
    private static net.minecraft.resources.ResourceLocation legacySound(String sound) {
        return sound == null || sound.isEmpty() ? null
                : new jp.ngt.mccompat.ResourceLocation(sound.contains(":") ? sound : "rtm:" + sound).toReal();
    }

    /** TileEntityMachineBase.isGettingPower: script */
    public boolean isGettingPower;

    public static void tick(Level level, BlockPos pos, BlockState state, InstalledObjectBlockEntity be) {
        InstalledObjectCategory category = be.getCategory();
        if (level.isClientSide) {
            be.tickClient(level, pos, category);
            return;
        }
        if (isLegacyEntityCategory(category)) {
            be.convertToInstalledEntity(level, pos);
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
        if (this.wiringActivated) {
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
                this.signCounter = (this.signCounter + 1) % period;
            }
            default -> {
            }
        }
    }

    /** 本家 TileEntityCrossingGate.updateEntity。両側で同じ計算をするので途中の値は送らない。 */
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

    /** 本家 TileEntitySignBoard.updateEntity の明るさ */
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
}
