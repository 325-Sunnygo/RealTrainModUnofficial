package jp.ngt.rtm.entity.train.parts;

import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 座席 */
public class EntityFloor extends EntityVehiclePart {
    public static final EntityDataAccessor<Byte> DATA_SEAT_TYPE =
            SynchedEntityData.defineId(EntityFloor.class, EntityDataSerializers.BYTE);

    public EntityFloor(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityFloor(Object world) {
        this(jp.ngt.rtm.entity.RTMEntities.FLOOR.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    public EntityFloor(Object world, EntityVehicleBase<?> vehicle, float[] pos, byte seatType) {
        this(world);
        this.setVehicle(vehicle);
        this.setPartPos(pos[0], pos[1], pos[2]);
        this.updatePartPos(vehicle);
        this.setSeatType(seatType);
    }

    /** 座面のある席だけ描く */
    public boolean shouldRenderInPass(int pass) {
        return pass == 0 && (this.getVehicle() == null || this.getSeatType() == 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SEAT_TYPE, (byte) 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setSeatType(nbt.getByte("seatType"));
        super.readAdditionalSaveData(nbt);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putByte("seatType", this.getSeatType());
        super.addAdditionalSaveData(nbt);
    }

    @Override
    public void onLoadVehicle() {
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isOrphan()) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.registerToVehicle();
        if (!this.level().isClientSide && !this.getPassengers().isEmpty()) {
            for (Entity rider : new java.util.ArrayList<>(this.getPassengers())) {
                if (rider instanceof Player player && player.isShiftKeyDown()) {
                    player.stopRiding();
                }
            }
        }
    }

    private static final double HITBOX_LIFT = 0.55D;

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public void updatePartPos(EntityVehicleBase<?> vehicle) {
        super.updatePartPos(vehicle);
        this.setPos(this.getX(), this.getY() + HITBOX_LIFT, this.getZ());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.getSeatType() == 0 || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player.getMainHandItem().getItem() instanceof com.portofino.realtrainmodunofficial.item.CrowbarItem) {
            EntityVehicleBase<?> parentVehicle = this.getVehicle();
            if (parentVehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
                jp.ngt.rtm.entity.train.EntityBogie nearest = null;
                double best = 16.0D; // 4 ブロック以内
                for (int i = 0; i < 2; i++) {
                    jp.ngt.rtm.entity.train.EntityBogie bogie = train.getBogie(i);
                    if (bogie != null) {
                        double d = bogie.distanceToSqr(this.getX(), this.getY(), this.getZ());
                        if (d < best) {
                            best = d;
                            nearest = bogie;
                        }
                    }
                }
                if (nearest != null) {
                    return nearest.interact(player, hand);
                }
            }
            return InteractionResult.PASS;
        }
        EntityVehicleBase<?> vehicle = this.getVehicle();
        // 人以外が座っていれば降ろす
        Entity rider = vehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train ? train.getRider(this) : this.getFirstPassenger();
        if (rider instanceof Mob) {
            rider.stopRiding();
            return InteractionResult.CONSUME;
        }
        if (player.getMainHandItem().is(Items.LEAD) && this.seatLeashed(player)) {
            return InteractionResult.CONSUME;
        }
        if (vehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
            jp.ngt.ngtlib.math.Vec3 pv = this.getPartVec();
            if (train.mountToSeat(player, new float[]{(float) pv.getX(), (float) pv.getY(), (float) pv.getZ()})) {
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
        if (this.getPassengers().isEmpty()) {
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /** リードでつないだ生き物を座らせる */
    private boolean seatLeashed(Player player) {
        for (Mob mob : this.level().getEntitiesOfClass(Mob.class, new AABB(this.position(), this.position()).inflate(7.0D))) {
            if (mob.getLeashHolder() == player) {
                mob.dropLeash(true, true);
                jp.ngt.ngtlib.math.Vec3 pos = this.getPartVec();
                return this.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase train
                    ? train.mountEntityToSeat(mob, new float[]{(float) pos.getX(), (float) pos.getY(), (float) pos.getZ()})
                    : mob.startRiding(this, true);
            }
        }
        return false;
    }

    /** 乗っている席の種類。席でなければ -1 */
    public static int seatTypeOf(Entity rider) {
        Entity vehicle = rider.getVehicle();
        return vehicle instanceof EntityFloor floor ? floor.getSeatType()
            : vehicle instanceof jp.ngt.rtm.entity.train.EntityTrainBase train ? train.getSeatType(rider) : -1;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (this.hasPassenger(rider)) {
            move.accept(rider, this.getX(), this.getY() + this.getBbHeight() + 0.25D - 0.45D, this.getZ());
            EntityVehicleBase<?> vehicle = this.getVehicle();
            if (vehicle != null) {
                vehicle.turnRider(rider, false);
            }
        }
    }

    @Override
    public net.minecraft.world.phys.Vec3 getDismountLocationForPassenger(net.minecraft.world.entity.LivingEntity rider) {
        EntityVehicleBase<?> vehicle = this.getVehicle();
        float yaw = vehicle != null ? vehicle.getYRot() : this.getYRot();
        double side = 2.0D;
        double rad = Math.toRadians(yaw);
        double ox = Math.cos(rad) * side;
        double oz = -Math.sin(rad) * side;
        return new net.minecraft.world.phys.Vec3(this.getX() + ox, this.getY() + 1.0D, this.getZ() + oz);
    }

    public void setSeatType(byte par1) {
        this.entityData.set(DATA_SEAT_TYPE, par1);
    }

    public byte getSeatType() {
        return this.entityData.get(DATA_SEAT_TYPE);
    }
}
