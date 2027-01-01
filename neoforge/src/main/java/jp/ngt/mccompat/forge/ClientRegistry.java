package jp.ngt.mccompat.forge;

import net.minecraft.client.KeyMapping;

/** 旧 ClientRegistry */
@SuppressWarnings("unused")
public final class ClientRegistry {
    private ClientRegistry() {
    }

    /** 作った時点で押せるので、ここでは何もしない */
    public static void registerKeyBinding(KeyMapping key) {
    }
}
