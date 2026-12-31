package jp.ngt.mccompat;

/** 旧 FML の Loader */
public final class FmlLoader {
    private FmlLoader() {
    }

    public static boolean isModLoaded(String modid) {
        if (modid == null) {
            return false;
        }
        try {
            return net.neoforged.fml.ModList.get().isLoaded(modid);
        } catch (Throwable t) {
            return false;
        }
    }
}
