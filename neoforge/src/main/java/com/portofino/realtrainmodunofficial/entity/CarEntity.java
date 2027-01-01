package com.portofino.realtrainmodunofficial.entity;

import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.entity.vehicle.VehicleNGTO;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static com.portofino.realtrainmodunofficial.util.UnitConverter.*;

/** 自動車・スクリプト車両 */
public class CarEntity extends Entity implements jp.ngt.rtm.modelpack.IModelSelector {
    @Override
    public net.minecraft.world.phys.Vec3 getLightProbePosition(float partialTicks) {
        return new net.minecraft.world.phys.Vec3(
            this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ());
    }

    public static final EntityDataAccessor<String> DATA_VEHICLE_ID =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.STRING);

    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter();
    private jp.ngt.rtm.sound.SoundUpdaterVehicle soundUpdater;

    public jp.ngt.rtm.sound.SoundUpdaterVehicle getSoundUpdater() {
        if (this.soundUpdater == null) {
            this.soundUpdater = new jp.ngt.rtm.sound.SoundUpdaterVehicle(this);
        }
        return this.soundUpdater;
    }
    private boolean attemptedServerScriptLoad;
    private int lastPassengerSyncVehicleId = -1;

    /** rotationYaw */
    public float field_70177_z;
    /** rotationPitch */
    public float field_70125_A;
    /** ticksExisted */
    public int field_70173_aa;
    /** worldObj */
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    /** motionX */
    public double field_70159_w;
    public double field_70181_x;
    public double field_70179_y;
    /** riddenByEntity */
    public jp.ngt.mccompat.PlayerCompat field_70153_n;
    /** ridingEntity */
    public jp.ngt.mccompat.PlayerCompat field_70154_o;
    /** posX */
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    /** prevPosX */
    public double field_70169_q;
    public double field_70167_r;
    public double field_70166_s;

    public static final float WHEEL_RADIUS = cm2m(37.28034973144531f);

    /** 本家 VehicleConfig。パックが無ければ既定値 */
    private jp.ngt.rtm.modelpack.cfg.VehicleConfig config() {
        return this.getModelSet().getConfig() instanceof jp.ngt.rtm.modelpack.cfg.VehicleConfig config ? config
            : jp.ngt.rtm.modelpack.cfg.VehicleConfig.getDummy();
    }

    /** 走ると細かく揺れる */
    public float vibration;
    public float speed = 0.0f;
    public float wheelRotation = 0.0f;
    public float prevWheelRotation = 0.0f;
    public float rotationRoll = 0.0f;
    public float prevRotationRoll = 0.0f;

    public CarEntity(EntityType<? extends CarEntity> entityType, Level level) {
        super(entityType, level);
        this.field_70170_p=new jp.ngt.mccompat.WorldCompat(level);
        this.noCulling = true;
    }

    @Override
    public float maxUpStep() {
        return this.kind() == CarItem.CAR ? 2.0F : 0.5F;
    }

    /** CarItem の種類 */
    protected int kind() {
        return CarItem.kindOf(VehicleRegistry.getById(this.getVehicleId()));
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        if (tag.contains("VehicleId")) {
            setVehicleId(tag.getString("VehicleId"));
        }
        if (tag.contains("ScriptData")) {
            // 旧版の保存形式
            CompoundTag old = tag.getCompound("ScriptData");
            for (String key : old.getAllKeys()) {
                this.resourceState.getDataMap().putUntyped(key, old.getString(key));
            }
        }
        this.getResourceState().readFromNBT(tag.getCompound("State"));
        if (tag.contains("NGTO")) {
            this.setNGTO(VehicleNGTO.readFromNBT(tag.getCompound("NGTO"), false));
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putString("VehicleId", getVehicleId());
        tag.put("State", this.getResourceState().writeToNBT());
        if (this.getNGTO() != null) {
            tag.put("NGTO", this.getNGTO().writeToNBT());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        builder.define(DATA_VEHICLE_ID, "");
        builder.define(DATA_SPEED, 0.0F);
        builder.define(DATA_FORWARD, 0.0F);
        builder.define(DATA_STRAFE, 0.0F);
        builder.define(DATA_NGTO, new CompoundTag());
    }

    public static final EntityDataAccessor<Float> DATA_SPEED =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_FORWARD =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_STRAFE =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<CompoundTag> DATA_NGTO =
        SynchedEntityData.defineId(CarEntity.class, EntityDataSerializers.COMPOUND_TAG);

    /** 1.12.2: 前後と左右の入力。画面側は get で読む */
    public float accelerationForward;
    public float accelerationStrafe;
    private VehicleNGTO vngto;

    public float getAccelerationForward() {
        return this.entityData.get(DATA_FORWARD);
    }

    public void setAccelerationForward(float par1) {
        this.accelerationForward = par1;
        this.entityData.set(DATA_FORWARD, par1);
    }

    public float getAccelerationStrafe() {
        return this.entityData.get(DATA_STRAFE);
    }

    public void setAccelerationStrafe(float par1) {
        this.accelerationStrafe = par1;
        this.entityData.set(DATA_STRAFE, par1);
    }

    /** 1.12.2: モデルの代わりに載せた NGTO。無ければ null */
    public VehicleNGTO getNGTO() {
        if (this.vngto == null && !this.entityData.get(DATA_NGTO).isEmpty()) {
            this.vngto = VehicleNGTO.readFromNBT(this.entityData.get(DATA_NGTO), false);
        }
        return this.vngto;
    }

    public void setNGTO(VehicleNGTO obj) {
        this.vngto = obj;
        this.entityData.set(DATA_NGTO, obj == null ? new CompoundTag() : obj.writeToNBT());
    }

    /** 乗る人の、車両から見た位置 */
    public jp.ngt.ngtlib.math.Vec3 getRiderPos(Object passenger) {
        VehicleNGTO obj = this.getNGTO();
        if (obj != null) {
            return new jp.ngt.ngtlib.math.Vec3(obj.riderPosX * obj.scale, obj.riderPosY * obj.scale, obj.riderPosZ * obj.scale);
        }
        float[] pos = this.config().getPlayerPos()[0];
        return new jp.ngt.ngtlib.math.Vec3(pos[0], pos[1], pos[2]);
    }

    public void onVehicleUpdate() {
        this.tick();
    }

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

    /** 大きさはモデルの設定 (本家 onModelChanged) */
    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull net.minecraft.world.entity.Pose pose) {
        float[] size = this.config().getSize();
        return size == null || size.length < 2 ? super.getDimensions(pose) : EntityDimensions.scalable(size[0], size[1]);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_VEHICLE_ID.equals(key)) {
            this.refreshDimensions();
            if (this.level().isClientSide()) com.portofino.realtrainmodunofficial.ClientHooks.warmModel(
                com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(this.entityData.get(DATA_VEHICLE_ID)));
        }
        if (DATA_NGTO.equals(key) && this.level().isClientSide()) this.vngto = null;
    }

    /** 見始めた人へ今の状態を送る */
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
            new com.portofino.realtrainmodunofficial.network.VehicleStatePayload(
                this.getId(), this.getResourceState().writeToNBT(true)));
    }

    private void ensureServerScriptLoaded() {
        if (attemptedServerScriptLoad) return;
        attemptedServerScriptLoad = true;
        this.getModelSet();
    }

    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
        new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getScriptResourceName, this::getModelSet);

    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dataFormatterSet;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set = this.getModelSet();
        if (set != null && set != this.dataFormatterSet) {
            this.dataFormatterSet = set;
            set.dataFormatter.initDataMap(this.resourceState.getDataMap());
        }
        return this.resourceState;
    }

    private String getScriptResourceName() {
        VehicleDefinition def = VehicleRegistry.getById(this.getVehicleId());
        if (def == null) {
            return "";
        }
        String name = def.getDisplayName();
        return name == null ? "" : name;
    }

    /** getPassengers */
    public java.util.List<Entity> func_184188_bt() {
        return this.getPassengers();
    }
    /** getRidingEntity */
    public Entity func_184187_bx() {
        return this.getVehicle();
    }
    /** dismountRidingEntity */
    public void func_184210_p() {
        this.stopRiding();
    }
    /** getEntityId */
    public int func_145782_y() {
        return this.getId();
    }
    /** setDead */
    public void func_70106_y() {
        this.discard();
    }
    /** setPosition */
    public void func_70107_b(double x, double y, double z) {
        this.setPos(x, y, z);
    }
    /** mountEntity */
    public void func_70078_a(Object target) {
        if (target == null) {
            this.stopRiding();
            return;
        }
        Entity e = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(target);
        if (e == null) {
            return;
        }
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
        this.ejectPassengers();
        boolean ok = this.startRiding(e, true);
        if (ok && e instanceof net.minecraft.server.level.ServerPlayer sp) {
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(sp));
        }
    }

    /** しゃがんで右クリックでモデル選択、それ以外は乗る (本家) */
    @Override
    public @NotNull InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (this.level().isClientSide()) {
                com.portofino.realtrainmodunofficial.ClientHooks.openEntityModelSelectScreen(this);
            }
            return InteractionResult.SUCCESS;
        }
        Entity rider = this.getFirstPassenger();
        if (rider == null || !(rider instanceof Player) || rider == player) {
            if (!this.level().isClientSide()) {
                player.startRiding(this, true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** 乗れるのは 1 人 (本家) */
    @Override
    protected boolean canAddPassenger(@NotNull Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
    }

    /** playerPos[0] を傾きと向きで回した所 */
    @Override
    @NotNull
    protected Vec3 getPassengerAttachmentPoint(@NotNull Entity passenger, @NotNull EntityDimensions dimensions, float partialTick) {
        jp.ngt.ngtlib.math.Vec3 vec = this.getRiderPos(passenger).add(0.0D, this.vibration, 0.0D)
            .rotateAroundZ(-this.rotationRoll).rotateAroundX(this.getXRot()).rotateAroundY(this.getYRot());
        return new Vec3(vec.getX(), vec.getY(), vec.getZ());
    }

    @Override
    public boolean canCollideWith(@NotNull Entity entity) {
        // 押せる物とはぶつからない (本家 getCollisionBox)
        return !entity.isPushable();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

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
                float strength = (float) (dxz / this.config().getMaxSpeed(this.onGround()));
                if (strength > 0.5F) {
                    entity.hurt(this.damageSources().thorns(this), strength);
                }
            }
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** 壊せる人が叩くと消える。クリエイティブ以外はアイテムを落とす (本家) */
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player player && jp.ngt.ngtlib.util.PermissionManager.INSTANCE
                .hasPermission(player, jp.ngt.rtm.RTMCore.EDIT_VEHICLE)) {
            if (!player.getAbilities().instabuild) {
                this.spawnAtLocation(jp.ngt.mccompat.LegacyItemForms.stack(RealTrainModUnofficialItems.CAR_ITEM.get(), 1, this.kind()), 0.5F);
            }
            this.discard();
        }
        return true;
    }

    @Override
    @NotNull
    public Packet<ClientGamePacketListener> getAddEntityPacket(@NotNull ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.getSoundUpdater().update();
        }

        this.field_70177_z = getYRot();
        this.field_70125_A = getXRot();
        this.field_70173_aa = this.tickCount;
        this.field_70165_t = getX();
        this.field_70163_u = getY();
        this.field_70161_v = getZ();
        this.field_70142_S = this.xOld;
        this.field_70137_T = this.yOld;
        this.field_70136_U = this.zOld;
        this.field_70169_q = this.xOld;
        this.field_70167_r = this.yOld;
        this.field_70166_s = this.zOld;
        if (this.field_70170_p == null || this.field_70170_p.getLevel() != this.level()) {
            this.field_70170_p = new jp.ngt.mccompat.WorldCompat(this.level());
        }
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

        if (this.getVehicle() != null && this.getVehicle().level() != this.level()) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 別レベルの乗り物に騎乗していたため降車させました: self={} vehicle={}",
                this.level().getClass().getSimpleName(), this.getVehicle().level().getClass().getSimpleName());
            this.stopRiding();
        }

        if (!this.level().isClientSide()) {
            ensureServerScriptLoaded();
            if (this.getModelSet().serverSE != null) {
                net.minecraft.world.phys.Vec3 before = this.getDeltaMovement();
                this.field_70159_w = before.x;
                this.field_70181_x = before.y;
                this.field_70179_y = before.z;

                this.scriptExecuter.execScript(this);

                this.setYRot(this.field_70177_z);
                this.setXRot(this.field_70125_A);
                this.yRotO = this.field_70177_z;
                this.xRotO = this.field_70125_A;

                double mx = this.field_70159_w;
                double my = this.field_70181_x;
                double mz = this.field_70179_y;
                if (Double.isFinite(mx) && Double.isFinite(my) && Double.isFinite(mz)
                        && (mx != before.x || my != before.y || mz != before.z)) {
                    this.setDeltaMovement(mx, my, mz);
                }
            }
        }

        @SuppressWarnings("resource") final var level = this.level();

        this.prevRotationRoll = this.rotationRoll;

        if (!level.isClientSide) {
            if (this.disableUnmount() && this.getControllingPassenger() instanceof Player rider) {
                rider.setShiftKeyDown(false);
            }
            // 本家 EntityVehicle と同じ順番
            this.updateFallState();
            if (this.shouldUpdateMotion() && this.getControllingPassenger() instanceof LivingEntity living) {
                this.updateMotion(living, living.xxa, living.zza);
            } else {
                this.controller.onUpdate(this);
            }
            if (this.getFirstPassenger() == null && !this.controller.isActive() && (this.accelerationForward != 0.0F || this.accelerationStrafe != 0.0F)) {
                this.setAccelerationForward(0.0F);
                this.setAccelerationStrafe(0.0F);
            }
            this.applyPhysicalEffect();
            this.updateMovement();
            this.field_70165_t = getX();
            this.field_70163_u = getY();
            this.field_70161_v = getZ();
            this.updateVibration();
            this.publishSpeed();
            this.updateRotation();
        } else {
            updateWheelRotationInClient();
        }
    }

    protected void updateMovement() {
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    /** 船は水の上、飛行機はいつでも操れる */
    protected boolean shouldUpdateMotion() {
        return switch (this.kind()) {
            case CarItem.SHIP -> this.isInWater();
            case CarItem.PLANE -> true;
            default -> this.onGround();
        };
    }

    /** 1.12.2: 無人の時に動かす */
    public final jp.ngt.rtm.entity.vehicle.VehicleController controller = new jp.ngt.rtm.entity.vehicle.VehicleController();

    public void updateMotion(LivingEntity entity, float moveStrafe, float moveForward) {
        this.setAccelerationForward(moveForward);
        this.setAccelerationStrafe(moveStrafe);
        var cfg = this.config();
        boolean ground = this.onGround();
        int kind = this.kind();
        if (kind == CarItem.PLANE) {
            this.fly(cfg, ground, moveStrafe, moveForward);
            return;
        }
        this.speed += moveForward * cfg.getAcceleration(ground);
        float maxSpeed = cfg.getMaxSpeed(ground);
        float turn = moveStrafe * cfg.getYawCoefficient(ground);
        turn *= cfg.changeYawOnStopping ? (this.speed >= 0.0F ? 1.0F : -1.0F) : this.speed / maxSpeed;
        float maxYaw = cfg.getMaxYaw(ground);
        this.setYRot(this.getYRot() + Mth.clamp(turn, -maxYaw, maxYaw));
        this.speed = Mth.clamp(this.speed, -maxSpeed, maxSpeed);

        Vec3 vec = this.getMotionVec();
        this.setDeltaMovement(vec.x, this.getDeltaMovement().y, vec.z);
        if (moveForward == 0.0F) {
            this.speed *= cfg.getFriction(ground);
        }
        if (Math.abs(this.speed) < 0.001D) {
            this.speed = 0.0F;
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        }
        if (kind == CarItem.SHIP && this.speed > 0.0F && this.isInWater()) {
            this.rotationRoll = moveStrafe * (this.speed / maxSpeed) * -5.0F;
        }
    }

    /** 飛行機。遅いほど落ちる */
    private void fly(jp.ngt.rtm.modelpack.cfg.VehicleConfig cfg, boolean ground, float moveStrafe, float moveForward) {
        this.speed += moveForward * cfg.getAcceleration(ground);
        float maxSpeed = cfg.getMaxSpeed(ground), maxYaw = cfg.getMaxYaw(ground);
        float turn = (moveStrafe + 0.02F) * cfg.getYawCoefficient(ground) * (cfg.changeYawOnStopping ? 1.0F : this.speed / maxSpeed);
        this.setYRot(this.getYRot() + Mth.clamp(turn, -maxYaw, maxYaw));
        this.speed = Mth.clamp(this.speed, 0.0F, maxSpeed);

        Vec3 vec = this.getMotionVec();
        this.setDeltaMovement(vec.x, vec.y - 0.05D * (1.0D - this.speed / maxSpeed), vec.z);
        if (moveForward == 0.0F) {
            this.speed *= cfg.getFriction(ground);
        }
        if (this.speed < 0.001F) {
            this.speed = 0.0F;
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        }
        this.rotationRoll = this.speed > 0.0F && !ground ? moveStrafe * (this.speed / maxSpeed) * -cfg.getRollCoefficient(ground) : this.rotationRoll * 0.75F;
        if (Math.abs(this.rotationRoll) < 0.01F) {
            this.rotationRoll = 0.0F;
        }
    }

    /** 飛んでいる間は降りられない */
    public boolean disableUnmount() {
        return this.kind() == CarItem.PLANE && !this.onGround() && this.getSpeed() > 0.0F;
    }

    /** 速いほど前の向きへ滑る。向きは本家と同じ数え方 */
    protected Vec3 getMotionVec() {
        if (this.kind() == CarItem.PLANE && !this.isInWater() && !(this.onGround() && this.getXRot() < 0.0F)) {
            float pitch = (float) Math.toRadians(this.getXRot()), heading = (float) Math.toRadians(this.getYRot());
            double flat = Mth.cos(pitch) * this.speed;
            return new Vec3(Mth.sin(heading) * flat, Mth.sin(pitch) * this.speed, Mth.cos(heading) * flat);
        }
        float slip = 1.0F - this.speed / this.config().getMaxSpeed(this.onGround());
        float yaw = this.onGround() || this.isInWater() ? this.yRotO + Mth.wrapDegrees(this.getYRot() - this.yRotO) * slip : this.getYRot();
        float rad = (float) Math.toRadians(yaw);
        return new Vec3(Mth.sin(rad) * this.speed, 0.0D, Mth.cos(rad) * this.speed);
    }

    /** 空中だけ弱まる */
    protected void applyPhysicalEffect() {
        if (!this.shouldUpdateMotion()) {
            this.speed *= 0.9999D;
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * 0.9900000095367432D, motion.y * 0.949999988079071D, motion.z * 0.9900000095367432D);
        }
    }

    protected void updateFallState() {
        int kind = this.kind();
        if (kind == CarItem.PLANE && this.speed != 0.0F) {
            return;
        }
        if (kind == CarItem.SHIP && (this.isInWater() || this.onGround())) {
            // 水面より下なら浮かぶ
            var box = this.getBoundingBox();
            boolean sunk = this.level().getBlockStates(new net.minecraft.world.phys.AABB(box.minX, box.minY + 0.0625D, box.minZ, box.maxX, box.maxY, box.maxZ))
                .anyMatch(state -> state.getFluidState().is(net.minecraft.tags.FluidTags.WATER));
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, sunk ? motion.y + 0.05D : 0.0D, motion.z);
            return;
        }
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
        } else {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.05D, 0.0D));
        }
    }

    protected void updateVibration() {
        Vec3 motion = this.getDeltaMovement();
        this.vibration = this.vibration > 0.0F ? 0.0F : motion.x * motion.x + motion.z * motion.z > 0.0D ? 0.025F : 0.01F;
    }

    protected void updateRotation() {
        if (this.kind() == CarItem.PLANE) {
            float held = this.getXRot() * 0.99F;
            this.setXRot(Math.abs(held) < 0.01F ? 0.0F : held);
            return;
        }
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

    /** 足元から見た地面の高さ。上 8 から下へ 16 ブロック探す (本家) */
    protected double getBlockHeight(float yaw) {
        float rad = (float) Math.toRadians(yaw);
        double r = this.getBbWidth() * 0.5D;
        int blockX = Mth.floor(this.getX() + Mth.sin(rad) * r);
        int blockZ = Mth.floor(this.getZ() + Mth.cos(rad) * r);
        var pos = new net.minecraft.core.BlockPos.MutableBlockPos(blockX, Mth.floor(this.getY()) + 8, blockZ);
        for (int i = 0; i < 16 && !this.level().getBlockState(pos).isFaceSturdy(this.level(), pos, net.minecraft.core.Direction.UP); i++) {
            pos.move(net.minecraft.core.Direction.DOWN);
        }
        var shape = this.level().getBlockState(pos).getCollisionShape(this.level(), pos);
        return shape.isEmpty() ? 0.0D : shape.max(net.minecraft.core.Direction.Axis.Y) + pos.getY() - this.getY();
    }

    public float getSpeed() {
        return this.entityData.get(DATA_SPEED);
    }

    @Override
    public boolean isControlledByLocalInstance() {
        return false;
    }

    private void publishSpeed() {
        this.entityData.set(DATA_SPEED, this.speed);
    }

    private void updateWheelRotationInClient() {
        this.prevWheelRotation = this.wheelRotation;
        Vec3 m = this.getDeltaMovement();
        double horizontal = Math.sqrt(m.x * m.x + m.z * m.z);
        float rad = (float) Math.toRadians(this.getYRot());
        double signed = m.x * Mth.sin(rad) + m.z * Mth.cos(rad) < 0 ? -horizontal : horizontal;
        if (WHEEL_RADIUS > 1.0E-5F) {
            this.wheelRotation += (float) (signed / WHEEL_RADIUS);
            this.wheelRotationL = this.wheelRotationR = this.wheelRotation;
        }
    }

    public static final int MAX_SEAT_ROTATION = 45;
    public static final int MAX_DOOR_MOVE = 60;
    public static final int MAX_PANTOGRAPH_MOVE = 40;

    /** 座席は前向きのまま */
    public int seatRotation = -MAX_SEAT_ROTATION;
    public int rollsignAnimation;
    public int rollsignV;
    public int doorMoveL;
    public int doorMoveR;
    public int pantograph_F;
    public int pantograph_B;
    public float wheelRotationL;
    public float wheelRotationR;

    /** 引数なしにするとフィールドが読めなくなる */
    public float getSeatRotation(Object... unused) {
        return (float) this.seatRotation / (float) MAX_SEAT_ROTATION;
    }

    public float getRollsignAnimation() {
        return (float) this.rollsignAnimation / 16.0F;
    }

    public void setRollsignAnimation(int par1) {
        this.rollsignV = par1 * 16;
    }

    /** 1.12.2: DataMap に種類の名前で持つ */
    public byte getVehicleState(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type) {
        if (type == null) {
            return 0;
        }
        int value = this.getResourceState().getDataMap().getInt(type.getLegacyName());
        return (byte) net.minecraft.util.Mth.clamp(value, type.min, type.max);
    }

    public void setVehicleState(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type, byte data) {
        if (type != null) {
            this.getResourceState().getDataMap().setInt(type.getLegacyName(),
                net.minecraft.util.Mth.clamp(data, type.min, type.max), 3);
        }
    }

    public void syncVehicleState(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type, byte data) {
        this.setVehicleState(type, data);
    }

    public byte getTrainStateData(int id) {
        return this.getVehicleState(jp.ngt.rtm.entity.train.util.TrainState.getStateType(id));
    }

    public void setTrainStateData(int id, byte data) {
        this.setVehicleState(jp.ngt.rtm.entity.train.util.TrainState.getStateType(id), data);
    }

    /** 編成は組まない */
    public jp.ngt.rtm.entity.train.util.Formation getFormation() {
        return null;
    }

    public void setSpeed(float par1) {
        this.speed = par1;
        if (!this.level().isClientSide) {
            this.publishSpeed();
        }
    }

    public float getVehicleSpeed() {
        return this.getSpeed();
    }

    public float getRoll() {
        return this.rotationRoll;
    }

    public void setRoll(float par1) {
        this.rotationRoll = par1;
    }

    public void setRollAndSpeed(float speed, float roll) {
        this.rotationRoll = roll;
    }

    public float getMoveDir() {
        return 1.0F;
    }

    public float getVehicleYOffset() {
        return 0.0F;
    }

    public boolean isOnGround() {
        return this.onGround();
    }

    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    public int[] getSelectorPos() {
        return this.getPos();
    }

    public String getDefaultName() {
        return CarItem.DEFAULT_MODELS[this.kind()];
    }

    public String getSubType() {
        VehicleDefinition def = VehicleRegistry.getById(this.getVehicleId());
        return def == null ? "" : def.getVehicleType();
    }

    public boolean shouldUseInteriorLight() {
        return jp.ngt.ngtlib.util.NGTUtil.getLightValue(this.level(), net.minecraft.util.Mth.floor(this.getX()),
            net.minecraft.util.Mth.floor(this.getY() + 0.5D), net.minecraft.util.Mth.floor(this.getZ())) < 7;
    }

    /** 機首の上げ下げ */
    public void setUpDown(int direction) {
        if (this.kind() != CarItem.PLANE || this.speed <= 0.0F || direction == 0) {
            return;
        }
        var cfg = this.config();
        boolean ground = this.onGround();
        float pitch = this.getXRot() + cfg.getPitchCoefficient(ground) * direction * (this.speed / cfg.getMaxSpeed(ground));
        this.setXRot(ground && pitch < 1.0F ? 0.0F : pitch);
    }
}
