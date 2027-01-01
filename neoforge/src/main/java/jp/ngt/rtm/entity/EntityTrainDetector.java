package jp.ngt.rtm.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 列車検知器 */
public class EntityTrainDetector extends EntityElectricalWiring {
    private static final int PROCEED = 5;
    private static final int STOP = 0;

    private boolean findTrain;

    public EntityTrainDetector(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityTrainDetector(Object world) {
        this(com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRAIN_DETECTOR.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.findTrain = this.detectTrainOnRail();
        }
    }

    private boolean detectTrainOnRail() {
        for (int i = 0; i < 8; ++i) {
            BlockPos pos = BlockPos.containing(this.getX(), this.getY() - i, this.getZ());
            if (this.level().getBlockEntity(pos)
                    instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase base) {
                return base.isTrainOnRail();
            }
        }
        return false;
    }

    @Override
    public int getElectricity() {
        return this.findTrain ? STOP : PROCEED;
    }

    @Override
    public void setElectricity(int value) {
    }

    @Override
    protected void dropItems() {
        this.spawnAtLocation(new ItemStack(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.TRAIN_DETECTOR_ITEM.get()));
    }

    @Override
    public String getSubType() {
        return "Antenna_Receive";
    }

    @Override
    protected String getDefaultName() {
        return "TrainDetector_01";
    }

    @Override
    protected ItemStack getItem() {
        return new ItemStack(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.TRAIN_DETECTOR_ITEM.get());
    }
}
