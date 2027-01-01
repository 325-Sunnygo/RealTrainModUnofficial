package jp.ngt.rtm.entity.npc;

/** 改札を通り抜ける */
public class NPCAIEnterStation extends NPCAISerachTurnstile {
    public static final double MAX_LEAVE_DISTANCE = 3.0D;

    private boolean passed;

    public NPCAIEnterStation(EntityNPC npc, float moveSpeed) {
        super(npc, moveSpeed);
    }

    @Override
    public boolean canUse() {
        this.passed = false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.passed) {
            return !this.npc.getNavigation().isDone();
        }
        boolean flag = super.canContinueToUse();
        if (!flag && this.openedTurnstile) {
            double x = this.targetBlockPos.getX() + 0.5D - this.npc.getX();
            double y = this.targetBlockPos.getY() - this.npc.getY();
            double z = this.targetBlockPos.getZ() + 0.5D - this.npc.getZ();
            for (double far = MAX_LEAVE_DISTANCE; far > 2.0D; far -= 0.25D) {
                this.path = this.npc.getNavigation().createPath(this.npc.getX() + x * far, this.npc.getY() + y * far, this.npc.getZ() + z * far, 1);
                if (this.path != null) {
                    this.passed = true;
                    this.start();
                    return true;
                }
            }
        }
        return flag;
    }
}
