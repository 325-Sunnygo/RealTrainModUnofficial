package com.portofino.realtrainmodunofficial;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Extracts bundled packs to the dedicated rtm_default_assets folder. */
public final class BundledPackInstaller {

    private BundledPackInstaller() {
    }

    public static void installDefaultPacks() {
        try {
            installBundledPacksToDefaultAssets();
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not install bundled default packs", e);
        }
    }

    /** Installs the default bundled pack into rtm_default_assets, not mods. */
    private static void installBundledPacksToDefaultAssets() throws IOException {
        Path assetsDir = DefaultAssetsFolder.ensure();
        Path modsDir = FMLPaths.GAMEDIR.get().resolve("mods");
        for (String category : new String[]{"rail", "installed_object", "vehicle"}) {
            for (Path bundledPack : BundledPackStore.listBundledPacks(category)) {
                String fileName = bundledPack.getFileName().toString();
                Path target = assetsDir.resolve(fileName);
                Path userCopy = modsDir.resolve(fileName);
                if (Files.exists(userCopy)) {
                    // mods
                    RealTrainModUnofficial.LOGGER.info(
                        "[RTMU] 同梱パック {} は mods 側を優先します (同梱版は展開しません)", fileName);
                    Files.deleteIfExists(target);
                    continue;
                }
                Files.copy(bundledPack, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
            // Readme (zip outer) zip same
            for (Path extra : BundledPackStore.listBundledExtras(category)) {
                Path target = assetsDir.resolve(extra.getFileName().toString());
                Files.copy(extra, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
        }
    }
}
