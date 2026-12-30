package jp.ngt.rtm.entity.npc;

import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcRegistry;
import jp.ngt.rtm.entity.EntityBullet;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.item.ItemGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.Level;

/** NPC jp.ngt.rtm.entity.npc.EntityNPC */
public class EntityNPC extends TamableAnimal implements RangedAttackMob, jp.ngt.rtm.modelpack.IModelSelector {
    private static final EntityDataAccessor<String> MODEL_ID =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> USE_ITEM =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.BOOLEAN);
    /** menu: (NBT string {list:[{item,price}...]} */
    private static final EntityDataAccessor<String> MENU =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.STRING);

    /** EntityNPC constant */
    public static final float MAX_HEALTH = 40.0F;
    public static final float FOLLOWING_RANGE = 64.0F;
    public static final float SPEED = 0.45F;
    public static final float ATTACK_POWER = 1.0F;

    public final InventoryNPC inventory = new InventoryNPC(this);
    private Role role = Role.MANNEQUIN;
    private boolean roleDirty = true;

    /** EntityNPC.executer: NPC 1 1 */
    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter();
    /** use tick ( useItemCount) */
    private int useItemCount;

    public EntityNPC(EntityType<? extends EntityNPC> type, Level level) {
        super(type, level);
    }

    public EntityNPC(Level level) {
        this(RTMEntities.NPC.get(), level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, MAX_HEALTH)
            .add(Attributes.FOLLOW_RANGE, FOLLOWING_RANGE)
            .add(Attributes.MOVEMENT_SPEED, SPEED)
            .add(Attributes.ATTACK_DAMAGE, ATTACK_POWER);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL_ID, "");
        builder.define(MENU, "");
        builder.define(USE_ITEM, false);
    }

    public String getMenu() {
        return this.entityData.get(MENU);
    }

    public void setMenu(String menu) {
        this.entityData.set(MENU, menu == null ? "" : menu);
    }

    // ───── model ─────

    public String getModelId() {
        return this.entityData.get(MODEL_ID);
    }

    public void setModelId(String id) {
        this.entityData.set(MODEL_ID, id == null ? "" : id);
        this.roleDirty = true;
    }

    public javax.script.ScriptEngine getServerScriptEngine() {
        return this.getModelSet().serverSE;
    }

    /** EntityNPC.getModelSet */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        NpcDefinition def = this.getDefinition();
        String key = "npc:" + (def == null ? "" : def.getId());
        return jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScriptOnlyModelSet(
                key,
                def == null ? "" : def.getId(),
                "ModelNPC",
                def == null ? null : def.getServerScriptPath(),
                null, null, def == null ? null : def.getButtonTexture());
    }

    public String getModelName() {
        NpcDefinition def = this.getDefinition();
        return def == null ? "" : def.getId();
    }

    public void setModelName(String name) {
        if (name != null && !name.isBlank()) {
            this.setModelId(name);
        }
    }

    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
            new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getModelName, this::getModelSet);

    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dataFormatterSet;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set = this.getModelSet();
        if (set != null && set != this.dataFormatterSet) {
            this.dataFormatterSet = set;
            set.dataFormatter.initDataMap(this.resourceState.getDataMap());
        }
        return this.resourceState;
    }

    public NpcDefinition getDefinition() {
        NpcDefinition def = NpcRegistry.getById(this.getModelId());
        return def != null ? def : NpcRegistry.getDefault();
    }

    public Role getRole() {
        return this.role;
    }

    /** Role.getRole(config.role) → Role.init(this) */
    public void applyRole() {
        NpcDefinition def = this.getDefinition();
        this.role = Role.byName(def == null ? "" : def.getRole());
        if (def != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(def.getHealth());
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(def.getSpeed());
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(def.getDamage());
        }
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setNoGravity(false);

        switch (this.role) {
            case PASSENGER -> {
                this.goalSelector.addGoal(1, new FloatGoal(this));
                // Legacy behavior.
                this.goalSelector.addGoal(2, new jp.ngt.rtm.entity.ai.EntityAITravelByTrain(this, 1.0D));
                this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, SPEED));
                this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 4.0F));
                this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
            }
            case ATTENDANT -> {
                this.goalSelector.addGoal(1, new FloatGoal(this));
                this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, SPEED));
                this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 4.0F));
                this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
            }
            case GUARD -> {
                this.goalSelector.addGoal(1, new FloatGoal(this));
                ItemStack held = this.getMainHandItem();
                if (held.getItem() instanceof ItemGun) {
                    // Legacy behavior.
                    this.goalSelector.addGoal(3, new RangedAttackGoal(this, SPEED * 1.5D, 20, 30, 20.0F));
                } else {
                    this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, SPEED));
                    this.goalSelector.addGoal(3, new MeleeAttackGoal(this, SPEED * 1.5D, true));
                }
                this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, SPEED));
                this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 4.0F));
                this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
                this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
                this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
                this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
                this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, true));
            }
            case SALESPERSON, BUYER -> {
                this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 4.0F));
                this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
            }
            case MANNEQUIN, MOTORMAN -> {
                // : AI original onLivingUpdate (= )
                this.setNoGravity(false);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.roleDirty) {
            this.roleDirty = false;
            this.applyRole();
        }
        this.updateUseItem();
        if (!this.level().isClientSide()) {
            this.healNPC();
            // Legacy behavior.
            this.scriptExecuter.execScript(this);
        }
    }

    /** 銃を構えている間の処理。プレイヤーと違い 0 から数え上げる。 */
    private void updateUseItem() {
        if (!this.entityData.get(USE_ITEM)) {
            this.useItemCount = 0;
            return;
        }
        ItemStack held = this.getMainHandItem();
        if (!(held.getItem() instanceof ItemGun gun) || this.useItemCount > gun.gunType.useDuration) {
            if (!this.level().isClientSide()) {
                this.entityData.set(USE_ITEM, false);
            }
            this.useItemCount = 0;
        } else if (!this.level().isClientSide() && held.getDamageValue() != held.getMaxDamage()
                && gun.firesAt(this.useItemCount)) {
            LivingEntity target = this.getTarget();
            gun.shoot(this.level(), this, target == null
                ? new EntityBullet(this.level(), this, gun.gunType.speed, gun.gunType.bulletType)
                : new EntityBullet(this.level(), this, target, gun.gunType.speed));
        }
        ++this.useItemCount;
    }

    /** 本家 isUsingItem */
    public boolean isAimingGun() {
        return this.entityData.get(USE_ITEM);
    }

    public int getItemUseCount() {
        return this.useItemCount;
    }

    /** 本家 healNPC: 持ち物の中の食べ物を食べて回復する */
    private void healNPC() {
        if (this.tickCount % 3 != 0 || this.getHealth() >= this.getMaxHealth()) {
            return;
        }
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            FoodProperties food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
            if (food != null) {
                this.heal(food.nutrition());
                this.inventory.removeItem(i, 1);
                return;
            }
        }
    }

    /** (: MANNEQUIN onLivingUpdate ) */
    @Override
    public void aiStep() {
        if (this.role == Role.MANNEQUIN || this.role == Role.MOTORMAN) {
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        }
        super.aiStep();
    }

    // ───── ─────

    /** attackEntityFrom: / outer */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && this.isOwnedBy(player)) {
            if (this.role == Role.MANNEQUIN && !player.getAbilities().instabuild) {
                return false;
            }
            amount = 10000.0F;
        }
        return super.hurt(source, amount);
    }

    /** attackEntityWithRangedAttack: */
    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        // 引き金を引くだけ。弾は updateUseItem が撃つ
        if (this.getMainHandItem().getItem() instanceof ItemGun) {
            this.entityData.set(USE_ITEM, true);
        }
    }

    // ───── ─────

    /** 本家 guiIdNPC */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide()) {
            player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (id, inv, p) -> new com.portofino.realtrainmodunofficial.menu.NpcMenu(id, inv, this),
                this.getName()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    public void onInventoryChanged() {
        this.roleDirty = true;
    }

    /** 今の色と DataMap を、この NPC を見始めたプレイヤーへ渡す */
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new com.portofino.realtrainmodunofficial.network.VehicleStatePayload(
                        this.getId(), this.getResourceState().writeToNBT(true)));
    }

    public boolean isMotorman() {
        return false;
    }

    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    public int[] getSelectorPos() {
        return this.getPos();
    }

    // ───── save ─────

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString("ModelId", this.getModelId());
        nbt.putString("Menu", this.getMenu());
        nbt.put("State", this.getResourceState().writeToNBT());
        nbt.put("Inventory", this.inventory.save(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.setModelId(nbt.getString("ModelId"));
        this.setMenu(nbt.getString("Menu"));
        this.getResourceState().readFromNBT(nbt.getCompound("State"));
        this.inventory.load(nbt.getList("Inventory", 10), this.registryAccess());
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        this.inventory.dropItems();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean hitByPlayer) {
        super.dropCustomDeathLoot(level, source, hitByPlayer);
        // Legacy behavior.
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack stack = this.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack);
                this.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        if (source.getEntity() instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack drop = new ItemStack(
                com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.NPC_ITEM.get());
            com.portofino.realtrainmodunofficial.item.NpcItem.setModelId(drop, this.getModelId());
            this.spawnAtLocation(drop);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;   // 本家 canDespawn=false
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    protected int getBaseExperienceReward() {
        return 0;   // 本家 getExperiencePoints=0
    }

    /** Role role string support */
    public enum Role {
        PASSENGER, ATTENDANT, MANNEQUIN, GUARD, MOTORMAN, SALESPERSON, BUYER;

        public static Role byName(String name) {
            if (name == null) {
                return MANNEQUIN;
            }
            for (Role role : values()) {
                if (role.name().equalsIgnoreCase(name)) {
                    return role;
                }
            }
            return MANNEQUIN;
        }
    }
}
