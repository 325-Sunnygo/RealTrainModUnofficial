package jp.ngt.rtm.entity.train;

import jp.kaiz.kaizpatch.rtm.rail.util.RailTransitionResolver;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.entity.ClientMotionBuffer;
import jp.ngt.rtm.entity.train.util.BogieController;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.LegacyBogieSearch;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 台車。車両と一緒に作られて、一緒に消える */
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

    private TileEntityLargeRailCore currentRailObj;
    private RailMap currentRailMap;
    /** レールの上の位置 */
    private final double[] posBuf = new double[3];
    /** {yaw, pitch, 走る向き, カント} */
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
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }

    /** 今の位置とこの向きから始める */
    public void start(float yaw, float pitch, float roll) {
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.rotationRoll = this.prevRotationRoll = roll;
        this.movingYaw = this.headingYaw();
        this.setBuffers(this.getX(), this.getY(), this.getZ(), yaw, pitch, this.movingYaw, roll);
    }

    private void setBuffers(double x, double y, double z, float yaw, float pitch, float heading, float cant) {
        this.posBuf[0] = x;
        this.posBuf[1] = y;
        this.posBuf[2] = z;
        this.rotationBuf[0] = yaw;
        this.rotationBuf[1] = pitch;
        this.rotationBuf[2] = heading;
        this.rotationBuf[3] = cant;
    }

    /** 列車の進む向き */
    private float headingYaw() {
        return Mth.wrapDegrees(this.getYRot() + (this.isFront() ? 0.0F : 180.0F));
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

    /** 乗っているレールへ在線を知らせる (本家は台車の onUpdate)。動いていない車両の分も、編成が毎 tick 呼ぶ */
    public void markRail() {
        TileEntityLargeRailCore rail = this.currentRailObj;
        if (rail == null) {
            this.resetRailObj(this.getX(), this.getY(), this.getZ());
            return;
        }
        if (rail.isRemoved() && this.level().isLoaded(rail.getBlockPos())
                && this.level().getBlockEntity(rail.getBlockPos()) instanceof TileEntityLargeRailCore core) {
            this.adoptReloaded(core);
        }
        this.currentRailObj.colliding = true;
    }

    /** 1 tick 分進む。frontBogie が居れば length 離れて付いていく。レールが無ければ false */
    public boolean updateBogiePos(float speed, float length, EntityBogie frontBogie) {
        this.movingYaw = this.headingYaw();
        double px = this.getX() + (double) NGTMath.sin(this.movingYaw) * (double) speed;
        double py = this.getY();
        double pz = this.getZ() + (double) NGTMath.cos(this.movingYaw) * (double) speed;

        if (!this.resetRailObj(px, py, pz)) {
            this.getTrain().onRail = false;
            this.getTrain().stopTrain(true);
            return false;
        }

        RailMap rm = this.currentRailMap;
        int pIndex;
        if (frontBogie == null) {
            pIndex = RailTransitionResolver.findNearestPointAround(rm, this.split, this.prevPosIndex, px, pz, speed);
        } else {
            int base = this.prevPosIndex == -1 ? rm.getNearlestPoint(this.split, px, pz) : this.prevPosIndex;
            int range = (int) ((Math.abs(speed) + 0.25F) * (float) SPLITS_PER_METER);
            pIndex = LegacyBogieSearch.trailingIndex(rm, this.split, Math.max(base - range, 0), Math.min(base + range, this.split),
                py, frontBogie.posBuf, frontBogie.headingYaw(), length);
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

        this.setBuffers(posZX[1], py, posZX[0], yaw, pitch, movYaw, cant);

        boolean moved = this.getX() != posZX[1] || this.getZ() != posZX[0];
        if (moved && this.jointDelay > 0.0F) {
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

        if (this.currentRailObj != coreObj && !this.adoptReloaded(coreObj)) {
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
            // 同じ場所に敷き直されたレールは、端からではなく今の場所から
            this.prevPosIndex = railMap.equals(previousRailMap) ? -1 : RailTransitionResolver.findConnectedEntryIndex(
                    previousRailMap, this.currentRailMap, this.split
            );
            if (!sameLogicalRail) {
                this.onChangeRail(coreObj);
            }
        }

        return true;
    }

    /** チャンクごと読み直された今のレールなら、場所はそのままで付け替える */
    private boolean adoptReloaded(TileEntityLargeRailCore core) {
        RailMap old = this.currentRailMap;
        RailMap[] maps = old != null && core.getBlockPos().equals(this.currentRailObj.getBlockPos()) ? core.getAllRailMaps() : null;
        if (maps != null) {
            for (RailMap map : maps) {
                if (map.getStartRP().equals(old.getStartRP()) && map.getEndRP().equals(old.getEndRP())
                        && (int) (map.getLength() * (double) SPLITS_PER_METER) == this.split) {
                    this.currentRailObj = core;
                    this.currentRailMap = map;
                    return true;
                }
            }
        }
        return false;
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
        TileEntityLargeRailCore crossedRail = RailTransitionResolver.findCrossedConnectedCore(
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
            return RailTransitionResolver.findConnectedCore(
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

        return RailTransitionResolver.keepCurrentSectionCore(this.currentRailObj, coreObj);
    }

    public double[] getPosBuf() {
        return this.posBuf;
    }

    public void moveBogie(EntityTrainBase train, double x, double y, double z, BogieController.UpdateFlag flag) {
        com.portofino.realtrainmodunofficial.world.TrainChunkLoader.enter(this, x, z);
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
        if (!this.level().isClientSide) {
            if (this.getTrain() == null) {
                this.discard(); // 前の版は台車も保存していた
                return;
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

    /** 動く前に調べる。連結するか、当たって進めなければ true */
    public boolean updateCollision() {
        double dis = this.getBbWidth() * 2.0F;
        AABB searchBox = new AABB(this.getX() - dis, this.getY() - EntityTrainBase.TRAIN_HEIGHT, this.getZ() - dis,
                        this.getX() + dis, this.getY() + EntityTrainBase.TRAIN_HEIGHT, this.getZ() + dis);
        EntityBogie nearestBogie = null;
        double distanceSq = Double.MAX_VALUE;
        boolean blocked = false;

        for (Entity entity : this.level().getEntities(this, searchBox)) {
            if (entity instanceof EntityBogie bogie) {
                if (!this.isTouching(bogie)) {
                    continue;
                }
                if (this.canConnect(bogie)) {
                    double d0 = this.distanceToSqr(entity);
                    if (d0 < distanceSq) {
                        nearestBogie = bogie;
                        distanceSq = d0;
                    }
                } else {
                    blocked |= this.collideWithBogie(bogie);
                }
            } else if (entity instanceof jp.ngt.rtm.entity.EntityBumpingPost post) {
                blocked |= this.collideWithBumpingPost(post);
            } else if (entity instanceof LivingEntity living) {
                this.collideWithLiving(living);
            }
        }

        if (nearestBogie != null) {
            this.connectBogie(nearestBogie);
            return true;
        }

        return blocked;
    }

    /** 列車の速さ ⇔ この台車の外側へ向かう速さ */
    private float outward(float speed) {
        return this.getTrain().getTrainDirection() == this.getBogieId() ? speed : -speed;
    }

    /** 幅は TRAIN_WIDTH で見る */
    private boolean collideWithBumpingPost(jp.ngt.rtm.entity.EntityBumpingPost entity) {
        EntityTrainBase train = this.getTrain();
        double dis = NGTMath.pow((EntityTrainBase.TRAIN_WIDTH / 2.0F) + 0.375F, 2);
        if (this.outward(train.getSpeed()) <= 0.0F || this.distanceToSqr(entity) > dis) {
            return false;
        }
        train.stopTrain(true);
        com.portofino.realtrainmodunofficial.registry.RtmAdvancements.grant(train.getControllingPassenger(), com.portofino.realtrainmodunofficial.registry.RtmAdvancements.ACCIDENTS_WILL_HAPPEN);
        return true;
    }

    /** 同じ線路の別の編成と、連結できる近さか */
    private boolean isTouching(EntityBogie bogie) {
        EntityTrainBase train = this.getTrain();
        EntityTrainBase train2 = bogie.getTrain();
        if (train2 == null || train.getFormation() == train2.getFormation() || !train.inConnectableRange(train2)) {
            return false;
        }
        RailMap rm0 = TileEntityLargeRailBase.getRailMapFromCoordinates(this.level(), this, this.getX(), this.getY(), this.getZ());
        RailMap rm1 = TileEntityLargeRailBase.getRailMapFromCoordinates(this.level(), bogie, bogie.getX(), bogie.getY(), bogie.getZ());
        return rm0 != null && rm0.canConnect(rm1);
    }

    private boolean canConnect(EntityBogie bogie) {
        return (this.isActivated || bogie.isActivated)
            && this.getTrain().getConnectedTrain(this.getBogieId()) == null
            && bogie.getTrain().getConnectedTrain(bogie.getBogieId()) == null;
    }

    /** 当たりに行ったら速さを入れ替える */
    private boolean collideWithBogie(EntityBogie bogie) {
        EntityTrainBase train = this.getTrain();
        EntityTrainBase train2 = bogie.getTrain();
        float toward = this.outward(train.getSpeed());
        float away = -bogie.outward(train2.getSpeed());
        double side = (bogie.getX() - this.getX()) * NGTMath.sin(this.getYRot()) + (bogie.getZ() - this.getZ()) * NGTMath.cos(this.getYRot());
        // もう重なっている相手からは離れられる
        if (toward <= Math.max(away, 0.0F) || side <= 0.0D) {
            return false;
        }
        train2.setSpeed(bogie.outward(-toward));
        // 後ろから押されている時も、編成ごと止まる
        train.getFormation().setSpeed(this.outward(away));
        return true;
    }

    private void connectBogie(EntityBogie bogie) {
        Formation other = bogie.getTrain().getFormation();
        if (!other.isComplete()) {
            other.keepLoaded((ServerLevel) this.level()); // 全車揃うまで待つ
            return;
        }
        this.getTrain().connectTrain(this, bogie);
        this.isActivated = false;
        bogie.isActivated = false;
    }

    private void collideWithLiving(LivingEntity entity) {
        EntityTrainBase train = this.getTrain();
        if (!entity.equals(train.getControllingPassenger()) && !entity.isPassenger()) {
            float speed = train.getSpeed();
            double dis = NGTMath.pow((this.getBbWidth() / 2.0F) + 0.375F, 2);

            if (speed > 0.0F && this.distanceToSqr(entity) < dis) {
                double d2 = entity.getX() - this.getX();
                double d3 = entity.getZ() - this.getZ();
                double d4 = (d2 * d2 + d3 * d3);
                entity.push(d2 / d4 * 10.0D, 0.3D, d3 / d4 * 10.0D);
                float damage = speed * 7.2F;
                entity.hurt(com.portofino.realtrainmodunofficial.registry.RtmDamageTypes.train(train), damage);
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
