package jp.ngt.rtm.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** レール上の設置物 */
public abstract class EntityInstalledObject extends Entity
        implements jp.ngt.rtm.modelpack.IModelSelector,
                   net.neoforged.neoforge.entity.IEntityWithComplexSpawn {
    public static final EntityDataAccessor<String> DATA_MODEL_NAME =
        SynchedEntityData.defineId(EntityInstalledObject.class, EntityDataSerializers.STRING);

    private final jp.ngt.rtm.modelpack.state.ResourceState state;
    private final jp.ngt.rtm.modelpack.ScriptExecuter executer = new jp.ngt.rtm.modelpack.ScriptExecuter();

    public float rotationRoll;
    private boolean precisePositionSynced;
    private double precisePosX;
    private double precisePosY;
    private double precisePosZ;
    private boolean preciseRotationSynced;
    private float preciseRotationYaw;
    private float preciseRotationPitch;

    /** posX */
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    public float field_70177_z;
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    public jp.ngt.mccompat.PlayerCompat field_70153_n;

    protected EntityInstalledObject(EntityType<?> type, Level level) {
        super(type, level);
        this.state = new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getModelName, this::getModelSet);
        this.noCulling = true;
        this.setNoGravity(true);
    }

    protected abstract String getDefaultName();

    protected abstract void dropItems();

    public String getSubType() {
        return "";
    }

    protected net.minecraft.world.item.ItemStack getItem() {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override
    public net.minecraft.world.item.ItemStack getPickedResult(net.minecraft.world.phys.HitResult target) {
        net.minecraft.world.item.ItemStack stack = this.getItem();
        if (!stack.isEmpty()) {
            com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.setSelectedModelData(
                    stack, this.getModelId(), this.getResourceState().getDataMap().getArg());
        }
        return stack;
    }

    /** 光る所や透ける所があれば 2 回目も描く */
    public boolean shouldRenderInPass(int pass) {
        if (pass <= 0) {
            return pass == 0;
        }
        var model = this.getModelSet().getModelObject();
        return model != null && (model.light || model.alphaBlend);
    }

    // 1.12.2
    public void syncData() {
        this.updateResourceState();
    }

    public javax.script.ScriptEngine getServerScriptEngine() {
        return this.getModelSet().serverSE;
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def =
                com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getById(this.getModelId());
        return def == null ? jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet("ModelMachine", "") : def.getModelSet();
    }

    @Override
    public String getModelType() {
        return "ModelMachine";
    }

    @Override
    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    @Override
    public boolean closeGui(String modelName, Object state) {
        if (modelName != null && !modelName.isBlank()) {
            this.setModelName(modelName);
        }
        if (state instanceof jp.ngt.rtm.modelpack.state.ResourceState resourceState) {
            this.getResourceState().setArg(resourceState.getDataMap().getArg(), true);
            this.getResourceState().color = resourceState.color;
        }
        return true;
    }

    public jp.ngt.rtm.modelpack.ScriptExecuter getScriptExecuter() {
        return this.executer;
    }

    private com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition dataFormatterDefinition;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        var definition = com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getById(this.getModelId());
        if (definition != null && definition != this.dataFormatterDefinition) {
            this.dataFormatterDefinition = definition;
            definition.getDataFormatter().initDataMap(this.state.getDataMap());
        }
        return this.state;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_MODEL_NAME, this.getDefaultName());
    }

    public String getModelId() {
        String id = this.entityData.get(DATA_MODEL_NAME);
        if (id != null && !id.isEmpty() && id.indexOf(':') < 0) {
            for (var candidate : com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getAll()) {
                if (candidate.getBareName().equals(id) || candidate.getDisplayName().equals(id)) {
                    return candidate.getId();
                }
            }
        }
        return id;
    }

    public String getModelName() {
        String id = this.getModelId();
        int index = id.lastIndexOf(':');
        return index >= 0 ? id.substring(index + 1) : id;
    }

    public void setModelName(String name) {
        String value = name == null ? "" : name;
        if (value.isEmpty()) {
            this.entityData.set(DATA_MODEL_NAME, "");
            return;
        }
        var registry = com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.class;
        var def = com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getById(value);
        if (def == null) {
            for (var candidate : com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getAll()) {
                if (candidate.getBareName().equals(value)
                        || candidate.getDisplayName().equals(value)) {
                    def = candidate;
                    break;
                }
            }
        }
        this.entityData.set(DATA_MODEL_NAME, def == null ? value : def.getId());
    }

    public void refreshScriptFields() {
        this.field_70165_t = this.getX();
        this.field_70163_u = this.getY();
        this.field_70161_v = this.getZ();
        this.field_70177_z = this.getYRot();
        if (this.field_70170_p == null || this.field_70170_p.getLevel() != this.level()) {
            this.field_70170_p = new jp.ngt.mccompat.WorldCompat(this.level());
        }
        if (this.getFirstPassenger() instanceof Player player) {
            this.field_70153_n = jp.ngt.mccompat.PlayerCompat.of(player);
            this.field_70153_n.refresh();
        } else {
            this.field_70153_n = null;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        this.refreshScriptFields();
        this.executer.execScript(this);
    }

    @Override
    public void writeSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        CompoundTag tag = new CompoundTag();
        tag.putString("ModelName", this.getModelId());
        tag.put("State", this.getResourceState().writeToNBT(true));
        tag.putFloat("RotationRoll", this.rotationRoll);
        tag.putDouble("PositionX", this.getX());
        tag.putDouble("PositionY", this.getY());
        tag.putDouble("PositionZ", this.getZ());
        tag.putFloat("RotationYaw", this.getYRot());
        tag.putFloat("RotationPitch", this.getXRot());
        buffer.writeUtf(tag.toString());
    }

    @Override
    public void readSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        try {
            CompoundTag tag = net.minecraft.nbt.TagParser.parseTag(buffer.readUtf());
            this.readAdditionalSaveData(tag);
            this.setPos(tag.getDouble("PositionX"), tag.getDouble("PositionY"), tag.getDouble("PositionZ"));
            this.setRot(tag.getFloat("RotationYaw"), tag.getFloat("RotationPitch"));
        } catch (Exception ignored) {
        }
    }

    public double getPreciseRenderPosX() {
        return this.precisePositionSynced ? this.precisePosX : this.getX();
    }

    public double getPreciseRenderPosY() {
        return this.precisePositionSynced ? this.precisePosY : this.getY();
    }

    public double getPreciseRenderPosZ() {
        return this.precisePositionSynced ? this.precisePosZ : this.getZ();
    }

    public float getPreciseRenderYaw() {
        return this.preciseRotationSynced ? this.preciseRotationYaw : this.getYRot();
    }

    public float getPreciseRenderPitch() {
        return this.preciseRotationSynced ? this.preciseRotationPitch : this.getXRot();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        String name = tag.getString("ModelName");
        if (name.isEmpty()) {
            name = this.getDefaultName();
        }
        this.setModelName(name);
        this.getResourceState().readFromNBT(tag.getCompound("State"));
        this.rotationRoll = tag.getFloat("RotationRoll");
        this.precisePositionSynced = tag.contains("PositionX") && tag.contains("PositionY") && tag.contains("PositionZ");
        if (this.precisePositionSynced) {
            this.precisePosX = tag.getDouble("PositionX");
            this.precisePosY = tag.getDouble("PositionY");
            this.precisePosZ = tag.getDouble("PositionZ");
        }
        this.preciseRotationSynced = tag.contains("RotationYaw") && tag.contains("RotationPitch");
        if (this.preciseRotationSynced) {
            this.preciseRotationYaw = tag.getFloat("RotationYaw");
            this.preciseRotationPitch = tag.getFloat("RotationPitch");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("ModelName", this.getModelId());
        tag.put("State", this.getResourceState().writeToNBT());
        tag.putFloat("RotationRoll", this.rotationRoll);
        tag.putDouble("PositionX", this.getX());
        tag.putDouble("PositionY", this.getY());
        tag.putDouble("PositionZ", this.getZ());
        tag.putFloat("RotationYaw", this.getYRot());
        tag.putFloat("RotationPitch", this.getXRot());
    }

    @Override
    public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player,
                                                          net.minecraft.world.InteractionHand hand) {
        if (player != null && player.isShiftKeyDown()
                && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) {
            if (this.level().isClientSide()) {
                com.portofino.realtrainmodunofficial.ClientHooks.openEntityModelSelectScreen(this);
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved();
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void move(MoverType type, Vec3 pos) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerable() || this.isRemoved()) {
            return false;
        }
        if (source.getEntity() instanceof Player player) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    this.dropItems();
                }
                this.level().playSound(null, this.blockPosition(),
                        net.minecraft.sounds.SoundEvents.STONE_BREAK,
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
                this.discard();
            }
            return true;
        }
        return false;
    }
}
