package jp.ngt.rtm.entity;

import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.item.ItemAmmunition.BulletType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 弾 */
public class EntityBullet extends Projectile {
    public static final EntityDataAccessor<Byte> BREAKABLE =
        SynchedEntityData.defineId(EntityBullet.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Byte> AMMO_TYPE =
        SynchedEntityData.defineId(EntityBullet.class, EntityDataSerializers.BYTE);

    private static final int LIFE_ON_GROUND = 200;
    private static final int LIFE_IN_AIR = 1200;

    private BulletType type;

    /** 当たったブロック */
    private BlockPos tile;
    private BlockState landingState = Blocks.AIR.defaultBlockState();
    private boolean inGround;
    private int ticksInGround;
    private int ticksInAir;

    public EntityBullet(EntityType<? extends EntityBullet> entityType, Level level) {
        super(entityType, level);
    }

    public EntityBullet(Object world) {
        this(RTMEntities.BULLET.get(), BlockUtil.toLevel(world));
    }

    /** 火砲用 */
    public EntityBullet(Level level, BulletType type, Vec3 pos, Vec3 motion) {
        this(level);
        this.setBulletType(type);
        this.setPos(pos);
        this.shootBullet(motion.x, motion.y, motion.z, type == BulletType.rocket ? 1.25F : 10.0F);
    }

    /** 位置と向きから */
    public EntityBullet(Object world, BulletType type, double x, double y, double z, double motionX, double motionY, double motionZ) {
        this(BlockUtil.toLevel(world), type, new Vec3(x, y, z), new Vec3(motionX, motionY, motionZ));
    }

    public EntityBullet(Object world, Object shooter, BulletType type, double x, double y, double z, double motionX, double motionY, double motionZ) {
        this(world, type, x, y, z, motionX, motionY, motionZ);
        this.setOwner(EntityCompatUtil.unwrapEntity(shooter));
    }

    /** 撃つ人の向きへ */
    public EntityBullet(Object world, Object shooter, Object speed, Object type) {
        this(BlockUtil.toLevel(world), (LivingEntity) EntityCompatUtil.unwrapEntity(shooter), ((Number) speed).floatValue(), (BulletType) type);
    }

    /** 相手へ */
    public EntityBullet(Object world, Object shooter, Object target, float speed, BulletType type) {
        this(BlockUtil.toLevel(world), (LivingEntity) EntityCompatUtil.unwrapEntity(shooter), (LivingEntity) EntityCompatUtil.unwrapEntity(target), speed);
        this.setBulletType(type);
    }

    public boolean shouldRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }

    /** NPC 用。弾種は拳銃弾のまま (本家) */
    public EntityBullet(Level level, LivingEntity shooter, LivingEntity target, float speed) {
        this(level);
        this.setOwner(shooter);
        double y = shooter.getEyeY() - 0.1D;
        double d0 = target.getX() - shooter.getX();
        double d1 = target.getBoundingBox().minY + target.getBbHeight() / 3.0F - y;
        double d2 = target.getZ() - shooter.getZ();
        double distance = Math.sqrt(d0 * d0 + d2 * d2);
        if (distance >= 1.0E-7D) {
            this.setPos(shooter.getX() + d0 / distance, y, shooter.getZ() + d2 / distance);
            this.shootBullet(d0, d1, d2, speed);
        } else {
            this.setPos(shooter.getX(), y, shooter.getZ());
        }
    }

    public EntityBullet(Level level, LivingEntity shooter, float speed, BulletType type) {
        this(level);
        this.setOwner(shooter);
        this.setBulletType(type);

        this.moveTo(shooter.getX(), shooter.getY() + shooter.getEyeHeight(), shooter.getZ(),
            shooter.getYRot(), shooter.getXRot());
        float yawRad = (float) Math.toRadians(this.getYRot());
        float pitchRad = (float) Math.toRadians(this.getXRot());
        double mx = -Mth.sin(yawRad) * Mth.cos(pitchRad);
        double mz = Mth.cos(yawRad) * Mth.cos(pitchRad);
        double my = -Mth.sin(pitchRad);
        this.shootBullet(mx, my, mz, speed);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BREAKABLE, (byte) 0);
        builder.define(AMMO_TYPE, (byte) -1);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        if (this.tile != null) {
            nbt.putIntArray("tile", new int[]{this.tile.getX(), this.tile.getY(), this.tile.getZ()});
            nbt.putInt("inTile", Block.getId(this.landingState));
        }
        nbt.putShort("life", (short) this.ticksInGround);
        nbt.putByte("inGround", (byte) (this.inGround ? 1 : 0));
        nbt.putByte("canBreak", (byte) (this.getCanBreakBlock() ? 1 : 0));
        nbt.putByte("bulletType", this.getBulletType().id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        int[] tilePos = nbt.getIntArray("tile");
        if (tilePos.length == 3) {
            this.tile = new BlockPos(tilePos[0], tilePos[1], tilePos[2]);
            this.landingState = Block.stateById(nbt.getInt("inTile"));
        }
        this.ticksInGround = nbt.getShort("life");
        this.inGround = this.tile != null && nbt.getByte("inGround") == 1;
        this.setCanBreakBlock(nbt.getByte("canBreak") == 1);
        this.setBulletType(BulletType.getBulletType(nbt.getByte("bulletType")));
    }

    private void shootBullet(double par1, double par3, double par5, float par7) {
        double f2 = Math.sqrt(par1 * par1 + par3 * par3 + par5 * par5);
        double d0 = par7 / f2;
        par1 *= d0;
        par3 *= d0;
        par5 *= d0;
        this.setDeltaMovement(par1, par3, par5);
        float f3 = (float) Math.sqrt(par1 * par1 + par5 * par5);
        this.setYRot((float) Math.toDegrees(Math.atan2(par1, par5)));
        this.setXRot((float) Math.toDegrees(Math.atan2(par3, f3)));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.ticksInGround = 0;
    }

    @Override
    public void tick() {
        this.baseTick();

        if (this.level().isClientSide()) {
            this.updateClient();
        }

        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            Vec3 m = this.getDeltaMovement();
            float f = (float) Math.sqrt(m.x * m.x + m.z * m.z);
            this.setYRot((float) Math.toDegrees(Math.atan2(m.x, m.z)));
            this.setXRot((float) Math.toDegrees(Math.atan2(m.y, f)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }

        BlockState state = this.tile == null ? Blocks.AIR.defaultBlockState() : this.level().getBlockState(this.tile);
        if (!state.isAir()) {
            var shape = state.getCollisionShape(this.level(), this.tile);
            if (!shape.isEmpty() && isVecInside(shape.bounds().move(this.tile), this.position())) {
                this.inGround = true;
            }
        }

        if (this.inGround) {
            if (state == this.landingState) {
                ++this.ticksInGround;
                if (!this.level().isClientSide() && this.ticksInGround == LIFE_ON_GROUND) {
                    this.discard();
                }
                this.onLanding(this.tile);
            } else {
                this.inGround = false;
                this.ticksInGround = 0;
                this.ticksInAir = 0;
            }
            return;
        }

        ++this.ticksInAir;
        if (!this.level().isClientSide() && this.ticksInAir >= LIFE_IN_AIR) {
            this.discard();
        }

        Vec3 motion = this.getDeltaMovement();
        Vec3 vecPos = this.position();
        Vec3 vec3 = vecPos.add(motion);
        BlockHitResult blockHit = this.level().clip(new ClipContext(
            vecPos, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() != HitResult.Type.MISS) {
            vec3 = blockHit.getLocation();
        }

        Entity hitEntity = null;
        List<Entity> list = this.level().getEntities(this,
            this.getBoundingBox().expandTowards(motion).inflate(1.0D));
        if (!list.isEmpty()) {
            double d0 = 0.0D;
            for (Entity entity : list) {
                if (entity.equals(this.getOwner())) {
                    continue;
                }
                if (entity.isPickable()) {
                    AABB aabb = entity.getBoundingBox().inflate(0.5D);
                    var clip = aabb.clip(vecPos, vec3);
                    if (clip.isPresent()) {
                        double d1 = vecPos.distanceTo(clip.get());
                        if (d1 < d0 || d0 == 0.0D) {
                            hitEntity = entity;
                            d0 = d1;
                        }
                    }
                }
            }
        }

        boolean hitBlock = false;
        if (hitEntity != null) {
            this.onHitEntity(new EntityHitResult(hitEntity));
        } else if (blockHit.getType() != HitResult.Type.MISS) {
            hitBlock = true;
            // 2 回目に当たって着弾 (本家)
            this.landingState = state;
            this.tile = blockHit.getBlockPos().immutable();
            if (!state.isAir()) {
                state.entityInside(this.level(), this.tile, this);
            }
            this.inGround = true;
        }

        if (hitBlock) {
            this.setPos(vec3.x, vec3.y, vec3.z);
        } else {
            this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        }

        float f2 = (float) Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        float targetYaw = (float) Math.toDegrees(Math.atan2(motion.x, motion.z));
        float targetPitch = (float) Math.toDegrees(Math.atan2(motion.y, f2));
        this.yRotO = Mth.wrapDegrees(this.yRotO);
        this.xRotO = Mth.wrapDegrees(this.xRotO);
        this.setYRot(this.yRotO + Mth.wrapDegrees(targetYaw - this.yRotO) * 0.2F);
        this.setXRot(this.xRotO + Mth.wrapDegrees(targetPitch - this.xRotO) * 0.2F);

        double d3 = 0.999D;
        if (this.isInWater()) {
            for (int l = 0; l < 4; ++l) {
                double d4 = 0.25D;
                this.level().addParticle(ParticleTypes.BUBBLE,
                    this.getX() - motion.x * d4, this.getY() - motion.y * d4, this.getZ() - motion.z * d4,
                    motion.x, motion.y, motion.z);
            }
            d3 = 0.9D;
        }

        BulletType bullet = this.getBulletType();
        if (bullet == BulletType.cannon_40cm || bullet == BulletType.cannon_Atomic) {
            this.setDeltaMovement(motion.x * d3, motion.y - 0.025D, motion.z * d3);
        } else if (bullet == BulletType.rocket) {
            double len = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            double accXZ = 0.125D * (1.0D - (len / 10.0D));
            double accY = -0.01D;
            double nx = motion.x + accXZ * (motion.x >= 0.0D ? 1.0D : -1.0D) * (Math.abs(motion.x) / len);
            double nz = motion.z + accXZ * (motion.z >= 0.0D ? 1.0D : -1.0D) * (Math.abs(motion.z) / len);
            this.setDeltaMovement(nx, motion.y + accY, nz);
        } else {
            this.setDeltaMovement(motion.x * d3, motion.y * d3 - 0.001D, motion.z * d3);
        }
        this.checkInsideBlocks();
    }

    /** 境界は含めない (1.7.10) */
    private static boolean isVecInside(AABB box, Vec3 v) {
        return v.x > box.minX && v.x < box.maxX && v.y > box.minY && v.y < box.maxY && v.z > box.minZ && v.z < box.maxZ;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = this.getBoundingBox().getSize() * 64.0D * 10.0D * getViewScale();
        return distance < range * range;
    }

    private void updateClient() {
        if (this.getBulletType() != BulletType.rocket) {
            return;
        }
        Vec3 motion = this.getDeltaMovement();
        int count = 15;
        var random = this.level().random;
        for (int j = 0; j < count; ++j) {
            double d0 = this.getX() + (random.nextDouble() * -motion.x);
            double d1 = this.getY() + (random.nextDouble() * -motion.y);
            double d2 = this.getZ() + (random.nextDouble() * -motion.z);
            double dece = 0.5D;
            double vari = 0.01D;
            double vx = -motion.x * ((random.nextDouble() * 0.5D + 0.5D) * dece) + random.nextGaussian() * vari;
            double vy = -motion.y * ((random.nextDouble() * 0.5D + 0.5D) * dece) + random.nextGaussian() * vari;
            double vz = -motion.z * ((random.nextDouble() * 0.5D + 0.5D) * dece) + random.nextGaussian() * vari;
            this.level().addParticle(ParticleTypes.EXPLOSION, d0, d1, d2, vx, vy, vz);
        }
    }

    public BulletType getBulletType() {
        if (this.type == null) {
            byte id = this.entityData.get(AMMO_TYPE);
            if (id < 0) {
                return BulletType.handgun_9mm;
            }
            this.type = BulletType.getBulletType(id);
        }
        return this.type;
    }

    public void setBulletType(BulletType par1) {
        this.type = par1;
        this.entityData.set(AMMO_TYPE, par1.id);
    }

    public void setCanBreakBlock(boolean par1) {
        byte b0 = this.entityData.get(BREAKABLE);
        byte b1 = (byte) (par1 ? (b0 & -2) : (b0 | 1));
        this.entityData.set(BREAKABLE, b1);
    }

    public boolean getCanBreakBlock() {
        return (this.entityData.get(BREAKABLE) & 1) == 0;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity entity = result.getEntity();
        if (entity.equals(this.getOwner())) {
            return;
        }

        float damage = this.getBulletType().damage;
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), damage);

        if (!this.level().isClientSide()) {
            BulletType bullet = this.getBulletType();
            // 爆発はロケット弾だけ
            if (bullet == BulletType.rocket) {
                this.explode(entity.position(), this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING));
            }
            this.discard();
        }
    }

    /** 着弾 */
    protected void onLanding(BlockPos pos) {
        BlockState state = this.landingState;
        boolean doMobGriefing = this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        BulletType bullet = this.getBulletType();

        if (bullet == BulletType.cannon_40cm || bullet == BulletType.rocket || bullet == BulletType.cannon_Atomic) {
            if (!this.level().isClientSide()) {
                float hardness = state.getDestroySpeed(this.level(), pos);
                if (hardness > 0.0F && hardness < 500.0F) {
                    if (bullet == BulletType.cannon_Atomic) {
                        // 核爆発はせずブロックが残る (本家)
                        this.level().setBlockAndUpdate(pos, com.portofino.realtrainmodunofficial
                            .RealTrainModUnofficialBlocks.EFFECT.get().defaultBlockState());
                        this.level().playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                            SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F,
                            (1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F) * 0.7F);
                    } else {
                        if (doMobGriefing) {
                            this.level().removeBlock(pos, false);
                        }
                        this.explode(pos.getCenter(), doMobGriefing);
                    }
                }
                this.discard();
            }
        } else if (!state.isAir() && this.getCanBreakBlock()) {
            if (jp.ngt.rtm.RTMConfig.gunBreakBlock && this.isBreakableBlock(bullet, state, pos, doMobGriefing)) {
                if (!this.level().isClientSide()) {
                    this.level().destroyBlock(pos, false);
                    this.discard();
                }
            } else if (jp.ngt.rtm.RTMConfig.gunBreakBlock && state.is(Blocks.TNT)) {
                if (!this.level().isClientSide()) {
                    TntBlock.explode(this.level(), pos);
                    this.level().removeBlock(pos, false);
                    this.discard();
                }
            } else {
                this.level().levelEvent(2001, pos, Block.getId(state));
            }
        }

        this.setCanBreakBlock(false);
    }

    /** 1.7.10 の係数 */
    private static final ExplosionDamageCalculator DAMAGE = new ExplosionDamageCalculator() {
        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            float size = explosion.radius() * 2.0F;
            double d0 = Math.sqrt(entity.distanceToSqr(explosion.center())) / size;
            double d1 = (1.0D - d0) * Explosion.getSeenPercent(explosion.center(), entity);
            return (int) ((d1 * d1 + d1) / 2.0D * 8.0D * size + 1.0D);
        }
    };

    private void explode(Vec3 at, boolean breakBlocks) {
        Explosion explosion = this.level().explode(this, null, DAMAGE, at.x, at.y, at.z, 12.0F, false,
            breakBlocks ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
        if (breakBlocks && this.level() instanceof ServerLevel level) {
            com.portofino.realtrainmodunofficial.network.ExplosionSmokePayload.send(level, explosion);
        }
    }

    /** 銃弾で壊せるか */
    protected boolean isBreakableBlock(BulletType bullet, BlockState state, BlockPos pos, boolean doMobGriefing) {
        if (!doMobGriefing) {
            return false;
        }
        if (bullet == BulletType.rifle_12_7mm) {
            return state.getDestroySpeed(this.level(), pos) < 5.0F && state.getBlock().getExplosionResistance() <= 6.0F;
        }
        return isFragile(state) || isFragileObject(pos) || bullet != BulletType.handgun_9mm && (state.is(BlockTags.ICE)
            || state.instrument() == NoteBlockInstrument.BASS);
    }

    /** ガラス・回路・植物に当たる設置物 */
    private boolean isFragileObject(BlockPos pos) {
        return this.level().getBlockEntity(pos)
                instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity object
            && switch (object.getCategory()) {
                case FLUORESCENT, PLANT, RAILROAD_SIGN, SIGNBOARD, LIGHT, SPEAKER -> true;
                default -> false;
            };
    }

    /** ガラス・回路・植物など */
    private static boolean isFragile(BlockState state) {
        Block block = state.getBlock();
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.WOOL_CARPETS) || state.is(BlockTags.FLOWER_POTS)
            || state.is(BlockTags.RAILS) || state.is(BlockTags.BUTTONS) || state.is(BlockTags.IMPERMEABLE)
            || state.is(BlockTags.CANDLE_CAKES) || state.is(BlockTags.SNOW)
            || state.instrument() == NoteBlockInstrument.HAT
            || block instanceof BushBlock || block instanceof VineBlock || block instanceof MultifaceBlock
            || block instanceof SugarCaneBlock || block instanceof CocoaBlock || block instanceof GrowingPlantBlock
            || block instanceof BaseTorchBlock || block instanceof LeverBlock || block instanceof RedStoneWireBlock
            || block instanceof DiodeBlock || block instanceof TripWireBlock || block instanceof TripWireHookBlock
            || block instanceof LadderBlock || block instanceof AbstractSkullBlock
            || block instanceof jp.ngt.rtm.rail.BlockMarker || block == Blocks.GLOWSTONE || block == Blocks.REDSTONE_LAMP || block == Blocks.CACTUS || block == Blocks.CAKE;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !entity.equals(this.getOwner());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0D;
    }

    @Override
    public boolean isInWater() {
        return this.level().getFluidState(this.blockPosition()).is(Fluids.WATER)
            || this.level().getFluidState(this.blockPosition()).is(Fluids.FLOWING_WATER);
    }
}
