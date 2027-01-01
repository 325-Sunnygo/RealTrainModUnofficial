package jp.ngt.rtm.block;

import com.mojang.serialization.MapCodec;
import jp.ngt.rtm.world.station.StationCollection;
import jp.ngt.rtm.world.station.StationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** 駅 */
public class BlockStation extends BaseEntityBlock implements LegacyForgeBlock {
    public static final MapCodec<BlockStation> CODEC = simpleCodec(p -> new BlockStation());

    public BlockStation() {
        super(Properties.of()
            .mapColor(MapColor.STONE)
            .strength(2.0F, 10.0F)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops());
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new jp.ngt.rtm.block.tileentity.TileEntityStation(pos, state);
    }

    private static StationCollection stations(Level level) {
        StationManager.INSTANCE.loadData(level);
        return StationManager.INSTANCE.stationCollection;
    }

    /** 他の駅の中には置けない */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return !(world instanceof ServerLevel level) || level.getBlockState(pos).is(this)
            || stations(level).getStation(pos.getX(), pos.getY(), pos.getZ()) == null;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide() && !old.is(this)) {
            stations(level).add(pos.getX(), pos.getY(), pos.getZ());
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!level.isClientSide() && !next.is(this)) {
            stations(level).remove(pos.getX(), pos.getY(), pos.getZ());
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            com.portofino.realtrainmodunofficial.ClientHooks.openStationCoreScreen(pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
