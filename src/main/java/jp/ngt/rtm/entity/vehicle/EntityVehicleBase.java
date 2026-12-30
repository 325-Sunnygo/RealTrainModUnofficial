package jp.ngt.rtm.entity.vehicle;

import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** jp.ngt.rtm.entity.vehicle.EntityVehicleBase */
public abstract class EntityVehicleBase<T extends TrainConfig> extends Entity
        implements jp.ngt.rtm.modelpack.IModelSelector {
    /** EntityVehicleBase.getBrightnessForRender */
    @Override
    public net.minecraft.world.phys.Vec3 getLightProbePosition(float partialTicks) {
        return new net.minecraft.world.phys.Vec3(
            this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ());
    }

    public static final int MAX_SEAT_ROTATION = 45;
    public static final int MAX_DOOR_MOVE = 60;
    public static final int MAX_PANTOGRAPH_MOVE = 40;
    public static final float TO_ANGULAR_VELOCITY = (float) (360.0D / Math.PI);

    public float rotationRoll;
    public float prevRotationRoll;

    /** rotation (-#MAX_SEAT_ROTATION #MAX_SEAT_ROT… */
    public int seatRotation;
    public int doorMoveL;
    public int doorMoveR;
    /** direction ( ) currentposition (1/16 ) */
    public int rollsignAnimation;
    /** direction position (= index * 16) */
    public int rollsignV;

    /** RTMU add: train script ) */
    private int seatBoardDirection = -1;

    public int getSeatDirection() {
        return this.seatBoardDirection;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (this.seatBoardDirection < 0 && passenger instanceof net.minecraft.world.entity.player.Player) {
            // player vehicle front/rear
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

    // scriptcompatibility (1.7.10 SRG directlyreference script for tick update…
    public jp.ngt.mccompat.WorldCompat field_70170_p;
    public int field_70173_aa;
    public float field_70177_z;
    public float field_70125_A;
    // prevRotationYaw / prevRotationPitch
    public float field_70126_B;
    public float field_70127_C;
    public Object field_70153_n;
    // posX / posY / posZ
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    // lastTickPosX / lastTickPosY / lastTickPosZ (train …
    public double field_70169_q;
    public double field_70167_r;
    public double field_70166_s;
    // lastTickPosX / lastTickPosY / lastTickPosZ (1.7.1…
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    // boundingBox
    public jp.ngt.mccompat.AxisAlignedBB field_70121_D;

    /** EntityVehicleBase:43 same vehicle 1 1 Scrip */
    public final jp.ngt.rtm.modelpack.ScriptExecuter scriptExecuter = new jp.ngt.rtm.modelpack.ScriptExecuter();

    private final jp.ngt.rtm.modelpack.state.ResourceState resourceState =
            new jp.ngt.rtm.modelpack.state.ResourceState(this, this::getResourceName, this::getResourceSetForScript);

    // Legacy behavior.
    protected final java.util.List<jp.ngt.rtm.entity.train.parts.EntityFloor> vehicleFloors = new java.util.ArrayList<>();
    protected boolean floorLoaded;

    public float prevRotationYawVehicle;
    public float prevRotationPitchVehicle;

    // Legacy behavior.
    /** ★ for delaybuffer (1/inc ) speed … */
    protected final jp.ngt.rtm.entity.ClientMotionBuffer motionBuffer =
        new jp.ngt.rtm.entity.ClientMotionBuffer();
    protected int vehiclePosRotationInc;
    protected double vehicleX, vehicleY, vehicleZ;
    protected float vehicleYaw, vehiclePitch, vehicleRoll;
    private boolean clientRotInit;

    public EntityVehicleBase(EntityType<?> type, Level level) {
        super(type, level);
        // Legacy behavior.
        this.noCulling = true;
        this.noPhysics = true;
        // script tick front ( rear rendering) reference
        this.field_70170_p = new jp.ngt.mccompat.WorldCompat(level);
    }

    /** getModelSet.getConfig : class */
    public abstract T getConfig();

    /** script entity.getResourceState.getResourceSet for */
    protected jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSetForScript() {
        return null;
    }

    @Override
    public void tick() {
        this.prevRotationRoll = this.rotationRoll;
        this.prevRotationYawVehicle = this.getYRot();
        this.prevRotationPitchVehicle = this.getXRot();

        this.baseTick();

        if (this.level().isClientSide) {
            this.updatePosAndRotationClient();
            this.updateAnimation();
        }

        this.onVehicleUpdate();

        if (!this.level().isClientSide) {
            if (!this.floorLoaded) {
                this.setupFloors();
            }
            this.updateMovement();
        }

        this.applyPhysicalEffect();

        // / position ★
        this.updateFloorPositions();


        // scriptcompatibility SRG update
        if (this.field_70170_p == null || this.field_70170_p.level != this.level()) {
            this.field_70170_p = new jp.ngt.mccompat.WorldCompat(this.level());
        }
        this.field_70173_aa = this.tickCount;
        // front tick angle value up front (script partialTick…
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
        // front tick position value up front (proceeddirection )
        this.field_70169_q = this.xOld;
        this.field_70167_r = this.yOld;
        this.field_70166_s = this.zOld;
        this.field_70142_S = this.xOld;
        this.field_70137_T = this.yOld;
        this.field_70136_U = this.zOld;
        this.field_70165_t = this.getX();
        this.field_70163_u = this.getY();
        this.field_70161_v = this.getZ();
        net.minecraft.world.phys.AABB bb = this.getBoundingBox();
        if (this.field_70121_D == null || this.field_70121_D.aabb != bb) {
            this.field_70121_D = new jp.ngt.mccompat.AxisAlignedBB(bb);
        }
    }

    /** updateAnimation (Client): wheelrotation / / class */
    protected void updateAnimation() {
        float speed = this.getVehicleSpeed();
        float f0 = speed * TO_ANGULAR_VELOCITY * this.getConfig().wheelRotationSpeed * this.getMoveDir();
        this.wheelRotationR = (this.wheelRotationR + f0) % 360.0F;
        this.wheelRotationL = (this.wheelRotationL + f0) % 360.0F;
    }

    public float getMoveDir() {
        return 1.0F;
    }

    /** setupFloors (Server Only): config slotPos */
    protected void setupFloors() {
        this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
        this.vehicleFloors.clear();
        // ★execute list world front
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
                    jp.ngt.rtm.entity.RTMEntities.FLOOR.get(), this.level(), this,
                    new float[]{fa[0], fa[1], fa[2]}, type);
            if (this.level().addFreshEntity(floor)) {
                this.vehicleFloors.add(floor);
            } else {
                this.floorLoaded = false;// 1つでもスポーン失敗したら、やり直し
                break;
            }
        }
    }

    /** */
    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (!this.level().isClientSide) {
            this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
            this.vehicleFloors.clear();
            this.discardStrayFloors();
        }
    }

    /** getSpeed ( for) */
    public float getVehicleSpeed() {
        return 0.0F;
    }

    /** getSpeed: vehiclespeed (block/tick) train override */
    public float getSpeed() {
        return this.getVehicleSpeed();
    }

    /** getModelName: model */
    public String getModelName() {
        return this.getResourceName();
    }

    /** setModelName: if (train/ implementation) */
    public void setModelName(String name) {
    }

    /** getDefaultName: model */
    public String getDefaultName() {
        return "";
    }

    /** getModelSet: model support ModelSet */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        return this.getResourceSetForScript();
    }

    /** getModelType: model ("ModelTrain" ) */
    public String getModelType() {
        return jp.ngt.rtm.modelpack.cfg.TrainConfig.TYPE;
    }

    // ---- original EntityVehicle (1.12 ) /vehiclescript API --…

    /** ( ) script entity.getBarrelYaw() */
    protected float barrelYaw;
    protected float barrelPitch;
    /** rear 0..1 */
    protected float recoil;
    /** frontrear/ speed script (sound_crusader ) */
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

    /** Entity.onGround method script for (RenderNGT-18 */
    public boolean isOnGround() {
        return this.onGround();
    }


    /** useInteriorLight: inner (set ) */
    public boolean useInteriorLight() {
        return true;
    }

    /** getBoundingBox */
    public net.minecraft.world.phys.AABB getBoundingBox2() {
        return this.getBoundingBox();
    }

    /** getCollisionBox: bogie/ check */
    public net.minecraft.world.phys.AABB getCollisionBox(net.minecraft.world.entity.Entity other) {
        if (other instanceof jp.ngt.rtm.entity.train.parts.EntityVehiclePart part && part.getVehicle() == this) {
            return null;
        }
        if (other instanceof jp.ngt.rtm.entity.train.EntityBogie bogie && bogie.getTrain() == this) {
            return null;
        }
        return other == null ? null : other.getBoundingBox();
    }

    /** world check entity ID */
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

    /** onModelChanged: model rear */
    public void onModelChanged() {
        if (!this.level().isClientSide()) {
            // old from ( model slotPos )
            this.vehicleFloors.stream().filter(java.util.Objects::nonNull).forEach(Entity::discard);
            this.vehicleFloors.clear();
            this.floorLoaded = false;
        }
    }

    /** setFloor: EntityFloor from register */
    public void setFloor(jp.ngt.rtm.entity.train.parts.EntityFloor floor) {
        if (floor != null && floor.getVehicleId() == this.getId() && !this.vehicleFloors.contains(floor)) {
            this.vehicleFloors.add(floor);
        }
    }

    /** to tick */
    private int floorScanCooldown;

    /** config up count */
    private int expectedFloorCount() {
        T cfg = this.getConfig();
        if (cfg == null) {
            return 0;
        }
        float[][] slots = cfg.getSlotPos();
        return slots == null ? 0 : slots.length;
    }

    /** list from */
    private void rescanFloors() {
        if (this.floorScanCooldown > 0) {
            --this.floorScanCooldown;
            return;
        }
        this.floorScanCooldown = 20;
        if (this.vehicleFloors.size() >= this.expectedFloorCount()) {
            return;
        }
        // from possible
        net.minecraft.world.phys.AABB area = this.getBoundingBox().inflate(64.0D, 32.0D, 64.0D);
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor
                : this.level().getEntitiesOfClass(jp.ngt.rtm.entity.train.parts.EntityFloor.class, area)) {
            this.setFloor(floor);
        }
    }

    /** / position tick tick … */
    protected void updateFloorPositions() {
        // ★ return state …
        this.rescanFloors();
        if (this.vehicleFloors.isEmpty()) {
            return;
        }
        // (client )
        this.vehicleFloors.removeIf(f -> f == null || f.isRemoved());
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor : this.vehicleFloors) {
            floor.updatePartPos(this);
        }
    }

    /** fixRiderPos: inner AABB outer */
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
        // AABB outer 4 direction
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

    /** 今の色と DataMap を、この車両を見始めたプレイヤーへ渡す */
    @Override
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) {
        super.startSeenByPlayer(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, this.statePayload());
    }

    /** 色や名前を変えた後、見ている全員へ渡す */
    public void broadcastResourceState() {
        if (!this.level().isClientSide) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(this, this.statePayload());
        }
    }

    private com.portofino.realtrainmodunofficial.network.VehicleStatePayload statePayload() {
        return new com.portofino.realtrainmodunofficial.network.VehicleStatePayload(
                this.getId(), this.getResourceState().writeToNBT(true));
    }

    /** originalgetRoll: */
    public float getRoll() {
        return this.rotationRoll;
    }

    /** originalsetSpeed: if (train override) */
    public void setSpeed(float par1) {
    }

    /** originalsetRollAndSpeed */
    public void setRollAndSpeed(float speed, float roll) {
        this.setSpeed(speed);
        this.vehicleRoll = roll;
    }

    /** originalcloseGui */
    public boolean closeGui(String par1, Object par2) {
        return true;
    }

    /** originalgetPos: {entityId, -1, 0} */
    public int[] getPos() {
        return new int[]{this.getId(), -1, 0};
    }

    /** originalshouldUseInteriorLight: inner */
    public boolean shouldUseInteriorLight() {
        int x = net.minecraft.util.Mth.floor(this.getX());
        int y = net.minecraft.util.Mth.floor(this.getY() + 0.5D);
        int z = net.minecraft.util.Mth.floor(this.getZ());
        return jp.ngt.ngtlib.util.NGTUtil.getLightValue(this.level(), x, y, z) < 7;
    }

    // ---- originalscriptcompatibility API ---- RTM script (Render.…

    /** #seatRotation value (-45 45) */
    public int getSeatRotationRaw() {
        return this.seatRotation;
    }

    /**
     * 1.12.2 本家の getSeatRotation() (-1.0〜1.0)。
     * 引数無しの getter にすると Nashorn がフィールドより優先し、1.7.10 本家どおり
     * entity.seatRotation で -45〜45 を読むスクリプトが壊れるので、可変長引数で受ける。
     */
    public float getSeatRotation(Object... unused) {
        return (float) this.seatRotation / (float) MAX_SEAT_ROTATION;
    }

    /** EntityTrainBase.getRollsignAnimation: direction */
    public float getRollsignAnimation() {
        return (float) this.rollsignAnimation / 16.0F;
    }

    /** EntityTrainBase.setRollsignAnimation: direction */
    public void setRollsignAnimation(int destination) {
        this.rollsignV = destination * 16;
    }

    /** ResourceState.getResourceName for (model ) */
    protected String getResourceName() {
        return "";
    }

    // ---- scriptcompatibility (1.7.10/1.12 SRG method) ----

    /** setDead */
    public void setDead() {
        this.discard();
    }

    /** onUpdate tick processing */
    public void onUpdate() {
    }

    /** canBePushed */
    public boolean canBePushed() {
        return false;
    }

    /** shouldRenderInPass: light/alphaBlend model path */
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
                ? client.vehicleModel : null;
        return model != null && (model.light || model.alphaBlend) && pass >= 0;
    }

    /** getBrightnessForRender(float) */
    public int getBrightnessForRender(float partialTick) {
        return this.func_70070_b();
    }

    /** moveEntity: position delta */
    public void moveEntity(double x, double y, double z) {
        this.setPos(this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    /** addVelocity */
    public void addVelocity(double x, double y, double z) {
        this.setDeltaMovement(this.getDeltaMovement().add(x, y, z));
    }

    /** setVelocity */
    public void setVelocity(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
    }

    /** Entity.setPositionAndRotation */
    public void setPositionAndRotation(double x, double y, double z, float yaw, float pitch) {
        this.setPos(x, y, z);
        this.setRot(yaw, pitch);
    }

    /** getBrightnessForRender (packed lightmap; */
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

    /** EntityVehicleBase.setPositionAndRotation2 ( */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        this.vehiclePosRotationInc = steps;
        this.vehicleX = x;
        this.vehicleY = y;
        this.vehicleZ = z;
        if (!this.clientRotInit) {
            // rear onlypacketvalue for ( float sync)
            this.vehicleYaw = yaw;
            this.vehiclePitch = pitch;
        }
        // delaybuffer float sync value
        this.motionBuffer.push(x, y, z, this.vehicleYaw, this.vehiclePitch, this.vehicleRoll);
    }

    /** updatePosAndRotationClient (client ) */
    /** client */
    protected boolean isClientRotInit() {
        return this.clientRotInit;
    }

    /** client */
    protected void snapClientRotation(float yaw, float pitch) {
        this.vehicleYaw = yaw;
        this.vehiclePitch = pitch;
        this.setRot(yaw, pitch);
        this.yRotO = yaw;
        this.xRotO = pitch;
        this.prevRotationYawVehicle = yaw;
        this.prevRotationPitchVehicle = pitch;
        this.clientRotInit = true;
    }

    protected void updatePosAndRotationClient() {
        if (!this.clientRotInit) {
            this.clientRotInit = true;
            this.setRot(this.vehicleYaw, this.vehiclePitch);
            this.yRotO = this.vehicleYaw;
            this.xRotO = this.vehiclePitch;
            this.rotationRoll = this.vehicleRoll;
            this.prevRotationRoll = this.vehicleRoll;
        }
        // ★ delaybuffer position play speed
        if (this.motionBuffer.sample()) {
            this.setPos(this.motionBuffer.outX, this.motionBuffer.outY, this.motionBuffer.outZ);
            this.setRot(this.motionBuffer.outYaw, this.motionBuffer.outPitch);
            this.rotationRoll = this.motionBuffer.outRoll;
            this.vehiclePosRotationInc = 0;
            return;
        }
        if (this.vehiclePosRotationInc > 0) {
            float d0 = 1.0F / (float) this.vehiclePosRotationInc;
            double x = this.getX() + (this.vehicleX - this.getX()) * d0;
            double y = this.getY() + (this.vehicleY - this.getY()) * d0;
            double z = this.getZ() + (this.vehicleZ - this.getZ()) * d0;
            // rotation position same 1/inc (179→-179 ) …
            float yaw = this.getYRot() + Mth.wrapDegrees(this.vehicleYaw - this.getYRot()) * d0;
            float pitch = this.getXRot() + (this.vehiclePitch - this.getXRot()) * d0;
            this.rotationRoll += (this.vehicleRoll - this.rotationRoll) * d0;
            --this.vehiclePosRotationInc;
            this.setPos(x, y, z);
            this.setRot(yaw, pitch);
        }
    }

    protected void onVehicleUpdate() {
    }

    protected void updateMovement() {
    }

    protected void applyPhysicalEffect() {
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

    // ---- 1.12.2 本家の EntityVehicleBase にあるメソッド ----

    public int[] getSelectorPos() {
        return this.getPos();
    }

    public float getVehicleYOffset() {
        return 0.0F;
    }

    /** モデルや色を変えた後の反映 */
    public void updateResourceState() {
        this.onModelChanged();
        this.broadcastResourceState();
    }

    public void syncData() {
        this.updateResourceState();
    }
}
