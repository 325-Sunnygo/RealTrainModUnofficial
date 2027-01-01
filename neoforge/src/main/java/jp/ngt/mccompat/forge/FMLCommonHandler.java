package jp.ngt.mccompat.forge;

import net.minecraft.server.MinecraftServer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** 旧 FMLCommonHandler */
public final class FMLCommonHandler {
    private static final FMLCommonHandler INSTANCE = new FMLCommonHandler();

    private final EventBus bus = new EventBus();

    private FMLCommonHandler() {
    }

    public static FMLCommonHandler instance() {
        return INSTANCE;
    }

    public EventBus bus() {
        return this.bus;
    }

    public Side getSide() {
        return FMLEnvironment.dist == Dist.CLIENT ? Side.CLIENT : Side.SERVER;
    }

    public Side getEffectiveSide() {
        return EffectiveSide.get().isServer() ? Side.SERVER : Side.CLIENT;
    }

    public MinecraftServer getMinecraftServerInstance() {
        return ServerLifecycleHooks.getCurrentServer();
    }

    public String getModName() {
        return "fml,forge";
    }
}
