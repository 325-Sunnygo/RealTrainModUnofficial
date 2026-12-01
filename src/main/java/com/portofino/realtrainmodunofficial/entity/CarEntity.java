package com.portofino.realtrainmodunofficial.entity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.item.CrowbarItem;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static com.portofino.realtrainmodunofficial.util.UnitConverter.*;

// / Entityclass
public final class CarEntity extends Entity implements jp.ngt.rtm.modelpack.IModelSelector {
    /** EntityVehicleBase.getBrightnessForRender */
    @Override
    public net.minecraft.world.phys.Vec3 getLightProbePosition(float partialTicks) {
        return new net.minecraft.world.phys.Vec3(
            this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ());
    }

    private static final EntityDataAccessor<String> DATA_VEHICLE_ID =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.STRING);

    /** EntityVehicleBase same vehicle 1 1 ScriptExe */
    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter();
    private jp.ngt.rtm.sound.SoundUpdaterVehicle soundUpdater;

    public jp.ngt.rtm.sound.SoundUpdaterVehicle getSoundUpdater() {
        if (this.soundUpdater == null) {
            this.soundUpdater = new jp.ngt.rtm.sound.SoundUpdaterVehicle(this);
        }
        return this.soundUpdater;
    }
    private boolean attemptedServerScriptLoad;
    private final java.util.Map<String, String> scriptData = new java.util.HashMap<>();
    /** server flag!=0 value every tick client */
    private boolean scriptDataDirty;
    /** sync (player front ) */
    private int lastPassengerSyncVehicleId = -1;

    // === RTM 1.7.10/1.12 compatibility (SRB3 script directly …
    /** RTM yaw (entity.field_70177_z) */
    public float field_70177_z;
    /** RTM pitch (entity.field_70125_A) */
    public float field_70125_A;
    /** RTM tick counter (entity.field_70173_aa) */
    public int field_70173_aa;
    /** RTM world reference (entity.field_70170_p) */
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    /** RTM motionX/Y/Z (SRB3 doFollowing 0 … */
    public double field_70159_w;
    public double field_70181_x;
    public double field_70179_y;
    /** 1.7.10 riddenByEntity ( player ) */
    public jp.ngt.mccompat.PlayerCompat field_70153_n;
    /** 1.7.10 ridingEntity ( = player ) */
    public jp.ngt.mccompat.PlayerCompat field_70154_o;
    /** 1.7.10 posX/posY/posZ */
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    /** 1.7.10 lastTickPosX/Y/Z (rendering for */
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    /** 1.7.10 prevPosX/Y/Z */
    public double field_70169_q;
    public double field_70167_r;
    public double field_70166_s;

    // / wheel Xcoordinates set
    public static final float WHEEL_X_COORD = cm2m(72.47766876220703f);

    // /
    private static final int RIDING_CAPACITY = 5;

    // modelinfo / front Zcoordinates
    public static final float WHEEL_F_COORD = cm2m(158.62274169921875f);
    // / rear Zcoordinates
    public static final float WHEEL_R_COORD = cm2m(-164.98480224609375f);
    // / wheel Ycoordinates
    public static final float WHEEL_Y_COORD = cm2m(37.28034973144531f);
    // / wheel radius
    public static final float WHEEL_RADIUS = WHEEL_Y_COORD;

    // : original VehicleConfig value (KaizPatchX Vehi…
    protected static final float FRICTION = 0.9F;
    // / speed
    protected static final float ACCELERATION = 0.0125F;
    // / speed
    protected static final float MAX_SPEED = 0.8F;
    // / Y rotation
    protected static final float MAX_YAW = 15.0F;
    // / count
    protected static final float YAW_COEFFICIENT = 4.5F;

    // / speed forwarddirection rear direction (original EntityVehicle.speed)
    public float speed = 0.0f;
    // / wheel rotationangle client only
    public float wheelRotation = 0.0f;
    // / fronttick wheel rotationangle client only
    public float prevWheelRotation = 0.0f;
    // / (original rotationRoll)
    public float rotationRoll = 0.0f;
    public float prevRotationRoll = 0.0f;


    public CarEntity(EntityType<? extends CarEntity> entityType, Level level) {
        super(entityType, level);
        this.field_70170_p=new jp.ngt.mccompat.WorldCompat(level);
        // Legacy behavior.
        this.noCulling = true;
    }

    /** EntityCar: this.stepHeight = 2.0F (1block */
    @Override
    public float maxUpStep() {
        return 2.0F;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        if (tag.contains("VehicleId")) {
            setVehicleId(tag.getString("VehicleId"));
        }
        if (tag.contains("ScriptData")) {
            CompoundTag sd = tag.getCompound("ScriptData");
            for (String key : sd.getAllKeys()) {
                scriptData.put(key, sd.getString(key));
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putString("VehicleId", getVehicleId());
        if (!scriptData.isEmpty()) {
            CompoundTag sd = new CompoundTag();
            scriptData.forEach(sd::putString);
            tag.put("ScriptData", sd);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        builder.define(DATA_VEHICLE_ID, "");
        builder.define(DATA_SPEED, 0.0F);
    }

    /** EntityVehicleBase.speed syncvalue */
    private static final EntityDataAccessor<Float> DATA_SPEED =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);

    public String getModelName() {return getScriptResourceName();}
    public String getModelType() {return "ModelVehicle";}
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        return jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet("ModelVehicle",getVehicleId());
    }
    public void setModelName(String model) {
        var definition=VehicleRegistry.getById(model);
        if(definition==null)for(var candidate:VehicleRegistry.getAll())if(candidate.getDisplayName().equals(model)) {definition=candidate;break;}
        if(definition!=null) {setVehicleId(definition.getId());attemptedServerScriptLoad=false;}
    }

    public String getVehicleId() {
        return this.entityData.get(DATA_VEHICLE_ID);
    }

    public void setVehicleId(String id) {
        this.entityData.set(DATA_VEHICLE_ID, id == null ? "" : id);
    }

    public String getScriptDataValue(String key) {
        return scriptData.getOrDefault(key, "");
    }

    public void setScriptDataValue(String key, String value) {
        if (key == null || key.isBlank()) return;
        String v = value == null ? "" : value;
        String prev = scriptData.put(key, v);
        if (!v.equals(prev)) {
            scriptDataDirty = true;
        }
    }

    /** →clientsync scriptData apply (client ) */
    public void applyScriptDataSync(java.util.Map<String, String> data) {
        if (data == null) return;
        scriptData.putAll(data);
    }

    public java.util.Map<String, String> scriptDataMap() {
        return scriptData;
    }

    private void ensureServerScriptLoaded() {
        if (attemptedServerScriptLoad) return;
        attemptedServerScriptLoad = true;
        // Legacy behavior.
        this.getModelSet();
    }

    /** API: script from entity.getResourceState() */
    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
        new jp.ngt.rtm.modelpack.state.ResourceState(this::getScriptResourceName, this::getModelSet, new ScriptDataMap(this));

    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dataFormatterSet;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set = this.getModelSet();
        if (set != null && set != this.dataFormatterSet) {
            this.dataFormatterSet = set;
            set.dataFormatter.initDataMap(this.resourceState.getDataMap());
        }
        return this.resourceState;
    }

    /** ResourceState.getResourceName returnmodel ( "Crus */
    private String getScriptResourceName() {
        VehicleDefinition def = VehicleRegistry.getById(this.getVehicleId());
        if (def == null) {
            return "";
        }
        String name = def.getDisplayName();
        return name == null ? "" : name;
    }

    /** sendfailure 1 key 1 */
    private static final java.util.Set<String> WARNED_SEND_FAILURE =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** DataMap CarEntity scriptData */
    public static final class ScriptDataMap extends jp.ngt.rtm.modelpack.state.DataMap {
        private final CarEntity car;

        public ScriptDataMap(CarEntity car) {
            this.car = car;
        }

        @Override
        public String getString(String key) {
            return car == null ? "" : car.getScriptDataValue(key);
        }

        @Override
        public boolean getBoolean(String key) {
            String v = getString(key);
            return "true".equalsIgnoreCase(v) || "1".equals(v);
        }

        @Override
        public int getInt(String key) {
            try { return Integer.parseInt(getString(key)); } catch (Exception e) { return 0; }
        }

        @Override
        public double getDouble(String key) {
            try { return Double.parseDouble(getString(key)); } catch (Exception e) { return 0.0; }
        }

        @Override
        public int getHex(String key) {
            try { return Integer.decode(getString(key)); }
            catch (Exception e) {
                try { return (int) Math.round(Double.parseDouble(getString(key))); }
                catch (Exception ignored) { return 0; }
            }
        }

        @Override
        public jp.ngt.ngtlib.math.Vec3 getVec(String key) {
            String[] parts = getString(key).trim().split("\\s+");
            if (parts.length >= 3) {
                try {
                    return new jp.ngt.ngtlib.math.Vec3(
                            Double.parseDouble(parts[0]), Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
                } catch (NumberFormatException ignored) {
                }
            }
            return jp.ngt.ngtlib.math.Vec3.ZERO;
        }

        @Override
        public Object[] getArray(String key) {
            String value = getString(key);
            return value.isEmpty() ? new Object[0] : value.split("\\|", -1);
        }

        @Override
        public void setHex(String key, int value, int flag) {
            apply(key, Integer.toString(value), flag);
        }

        @Override
        public void setVec(String key, jp.ngt.ngtlib.math.Vec3 value, int flag) {
            apply(key, value == null ? "0.0 0.0 0.0"
                    : value.getX() + " " + value.getY() + " " + value.getZ(), flag);
        }

        @Override
        public void setArray(String key, Object value, int flag) {
            Object stored = value instanceof java.util.Collection<?> col ? col.toArray() : value;
            if (stored instanceof Object[] array) {
                StringBuilder sb = new StringBuilder();
                for (Object element : array) {
                    if (sb.length() > 0) sb.append('|');
                    sb.append(element == null ? "" : element);
                }
                apply(key, sb.toString(), flag);
            } else {
                apply(key, stored == null ? "" : stored.toString(), flag);
            }
        }

        @Override
        public String getArg() {
            if (car == null) return "";
            StringBuilder sb = new StringBuilder();
            for (java.util.Map.Entry<String, String> entry : car.scriptData.entrySet()) {
                if (sb.length() > 0) sb.append(',');
                sb.append(entry.getKey()).append("=(String)").append(entry.getValue());
            }
            return sb.toString();
        }

        @Override
        public void setArg(String arg, boolean overwrite) {
            if (arg == null || arg.isEmpty() || car == null) return;
            for (String part : arg.split(",")) {
                int eq = part.indexOf('=');
                if (eq <= 0) continue;
                String key = part.substring(0, eq);
                if (!overwrite && car.scriptData.containsKey(key)) continue;
                String value = part.substring(eq + 1);
                if (value.startsWith("(") && value.indexOf(')') > 0) {
                    value = value.substring(value.indexOf(')') + 1);
                }
                apply(key, value, 0);
            }
        }

        @Override
        public void setString(String key, String value, int flag) {
            apply(key, value == null ? "" : value, flag);
        }

        @Override
        public void setBoolean(String key, boolean value, int flag) {
            apply(key, Boolean.toString(value), flag);
        }

        @Override
        public void setInt(String key, int value, int flag) {
            apply(key, Integer.toString(value), flag);
        }

        @Override
        public void setDouble(String key, double value, int flag) {
            apply(key, Double.toString(value), flag);
        }

        /** write client syncFlag!=0 value */
        private void apply(String key, String value, int flag) {
            if (car == null) {
                return;
            }
            car.setScriptDataValue(key, value);
            if ((flag & jp.ngt.rtm.modelpack.state.DataMap.SYNC_FLAG) != 0 && car.level().isClientSide()) {
                try {
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.portofino.realtrainmodunofficial.network.CarScriptDataPayload(car.getId(), key, value));
                } catch (Throwable e) {
                    // ★ failure client server …
                    if (WARNED_SEND_FAILURE.add(key)) {
                        com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                            "[RTMU] スクリプトデータをサーバーへ送れませんでした key={} 長さ={}: {}",
                            key, value == null ? 0 : value.length(), e.toString());
                    }
                }
            }
        }
    }

    // ===== RTM 1.12.2 MCP compatibilitymethod (SRB3 script directly…
    /** func_184188_bt = getPassengers */
    public java.util.List<Entity> func_184188_bt() {
        return this.getPassengers();
    }
    /** func_184187_bx = getVehicle ( ) */
    public Entity func_184187_bx() {
        return this.getVehicle();
    }
    /** func_184210_p = stopRiding ( / from ) */
    public void func_184210_p() {
        this.stopRiding();
    }
    /** func_145782_y = getId (entityID) */
    public int func_145782_y() {
        return this.getId();
    }
    /** func_70106_y = discard (entity ) */
    public void func_70106_y() {
        this.discard();
    }
    /** func_70107_b = setPos(x,y,z) */
    public void func_70107_b(double x, double y, double z) {
        this.setPos(x, y, z);
    }
    /** func_70078_a = mountEntity (1.7.10) */
    public void func_70078_a(Object target) {
        if (target == null) {
            this.stopRiding();
            return;
        }
        Entity e = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(target);
        if (e == null) {
            return;
        }
        // ★ same script (PlayerCompat) …
        if (e.level() != this.level()) {
            Entity sameSide = this.level().getEntity(e.getId());
            if (sameSide == null) {
                RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] 反対サイドのエンティティへの騎乗要求を無視しました: target={} targetLevel={} selfLevel={}",
                    e.getClass().getSimpleName(), e.level().getClass().getSimpleName(),
                    this.level().getClass().getSimpleName());
                return;
            }
            e = sameSide;
        }
        // Legacy behavior.
        this.ejectPassengers();
        boolean ok = this.startRiding(e, true);
        // ★ player case player sync
        if (ok && e instanceof net.minecraft.server.level.ServerPlayer sp) {
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(sp));
        }
    }

    // / right processing / / @param player right player / @…
    @Override
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (this.canAddPassenger(player)) {
            player.startRiding(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return this.getPassengers().size() < RIDING_CAPACITY;
    }


    // / LivingEntity / / @return LivingEntit…
    @Override
    public LivingEntity getControllingPassenger() {
        final var passengers = this.getPassengers();
        final var controllingEntity = passengers.isEmpty() ? null : passengers.getFirst();
        return controllingEntity instanceof LivingEntity controllingLivingEntity ? controllingLivingEntity : null;
    }

    // / Entity position / / @param passenger Entity…
    @Override
    @NotNull
    protected Vec3 getPassengerAttachmentPoint(@NotNull Entity passenger, @NotNull EntityDimensions dimensions, float partialTick) {
        // debug ( )
        final var index = this.getPassengers().indexOf(passenger);

        final var baseOffset = calcBaseOffset(index, dimensions);

        final var yRot = this.getViewYRot(partialTick);
        final var rotatedHorizontalOffset = baseOffset.yRot((float) -Math.toRadians(yRot));

        return new Vec3(rotatedHorizontalOffset.x, baseOffset.y, rotatedHorizontalOffset.z);
    }

    private Vec3 calcBaseOffset(int index, EntityDimensions dimensions) {
        final var heightBase = dimensions.height() * 0.2;
        return switch (index) {
            case 0 -> new Vec3(-0.42, heightBase, 0.1);
            case 1 -> new Vec3(0.42, heightBase, 0.1);
            case 2 -> new Vec3(0.42, heightBase, -1.0);
            case 3 -> new Vec3(-0.42, heightBase, -1.0);
            case 4 -> new Vec3(0.0, heightBase, -1.0);
            default -> new Vec3(0.0, dimensions.height() * 0.9, 0.0); // nullが返せないので、Mr.ビーンの場所にしとく
        };
    }

    // /
    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        return true;
    }

    // / / / @return …
    @Override
    public boolean isPushable() {
        return false;
    }

    /** EntityVehicle.applyEntityCollision: fast */
    @Override
    public void push(@NotNull Entity entity) {
        super.push(entity);
        if (this.level().isClientSide() || entity == this.getControllingPassenger()) {
            return;
        }
        if (entity instanceof LivingEntity) {
            Vec3 m = this.getDeltaMovement();
            double dxz = m.x * m.x + m.z * m.z;
            if (dxz > 0.0D) {
                float strength = (float) (dxz / MAX_SPEED);
                if (strength > 0.5F) {
                    entity.hurt(this.damageSources().thorns(this), strength);
                }
            }
        }
    }

    // / check / / @return …
    @Override
    public boolean isPickable() {
        return true;
    }

    // / player item
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (level().isClientSide) return false;
        if (!(source.getEntity() instanceof Player player)) return false;
        ItemStack held = player.getMainHandItem();
        // only possible
        if (!held.isEmpty() && !(held.getItem() instanceof CrowbarItem)) return false;
        if (!this.getPassengers().isEmpty()) {
            this.ejectPassengers();
        }
        this.spawnAtLocation(new ItemStack(RealTrainModUnofficialItems.CAR_ITEM.get()));
        this.discard();
        return true;
    }

    // / for
    @Override
    @NotNull
    public Packet<ClientGamePacketListener> getAddEntityPacket(@NotNull ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    // / Tick
    @Override
    public void tick() {
        // ★server positionsync this.speed update (movement drivingclient )
        super.tick();

        if (this.level().isClientSide()) {
            this.getSoundUpdater().update();
        }

        // RTM compatibility value sync (SRB3 script directly )
        this.field_70177_z = getYRot();
        this.field_70125_A = getXRot();
        this.field_70173_aa = this.tickCount;
        // fronttick position value up front (rendering proceeddirection for)
        this.field_70142_S = this.xOld;
        this.field_70137_T = this.yOld;
        this.field_70136_U = this.zOld;
        this.field_70169_q = this.xOld;
        this.field_70167_r = this.yOld;
        this.field_70166_s = this.zOld;
        if (this.field_70170_p == null || this.field_70170_p.getLevel() != this.level()) {
            this.field_70170_p = new jp.ngt.mccompat.WorldCompat(this.level());
        }
        // rider (1.7.10: field_70153_n) / ridingEntity (fie…
        {
            var passengers = this.getPassengers();
            net.minecraft.world.entity.player.Player rider = null;
            if (!passengers.isEmpty() && passengers.get(0) instanceof net.minecraft.world.entity.player.Player p) {
                rider = p;
            }
            this.field_70153_n = rider != null ? jp.ngt.mccompat.PlayerCompat.of(rider) : null;
            if (this.field_70153_n != null) {
                this.field_70153_n.refresh();
            }
            net.minecraft.world.entity.player.Player riding =
                this.getVehicle() instanceof net.minecraft.world.entity.player.Player rp ? rp : null;
            this.field_70154_o = riding != null ? jp.ngt.mccompat.PlayerCompat.of(riding) : null;
            if (this.field_70154_o != null) {
                this.field_70154_o.refresh();
            }
        }

        // ★ player player sync (ServerEntity:…
        if (!this.level().isClientSide()
                && this.getVehicle() instanceof net.minecraft.server.level.ServerPlayer host) {
            if (this.lastPassengerSyncVehicleId != host.getId() || this.tickCount % 20 == 0) {
                this.lastPassengerSyncVehicleId = host.getId();
                host.connection.send(
                    new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(host));
            }
        } else if (!this.level().isClientSide()) {
            this.lastPassengerSyncVehicleId = -1;
        }

        // ★
        if (this.getVehicle() != null && this.getVehicle().level() != this.level()) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 別レベルの乗り物に騎乗していたため降車させました: self={} vehicle={}",
                this.level().getClass().getSimpleName(), this.getVehicle().level().getClass().getSimpleName());
            this.stopRiding();
        }

        // vehicle script SRB3 every tickexecute
        if (!this.level().isClientSide()) {
            ensureServerScriptLoaded();
            if (this.getModelSet().serverSE != null) {
                // script 1.7.10 value from
                net.minecraft.world.phys.Vec3 before = this.getDeltaMovement();
                this.field_70159_w = before.x;
                this.field_70181_x = before.y;
                this.field_70179_y = before.z;

                this.scriptExecuter.execScript(this);

                // script entity.field_70177_z=0 (SRB3 y…
                this.setYRot(this.field_70177_z);
                this.setXRot(this.field_70125_A);
                this.yRotO = this.field_70177_z;
                this.xRotO = this.field_70125_A;

                // script motion (field_70159_w/x/y) movement reflect
                double mx = this.field_70159_w;
                double my = this.field_70181_x;
                double mz = this.field_70179_y;
                if (Double.isFinite(mx) && Double.isFinite(my) && Double.isFinite(mz)
                        && (mx != before.x || my != before.y || mz != before.z)) {
                    this.setDeltaMovement(mx, my, mz);
                }
            }
            // player original player (mc1710 RTMAp…
            if (scriptDataDirty && !scriptData.isEmpty()) {
                scriptDataDirty = false;
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                    this, new com.portofino.realtrainmodunofficial.network.CarScriptDataSyncPayload(
                        this.getId(), new java.util.HashMap<>(scriptData)));
            }
        }

        @SuppressWarnings("resource") final var level = this.level();

        this.prevRotationRoll = this.rotationRoll;

        // ★original EntityVehicleBase same server
        if (!level.isClientSide) {
            if (this.shouldUpdateMotion() && this.getControllingPassenger() instanceof LivingEntity living) {
                this.updateMotion(living, living.xxa, living.zza);
            }
            this.applyPhysicalEffect(); // 本家: 非接地時のみ空気抵抗
            this.updateFallState();     // 本家: 非接地なら落下
            this.updateRotation();      // 本家: 坂でピッチ/ロール
            this.move(MoverType.SELF, this.getDeltaMovement());
            // movementrear currentposition (serverscript tick )
            this.field_70165_t = getX();
            this.field_70163_u = getY();
            this.field_70161_v = getZ();
            // speed sync (client script getSpeed for)
            this.publishSpeed();
        } else {
            updateWheelRotationInClient();
        }
    }

    // ===== original EntityVehicle (KaizPatchX) driving =====

    /** shouldUpdateMotion: only */
    protected boolean shouldUpdateMotion() {
        return this.onGround();
    }

    /** updateMotion: */
    protected void updateMotion(LivingEntity entity, float moveStrafe, float moveForward) {
        this.speed += moveForward * ACCELERATION;
        float f0 = -moveStrafe * YAW_COEFFICIENT;
        f0 *= this.speed / MAX_SPEED; // changeYawOnStopping=false (既定)
        f0 = Mth.clamp(f0, -MAX_YAW, MAX_YAW);
        this.setYRot(this.getYRot() + f0);

        this.speed = Mth.clamp(this.speed, -MAX_SPEED, MAX_SPEED);

        Vec3 vec = this.getMotionVec();
        this.setDeltaMovement(vec.x, this.getDeltaMovement().y, vec.z);
        if (moveForward == 0.0F) {
            this.speed *= FRICTION;
        }
        if (Math.abs(this.speed) < 0.001D) {
            this.speed = 0.0F;
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        }
    }

    /** getMotionVec: speed up = */
    protected Vec3 getMotionVec() {
        float f0 = 1.0F - (this.speed / MAX_SPEED);
        float f1 = this.yRotO + (Mth.wrapDegrees(this.getYRot() - this.yRotO) * f0);
        float yaw2 = (this.onGround() || this.isInWater()) ? f1 : this.getYRot();
        float rad = (float) Math.toRadians(yaw2);
        return new Vec3(-Mth.sin(rad) * this.speed, 0.0D, Mth.cos(rad) * this.speed);
    }

    /** applyPhysicalEffect: */
    protected void applyPhysicalEffect() {
        if (!this.shouldUpdateMotion()) {
            this.speed *= 0.9999D;
        }
    }

    /** updateFallState: */
    protected void updateFallState() {
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
        } else {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.05D, 0.0D));
        }
    }

    /** updateRotation: frontrearleftright blockheight from */
    protected void updateRotation() {
        float prevPitch = this.getXRot();
        float prevRoll = this.rotationRoll;
        float pitch = prevPitch;
        float roll = prevRoll;

        if (this.onGround() && (this.getDeltaMovement().x != 0.0D || this.getDeltaMovement().z != 0.0D)) {
            double hFront = this.getBlockHeight(this.getYRot());
            double hBack = this.getBlockHeight(this.getYRot() + 180.0F);
            double hLeft = this.getBlockHeight(this.getYRot() + 90.0F);
            double hRight = this.getBlockHeight(this.getYRot() - 90.0F);
            pitch = (float) Math.toDegrees(Math.atan2(hFront - hBack, this.getBbWidth()));
            roll = (float) Math.toDegrees(Math.atan2(hLeft - hRight, this.getBbWidth()));
        } else {
            pitch *= 0.75F;
            roll *= 0.75F;
        }

        if (Math.abs(pitch) < 0.01F) pitch = 0.0F;
        if (Math.abs(roll) < 0.01F) roll = 0.0F;

        this.setXRot(pitch);
        this.rotationRoll = roll;
    }

    /** getBlockHeight: blockup height */
    protected double getBlockHeight(float yaw) {
        float rad = (float) Math.toRadians(yaw);
        double r = this.getBbWidth() * 0.5D;
        int blockX = Mth.floor(this.getX() - Mth.sin(rad) * r);
        int blockZ = Mth.floor(this.getZ() + Mth.cos(rad) * r);
        int blockY = Mth.floor(this.getY()) + 1;
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(blockX, blockY, blockZ);
        for (; blockY > this.level().getMinBuildHeight(); --blockY) {
            net.minecraft.world.phys.shapes.VoxelShape shape =
                this.level().getBlockState(pos).getCollisionShape(this.level(), pos);
            if (!shape.isEmpty()) {
                return shape.bounds().maxY + blockY;
            }
            pos = pos.below();
        }
        return this.getY();
    }

    /** EntityVehicle.getSpeed (scriptcompatibility) */
    public float getSpeed() {
        return this.entityData.get(DATA_SPEED);
    }

    /** ★server false return */
    @Override
    public boolean isControlledByLocalInstance() {
        return false;
    }

    /** server : speed syncvalue */
    private void publishSpeed() {
        this.entityData.set(DATA_SPEED, this.speed);
    }

    // / wheel rotationangle update client only ( movement from )
    private void updateWheelRotationInClient() {
        this.prevWheelRotation = this.wheelRotation;
        Vec3 m = this.getDeltaMovement();
        double horizontal = Math.sqrt(m.x * m.x + m.z * m.z);
        // proceeddirection ( front ) inner forward/reverse
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot());
        double signed = (m.x * forward.x + m.z * forward.z) < 0 ? -horizontal : horizontal;
        if (WHEEL_RADIUS > 1.0E-5F) {
            this.wheelRotation += (float) (signed / WHEEL_RADIUS);
        }
    }
}
