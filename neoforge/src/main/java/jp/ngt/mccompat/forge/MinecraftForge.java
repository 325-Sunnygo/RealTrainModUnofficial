package jp.ngt.mccompat.forge;

/** 旧 MinecraftForge */
public final class MinecraftForge {
    public static final EventBus EVENT_BUS = new EventBus();
    public static final EventBus TERRAIN_GEN_BUS = new EventBus();
    public static final EventBus ORE_GEN_BUS = new EventBus();
    public static final String MC_VERSION = "1.7.10";

    private MinecraftForge() {
    }

    public static String getBrandingVersion() {
        return "Minecraft Forge";
    }
}
