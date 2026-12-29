package jp.ngt.rtm.block;

import com.mojang.serialization.MapCodec;
import com.portofino.realtrainmodunofficial.menu.WorkBenchMenu;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class BlockTrainWorkBench extends BaseEntityBlock {
    public static final MapCodec<BlockTrainWorkBench> CODEC = simpleCodec(p -> new BlockTrainWorkBench(false));

    /** 本家のメタデータ 1: レール用 */
    public final boolean railType;

    public BlockTrainWorkBench(boolean railType) {
        super(Properties.of()
            .mapColor(MapColor.STONE)
            .strength(2.5F)
            .sound(SoundType.STONE));
        this.railType = railType;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityTrainWorkBench(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (world, pos, blockState, tile) -> {
            if (tile instanceof TileEntityTrainWorkBench bench) {
                bench.tick();
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TileEntityTrainWorkBench bench) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new WorkBenchMenu(id, inventory, bench, this.railType),
                this.getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 本家は壊すと中身が消える。1.21 では落とす。 */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof TileEntityTrainWorkBench bench) {
            Containers.dropContents(level, pos, bench.items);
        }
        super.onRemove(state, level, pos, next, moved);
    }
}
