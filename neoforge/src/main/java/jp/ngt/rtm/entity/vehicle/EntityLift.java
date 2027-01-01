package jp.ngt.rtm.entity.vehicle;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;
import jp.ngt.rtm.modelpack.cfg.VehicleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/** 滑車のロープにつかまって動くリフト (1.12.2) */
public class EntityLift extends CarEntity {
    private static final float[] NO_GRIP = new float[3];

    private TileEntityMechanism currentPulley;
    private BlockPos currentPulleyPos = BlockPos.ZERO;
    private float totalMove;
    private long prevTime;

    public EntityLift(EntityType<? extends EntityLift> type, Level level) {
        super(type, level);
    }

    public EntityLift(Object world) {
        this(RealTrainModUnofficialEntities.LIFT.get(), BlockUtil.toLevel(world));
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int[] pos = tag.getIntArray("pulley_pos");
        if (pos.length == 3) {
            this.currentPulleyPos = new BlockPos(pos[0], pos[1], pos[2]);
        }
        this.totalMove = tag.getFloat("total_move");
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putIntArray("pulley_pos", new int[]{this.currentPulleyPos.getX(), this.currentPulleyPos.getY(), this.currentPulleyPos.getZ()});
        tag.putFloat("total_move", this.totalMove);
    }

    @Override
    protected int kind() {
        return CarItem.LIFT;
    }

    @Override
    protected boolean shouldUpdateMotion() {
        return true;
    }

    /** 乗った人は動かせない */
    @Override
    public void updateMotion(LivingEntity entity, float moveStrafe, float moveForward) {
    }

    @Override
    protected void updateMovement() {
        if (this.currentPulley == null || this.currentPulley.isRemoved()) {
            this.currentPulley = this.level().isLoaded(this.currentPulleyPos)
                && this.level().getBlockEntity(this.currentPulleyPos) instanceof TileEntityMechanism pulley ? pulley : null;
        }
        if (this.currentPulley == null) {
            return;
        }
        long time = System.currentTimeMillis();
        // 止めていた間は進めない
        int dif = this.prevTime <= 0 ? 0 : (int) Math.min(time - this.prevTime, 1000L);
        this.prevTime = time;
        this.apply(this.currentPulley.getMotion(this, this.totalMove, dif));
    }

    private void apply(LiftMotion motion) {
        double x = motion.pos.getX(), y = motion.pos.getY(), z = motion.pos.getZ();
        if (!Double.isFinite(x + y + z)) {
            return;
        }
        this.setPos(x, y, z);
        this.setYRot(motion.yaw);
        this.setXRot(motion.pitch);
        this.totalMove = motion.move;
        this.setMecha(motion.mecha);
    }

    /** 滑車に付ける */
    public void hang(TileEntityMechanism pulley) {
        this.setMecha(pulley);
        this.apply(pulley.getMotion(this, 0.0D, 0));
    }

    public void setMecha(TileEntityMechanism mecha) {
        this.currentPulley = mecha;
        this.currentPulleyPos = mecha.getBlockPos();
    }

    @Override
    protected void updateFallState() {
    }

    @Override
    protected Vec3 getMotionVec() {
        return Vec3.ZERO;
    }

    /** ロープをつかむ所 */
    public float[] getGripPos() {
        return this.getModelSet().getConfig() instanceof VehicleConfig config && config.gripPos != null && config.gripPos.length == 3
            ? config.gripPos : NO_GRIP;
    }
}
