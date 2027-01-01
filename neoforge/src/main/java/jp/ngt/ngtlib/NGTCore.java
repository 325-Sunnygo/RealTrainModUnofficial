package jp.ngt.ngtlib;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import jp.ngt.mccompat.forge.ModMetadata;
import jp.ngt.mccompat.forge.NetworkRegistry;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.mccompat.forge.SimpleNetworkWrapper;
import jp.ngt.ngtlib.network.PacketNBT;
import jp.ngt.ngtlib.network.PacketNBTHandlerClient;
import jp.ngt.ngtlib.network.PacketNBTHandlerServer;
import jp.ngt.ngtlib.network.PacketNotice;
import jp.ngt.ngtlib.network.PacketNoticeHandlerClient;
import jp.ngt.ngtlib.network.PacketNoticeHandlerServer;
import jp.ngt.ngtlib.network.PacketProtection;
import jp.ngt.ngtlib.network.PacketWatcher;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.RTMCore;
import net.minecraft.world.item.Item;

/** 本家 NGTLib の本体 */
public final class NGTCore {
    public static final String MODID = "NGTLib";
    public static final String VERSION = RTMCore.VERSION;
    public static final int BUILD_NO = RTMCore.BUILD_NO;

    public static final NGTCore instance = new NGTCore();
    public static final ModMetadata metadata = new ModMetadata(MODID, "NGTLib", VERSION);
    public static final CommonProxy proxy = CommonProxy.create();
    public static final SimpleNetworkWrapper NETWORK_WRAPPER = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    public static String shaderModName = "";
    public static boolean versionCheck = RTMConfig.versionCheck;
    public static boolean debugLog;

    static {
        NETWORK_WRAPPER.registerMessage(new PacketNoticeHandlerClient(), PacketNotice.class, 0, Side.CLIENT);
        NETWORK_WRAPPER.registerMessage(new PacketNoticeHandlerServer(), PacketNotice.class, 1, Side.SERVER);
        NETWORK_WRAPPER.registerMessage(new PacketNBTHandlerClient(), PacketNBT.class, 2, Side.CLIENT);
        NETWORK_WRAPPER.registerMessage(new PacketNBTHandlerServer(), PacketNBT.class, 3, Side.SERVER);
        NETWORK_WRAPPER.registerMessage(new PacketProtection(), PacketProtection.class, 4, Side.CLIENT);
        NETWORK_WRAPPER.registerMessage(new PacketWatcher(), PacketWatcher.class, 5, Side.CLIENT);
    }

    private NGTCore() {
    }

    /** 通信を登録する */
    public static void init() {
    }

    public static Item getProtection_key() {
        return RealTrainModUnofficialItems.PROTECTION_KEY_ITEM.get();
    }
}
