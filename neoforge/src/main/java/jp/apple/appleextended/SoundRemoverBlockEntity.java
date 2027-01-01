package jp.apple.appleextended;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 周囲 3 ブロックの車両の音を止める */
public class SoundRemoverBlockEntity extends SyncedBlockEntity {
    static final String NONE = "none";

    private boolean needsRedstone;

    /** 先に作って後から置く */
    public SoundRemoverBlockEntity() {
        this(BlockPos.ZERO, AppleExtended.SOUND_REMOVER.get().defaultBlockState());
    }

    public SoundRemoverBlockEntity(BlockPos pos, BlockState state) {
        super(AppleExtended.SOUND_REMOVER_ENTITY.get(), pos, state);
    }

    static void tick(Level level, BlockPos pos, BlockState state, SoundRemoverBlockEntity remover) {
        if (remover.needsRedstone && !level.hasNeighborSignal(pos)) {
            return;
        }
        for (EntityTrainBase train : level.getEntitiesOfClass(EntityTrainBase.class, SounderBlockEntity.range(pos))) {
            SounderBlockEntity.attach(train, NONE, false);
        }
    }

    boolean toggleRedstone() {
        this.needsRedstone = !this.needsRedstone;
        this.changed();
        return this.needsRedstone;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("UseRS", this.needsRedstone);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.needsRedstone = tag.getBoolean("UseRS");
    }

    /** 本家の名前 */
    public boolean isUseRS() {
        return this.needsRedstone;
    }

    public void setUseRS(boolean use) {
        if (use != this.needsRedstone) {
            this.toggleRedstone();
        }
    }
}
