package jp.ngt.rtm.entity.vehicle;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.network.VehicleStatePayload;
import com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.VehicleConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

/** バニラの線路を走るトロッコ。後ろの車を引く (1.12.2) */
public class EntityTrolley extends Minecart implements IModelSelector {
    private static final EntityDataAccessor<String> DATA_VEHICLE_ID =
        SynchedEntityData.defineId(EntityTrolley.class, EntityDataSerializers.STRING);
    private static final double RANGE = 3.0D;

    private final ResourceState state = new ResourceState(this, this::getModelName, this::getModelSet);
    private ModelSetBase<?> formatted;

    public EntityTrolley(EntityType<? extends EntityTrolley> type, Level level) {
        super(type, level);
    }

    public EntityTrolley(Object world) {
        this(RealTrainModUnofficialEntities.TROLLEY.get(), BlockUtil.toLevel(world));
    }

    public boolean shouldRenderInPass(int pass) {
        return pass >= 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VEHICLE_ID, "");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        CompoundTag saved = this.getResourceState().writeToNBT();
        saved.putString("ResourceName", this.getVehicleId());
        tag.put("State", saved);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        CompoundTag saved = tag.getCompound("State");
        this.setModelName(saved.getString("ResourceName"));
        this.getResourceState().readFromNBT(saved);
    }

    public String getVehicleId() {
        return this.entityData.get(DATA_VEHICLE_ID);
    }

    public void setVehicleId(String id) {
        this.entityData.set(DATA_VEHICLE_ID, id);
    }

    @Override
    public String getModelType() {
        return VehicleConfig.TYPE;
    }

    @Override
    public String getModelName() {
        VehicleDefinition def = VehicleRegistry.getById(this.getVehicleId());
        return def == null ? "" : def.getDisplayName();
    }

    @Override
    public void setModelName(String name) {
        VehicleDefinition def = VehicleRegistry.getById(name);
        if (def == null) {
            def = VehicleRegistry.getAll().stream().filter(d -> name.equals(d.getDisplayName())).findFirst().orElse(null);
        }
        this.setVehicleId(def == null ? LegacyItemForms.carModel(CarItem.TROLLEY) : def.getId());
    }

    @Override
    public ModelSetBase<?> getModelSet() {
        return ModelPackManager.INSTANCE.getModelSet(VehicleConfig.TYPE, this.getVehicleId());
    }

    @Override
    public ResourceState getResourceState() {
        ModelSetBase<?> set = this.getModelSet();
        if (set != this.formatted) {
            this.formatted = set;
            set.dataFormatter.initDataMap(this.state.getDataMap());
        }
        return this.state;
    }

    @Override
    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    /** 見始めた人へ今の状態を送る */
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        PacketDistributor.sendToPlayer(player, new VehicleStatePayload(this.getId(), this.getResourceState().writeToNBT(true)));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.9D, 1.0D, 0.9D));
        Vec3 motion = vec(this.getDeltaMovement());
        // 止まっていれば引かない
        EntityTrolley nearest = motion.length() > 0.0D ? this.getNearestTrolley(motion) : null;
        if (nearest != null) {
            this.applyAttraction(nearest, motion);
        }
    }

    private static Vec3 vec(net.minecraft.world.phys.Vec3 vec) {
        return new Vec3(vec.x, vec.y, vec.z);
    }

    /** 進む向きの後ろで一番近い物 */
    private EntityTrolley getNearestTrolley(Vec3 motion) {
        EntityTrolley target = null;
        double distance = Double.MAX_VALUE;
        for (EntityTrolley other : this.level().getEntitiesOfClass(EntityTrolley.class, new AABB(this.getX() - RANGE, this.getY(), this.getZ() - RANGE,
                this.getX() + RANGE, this.getY() + RANGE, this.getZ() + RANGE), entity -> entity != this)) {
            Vec3 dif = vec(this.position().subtract(other.position()));
            if (Math.abs(NGTMath.toDegrees(motion.getAngle(dif))) <= 90.0D && dif.length() < distance) {
                target = other;
                distance = dif.length();
            }
        }
        return target;
    }

    private void applyAttraction(EntityTrolley other, Vec3 motion) {
        Vec3 dif = vec(this.position().subtract(other.position()));
        float connection = this.connectionDistance() + other.connectionDistance();
        double distance = dif.length();
        if (distance >= connection && distance <= connection * 1.5D) {
            Vec3 add = dif.multi(distance * motion.length() * 0.7D * (distance / connection));
            other.setDeltaMovement(other.getDeltaMovement().add(add.getX(), add.getY(), add.getZ()));
            other.hurtMarked = true;
        } else if (distance < connection * 0.9D) {
            other.setDeltaMovement(other.getDeltaMovement().scale(0.5D));
            other.hurtMarked = true;
        }
    }

    private float connectionDistance() {
        return this.getModelSet().getConfig() instanceof VehicleConfig config ? config.connectionDistance : 0.0F;
    }

    /** バニラの押し合い。離す力だけ 1/10 (本家 entityCollisionReduction) */
    @Override
    public void push(Entity entity) {
        if (this.level().isClientSide || entity.noPhysics || this.noPhysics || this.hasPassenger(entity)) {
            return;
        }
        double dx = entity.getX() - this.getX(), dz = entity.getZ() - this.getZ(), length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.01D) {
            return;
        }
        double push = Math.min(1.0D / length, 1.0D) / length * 0.1D * 0.1D * 0.5D;
        double px = dx * push, pz = dz * push;
        if (!(entity instanceof AbstractMinecart cart)) {
            this.push(-px, 0.0D, -pz);
            entity.push(px / 4.0D, 0.0D, pz / 4.0D);
            return;
        }
        double yaw = Math.toRadians(this.getYRot());
        if (Math.abs(dx * Math.cos(yaw) + dz * Math.sin(yaw)) / length < 0.8D) {
            return;
        }
        var mine = this.getDeltaMovement();
        var other = cart.getDeltaMovement();
        this.setDeltaMovement(mine.multiply(0.2D, 1.0D, 0.2D));
        if (cart.getMinecartType() == Type.FURNACE) {
            this.push(other.x - px, 0.0D, other.z - pz);
            cart.setDeltaMovement(other.multiply(0.95D, 1.0D, 0.95D));
        } else {
            double mx = (other.x + mine.x) / 2.0D, mz = (other.z + mine.z) / 2.0D;
            this.push(mx - px, 0.0D, mz - pz);
            cart.setDeltaMovement(other.multiply(0.2D, 1.0D, 0.2D));
            cart.push(mx + px, 0.0D, mz + pz);
        }
    }

    /** しゃがんで右クリックでモデル選択 */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return super.interact(player, hand);
        }
        if (this.level().isClientSide) {
            ClientHooks.openEntityModelSelectScreen(this);
        }
        return InteractionResult.SUCCESS;
    }

    /** 壊せる人が叩くと消える */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player player
                && PermissionManager.INSTANCE.hasPermission(player, RTMCore.EDIT_VEHICLE)) {
            this.discard();
            if (!player.getAbilities().instabuild) {
                this.spawnAtLocation(this.getPickResult(), 0.5F);
            }
        }
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return LegacyItemForms.stack(RealTrainModUnofficialItems.CAR_ITEM.get(), 1, CarItem.TROLLEY);
    }
}
