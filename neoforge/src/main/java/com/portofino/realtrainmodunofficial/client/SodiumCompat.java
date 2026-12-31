package com.portofino.realtrainmodunofficial.client;

import net.neoforged.fml.ModList;

/** Sodium の有無 */
public final class SodiumCompat {
    private static volatile Boolean present;
    private static volatile boolean reported;

    private SodiumCompat() {
    }

    public static boolean isSodiumPresent() {
        Boolean p = present;
        if (p == null) {
            boolean found = false;
            try {
                found = ModList.get() != null
                    && (ModList.get().isLoaded("sodium") || ModList.get().isLoaded("embeddium"));
            } catch (Throwable ignored) {
                found = false;
            }
            present = p = found;
        }
        return p;
    }

    public static void report() {
        if (reported) {
            return;
        }
        reported = true;
        if (isSodiumPresent()) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.info(
                "[RTMU] Sodium detected: baked VBO model path stays enabled (fastest under both)");
        }
    }
}
