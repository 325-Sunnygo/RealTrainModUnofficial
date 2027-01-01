package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import jp.ngt.ngtlib.block.TileEntityCustom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 転炉の外側 */
public class TileEntityConverter extends BlockEntity implements TileEntityCustom, jp.ngt.mccompat.tileentity.LegacyTile {
    private int[] corePos = {0, 0, 0};
    private TileEntityConverterCore core;

    /** 先に作って後から置く */
    public TileEntityConverter() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.CONVERTER_BASE.get().defaultBlockState());
    }

    public TileEntityConverter(BlockPos pos, BlockState state) {
        this(RealTrainModUnofficialBlockEntities.CONVERTER.get(), pos, state);
    }

    protected TileEntityConverter(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        int[] pos = nbt.getIntArray("core");
        this.corePos = pos.length == 3 ? pos : new int[3];
        this.core = null;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putIntArray("core", this.corePos);
    }

    public void tick() {
        TileEntityConverterCore found = this.getCore();
        if (found != null && this.level.hasNeighborSignal(this.worldPosition)) {
            found.powered = true;
        }
    }

    /** 無ければ null */
    public TileEntityConverterCore getCore() {
        if ((this.core == null || this.core.isRemoved()) && this.level != null) {
            BlockPos pos = new BlockPos(this.corePos[0], this.corePos[1], this.corePos[2]);
            this.core = this.level.isLoaded(pos) && this.level.getBlockEntity(pos) instanceof TileEntityConverterCore tile ? tile : null;
        }
        return this.core;
    }

    public void setCorePos(int x, int y, int z) {
        this.corePos = new int[]{x, y, z};
        this.core = null;
        this.setChanged();
    }

    /** 丸ごと動かした時 */
    @Override
    public void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
        this.setCorePos(this.corePos[0] + x - prevX, this.corePos[1] + y - prevY, this.corePos[2] + z - prevZ);
    }
}
