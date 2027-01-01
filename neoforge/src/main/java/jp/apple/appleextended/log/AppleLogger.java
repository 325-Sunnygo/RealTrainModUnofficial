package jp.apple.appleextended.log;

import jp.apple.appleextended.AppleLib;
import jp.apple.appleextended.config.AppleConfig;
import jp.apple.appleextended.util.AppleDir;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** ブロックの設置と破壊を AppleLib/log に残す */
public final class AppleLogger {
    private static final DateTimeFormatter LINE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    /** 書き込みでサーバーを待たせない */
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "AppleLogger-Writer");
        thread.setDaemon(true);
        return thread;
    });
    private static Path file;

    private AppleLogger() {
    }

    public static void logBlockChange(Player player, BlockPos pos, BlockState state, String action) {
        if (!AppleConfig.enableBlockChangeLog || player == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        String line = "[%s] %s %s %s %d %d %d%n".formatted(LINE_TIME.format(now), player.getGameProfile().getName(), action,
            BuiltInRegistries.BLOCK.getKey(state.getBlock()), pos.getX(), pos.getY(), pos.getZ());
        WRITER.execute(() -> write(now, line));
    }

    private static void write(LocalDateTime now, String line) {
        try {
            if (file == null) {
                Path folder = AppleDir.getAppleLibDir().toPath().resolve("log");
                Files.createDirectories(folder);
                file = folder.resolve("blockchange-" + FILE_TIME.format(now) + ".log");
            }
            try (Writer out = Files.newBufferedWriter(file, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND)) {
                out.write(line);
            }
        } catch (IOException e) {
            AppleLib.LOGGER.warn("[AppleLogger] {}", e.toString());
        }
    }
}
