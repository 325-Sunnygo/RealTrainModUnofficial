package jp.ngt.rtm.entity.npc;

import net.minecraft.world.entity.ai.goal.Goal;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

/** 止まっている列車の空いた席に座る */
public class NPCAIRideTrain extends Goal {
    private static final double MAX_RANGE = 32.0D;

    private final EntityNPC npc;
    private final float moveSpeed;
    private EntityFloor target;
    private Path path;
    public EntityVehicleBase<?> targetTrain;

    public NPCAIRideTrain(EntityNPC npc, float moveSpeed) {
        this.npc = npc;
        this.moveSpeed = moveSpeed;
    }

    @Override
    public boolean canUse() {
        return this.setTargetSeat();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.target == null || this.target.isRemoved() || this.targetTrain == null || this.targetTrain.getSpeed() != 0.0F
                || this.npc.distanceToSqr(this.targetTrain) > MAX_RANGE * MAX_RANGE) {
            return false;
        }
        if (this.npc.distanceToSqr(this.target) < 9.0D) {
            if (this.target.getFirstPassenger() == null) {
                this.npc.startRiding(this.target);
                return false;
            }
            return this.setTargetSeat();
        }
        return !this.npc.getNavigation().isDone();
    }

    private boolean setTargetSeat() {
        AABB area = new AABB(this.npc.getX() - MAX_RANGE, this.npc.getY() - 8.0D, this.npc.getZ() - MAX_RANGE,
            this.npc.getX() + MAX_RANGE, this.npc.getY() + 16.0D, this.npc.getZ() + MAX_RANGE);
        EntityFloor next = null;
        double distance = Double.MAX_VALUE;
        for (EntityFloor floor : this.npc.level().getEntitiesOfClass(EntityFloor.class, area)) {
            EntityVehicleBase<?> train = floor.getVehicle();
            if (train != null && train != this.targetTrain && train.getSpeed() == 0.0F && floor.getFirstPassenger() == null) {
                double square = this.npc.distanceToSqr(floor);
                if (square < distance) {
                    next = floor;
                    distance = square;
                }
            }
        }
        if (next == null) {
            return false;
        }
        this.path = this.npc.getNavigation().createPath(next, 1);
        if (this.path == null) {
            return false;
        }
        this.target = next;
        this.targetTrain = next.getVehicle();
        return true;
    }

    @Override
    public void start() {
        this.npc.getNavigation().moveTo(this.path, this.moveSpeed);
    }
}
