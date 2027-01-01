package jp.ngt.rtm.entity.vehicle;

import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** 乗り物の共通部分 */
public abstract class EntityVehicleBase<T extends TrainConfig> extends Entity
        implements jp.ngt.rtm.modelpack.IModelSelector {
    @Override
    public net.minecraft.world.phys.Vec3 getLightProbePosition(float partialTicks) {
        return new net.minecraft.world.phys.Vec3(
            this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ());
    }

    /** 描画の記憶。描く側だけが書く */
    public final com.portofino.realtrainmodunofficial.client.render.Drawn drawn = new com.portofino.realtrainmodunofficial.client.render.Drawn();

    public static final int MAX_SEAT_ROTATION = 45;
    public static final int MAX_DOOR_MOVE = 60;
    public static final int MAX_PANTOGRAPH_MOVE = 40;
    public static final float TO_ANGULAR_VELOCITY = (float) (360.0D / Math.PI);

    public float rotationRoll;
    public float prevRotationRoll;

    public int seatRotation;
    public int doorMoveL;
    public int doorMoveR;
    public int rollsignAnimation;
    public int rollsignV;

    private int seatBoardDirection = -1;

    public int getSeatDirection() {
        return this.seatBoardDirection;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (this.seatBoardDirection < 0 && passenger instanceof net.minecraft.world.entity.player.Player) {
            float rel = Mth.wrapDegrees(passenger.getYRot() - this.getYRot());
            this.seatBoardDirection = Math.abs(rel) <= 90.0F ? 0 : 1;
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (this.getPassengers().stream().noneMatch(p -> p instanceof net.minecraft.world.entity.player.Player)) {
            this.seatBoardDirection = -1;
        }
    }
    public int pantograph_F;
    public int pantograph_B;
    public float wheelRotationR;
    public float wheelRotationL;

    /** worldObj */
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    public int field_70173_aa;
    public float field_70177_z;
    public float field_70125_A;
    /** prevRotationYaw */
    public float field_70126_B;
    public float field_70127_C;
    public Object field_70153_n;
    /** posX */
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    /** prevPosX */
    public double field_70169_q;
    public double field_70167_r;
    public double field_70166_s;
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    /** boundingBox */
    public jp.ngt.mccompat.AxisAlignedBB field_70121_D;

    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter();

    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
            new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getResourceName, this::getResourceSetForScript);

    protected final java.util.List<jp.ngt.rtm.entity.train.parts.EntityFloor> vehicleFloors = new java.util.ArrayList<>();
    protected boolean floorLoaded;

    /** この tick に回った角度 */
    private float turnedYaw;
    private float turnedPitch;
    private float viewYaw = Float.NaN;
    private float viewPitch;

    protected final jp.ngt.rtm.entity.ClientMotionBuffer motionBuffer =
        new jp.ngt.rtm.entity.ClientMotionBuffer();

    public EntityVehicleBase(EntityType<?> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.noPhysics = true;
        this.field_70170_p = new jp.ngt.mccompat.WorldCompat(level);
    }

    public abstract T getConfig();

    protected jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSetForScript() {
        return null;
    }

    @Override
    public void tick() {
        this.baseTick();
        this.prevRotationRoll = this.rotationRoll;
        if (this.level().isClientSide) {
            // 車体の再生が先
            this.updatePosAndRotationClient();
            this.updateAnimation();
        }
        this.onVehicleUpdate();
        this.updateTurn();
        this.updateFloorPositions();
        this.refreshLegacyFields();
    }

    /** 前回見た角度と比べる */
    private void updateTurn() {
        float yaw = this.getYRot();
        float pitch = this.getXRot();
        boolean known = !Float.isNaN(this.viewYaw);
        this.turnedYaw = known ? Mth.wrapDegrees(yaw - this.viewYaw) : 0.0F;
        this.turnedPitch = known ? Mth.wrapDegrees(pitch - this.viewPitch) : 0.0F;
        this.viewYaw = yaw;
        this.viewPitch = pitch;
    }

    /** プレイヤーの Yaw は車両と逆向き */
    public void turnRider(Entity rider, boolean withPitch) {
        boolean owner = rider instanceof net.minecraft.world.entity.player.Player player
            ? player.isLocalPlayer() : !this.level().isClientSide;
        if (!owner) {
            return;
        }
        if (this.turnedYaw != 0.0F) {
            rider.setYRot(rider.getYRot() - this.turnedYaw);
        }
        if (withPitch && this.turnedPitch != 0.0F) {
            rider.setXRot(Mth.clamp(rider.getXRot() - this.turnedPitch, -90.0F, 90.0F));
        }
    }

    /** スクリプト → 当たり → 重力 → 移動 */
    public void onVehicleUpdate() {
        if (this.level().isClientSide) {
            return;
        }
        if (!this.floorLoaded) {
            this.setupFloors();
        }
        this.updateServerScript();
        this.updateBlockCollisionState();
        this.updateFallState();
        this.updateMovement();
    }

    protected void updateServerScript() {
    }

    protected void updateBlockCollisionState() {
    }

    /** 高さはレールで決まる */
    protected void updateFallState() {
        this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.05D, 0.0D));
    }

    protected void updateMovement() {
    }

    /** SRG 名の欄を今の値に合わせる */
    protected void refreshLegacyFields() {
        if (this.field_70170_p == null || this.field_70170_p.level != this.level()) {
            this.field_70170_p = new jp.ngt.mccompat.WorldCompat(this.level());
        }
        this.field_70173_aa = this.tickCount;
        this.field_70126_B = this.yRotO;
        this.field_70127_C = this.xRotO;
        this.field_70177_z = this.getYRot();
        this.field_70125_A = this.getXRot();
        java.util.List<Entity> passengers = this.getPassengers();
        Entity rider = passengers.isEmpty() ? null : passengers.get(0);
        if (rider instanceof net.minecraft.world.entity.player.Player p) {
            jp.ngt.mccompat.PlayerCompat pc = jp.ngt.mccompat.PlayerCompat.of(p);
            pc.refresh();
            this.field_70153_n = pc;
        } else {
            this.field_70153_n = rider;
        }
        this.field_70169_q = this.xOld;
        this.field_70167_r = this.yOld;
        this.field_70166_s = this.zOld;
        this.field_70142_S = this.lastTickPosXPublic = this.xOld;
        this.field_70137_T = this.lastTickPosYPublic = this.yOld;
        this.field_70136_U = this.lastTickPosZPublic = this.zOld;
        this.field_70165_t = this.getX();
        this.field_70163_u = this.getY();
        this.field_70161_v = this.getZ();
        net.minecraft.world.phys.AABB bb = this.getBoundingBox();
        if (this.field_70121_D == null || this.field_70121_D.aabb != bb) {
            this.field_70121_D = new jp.ngt.mccompat.AxisAlignedBB(bb);
        }
    }

    protected void updateAnimation() {
        float speed = this.getVehicleSpeed();
        float f0 = speed * TO_ANGULAR_VELOCITY * this.getConfig().wheelRotationSpeed * this.getMoveDir();
        this.wheelRotationR = (this.wheelRotationR + f0) % 360.0F;
        this.wheelRotationL = (this.wheelRotationL + f0) % 360.0F;
    }

    public float getMoveDir() {
        return 1.0F;
    }

    protected void setupFloors() {
        this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
        this.vehicleFloors.clear();
        this.discardStrayFloors();

        this.floorLoaded = true;
        float[][] slots = this.getConfig().getSlotPos();
        if (slots == null) {
            return;
        }
        for (float[] fa : slots) {
            if (fa == null || fa.length < 3) {
                continue;
            }
            byte type = fa.length >= 4 ? (byte) fa[3] : (byte) 2;
            jp.ngt.rtm.entity.train.parts.EntityFloor floor = new jp.ngt.rtm.entity.train.parts.EntityFloor(
                    this.level(), this,
                    new float[]{fa[0], fa[1], fa[2]}, type);
            if (this.level().addFreshEntity(floor)) {
                this.vehicleFloors.add(floor);
            } else {
                this.floorLoaded = false; // 失敗したらやり直す
                break;
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (!this.level().isClientSide) {
            this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
            this.vehicleFloors.clear();
            this.discardStrayFloors();
        }
    }

    public float getVehicleSpeed() {
        return 0.0F;
    }

    public float getSpeed() {
        return this.getVehicleSpeed();
    }

    public String getModelName() {
        return this.getResourceName();
    }

    public void setModelName(String name) {
    }

    public String getDefaultName() {
        return "";
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        return this.getResourceSetForScript();
    }

    public String getModelType() {
        return jp.ngt.rtm.modelpack.cfg.TrainConfig.TYPE;
    }

    protected float barrelYaw;
    protected float barrelPitch;
    protected float recoil;
    protected double accelForward;
    protected double accelStrafe;

    public float getBarrelYaw() {
        return this.barrelYaw;
    }

    public float getBarrelPitch() {
        return this.barrelPitch;
    }

    public float getRecoil() {
        return this.recoil;
    }

    public float getAccelerationForward() {
        return (float) this.accelForward;
    }

    public float getAccelerationStrafe() {
        return (float) this.accelStrafe;
    }

    public void setBarrelYaw(float value) {
        this.barrelYaw = value;
    }

    public void setBarrelPitch(float value) {
        this.barrelPitch = value;
    }

    public void setRecoil(float value) {
        this.recoil = value;
    }

    public boolean isOnGround() {
        return this.onGround();
    }

    public boolean useInteriorLight() {
        return true;
    }

    public net.minecraft.world.phys.AABB getBoundingBox2() {
        return this.getBoundingBox();
    }

    public net.minecraft.world.phys.AABB getCollisionBox(net.minecraft.world.entity.Entity other) {
        if (other instanceof jp.ngt.rtm.entity.train.parts.EntityVehiclePart part && part.getVehicle() == this) {
            return null;
        }
        if (other instanceof jp.ngt.rtm.entity.train.EntityBogie bogie && bogie.getTrain() == this) {
            return null;
        }
        return other == null ? null : other.getBoundingBox();
    }

    private void discardStrayFloors() {
        if (this.level().isClientSide()) {
            return;
        }
        net.minecraft.world.phys.AABB area = this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D);
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor
                : this.level().getEntitiesOfClass(jp.ngt.rtm.entity.train.parts.EntityFloor.class, area)) {
            if (floor.getVehicleId() == this.getId()) {
                floor.discard();
            }
        }
    }

    public void onModelChanged() {
        if (!this.level().isClientSide()) {
            this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
            this.vehicleFloors.clear();
            this.floorLoaded = false;
        }
    }

    public void setFloor(jp.ngt.rtm.entity.train.parts.EntityFloor floor) {
        if (floor != null && floor.getVehicleId() == this.getId() && !this.vehicleFloors.contains(floor)) {
            this.vehicleFloors.add(floor);
        }
    }

    private int floorScanCooldown;

    private int expectedFloorCount() {
        T cfg = this.getConfig();
        if (cfg == null) {
            return 0;
        }
        float[][] slots = cfg.getSlotPos();
        return slots == null ? 0 : slots.length;
    }

    private void rescanFloors() {
        if (this.floorScanCooldown > 0) {
            --this.floorScanCooldown;
            return;
        }
        this.floorScanCooldown = 20;
        if (this.vehicleFloors.size() >= this.expectedFloorCount()) {
            return;
        }
        net.minecraft.world.phys.AABB area = this.getBoundingBox().inflate(64.0D, 32.0D, 64.0D);
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor
                : this.level().getEntitiesOfClass(jp.ngt.rtm.entity.train.parts.EntityFloor.class, area)) {
            this.setFloor(floor);
        }
    }

    protected void updateFloorPositions() {
        this.rescanFloors();
        if (this.vehicleFloors.isEmpty()) {
            return;
        }
        this.vehicleFloors.removeIf(f -> f == null || f.isRemoved());
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor : this.vehicleFloors) {
            floor.updatePartPos(this);
        }
    }

    public boolean shouldRiderSit() {
        return true;
    }

    public static void fixRiderPos(net.minecraft.world.entity.LivingEntity entity,
                                   net.minecraft.world.entity.Entity vehicle) {
        if (entity == null || vehicle == null) {
            return;
        }
        net.minecraft.world.phys.AABB aabb = vehicle.getBoundingBox();
        if (entity.getX() < aabb.minX || entity.getX() >= aabb.maxX
                || entity.getZ() < aabb.minZ || entity.getZ() >= aabb.maxZ) {
            return;
        }
        double range = 0.5D;
        int y = net.minecraft.util.Mth.floor(aabb.minY);
        double[][] candidates = {
                {aabb.minX - range, entity.getZ()},
                {aabb.maxX + range, entity.getZ()},
                {entity.getX(), aabb.minZ - range},
                {entity.getX(), aabb.maxZ + range}};
        for (double[] c : candidates) {
            net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(c[0], y, c[1]);
            if (entity.level().getBlockState(pos).isAir()
                    && !entity.level().getBlockState(pos.below()).isAir()) {
                entity.teleportTo(c[0], y, c[1]);
                return;
            }
        }
    }

    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dataFormatterSet;

    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set = this.getResourceSetForScript();
        if (set != null && set != this.dataFormatterSet) {
            this.dataFormatterSet = set;
            set.dataFormatter.initDataMap(this.resourceState.getDataMap());
        }
        return this.resourceState;
    }

    /** 見始めた人へ今の状態を送る */
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, this.statePayload());
    }

    /** 見ている全員へ送る */
    public void broadcastResourceState() {
        if (!this.level().isClientSide) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this, this.statePayload());
        }
    }

    private com.portofino.realtrainmodunofficial.network.VehicleStatePayload statePayload() {
        return new com.portofino.realtrainmodunofficial.network.VehicleStatePayload(
                this.getId(), this.getResourceState().writeToNBT(true));
    }

    public float getRoll() {
        return this.rotationRoll;
    }

    public void setSpeed(float par1) {
    }

    public void setRollAndSpeed(float speed, float roll) {
        this.setSpeed(speed);
        this.rotationRoll = roll;
    }

    public boolean closeGui(String par1, Object par2) {
        return true;
    }

    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    public boolean shouldUseInteriorLight() {
        int x = net.minecraft.util.Mth.floor(this.getX());
        int y = net.minecraft.util.Mth.floor(this.getY() + 0.5D);
        int z = net.minecraft.util.Mth.floor(this.getZ());
        return jp.ngt.ngtlib.util.NGTUtil.getLightValue(this.level(), x, y, z) < 7;
    }

    public int getSeatRotationRaw() {
        return this.seatRotation;
    }

    /** 引数なしだとフィールドが読めなくなる */
    public float getSeatRotation(Object... unused) {
        return (float) this.seatRotation / (float) MAX_SEAT_ROTATION;
    }

    public float getRollsignAnimation() {
        return (float) this.rollsignAnimation / 16.0F;
    }

    public void setRollsignAnimation(int destination) {
        this.rollsignV = destination * 16;
    }

    protected String getResourceName() {
        return "";
    }

    public void setDead() {
        this.discard();
    }

    public void onUpdate() {
    }

    public boolean canBePushed() {
        return false;
    }

    public boolean shouldRenderInPass(int pass) {
        if (pass == 0) {
            return true;
        }
        Object set = null;
        try {
            set = this.getModelSet();
        } catch (Throwable ignored) {
        }
        jp.ngt.rtm.render.ModelObject model = set instanceof jp.ngt.rtm.modelpack.modelset.ModelSetVehicleBaseClient<?> client
                ? client.getVehicleModel() : null;
        return model != null && (model.light || model.alphaBlend) && pass >= 0;
    }

    public int getBrightnessForRender(float partialTick) {
        return this.func_70070_b();
    }

    public void moveEntity(double x, double y, double z) {
        this.setPos(this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    public void addVelocity(double x, double y, double z) {
        this.setDeltaMovement(this.getDeltaMovement().add(x, y, z));
    }

    public void setVelocity(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
    }

    public void setPositionAndRotation(double x, double y, double z, float yaw, float pitch) {
        this.setPos(x, y, z);
        this.setRot(yaw, pitch);
    }

    /** getBrightnessForRender */
    public int func_70070_b() {
        BlockPos pos = BlockPos.containing(this.getX(), this.getY() + 0.5D, this.getZ());
        return net.minecraft.client.renderer.LevelRenderer.getLightColor(this.level(), pos);
    }

    public int func_70070_b(float partialTick) {
        return this.func_70070_b();
    }

    /** getEntityId */
    public int func_145782_y() {
        return this.getId();
    }

    /** isBeingRidden */
    public boolean func_184207_aI() {
        return !this.getPassengers().isEmpty();
    }

    /** 角度が粗いので使わない */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
    }

    public void receiveMotion(double x, double y, double z, float[] angles) {
        boolean first = this.motionBuffer.isEmpty();
        this.motionBuffer.push(x, y, z, angles);
        if (first) {
            this.updatePosAndRotationClient();
            this.setOldPosAndRot();
            this.prevRotationRoll = this.rotationRoll;
        }
    }

    protected void updatePosAndRotationClient() {
        if (this.motionBuffer.sample()) {
            this.setPos(this.motionBuffer.outX, this.motionBuffer.outY, this.motionBuffer.outZ);
            this.setRotationWrapped(this.motionBuffer.out[0], this.motionBuffer.out[1]);
            this.rotationRoll = this.motionBuffer.out[2];
        }
    }

    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch) {
        this.setPos(x, y, z);
        this.setRotationWrapped(yaw, pitch);
    }

    protected void setRotationWrapped(float yaw, float pitch) {
        this.setYRot(Mth.wrapDegrees(yaw));
        this.setXRot(Mth.wrapDegrees(pitch));
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    // 1.12.2
    public int[] getSelectorPos() {
        return this.getPos();
    }

    public float getVehicleYOffset() {
        return 0.0F;
    }

    /** モデルや色を変えた後 */
    public void updateResourceState() {
        this.onModelChanged();
        this.broadcastResourceState();
    }

    public void syncData() {
        this.updateResourceState();
    }

    public double lastTickPosXPublic, lastTickPosYPublic, lastTickPosZPublic;

    /** 編成が無ければ null */
    public Formation getFormation() {
        return null;
    }

    public VehicleNGTO getNGTO() {
        return null;
    }

    /** DataMap に種類の名前で持つ */
    public byte getVehicleState(TrainStateType type) {
        return type == null ? 0 : type.clap((byte) this.getResourceState().getDataMap().getInt(type.getLegacyName()), this);
    }

    public void setVehicleState(TrainStateType type, byte data) {
        if (type != null) {
            this.getResourceState().getDataMap().setInt(type.getLegacyName(), type.clap(data, this), 3);
        }
    }

    public void syncVehicleState(TrainStateType type, byte data) {
        this.setVehicleState(type, data);
    }

    public byte getTrainStateData(int id) {
        return this.getVehicleState(TrainState.getStateType(id));
    }

    public void setTrainStateData(int id, byte data) {
        this.setVehicleState(TrainState.getStateType(id), data);
    }

    /** 乗る人の、車両から見た位置 */
    public jp.ngt.ngtlib.math.Vec3 getRiderPos(Object passenger) {
        return this.playerPos(0);
    }

    protected final jp.ngt.ngtlib.math.Vec3 playerPos(int index) {
        float[][] pos = this.getConfig().getPlayerPos();
        if (pos == null || pos.length == 0) {
            return new jp.ngt.ngtlib.math.Vec3(0.0D, 1.0D, 0.0D);
        }
        float[] at = pos[index < pos.length ? index : 0];
        return new jp.ngt.ngtlib.math.Vec3(at[0], at[1], at[2]);
    }

    /** 降りた人を車体の横へ出す。塞がっていれば反対側 */
    public void fixRiderPosOnDismount(Object passenger, Object ridden) {
        Entity rider = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(passenger);
        Entity seat = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(ridden);
        var set = this.getModelSet();
        jp.ngt.rtm.entity.util.CollisionObj collision = set == null ? null : set.getCollisionObj();
        net.minecraft.world.phys.AABB box = collision == null ? null : jp.ngt.mccompat.AxisAlignedBB.unwrap(collision.getSizeBox());
        double left = box == null ? -2.0D : box.minX - 0.5D;
        double right = box == null ? 2.0D : box.maxX + 0.5D;
        boolean onRight = Mth.wrapDegrees(-rider.getYRot() - this.getYRot()) >= 0.0F;
        jp.ngt.ngtlib.math.Vec3 from = new jp.ngt.ngtlib.math.Vec3(seat.getX() - this.getX(), seat.getY() - this.getY(), seat.getZ() - this.getZ())
            .rotateAroundY(-this.getYRot());
        for (int i = 0; i < 2; i++) {
            jp.ngt.ngtlib.math.Vec3 to = new jp.ngt.ngtlib.math.Vec3((i == 0) == onRight ? right : left, from.getY(), from.getZ()).rotateAroundY(this.getYRot());
            if (to.length() > 16.0D) {
                return;
            }
            BlockPos.MutableBlockPos pos = BlockPos.containing(this.getX() + to.getX(), this.getY() + to.getY(), this.getZ() + to.getZ()).mutable();
            int up = 0;
            while (up < 5 && !this.level().isEmptyBlock(pos)) {
                pos.move(0, 1, 0);
                up++;
            }
            if (up < 5 || i == 1) {
                rider.teleportTo(this.getX() + to.getX(), this.getY() + to.getY() + up % 5, this.getZ() + to.getZ());
                return;
            }
        }
    }

    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        this.setPositionAndRotationDirect(x, y, z, yaw, pitch);
    }

    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport, long tick) {
        this.setPositionAndRotationDirect(x, y, z, yaw, pitch);
    }
}
