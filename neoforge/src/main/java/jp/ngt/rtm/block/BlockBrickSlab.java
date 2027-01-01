package jp.ngt.rtm.block;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.MapColor;

/** ハーフ耐火レンガ */
public class BlockBrickSlab extends SlabBlock implements LegacyForgeBlock {
    public static final String[] names = {"rtm:fireBrick"};
    private final boolean full;

    /** full: 2 枚重ね */
    public BlockBrickSlab(boolean full) {
        super(Properties.of().mapColor(MapColor.COLOR_RED).strength(2.0F, 10.0F).sound(SoundType.STONE).requiresCorrectToolForDrops());
        this.full = full;
        if (full) {
            this.registerDefaultState(this.defaultBlockState().setValue(TYPE, SlabType.DOUBLE));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.full ? this.defaultBlockState() : super.getStateForPlacement(context);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !this.full && super.canBeReplaced(state, context);
    }
}
