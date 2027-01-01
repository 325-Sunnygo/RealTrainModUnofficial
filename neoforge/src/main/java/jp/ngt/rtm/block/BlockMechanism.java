package jp.ngt.rtm.block;

import com.mojang.serialization.MapCodec;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.block.InstalledObjectBlock;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.item.InstalledObjectItem;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/** 機構 (1.12.2) */
public class BlockMechanism extends InstalledObjectBlock implements LegacyForgeBlock {
    public static final MapCodec<BlockMechanism> CODEC = simpleCodec(BlockMechanism::new);

    public BlockMechanism(Properties properties) {
        super(properties);
    }

    public BlockMechanism() {
        super();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMechanism(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, RealTrainModUnofficialBlockEntities.MECHANISM.get(), (world, pos, view, tile) -> tile.update());
    }

    /** 設置物と乗り物は持った物を優先 */
    @Override
    protected boolean activate(Level level, BlockPos pos, Player player) {
        Item held = player.getMainHandItem().getItem();
        if (held instanceof InstalledObjectItem || held instanceof CarItem) {
            return false;
        }
        if (level.getBlockEntity(pos) instanceof TileEntityMechanism tile) {
            tile.onRightClick(player);
        }
        return true;
    }

    /** 壊しても落とさない (本家) */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return false;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter getter, BlockPos pos, Direction direction) {
        return 0;
    }
}
