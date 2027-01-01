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
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.Level;

/** NPC */
public class EntityNPC extends TamableAnimal implements RangedAttackMob, jp.ngt.rtm.modelpack.IModelSelector {
    public static final EntityDataAccessor<String> MODEL_ID =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Boolean> USE_ITEM =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<String> MENU =
        SynchedEntityData.defineId(EntityNPC.class, EntityDataSerializers.STRING);

    public static final float MAX_HEALTH = 40.0F;
    public static final float FOLLOWING_RANGE = 64.0F;
    public static final float SPEED = 0.45F;
    public static final float ATTACK_POWER = 1.0F;

    public final InventoryNPC inventory = new InventoryNPC(this);
    private Role role = Role.MANNEQUIN;
    private boolean roleDirty = true;

    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.entity.ai.ScriptExecuterNPC();
    private int useItemCount;

    public EntityNPC(EntityType<? extends EntityNPC> type, Level level) {
        super(type, level);
    }

    public EntityNPC(Object world) {
        this(RTMEntities.NPC.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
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

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        NpcDefinition def = this.getDefinition();
        return def == null ? jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet("ModelNPC", "") : def.getModelSet();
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

    public void applyRole() {
        NpcDefinition def = this.getDefinition();
        this.role = Role.getRole(def == null ? "" : def.getRole());
        if (def != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(def.getHealth());
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(def.getSpeed());
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(def.getDamage());
        }
        this.setNoGravity(false);
        this.role.init(this);
    }

    public net.minecraft.world.entity.ai.goal.GoalSelector goals() {
        return this.goalSelector;
    }

    public net.minecraft.world.entity.ai.goal.GoalSelector targetGoals() {
        return this.targetSelector;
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
            this.scriptExecuter.execScript(this);
        }
    }

    /** 0 から数える */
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
            if (gun.gunType != ItemGun.GunType.razer_gun) {
                gun.shoot(this.level(), this, this.getBullet(gun.gunType));
            } else if (!jp.ngt.ngtlib.util.NGTUtil.isSMP()
                    || jp.ngt.ngtlib.util.PermissionManager.INSTANCE.hasPermissionInternal(this, jp.ngt.rtm.RTMCore.USE_RAZER)) {
                gun.shootRazer(this);
            }
        }
        ++this.useItemCount;
    }

    public EntityBullet getBullet(ItemGun.GunType type) {
        LivingEntity target = this.getTarget();
        return target == null ? new EntityBullet(this.level(), this, type.speed, type.bulletType)
            : new EntityBullet(this.level(), this, target, type.speed);
    }

    /** 銃を構えている間だけ */
    @Override
    public boolean isUsingItem() {
        return this.isAimingGun() || super.isUsingItem();
    }

    /** 手の物 */
    public ItemStack getHeldItem() {
        return this.getMainHandItem();
    }

    public void setUseItem(boolean use) {
        this.entityData.set(USE_ITEM, use);
    }

    /** 本家 isUsingItem */
    public boolean isAimingGun() {
        return this.entityData.get(USE_ITEM);
    }

    public int getItemUseCount() {
        return this.useItemCount;
    }

    /** 食べ物で回復 */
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

    @Override
    public void aiStep() {
        if (this.role == Role.MANNEQUIN || this.role == Role.MOTORMAN) {
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
        }
        super.aiStep();
    }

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

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        // 弾は updateUseItem が撃つ
        if (this.getMainHandItem().getItem() instanceof ItemGun) {
            this.entityData.set(USE_ITEM, true);
        }
    }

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
        this.role.onInventoryChanged(this);
    }

    /** 見始めた人へ今の状態を送る */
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
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack stack = this.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack);
                this.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        if (source.getEntity() instanceof Player player && !player.getAbilities().instabuild) {
            this.spawnAtLocation(this.getPickResult());
        }
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = new ItemStack(com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.NPC_ITEM.get());
        com.portofino.realtrainmodunofficial.item.NpcItem.setModelId(stack, this.getModelId());
        return stack;
    }

    public ItemStack getPickedResult(Object target) {
        return this.getPickResult();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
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
        return 0;
    }
}
