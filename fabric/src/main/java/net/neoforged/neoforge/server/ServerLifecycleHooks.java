package net.neoforged.neoforge.server;

import net.minecraft.server.MinecraftServer;

/** 今のサーバー */
public final class ServerLifecycleHooks {
    private static volatile MinecraftServer currentServer;

    private ServerLifecycleHooks() {
    }

    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }

    public static void setCurrentServer(MinecraftServer server) {
        currentServer = server;
    }
}
