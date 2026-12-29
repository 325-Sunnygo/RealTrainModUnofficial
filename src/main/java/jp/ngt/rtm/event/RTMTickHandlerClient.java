package jp.ngt.rtm.event;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** スクリプトが「同じフレームか」を調べるための番号。 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class RTMTickHandlerClient {
    public static int renderTickCount;

    private RTMTickHandlerClient() {
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        ++renderTickCount;
    }
}
