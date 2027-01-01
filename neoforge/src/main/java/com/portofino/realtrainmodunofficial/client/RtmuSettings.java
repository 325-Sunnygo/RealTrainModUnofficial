package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** RTMU だけの設定 (画面側)。本家の項目は RTM.cfg にある */
public final class RtmuSettings {
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("realtrainmodunofficial").resolve("rtmu.properties");
    private static final String REALTIME_SOUND = "realtimeSound";

    /** 乗っている車両の音スクリプトの音を、RTMU が波形から作って鳴らす */
    private static boolean realtimeSound;

    static {
        if (Files.isRegularFile(FILE)) {
            Properties saved = new Properties();
            try (Reader in = Files.newBufferedReader(FILE)) {
                saved.load(in);
                realtimeSound = Boolean.parseBoolean(saved.getProperty(REALTIME_SOUND));
            } catch (IOException e) {
                RealTrainModUnofficial.LOGGER.warn("Could not read {}", FILE.getFileName(), e);
            }
        }
    }

    private RtmuSettings() {
    }

    public static boolean realtimeSound() {
        return realtimeSound;
    }

    public static void setRealtimeSound(boolean enabled) {
        if (realtimeSound == enabled) return;
        realtimeSound = enabled;
        Properties saved = new Properties();
        saved.setProperty(REALTIME_SOUND, String.valueOf(enabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer out = Files.newBufferedWriter(FILE)) {
                saved.store(out, "RTMU settings");
            }
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("Could not save {}", FILE.getFileName(), e);
        }
    }
}
