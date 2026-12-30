package jp.ngt.rtm.entity.train;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.train.util.BogieController;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.FormationEntry;
import jp.ngt.rtm.entity.train.util.FormationManager;
import jp.ngt.rtm.entity.train.util.TrainSpeedManager;
import jp.ngt.rtm.entity.train.util.TrainState;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Base64;

/** jp.ngt.rtm.entity.train.EntityTrainBase (KaizP */
public abstract class EntityTrainBase extends EntityVehicleBase<TrainConfig> {
    private static final EntityDataAccessor<Integer> DATA_BOGIE0 =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOGIE1 =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_BYTE_ARRAY =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> DATA_SPEED =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> DATA_CAB_DIR =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<String> DATA_MODEL_NAME =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.STRING);
    /** PacketVehicleMovement (setRollAndSpeed) : */
    private static final EntityDataAccessor<Float> DATA_ROLL =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.FLOAT);
    /** PacketVehicleMovement : / float sync */
    private static final EntityDataAccessor<Float> DATA_YAW =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_PITCH =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.FLOAT);
    /** (slotPos): train directly set */
    private static final EntityDataAccessor<String> DATA_SEATS =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.STRING);
    /** formation (Formation) clientsync PacketFormation */
    private static final EntityDataAccessor<String> DATA_FORMATION =
            SynchedEntityData.defineId(EntityTrainBase.class, EntityDataSerializers.STRING);

    public static final short MAX_AIR_COUNT = 2880;
    public static final short MIN_AIR_COUNT = 2480;
    public static final float TRAIN_WIDTH = 2.75F;
    public static final float TRAIN_HEIGHT = 1.25F - 0.0625F;// レールに合わせ高さ修正
    /** (slotPos) vehicle inner Y set */
    public static final double INTERIOR_FLOOR_OFFSET = -0.875D;
    /** driving height JSON playerPos_Y set */
    public static final double DRIVER_SEAT_Y_OFFSET = -0.2D;

    public BogieController bogieController = new BogieController();
    private Formation formation;

    private float trainSpeed;
    /** notch x -18 */
    public int brakeCount = 72;
    public int brakeAirCount = MAX_AIR_COUNT;
    public boolean complessorActive;

    private float wave;

    private TrainConfig configCache;

    public EntityTrainBase(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** TrainConfig : VehicleDefinition (Phase… */
    @Override
    public TrainConfig getConfig() {
        if (this.configCache == null) {
            // ★speed JSON (KaizPatchX TrainConfig maxSpee…
            this.configCache = jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter.get(this.getModelName());
        }
        return this.configCache;
    }

    public String getModelName() {
        return this.entityData.get(DATA_MODEL_NAME);
    }

    @Override
    protected String getResourceName() {
        return this.getModelName();
    }

    /** getModelSet compatibility (script getConfig reference) */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet() {
        return jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getTrainModelSet(this.getModelName());
    }

    /** ModelSetBase.serverSE */
    private jp.ngt.rtm.sound.SoundUpdaterTrain soundUpdater;

    @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
    public jp.ngt.rtm.sound.SoundUpdaterTrain getSoundUpdater() {
        if (this.soundUpdater == null) {
            this.soundUpdater = new jp.ngt.rtm.sound.SoundUpdaterTrain(this);
        }
        return this.soundUpdater;
    }

    /** Script engine is resolved from the entity's ModelSet each call. */
    public javax.script.ScriptEngine getServerScriptEngine() {
        return this.getModelSet().serverSE;
    }

    /** script entity.getResourceState.getResourceSet.getC… */
    @Override
    protected jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSetForScript() {
        return this.getModelSet();
    }

    @Override
    public float getVehicleSpeed() {
        return this.getSpeed();
    }

    @Override
    public float getMoveDir() {
        int i = this.getTrainDirection();
        if (this.getBogie(i) != null) {
            boolean b0 = this.getBogie(i).isFront();
            return ((i == 0 && b0) || (i == 1 && !b0)) ? 1.0F : -1.0F;
        }
        return 1.0F;
    }

    private void playDoorSound(boolean open) {
        if (this.getModelSet() instanceof jp.ngt.rtm.modelpack.modelset.ModelSetVehicleBase<?> set) {
            jp.ngt.rtm.RTMCore.proxy.playSound(this, open ? set.sound_doorOpen : set.sound_doorClose, 1.0F, 1.0F);
        }
    }

    /** updateAnimation (Client): / / */
    @Override
    protected void updateAnimation() {
        super.updateAnimation();

        if (this.getTrainDirection() == 0 && this.seatRotation > -MAX_SEAT_ROTATION) {
            --this.seatRotation;
        }
        if (this.getTrainDirection() == 1 && this.seatRotation < MAX_SEAT_ROTATION) {
            ++this.seatRotation;
        }

        // (direction ): frame = index rollsignAni…
        this.setRollsignAnimation(this.getTrainStateData(TrainStateType.State_Destination.id));
        if (this.rollsignAnimation > this.rollsignV) {
            --this.rollsignAnimation;
        } else if (this.rollsignAnimation < this.rollsignV) {
            ++this.rollsignAnimation;
        }

        int doorState = this.getTrainStateData(TrainStateType.State_Door.id);
        if ((doorState & 1) == 1) {
            if (this.doorMoveR < MAX_DOOR_MOVE) {
                if (this.doorMoveR == 0) {
                    this.playDoorSound(true);
                }
                ++this.doorMoveR;
            }
        } else if (this.doorMoveR > 0) {
            if (this.doorMoveR == MAX_DOOR_MOVE) {
                this.playDoorSound(false);
            }
            --this.doorMoveR;
        }
        if ((doorState & 2) == 2) {
            if (this.doorMoveL < MAX_DOOR_MOVE) {
                if (this.doorMoveL == 0) {
                    this.playDoorSound(true);
                }
                ++this.doorMoveL;
            }
        } else if (this.doorMoveL > 0) {
            if (this.doorMoveL == MAX_DOOR_MOVE) {
                this.playDoorSound(false);
            }
            --this.doorMoveL;
        }

        int pantoState = this.getTrainStateData(TrainStateType.State_Pantograph.id);
        if (pantoState == TrainState.Pantograph_Down.data) {
            if (this.pantograph_F < MAX_PANTOGRAPH_MOVE) {
                ++this.pantograph_F;
            }
            if (this.pantograph_B < MAX_PANTOGRAPH_MOVE) {
                ++this.pantograph_B;
            }
        } else {
            // up catenary height catenary 0 ( up ) toreturn
            int[] ia = this.getPantographMaxHeight();
            if (this.pantograph_F > ia[0]) {
                --this.pantograph_F;
            } else if (this.pantograph_F < ia[0]) {
                this.pantograph_F = ia[0] == 0 ? this.pantograph_F + 1 : ia[0];
            }
            if (this.pantograph_B > ia[1]) {
                --this.pantograph_B;
            } else if (this.pantograph_B < ia[1]) {
                this.pantograph_B = ia[1] == 0 ? this.pantograph_B + 1 : ia[1];
            }
        }
    }

    private static final int[] PANTO_POS_ZERO = new int[]{0, 0};

    /** cached max pantograph height, reused across calls */
    private int[] pantoMaxCache = new int[2];

    /** getPantographMaxHeight: up height (0= up ) */
    protected int[] getPantographMaxHeight() {
        TrainConfig config = this.getConfig();
        if (config == null || config.pantoPos == null) {
            return PANTO_POS_ZERO;
        }
        // Reuse cache array; minimum size is 2
        int size = Math.max(2, config.pantoPos.length);
        if (this.pantoMaxCache.length < size) {
            this.pantoMaxCache = new int[size];
        }
        int[] ia = this.pantoMaxCache;
        for (int i = 0; i < config.pantoPos.length; ++i) {
            float[] fa = config.pantoPos[i];
            if (fa == null || fa.length < 4 || fa[3] <= 0.0F || fa[2] == fa[3]) {
                continue;
            }
            double trainY = this.getY() + TRAIN_HEIGHT;
            jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(fa[0], fa[3], fa[1])
                    .rotateAroundX(this.getXRot())
                    .rotateAroundY(this.getYRot());
            double y = jp.ngt.rtm.electric.WireManager.INSTANCE.getWireY(this.level(),
                    this.getYRot(), this.getX() + vec.getX(), trainY + vec.getY(), this.getZ() + vec.getZ());
            ia[i] = (int) ((y - (trainY + fa[3])) / (fa[2] - fa[3]) * MAX_PANTOGRAPH_MOVE);
        }
        return ia;
    }

    /** updateATS: ATS check 100tick stop */
    protected void updateATS() {
        if (this.atsCount > 0) {
            ++this.atsCount;
            if (this.atsCount >= 100) {
                this.stopTrain(false);
                this.atsCount = 0;
            }
        }
    }

    /** spawnSmoke: SL (client only) */
    protected void spawnSmoke() {
        TrainConfig config = this.getConfig();
        if (config == null || config.smoke == null || !this.level().isClientSide()) {
            return;
        }
        float speed = Math.abs(this.getSpeed());
        int notch = this.getNotch();
        net.minecraft.util.RandomSource random = this.level().getRandom();

        for (Object[] entry : config.smoke) {
            if (entry == null || entry.length < 6) {
                continue;
            }
            jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(
                    toDouble(entry[0]), toDouble(entry[1]), toDouble(entry[2]))
                    .rotateAroundX(this.getXRot())
                    .rotateAroundY(this.getYRot());
            double min = toDouble(entry[4]);
            double max = toDouble(entry[5]);
            // max stop
            int amount = speed > 0.05F ? (int) max : (notch > 0 ? (int) min + 3 : (int) min);
            net.minecraft.core.particles.ParticleOptions particle = resolveParticle(entry[3]);
            if (particle == null) {
                continue;
            }
            double smokeSpeed = entry.length >= 7 ? toDouble(entry[6]) : 0.0625D;
            for (int j = 0; j < amount; ++j) {
                double px = this.getX() + vec.getX() + random.nextFloat() * 0.5D - 0.25D;
                double py = this.getY() + vec.getY();
                double pz = this.getZ() + vec.getZ() + random.nextFloat() * 0.5D - 0.25D;
                double vx = (random.nextDouble() * 2.0D - 1.0D) * smokeSpeed;
                double vz = (random.nextDouble() * 2.0D - 1.0D) * smokeSpeed;
                this.level().addParticle(particle, px, py, pz, vx, 0.25D, vz);
            }
        }
    }

    private static double toDouble(Object o) {
        return o instanceof Number n ? n.doubleValue() : 0.0D;
    }

    /** 1.7.10 ("largesmoke" ) 1.21 ParticleOpt… */
    private static net.minecraft.core.particles.ParticleOptions resolveParticle(Object name) {
        String s = name == null ? "" : String.valueOf(name).toLowerCase(java.util.Locale.ROOT);
        return switch (s) {
            case "largesmoke", "large_smoke" -> net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE;
            case "smoke", "normal_smoke" -> net.minecraft.core.particles.ParticleTypes.SMOKE;
            case "cloud" -> net.minecraft.core.particles.ParticleTypes.CLOUD;
            case "flame" -> net.minecraft.core.particles.ParticleTypes.FLAME;
            case "lava" -> net.minecraft.core.particles.ParticleTypes.LAVA;
            case "splash" -> net.minecraft.core.particles.ParticleTypes.SPLASH;
            case "" -> null;
            default -> net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE;
        };
    }

    /** moveTrain: formation movement */
    protected void moveTrain() {
        if (this.formation != null && this.formation.isFrontCar(this)) {
            this.formation.updateTrainMovement();
        }
    }

    // ---- driving GUI ( ) setspeed ---- JSON from …

    public void setModelName(String name) {
        this.entityData.set(DATA_MODEL_NAME, name == null ? "" : name);
        this.configCache = null;
    }

    public void spawnTrain(Level world) {
        // DATA_YAW/PITCH initial value (default 0 sync …
        if (!world.isClientSide) {
            this.entityData.set(DATA_YAW, this.getYRot());
            this.entityData.set(DATA_PITCH, this.getXRot());
        }
        // spawn bogie
        this.bogieController.createBogie(world, this);
        this.bogieController.setupBogiePos(this);
        this.bogieController.spawnBogies(world, this);
        world.addFreshEntity(this);
        this.formation = FormationManager.getInstance(world.isClientSide).createNewFormation(this);
        // up : setupBogiePos ( ) for bogie …
        if (!world.isClientSide) {
            this.bogieController.moveTrainWithBogie(this, null, 0.0F, true);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BOGIE0, 0);
        builder.define(DATA_BOGIE1, 0);
        builder.define(DATA_BYTE_ARRAY, Base64.getEncoder().encodeToString(new byte[16]));
        builder.define(DATA_SPEED, 0.0F);
        builder.define(DATA_CAB_DIR, (byte) 0);
        builder.define(DATA_MODEL_NAME, "");
        builder.define(DATA_ROLL, 0.0F);
        builder.define(DATA_YAW, 0.0F);
        builder.define(DATA_PITCH, 0.0F);
        builder.define(DATA_SEATS, "");
        builder.define(DATA_FORMATION, "");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        CompoundTag entryData = new CompoundTag();
        this.writeFormationData(entryData);
        nbt.put("FormationEntry", entryData);

        nbt.putInt("trainDir", this.getTrainDirection());
        nbt.putString("byteArray", this.entityData.get(DATA_BYTE_ARRAY));
        nbt.putByte("cabDir", this.entityData.get(DATA_CAB_DIR));
        nbt.putString("modelName", this.getModelName());
        nbt.put("State", this.getResourceState().writeToNBT());
    }

    private void writeFormationData(CompoundTag nbt) {
        if (this.formation == null) {
            return;
        }
        FormationEntry entry = this.formation.getEntry(this);
        if (entry != null) {
            nbt.putLong("FormationId", this.formation.id);
            nbt.putByte("EntryPos", entry.entryId);
            nbt.putByte("EntryDir", entry.dir);
            nbt.putInt("FormationSize", this.formation.size());
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        this.readFormationData(nbt.getCompound("FormationEntry"));
        this.setTrainDirection(nbt.getInt("trainDir"));
        this.entityData.set(DATA_BYTE_ARRAY, nbt.getString("byteArray"));
        this.entityData.set(DATA_CAB_DIR, nbt.getByte("cabDir"));
        this.setModelName(nbt.getString("modelName"));
        this.getResourceState().readFromNBT(nbt.getCompound("State"));
        this.updateCollisionSize();
        // from sync /
        this.entityData.set(DATA_YAW, this.getYRot());
        this.entityData.set(DATA_PITCH, this.getXRot());
    }

    private void readFormationData(CompoundTag nbt) {
        long id = nbt.getLong("FormationId");
        byte pos = nbt.getByte("EntryPos");
        byte dir = nbt.getByte("EntryDir");
        int size = nbt.getInt("FormationSize");
        FormationManager fm = FormationManager.getInstance(this.level().isClientSide);
        Formation f0 = fm.getFormation(id);
        if (f0 == null || pos < 0 || pos >= f0.size()) {
            if (f0 != null) {
                // 読み込まれていない間に編成が短くなった
                this.formation = fm.createNewFormation(this);
            } else if (nbt.contains("FormationId")) {
                this.formation = fm.createNewFormation(this, id, pos, dir, size);
            } else {
                this.formation = fm.createNewFormation(this);
            }
        } else {
            this.formation = f0;
            f0.setTrain(this, pos, dir);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (this.level().isClientSide && this.formation != null) {
            this.formation.forgetTrain(this);
        }
        // chunk ( chunk )
        if (!this.level().isClientSide && this.chunkLoaderLastChunk != Long.MIN_VALUE) {
            com.portofino.realtrainmodunofficial.world.TrainChunkLoader.release(this, this.chunkLoaderLastChunk);
            this.chunkLoaderLastChunk = Long.MIN_VALUE;
        }
        if (!this.level().isClientSide && reason.shouldDestroy()) {
            this.bogieController.setDead();
            if (this.formation != null) {
                try {
                    this.formation.onRemovedTrain(this);
                } catch (IndexOutOfBoundsException e) {
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "[RTMU] 編成からの車両除去に失敗", e);
                }
            }
        }
    }

    // ---- (client ) ---- trainitem class (original ) …

    /** vehicle script (sound_*.js) clientdedicated */
    private javax.script.ScriptEngine soundScriptEngine;
    /** script load 1 flag ( vehicle tick ) */
    private boolean attemptedSoundScriptLoad;

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.getSoundUpdater().update();
            // : player vehicle movement ( )
            com.portofino.realtrainmodunofficial.client.StandingRideClient.tick(this);
        } else {
            this.tickServerScript();
            // ATS : vehicle down rail signal State_Signal (original…
            this.updateRailSignalPickup();
            this.syncFormationData();
        }
    }

    private int lastSignalBlockX = Integer.MIN_VALUE;
    private int lastSignalBlockY = Integer.MIN_VALUE;
    private int lastSignalBlockZ = Integer.MIN_VALUE;
    private jp.ngt.rtm.rail.TileEntityLargeRailCore cachedSignalRailCore;

    /** ATS (Phase 1): vehicle down rail (jp.ngt.rtm.rail.TileE… */
    private void updateRailSignalPickup() {
        int bx = net.minecraft.util.Mth.floor(this.getX());
        int by = net.minecraft.util.Mth.floor(this.getY() + 1.0D);
        int bz = net.minecraft.util.Mth.floor(this.getZ());
        jp.ngt.rtm.rail.TileEntityLargeRailCore core = this.cachedSignalRailCore;
        if (core == null || core.isRemoved()
                || bx != this.lastSignalBlockX || by != this.lastSignalBlockY || bz != this.lastSignalBlockZ) {
            jp.ngt.rtm.rail.TileEntityLargeRailBase rail =
                    jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailFromCoordinates(
                            this.level(), this.getX(), this.getY() + 1.0D, this.getZ());
            core = rail != null ? rail.getRailCore() : null;
            this.cachedSignalRailCore = core;
            this.lastSignalBlockX = bx;
            this.lastSignalBlockY = by;
            this.lastSignalBlockZ = bz;
        }
        if (core != null) {
            this.setSignal(core.getSignal());
        }
    }

    /** serverScriptPath (Server_*.js) tick execute */
    private void tickServerScript() {
        // Fast path: skip script overhead if no engine is bound
        javax.script.ScriptEngine engine = this.getServerScriptEngine();
        if (engine == null) {
            return;
        }
        // Legacy behavior: use the same executer flow for parity
        this.scriptExecuter.updateScript(engine, this);
    }

    private long lastSyncedFormationId = Long.MIN_VALUE;
    private int lastSyncedEntryId = Integer.MIN_VALUE;
    private int lastSyncedEntryDir = Integer.MIN_VALUE;
    private int lastSyncedFormationSize = Integer.MIN_VALUE;
    private boolean hasSyncedFormation = false;

    /** server: formation positioninfo client (value sync ) */
    private void syncFormationData() {
        if (this.formation != null) {
            FormationEntry entry = this.formation.getEntry(this);
            if (entry != null) {
                long fid = this.formation.id;
                int eid = entry.entryId;
                int dir = entry.dir;
                int size = this.formation.size();
                if (this.hasSyncedFormation && fid == this.lastSyncedFormationId
                        && eid == this.lastSyncedEntryId && dir == this.lastSyncedEntryDir
                        && size == this.lastSyncedFormationSize) {
                    return;
                }
                this.lastSyncedFormationId = fid;
                this.lastSyncedEntryId = eid;
                this.lastSyncedEntryDir = dir;
                this.lastSyncedFormationSize = size;
                this.hasSyncedFormation = true;
                String data = fid + "|" + eid + "|" + dir + "|" + size;
                if (!data.equals(this.entityData.get(DATA_FORMATION))) {
                    this.entityData.set(DATA_FORMATION, data);
                }
                return;
            }
        }
        if (this.hasSyncedFormation && this.lastSyncedFormationId == -1L) {
            return;
        }
        this.lastSyncedFormationId = -1L;
        this.hasSyncedFormation = true;
        if (!this.entityData.get(DATA_FORMATION).isEmpty()) {
            this.entityData.set(DATA_FORMATION, "");
        }
    }

    /** client: formation from Formation */
    private void applyClientFormationData(String data) {
        if (data == null || data.isEmpty()) {
            if (this.formation != null) {
                this.formation.forgetTrain(this);
            }
            this.formation = null;
            return;
        }
        String[] parts = data.split("\\|");
        if (parts.length != 4) {
            return;
        }
        long id;
        byte pos;
        byte dir;
        int size;
        try {
            id = Long.parseLong(parts[0]);
            pos = Byte.parseByte(parts[1]);
            dir = Byte.parseByte(parts[2]);
            size = Integer.parseInt(parts[3]);
        } catch (NumberFormatException e) {
            return;
        }
        if (size <= 0 || pos < 0 || pos >= size) {
            return;
        }
        FormationManager fm = FormationManager.getInstance(true);
        Formation f = fm.getFormation(id);
        if (this.formation != null && this.formation != f) {
            this.formation.forgetTrain(this);
        }
        if (f == null) {
            // formation 1 client
            this.formation = fm.createNewFormation(this, id, pos, dir, size);
            return;
        }
        // count (coupling/ ) → array existing vehicle
        if (f.size() != size) {
            FormationEntry[] resized = new FormationEntry[size];
            System.arraycopy(f.entries, 0, resized, 0, Math.min(f.entries.length, size));
            f.entries = resized;
        }
        // position fromregister ( register )
        for (int i = 0; i < f.entries.length; ++i) {
            FormationEntry e = f.entries[i];
            if (e != null && this.equals(e.train) && i != pos) {
                f.entries[i] = null;
            }
        }
        f.setTrain(this, pos, dir);
        this.formation = f;
    }

    @Override
    protected void onVehicleUpdate() {
        this.updateSpeed();

        if (this.existBogies()) {
            this.bogieController.updateBogies();
        }

        // (original client )
        if (this.level().isClientSide) {
            if (this.complessorActive) {
                ++this.brakeAirCount;
                if (this.brakeAirCount >= MAX_AIR_COUNT) {
                    this.complessorActive = false;
                    String cpFin = this.getModelSet().getConfig() instanceof TrainConfig cfg
                            ? cfg.sound_CpFin : null;
                    jp.ngt.rtm.RTMCore.proxy.playSound(this, cpFin == null ? "rtm:train.cp_fin" : cpFin, 1.0F, 1.0F);
                }
            } else if (this.brakeAirCount < MIN_AIR_COUNT) {
                this.complessorActive = true;
            }
            this.spawnSmoke();
        } else {
            this.updateATS();
        }
    }

    @Override
    protected void updateMovement() {
        if (this.formation != null && this.formation.isFrontCar(this)) {
            this.formation.updateTrainMovement();
        }
    }

    /** chunk previouschunk (ChunkPos.toLong) */
    private long chunkLoaderLastChunk = Long.MIN_VALUE;

    @Override
    protected void applyPhysicalEffect() {
        // / float sync (updateMovement every tick )
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_YAW, this.getYRot());
            this.entityData.set(DATA_PITCH, this.getXRot());
            // Legacy behavior.
            if (this.tickCount % 10 == 0) {
                boolean loaderOn = this.getTrainStateData(TrainState.TrainStateType.State_ChunkLoader.id) != 0
                        && this.formation != null && this.formation.isFrontCar(this);
                this.chunkLoaderLastChunk = com.portofino.realtrainmodunofficial.world.TrainChunkLoader
                        .update(this, loaderOn, this.chunkLoaderLastChunk);
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.99D));

        // Legacy behavior.
        boolean onRail = this.existBogies()
                && ((this.getBogie(0) != null && this.getBogie(0).hasRailMap())
                    || (this.getBogie(1) != null && this.getBogie(1).hasRailMap()));
        float pitch = this.getXRot();
        if (!onRail) {
            float f0 = 0.125F;
            if (pitch > 0.0F) {
                pitch -= f0;
            } else if (pitch < 0.0F) {
                pitch += f0;
            }
            if (Math.abs(pitch) < f0) {
                pitch = 0.0F;
            }
            this.setXRot(pitch);
        }

        if (this.existBogies()) {
            this.getBogie(0).setXRot(pitch);
            this.getBogie(1).setXRot(pitch * -1.0F);
        }
    }

    // BC fromcall
        public void updateRoll(float par1) {
        // ★ ( ) alldelete horizontal
        this.rotationRoll = 0.0F;
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_ROLL, this.rotationRoll);
        }
    }

    /** rate (0.0 = , 1.0 = ) */
    public float getBrakeRatio() {
        int maxBrakeCount = (this.getConfig().deccelerations.length - 1) * 18;
        if (maxBrakeCount <= 0) {
            return this.brakeCount > 0 ? 1.0F : 0.0F;
        }
        float ratio = (float) this.brakeCount / (float) maxBrakeCount;
        return Math.max(0.0F, Math.min(1.0F, ratio));
    }

    protected void updateSpeed() {
        if (this.atsBraking) {
            this.updateAtsBrake();
            return;
        }

        int notch = this.getNotch();

        float speed = this.trainSpeed;
        boolean isBrakeDisabled = true;

        // processing, all vehicle
        if (notch < 0) {
            int max = notch * -18;
            if (this.brakeCount < max) {
                ++this.brakeCount;
                if (this.level().isClientSide) {
                    --this.brakeAirCount;
                }
            } else if (this.brakeCount > max) {
                this.brakeCount -= (this.brakeCount - max > 1) ? 2 : 1;
            }
        } else {
            if (this.brakeCount > 0) {
                if (speed <= 0.0F) {
                    isBrakeDisabled = false;
                }
                this.brakeCount -= 2;
            } else if (this.brakeCount < 0) {
                this.brakeCount = 0;
            }
        }

        // speedprocessing, only
        if (this.isControlCar()) {
            if (isBrakeDisabled && !this.level().isClientSide) {
                TrainConfig cfg = this.getConfig();
                float acceleration = TrainSpeedManager.getAcceleration(this, notch, Math.abs(speed), cfg);
                TrainState dir = this.getTrainState(10);
                if ((dir == TrainState.Direction_Back && speed > 0) || (dir == TrainState.Direction_Front && speed < 0)) {
                    acceleration = Math.abs(acceleration);
                }
                if (dir == TrainState.Direction_Back) {
                    acceleration *= -1;
                }

                speed += acceleration;

                if (notch >= 0)// ブレーキ解
                {
                    float deceleration;
                    if (this.getXRot() == 0.0F) {
                        float f1 = -cfg.deccelerations[0];
                        deceleration = speed > 0.0F ? f1 : (speed < 0.0F ? -f1 : 0.0F);
                    } else// 坂
                    {
                        float dec = 0.0125F;
                        float f2 = (this.getTrainDirection() == 0) ? dec : -dec;
                        deceleration = NGTMath.sin(this.getXRot()) * f2;
                    }
                    speed -= deceleration;
                }

                this.setSpeed(speed);
            }
        }
    }

    /** coupling vehicle distance */
    public double getDefaultDistanceToConnectedTrain(EntityTrainBase par1) {
        double d0 = this.getConfig().trainDistance;
        double d1 = par1.getConfig().trainDistance;
        return d0 + d1;
    }

    /** vehicle couplingpossible distanceinner */
    public boolean inConnectableRange(EntityTrainBase par1) {
        double d0 = this.getDefaultDistanceToConnectedTrain(par1);
        return this.distanceToSqr(par1) <= d0 * d0;
    }

    // ===== ( set ) =====

    /** UUID → set server DATA_SEATS client sync */
    private final java.util.Map<java.util.UUID, float[]> seatOffsets = new java.util.HashMap<>();

    public boolean hasSeat(Entity rider) {
        return rider != null && this.seatOffsets.containsKey(rider.getUUID());
    }

    public boolean isSeatOccupied(float[] pos) {
        for (float[] p : this.seatOffsets.values()) {
            if (Math.abs(p[0] - pos[0]) < 0.01F && Math.abs(p[1] - pos[1]) < 0.01F && Math.abs(p[2] - pos[2]) < 0.01F) {
                return true;
            }
        }
        return false;
    }

    /** (Server Only) */
    public boolean mountToSeat(Player player, float[] partPos) {
        return this.mountEntityToSeat(player, partPos);
    }

    /** optional entity (Server Only) */
    public boolean mountEntityToSeat(net.minecraft.world.entity.Entity entity, float[] partPos) {
        if (this.level().isClientSide || this.isSeatOccupied(partPos) || this.hasPassenger(entity)) {
            return false;
        }
        this.seatOffsets.put(entity.getUUID(), partPos.clone());
        this.syncSeats();
        boolean ok = entity.startRiding(this, true);
        if (!ok) {
            this.seatOffsets.remove(entity.getUUID());
            this.syncSeats();
        }
        return ok;
    }

    /** set ( ) / null */
    @javax.annotation.Nullable
    public float[] getSeatOffset(net.minecraft.world.entity.Entity rider) {
        float[] s = this.seatOffsets.get(rider.getUUID());
        return s == null ? null : s.clone();
    }

    private void syncSeats() {
        if (this.level().isClientSide) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        this.seatOffsets.forEach((id, p) -> {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(id).append('|').append(p[0]).append('|').append(p[1]).append('|').append(p[2]);
        });
        this.entityData.set(DATA_SEATS, sb.toString());
    }

    private void readSeats(String s) {
        this.seatOffsets.clear();
        if (s == null || s.isEmpty()) {
            return;
        }
        for (String entry : s.split(";")) {
            String[] t = entry.split("\\|");
            if (t.length == 4) {
                try {
                    this.seatOffsets.put(java.util.UUID.fromString(t[0]),
                            new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (this.seatOffsets.containsKey(passenger.getUUID())) {
            return true;
        }
        // driving ( ) 1 only
        // avoid stream allocation on hot path
        for (Entity p : this.getPassengers()) {
            if (!this.seatOffsets.containsKey(p.getUUID())) return false;
        }
        return true;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && this.seatOffsets.remove(passenger.getUUID()) != null) {
            this.syncSeats();
        }
    }

    /** inner Y (world) */
    public double getInteriorFloorY() {
        double[] levels = this.getInteriorFloorLevels();
        if (levels.length > 0) {
            return this.getY() + levels[0];
        }
        return this.getY() + TRAIN_HEIGHT + INTERIOR_FLOOR_OFFSET;
    }

    /** cached interior floor levels, invalidated on config change */
    private transient double[] cachedFloorLevels = null;
    private transient int cachedFloorConfigHash = 0;

    /** inner height ( Y) */
    public double[] getInteriorFloorLevels() {
        TrainConfig cfg = this.getConfig();
        int cfgHash = cfg != null ? cfg.hashCode() : 0;
        if (this.cachedFloorLevels != null && this.cachedFloorConfigHash == cfgHash) {
            return this.cachedFloorLevels;
        }
        float[][] slots = cfg == null ? null : cfg.getSlotPos();
        if (slots == null || slots.length == 0) {
            this.cachedFloorLevels = EMPTY_FLOOR_LEVELS;
            this.cachedFloorConfigHash = cfgHash;
            return EMPTY_FLOOR_LEVELS;
        }
        java.util.TreeSet<Double> set = new java.util.TreeSet<>();
        for (float[] slot : slots) {
            if (slot != null && slot.length >= 2 && Float.isFinite(slot[1])) {
                // 1/16 from
                set.add(Math.round(slot[1] * 16.0F) / 16.0D);
            }
        }
        if (set.isEmpty()) {
            this.cachedFloorLevels = EMPTY_FLOOR_LEVELS;
            this.cachedFloorConfigHash = cfgHash;
            return EMPTY_FLOOR_LEVELS;
        }
        double[] out = new double[set.size()];
        int i = 0;
        for (double d : set) {
            out[i++] = d;
        }
        this.cachedFloorLevels = out;
        this.cachedFloorConfigHash = cfgHash;
        return out;
    }

    private static final double[] EMPTY_FLOOR_LEVELS = new double[0];

    /** coordinates (x=width, y= , z= ) worldcoordinates convert */
    public net.minecraft.world.phys.Vec3 localToWorldVec(double lx, double ly, double lz) {
        Vec3 v = new Vec3(lx, ly, lz);
        v = v.rotateAroundZ(-this.rotationRoll);
        v = v.rotateAroundX(this.getXRot());
        v = v.rotateAroundY(this.getYRot());
        return new net.minecraft.world.phys.Vec3(
                this.getX() + v.getX(), this.getY() + v.getY(), this.getZ() + v.getZ());
    }

    /** #localToWorldVec worldcoordinates coordinates */
    public net.minecraft.world.phys.Vec3 worldToLocalVec(double wx, double wy, double wz) {
        Vec3 v = new Vec3(wx - this.getX(), wy - this.getY(), wz - this.getZ());
        v = v.rotateAroundY(-this.getYRot());
        v = v.rotateAroundX(-this.getXRot());
        v = v.rotateAroundZ(this.rotationRoll);
        return new net.minecraft.world.phys.Vec3(v.getX(), v.getY(), v.getZ());
    }

    /** set worldposition (#positionRider position same Y +… */
    public net.minecraft.world.phys.Vec3 getSeatWorldPos(float[] seat) {
        net.minecraft.world.phys.Vec3 w = localToWorldVec(seat[0], seat[1], seat[2]);
        return new net.minecraft.world.phys.Vec3(w.x, w.y + 0.15D, w.z);
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (this.hasPassenger(rider)) {
            // ( set): EntityVehiclePart.updatePartPos same…
            float[] seat = this.seatOffsets.get(rider.getUUID());
            if (seat != null) {
                Vec3 sv = new Vec3(seat[0], seat[1], seat[2]);
                sv = sv.rotateAroundZ(-this.rotationRoll);
                sv = sv.rotateAroundX(this.getXRot());
                sv = sv.rotateAroundY(this.getYRot());
                // EntityFloor height (floorY + 0.15)
                double seatY = this.getY() + sv.getY() + 0.15D;
                move.accept(rider,
                        this.getX() + sv.getX(),
                        seatY,
                        this.getZ() + sv.getZ());
                return;
            }
            float[][] pos = this.getConfig().getPlayerPos();
            if (pos == null || pos.length == 0) {
                move.accept(rider, this.getX(), this.getY() + 1.0D, this.getZ());
                return;
            }
            int dir = this.entityData.get(DATA_CAB_DIR);
            // playerPos 1 vehicle (E257 ) frontrear sameposition
            int index = dir < pos.length ? dir : 0;
            Vec3 v31 = new Vec3(pos[index][0], pos[index][1], pos[index][2]);
            v31 = v31.rotateAroundZ(-this.rotationRoll);
            v31 = v31.rotateAroundX(this.getXRot());
            v31 = v31.rotateAroundY(this.getYRot());
            // height playerPos (JSON, train Y different) …
            move.accept(rider,
                    this.getX() + v31.getX(),
                    this.getY() + v31.getY() + DRIVER_SEAT_Y_OFFSET,
                    this.getZ() + v31.getZ());
        }
    }

    /** updateRiderPosition RTMU entity processing */
    public void updateRiderPosition() {
    }

    /** func_145781_i (KaizPatchX no-op) */
    public void func_145781_i(int par1) {
    }

    /** attackEntityFrom : / */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.level().isClientSide || this.isRemoved()) {
            return false;
        }
        if (source.getEntity() instanceof Player player) {
            if (player.getAbilities().instabuild
                    || player.getMainHandItem().getItem() instanceof com.portofino.realtrainmodunofficial.item.CrowbarItem) {
                this.kill();
                return true;
            }
        }
        return false;
    }

    /** EntityBogie ( coupling ) */
    /** interactFirst: right model */
    @Override
    public InteractionResult interact(Player player, net.minecraft.world.InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (this.level().isClientSide()) {
                com.portofino.realtrainmodunofficial.ClientHooks.openEntityModelSelectScreen(this);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interact(player, hand);
    }

    protected InteractionResult interactTrain(EntityBogie bogie, Player player) {
        if (!this.level().isClientSide) {
            // 本家 riddenByEntity: 他の人が運転台にいる車両は操作できない (座席の客は数えない)
            for (Entity rider : this.getPassengers()) {
                if (rider != player && !this.hasSeat(rider)) {
                    return InteractionResult.SUCCESS;
                }
            }
            int id1 = bogie.getBogieId();
            net.minecraft.world.item.ItemStack itemstack = player.getMainHandItem();
            // バールは本家と同じ。レンチは連結モードと自動連結だけで、連結解除はしない。
            boolean wrench = itemstack.getItem() instanceof com.portofino.realtrainmodunofficial.item.RtmWrenchItem
                && id1 >= 0 && this.getConnectedTrain(id1) == null;
            if (wrench || itemstack.getItem() instanceof com.portofino.realtrainmodunofficial.item.CrowbarItem) {
                if (id1 >= 0) {
                    if (this.getConnectedTrain(id1) == null) {
                        if (bogie.isActivated) {
                            if (this.getNotch() == 0) {
                                this.setTrainDirection(id1);
                                this.setNotch(1);
                                jp.ngt.ngtlib.io.NGTLog.sendChatMessage(player, "message.train.start_auto_concatenation");
                            } else {
                                jp.ngt.ngtlib.io.NGTLog.sendChatMessage(player, "message.train.already_concatenation_mode");
                            }
                        } else {
                            bogie.isActivated = true;
                            jp.ngt.ngtlib.io.NGTLog.sendChatMessage(player, "message.train.concatenation_mode");
                        }
                    } else {
                        this.formation.onDisconnectedTrain(this, id1);
                        jp.ngt.ngtlib.io.NGTLog.sendChatMessage(player, "message.train.deconcatenation");
                    }
                }
            } else if (!itemstack.isEmpty()
                    && itemstack.getItem() instanceof com.portofino.realtrainmodunofficial.item.MotormanItem) {
                // Legacy behavior.
                boolean driverSeatFree = this.getPassengers().stream().allMatch(this::hasSeat);
                if (id1 >= 0 && driverSeatFree) {
                    jp.ngt.rtm.entity.npc.EntityMotorman motorman =
                            jp.ngt.rtm.entity.RTMEntities.MOTORMAN.get().create(this.level());
                    if (motorman != null) {
                        motorman.moveTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
                        if (this.level().addFreshEntity(motorman)) {
                            this.mountEntityToTrain(motorman, id1);
                            if (!player.getAbilities().instabuild) {
                                itemstack.shrink(1);
                            }
                        }
                    }
                }
            } else if (id1 >= 0) {
                this.mountEntityToTrain(player, id1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** driving ( driving item sameprocessing) */
    public void boardDriverSeat(Entity entity, int direction) {
        this.mountEntityToTrain(entity, direction);
    }

    /** formation driving */
    private boolean terminating;

    public boolean isTerminating() {
        return this.terminating;
    }

    public void setTerminating(boolean value) {
        this.terminating = value;
    }

    public boolean isDriverSeatFree() {
        // avoid stream allocation on hot path
        for (Entity p : this.getPassengers()) {
            if (!this.hasSeat(p)) return false;
        }
        return true;
    }

    private void mountEntityToTrain(Entity entity, int direction) {
        if (this.isControlCar()) {
            this.setTrainDirection(direction);
            if (this.formation != null && this.formation.size() > 1) {
                byte data = this.getTrainStateData(TrainStateType.State_Direction.id);
                byte newData = this.getCabDirection() == this.getTrainDirection() ? data : (byte) (data ^ 2);
                this.setTrainStateData_NoSync(TrainStateType.State_Direction.id, newData);
            }
        }
        this.entityData.set(DATA_CAB_DIR, (byte) direction);
        // Legacy behavior.
        // ( ) EntityFloor (slotPos )
        if (entity instanceof net.minecraft.world.entity.player.Player player
                && this.hasPassenger(entity)) {
            // Comment translated.
            return;
        }
        if (this.isDriverSeatFree()) {
            this.seatOffsets.remove(entity.getUUID());
            entity.startRiding(this);
            return;
        }
        // EntityFloor (original EntityFloor.interactFirst )
        for (jp.ngt.rtm.entity.train.parts.EntityFloor floor : this.vehicleFloors) {
            if (floor == null || !floor.isAlive()) {
                continue;
            }
            if (floor.getSeatType() == 0) {
                continue; // 運転台フロア (床) には乗れない
            }
            if (floor.getPassengers().isEmpty() && entity.startRiding(floor, true)) {
                return;
            }
        }
        // driving (original driverSeatFree false )
        this.seatOffsets.remove(entity.getUUID());
        entity.startRiding(this);
    }

    
    public void connectTrain(EntityBogie par1, EntityBogie par2) {
        if (!this.level().isClientSide && par2.getTrain() != null) {
            int id1 = par1.getBogieId();
            int id2 = par2.getBogieId();
            if (id1 >= 0 && id2 >= 0 && this.getConnectedTrain(id1) == null && par2.getTrain().getFormation() != null) {
                this.formation.connectTrain(this, par2.getTrain(), id1, id2, par2.getTrain().getFormation());
                this.level().levelEvent(1022, par1.blockPosition(), 0);
                Player driver = this.getFirstPassenger() instanceof Player p0 ? p0
                    : par2.getTrain().getFirstPassenger() instanceof Player p1 ? p1 : null;
                if (driver != null) {
                    jp.ngt.ngtlib.io.NGTLog.sendChatMessage(driver, "message.train.concatenated");
                }
            }
        }
    }

    public float getSpeed() {
        return this.entityData.get(DATA_SPEED);
    }

    public void setSpeed(float par1) {
        if (this.level().isClientSide) {
            this.trainSpeed = par1;
        } else if (this.isControlCar() && this.formation != null) {
            this.formation.setSpeed(par1);
        }
    }

    public void setSpeed_NoSync(float par1) {
        if (this.trainSpeed != par1) {
            this.trainSpeed = par1;
            this.entityData.set(DATA_SPEED, par1);
        }
    }

    public void stopTrain(boolean changeSpeed) {
        if (this.formation != null) {
            this.setEBNotch();
            if (changeSpeed) {
                this.setSpeed(0.0F);
            }
        }
    }

    public boolean isControlCar() {
        int data = this.getTrainStateData(TrainStateType.State_Direction.id);
        return data == TrainState.Direction_Front.data || data == TrainState.Direction_Back.data;
    }

    public boolean existBogies() {
        return this.getBogie(0) != null && this.getBogie(1) != null;
    }

    public EntityBogie getBogie(int bogieId) {
        if (this.bogieController.getBogie(bogieId) == null) {
            EntityDataAccessor<Integer> id = bogieId == 0 ? DATA_BOGIE0 : DATA_BOGIE1;
            Entity entity = this.level().getEntity(this.entityData.get(id));
            if (entity instanceof EntityBogie bogie) {
                this.bogieController.setBogie(bogieId, bogie);
            }
        }
        return this.bogieController.getBogie(bogieId);
    }

    /** EntityBogie fromcall */
    public void setBogie(int id, EntityBogie bogie) {
        this.bogieController.setBogie(id, bogie);
        this.entityData.set(id == 0 ? DATA_BOGIE0 : DATA_BOGIE1, bogie.getId());
        if (this.collisionWidth > 0.0F) {
            bogie.setBogieSize(this.collisionWidth, TRAIN_HEIGHT);
        }
    }

    /** サーバー側の当たり判定の幅。0 = 既定 */
    private float collisionWidth;

    @Override
    public void onModelChanged() {
        super.onModelChanged();
        this.updateCollisionSize();
    }

    /** 台車間や車体が短い車両は当たり判定も小さくする (本家 onModelChanged) */
    private void updateCollisionSize() {
        if (this.level().isClientSide) {
            return;
        }
        TrainConfig cfg = this.getConfig();
        float[][] pos = cfg.getBogiePos();
        float half = Math.abs(pos[0][2] - pos[1][2]) * 0.5F;
        float body = (float) (cfg.trainDistance / 3.0D * 2.0D);
        float width = Math.min(TRAIN_WIDTH, Math.min(half, body));
        if (width <= 0.0F) {
            width = TRAIN_WIDTH;
        }
        if (width != this.collisionWidth) {
            this.collisionWidth = width;
            this.refreshDimensions();
        }
        for (int i = 0; i < 2; i++) {
            EntityBogie bogie = this.bogieController.getBogie(i);
            if (bogie != null) {
                bogie.setBogieSize(width, TRAIN_HEIGHT);
            }
        }
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return this.collisionWidth <= 0.0F ? super.getDimensions(pose)
            : net.minecraft.world.entity.EntityDimensions.scalable(this.collisionWidth, TRAIN_HEIGHT);
    }

    
    public EntityTrainBase getConnectedTrain(int par1) {
        if (this.formation != null) {
            FormationEntry entry = this.formation.getEntry(this);
            if (entry == null) {
                return null;
            }
            int pos = entry.entryId;
            int dif = (par1 == 0) ? -1 : 1;
            if (entry.dir == 1) {
                dif *= -1;
            }
            pos += dif;
            if (pos < 0 || pos >= this.formation.size()) {
                return null;
            }
            FormationEntry connected = this.formation.get(pos);
            if (connected != null) {
                return connected.train;
            }
        }
        return null;
    }

    public Formation getFormation() {
        return this.formation;
    }

    public void setFormation(Formation par1) {
        this.formation = par1;
    }

    private String cachedStateRaw;
    private byte[] cachedStateBytes;

    private byte[] getByteArray() {
        String raw = this.entityData.get(DATA_BYTE_ARRAY);
        if (raw.equals(this.cachedStateRaw) && this.cachedStateBytes != null) {
            return this.cachedStateBytes;
        }
        byte[] ba = Base64.getDecoder().decode(raw);
        if (ba.length < 16) {
            ba = new byte[16];
        }
        this.cachedStateRaw = raw;
        this.cachedStateBytes = ba;
        return ba;
    }

    private byte clampTrainStateData(int id, byte data) {
        TrainStateType trainStateType = TrainState.getStateType(id);
        if (trainStateType == TrainStateType.State_Notch) {
            TrainConfig cfg = this.getConfig();
            return NGTMath.clamp(data, (byte) -(cfg.deccelerations.length - 1), (byte) cfg.maxSpeed.length);
        } else {
            return NGTMath.clamp(data, trainStateType.min, trainStateType.max);
        }
    }

    private byte getByteFromDataWatcher(int par1) {
        byte[] ba = this.getByteArray();
        return this.clampTrainStateData(par1, ba[par1]);
    }

    private byte setByteToDataWatcher(int par1, byte par2) {
        byte data = this.clampTrainStateData(par1, par2);
        byte[] ba = this.getByteArray();
        if (ba[par1] == data) {
            return data;
        }
        ba[par1] = data;
        String encoded = Base64.getEncoder().encodeToString(ba);
        this.cachedStateRaw = encoded;
        this.cachedStateBytes = ba;
        this.entityData.set(DATA_BYTE_ARRAY, encoded);
        return data;
    }

    public byte getCabDirection() {
        return this.entityData.get(DATA_CAB_DIR);
    }

    /** 0:front, 1:rear */
    public int getTrainDirection() {
        return this.getByteFromDataWatcher(TrainStateType.State_TrainDir.id);
    }

    public void setTrainDirection(int par1) {
        if (this.formation == null) {
            this.setTrainDirection_NoSync((byte) par1);
        } else {
            this.formation.setTrainDirection((byte) par1, this);
        }
    }

    public void setTrainDirection_NoSync(byte par1) {
        byte data = this.setByteToDataWatcher(TrainStateType.State_TrainDir.id, par1);
        int id2 = 1 - data;
        if (id2 < 2 && this.existBogies()) {
            this.getBogie(data).setFront(true);
            this.getBogie(id2).setFront(false);
        }
    }

    public int getNotch() {
        return this.getByteFromDataWatcher(TrainStateType.State_Notch.id);
    }

    private static final String SOUND_LEVER = "rtm:train.lever";

    /** EntityTrainBase.atsCount (ATS check ) */
    public int atsCount;

    public boolean addNotch(Entity driver, int par2) {
        if (par2 != 0) {
            int i = this.getNotch();
            if (this.setNotch(i + par2)) {
                String sound = this.getConfig().sound_Notch;
                jp.ngt.rtm.RTMProxy.playSoundAtEntity(driver, sound == null ? SOUND_LEVER : sound);
                // Legacy behavior.
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recNotch(driver, par2);
                return true;
            }
        }
        return false;
    }

    /** 逆転器の音。本家は運転士のクライアントだけで鳴らす。 */
    public void playReversalSound(net.minecraft.server.level.ServerPlayer driver) {
        String sound = this.getConfig().sound_Reversal;
        jp.ngt.rtm.RTMProxy.playSoundTo(driver, sound == null ? SOUND_LEVER : sound);
    }

    protected void playBrakeReleaseSound(boolean isStrong) {
        TrainConfig config = this.getConfig();
        jp.ngt.rtm.RTMCore.proxy.playSound(this, isStrong ? config.sound_BrakeRelease : config.sound_BrakeRelease2,
                1.0F, 1.0F, jp.ngt.rtm.RTMConfig.trainBrakeReleaseSoundRange);
    }

    public boolean setNotch(int par1) {
        if (this.isControlCar()) {
            byte notch = this.clampTrainStateData(TrainStateType.State_Notch.id, (byte) par1);
            int prevNotch = this.getNotch();
            if (prevNotch != notch) {
                this.setByteToDataWatcher(TrainStateType.State_Notch.id, notch);
                // ブレーキを緩めると編成全体で緩解音。全部緩めたら強、途中なら弱
                if (prevNotch < 0 && notch - prevNotch > 0 && !this.level().isClientSide()) {
                    if (this.formation == null) {
                        this.playBrakeReleaseSound(notch >= 0);
                    } else {
                        this.formation.getTrainStream().forEach(train -> train.playBrakeReleaseSound(notch >= 0));
                    }
                }
                return true;
            }
        }
        return false;
    }

    /** number ( ) vehicle count */
    public int getEmergencyBrakeNotch() {
        try {
            int steps = this.getConfig().deccelerations.length;
            if (steps > 1) {
                return -(steps - 1);
            }
        } catch (Throwable ignored) {
            // etc.
        }
        return -8;   // 本家 EnumNotch.emergency_brake と同じ既定
    }

    public void setEBNotch() {
        int prevNotch = this.getNotch();
        int ebNotch = this.getEmergencyBrakeNotch();
        if (prevNotch != ebNotch) {
            this.setByteToDataWatcher(TrainStateType.State_Notch.id, (byte) ebNotch);
        }
    }

    public int getSignal() {
        return this.getByteFromDataWatcher(TrainStateType.State_Signal.id);
    }

    public void setSignal(int par1) {
        int signal = this.getSignal();
        if (par1 > 0 && signal != -1) {
            this.setByteToDataWatcher(TrainStateType.State_Signal.id, (byte) par1);
        }
    }

    /** 0:direction 1:notch 2:signal 4:door 5:light 6:pan… */
    public byte getTrainStateData(int id) {
        return this.getByteFromDataWatcher(id);
    }

    public TrainState getTrainState(int id) {
        return TrainState.getState(id, this.getTrainStateData(id));
    }

    public void setTrainStateData(int id, byte data) {
        if (this.formation == null && this.level() != null) {
            this.formation = FormationManager.getInstance(this.level().isClientSide).createNewFormation(this);
        }
        if (this.formation != null) {
            this.formation.setTrainStateData(id, data, this);
        }
    }

    public void setTrainStateData_NoSync(int id, byte data) {
        this.setByteToDataWatcher(id, data);
    }

    // ---- originalscriptcompatibility API ---- RTM script entity…

    /** EntityVehicleBase.getVehicleState */
    public byte getVehicleState(TrainState.TrainStateType type) {
        return type == null ? 0 : this.getTrainStateData(type.id);
    }

    /** getVehicleState int */
    public byte getVehicleState(int stateTypeId) {
        return this.getTrainStateData(stateTypeId);
    }

    /** EntityVehicleBase.setVehicleState */
    public void setVehicleState(TrainState.TrainStateType type, byte data) {
        if (type != null) {
            this.setTrainStateData(type.id, data);
        }
    }

    /** setVehicleState int (script id call ) */
    public void setVehicleState(int stateTypeId, int data) {
        this.setTrainStateData(stateTypeId, (byte) data);
    }

    /** 1.7.10 Entity.setDead 互換 */
    public void setDead() {
        this.discard();
    }

    /** 1.7.10 Entity.addVelocity 互換 */
    public void addVelocity(double x, double y, double z) {
        this.setDeltaMovement(this.getDeltaMovement().add(x, y, z));
        this.hasImpulse = true;
    }

    /** 1.7.10 Entity.setVelocity 互換 */
    public void setVelocity(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
    }

    /** EntityVehicleBase.syncVehicleState: client */
    public void syncVehicleState(TrainState.TrainStateType type, byte data) {
        if (type != null) {
            this.syncTrainStateData(type.id, data);
        }
    }

    /** EntityTrainBase.syncNotch: value */
    public void syncNotch(int notchInc) {
        if (notchInc == 0) {
            return;
        }
        if (this.level().isClientSide) {
            this.sendControl("sync_notch", notchInc);
        } else {
            this.addNotch(null, notchInc);
        }
    }

    /** EntityTrainBase.getCouplerYaw: coupling vehicle angle ( */
    public float getCouplerYaw(int dir) {
        EntityTrainBase conTrain = this.getConnectedTrain(dir);
        if (conTrain == null) {
            return 0.0F;
        }
        float dif = NGTMath.getAngleD(this.getZ(), this.getX(), conTrain.getZ(), conTrain.getX());
        float angle = NGTMath.wrapAngle(dif - (this.getYRot() + (dir == 0 ? 0.0F : 180.0F)));
        return angle + (Math.abs(angle) > 90.0F ? 180.0F : 0.0F);
    }

    /** serversyncrear client speed reflect */
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_SPEED.equals(key) && this.level().isClientSide) {
            this.trainSpeed = this.entityData.get(DATA_SPEED);
        }
        if (DATA_ROLL.equals(key) && this.level().isClientSide) {
            this.vehicleRoll = this.entityData.get(DATA_ROLL);
            this.motionBuffer.setLatestRotation(this.vehicleYaw, this.vehiclePitch, this.vehicleRoll);
        }
        if (DATA_YAW.equals(key) && this.level().isClientSide) {
            float yaw = this.entityData.get(DATA_YAW);
            this.vehicleYaw = yaw;
            this.motionBuffer.setLatestRotation(this.vehicleYaw, this.vehiclePitch, this.vehicleRoll);
            // ★ tick 1 frame packet …
            if (!this.isClientRotInit()) {
                this.snapClientRotation(yaw, this.entityData.get(DATA_PITCH));
            }
        }
        if (DATA_PITCH.equals(key) && this.level().isClientSide) {
            this.vehiclePitch = this.entityData.get(DATA_PITCH);
            this.motionBuffer.setLatestRotation(this.vehicleYaw, this.vehiclePitch, this.vehicleRoll);
        }
        if (DATA_MODEL_NAME.equals(key)) {
            this.configCache = null;
            if (this.soundUpdater != null) {
                this.soundUpdater.onModelChanged();
            }
        }
        if (DATA_SEATS.equals(key) && this.level().isClientSide) {
            this.readSeats(this.entityData.get(DATA_SEATS));
        }
        if (DATA_FORMATION.equals(key) && this.level().isClientSide) {
            this.applyClientFormationData(this.entityData.get(DATA_FORMATION));
        }
    }

    /** originalsyncTrainStateData: client from statesync */
    public void syncTrainStateData(int id, byte data) {
        if (this.level().isClientSide) {
            this.sendControl("sync_state", id << 8 | data & 0xFF);
        } else {
            this.setTrainStateData(id, data);
        }
    }

    private void sendControl(String action, int value) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.TrainControlPayload(this.getId(), action, value));
    }

    /** originalsetSignal2: State_Signal directly */
    public void setSignal2(int par1) {
        if (par1 == -1) {
            this.atsCount = 0;
        }
        this.setByteToDataWatcher(TrainStateType.State_Signal.id, (byte) par1);
    }

    /** originalgetMountedYOffset */
    public double getMountedYOffset() {
        return this.getBbHeight() - 0.93F;
    }

    /** originalisChunkLoaderEnable */
    public boolean isChunkLoaderEnable() {
        return this.getTrainStateData(TrainStateType.State_ChunkLoader.id) > 0;
    }

    /** originalgetModelType */
    public String getModelType() {
        return "ModelTrain";
    }

    /** originalgetSubType */
    public String getSubType() {
        TrainConfig cfg = this.getConfig();
        return cfg != null ? cfg.getSubType() : "";
    }

    // ---- 1.12.2 本家の EntityTrainBase にあるメソッド ----

    private static final float ATS_DECEL_FALLBACK = 0.005F;
    private boolean atsBraking;
    private float atsTargetSpeed;
    private float atsDecelPerTick;

    /** targetSpeed まで ATS で減速する。releaseAtsBrake() まで続く */
    public void engageAtsBrake(float targetSpeed) {
        if (this.isControlCar()) {
            this.atsBraking = true;
            this.atsTargetSpeed = targetSpeed;
            float[] decels = this.getConfig().deccelerations;
            float decel = decels == null || decels.length == 0 ? 0.0F
                    : Math.abs(decels[Math.max(decels.length - 2, 0)]);
            this.atsDecelPerTick = decel > 0.0F ? decel : ATS_DECEL_FALLBACK;
        }
    }

    public void releaseAtsBrake() {
        if (this.isControlCar()) {
            this.atsBraking = false;
        }
    }

    public boolean isAtsBraking() {
        return this.atsBraking;
    }

    private void updateAtsBrake() {
        if (this.level().isClientSide || !this.isControlCar()) {
            return;
        }
        float current = this.getSpeed();
        float limit = Math.abs(this.atsTargetSpeed);
        if (Math.abs(current) > limit + 1.0E-3F) {
            float sign = Math.signum(current);
            float ratio = Math.min(1.0F, Math.abs(current - this.atsTargetSpeed) / 0.05F);
            float next = current - sign * this.atsDecelPerTick * (0.3F + 0.7F * ratio);
            this.setSpeed(Math.signum(next) != sign || Math.abs(next) < limit ? this.atsTargetSpeed : next);
        } else if (Math.abs(current) > limit) {
            this.setSpeed(Math.signum(current) * limit);
        }
    }

    public void setEmergencyBrake() {
        this.setEBNotch();
    }

    /** 台車のエンティティ ID。無ければ 0 */
    public int getBogieEntityId(int bogieId) {
        EntityBogie bogie = this.getBogie(bogieId);
        return bogie == null ? 0 : bogie.getId();
    }

    @Override
    public float getVehicleYOffset() {
        return TRAIN_HEIGHT;
    }
}
