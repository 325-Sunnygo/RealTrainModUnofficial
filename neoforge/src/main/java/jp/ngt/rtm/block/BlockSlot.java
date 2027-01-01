package jp.ngt.rtm.block;

import jp.ngt.mccompat.init.Blocks;
import jp.ngt.ngtlib.block.BlockLiquidBase;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.world.level.block.LiquidBlock;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

/** 投入口・取り出し口 */
public class BlockSlot extends Block implements EntityBlock, IPipeConnectable, LegacyForgeBlock {
    public static final MapCodec<BlockSlot> CODEC = simpleCodec(p -> new BlockSlot());
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public BlockSlot() {
        super(Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .strength(2.0F, 10.0F)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    /** 置いた面の反対を向く */
    public BlockState getStateForPlacement(Object world, Object pos, Object facing, float hitX, float hitY, float hitZ, int meta, Object placer, Object hand) {
        return this.defaultBlockState().setValue(FACING, Place.of(facing).side.getOpposite());
    }

    /** 向きを 1 つ回す (Forge の既定) */
    public boolean rotateBlock(Object world, Object pos, Object axis) {
        Place at = Place.of(world, pos);
        return at.level.setBlock(at.pos, at.state().cycle(FACING), UPDATE_ALL);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new jp.ngt.rtm.block.tileentity.TileEntitySlot(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof jp.ngt.rtm.block.tileentity.TileEntitySlot slot) {
                slot.serverTick();
            }
        };
    }

    /** 前の液体を吸って、後ろかパイプの先へ出す */
    public void inhaleLiquid(Level level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof BlockSlot)) {
            return;
        }
        BlockPos from = pos.relative(level.getBlockState(pos).getValue(FACING));
        BlockState liquid = level.getBlockState(from);
        if ((liquid.getBlock() instanceof LiquidBlock || liquid.getBlock() instanceof BlockLiquidBase) && this.addLiquid(level, pos, liquid)) {
            level.removeBlock(from, false);
        }
    }

    public void inhaleLiquid(Object world, int x, int y, int z) {
        this.inhaleLiquid(BlockUtil.toLevel(world), new BlockPos(x, y, z));
    }

    public boolean addLiquid(Object world, int x, int y, int z, Object block, int metadata) {
        return this.addLiquid(BlockUtil.toLevel(world), new BlockPos(x, y, z), Blocks.stateFor((Block) block, metadata));
    }

    private boolean addLiquid(Level level, BlockPos pos, BlockState liquid) {
        BlockPos back = pos.relative(level.getBlockState(pos).getValue(FACING).getOpposite());
        if (!BlockPipe.isPipe(level, back)) {
            return put(level, pos, liquid);
        }
        List<BlockPos> outlets = BlockPipe.findSlots(level, back, pos);
        while (!outlets.isEmpty()) {
            if (put(level, outlets.remove(level.random.nextInt(outlets.size())), liquid)) {
                return true;
            }
        }
        return false;
    }

    /** slot の後ろへ置く。溶けた金属は 15 まで積む */
    private static boolean put(Level level, BlockPos slot, BlockState liquid) {
        BlockPos to = slot.relative(level.getBlockState(slot).getValue(FACING).getOpposite());
        int height = liquid.getBlock() instanceof BlockLiquidBase ? 16 : 1;
        for (int y = 0; y < height; y++) {
            BlockState state = level.getBlockState(to.above(y));
            if (state.isAir()) {
                level.setBlock(to.above(y), liquid, UPDATE_CLIENTS);
                return true;
            }
            if (!state.is(liquid.getBlock())) {
                return false;
            }
        }
        return false;
    }
}
