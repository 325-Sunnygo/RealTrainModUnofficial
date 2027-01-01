package com.portofino.realtrainmodunofficial.modelpack;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** モデルパックを入れる場所 (mods/rtmu)。mod の jar と混ざらない。起動時に作る */
public final class PackFolder {
    private PackFolder() {
    }

    public static Path get() {
        return FMLPaths.GAMEDIR.get().resolve("mods").resolve("rtmu");
    }

    /** 無ければ作る */
    public static void ensure() {
        try {
            Files.createDirectories(get());
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("Could not create {}", get(), e);
        }
    }
}
