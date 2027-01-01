package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import com.portofino.realtrainmodunofficial.item.WireItem;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.math.Mat3;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.RTMResource;
import jp.ngt.rtm.entity.vehicle.EntityLift;
import jp.ngt.rtm.entity.vehicle.LiftMotion;
import jp.ngt.rtm.modelpack.cfg.MechanismConfig;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 歯車・滑車・電動機など (1.12.2) */
public class TileEntityMechanism extends InstalledObjectBlockEntity {
    private static final MechanismConfig DUMMY = MechanismConfig.getDummy();
    /** 電線をつなぐ相手を待つ滑車 */
    private static TileEntityMechanism SELECT_TARGET;

    private final ResourceState wireState = new ResourceState(RTMResource.WIRE, this);
    protected Direction side = Direction.UP;
    protected byte dir;
    private BlockPos pulleySource;
    /** 相手がまだ持ち主 (x がエンティティ番号) */
    private boolean toPlayer;
    public boolean invertWirePos;

    /** [上, 南, 西, 北, 東] */
    protected final float[] outputSpeeds = new float[5];
    protected float inputSpeed;
    /** [0]: 面 → 今の向き, [1]: 逆 */
    protected final Direction[][] indexConverter = new Direction[2][6];
    public boolean isPowered;
    protected BlockPos inputSource;
    private boolean needUpdate = true;

    public Vec3 wirePosDst = Vec3.ZERO, wirePosSrc = Vec3.ZERO, wirePosDstOpposite = Vec3.ZERO;
    private TileEntityMechanism dstMecha, srcMecha;
    public float totalDistance, distanceOffset;
    public float wirePosAngle;
    private Vec3 normal;

    /** 描画用 */
    public final float[] rotations = new float[6];
    public long prevTime;
    public float wireMove;

    /** 先に作って後から置く */
    public TileEntityMechanism() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.MECHANISM.get().defaultBlockState());
    }

    public TileEntityMechanism(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.MECHANISM.get(), pos, state);
        this.setDefinition("", InstalledObjectCategory.MECHANISM, 0.0F);
    }

    /** 設置物として置いていた頃の物を置き直す */
    public static void replace(Level level, BlockPos pos, InstalledObjectBlockEntity old) {
        CompoundTag tag = old.savePlain();
        tag.putByte("side", (byte) Direction.UP.get3DDataValue());
        tag.putByte("dir", (byte) old.getDir());
        level.setBlock(pos, RealTrainModUnofficialBlocks.MECHANISM.get().defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof TileEntityMechanism tile) {
            tile.loadPlain(tag);
            tile.sendPacket();
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.side = Direction.from3DDataValue(tag.contains("side") ? tag.getByte("side") : 1);
        this.dir = tag.getByte("dir");
        int[] source = tag.getIntArray("source");
        this.pulleySource = source.length == 3 ? new BlockPos(source[0], source[1], source[2]) : null;
        this.toPlayer = tag.getBoolean("source_player");
        this.invertWirePos = tag.getBoolean("invert");
        this.wireState.readFromNBT(tag.getCompound("wire_state"));
        this.normal = null;
        this.needUpdate = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByte("side", (byte) this.side.get3DDataValue());
        tag.putByte("dir", this.dir);
        if (this.getMechanismType() == MechanismType.PULLEY) {
            if (this.pulleySource != null) {
                tag.putIntArray("source", new int[]{this.pulleySource.getX(), this.pulleySource.getY(), this.pulleySource.getZ()});
                tag.putBoolean("source_player", this.toPlayer);
            }
            tag.putBoolean("invert", this.invertWirePos);
            tag.put("wire_state", this.wireState.writeToNBT());
        }
    }

    public void update() {
        if (this.srcMecha != null && this.srcMecha.isRemoved() && this.at(this.pulleySource) != null) {
            this.needUpdate = true;
        }
        if (this.needUpdate) {
            this.calcIndex();
            // 接続先が読み込まれるまで待つ
            this.needUpdate = this.getMechanismType() == MechanismType.PULLEY && !this.calcWirePos();
        }
        this.updateSpeed();
    }

    /** 読み込んでいない所は null */
    private TileEntityMechanism at(BlockPos pos) {
        return pos != null && this.level.isLoaded(pos) && this.level.getBlockEntity(pos) instanceof TileEntityMechanism tile ? tile : null;
    }

    private void updateSpeed() {
        MechanismConfig cfg = this.getMechanismConfig();
        this.isPowered = cfg.useRedstonePower && this.level.hasNeighborSignal(this.worldPosition);
        this.inputSpeed = this.getInput(cfg);
        this.setOutputs(cfg, this.inputSpeed, this.isPowered);
    }

    private float getInput(MechanismConfig cfg) {
        if (cfg.type == MechanismType.POWER) {
            return cfg.maxSpeed;
        }
        // 軸 (r = 0) は後ろからだけ
        if (cfg.radius > 0.0F && (cfg.type == MechanismType.GEAR || cfg.type == MechanismType.PULLEY)) {
            float speed = cfg.type == MechanismType.GEAR ? this.getGearInput() : this.getPulleyInput();
            if (speed != 0.0F) {
                return speed;
            }
        }
        TileEntityMechanism back = this.at(this.worldPosition.relative(this.side.getOpposite()));
        return back == null ? 0.0F : back.getOutput(this.side);
    }

    /** 横でかみ合う歯車から。逆に回る */
    private float getGearInput() {
        this.inputSource = null;
        for (int i = 2; i < 6; ++i) {
            BlockPos pos = this.worldPosition.relative(this.indexConverter[0][i]);
            TileEntityMechanism gear = this.at(pos);
            if (gear == null || this.worldPosition.equals(gear.inputSource) || this.side.getAxis() != gear.side.getAxis()) {
                continue;
            }
            float speed = gear.getOutputRaw(1);
            float ratio = speed == 0.0F ? 0.0F : calcGearRatio(gear, this);
            if (ratio > 0.0F) {
                this.inputSource = pos;
                return -speed * ratio;
            }
        }
        return 0.0F;
    }

    private float getPulleyInput() {
        this.inputSource = null;
        TileEntityMechanism source = this.isConnectedToPlayer() ? null : this.at(this.pulleySource);
        if (source == null || this.worldPosition.equals(source.inputSource)) {
            return 0.0F;
        }
        float speed = source.getOutputRaw(1);
        float ratio = speed == 0.0F ? 0.0F : calcGearRatio(source, this);
        if (ratio > 0.0F) {
            this.inputSource = this.pulleySource;
            return speed * ratio;
        }
        return 0.0F;
    }

    private static float calcGearRatio(TileEntityMechanism src, TileEntityMechanism dst) {
        float srcR = src.getMechanismConfig().radius, dstR = dst.getMechanismConfig().radius;
        return srcR > 0.0F && dstR > 0.0F ? srcR / dstR : 0.0F;
    }

    private void setOutputs(MechanismConfig cfg, float speed, boolean powered) {
        float[] ratio = powered ? cfg.transmissionRatioON : cfg.transmissionRatioOFF;
        for (int i = 0; i < this.outputSpeeds.length; ++i) {
            float target = speed * ratio[i];
            if (cfg.type == MechanismType.POWER) {
                // 少しずつ近づける
                float now = this.outputSpeeds[i];
                this.outputSpeeds[i] = now < target ? Math.min(now + cfg.acceleration, target) : Math.max(now - cfg.acceleration, target);
            } else {
                this.outputSpeeds[i] = this.invertWirePos ? -target : target;
            }
        }
    }

    /** facing: 世界の向き */
    public float getOutput(Direction facing) {
        return this.getOutputRaw(this.convertFace(facing).get3DDataValue());
    }

    /** index: 置いた面から見た向き。回転数 (rpm) */
    public float getOutputRaw(int index) {
        return switch (index) {
            case 0 -> this.inputSpeed;
            case 1 -> this.outputSpeeds[0];
            case 2 -> this.outputSpeeds[3];
            case 3 -> this.outputSpeeds[1];
            case 4 -> this.outputSpeeds[2];
            case 5 -> this.outputSpeeds[4];
            default -> 0.0F;
        };
    }

    public Direction convertFace(Direction face) {
        Direction facing = this.indexConverter[1][face.get3DDataValue()];
        return facing == null ? Direction.UP : facing;
    }

    private void calcIndex() {
        Mat3 mat = switch (this.side) {
            case DOWN -> Mat3.IDENTITY.rotateAroundX(180.0F);
            case UP -> Mat3.IDENTITY;
            case NORTH -> Mat3.IDENTITY.rotateAroundX(90.0F).rotateAroundZ(180.0F);
            case SOUTH -> Mat3.IDENTITY.rotateAroundX(90.0F);
            case WEST -> Mat3.IDENTITY.rotateAroundX(90.0F).rotateAroundZ(90.0F);
            case EAST -> Mat3.IDENTITY.rotateAroundX(90.0F).rotateAroundZ(-90.0F);
        };
        mat = mat.rotateAroundY(this.dir * 90.0F);
        Vec3[] axes = {mat.getY(), mat.getZ(), mat.getX()};
        for (int i = 0; i < 6; ++i) {
            Vec3 vec = axes[i / 2];
            Direction facing = Direction.getNearest((float) vec.getX(), (float) vec.getY(), (float) vec.getZ());
            if (i % 2 == 0) {
                facing = facing.getOpposite();
            }
            this.indexConverter[0][i] = facing;
            this.indexConverter[1][facing.get3DDataValue()] = Direction.from3DDataValue(i);
        }
    }

    /** 接点を決める。相手が無ければ false */
    private boolean calcWirePos() {
        if (this.pulleySource == null || this.isConnectedToPlayer()) {
            return true;
        }
        TileEntityMechanism source = this.at(this.pulleySource);
        if (source == null) {
            return false;
        }
        Vec3 dstNormal = this.getPulleyNormal(), srcNormal = source.getPulleyNormal();
        float dstR = this.getMechanismConfig().radius, srcR = source.getMechanismConfig().radius;
        Vec3 srcPos = new Vec3(source.getX() - this.getX(), source.getY() - this.getY(), source.getZ() - this.getZ());
        // 法線方向のずれを除いた向き
        Vec3 dstFlat = flatten(srcPos, dstNormal);
        boolean parallel = this.side.getAxis() == source.side.getAxis();
        Vec3 srcFlat = parallel ? dstFlat : flatten(srcPos, srcNormal);
        float dstAngle = (float) NGTMath.toDegrees(Math.acos((parallel ? dstR - srcR : dstR) / dstFlat.length()));
        float srcAngle = parallel ? dstAngle : (float) NGTMath.toDegrees(Math.acos(srcR / srcFlat.length()));
        Vec3 dst = dstFlat.normalize().rotateAroundVec(dstNormal, this.invertWirePos ? dstAngle : -dstAngle).multi(dstR);
        Vec3 src = srcFlat.normalize().rotateAroundVec(srcNormal, source.invertWirePos ? srcAngle : -srcAngle).multi(srcR);
        this.wirePosDst = dst;
        this.wirePosSrc = src.add(srcPos);
        source.wirePosDstOpposite = src;

        float angle = this.wirePosDst.getAngle360(this.wirePosDstOpposite, dstNormal) + 180.0F;
        double straight = this.wirePosDst.sub(this.wirePosSrc).length();
        this.distanceOffset = (float) -straight;
        this.totalDistance = (float) (2.0D * Math.PI * dstR * (Math.abs(angle) / 360.0F) + straight);
        this.srcMecha = source;
        source.dstMecha = this;
        Direction z = this.indexConverter[0][Direction.SOUTH.get3DDataValue()];
        this.wirePosAngle = new Vec3(z.getStepX(), z.getStepY(), z.getStepZ()).getAngle360(this.wirePosDst, dstNormal);
        return true;
    }

    private static Vec3 flatten(Vec3 pos, Vec3 normal) {
        return pos.sub(new Vec3(pos.getX() * normal.getX(), pos.getY() * normal.getY(), pos.getZ() * normal.getZ()));
    }

    public Vec3 getPulleyNormal() {
        if (this.normal == null) {
            this.normal = new Vec3(this.side.getStepX(), this.side.getStepY(), this.side.getStepZ());
        }
        return this.normal;
    }

    public boolean isConnectedToPlayer() {
        return this.pulleySource != null && this.toPlayer;
    }

    @Override
    public boolean onRightClick(Player player) {
        if (this.level.isClientSide) {
            return true;
        }
        boolean pulley = this.getMechanismType() == MechanismType.PULLEY;
        ItemStack held = player.getMainHandItem();
        if (pulley && held.getItem() instanceof WireItem wire) {
            if (SELECT_TARGET == null || SELECT_TARGET.isRemoved() || SELECT_TARGET.level != this.level) {
                SELECT_TARGET = this;
                this.setInputSource(new BlockPos(player.getId(), 0, 0), true, wire, held);
                NGTLog.sendChatMessageToAll("Select target pulley.");
            } else {
                SELECT_TARGET.setInputSource(this.worldPosition, false, wire, held);
                NGTLog.sendChatMessageToAll(String.format("Set target pulley (%s)", SELECT_TARGET.pulleySource));
                SELECT_TARGET = null;
            }
            return true;
        }
        if (pulley) {
            this.invertWirePos ^= true;
            // 相手の接点も変わる
            if (this.dstMecha != null) {
                this.dstMecha.recalculate();
            }
            if (this.srcMecha != null) {
                this.srcMecha.recalculate();
            }
        } else {
            this.dir = (byte) ((this.dir + 1) % 4);
        }
        this.recalculate();
        return true;
    }

    private void recalculate() {
        this.needUpdate = true;
        this.sendPacket();
    }

    private void setInputSource(BlockPos pos, boolean player, WireItem wire, ItemStack stack) {
        ResourceState state = wire.getModelState(stack);
        CompoundTag tag = state.writeToNBT();
        tag.putString("ResourceName", state.getResourceName());
        this.wireState.readFromNBT(tag);
        this.pulleySource = pos;
        this.toPlayer = player;
        this.recalculate();
    }

    public BlockPos getPulleySource() {
        return this.pulleySource;
    }

    /** 置いた面 */
    public void setSide(int side) {
        this.side = Direction.from3DDataValue(side);
        this.normal = null;
        this.needUpdate = true;
    }

    public Direction getSide() {
        return this.side;
    }

    /** moveDistance: 接点からの道のり。負は直線, 正は円周の上 */
    public LiftMotion getMotion(EntityLift lift, double moveDistance, int timeDif) {
        double circumference = 2.0D * Math.PI * this.getMechanismConfig().radius;
        moveDistance -= this.getOutputRaw(0) * (timeDif / 60000.0D) * circumference;
        Vec3 pos, moveVec;
        if (moveDistance < 0.0D) {
            if (moveDistance < this.distanceOffset && this.srcMecha != null && this.srcMecha != this) {
                // 伝達元の滑車へ
                return this.srcMecha.getMotion(lift, this.srcMecha.totalDistance + this.srcMecha.distanceOffset + moveDistance - this.distanceOffset, 0);
            }
            double rate = this.distanceOffset == 0.0F ? 0.0D : (moveDistance - this.distanceOffset) / -this.distanceOffset;
            moveVec = this.wirePosDst.sub(this.wirePosSrc).multi(rate);
            pos = moveVec.add(this.wirePosSrc);
        } else {
            double arc = this.totalDistance + this.distanceOffset;
            if (moveDistance > arc && this.dstMecha != null && this.dstMecha != this) {
                // 伝達先の滑車へ
                return this.dstMecha.getMotion(lift, this.dstMecha.distanceOffset + moveDistance - arc, 0);
            }
            pos = moveDistance == 0.0D ? this.wirePosDst
                : this.wirePosDst.rotateAroundVec(this.getPulleyNormal(), (float) (-360.0D * (moveDistance / circumference)));
            moveVec = pos.rotateAroundVec(this.getPulleyNormal(), -90.0F);
        }
        float[] grip = lift.getGripPos();
        pos = pos.add(this.getX() + 0.5D - grip[0], this.getY() + 0.5D - grip[1], this.getZ() + 0.5D - grip[2]);
        return new LiftMotion(pos, moveVec.getYaw(), moveVec.getPitch(), (float) moveDistance, this);
    }

    public ResourceState getWireState() {
        return this.wireState;
    }

    /** 本家の getType。BlockEntity と名前が重なる */
    public MechanismType getMechanismType() {
        return this.getMechanismConfig().type;
    }

    public MechanismConfig getMechanismConfig() {
        return this.getModelSet().getConfig() instanceof MechanismConfig config ? config : DUMMY;
    }

    @Override
    public void setDefinition(String id, InstalledObjectCategory category, float yaw) {
        var definition = id == null || id.isEmpty() ? InstalledObjectItem.defaultDefinition(InstalledObjectCategory.MECHANISM) : null;
        super.setDefinition(definition == null ? id : definition.getId(), InstalledObjectCategory.MECHANISM, yaw);
        this.needUpdate = true;
    }

    @Override
    public InstalledObjectCategory getCategory() {
        return InstalledObjectCategory.MECHANISM;
    }

    @Override
    public int getDir() {
        return this.dir;
    }

    @Override
    public void setDir(byte dir) {
        this.dir = (byte) (dir & 3);
        this.recalculate();
    }

    /** 本家 sendPacket */
    public void sendPacket() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    /** 丸ごと写した時は滑車の相手もずらす */
    @Override
    public void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
        super.setPos(x, y, z, prevX, prevY, prevZ);
        if (this.pulleySource != null && !this.toPlayer) {
            this.pulleySource = this.pulleySource.offset(x - prevX, y - prevY, z - prevZ);
            this.needUpdate = true;
        }
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return INFINITE;
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass >= 0;
    }
}
