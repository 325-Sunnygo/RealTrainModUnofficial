package com.portofino.realtrainmodunofficial;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** 同梱パックを rtm_default_assets へ展開 */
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

    private static void installBundledPacksToDefaultAssets() throws IOException {
        Path assetsDir = DefaultAssetsFolder.ensure();
        Path packFolder = com.portofino.realtrainmodunofficial.modelpack.PackFolder.get();
        for (String category : new String[]{"rail", "installed_object", "vehicle"}) {
            for (Path bundledPack : BundledPackStore.listBundledPacks(category)) {
                String fileName = bundledPack.getFileName().toString();
                Path target = assetsDir.resolve(fileName);
                Path userCopy = packFolder.resolve(fileName);
                if (Files.exists(userCopy)) {
                    RealTrainModUnofficial.LOGGER.info(
                        "[RTMU] 同梱パック {} は mods/rtmu 側を優先します (同梱版は展開しません)", fileName);
                    Files.deleteIfExists(target);
                    continue;
                }
                Files.copy(bundledPack, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
            for (Path extra : BundledPackStore.listBundledExtras(category)) {
                Path target = assetsDir.resolve(extra.getFileName().toString());
                Files.copy(extra, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            }
        }
    }
}
