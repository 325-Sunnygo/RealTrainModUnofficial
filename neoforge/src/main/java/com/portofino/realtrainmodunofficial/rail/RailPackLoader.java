package com.portofino.realtrainmodunofficial.rail;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.portofino.realtrainmodunofficial.BundledPackStore;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import net.neoforged.fml.loading.FMLPaths;

import com.portofino.realtrainmodunofficial.util.PackZip;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** レールの JSON を読む */
public class RailPackLoader {
    private static final List<RailDefinition> LOADED = new ArrayList<>();
    private static final Map<String, Path> VIRTUAL_PACKS = new ConcurrentHashMap<>();
    private static boolean loaded = false;

    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        LOADED.clear();
        try(var tasks=OrderedPackTasks.begin()) {
        loadFromModJar();
        loadFromExternalDirectories();
        loadFromGameDirectories();
        }
        RailRegistry.setDefinitions(LOADED);
    }

    private static void loadFromModJar() {
        loadBuiltinRailsFromModJar();
        try {
            for (Path path : BundledPackStore.listBundledPacks("rail")) {
                loadRailPackFile(path, path.getFileName().toString());
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not load bundled rail packs from mod jar", e);
        }
    }

    /** jar に同梱のレール */
    private static void loadBuiltinRailsFromModJar() {
        try {
            var modFileEntry = net.neoforged.fml.ModList.get().getModFileById(RealTrainModUnofficial.MODID);
            if (modFileEntry == null) {
                return;
            }
            Path jsonDir = modFileEntry.getFile().findResource("assets", "minecraft", "models", "json");
            if (jsonDir == null || !Files.isDirectory(jsonDir)) {
                return;
            }
            int[] count = {0};
            try (var stream = Files.list(jsonDir)) {
                stream.filter(Files::isRegularFile)
                    .filter(p -> isRailJson(p.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .forEach(p -> {
                        try {
                            OrderedPackTasks.read(p,bytes->parseRailJson(bytes,RealTrainModUnofficial.MODID));
                            count[0]++;
                        } catch (Exception e) {
                            RealTrainModUnofficial.LOGGER.warn("Failed to load bundled rail {}", p.getFileName(), e);
                        }
                    });
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not load bundled rail definitions", e);
        }
    }

    private static void loadFromExternalDirectories() {
        for (String dirName : new String[]{"rail_packs", "packs", ""}) {
            try {
                Path externalDir = FMLPaths.GAMEDIR.get().resolve("config").resolve("realtrainmodunofficial");
                if (!dirName.isEmpty()) externalDir = externalDir.resolve(dirName);
                if (Files.isDirectory(externalDir)) loadArchiveDirectory(externalDir);
            } catch (Exception e) {
                RealTrainModUnofficial.LOGGER.warn("Could not scan external rail packs {}", dirName, e);
            }
        }
    }

    private static void loadFromGameDirectories() {
        try {
            var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
            if(active!=null && Files.isDirectory(active))loadArchiveDirectory(active);
            Path gameDir = FMLPaths.GAMEDIR.get();
            if (Files.isDirectory(gameDir)) {
                loadArchiveDirectory(gameDir);
                Path modsDir = gameDir.resolve("mods");
                // パックは mods/rtmu。mods の直下は mod だけ
                Path packFolder = com.portofino.realtrainmodunofficial.modelpack.PackFolder.get();
                if (Files.isDirectory(packFolder)) loadArchiveDirectory(packFolder);
                Path modelPacksDir = modsDir.resolve("modelpacks");
                if (Files.isDirectory(modelPacksDir)) loadArchiveDirectory(modelPacksDir);
            }
            Path contentDir = gameDir.resolve("content");
            if (Files.isDirectory(contentDir)) loadArchiveDirectory(contentDir);
            Path vp = gameDir.resolve("vehicle_packs");
            if (Files.isDirectory(vp)) loadArchiveDirectory(vp);
            Path defaultAssets = com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get();
            if (Files.isDirectory(defaultAssets)) loadArchiveDirectory(defaultAssets);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not scan game directory for rail packs", e);
        }
    }

    private static void loadArchiveDirectory(Path dir) throws IOException {
        try (var stream = Files.list(dir)) {
            // zip と jar
            stream.filter(RailPackLoader::isSupportedArchive)
                .forEach(zipPath -> {
                    try {
                        loadRailPackFile(zipPath, zipPath.getFileName().toString());
                    } catch (Exception e) {
                        RealTrainModUnofficial.LOGGER.warn("Failed to load rail pack {}", zipPath.getFileName(), e);
                    }
                });
        }
    }

    private static boolean isSupportedArchive(Path path) {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".zip") && !fileName.endsWith(".jar")) {
            return false;
        }
        // 自分の jar は読まない
        return !fileName.contains("realtrainmodunofficial")
            && !fileName.contains("rtm-official-assets")
            && !fileName.contains("kaizpatchx")
            && !BundledPackStore.isOwnModJar(path);
    }

    public static synchronized void reload() {
        VIRTUAL_PACKS.clear();
        loaded = false;
        load();
    }

    private static void loadRailPackFile(Path path, String packName) throws IOException {
        loadRailPack(path, packName, 0);
    }

    private static void loadRailPack(Path archive, String packName, int depth) throws IOException {
        List<PackZip.Entry> nestedArchives = new ArrayList<>();
        for (PackZip.Entry entry : PackZip.scan(archive, name -> wanted(normalize(name), depth))) {
            if (isRailJson(normalize(entry.name()))) parseRailJson(entry.bytes(), packName);
            else nestedArchives.add(entry);
        }
        for (PackZip.Entry nested : nestedArchives) {
            String name = normalize(nested.name());
            loadRailPack(materializeNestedPack(name, nested.bytes()), name, depth + 1);
        }
    }

    private static PackZip.Want wanted(String name, int depth) {
        return isRailJson(name) || depth < 2 && isArchiveName(name) ? PackZip.Want.BYTES : PackZip.Want.SKIP;
    }

    private static Path nestedPackCache() {
        return FMLPaths.GAMEDIR.get().resolve("config").resolve("realtrainmodunofficial").resolve("nested_pack_cache");
    }

    /**
     * 今回どのパックからも出てこなかった控えを消す。元のパックを外しても、残すと入れたままの扱いになる。
     * 全部のパックを読み終えてから呼ぶ
     */
    public static void sweepNestedPacks() {
        Path cacheDir = nestedPackCache();
        if (!Files.isDirectory(cacheDir)) return;
        var used = new java.util.HashSet<>(VIRTUAL_PACKS.values());
        boolean removed = false;
        try (var files = Files.list(cacheDir)) {
            for (Path file : (Iterable<Path>) files::iterator) {
                if (!Files.isRegularFile(file) || used.contains(file)) continue;
                Files.delete(file);
                removed = true;
            }
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("Could not clean nested pack cache", e);
        }
        // 消した物を一覧から外す
        if (removed) jp.ngt.ngtlib.io.NGTFileLoader.invalidateAssets();
    }

    public static Path materializeNestedPack(String nestedName, byte[] bytes) throws IOException {
        String leaf = nestedName == null || nestedName.isBlank() ? "nested_pack.zip"
            : normalize(nestedName).substring(normalize(nestedName).lastIndexOf('/') + 1);
        String safeName = leaf.replaceAll("[^A-Za-z0-9._-]", "_");
        String hash = Integer.toHexString(Arrays.hashCode(bytes));
        Path cacheDir = nestedPackCache();
        Files.createDirectories(cacheDir);
        Path cached = cacheDir.resolve(hash + "_" + safeName);
        if (!Files.exists(cached) || Files.size(cached) != bytes.length) {
            Files.write(cached, bytes);
        }
        VIRTUAL_PACKS.put(leaf, cached);
        VIRTUAL_PACKS.put(nestedName, cached);
        VIRTUAL_PACKS.put(cached.getFileName().toString(), cached);
        return cached;
    }

    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();

    private static void parseRailJson(byte[] bytes, String packName) {
        OrderedPackTasks.submit(()->parseRailJsonNow(bytes,packName));
    }
    private static void parseRailJsonNow(byte[] bytes,String packName) {
        try {
            JsonElement el = JsonParser.parseString(PackTextDecoder.decodeJson(bytes));
            if (!el.isJsonObject()) return;
            JsonObject source = el.getAsJsonObject();
            if (!source.has("model") && source.has("railModel2")) source.add("model", source.get("railModel2"));
            // 配列でない古い書き方は道床なし
            if (source.has("defaultBallast") && !source.get("defaultBallast").isJsonArray()) source.remove("defaultBallast");
            jp.ngt.rtm.modelpack.cfg.RailConfig config = GSON.fromJson(source, jp.ngt.rtm.modelpack.cfg.RailConfig.class);
            if (config.railName == null) config.railName = "rail";
            config.init();
            if (config.model.modelFile == null || config.model.modelFile.isBlank()) return;
            RailDefinition definition = new RailDefinition(packName, config);
            OrderedPackTasks.publish(definition, LOADED::add);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to parse rail json in {}: {}", packName, e.getMessage());
        }
    }

    private static boolean isRailJson(String path) {
        if (!path.endsWith(".json")) return false;
        String n = path.substring(path.lastIndexOf('/') + 1).toLowerCase();
        return n.startsWith("modelrail_");
    }

    private static boolean isArchiveName(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".zip") || lower.endsWith(".jar");
    }

    private static String normalize(String raw) {
        return raw.replace('\\', '/');
    }

    public static Path resolvePackPath(String packName) {
        if (packName == null || packName.isBlank()) return null;
        if (RealTrainModUnofficial.MODID.equalsIgnoreCase(packName)) {
            Path root = BundledPackStore.getModResourceRoot();
            if (root != null) return root;
        }
        Path virtual = VIRTUAL_PACKS.get(packName);
        if (virtual != null && Files.exists(virtual)) return virtual;
        var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
        if(active!=null && !packName.contains("/") && !packName.contains("\\") && Files.exists(active.resolve(packName)))return active.resolve(packName);
        String normalizedPackName = normalize(packName);
        String leafPackName = normalizedPackName.contains("/")
            ? normalizedPackName.substring(normalizedPackName.lastIndexOf('/') + 1)
            : normalizedPackName;
        virtual = VIRTUAL_PACKS.get(leafPackName);
        if (virtual != null && Files.exists(virtual)) return virtual;
        try {
            Path direct = Path.of(packName);
            if (direct.isAbsolute() && Files.exists(direct)) return direct;
        } catch (Exception ignored) {}
        for (String dir : new String[]{"rail_packs", "packs", "vehicle_packs", ""}) {
            try {
                Path ext = FMLPaths.GAMEDIR.get().resolve("config").resolve("realtrainmodunofficial");
                if (!dir.isEmpty()) ext = ext.resolve(dir);
                ext = ext.resolve(packName);
                if (Files.exists(ext)) return ext;
            } catch (Exception ignored) {
            }
        }
        Path gameDir = FMLPaths.GAMEDIR.get();
        Path candidate = gameDir.resolve(packName);
        if (Files.exists(candidate)) return candidate;
        Path inPackFolder = com.portofino.realtrainmodunofficial.modelpack.PackFolder.get().resolve(packName);
        if (Files.exists(inPackFolder)) return inPackFolder;
        Path modelPacksDir = gameDir.resolve("mods").resolve("modelpacks").resolve(packName);
        if (Files.exists(modelPacksDir)) return modelPacksDir;
        Path defaultAssetsPack = com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get().resolve(packName);
        if (Files.exists(defaultAssetsPack)) return defaultAssetsPack;
        Path contentDir = gameDir.resolve("content").resolve(packName);
        if (Files.exists(contentDir)) return contentDir;
        Path nestedCacheDir = nestedPackCache();
        if (Files.isDirectory(nestedCacheDir)) {
            try (var stream = java.nio.file.Files.list(nestedCacheDir)) {
                java.util.Optional<Path> hit = stream
                    .filter(java.nio.file.Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith("_" + leafPackName))
                    .findFirst();
                if (hit.isPresent()) {
                    VIRTUAL_PACKS.put(packName, hit.get());
                    VIRTUAL_PACKS.put(leafPackName, hit.get());
                    return hit.get();
                }
            } catch (Exception ignored) {}
        }
        Path materialized = BundledPackStore.materializeBundledPack(packName);
        if (materialized != null) return materialized;
        if (RealTrainModUnofficial.MODID.equalsIgnoreCase(packName)) {
            // 開発環境では jar が無い
            Path officialModsDir = gameDir.resolve("mods");
            try (var stream = java.nio.file.Files.list(officialModsDir)) {
                java.util.Optional<Path> hit = stream
                    .filter(java.nio.file.Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
                        return name.endsWith(".zip") && name.contains("rtm-official-assets");
                    })
                    .findFirst();
                if (hit.isPresent()) return hit.get();
            } catch (Exception ignored) {}
        }
        return null;
    }

}
