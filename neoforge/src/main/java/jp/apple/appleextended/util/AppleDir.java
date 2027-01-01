package jp.apple.appleextended.util;

import net.neoforged.fml.loading.FMLPaths;

import java.io.File;

/** AppleExtended のフォルダー */
public final class AppleDir {
    private AppleDir() {
    }

    /** appleLibDir: 使う時に作る */
    public static File getAppleLibDir() {
        File folder = FMLPaths.GAMEDIR.get().resolve("AppleLib").toFile();
        folder.mkdirs();
        return folder;
    }
}
