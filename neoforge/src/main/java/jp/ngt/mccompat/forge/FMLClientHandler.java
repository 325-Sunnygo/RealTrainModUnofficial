package jp.ngt.mccompat.forge;

import jp.ngt.ngtlib.util.NGTUtilClient;

/** 旧 FMLClientHandler */
public final class FMLClientHandler {
    private static final FMLClientHandler INSTANCE = new FMLClientHandler();

    private FMLClientHandler() {
    }

    public static FMLClientHandler instance() {
        return INSTANCE;
    }

    public Object getClient() {
        return NGTUtilClient.getMinecraft();
    }

    public Object getClientPlayerEntity() {
        return NGTUtilClient.getClientPlayer();
    }

    public Object getWorldClient() {
        return NGTUtilClient.getClientWorld();
    }

    public boolean hasOptifine() {
        return false;
    }

    public boolean isGUIOpen(Class<?> gui) {
        return gui.isInstance(net.minecraft.client.Minecraft.getInstance().screen);
    }
}
