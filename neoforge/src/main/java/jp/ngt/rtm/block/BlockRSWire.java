package jp.ngt.rtm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 減衰しない信号線。6 以上が通電 */
public class BlockRSWire extends Block {
    public static final IntegerProperty META = IntegerProperty.create("meta", 0, 11);

    public BlockRSWire() {
        super(Properties.of().strength(3.0F, 20.0F).noOcclusion().noCollission());
        this.registerDefaultState(this.stateDefinition.any().setValue(META, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(META);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    private static boolean powered(BlockState state) {
        return state.getValue(META) >= 6;
    }

    private void change(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(META, (state.getValue(META) + 6) % 12), UPDATE_CLIENTS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!powered(state) && level.hasNeighborSignal(pos)) {
            this.change(level, pos, state);
            this.spread(level, pos, true);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!level.isClientSide && !oldState.is(this)) {
            this.spread(level, pos, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        super.onRemove(state, level, pos, newState, moved);
        if (!level.isClientSide && !newState.is(this)) {
            this.spread(level, pos, false);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean moved) {
        if (level.isClientSide) {
            return;
        }
        boolean power = level.hasNeighborSignal(pos);
        if (!powered(state)) {
            if (power) {
                this.change(level, pos, state);
                this.spread(level, pos, true);
            }
        } else if (!power) {
            this.change(level, pos, state);
        } else if (!level.getBlockTicks().willTickThisTick(pos, this)) {
            // 一度切って、まだ電源があれば点け直す
            this.change(level, pos, state);
            this.spread(level, pos, false);
            level.scheduleTick(pos, this, 4);
        }
    }

    private void spread(Level level, BlockPos pos, boolean power) {
        for (Direction side : Direction.values()) {
            BlockPos target = pos.relative(side);
            BlockState state = level.getBlockState(target);
            if (state.is(this)) {
                if (powered(state) != power) {
                    this.change(level, target, state);
                    this.spread(level, target, power);
                }
            } else if (!state.is(Blocks.REDSTONE_WIRE) || state.getValue(RedStoneWireBlock.POWER) == 0 == power) {
                level.neighborChanged(target, this, pos);
            }
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return powered(state) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return this.getSignal(state, level, pos, side);
    }
}
