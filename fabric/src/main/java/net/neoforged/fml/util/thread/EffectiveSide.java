package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** 今のスレッドの論理サイド */
public final class EffectiveSide {
    private EffectiveSide() {
    }

    public static LogicalSide get() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()) {
            return LogicalSide.SERVER;
        }
        return LogicalSide.CLIENT;
    }
}
