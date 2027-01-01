package jp.ngt.mccompat.forge;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.function.Supplier;

/** 今のイベントを旧イベントとして流す。聞き手が無ければ何もしない */
public final class ForgeEvents {
    private ForgeEvents() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(ServerTickEvent.Post.class, event -> tick(event.getServer()));
        bus.addListener(PlayerLoggedInEvent.class, event ->
            post(PlayerEvent.PlayerLoggedInEvent.class, () -> new PlayerEvent.PlayerLoggedInEvent(event.getEntity())));
        bus.addListener(PlayerLoggedOutEvent.class, event ->
            post(PlayerEvent.PlayerLoggedOutEvent.class, () -> new PlayerEvent.PlayerLoggedOutEvent(event.getEntity())));
        bus.addListener(EntityJoinLevelEvent.class, event -> {
            Level level = event.getEntity().level();
            if (post(EntityJoinWorldEvent.class, () -> new EntityJoinWorldEvent(event.getEntity(), level))) {
                event.setCanceled(true);
            }
        });
    }

    /** 1.7.10 は FML の bus、1.12.2 は Forge の bus */
    public static <T extends Event> boolean post(Class<T> type, Supplier<T> event) {
        EventBus forge = MinecraftForge.EVENT_BUS, fml = FMLCommonHandler.instance().bus();
        boolean first = forge.listens(type), second = fml.listens(type);
        if (!first && !second) {
            return false;
        }
        T made = event.get();
        return (first && forge.post(made)) | (second && fml.post(made));
    }

    private static void tick(MinecraftServer server) {
        for (TickEvent.Phase phase : TickEvent.Phase.values()) {
            post(TickEvent.ServerTickEvent.class, () -> new TickEvent.ServerTickEvent(phase));
            for (ServerLevel level : server.getAllLevels()) {
                post(TickEvent.WorldTickEvent.class, () -> new TickEvent.WorldTickEvent(Side.SERVER, phase, level));
            }
            for (var player : server.getPlayerList().getPlayers()) {
                post(TickEvent.PlayerTickEvent.class, () -> new TickEvent.PlayerTickEvent(phase, player));
            }
        }
    }
}
