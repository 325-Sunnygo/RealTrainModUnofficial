package net.neoforged.fml;

/** シム: Fabric の ModContainer の薄いラッパ。 */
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

    /** NeoForge の ModContainer#getModInfo.getVersion 相当の簡易版。 */
    public String getVersionString() {
        return fabric.getMetadata().getVersion().getFriendlyString();
    }

    /**
     * NeoForge の getModInfo 相当。
     * 共有コードが c.getModInfo.getVersion.toString の形で書いてあるので、
     * その形のまま通すために用意している。
     */
    public ModInfo getModInfo() {
        return new ModInfo(this.fabric);
    }

    /** #getModInfo 用。バージョンだけ持つ。 */
    public static final class ModInfo {
        private final net.fabricmc.loader.api.ModContainer fabric;

        ModInfo(net.fabricmc.loader.api.ModContainer fabric) {
            this.fabric = fabric;
        }

        /** toString でそのまま版番号になる (NeoForge の ArtifactVersion と同じ使い方)。 */
        public String getVersion() {
            return this.fabric.getMetadata().getVersion().getFriendlyString();
        }
    }

    /**
     * config 画面登録等の NeoForge 専用フック。Fabric に相当物が無いので受けるだけ。
     * ラムダを直接渡せるよう Supplier で受ける (Object だと関数型として解決できない)。
     */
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
