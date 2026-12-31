package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import jp.ngt.rtm.electric.BlockSignalConverter;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 信号変換器 */
public class SignalConverterItem extends BlockItem {
    private final int type;

    public SignalConverterItem(int type) {
        super(RealTrainModUnofficialBlocks.SIGNAL_CONVERTER.get(), new Properties());
        this.type = type;
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        return state == null ? null : state.setValue(BlockSignalConverter.TYPE, this.type);
    }
}
