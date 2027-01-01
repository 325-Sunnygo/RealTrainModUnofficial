package jp.ngt.rtm.rail;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** 坂レール */
public class BlockLargeRailSlopeBase extends BlockLargeRailBase {
    public static final MapCodec<BlockLargeRailSlopeBase> CODEC = simpleCodec(props -> new BlockLargeRailSlopeBase(2, props));

    public static final IntegerProperty HEIGHT = IntegerProperty.create("height", 0, 15);
    private static final VoxelShape[] SHAPES = new VoxelShape[16];
    private static final VoxelShape[] WALLS = new VoxelShape[16];

    static {
        for (int i = 0; i < 16; i++) {
            SHAPES[i] = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, (1 + i) * 0.0625D, 1.0D);
            WALLS[i] = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, (1 + i) * 0.0625D + 256.0D, 1.0D);
        }
    }

    public BlockLargeRailSlopeBase(int par1, Properties props) {
        super(par1, props);
        this.registerDefaultState(this.stateDefinition.any().setValue(HEIGHT, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(HEIGHT);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityLargeRailSlopeBase(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.isCore() ? super.getShape(state, level, pos, context) : SHAPES[state.getValue(HEIGHT)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.isCore()) {
            return super.getCollisionShape(state, level, pos, context);
        }
        boolean wall = isMob(context) && level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail && rail.preventMobMovement();
        return (wall ? WALLS : SHAPES)[state.getValue(HEIGHT)];
    }

    @Override
    public boolean isCore() {
        return false;
    }
}
