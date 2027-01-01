package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import jp.ngt.mccompat.tileentity.LegacyTile;
import jp.ngt.ngtlib.block.EnumFace;
import jp.ngt.rtm.block.BlockMirror;
import jp.ngt.rtm.block.BlockMirror.MirrorType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 鏡の値 */
public final class TileEntityMirror extends BlockEntity implements LegacyTile {
    public MirrorType mirrorType;
    /** スクリプトが触るまで作らない */
    private MirrorComponent[] mirrors;

    /** 先に作って後から置く */
    public TileEntityMirror() {
        this(BlockPos.ZERO, RealTrainModUnofficialBlocks.MIRROR.get().defaultBlockState());
    }

    public TileEntityMirror(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.MIRROR.get(), pos, state);
        this.mirrorType = typeOf(state);
    }

    private static MirrorType typeOf(BlockState state) {
        return state.getBlock() instanceof BlockMirror mirror ? mirror.mirrorType : MirrorType.Mono_Panel;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        this.mirrorType = typeOf(state);
        this.removeMirror();
    }

    /** 画面側だけ */
    public MirrorComponent[] getMirrors() {
        if (this.level == null || !this.level.isClientSide()) {
            return null;
        }
        if (this.mirrors == null) {
            boolean panel = this.mirrorType == MirrorType.Mono_Panel;
            this.mirrors = new MirrorComponent[panel ? 1 : 6];
            for (int i = 0; i < this.mirrors.length; i++) {
                EnumFace face = EnumFace.get(panel ? this.getBlockState().getValue(BlockMirror.FACING).get3DDataValue() : i);
                this.mirrors[i] = new MirrorComponent(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.mirrorType, face);
                MirrorObject.add(this.level, this.mirrors[i], face, this.mirrorType);
            }
        }
        for (MirrorComponent mirror : this.mirrors) {
            mirror.mirrorObject.update();
        }
        return this.mirrors;
    }

    private void removeMirror() {
        if (this.mirrors != null) {
            for (MirrorComponent mirror : this.mirrors) {
                MirrorObject.remove(mirror);
            }
            this.mirrors = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.removeMirror();
    }

    @Override
    public void onPositionChanged() {
        this.removeMirror();
    }

    public int getAlpha() {
        return this.mirrorType == MirrorType.Hexa_Cube ? this.getBlockState().getValue(BlockMirror.ALPHA) * 17 : 0xFF;
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == (this.mirrorType == MirrorType.Hexa_Cube ? 1 : 0);
    }

    @Override
    public double func_145833_n() {
        return 4096.0D;
    }
}
