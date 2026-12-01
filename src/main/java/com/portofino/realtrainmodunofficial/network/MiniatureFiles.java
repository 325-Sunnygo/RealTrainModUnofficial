package com.portofino.realtrainmodunofficial.network;

import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;

/** (NGTO) save MCTE same dedicated */
public final class MiniatureFiles {

    public static final String EXTENSION = ".ngto";

    private MiniatureFiles() {
    }

    /** < >/mcte/miniature */
    public static Path dir() {
        Path p = FMLPaths.GAMEDIR.get().resolve("mcte").resolve("miniature");
        try {
            Files.createDirectories(p);
        } catch (Exception ignored) {
            // failure
        }
        return p;
    }
}
