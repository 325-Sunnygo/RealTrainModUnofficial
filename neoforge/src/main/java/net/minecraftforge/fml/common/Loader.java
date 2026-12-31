package net.minecraftforge.fml.common;

/** 旧 FML の Loader */
public final class Loader {

    private static final Loader INSTANCE = new Loader();

    private Loader() {
    }

    public static Loader instance() {
        return INSTANCE;
    }

    public static boolean isModLoaded(String modid) {
        if (modid == null || modid.isBlank()) {
            return false;
        }
        try {
            return net.neoforged.fml.ModList.get() != null
                    && net.neoforged.fml.ModList.get().isLoaded(modid);
        } catch (Throwable t) {
            return false;
        }
    }
}
