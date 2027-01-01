package jp.ngt.mccompat.entity;

import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;

/** EntityAIControlledByPlayer。にんじん棒で乗る豚 */
public final class PigControl {
    private final Pig pig;
    private long until;

    public PigControl(Pig pig) { this(pig, 0.3F); }

    public PigControl(Pig pig, float speed) { this.pig = pig; }

    /** boostSpeed, isSpeedBoosted, isControlledByPlayer */
    public void func_82632_g() {
        if (this.pig.boost()) this.until = this.pig.level().getGameTime() + 140;
    }
    public boolean func_82634_f() { return this.pig.level().getGameTime() < this.until; }
    public boolean func_82633_h() { return this.pig.getControllingPassenger() instanceof Player; }
}
