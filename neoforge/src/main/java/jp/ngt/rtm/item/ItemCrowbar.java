package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.registry.RtmAdvancements;
import jp.ngt.rtm.block.BlockConverter;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** バール。転炉を建てる・壊れたレールを消す */
public abstract class ItemCrowbar extends Item {
    protected ItemCrowbar(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockState(pos).is(Blocks.COBBLESTONE)) {
            byte dir = BlockConverter.shouldCreateConverter(level, pos.getX(), pos.getY(), pos.getZ());
            if (dir >= 0) {
                BlockConverter.createConverter(level, pos.getX(), pos.getY(), pos.getZ(), dir, false);
                RtmAdvancements.grant(context.getPlayer(), RtmAdvancements.BUILD_CONVERTER);
            }
            return InteractionResult.CONSUME;
        }
        // 中心を失ったレール
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-32, 0, -32), pos.offset(31, 0, 31))) {
            if (level.isLoaded(near) && level.getBlockEntity(near) instanceof TileEntityLargeRailBase rail && rail.getRailCore() == null) {
                level.removeBlock(near, false);
            }
        }
        return InteractionResult.CONSUME;
    }
}
