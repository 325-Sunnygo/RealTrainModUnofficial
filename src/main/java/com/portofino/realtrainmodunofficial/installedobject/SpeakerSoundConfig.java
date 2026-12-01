package com.portofino.realtrainmodunofficial.installedobject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** ID(1 64) → ogg keep */
public final class SpeakerSoundConfig {
    public static final int MAX_SOUND_ID = 64;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "speaker_sounds.json";

    // sounds[id-1] = "rtm:..." namespace o…
    private static final String[] SOUNDS = new String[MAX_SOUND_ID];

    private static boolean loaded = false;

    private SpeakerSoundConfig() {
    }

    private static Path configFile() {
        return FMLPaths.GAMEDIR.get()
            .resolve("config")
            .resolve("realtrainmodunofficial")
            .resolve(FILE_NAME);
    }

    /** server etc. 1 call config from */
    public static synchronized void load() {
        loaded = true;
        Path file = configFile();
        if (!Files.exists(file)) {
            return;
        }
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            String[] arr = GSON.fromJson(json, String[].class);
            if (arr != null) {
                for (int i = 0; i < MAX_SOUND_ID && i < arr.length; i++) {
                    SOUNDS[i] = arr[i];
                }
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to load speaker_sounds.json", e);
        }
    }

    private static synchronized void save() {
        Path file = configFile();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(SOUNDS), StandardCharsets.UTF_8);
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to save speaker_sounds.json", e);
        }
    }

    /** ID(1 64) support return set null */
    public static synchronized String getSound(int id) {
        if (!loaded) {
            load();
        }
        if (id < 1 || id > MAX_SOUND_ID) {
            return null;
        }
        String s = SOUNDS[id - 1];
        if (s == null || s.isBlank() || s.equals("null")) {
            return null;
        }
        return s;
    }

    /** ID(1 64) set server config save */
    public static synchronized void setSound(int id, String sound, boolean saveToDisk) {
        if (id < 1 || id > MAX_SOUND_ID) {
            return;
        }
        SOUNDS[id - 1] = (sound == null || sound.isBlank()) ? null : sound;
        if (saveToDisk) {
            save();
        }
    }

    /** syncpacket for length MAX_SOUND_ID */
    public static synchronized String[] snapshot() {
        if (!loaded) {
            load();
        }
        String[] copy = new String[MAX_SOUND_ID];
        for (int i = 0; i < MAX_SOUND_ID; i++) {
            copy[i] = SOUNDS[i] == null ? "" : SOUNDS[i];
        }
        return copy;
    }

    /** syncpacketreceive client up save */
    public static synchronized void replaceAll(String[] incoming) {
        loaded = true;
        for (int i = 0; i < MAX_SOUND_ID; i++) {
            SOUNDS[i] = (incoming != null && i < incoming.length) ? incoming[i] : null;
        }
    }
}
