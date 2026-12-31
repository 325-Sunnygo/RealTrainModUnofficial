package com.portofino.realtrainmodunofficial.installedobject;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import com.portofino.realtrainmodunofficial.BundledPackStore;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** 設置物の JSON を読む */
public final class InstalledObjectPackLoader {
    private static final com.google.gson.Gson GSON = new com.google.gson.Gson();
    private static final List<InstalledObjectDefinition> LOADED = new ArrayList<>();
    private static boolean loaded;

    private InstalledObjectPackLoader() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        LOADED.clear();
        com.portofino.realtrainmodunofficial.cargo.CargoPackLoader.begin();
        com.portofino.realtrainmodunofficial.npc.NpcRegistry.begin();
        try(var tasks=OrderedPackTasks.begin()) {
            loadFromModJar();
            var active=com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.activeDirectory();
            if(active!=null && Files.isDirectory(active))loadArchiveDirectory(active);
            loadDirectoryPacks(FMLPaths.GAMEDIR.get());
            loadArchiveDirectory(FMLPaths.GAMEDIR.get());
            Path modsDir = FMLPaths.GAMEDIR.get().resolve("mods");
            if (Files.isDirectory(modsDir)) {
                loadDirectoryPacks(modsDir);
                loadArchiveDirectory(modsDir);
            }
            Path modelPacksDir = modsDir.resolve("modelpacks");
            if (Files.isDirectory(modelPacksDir)) {
                loadDirectoryPacks(modelPacksDir);
                loadArchiveDirectory(modelPacksDir);
            }
            Path contentDir = FMLPaths.GAMEDIR.get().resolve("content");
            if (Files.isDirectory(contentDir)) {
                loadDirectoryPacks(contentDir);
                loadArchiveDirectory(contentDir);
            }
            Path defaultAssetsDir = com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get();
            if (Files.isDirectory(defaultAssetsDir)) {
                loadDirectoryPacks(defaultAssetsDir);
                loadArchiveDirectory(defaultAssetsDir);
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not scan installed object packs", e);
        }
        ensureDefaultConnectors();
        InstalledObjectRegistry.setDefinitions(LOADED);
        com.portofino.realtrainmodunofficial.cargo.CargoPackLoader.end();
        com.portofino.realtrainmodunofficial.npc.NpcRegistry.end();
    }

    private static void loadFromModJar() {
        loadFromModJarDirect();
        try {
            for (Path path : BundledPackStore.listBundledPacks("rail")) {
                try (InputStream input = Files.newInputStream(path)) {
                    loadPack(input, path.getFileName().toString());
                }
            }
            for (Path path : BundledPackStore.listBundledPacks("installed_object")) {
                try (InputStream input = Files.newInputStream(path)) {
                    loadPack(input, path.getFileName().toString());
                }
            }
            for (Path path : BundledPackStore.listBundledPacks("official")) {
                try (InputStream input = Files.newInputStream(path)) {
                    loadPack(input, path.getFileName().toString());
                }
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not scan bundled installed object packs", e);
        }
    }

    private static void loadFromModJarDirect() {
        try {
            var modFileEntry = ModList.get().getModFileById(RealTrainModUnofficial.MODID);
            if (modFileEntry == null) return;
            var modFile = modFileEntry.getFile();
            Path jsonDir = modFile.findResource("assets", "minecraft", "models", "json");
            if (jsonDir == null || !Files.isDirectory(jsonDir)) return;
            String packName = RealTrainModUnofficial.MODID;
            try (var stream = Files.list(jsonDir)) {
                stream.filter(Files::isRegularFile)
                    .filter(p -> isSupportedJson(normalize(p.getFileName().toString())))
                    .forEach(path -> {
                        try {
                            OrderedPackTasks.read(path,bytes->parse(normalize(path.getFileName().toString()),bytes,packName));
                        } catch (Exception e) {
                            RealTrainModUnofficial.LOGGER.warn("Failed to load built-in installed object definition {}", path.getFileName(), e);
                        }
                    });
            }
            Path flagDir = modFile.findResource("assets", "minecraft", "textures", "flag");
            if (flagDir != null && Files.isDirectory(flagDir)) {
                try (var stream = Files.list(flagDir)) {
                    stream.filter(Files::isRegularFile)
                        .filter(p -> isSupportedJson(normalize(p.getFileName().toString())))
                        .forEach(path -> {
                            try {
                                OrderedPackTasks.read(path,bytes->parse(normalize(path.getFileName().toString()),bytes,packName));
                            } catch (Exception e) {
                                RealTrainModUnofficial.LOGGER.warn(
                                    "Failed to load built-in flag definition {}", path.getFileName(), e);
                            }
                        });
                }
            }

            Path signboardDir = modFile.findResource("assets", "minecraft", "textures", "signboard");
            if (signboardDir != null && Files.isDirectory(signboardDir)) {
                try (var stream = Files.list(signboardDir)) {
                    stream.filter(Files::isRegularFile)
                        .filter(p -> isSupportedJson(normalize(p.getFileName().toString())))
                        .forEach(path -> {
                            try {
                                OrderedPackTasks.read(path,bytes->parse(normalize(path.getFileName().toString()),bytes,packName));
                            } catch (Exception e) {
                                RealTrainModUnofficial.LOGGER.warn(
                                    "Failed to load built-in signboard definition {}", path.getFileName(), e);
                            }
                        });
                }
            }

            Path rrsDir = modFile.findResource("assets", "minecraft", "textures", "rrs");
            if (rrsDir != null && Files.isDirectory(rrsDir)) {
                try (var stream = Files.list(rrsDir)) {
                    stream.filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                        .forEach(path -> registerRailroadSign("textures/rrs/" + path.getFileName(), packName));
                }
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not load built-in installed object definitions from mod JAR", e);
        }
    }

    public static synchronized void reload() {
        loaded = false;
        load();
    }

    private static void loadDirectoryPacks(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            stream.filter(Files::isDirectory)
                .filter(InstalledObjectPackLoader::looksLikeInstalledObjectPackDirectory)
                .forEach(path -> {
                    try {
                        loadPackDirectory(path, path.getFileName().toString());
                    } catch (Exception e) {
                        RealTrainModUnofficial.LOGGER.warn("Failed to load installed object directory pack {}", path.getFileName(), e);
                    }
                });
        }
    }

    private static void loadArchiveDirectory(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            stream.filter(InstalledObjectPackLoader::isSupportedArchive)
                .forEach(path -> {
                    try {
                        loadPackFile(path, path.getFileName().toString());
                    } catch (Exception e) {
                        RealTrainModUnofficial.LOGGER.warn("Failed to load installed object pack {}", path.getFileName(), e);
                    }
                });
        }
    }

    private static boolean isSupportedArchive(Path path) {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".zip") && !fileName.endsWith(".jar")) {
            return false;
        }
        return !BundledPackStore.isOwnModJar(path);
    }

    private static boolean looksLikeInstalledObjectPackDirectory(Path dir) {
        if (!Files.isDirectory(dir)) {
            return false;
        }
        if (Files.exists(dir.resolve("assets")) || Files.exists(dir.resolve("models")) || Files.exists(dir.resolve("scripts"))) {
            return true;
        }
        try (var stream = Files.walk(dir, 4)) {
            return stream
                .filter(Files::isRegularFile)
                .map(path -> path.getFileName().toString().toLowerCase(Locale.ROOT))
                .anyMatch(name -> name.endsWith(".json") && (
                    name.startsWith("modelmachine_")
                        || name.startsWith("modelsignal_")
                        || name.startsWith("modelconnector_")
                        || name.startsWith("modelwire_")
                        || name.startsWith("modelcrossing_")
                        || name.startsWith("modelornament_")
                        || name.startsWith("signboard_")
                ));
        } catch (IOException e) {
            return false;
        }
    }

    private static void loadPack(InputStream zipInput, String packName) throws IOException {
        loadPack(zipInput, packName, 0, java.nio.charset.StandardCharsets.UTF_8);
    }

    private static void loadPackFile(Path path, String packName) throws Exception {
        com.portofino.realtrainmodunofficial.util.PackZip.readWithFallback(
            () -> Files.newInputStream(path), packName,
            (in, charset) -> loadPack(in, packName, 0, charset));
    }

    private static void loadPack(InputStream zipInput, String packName, int depth,
                                 java.nio.charset.Charset charset) throws IOException {
        List<EntryData> entries = new ArrayList<>();
        List<NestedArchive> nestedArchives = new ArrayList<>();
        List<String> rrsTextures = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(zipInput, charset)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    String normalized = normalize(entry.getName());
                    if (isSupportedJson(normalized)) {
                        entries.add(new EntryData(normalized, zip.readAllBytes()));
                    } else if (isRrsTexture(normalized)) {
                        rrsTextures.add(normalized);
                    } else if (depth < 2 && isArchiveName(normalized)) {
                        nestedArchives.add(new NestedArchive(normalized, zip.readAllBytes()));
                    }
                }
                zip.closeEntry();
            }
        }
        for (EntryData entry : entries) {
            parse(entry.path(), entry.bytes(), packName);
        }
        for (String rrs : rrsTextures) {
            registerRailroadSign(rrs, packName);
        }
        for (NestedArchive nested : nestedArchives) {
            Path materialized = RailPackLoader.materializeNestedPack(nested.name(), nested.bytes());
            try (InputStream input = Files.newInputStream(materialized)) {
                loadPack(input, nested.name(), depth + 1, charset);
            }
        }
    }

    private static void loadPackDirectory(Path packDir, String packName) throws IOException {
        try (var stream = Files.walk(packDir)) {
            stream.filter(Files::isRegularFile)
                .forEach(path -> {
                    String relative = normalize(packDir.relativize(path).toString());
                    try {
                        if (isSupportedJson(relative)) {
                            OrderedPackTasks.read(path,bytes->parse(relative,bytes,packName));
                        } else if (isRrsTexture(relative)) {
                            registerRailroadSign(relative, packName);
                        }
                    } catch (Exception e) {
                        RealTrainModUnofficial.LOGGER.warn("Failed to parse installed object json {} in {}", path, packName, e);
                    }
                });
        }
    }

    private static boolean isRrsTexture(String path) {
        String lower = normalize(path).toLowerCase(Locale.ROOT);
        return lower.endsWith(".png") && lower.contains("textures/rrs/");
    }

    private static void registerRailroadSign(String path, String packName) {
        String normalized = normalize(path);
        int index = normalized.toLowerCase(Locale.ROOT).indexOf("textures/rrs/");
        if (index < 0) {
            return;
        }
        String texture = normalized.substring(index);
        String name = leaf(texture).replace(".png", "");
        String id = InstalledObjectCategory.RAILROAD_SIGN.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
        OrderedPackTasks.publish(new InstalledObjectDefinition(id, name, packName, InstalledObjectCategory.RAILROAD_SIGN,
            texture, 1.0F, 1.0F, 0.125F, 1, 0), LOADED::add);
    }

    private static void ensureDefaultConnectors() {
        boolean hasInput = LOADED.stream().anyMatch(d -> d.getCategory() == InstalledObjectCategory.CONNECTOR_INPUT);
        boolean hasOutput = LOADED.stream().anyMatch(d -> d.getCategory() == InstalledObjectCategory.CONNECTOR_OUTPUT);
        if (!hasInput) {
            OrderedPackTasks.publish(builtinConnector(InstalledObjectCategory.CONNECTOR_INPUT, "Input01", "textures/connector/input.png",
                    "textures/connector/button_Input01.png"), LOADED::add);
        }
        if (!hasOutput) {
            OrderedPackTasks.publish(builtinConnector(InstalledObjectCategory.CONNECTOR_OUTPUT, "Output01", "textures/connector/output.png",
                    "textures/connector/button_Output01.png"), LOADED::add);
        }
    }

    private static InstalledObjectDefinition builtinConnector(InstalledObjectCategory category, String name,
                                                              String texture, String buttonTexture) {
        String packName = "RTM-Official-Assets.zip";
        JsonObject json = JsonParser.parseString("{model:{modelFile:'Connector.mqo'},wirePos:[0,-0.25,0]}").getAsJsonObject();
        json.addProperty("name", name);
        json.addProperty("connectorType", category == InstalledObjectCategory.CONNECTOR_INPUT ? "Input" : "Output");
        json.addProperty("buttonTexture", buttonTexture);
        JsonArray row = new JsonArray();
        row.add("default");
        row.add(texture);
        JsonArray rows = new JsonArray();
        rows.add(row);
        json.getAsJsonObject("model").add("textures", rows);
        var config = GSON.fromJson(json, jp.ngt.rtm.modelpack.cfg.ConnectorConfig.class);
        config.init();
        return new InstalledObjectDefinition(category.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name, packName, category, config);
    }

    private static void parseFlag(JsonObject obj, String packName, String file) {
        try {
            String texture = obj.get("texture").getAsString();
            float width = obj.has("width") ? obj.get("width").getAsFloat() : 1.0F;
            float height = obj.has("height") ? obj.get("height").getAsFloat() : 1.0F;
            int resolutionU = obj.has("resolutionU") ? obj.get("resolutionU").getAsInt() : 0;
            int resolutionV = obj.has("resolutionV") ? obj.get("resolutionV").getAsInt() : 0;
            float poleLength = obj.has("poleLength") ? obj.get("poleLength").getAsFloat() : 0.0F;
            if (resolutionU <= 0) {
                resolutionU = 24;
            }
            if (resolutionV <= 0) {
                resolutionV = 16;
            }
            if (poleLength <= 0.0F) {
                poleLength = 1.0F;
            }
            String name = file.endsWith(".json") ? file.substring(0, file.length() - 5) : file;
            String id = "flag:" + packName + ":" + name;
            InstalledObjectDefinition def = new InstalledObjectDefinition(id, name, packName, InstalledObjectCategory.FLAG,
                    texture, width, height, 0.0F, 1, 1);
            def.setFlagParams(new InstalledObjectDefinition.FlagParams(
                    texture, width, height, resolutionU, resolutionV, poleLength));
            OrderedPackTasks.publish(def, LOADED::add);
        } catch (Exception e) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] 旗記述子を読めません: {} ({})", file, e.toString());
        }
    }

    private static boolean isSupportedJson(String path) {
        String file = leaf(path).toLowerCase(Locale.ROOT);
        return file.endsWith(".json") && (
            file.startsWith("modelmachine_")
            || file.startsWith("modelsignal_")
            || file.startsWith("modelconnector_")
            || file.startsWith("modelwire_")
            || file.startsWith("modelornament_")
            || file.startsWith("signboard_")
            || file.startsWith("modelcontainer_")
            || file.startsWith("modelfirearm_")
            || file.startsWith("modelflag_")
            || file.startsWith("modelmechanism_")
            || file.startsWith("modelnpc_")
            || file.startsWith("flag_")
        );
    }

    private static boolean isArchiveName(String path) {
        String lower = normalize(path).toLowerCase(Locale.ROOT);
        return lower.endsWith(".zip") || lower.endsWith(".jar");
    }

    private static void parse(String path, byte[] bytes, String packName) {
        OrderedPackTasks.submit(()->parseNow(path,bytes,packName));
    }
    private static void parseNow(String path,byte[] bytes,String packName) {
        try {
            JsonElement element = JsonParser.parseString(PackTextDecoder.decodeJson(bytes));
            if (!element.isJsonObject()) {
                return;
            }
            JsonObject obj = element.getAsJsonObject();
            String file = leaf(path);
            String lower = file.toLowerCase(Locale.ROOT);
            if (lower.startsWith("signboard_")) {
                parseSignboard(obj, packName, file);
                return;
            }
            if (lower.startsWith("flag_") && obj.has("texture") && !obj.has("model")) {
                parseFlag(obj, packName, file);
                return;
            }
            if (com.portofino.realtrainmodunofficial.cargo.CargoPackLoader.tryParse(obj, lower, packName)) {
                return;
            }
            if (com.portofino.realtrainmodunofficial.npc.NpcRegistry.tryParse(obj, lower, packName)) {
                return;
            }

            InstalledObjectCategory category = categoryFor(obj, lower);
            if (category == null) {
                return;
            }
            ModelConfig config = GSON.fromJson(obj, configType(lower));
            config.init();
            String name = config.getName();
            var source = config.getModel();
            if (name == null || name.isBlank() || source == null || source.modelFile == null || source.modelFile.isBlank()) {
                RealTrainModUnofficial.LOGGER.warn("[RTMU] 名前かモデルがありません: {} ({})", path, packName);
                return;
            }
            InstalledObjectDefinition def = new InstalledObjectDefinition(
                category.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name, packName, category, config);
            OrderedPackTasks.publish(def, LOADED::add);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to parse installed object json {} in {}: {}", path, packName, e.getMessage());
        }
    }

    private static void parseSignboard(JsonObject obj, String packName, String file) {
        String texture = normalizeSignboardTexture(getString(obj, "texture"));
        if (texture == null || texture.isBlank()) {
            return;
        }
        String name = file.replace(".json", "");
        String id = InstalledObjectCategory.SIGNBOARD.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
        int frame = (int) getDouble(obj, "frame", 1.0);
        int backTexture = (int) getDouble(obj, "backTexture", 0.0);
        InstalledObjectDefinition def = new InstalledObjectDefinition(id, name, packName, InstalledObjectCategory.SIGNBOARD, texture,
            (float) getDouble(obj, "width", 1.0), (float) getDouble(obj, "height", 1.0), (float) getDouble(obj, "depth", 0.125),
            frame, backTexture);
        def.setSignboardParams(
            (int) getDouble(obj, "animationCycle", 1.0),
            (int) getDouble(obj, "color", 0.0),
            (int) getDouble(obj, "lightValue", 0.0)
        );
        OrderedPackTasks.publish(def, LOADED::add);
    }

    private static String normalizeSignboardTexture(String texture) {
        if (texture == null || texture.isBlank()) {
            return "";
        }
        String normalized = normalize(texture);
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) {
            return normalized.contains("/") ? normalized : "textures/signboard/" + normalized;
        }
        if (normalized.contains("/")) {
            return normalized + ".png";
        }
        return "textures/signboard/" + normalized + ".png";
    }

    /** 種別の決め方 (本家 IstlObjType) */
    static InstalledObjectCategory categoryFor(JsonObject obj, String lowerFile) {
        int separator = lowerFile.indexOf('_');
        return switch (separator < 0 ? "" : lowerFile.substring(0, separator)) {
            case "modelsignal" -> InstalledObjectCategory.SIGNAL;
            case "modelwire" -> InstalledObjectCategory.WIRE;
            case "modelmechanism" -> InstalledObjectCategory.MECHANISM;
            case "modelmachine" -> switch (typeOf(obj, "machineType")) {
                case "Gate" -> InstalledObjectCategory.CROSSING;
                case "Point" -> InstalledObjectCategory.POINT;
                case "Turnstile" -> InstalledObjectCategory.TICKET_GATE;
                case "Vendor" -> InstalledObjectCategory.TICKET_VENDOR;
                case "Light" -> InstalledObjectCategory.LIGHT;
                case "BumpingPost" -> InstalledObjectCategory.BUMPING_POST;
                case "Antenna_Send" -> InstalledObjectCategory.ATC;
                case "Antenna_Receive" -> InstalledObjectCategory.TRAIN_DETECTOR;
                case "Speaker" -> InstalledObjectCategory.SPEAKER;
                case "Transponder" -> InstalledObjectCategory.TRANSPONDER;
                default -> null;
            };
            case "modelornament" -> switch (typeOf(obj, "ornamentType")) {
                case "Lamp" -> InstalledObjectCategory.FLUORESCENT;
                case "Stair" -> InstalledObjectCategory.STAIR;
                case "Scaffold" -> InstalledObjectCategory.SCAFFOLD;
                case "Pole" -> InstalledObjectCategory.OVERHEAD_LINE_POLE;
                case "Pipe" -> InstalledObjectCategory.PIPE;
                case "Plant" -> InstalledObjectCategory.PLANT;
                default -> null;
            };
            case "modelconnector" -> switch (typeOf(obj, "connectorType")) {
                case "Input" -> InstalledObjectCategory.CONNECTOR_INPUT;
                case "Output" -> InstalledObjectCategory.CONNECTOR_OUTPUT;
                case "Relay" -> InstalledObjectCategory.INSULATOR;
                default -> null;
            };
            default -> null;
        };
    }

    /** 本家の設定クラス */
    private static Class<? extends ModelConfig> configType(String lowerFile) {
        return switch (lowerFile.substring(0, lowerFile.indexOf('_'))) {
            case "modelsignal" -> jp.ngt.rtm.modelpack.cfg.SignalConfig.class;
            case "modelwire" -> jp.ngt.rtm.modelpack.cfg.WireConfig.class;
            case "modelmechanism" -> jp.ngt.rtm.modelpack.cfg.MechanismConfig.class;
            case "modelornament" -> jp.ngt.rtm.modelpack.cfg.OrnamentConfig.class;
            case "modelconnector" -> jp.ngt.rtm.modelpack.cfg.ConnectorConfig.class;
            default -> jp.ngt.rtm.modelpack.cfg.MachineConfig.class;
        };
    }

    private static String typeOf(JsonObject obj, String key) {
        String type = getString(obj, key);
        return type == null ? "" : type;
    }

    private static String normalize(String value) {
        return value.replace('\\', '/');
    }

    private static String leaf(String value) {
        int idx = value.lastIndexOf('/');
        return idx >= 0 ? value.substring(idx + 1) : value;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static String getString(JsonObject object, String key) {
        if (object == null || key == null || key.isBlank()) {
            return null;
        }
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsString() : null;
    }

    private static double getDouble(JsonObject object, String key, double fallback) {
        if (object == null || key == null || key.isBlank()) {
            return fallback;
        }
        if (!object.has(key)) {
            return fallback;
        }
        try {
            return object.get(key).getAsDouble();
        } catch (Exception e) {
            return fallback;
        }
    }

    private record EntryData(String path, byte[] bytes) {
    }

    private record NestedArchive(String name, byte[] bytes) {
    }
}
