package net.neoforged.fml;

import net.fabricmc.loader.api.FabricLoader;

import java.util.Optional;

/** mod の一覧 */
public final class ModList {
    private static final ModList INSTANCE = new ModList();

    public static ModList get() {
        return INSTANCE;
    }

    public boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public Optional<ModContainer> getModContainerById(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(ModContainer::new);
    }

    /** getFile().findResource 用 */
    public ModFileShim getModFileById(String modId) {
        return FabricLoader.getInstance().getModContainer(modId)
            .map(ModFileShim::new).orElse(null);
    }

    public static final class ModFileShim {
        private final net.fabricmc.loader.api.ModContainer container;

        ModFileShim(net.fabricmc.loader.api.ModContainer container) {
            this.container = container;
        }

        public ModFileShim getFile() {
            return this;
        }

        public java.nio.file.Path findResource(String... path) {
            return container.findPath(String.join("/", path)).orElse(null);
        }

        /** jar の場所 */
        public java.nio.file.Path getFilePath() {
            java.util.List<java.nio.file.Path> roots = container.getRootPaths();
            if (roots.isEmpty()) {
                return null;
            }
            java.nio.file.Path root = roots.get(0);
            // jar の中なら jar 自身
            java.nio.file.FileSystem fs = root.getFileSystem();
            if (!fs.equals(java.nio.file.FileSystems.getDefault())) {
                try {
                    String uri = fs.toString();
                    java.nio.file.Path jar = java.nio.file.Path.of(uri);
                    if (java.nio.file.Files.exists(jar)) {
                        return jar;
                    }
                } catch (Exception ignored) {
                    // 分からなければそのまま
                }
            }
            return root;
        }
    }
}
