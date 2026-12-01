package net.minecraftforge.fml.common;

/** Forge (1.7.10/1.12.2) net.minecraftforge.fml.… */
public final class Loader {

    private static final Loader INSTANCE = new Loader();

    private Loader() {
    }

    public static Loader instance() {
        return INSTANCE;
    }

    /** modid NeoForge ModList */
    public static boolean isModLoaded(String modid) {
        if (modid == null || modid.isBlank()) {
            return false;
        }
        try {
            return net.neoforged.fml.ModList.get() != null
                    && net.neoforged.fml.ModList.get().isLoaded(modid);
        } catch (Throwable t) {
            // ModList initialization (script )
            return false;
        }
    }
}
