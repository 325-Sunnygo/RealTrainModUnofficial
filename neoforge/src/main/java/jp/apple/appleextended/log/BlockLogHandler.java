package jp.apple.appleextended.log;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.apple.appleextended.config.AppleConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.function.Supplier;

/** ブロックの設置と破壊を見る */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID)
public final class BlockLogHandler {
    private BlockLogHandler() {
    }

    /** アイテムを使った前後で変わった所を設置とみなす */
    public static InteractionResult watchPlace(UseOnContext context, Supplier<InteractionResult> use) {
        Level level = context.getLevel();
        if (!AppleConfig.enableBlockChangeLog || level.isClientSide || context.getPlayer() == null) {
            return use.get();
        }
        BlockPos clicked = context.getClickedPos().immutable();
        BlockPos[] places = {clicked, clicked.relative(context.getClickedFace())};
        BlockState[] before = {level.getBlockState(places[0]), level.getBlockState(places[1])};
        InteractionResult result = use.get();
        for (int i = 0; i < places.length; i++) {
            BlockState after = level.getBlockState(places[i]);
            if (!after.isAir() && !after.is(before[i].getBlock())) {
                AppleLogger.logBlockChange(context.getPlayer(), places[i], after, "PLACE");
            }
        }
        return result;
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.getLevel().isClientSide()) {
            AppleLogger.logBlockChange(event.getPlayer(), event.getPos(), event.getState(), "BREAK");
        }
    }
}
