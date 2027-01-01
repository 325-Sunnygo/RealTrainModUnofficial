package jp.ngt.rtm.entity.npc;

import jp.ngt.rtm.entity.ai.EntityAIRangedAttackWithItem;
import jp.ngt.rtm.entity.ai.EntityAITravelByTrain;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** NPC の仕事 */
public class Role {
    private static final Map<String, Role> ROLES = new HashMap<>();

    public static final Role PASSENGER = new RolePassenger("passenger");
    public static final Role ATTENDANT = new RoleAttendant("attendant");
    public static final Role MANNEQUIN = new Role("mannequin");
    public static final Role GUARD = new RoleGuard("guard");
    public static final Role MOTORMAN = new Role("motorman");
    public static final Role SALESPERSON = new RoleSalesperson("salesperson");
    public static final Role BUYER = new RoleSalesperson("buyer");

    public Role(String name) {
        ROLES.put(name.toLowerCase(Locale.ROOT), this);
    }

    public static Role getRole(String name) {
        return name == null ? MANNEQUIN : ROLES.getOrDefault(name.toLowerCase(Locale.ROOT), MANNEQUIN);
    }

    /** 動きを入れ直す */
    public void init(EntityNPC entity) {
        entity.goals().removeAllGoals(goal -> true);
        entity.targetGoals().removeAllGoals(goal -> true);
        entity.getNavigation().stop();
        entity.setTarget(null);
    }

    public void onInventoryChanged(EntityNPC entity) {
    }

    public static class RolePassenger extends Role {
        public RolePassenger(String name) {
            super(name);
        }

        @Override
        public void init(EntityNPC entity) {
            super.init(entity);
            entity.goals().addGoal(1, new FloatGoal(entity));
            entity.goals().addGoal(2, new EntityAITravelByTrain(entity, 1.0D));
            entity.goals().addGoal(3, new WaterAvoidingRandomStrollGoal(entity, EntityNPC.SPEED));
            entity.goals().addGoal(4, new LookAtPlayerGoal(entity, Player.class, 4.0F));
            entity.goals().addGoal(5, new RandomLookAroundGoal(entity));
        }
    }

    public static class RoleAttendant extends Role {
        public RoleAttendant(String name) {
            super(name);
        }

        @Override
        public void init(EntityNPC entity) {
            super.init(entity);
            entity.goals().addGoal(1, new FloatGoal(entity));
            entity.goals().addGoal(3, new WaterAvoidingRandomStrollGoal(entity, EntityNPC.SPEED));
            entity.goals().addGoal(4, new LookAtPlayerGoal(entity, Player.class, 4.0F));
            entity.goals().addGoal(5, new RandomLookAroundGoal(entity));
        }
    }

    public static class RoleGuard extends Role {
        public RoleGuard(String name) {
            super(name);
        }

        @Override
        public void init(EntityNPC entity) {
            super.init(entity);
            entity.goals().addGoal(1, new FloatGoal(entity));
            this.onInventoryChanged(entity);
            entity.goals().addGoal(4, new WaterAvoidingRandomStrollGoal(entity, EntityNPC.SPEED));
            entity.goals().addGoal(5, new LookAtPlayerGoal(entity, Player.class, 4.0F));
            entity.goals().addGoal(6, new RandomLookAroundGoal(entity));
            entity.targetGoals().addGoal(1, new OwnerHurtByTargetGoal(entity));
            entity.targetGoals().addGoal(2, new OwnerHurtTargetGoal(entity));
            entity.targetGoals().addGoal(3, new HurtByTargetGoal(entity));
            entity.targetGoals().addGoal(4, new NearestAttackableTargetGoal<>(entity, Monster.class, true));
        }

        /** 持った物で戦い方を変える */
        @Override
        public void onInventoryChanged(EntityNPC entity) {
            entity.goals().removeAllGoals(goal -> goal instanceof EntityAIRangedAttackWithItem || goal instanceof LeapAtTargetGoal || goal instanceof MeleeAttackGoal);
            if (entity.getMainHandItem().getItem() instanceof ItemGun) {
                entity.goals().addGoal(3, new EntityAIRangedAttackWithItem(entity, EntityNPC.SPEED * 1.5D, 20, 30, 20.0F));
            } else {
                entity.goals().addGoal(2, new LeapAtTargetGoal(entity, EntityNPC.SPEED));
                entity.goals().addGoal(3, new MeleeAttackGoal(entity, EntityNPC.SPEED * 1.5D, true));
            }
        }
    }

    public static class RoleSalesperson extends Role {
        public RoleSalesperson(String name) {
            super(name);
        }

        @Override
        public void init(EntityNPC entity) {
            super.init(entity);
            entity.goals().addGoal(1, new LookAtPlayerGoal(entity, Player.class, 4.0F));
            entity.goals().addGoal(3, new RandomLookAroundGoal(entity));
        }
    }
}
