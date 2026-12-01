package com.portofino.realtrainmodunofficial;

import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;

/** MOD default set (E257_DefaultPack ) decompress */
public final class DefaultAssetsFolder {
    private DefaultAssetsFolder() {
    }

    /** Path (exists return create ensure ) */
    public static Path get() {
        // FML outer (test ) -Drtmu.gameDir / directory
        Path gameDir = FMLPaths.GAMEDIR.get();
        if (gameDir == null) {
            String prop = System.getProperty("rtmu.gameDir");
            gameDir = prop != null ? java.nio.file.Paths.get(prop)
                : java.nio.file.Paths.get(System.getProperty("user.dir"));
        }
        return gameDir.resolve("config")
            .resolve(RealTrainModUnofficial.MODID).resolve("bundled_pack_cache");
    }

    /** create return */
    public static Path ensure() {
        Path dir = get();
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not create default assets folder {}", com.portofino.realtrainmodunofficial.util.LogPaths.safe(dir), e);
        }
        return dir;
    }
}
