package jp.ngt.rtm.electric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** jp.ngt.rtm.electric.BlockSignalConverter */
public class BlockSignalConverter extends BaseEntityBlock {
    public static final MapCodec<BlockSignalConverter> CODEC = simpleCodec(p -> new BlockSignalConverter(p));
    public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 4);

    public BlockSignalConverter(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TYPE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntitySignalConverter(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type,
                com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.SIGNAL_CONVERTER.get(),
                TileEntitySignalConverter::tick);
    }

    /** BlockSignalConverter.onBlockActivated: right */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // ★original onBlockActivated: Increment / Decrement set …
        int type = state.getValue(TYPE);
        if (type == SignalConverterType.Increment.id || type == SignalConverterType.Decrement.id) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            com.portofino.realtrainmodunofficial.ClientHooks.openSignalConverterScreen(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** getStrongPower = getWeakPower = tile.getRSOutp */
    @Override
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter getter,
                                  BlockPos pos, net.minecraft.core.Direction direction) {
        return this.getSignal(state, getter, pos, direction);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return state.getValue(TYPE) == SignalConverterType.RSOut.id;
    }

    @Override
    protected int getSignal(BlockState state, net.minecraft.world.level.BlockGetter getter, BlockPos pos, net.minecraft.core.Direction direction) {
        if (state.getValue(TYPE) == SignalConverterType.RSOut.id
                && getter.getBlockEntity(pos) instanceof TileEntitySignalConverter converter) {
            // Legacy behavior.
            return converter.getRSOutput();
        }
        return 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        // RSIn (tick up)
        if (!level.isClientSide && state.getValue(TYPE) == SignalConverterType.RSIn.id
                && level.getBlockEntity(pos) instanceof TileEntitySignalConverter converter) {
            TileEntitySignalConverter.tick(level, pos, state, converter);
        }
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }
}
