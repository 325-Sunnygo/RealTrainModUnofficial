package jp.ngt.rtm.entity.ai;

import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;

/** 銃を持っている間だけ撃つ */
public class EntityAIRangedAttackWithItem extends RangedAttackGoal {
    private final EntityNPC npc;

    public EntityAIRangedAttackWithItem(EntityNPC npc, double speed, int minTime, int maxTime, float range) {
        super(npc, speed, minTime, maxTime, range);
        this.npc = npc;
    }

    @Override
    public boolean canUse() {
        return this.npc.getMainHandItem().getItem() instanceof ItemGun && super.canUse();
    }
}
