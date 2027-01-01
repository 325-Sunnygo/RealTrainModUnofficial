package jp.ngt.rtm.entity.ai;

import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.npc.NPCAIEnterStation;
import jp.ngt.rtm.entity.npc.NPCAILeaveStation;
import jp.ngt.rtm.entity.npc.NPCAIRideTrain;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** 列車に乗って移動 */
public class EntityAITravelByTrain extends Goal {

    public static final int WAIT_COEFFICIENT = 20;
    public static final int TO_MINUTES = 400;

    private final EntityNPC npc;

    private final NPCAIEnterStation aiEnterStation;
    private final NPCAIRideTrain aiRideTrain;
    private final NPCAILeaveStation aiLeaveStation;

    private Goal activeTask;
    private int count;

    public EntityAITravelByTrain(EntityNPC npc, double moveSpeed) {
        this.npc = npc;
        this.aiEnterStation = new NPCAIEnterStation(npc, (float) moveSpeed);
        this.aiRideTrain = new NPCAIRideTrain(npc, (float) moveSpeed);
        this.aiLeaveStation = new NPCAILeaveStation(npc, (float) moveSpeed);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.count > 0) {
            --this.count;
            return false;
        }
        if (this.activeTask == null) {
            this.activeTask = this.aiEnterStation;
            if (this.npc.isPassenger()) {
                this.npc.stopRiding();
            }
        } else if (this.activeTask == this.aiRideTrain && this.npc.isPassenger()
                && this.npc.getVehicle() instanceof EntityFloor floor
                && floor.getVehicle() != null && floor.getVehicle().getSpeed() == 0.0F) {
            this.npc.stopRiding();
            if (this.npc.getRandom().nextInt(4) == 0) {
                this.activeTask = this.aiRideTrain;
            } else {
                this.activeTask = this.aiLeaveStation;
                this.aiRideTrain.targetTrain = null;
            }
        }
        return this.activeTask.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        boolean flag = this.activeTask.canContinueToUse();
        if (!flag) {
            if (this.activeTask == this.aiEnterStation) {
                if (this.aiEnterStation.openedTurnstile) {
                    this.activeTask = this.aiRideTrain;
                    if (this.activeTask.canUse()) {
                        this.activeTask.start();
                        return true;
                    }
                }
            } else if (this.activeTask == this.aiRideTrain) {
                if (this.npc.isPassenger()) {
                    this.count = (this.npc.getRandom().nextInt(WAIT_COEFFICIENT) + 1) * TO_MINUTES;
                    return false;
                }
            } else if (this.activeTask == this.aiLeaveStation) {
                this.count = (this.npc.getRandom().nextInt(WAIT_COEFFICIENT) + 1) * TO_MINUTES;
                this.activeTask = null;
                return false;
            }
        }
        return flag;
    }

    @Override
    public void start() {
        this.activeTask.start();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
