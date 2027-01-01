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

/** 車両に付く物 */
public abstract class EntityVehiclePart extends Entity {
    public static final EntityDataAccessor<Integer> DATA_VEHICLE =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> DATA_VEC_X =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_VEC_Y =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DATA_VEC_Z =
            SynchedEntityData.defineId(EntityVehiclePart.class, EntityDataSerializers.FLOAT);

    protected boolean isIndependent;
    private EntityVehicleBase<?> parent;
    private UUID unloadedParent;

    private long lastFollowTick;

    public EntityVehiclePart(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.lastFollowTick = level.getGameTime(); // 出現直後の猶予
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

    public abstract void onLoadVehicle();

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved() && !this.isOrphan();
    }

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
                this.discard();
            }
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    public void updatePartPos(EntityVehicleBase<?> vehicle) {
        this.lastFollowTick = this.level().getGameTime();
        Vec3 v3 = this.getPartVec();
        v3 = v3.rotateAroundZ(-vehicle.rotationRoll);
        v3 = v3.rotateAroundX(vehicle.getXRot());
        v3 = v3.rotateAroundY(vehicle.getYRot());
        this.setPos(vehicle.getX() + v3.getX(), vehicle.getY() + v3.getY(), vehicle.getZ() + v3.getZ());
    }

    @Override
    public void onPassengerTurned(net.minecraft.world.entity.Entity rider) {
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        if (vehicle != null) {
            this.updatePartPos(vehicle);
        }
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        this.registerToVehicle();
    }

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

    public int getVehicleId() {
        return this.entityData.get(DATA_VEHICLE);
    }

    public boolean isOrphan() {
        if (this.isIndependent) {
            return false; // 単独で置ける
        }
        if (this.unloadedParent != null) {
            return false; // 親を待つ
        }
        if (this.getVehicle() != null) {
            return false;
        }
        return this.level().getGameTime() - this.lastFollowTick > 40L;
    }

    public void setPartPos(float x, float y, float z) {
        this.entityData.set(DATA_VEC_X, x);
        this.entityData.set(DATA_VEC_Y, y);
        this.entityData.set(DATA_VEC_Z, z);
    }

    public Vec3 getPartVec() {
        return new Vec3(this.entityData.get(DATA_VEC_X), this.entityData.get(DATA_VEC_Y), this.entityData.get(DATA_VEC_Z));
    }

    public boolean needsUpdatePos = true;

    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        return vehicle == null ? null : vehicle.getPickResult();
    }

    public net.minecraft.world.item.ItemStack getPickedResult(Object target) {
        return this.getPickResult();
    }

    // 1.12.2
    public void syncData() {
    }

    /** 降りた人を車体の外へ出す */
    public void onDismount(Object rider) {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        if (vehicle != null) {
            vehicle.fixRiderPosOnDismount(rider, this);
        }
    }

}
