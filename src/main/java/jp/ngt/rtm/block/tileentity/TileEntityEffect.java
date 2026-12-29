package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 場所を示す赤い球を描くためだけに存在する。毎 tick の処理は無い。 */
public class TileEntityEffect extends BlockEntity {
    public TileEntityEffect(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.EFFECT.get(), pos, state);
    }
}
