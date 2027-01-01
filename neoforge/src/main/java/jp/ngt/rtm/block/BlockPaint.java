package jp.ngt.rtm.block;

import com.mojang.serialization.MapCodec;
import jp.ngt.rtm.block.tileentity.TileEntityPaint;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 塗装。隣のブロックの面に重ねる */
public class BlockPaint extends BaseEntityBlock implements LegacyForgeBlock {
    public static final MapCodec<BlockPaint> CODEC = simpleCodec(properties -> new BlockPaint());

    public BlockPaint() {
        super(Properties.of().strength(0.0F).noOcclusion().noCollission().noLootTable().replaceable().pushReaction(PushReaction.DESTROY));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityPaint(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** 狙えない */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public boolean isReplaceable(Object... args) {
        return true;
    }

    public boolean isReplaceableOreGen(Object... args) {
        return true;
    }
}
