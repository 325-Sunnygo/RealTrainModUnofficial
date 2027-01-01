package jp.ngt.rtm.entity.train;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.entity.ClientMotionBuffer;
import jp.ngt.rtm.entity.train.util.BogieController;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.ngtlib.math.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/** 台車 */
public class EntityBogie extends Entity implements jp.ngt.ngtlib.protection.Lockable {
    private static final int SPLITS_PER_METER = 360;

    public static final EntityDataAccessor<Integer> TRAIN_ID =
            SynchedEntityData.defineId(EntityBogie.class, EntityDataSerializers.INT);
    /** 下 4 ビットが番号、上が前向きか */
    public static final EntityDataAccessor<Byte> BOGIE_STATE =
            SynchedEntityData.defineId(EntityBogie.class, EntityDataSerializers.BYTE);

    private EntityTrainBase parentTrain;
    /** 0 = 既定 */
    private float bogieWidth;
    private float bogieHeight;
    public boolean isActivated = false;
    public float movingYaw;
    private UUID unloadedTrain;

    private TileEntityLargeRailCore currentRailObj;
    private RailMap currentRailMap;
    private final double[] posBuf = new double[3];
    private final float[] rotationBuf = new float[4];
    private int split = -1;
    private int prevPosIndex;
    private float jointDelay;
    private int jointIndex;
    private boolean reverbSound;

    public float rotationRoll;
    public float prevRotationRoll;

    /** 鍵は車両に掛かる */
    @Override
    public Object getTarget(Level world, int x, int y, int z) {
        return this.getTrain();
    }

    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        return this.getTrain() == null ? null : this.getTrain().getPickResult();
    }

    public net.minecraft.world.item.ItemStack getPickedResult(Object target) {
        return this.getPickResult();
    }

    public float getRoll() {
        return this.rotationRoll;
    }

    public void setRoll(float roll) {
        this.rotationRoll = roll;
    }

    /** rotationYaw */
    public float field_70177_z;
    public float field_70125_A;
    public int field_70173_aa;

    /** 補間用の前の位置 */
    private net.minecraft.world.phys.Vec3 oldPos = net.minecraft.world.phys.Vec3.ZERO;
    private float oldYaw, oldPitch;
    private boolean followed;

    public EntityBogie(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public EntityBogie(Object world) {
        this(jp.ngt.rtm.entity.RTMEntities.BOGIE.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    public EntityBogie(EntityType<?> type, Level level, byte id) {
        this(type, level);
        this.setBogieId(id);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TRAIN_ID, 0);
        builder.define(BOGIE_STATE, (byte) 0);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("isFront", this.isFront());
        nbt.putByte("bogieId", this.getBogieId());
        if (this.getTrain() != null) {
            UUID uuid = this.getTrain().getUUID();
            nbt.putLong("trainUUID_Most", uuid.getMostSignificantBits());
            nbt.putLong("trainUUID_Least", uuid.getLeastSignificantBits());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.setFront(nbt.getBoolean("isFront"));
        this.setBogieId(nbt.getByte("bogieId"));
        if (nbt.contains("trainUUID_Most") && nbt.contains("trainUUID_Least")) {
            UUID uuid = new UUID(nbt.getLong("trainUUID_Most"), nbt.getLong("trainUUID_Least"));
            if (!this.loadTrainFromUUID(uuid)) {
                this.unloadedTrain = uuid;
            }
        }
    }

    private boolean loadTrainFromUUID(UUID uuid) {
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity instanceof EntityTrainBase train) {
                this.setTrain(train);
                train.setBogie(this.getBogieId(), this);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected AABB makeBoundingBox() {
        return super.makeBoundingBox().move(0.0D, -EntityTrainBase.TRAIN_HEIGHT, 0.0D);
    }

    public boolean hasRailMap() {
        return this.currentRailMap != null;
    }

    public TileEntityLargeRailCore getCurrentRailObj() {
        return this.currentRailObj;
    }

    public boolean updateBogiePos(float speed, float trainLength, EntityBogie frontBogie) {
        if (this.updateCollision()) {
            return false;
        }

        this.movingYaw = Mth.wrapDegrees(this.getYRot() + (this.isFront() ? 0.0F : 180.0F));

        double px = this.getX() + (double) NGTMath.sin(this.movingYaw) * (double) speed;
        double py = this.getY();
        double pz = this.getZ() + (double) NGTMath.cos(this.movingYaw) * (double) speed;

        if (!this.resetRailObj(px, py, pz)) {
            if (this.getTrain() != null) {
                this.getTrain().onRail = false;
                this.getTrain().stopTrain(true);
            }
            return false;
        }

        RailMap rm = this.currentRailMap;
        int pIndex = 0;
        if (frontBogie == null) {
            pIndex = jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver.findNearestPointAround(rm,this.split,this.prevPosIndex,px,pz,speed);
        } else if (this.prevPosIndex == -1) {
            pIndex = rm.getNearlestPoint(this.split, px, pz);
        } else {
            int indexInc = (int) ((Math.abs(speed) + 0.25F) * (float) SPLITS_PER_METER);
            int indexMin = Math.max(this.prevPosIndex - indexInc, 0);
            int indexMax = Math.min(this.prevPosIndex + indexInc, this.split);
            pIndex=jp.ngt.rtm.entity.train.util.LegacyBogieSearch.trailingIndex(
                rm,this.split,indexMin,indexMax,py,frontBogie.getPosBuf(),trainLength);
        }
        this.prevPosIndex = pIndex;

        double[] posZX = rm.getRailPos(this.split, pIndex);
        py = rm.getRailHeight(this.split, pIndex) + EntityTrainBase.TRAIN_HEIGHT;
        float railYaw = Mth.wrapDegrees(rm.getRailRotation(this.split, pIndex));
        float movYaw = fixBogieYaw(this.movingYaw, railYaw);
        float yaw = fixBogieYaw(this.getYRot(), movYaw);
        float pitch = fixBogiePitch(rm.getRailPitch(this.split, pIndex), railYaw, yaw);
        float cant = rm.getCant(this.split, pIndex);

        if (Math.abs(Mth.wrapDegrees(railYaw - yaw)) > 90.0F) {
            cant *= -1.0F;
        }

        if ((this.getX() == posZX[1]) && (this.getZ() == posZX[0])) {
            return true; // 低速でも斜めレールを進む
        }

        this.posBuf[0] = posZX[1];
        this.posBuf[1] = py;
        this.posBuf[2] = posZX[0];
        this.rotationBuf[0] = yaw;
        this.rotationBuf[1] = pitch;
        this.rotationBuf[2] = movYaw;
        this.rotationBuf[3] = cant;

        if (this.jointDelay > 0.0F) {
            this.jointDelay -= Math.abs(speed);
            if (this.jointDelay <= 0.0F) {
                this.playJointSound();
            }
        }

        return true;
    }

    private boolean resetRailObj(double px, double py, double pz) {
        TileEntityLargeRailCore coreObj = this.getRail(px, py, pz);

        if (coreObj == null) {
            return false;
        }

        if (this.currentRailObj != coreObj) {
            boolean sameLogicalRail = this.currentRailObj != null
                    && this.currentRailObj.isSameLogicalRail(coreObj);
            RailMap previousRailMap = this.currentRailMap;
            RailMap railMap;
            if (coreObj instanceof TileEntityLargeRailSwitchCore switchObj) {
                jp.ngt.rtm.rail.util.SwitchType sw = switchObj.getSwitch();
                jp.ngt.rtm.rail.util.Point np = sw != null ? sw.getNearestPoint(this) : null;
                railMap = np != null ? np.getActiveRailMap(level()) : null;
            } else {
                railMap = coreObj.getRailMap(this);
            }

            if (railMap == null) {
                return this.currentRailMap != null;
            }
            if (this.currentRailMap != null && !sameLogicalRail
                    && !this.currentRailMap.canConnect(railMap)) {
                return true;
            }

            this.currentRailObj = coreObj;
            this.currentRailMap = railMap;
            this.split = (int) (this.currentRailMap.getLength() * (double) SPLITS_PER_METER);
            this.prevPosIndex = jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver.findConnectedEntryIndex(
                    previousRailMap, this.currentRailMap, this.split
            );
            if (!sameLogicalRail) {
                this.onChangeRail(coreObj);
            }
        }

        return true;
    }

    protected void onChangeRail(TileEntityLargeRailCore newRail) {
        this.reverbSound = newRail != null && newRail.isReberbSound();
        EntityTrainBase train = this.getTrain();
        if (train != null && !train.getConfig().muteJointSound) {
            this.jointIndex = 0;
            this.playJointSound();
        }
    }

    private static final String JOINT_SOUND = "rtm:train.joint";
    private static final String JOINT_SOUND_REVERB = "rtm:train.joint_reverb";

    protected void playJointSound() {
        EntityTrainBase train = this.getTrain();
        if (train == null) {
            return;
        }
        TrainConfig cfg = train.getConfig();
        if (cfg == null || cfg.muteJointSound || cfg.jointDelay == null) {
            return;
        }
        int bogieId = this.getBogieId();
        if (bogieId < 0 || bogieId >= cfg.jointDelay.length || cfg.jointDelay[bogieId] == null) {
            return;
        }

        if (!this.level().isClientSide()) {
            float maxSpeed = cfg.maxSpeed != null && cfg.maxSpeed.length > 0
                    ? cfg.maxSpeed[cfg.maxSpeed.length - 1] : 1.8F;
            float pitch = maxSpeed > 0.0F
                    ? (Math.abs(train.getSpeed()) / maxSpeed) * 0.5F + 1.0F : 1.0F;
            String sound;
            if (cfg.sound_Joint != null && cfg.sound_JointReverb != null) {
                sound = this.reverbSound ? cfg.sound_JointReverb : cfg.sound_Joint;
            } else {
                sound = this.reverbSound ? JOINT_SOUND_REVERB : JOINT_SOUND;
            }
            jp.ngt.rtm.RTMCore.proxy.playSound(this, sound, 1.0F, pitch, jp.ngt.rtm.RTMConfig.trainJointSoundRange);
        }

        int size = cfg.jointDelay[bogieId].length;
        if (this.jointIndex < size - 1) {
            int index0 = this.reverseJointArray() ? size - this.jointIndex - 1 : this.jointIndex;
            ++this.jointIndex;
            int index1 = this.reverseJointArray() ? size - this.jointIndex - 1 : this.jointIndex;
            this.jointDelay = Math.abs(cfg.jointDelay[bogieId][index1] - cfg.jointDelay[bogieId][index0]);
        }
    }

    protected boolean reverseJointArray() {
        EntityTrainBase train = this.getTrain();
        if (train == null) {
            return false;
        }
        return (train.getTrainDirection() == 0) ^ (this.getBogieId() == 0);
    }

    public void setBogieSize(float width, float height) {
        if (this.bogieWidth != width || this.bogieHeight != height) {
            this.bogieWidth = width;
            this.bogieHeight = height;
            this.refreshDimensions();
        }
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return this.bogieWidth <= 0.0F ? super.getDimensions(pose)
            : net.minecraft.world.entity.EntityDimensions.scalable(this.bogieWidth, this.bogieHeight);
    }

    public Object getTarget(Object world, int x, int y, int z) {
        return this.getTrain();
    }

    public boolean lock(Object player, String code) {
        return true;
    }

    public boolean unlock(Object player, String code) {
        return true;
    }

    public int getProhibitedAction() {
        return 1;
    }

    private TileEntityLargeRailCore getRail(double px, double py, double pz) {
        TileEntityLargeRailCore crossedRail = jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver.findCrossedConnectedCore(
                this.level(),
                this.currentRailObj,
                this.currentRailMap,
                this.split,
                this.prevPosIndex,
                this.getX(),
                this.getZ(),
                px,
                pz,
                this.movingYaw
        );
        if (crossedRail != null) {
            return crossedRail;
        }

        int x = net.minecraft.util.Mth.floor(px);
        int z = net.minecraft.util.Mth.floor(pz);
        this.level().getChunk(x >> 4, z >> 4);
        TileEntityLargeRailBase railObj = TileEntityLargeRailBase.getRailFromCoordinates(this.level(), px, py, pz);
        if (railObj == null) {
            return jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver.findConnectedCore(
                    this.level(),
                    this.currentRailObj,
                    this.currentRailMap,
                    this.split,
                    this.prevPosIndex,
                    this.getX(),
                    this.getZ(),
                    px,
                    pz,
                    this.movingYaw
            );
        }

        TileEntityLargeRailCore coreObj = railObj.getRailCore();
        if (coreObj == null) {
            return null;
        }

        return jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver.keepCurrentSectionCore(this.currentRailObj, coreObj);
    }

    public double[] getPosBuf() {
        return this.posBuf;
    }

    public void moveBogie(EntityTrainBase train, double x, double y, double z, BogieController.UpdateFlag flag) {
        this.setPos(x, y, z);
        switch (flag) {
            case ALL -> {
                this.setYRot(this.rotationBuf[0]);
                this.setXRot(this.rotationBuf[1]);
                this.movingYaw = this.rotationBuf[2];
                this.rotationRoll = this.rotationBuf[3];
            }
            case YAW -> {
                float movYaw = fixBogieYaw(this.movingYaw, train.getYRot());
                float yaw = fixBogieYaw(this.getYRot(), movYaw);
                this.setYRot(yaw % 360.0F);
                this.movingYaw = movYaw;
            }
            case NONE -> {
            }
        }
    }

    public void updateBogie() {
        this.prevRotationRoll = this.rotationRoll;
        if (this.level().isClientSide) {
            this.updatePosAndRotationClient();
        }
    }

    /** 位置は車体、向きは届いた値 */
    private void updatePosAndRotationClient() {
        EntityTrainBase train = this.getTrain();
        float[] angles = train == null ? null : train.getMotionAngles();
        if (angles == null) {
            return;
        }
        this.oldPos = this.position();
        this.oldYaw = this.getYRot();
        this.oldPitch = this.getXRot();

        int id = this.getBogieId();
        float[] pos = train.getConfig().getBogiePos()[id];
        Vec3 v31 = new Vec3(pos[0], pos[1], pos[2]).rotateAroundX(train.getXRot()).rotateAroundY(train.getYRot());
        this.setPos(train.getX() + v31.getX(), train.getY() + v31.getY(), train.getZ() + v31.getZ());
        int k = (id + 1) * ClientMotionBuffer.BOGIE;
        this.setYRot(Mth.wrapDegrees(angles[k]));
        this.setXRot(Mth.wrapDegrees(angles[k + 1]));
        this.rotationRoll = angles[k + 2];
        if (!this.followed) {
            this.followed = true;
            this.oldPos = this.position();
            this.oldYaw = this.getYRot();
            this.oldPitch = this.getXRot();
            this.prevRotationRoll = this.rotationRoll;
        }
        this.restoreOldPose();
    }

    private void restoreOldPose() {
        this.xo = this.xOld = this.oldPos.x;
        this.yo = this.yOld = this.oldPos.y;
        this.zo = this.zOld = this.oldPos.z;
        this.yRotO = this.oldYaw;
        this.xRotO = this.oldPitch;
    }

    @Override
    public void tick() {
        this.checkUnloadTrain();

        if (!this.level().isClientSide) {
            if (this.currentRailObj != null) {
                this.currentRailObj.colliding = true;
            } else {
                this.resetRailObj(this.getX(), this.getY(), this.getZ());
            }
        } else if (this.followed) {
            this.restoreOldPose();
        }

        this.field_70177_z = this.getYRot();
        this.field_70125_A = this.getXRot();
        this.field_70173_aa = this.tickCount;
    }

    /** getBrightnessForRender */
    public int func_70070_b() {
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(this.getX(), this.getY() + 0.5D, this.getZ());
        return net.minecraft.client.renderer.LevelRenderer.getLightColor(this.level(), pos);
    }

    public int func_70070_b(float partialTick) {
        return this.func_70070_b();
    }

    private void checkUnloadTrain() {
        if (this.unloadedTrain != null && !this.level().isClientSide) {
            if (this.loadTrainFromUUID(this.unloadedTrain)) {
                this.unloadedTrain = null;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getTrain() == null || this.getTrain().isRemoved()) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return true;
        }
        return this.getTrain().hurt(source, amount);
    }

    private boolean updateCollision() {
        double dis = this.getBbWidth() * 2.0F;
        AABB searchBox = new AABB(this.getX() - dis, this.getY() - EntityTrainBase.TRAIN_HEIGHT, this.getZ() - dis,
                        this.getX() + dis, this.getY() + EntityTrainBase.TRAIN_HEIGHT, this.getZ() + dis);
        List<Entity> list = this.level().getEntities(this, searchBox);
        return this.collideWithEntities(list);
    }

    /** 幅は TRAIN_WIDTH で見る */
    private void collideWithBumpingPost(jp.ngt.rtm.entity.EntityBumpingPost entity) {
        EntityTrainBase train = this.getTrain();
        double dis = NGTMath.pow((EntityTrainBase.TRAIN_WIDTH / 2.0F) + 0.375F, 2);
        if (train != null && train.getTrainDirection() == this.getBogieId() && this.distanceToSqr(entity) <= dis) {
            train.stopTrain(true);
            com.portofino.realtrainmodunofficial.registry.RtmAdvancements.grant(train.getControllingPassenger(), com.portofino.realtrainmodunofficial.registry.RtmAdvancements.ACCIDENTS_WILL_HAPPEN);
        }
    }

    private boolean collideWithEntities(List<Entity> list) {
        EntityBogie nearestBogie = null;
        double distanceSq = Double.MAX_VALUE;

        for (Entity entity : list) {
            if (entity instanceof EntityBogie bogie) {
                if (this.collideWithBogie(bogie)) {
                    double d0 = this.distanceToSqr(entity);
                    if (d0 < distanceSq) {
                        nearestBogie = bogie;
                        distanceSq = d0;
                    }
                }
            } else if (entity instanceof jp.ngt.rtm.entity.EntityBumpingPost post) {
                this.collideWithBumpingPost(post);
            } else if (entity instanceof LivingEntity living) {
                this.collideWithLiving(living);
            }
        }

        if (nearestBogie != null) {
            this.connectBogie(nearestBogie);
            return true;
        }

        return false;
    }

    private boolean collideWithBogie(EntityBogie bogie) {
        EntityTrainBase train = this.getTrain();
        EntityTrainBase train2 = bogie.getTrain();

        if (train != null && train2 != null && !train.equals(train2)) {
            if (train.getFormation() != null && train.getFormation().containBogie(bogie)) {
                return false;
            }

            if (!train.inConnectableRange(train2)) {
                return false;
            }

            RailMap rm0 = TileEntityLargeRailBase.getRailMapFromCoordinates(this.level(), this, this.getX(), this.getY(), this.getZ());
            RailMap rm1 = TileEntityLargeRailBase.getRailMapFromCoordinates(this.level(), bogie, bogie.getX(), bogie.getY(), bogie.getZ());
            if (!(rm0 != null && rm0.canConnect(rm1))) {
                return false;
            }

            if (this.isActivated || bogie.isActivated) {
                return true;
            }

            float speed0 = train.getSpeed();
            float speed1 = train2.getSpeed();
            boolean b0 = train.getTrainDirection() == this.getBogieId();
            boolean b1 = train2.getTrainDirection() == bogie.getBogieId();

            float sp0 = b0 ? speed0 : -speed0;
            float sp1 = b1 ? -speed1 : speed1;
            if (sp0 - sp1 >= 0.0F) {
                train2.setSpeed(b0 ^ b1 ? speed0 : -speed0);
                train.setSpeed(b0 ^ b1 ? speed1 : -speed1);
            }
        }

        return false;
    }

    private void connectBogie(EntityBogie bogie) {
        if (this.getTrain() != null) {
            this.getTrain().connectTrain(this, bogie);
        }
        this.isActivated = false;
        bogie.isActivated = false;
    }

    private void collideWithLiving(LivingEntity entity) {
        EntityTrainBase train = this.getTrain();
        if (train == null) {
            return;
        }
        if (!entity.equals(train.getControllingPassenger()) && !entity.isPassenger()) {
            float speed = train.getSpeed();
            double dis = NGTMath.pow((this.getBbWidth() / 2.0F) + 0.375F, 2);

            if (speed > 0.0F && this.distanceToSqr(entity) < dis) {
                double d2 = entity.getX() - this.getX();
                double d3 = entity.getZ() - this.getZ();
                double d4 = (d2 * d2 + d3 * d3);
                entity.push(d2 / d4 * 10.0D, 0.3D, d3 / d4 * 10.0D);
                float damage = speed * 7.2F;
                entity.hurt(this.damageSources().mobAttack(null), damage);
                com.portofino.realtrainmodunofficial.registry.RtmAdvancements.grant(train.getControllingPassenger(), com.portofino.realtrainmodunofficial.registry.RtmAdvancements.ACCIDENTS_WILL_HAPPEN);
            }
        }
    }

    /** 姿勢は TrainMotionPayload から */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
    }

    @Override
    public net.minecraft.world.InteractionResult interact(Player player, net.minecraft.world.InteractionHand hand) {
        if (hand != net.minecraft.world.InteractionHand.MAIN_HAND) {
            return net.minecraft.world.InteractionResult.PASS;
        }
        if (this.getTrain() != null) {
            return player.isShiftKeyDown()
                    ? this.getTrain().interact(player, hand)
                    : this.getTrain().interactTrain(this, player);
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    public void setTrain(EntityTrainBase train) {
        this.entityData.set(TRAIN_ID, train.getId());
        this.parentTrain = train;
    }

    public EntityTrainBase getTrain() {
        if (this.parentTrain == null || this.parentTrain.isRemoved()) {
            Entity entity = this.level().getEntity(this.entityData.get(TRAIN_ID));
            if (entity instanceof EntityTrainBase train) {
                this.parentTrain = train;
            }
        }
        return this.parentTrain;
    }

    public void setFront(boolean par1) {
        this.entityData.set(BOGIE_STATE, (byte) (this.getBogieId() | (par1 ? 16 : 0)));
    }

    public boolean isFront() {
        return this.entityData.get(BOGIE_STATE) >> 4 == 1;
    }

    public byte getBogieId() {
        return (byte) (this.entityData.get(BOGIE_STATE) & 15);
    }

    public void setBogieId(byte par1) {
        this.entityData.set(BOGIE_STATE, (byte) (this.entityData.get(BOGIE_STATE) & 0xF0 | par1 & 15));
    }

    // 1.12.2
    public void onBogieUpdate() {
        this.updateBogie();
    }

    public boolean isChunkLoaderEnable() {
        EntityTrainBase train = this.getTrain();
        return !this.isRemoved() && train != null && train.isChunkLoaderEnable();
    }

    public void forceChunkLoading() {
        this.forceChunkLoading(this.chunkPosition().x, this.chunkPosition().z);
    }

    public void forceChunkLoading(int x, int z) {
        EntityTrainBase train = this.getTrain();
        if (train != null) {
            train.forceChunkLoading(x, z);
        }
    }

    public static float fixBogieYaw(float yaw1, float yaw2) {
        float f0 = Math.abs(yaw1 - yaw2);
        f0 = f0 > 180.0F ? 360.0F - f0 : f0;
        return Mth.wrapDegrees(f0 > 90.0F ? yaw2 + 180.0F : yaw2);
    }

    public static float fixBogiePitch(float railPitch, float railYaw, float bogieYaw) {
        return Mth.wrapDegrees(Math.abs(bogieYaw - railYaw) > 45.0F ? -railPitch : railPitch);
    }
}
