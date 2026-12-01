package jp.ngt.rtm.entity.train.parts;

import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** jp.ngt.rtm.entity.train.parts.EntityVehiclePar */
public abstract class EntityVehiclePart extends Entity {
    private static final EntityDataAccessor<Integer> DATA_VEHICLE =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_VEC_X =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_VEC_Y =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_VEC_Z =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);

    /** true, train up false */
    protected boolean isIndependent;
    private EntityVehicleBase<?> parent;
    private UUID unloadedParent;

    /** last fromposition */
    private long lastFollowTick;

    public EntityVehiclePart(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.lastFollowTick = level.getGameTime();// spawn 直後を孤児扱いしないための猶予
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_VEHICLE, 0);
        builder.define(DATA_VEC_X, 0.0F);
        builder.define(DATA_VEC_Y, 0.0F);
        builder.define(DATA_VEC_Z, 0.0F);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("Independent", this.isIndependent);
        Vec3 v3 = this.getPartVec();
        nbt.putFloat("vecX", (float) v3.getX());
        nbt.putFloat("vecY", (float) v3.getY());
        nbt.putFloat("vecZ", (float) v3.getZ());
        if (this.getVehicle() != null) {
            UUID uuid = this.getVehicle().getUUID();
            nbt.putLong("trainUUID_Most", uuid.getMostSignificantBits());
            nbt.putLong("trainUUID_Least", uuid.getLeastSignificantBits());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.isIndependent = nbt.getBoolean("Independent");
        this.setPartPos(nbt.getFloat("vecX"), nbt.getFloat("vecY"), nbt.getFloat("vecZ"));
        if (nbt.contains("trainUUID_Most") && nbt.contains("trainUUID_Least")) {
            long l0 = nbt.getLong("trainUUID_Most");
            long l1 = nbt.getLong("trainUUID_Least");
            if (l0 != 0L || l1 != 0L) {
                this.unloadedParent = new UUID(l0, l1);
            }
        }
    }

    private boolean loadTrainFromUUID(UUID uuid) {
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity instanceof EntityVehicleBase<?> vehicle) {
                this.setVehicle(vehicle);
                this.onLoadVehicle();
                return true;
            }
        }
        return false;
    }

    /** EntityVehicleBase register ( from load only) */
    public abstract void onLoadVehicle();

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved() && !this.isOrphan();
    }

    /** to count tick … */
    @Override
    public boolean isPickable() {
        return !this.isRemoved() && !this.isOrphan();
    }

    @Override
    public void tick() {
        this.baseTick();

        if (!this.isIndependent) {
            if (this.unloadedParent != null && !this.level().isClientSide) {
                if (this.loadTrainFromUUID(this.unloadedParent)) {
                    this.unloadedParent = null;
                }
            }

            EntityVehicleBase<?> vehicle = this.getVehicle();
            if (vehicle != null) {
                this.updatePartPos(vehicle);
            } else if (!this.level().isClientSide && this.isOrphan()) {
                // vehicle check state ( )
                this.discard();
            }
        }
    }

    /** / world save set (slotPos) from … */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    /** position update ( : client position ) */
    public void updatePartPos(EntityVehicleBase<?> vehicle) {
        this.lastFollowTick = this.level().getGameTime();
        Vec3 v3 = this.getPartVec();
        v3 = v3.rotateAroundZ(-vehicle.rotationRoll);
        v3 = v3.rotateAroundX(vehicle.getXRot());
        v3 = v3.rotateAroundY(vehicle.getYRot());
        this.setPos(vehicle.getX() + v3.getX(), vehicle.getY() + v3.getY(), vehicle.getZ() + v3.getZ());
    }

    /** rotation */
    @Override
    public void onPassengerTurned(net.minecraft.world.entity.Entity rider) {
    }

    /** setPositionAndRotation2 coordinates */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        if (vehicle != null) {
            this.updatePartPos(vehicle);
        }
        // ★ coordinates
    }

    /** world add list register */
    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        this.registerToVehicle();
    }

    /** register ( only ) */
    protected void registerToVehicle() {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        if (vehicle != null && this instanceof EntityFloor floor) {
            vehicle.setFloor(floor);
        }
    }

    public void setVehicle(EntityVehicleBase<?> vehicle) {
        this.entityData.set(DATA_VEHICLE, vehicle.getId());
        this.parent = vehicle;
    }

    /** null return */
    public EntityVehicleBase<?> getVehicle() {
        if (this.parent == null || this.parent.isRemoved()) {
            this.parent = null;
            Entity entity = this.level().getEntity(this.entityData.get(DATA_VEHICLE));
            if (entity instanceof EntityVehicleBase<?> vehicle && !vehicle.isRemoved()) {
                this.parent = vehicle;
            }
        }
        return this.parent;
    }

    /** entity ID ( already ) */
    public int getVehicleId() {
        return this.entityData.get(DATA_VEHICLE);
    }

    /** world state */
    public boolean isOrphan() {
        if (this.isIndependent) {
            return false;// 設置型パーツは単独で存在してよい
        }
        if (this.unloadedParent != null) {
            return false;// セーブから復帰中。親を引き直すまで待つ
        }
        if (this.getVehicle() != null) {
            return false;
        }
        // ★ position
        return this.level().getGameTime() - this.lastFollowTick > 40L;
    }

    /** EntityTrain position save */
    public void setPartPos(float x, float y, float z) {
        this.entityData.set(DATA_VEC_X, x);
        this.entityData.set(DATA_VEC_Y, y);
        this.entityData.set(DATA_VEC_Z, z);
    }

    /** EntityTrain position get */
    public Vec3 getPartVec() {
        return new Vec3(this.entityData.get(DATA_VEC_X), this.entityData.get(DATA_VEC_Y), this.entityData.get(DATA_VEC_Z));
    }

    /** needsUpdatePos: tick position vehicle */
    public boolean needsUpdatePos = true;

}
