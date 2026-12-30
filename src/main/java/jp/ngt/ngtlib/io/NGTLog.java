package jp.ngt.ngtlib.io;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** NGTLib jp.ngt.ngtlib.io.NGTLog */
public final class NGTLog {
    public static final Logger logger = LogManager.getLogger("NGT");

    private NGTLog() {
    }

    public static void debug(String par1) {
        debug(par1, new Object[0]);
    }

    public static void debug(String par1, Object... par2) {
        if (par2 == null || par2.length == 0) {
            logger.log(Level.INFO, par1);
        } else {
            logger.log(Level.INFO, String.format(par1, par2));
        }
    }

    /** format */
    public static void sendChatMessage(Player player, String message, Object... objects) {
        if (player == null) {
            return;
        }
        player.displayClientMessage(Component.translatable(message, objects), false);
    }

    /** PlayerCompat (SRB3/NGTO script pass) */
    public static void sendChatMessage(Object player, String message, Object... objects) {
        Player real = jp.ngt.mccompat.PlayerCompat.unwrap(player);
        sendChatMessage(real, message, objects);
    }

    /** format */
    public static void sendChatMessageToAll(String message, Object... objects) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            debug("[NGTLog] Can't send message. This is client.");
        } else {
            server.getPlayerList().broadcastSystemMessage(Component.translatable(message, objects), false);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void showChatMessage(Component component) {
        net.minecraft.client.Minecraft.getInstance().gui.getChat().addMessage(component);
    }

    @OnlyIn(Dist.CLIENT)
    public static void showChatMessage(String message, Object... objects) {
        showChatMessage(Component.literal(String.format(message, objects)));
    }

    // ---- 1.12.2 の計測とトレース ----

    private static final java.util.ArrayDeque<Long> START_TIMES = new java.util.ArrayDeque<>();

    public static void trace(String par1, Object... par2) {
        logger.trace(par2 == null || par2.length == 0 ? par1 : String.format(par1, par2));
    }

    public static synchronized void startTimer() {
        START_TIMES.push(System.currentTimeMillis());
    }

    public static synchronized void stopTimer(String msg) {
        if (START_TIMES.isEmpty()) {
            debug("Timer is not started");
        } else {
            debug(msg + ":" + (System.currentTimeMillis() - START_TIMES.pop()) + "ms");
        }
    }

    public static void resetTimer(String msg) {
        stopTimer(msg);
        startTimer();
    }
}
