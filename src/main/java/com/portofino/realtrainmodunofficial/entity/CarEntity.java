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
            // 前の版は値を文字列だけで保存していた
            CompoundTag old = tag.getCompound("ScriptData");
            for (String key : old.getAllKeys()) {
                this.resourceState.getDataMap().putUntyped(key, old.getString(key));
            }
        }
        this.getResourceState().readFromNBT(tag.getCompound("State"));
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putString("VehicleId", getVehicleId());
        tag.put("State", this.getResourceState().writeToNBT());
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

    /** 今の色と DataMap を、この車を見始めたプレイヤーへ渡す */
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
        // Legacy behavior.
        this.getModelSet();
    }

    /** API: script from entity.getResourceState() */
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

    /** ResourceState.getResourceName returnmodel ( "Crus */
    private String getScriptResourceName() {
        VehicleDefinition def = VehicleRegistry.getById(this.getVehicleId());
        if (def == null) {
            return "";
        }
        String name = def.getDisplayName();
        return name == null ? "" : name;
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
        this.field_70165_t = getX();
        this.field_70163_u = getY();
        this.field_70161_v = getZ();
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
            this.wheelRotationL = this.wheelRotationR = this.wheelRotation;
        }
    }

    // ---- 本家 EntityVehicleBase / EntityVehicle の公開フィールドとメソッド ----

    public static final int MAX_SEAT_ROTATION = 45;
    public static final int MAX_DOOR_MOVE = 60;
    public static final int MAX_PANTOGRAPH_MOVE = 40;

    /** 本家 EntityVehicle は座席を前向きに固定する */
    public int seatRotation = -MAX_SEAT_ROTATION;
    public int rollsignAnimation;
    public int rollsignV;
    public int doorMoveL;
    public int doorMoveR;
    public int pantograph_F;
    public int pantograph_B;
    public float wheelRotationL;
    public float wheelRotationR;

    /** 引数無しにすると seatRotation フィールドがスクリプトから読めなくなる (EntityVehicleBase と同じ) */
    public float getSeatRotation(Object... unused) {
        return (float) this.seatRotation / (float) MAX_SEAT_ROTATION;
    }

    public float getRollsignAnimation() {
        return (float) this.rollsignAnimation / 16.0F;
    }

    public void setRollsignAnimation(int par1) {
        this.rollsignV = par1 * 16;
    }

    /** 1.12.2 本家は状態を DataMap に種類の名前で持つ */
    public byte getVehicleState(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type) {
        if (type == null) {
            return 0;
        }
        int value = this.getResourceState().getDataMap().getInt(stateKey(type));
        return (byte) net.minecraft.util.Mth.clamp(value, type.min, type.max);
    }

    public void setVehicleState(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type, byte data) {
        if (type != null) {
            this.getResourceState().getDataMap().setInt(stateKey(type),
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

    private static String stateKey(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType type) {
        return type == jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_TrainDir ? "Direction"
            : type == jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction ? "Role" : type.name().substring("State_".length());
    }

    /** 自動車は編成を組まない */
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
        return "CV33";
    }

    public boolean shouldUseInteriorLight() {
        return jp.ngt.ngtlib.util.NGTUtil.getLightValue(this.level(), net.minecraft.util.Mth.floor(this.getX()),
            net.minecraft.util.Mth.floor(this.getY() + 0.5D), net.minecraft.util.Mth.floor(this.getZ())) < 7;
    }

    public void setUpDown(int par1) {
    }
}
