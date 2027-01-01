package jp.ngt.rtm.event;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.item.RtmWrenchItem;
import jp.ngt.rtm.RTMCore;
import net.minecraft.ReportedException;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** プレイヤーの操作 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID)
public final class RTMEventHandler {
    private RTMEventHandler() {
    }

    /** 本家: 読み込みの失敗などでサーバーを落とす */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Pre event) {
        if (RTMCore.proxy.canCrash()) {
            RTMCore.proxy.postReportCrash();
            throw new ReportedException(RTMCore.proxy.getCrashReport());
        }
    }

    /** レンチの左クリックでモードを固定する */
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        var player = event.getEntity();
        if (!player.level().isClientSide && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                && player.mayBuild() && player.getMainHandItem().getItem() instanceof RtmWrenchItem) {
            RtmWrenchItem.toggleLock(player.getMainHandItem(), player);
        }
    }
}
