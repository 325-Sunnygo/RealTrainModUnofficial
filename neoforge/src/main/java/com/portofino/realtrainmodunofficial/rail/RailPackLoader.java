package com.portofino.realtrainmodunofficial.rail;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.portofino.realtrainmodunofficial.BundledPackStore;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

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
                if (Files.isDirectory(modsDir)) {
                    loadArchiveDirectory(modsDir);
                    Path modelPacksDir = modsDir.resolve("modelpacks");
                    if (Files.isDirectory(modelPacksDir)) loadArchiveDirectory(modelPacksDir);
                }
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

    private static void loadRailPackFile(java.nio.file.Path path, String packName) throws Exception {
        com.portofino.realtrainmodunofficial.util.PackZip.readWithFallback(
            () -> Files.newInputStream(path), packName,
            (in, charset) -> loadRailPack(in, packName, 0, charset));
    }

    private static void loadRailPack(InputStream zipInput, String packName, int depth,
                                     java.nio.charset.Charset charset) throws IOException {
        List<byte[]> jsonBytes = new ArrayList<>();
        List<NestedArchive> nestedArchives = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(zipInput, charset)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    String name = normalize(entry.getName());
                    if (isRailJson(name)) {
                        jsonBytes.add(zip.readAllBytes());
                    } else if (depth < 2 && isArchiveName(name)) {
                        nestedArchives.add(new NestedArchive(name, zip.readAllBytes()));
                    }
                }
                zip.closeEntry();
            }
        }
        for (byte[] bytes : jsonBytes) {
            parseRailJson(bytes, packName);
        }
        for (NestedArchive nested : nestedArchives) {
            Path materialized = materializeNestedPack(nested.name(), nested.bytes());
            try (InputStream input = Files.newInputStream(materialized)) {
                loadRailPack(input, nested.name(), depth + 1, charset);
            }
        }
    }

    public static Path materializeNestedPack(String nestedName, byte[] bytes) throws IOException {
        String leaf = nestedName == null || nestedName.isBlank() ? "nested_pack.zip"
            : normalize(nestedName).substring(normalize(nestedName).lastIndexOf('/') + 1);
        String safeName = leaf.replaceAll("[^A-Za-z0-9._-]", "_");
        String hash = Integer.toHexString(Arrays.hashCode(bytes));
        Path cacheDir = FMLPaths.GAMEDIR.get()
            .resolve("config")
            .resolve("realtrainmodunofficial")
            .resolve("nested_pack_cache");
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
            JsonObject obj = el.getAsJsonObject();
            JsonObject source = obj.deepCopy();
            if (!source.has("model") && source.has("railModel2")) source.add("model", source.get("railModel2"));
            // 数だけの古い書き方
            if (source.has("defaultBallast") && !source.get("defaultBallast").isJsonArray()) source.remove("defaultBallast");
            jp.ngt.rtm.modelpack.cfg.RailConfig config = GSON.fromJson(source, jp.ngt.rtm.modelpack.cfg.RailConfig.class);
            if (config.railName == null) config.railName = "rail";
            config.init();
            if (config.model.modelFile == null || config.model.modelFile.isBlank()) return;
            JsonObject model = getObject(obj, "model");
            if (model == null) model = new JsonObject();
            int ballast = config.ballastWidth;
            // 敷くブロック
            JsonElement ballastEl = obj.has("defaultBallast") ? obj.get("defaultBallast")
                : (model.has("defaultBallast") ? model.get("defaultBallast") : null);
            java.util.List<RailDefinition.Ballast> ballastSets = allBallastSets(ballastEl);
            if (ballastEl != null) {
                String firstBlock = firstBallastBlockName(ballastEl);
                if (firstBlock != null && !firstBlock.isBlank()) {
                    if (ballast <= 0) ballast = 3;
                } else if (ballastEl.isJsonPrimitive() && ballastEl.getAsJsonPrimitive().isNumber()) {
                    // 数値だけの旧形式
                    ballast = readIntSafe(ballastEl, ballast);
                }
            }
            config.ballastWidth = ballast <= 0 ? 3 : ballast | 1;
            RailDefinition definition = new RailDefinition(packName, config, ballastSets);
            OrderedPackTasks.publish(definition, LOADED::add);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to parse rail json in {}: {}", packName, e.getMessage());
        }
    }

    private static int readIntSafe(JsonElement el, int def) {
        try {
            if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
                return el.getAsInt();
            }
        } catch (Exception ignored) {
        }
        return def;
    }

    private static java.util.List<RailDefinition.Ballast> allBallastSets(JsonElement el) {
        java.util.List<RailDefinition.Ballast> out = new java.util.ArrayList<>();
        if (el == null) {
            return out;
        }
        try {
            if (el.isJsonArray()) {
                for (JsonElement e : el.getAsJsonArray()) {
                    addBallastSet(out, e);
                }
            } else {
                addBallastSet(out, el);
            }
        } catch (Exception ignored) {
            // 壊れた記述は飛ばす
        }
        return out;
    }

    private static void addBallastSet(java.util.List<RailDefinition.Ballast> out, JsonElement e) {
        if (e == null) {
            return;
        }
        String block = null;
        int meta = 0;
        float height = 0.0625F;
        if (e.isJsonObject()) {
            block = getString(e.getAsJsonObject(), "blockName");
            meta = readIntSafe(e.getAsJsonObject().get("blockMetadata"), 0);
            JsonElement h = e.getAsJsonObject().get("height");
            if (h != null && h.isJsonPrimitive() && h.getAsJsonPrimitive().isNumber()) {
                height = h.getAsFloat();
            }
        } else if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
            block = e.getAsString();
        }
        if (block == null || block.isBlank()) {
            return;
        }
        out.add(new RailDefinition.Ballast(normalizeBlockId(block), meta,
            height <= 0.0F ? 0.0625F : height));
    }

    private static String firstBallastBlockName(JsonElement el) {
        try {
            if (el.isJsonArray()) {
                for (JsonElement e : el.getAsJsonArray()) {
                    if (e.isJsonObject()) {
                        String b = getString(e.getAsJsonObject(), "blockName");
                        if (b != null && !b.isBlank()) return b;
                    } else if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
                        return e.getAsString();
                    }
                }
            } else if (el.isJsonObject()) {
                return getString(el.getAsJsonObject(), "blockName");
            } else if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
                return el.getAsString();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /** 名前空間が無ければ minecraft */
    private static String normalizeBlockId(String name) {
        String n = name.trim().toLowerCase(java.util.Locale.ROOT);
        if (n.isEmpty() || n.equals("air") || n.equals("minecraft:air")) return "";
        return n.contains(":") ? n : "minecraft:" + n;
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

    private static JsonObject getObject(JsonObject o, String k) {
        return o.has(k) && o.get(k).isJsonObject() ? o.getAsJsonObject(k) : null;
    }

    private static String getString(JsonObject o, String k) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static Vec3 parseVec3(JsonObject obj, String key, double scale) {
        if (obj == null || !obj.has(key) || !obj.get(key).isJsonArray()) return Vec3.ZERO;
        JsonArray arr = obj.getAsJsonArray(key);
        if (arr.size() < 3) return Vec3.ZERO;
        try {
            return new Vec3(arr.get(0).getAsDouble() * scale, arr.get(1).getAsDouble() * scale, arr.get(2).getAsDouble() * scale);
        } catch (Exception e) {
            return Vec3.ZERO;
        }
    }

    private static float parseFloat(JsonObject obj, String key, float def) {
        if (obj == null || !obj.has(key)) return def;
        try {
            return obj.get(key).getAsFloat();
        } catch (Exception e) {
            return def;
        }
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
        Path modsDir = gameDir.resolve("mods").resolve(packName);
        if (Files.exists(modsDir)) return modsDir;
        Path modelPacksDir = gameDir.resolve("mods").resolve("modelpacks").resolve(packName);
        if (Files.exists(modelPacksDir)) return modelPacksDir;
        Path defaultAssetsPack = com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get().resolve(packName);
        if (Files.exists(defaultAssetsPack)) return defaultAssetsPack;
        Path contentDir = gameDir.resolve("content").resolve(packName);
        if (Files.exists(contentDir)) return contentDir;
        Path nestedCacheDir = gameDir.resolve("config").resolve("realtrainmodunofficial").resolve("nested_pack_cache");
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

    private record NestedArchive(String name, byte[] bytes) {
    }
}
