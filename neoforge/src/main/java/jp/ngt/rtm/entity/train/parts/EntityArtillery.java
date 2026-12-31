package jp.ngt.rtm.entity.train.parts;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import jp.ngt.rtm.entity.EntityBullet;
import jp.ngt.rtm.entity.RTMEntities;
import jp.ngt.rtm.item.ItemAmmunition;
import jp.ngt.rtm.item.ItemAmmunition.BulletType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 火砲。装填は 1 発だけ */
public class EntityArtillery extends EntityCargoWithModel {
    private static final EntityDataAccessor<Float> BARREL_YAW =
        SynchedEntityData.defineId(EntityArtillery.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BARREL_PITCH =
        SynchedEntityData.defineId(EntityArtillery.class, EntityDataSerializers.FLOAT);
    /** -1 は空 */
    private static final EntityDataAccessor<Integer> AMMO =
        SynchedEntityData.defineId(EntityArtillery.class, EntityDataSerializers.INT);

    public static final int MaxRecoilCount = 20;
    private static final byte EVENT_FIRE = 100;

    /** 砲身の後退 */
    public int recoilCount;

    private float barrelYaw;
    private float barrelPitch;

    public EntityArtillery(EntityType<? extends EntityArtillery> type, Level level) {
        super(type, level);
    }

    public EntityArtillery(Level level) {
        this(RTMEntities.ARTILLERY.get(), level);
    }

    @Override
    protected CargoDefinition.Kind getKind() {
        return CargoDefinition.Kind.FIREARM;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BARREL_YAW, 0.0F);
        builder.define(BARREL_PITCH, 0.0F);
        builder.define(AMMO, -1);
    }

    private CargoDefinition config() {
        CargoDefinition def = this.getDefinition();
        return def == null ? CargoDefinition.DUMMY_FIREARM : def;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("ammo")) {
            this.setBarrelYaw(nbt.getFloat("barrelYaw"));
            this.setBarrelPitch(nbt.getFloat("barrelPitch"));
            this.setAmmo(nbt.getInt("ammo"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putFloat("barrelYaw", this.getBarrelYaw());
        nbt.putFloat("barrelPitch", this.getBarrelPitch());
        nbt.putInt("ammo", this.hasAmmo());
    }

    @Override
    protected void readCargoFromNBT(CompoundTag nbt) {
        super.readCargoFromNBT(nbt);
        // 旧版の弾は 1 発だけ引き継ぐ
        if (nbt.getInt("ammoCount") > 0) {
            this.setAmmo(getAmmoType(nbt.getInt("ammoType") * 4));
        }
    }

    @Override
    protected void writeCargoToNBT(CompoundTag nbt) {
        super.writeCargoToNBT(nbt);
        nbt.remove("ammoType");
        nbt.remove("ammoCount");
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.recoilCount > 0) {
            --this.recoilCount;
        }
        Entity rider = this.getFirstPassenger();
        if (rider != null) {
            this.setBarrelYaw(Mth.wrapDegrees(-rider.getYRot() - this.getYRot()));
            this.setBarrelPitch(rider.getXRot());
        } else if (this.level().isClientSide()) {
            // 後から来た人にも今の向きで見せる
            this.barrelYaw = this.entityData.get(BARREL_YAW);
            this.barrelPitch = this.entityData.get(BARREL_PITCH);
        }
    }

    /** 1 フレームに 1 回 */
    public void updateYawAndPitch(Player player) {
        CargoDefinition cfg = this.config();
        float riderYaw = Mth.wrapDegrees(-player.getYRot() - this.getYRot());
        float yaw = this.getBarrelYaw();
        yaw += (riderYaw - yaw) * cfg.getRotationSpeedY();
        yaw = Math.max(Math.min(yaw, cfg.getYawRange()[0]), cfg.getYawRange()[1]);
        player.setYRot(-yaw - this.getYRot());
        player.yRotO = player.getYRot();

        float pitch = this.getBarrelPitch();
        pitch += (player.getXRot() - pitch) * cfg.getRotationSpeedX();
        pitch = Math.max(Math.min(pitch, -cfg.getPitchRange()[1]), -cfg.getPitchRange()[0]);
        player.setXRot(pitch);
        player.xRotO = pitch;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult parent = super.interact(player, hand);
        if (parent != InteractionResult.PASS) {
            return parent;
        }
        boolean client = this.level().isClientSide();
        InteractionResult done = InteractionResult.sidedSuccess(client);
        Entity rider = this.getFirstPassenger();
        if (rider instanceof Player && rider != player) {
            return done;
        }

        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof ItemAmmunition) {
            int type = getAmmoType(ItemAmmunition.getVariant(held));
            if (type >= 0) {
                if (!client && this.hasAmmo() < 0) {
                    this.setAmmo(type);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
                    held.shrink(1);
                }
                return done;
            }
        } else if (held.is(RealTrainModUnofficialItems.PADDLE_ITEM.get())) {
            if (!client && this.hasAmmo() >= 0) {
                this.fire(player);
            }
            return done;
        }

        if (!client && rider != player) {
            player.startRiding(this);
        }
        return done;
    }

    /** 持ち物から 1 発出して撃つ */
    public void onFireKeyDown(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.is(RealTrainModUnofficialItems.BULLET_ITEM.get())) {
                continue;
            }
            int type = getAmmoType(ItemAmmunition.getVariant(stack));
            if (type >= 0) {
                this.setAmmo(type);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                this.fire(player);
                return;
            }
        }
    }

    private void fire(Player player) {
        this.level().broadcastEntityEvent(this, EVENT_FIRE);

        CargoDefinition cfg = this.config();
        Vec3 muzzle = cfg.getMuzzlePos().subtract(cfg.getPartsPosX()).xRot(rad(-this.getBarrelPitch()));
        muzzle = this.toWorld(cfg, muzzle);
        Vec3 axis = this.toWorld(cfg, Vec3.ZERO);

        for (int i = 0; i < 8; ++i) {
            this.level().playSound(null, muzzle.x + this.random.nextDouble() * 2.0D - 1.0D,
                muzzle.y + this.random.nextDouble() * 2.0D - 1.0D, muzzle.z + this.random.nextDouble() * 2.0D - 1.0D,
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        this.level().addFreshEntity(new EntityBullet(this.level(), BulletType.getBulletType(this.hasAmmo()),
            muzzle, muzzle.subtract(axis)));

        if (!player.getAbilities().instabuild) {
            player.spawnAtLocation(ItemAmmunition.create(RealTrainModUnofficialItems.BULLET_ITEM.get(),
                this.hasAmmo() * 4 + 2), 1.0F);
        }
        this.setAmmo(-1);
    }

    /** 俯仰軸からの位置 → ワールド */
    private Vec3 toWorld(CargoDefinition cfg, Vec3 fromX) {
        return fromX.add(cfg.getPartsPosX()).subtract(cfg.getPartsPosY()).yRot(rad(this.getBarrelYaw()))
            .add(cfg.getPartsPosY()).subtract(cfg.getPartsPosN()).yRot(rad(this.getYRot()))
            .add(this.position());
    }

    private static float rad(float deg) {
        return deg * Mth.DEG_TO_RAD;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_FIRE) {
            this.recoilCount = MaxRecoilCount;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        Vec3 v = this.config().getPlayerPos().xRot(rad(this.getXRot())).yRot(rad(this.getYRot()));
        // プレイヤーは 0.5 低く座る (1.7.10)
        double offset = passenger instanceof Player ? -0.5D : 0.0D;
        callback.accept(passenger, this.getX() + v.x, this.getY() + v.y + offset, this.getZ() + v.z);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    /** 周りの足場へ降ろす */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        AABB box = this.getBoundingBox();
        int y = Mth.floor(box.minY);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX - 0.5D); x <= Mth.floor(box.maxX + 0.5D); ++x) {
            for (int z = Mth.floor(box.minZ - 0.5D); z <= Mth.floor(box.maxZ + 0.5D); ++z) {
                if (x >= box.minX && x < box.maxX && z >= box.minZ && z < box.maxZ) {
                    continue;
                }
                for (int k = y - 2; k <= y + 2; ++k) {
                    pos.set(x, k, z);
                    if (this.level().getBlockState(pos).isFaceSturdy(this.level(), pos, Direction.UP)
                            && this.level().isEmptyBlock(pos.above()) && this.level().isEmptyBlock(pos.above(2))) {
                        return new Vec3(x + 0.5D, k + 1.0D, z + 0.5D);
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(rider);
    }

    public float getBarrelYaw() {
        return this.barrelYaw;
    }

    public void setBarrelYaw(float par1) {
        this.barrelYaw = par1;
        if (!this.level().isClientSide()) {
            this.entityData.set(BARREL_YAW, par1);
        }
    }

    public float getBarrelPitch() {
        return this.barrelPitch;
    }

    public void setBarrelPitch(float par1) {
        this.barrelPitch = par1;
        if (!this.level().isClientSide()) {
            this.entityData.set(BARREL_PITCH, par1);
        }
    }

    @Override
    public void setModelId(String id) {
        super.setModelId(id);
        this.setBarrelYaw(0.0F);
        this.setBarrelPitch(0.0F);
    }

    public void setAmmo(int par1) {
        this.entityData.set(AMMO, par1);
    }

    /** -1 は空 */
    public int hasAmmo() {
        return this.entityData.get(AMMO);
    }

    /** 砲弾以外は -1 */
    public static int getAmmoType(int damage) {
        int i0 = damage / 4;
        return damage % 4 == 0 && (i0 == 0 || i0 == 5) ? i0 : -1;
    }
}
