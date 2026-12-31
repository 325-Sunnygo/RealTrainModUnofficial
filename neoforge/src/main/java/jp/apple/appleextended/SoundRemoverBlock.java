package jp.apple.appleextended;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** サウンドリムーバー */
public class SoundRemoverBlock extends Block implements EntityBlock {
    public SoundRemoverBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoundRemoverBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || type != AppleExtended.SOUND_REMOVER_ENTITY.get() ? null
            : (BlockEntityTicker<T>) (BlockEntityTicker<SoundRemoverBlockEntity>) SoundRemoverBlockEntity::tick;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SoundRemoverBlockEntity remover) {
            player.sendSystemMessage(Component.literal("[ARSE] モード切替: "
                + (remover.toggleRedstone() ? "RS信号が必要 (ON)" : "常に動作 (OFF)")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
