package net.neoforged.fml;

/** mod の情報 */
public class ModContainer {
    private final net.fabricmc.loader.api.ModContainer fabric;

    public ModContainer(net.fabricmc.loader.api.ModContainer fabric) {
        this.fabric = fabric;
    }

    public ModContainer() {
        this(net.fabricmc.loader.api.FabricLoader.getInstance()
            .getModContainer("realtrainmodunofficial").orElseThrow());
    }

    public String getModId() {
        return fabric.getMetadata().getId();
    }

    public net.fabricmc.loader.api.ModContainer getFabricContainer() {
        return fabric;
    }

    public String getVersionString() {
        return fabric.getMetadata().getVersion().getFriendlyString();
    }

    /** getVersion().toString() 用 */
    public ModInfo getModInfo() {
        return new ModInfo(this.fabric);
    }

    public static final class ModInfo {
        private final net.fabricmc.loader.api.ModContainer fabric;

        ModInfo(net.fabricmc.loader.api.ModContainer fabric) {
            this.fabric = fabric;
        }

        public String getVersion() {
            return this.fabric.getMetadata().getVersion().getFriendlyString();
        }
    }

    /** Fabric には無いので何もしない */
    public <T> void registerExtensionPoint(Class<T> point, java.util.function.Supplier<? extends T> factory) {
    }

    public <T> void registerExtensionPoint(Class<T> point, T instance) {
    }

    private final java.util.List<net.neoforged.fml.config.ModConfig> configs = new java.util.ArrayList<>();

    public void registerConfig(net.neoforged.fml.config.ModConfig.Type type, Object spec) {
        configs.add(new net.neoforged.fml.config.ModConfig(type, spec));
    }

    public java.util.List<net.neoforged.fml.config.ModConfig> getConfigs() {
        return configs;
    }
}
