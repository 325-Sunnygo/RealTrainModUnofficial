package com.portofino.realtrainmodunofficial.installedobject;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

public final class InstalledObjectPackLoader {
    private static final Pattern LIGHT_STATE_PATTERN = Pattern.compile("S\\((.+?)\\)");
    private static final Pattern LIGHT_PARTS_PATTERN = Pattern.compile("P\\((.+?)\\)");
    private static final Pattern LIGHT_INTERVAL_PATTERN = Pattern.compile("I\\((.+?)\\)");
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
            // RTM-Official-Assets ( Input01/Output01 original …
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
            Path modRoot = modFile.getFilePath();
            if (modRoot == null) return;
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
            // ★ (Flag_*.json) models/json textures/f…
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

            // ★ (SignBoard_*.json) models/json text…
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

            // (RRS) JSON textures/rrs/*.png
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
        // mods/ jar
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

    /** Shift-JIS zip (Windows ) UTF-… */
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

    // ---- (original RRS) ---- original JSON …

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
        // texture "textures/..." from path (MqoModelL…
        String texture = normalized.substring(index);
        String name = leaf(texture).replace(".png", "");
        String id = InstalledObjectCategory.RAILROAD_SIGN.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
        OrderedPackTasks.publish(new InstalledObjectDefinition(
            id, name, packName, InstalledObjectCategory.RAILROAD_SIGN,
            // model BER directly (original RenderRailroadSign …
            "", "", texture, Map.of(),
            Vec3.ZERO, 1.0F, false,
            1.0F, 1.0F, 0.125F, texture, "",
            List.of(), List.of(), Vec3.ZERO, 1, 0), LOADED::add);
    }

    /** from : originaldefault (Input01/Output0… */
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
        String id = category.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
        Map<String, String> textures = new HashMap<>();
        textures.put("default", texture);
        InstalledObjectDefinition def = new InstalledObjectDefinition(
                id, name, packName, category,
                "Connector.mqo", "", buttonTexture, textures,
                Vec3.ZERO, 1.0F, false,
                1.0F, 1.0F, 0.125F, "", "",
                List.of(), List.of(), Vec3.ZERO, 1, 1);
        def.setWireAttachPos(new Vec3(0.0D, -0.25D, 0.0D));
        return def;
    }

    /** FlagConfig value FlagConfig.init same (resol */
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
            java.util.Map<String, String> textures = new HashMap<>();
            textures.put("default", texture);
            InstalledObjectDefinition def = new InstalledObjectDefinition(
                    id, name, packName, InstalledObjectCategory.FLAG,
                    "", "", texture, textures,
                    Vec3.ZERO, 1.0F, false,
                    width, height, 0.0F, "", "",
                    List.of(), List.of(), Vec3.ZERO, 1, 1);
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
            // Legacy behavior.
            || file.startsWith("modelornament_")
            || file.startsWith("signboard_")
            // ( / )
            || file.startsWith("modelcontainer_")
            || file.startsWith("modelfirearm_")
            // Legacy behavior.
            || file.startsWith("modelflag_")
            || file.startsWith("modelmechanism_")
            || file.startsWith("modelnpc_")
            // Legacy behavior.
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
            // Legacy behavior.
            if (lower.startsWith("flag_") && obj.has("texture") && !obj.has("model")) {
                parseFlag(obj, packName, file);
                return;
            }
            // ( / ) dedicated pass
            if (com.portofino.realtrainmodunofficial.cargo.CargoPackLoader.tryParse(obj, lower, packName)) {
                return;
            }
            if (com.portofino.realtrainmodunofficial.npc.NpcRegistry.tryParse(obj, lower, packName)) {
                return;
            }

            InstalledObjectCategory category = categoryFor(obj, lower);
            if (category == null) {
                // support ( / / / ) register
                return;
            }
            JsonObject model = getObject(obj, "model");
            JsonObject modelPartsBody = getObject(obj, "modelPartsBody");
            String modelFile = firstNonBlank(model == null ? null : getString(model, "modelFile"), getString(obj, "signalModel"));
            if (modelFile == null || modelFile.isBlank()) {
                return;
            }
            String name = firstNonBlank(getString(obj, "name"), getString(obj, "signalName"), file.replace(".json", ""));
            String id = category.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
            String scriptPath = firstNonBlank(model == null ? null : getString(model, "rendererPath"), getString(obj, "rendererPath"));
            String runningSound = firstNonBlank(
                model == null ? null : getString(model, "sound_Running"),
                model == null ? null : getString(model, "soundRunning"),
                getString(obj, "sound_Running"),
                getString(obj, "soundRunning")
            );
            Vec3 offset = parseVec3(model, "offset", 1.0 / 16.0);
            float scale = parseFloat(model, "scale", 1.0F);
            // Legacy behavior.
            boolean smoothing = getBoolean(obj, "smoothing", false);
            Map<String, String> textures = new HashMap<>(parseTextures(model));
            if (category == InstalledObjectCategory.SIGNAL && model == null) {
                // 本家 SignalConfig.init: {"default", signalTexture, "Light", lightTexture}
                String signalTexture = getString(obj, "signalTexture");
                if (signalTexture != null && !signalTexture.isBlank()) {
                    String lightTexture = getString(obj, "lightTexture");
                    textures.put("default", com.portofino.realtrainmodunofficial.modelpack.LegacyTextureDescriptor.encode(
                        lightTexture == null || lightTexture.isBlank()
                            ? new String[]{"default", signalTexture, "Light"}
                            : new String[]{"default", signalTexture, "Light", lightTexture}));
                }
            }
            InstalledObjectDefinition def = new InstalledObjectDefinition(
                id,
                name,
                packName,
                category,
                modelFile,
                scriptPath,
                firstNonBlank(getString(obj, "buttonTexture"), model == null ? null : getString(model, "buttonTexture")),
                textures,
                offset,
                scale,
                smoothing,
                1.0F,
                1.0F,
                0.125F,
                "",
                runningSound,
                category == InstalledObjectCategory.SIGNAL ? parseSignalLights(obj) : List.of(),
                parseRenderObjects(modelPartsBody),
                parseVec3(modelPartsBody, "pos", 1.0),
                1,
                1
            );
            def.setActivateSound(getString(obj, "sound_OnActivate"));
            if (obj.has("brightness") && obj.get("brightness").isJsonArray() && obj.getAsJsonArray("brightness").size() >= 2) {
                def.setBrightness(obj.getAsJsonArray("brightness").get(0).getAsInt(), obj.getAsJsonArray("brightness").get(1).getAsInt());
            }
            if (category == InstalledObjectCategory.SIGNAL) {
                // Legacy behavior.
                JsonObject modelPartsFixture = getObject(obj, "modelPartsFixture");
                def.setSignalParts(
                    parseRenderObjects(modelPartsFixture),
                    parseVec3(modelPartsFixture, "pos", 1.0),
                    getBoolean(obj, "rotateBody", false));
            }
            if (category == InstalledObjectCategory.WIRE) {
                // sectionLength(model1 length) deflectionCoeffic…
                float sectionLength = parseFloat(obj, "sectionLength", 0.5F);
                float deflection = parseFloat(obj, "deflectionCoefficient", 0.0F);
                float lengthCoef = parseFloat(obj, "lengthCoefficient", 0.0F);
                def.setWireParams(sectionLength, deflection, lengthCoef);
                def.setWireYOffset(parseFloat(obj, "yOffset", 0.0F));
            }
            // Legacy behavior.
            def.setCustomIconTexture(firstNonBlank(getString(obj, "customIconTexture"),
                model == null ? null : getString(model, "customIconTexture")));
            def.setWireAttachPos(parseVec3(obj, "wirePos", 1.0));
            // Legacy behavior.
            def.setTags(getString(obj, "tags"));
            def.setSubType(firstNonBlank(getString(obj, "connectorType"), getString(obj, "ConnectorType")));
            // Legacy behavior.
            boolean rotByMeta = getBoolean(obj, "rotateByMetadata", false)
                || (model != null && getBoolean(model, "rotateByMetadata", false));
            def.setRotateByMetadata(rotByMeta);
            // Legacy behavior.
            def.setFollowRailAngle(getBoolean(obj, "followRailAngle", false)
                || (model != null && getBoolean(model, "followRailAngle", false)));
            // Legacy behavior.
            def.setServerScriptPath(getString(obj, "serverScriptPath"));
            // Legacy behavior.
            if (obj.has("defaultValues") && obj.get("defaultValues").isJsonArray()) {
                for (JsonElement dve : obj.getAsJsonArray("defaultValues")) {
                    if (!dve.isJsonObject()) {
                        continue;
                    }
                    JsonObject dv = dve.getAsJsonObject();
                    String dvKey = getString(dv, "key");
                    if (dvKey.isBlank()) {
                        continue;
                    }
                    def.getDefaultValues().add(new InstalledObjectDefinition.DefaultValue(
                        getString(dv, "type"), getString(dv, "elementType"), dvKey,
                        dv.has("value") ? getString(dv, "value") : null, strings(dv, "values"),
                        dv.has("minItems") ? dv.get("minItems").getAsInt() : 0,
                        dv.has("maxItems") ? dv.get("maxItems").getAsInt() : jp.ngt.rtm.modelpack.state.DataTypeHandlers.DEFAULT_MAX_LIST_ITEMS,
                        strings(dv, "suggestions"),
                        strings(dv, "minmax").stream().mapToDouble(Double::parseDouble).toArray(),
                        strings(dv, "pattern")));
                }
            }
            // Legacy behavior.
            if (obj.has("customForm") && obj.get("customForm").isJsonObject()) {
                JsonObject form = obj.getAsJsonObject("customForm");
                int columns = Math.clamp(getInt(form, "columns", 1), 1, 8);
                java.util.List<InstalledObjectDefinition.FormField> fields = new java.util.ArrayList<>();
                if (form.has("fields") && form.get("fields").isJsonArray()) {
                    for (JsonElement fieldElement : form.getAsJsonArray("fields")) {
                        if (!fieldElement.isJsonObject()) {
                            continue;
                        }
                        JsonObject field = fieldElement.getAsJsonObject();
                        String key = getString(field, "key");
                        String text = getString(field, "text");
                        if (key.isBlank() && text.isEmpty()) {
                            continue;
                        }
                        int row = Math.clamp(getInt(field, "row", 0), 0, 63);
                        int column = Math.clamp(getInt(field, "column", 0), 0, columns - 1);
                        fields.add(new InstalledObjectDefinition.FormField(key, getString(field, "label"), text, row, column,
                            Math.clamp(getInt(field, "columnSpan", 1), 1, columns - column),
                            Math.clamp(getInt(field, "rowSpan", 1), 1, 64 - row)));
                    }
                }
                def.setCustomForm(new InstalledObjectDefinition.CustomForm(getString(form, "title"), columns, fields));
            }
            // Legacy behavior.
            def.setDoCulling(getBoolean(obj, "doCulling", false));
            // Legacy behavior.
            def.setConveyorSpeed(getFloat(obj, "conveyorSpeed", 0.0F));
            OrderedPackTasks.publish(def, LOADED::add);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Failed to parse installed object json {} in {}: {}", path, packName, e.getMessage());
        }
    }

    private static java.util.List<String> strings(JsonObject obj, String key) {
        java.util.List<String> list = new java.util.ArrayList<>();
        if (obj.has(key) && obj.get(key).isJsonArray()) {
            obj.getAsJsonArray(key).forEach(element -> list.add(element.getAsString()));
        }
        return list;
    }

    private static int getInt(JsonObject obj, String key, int fallback) {
        return (int) getDouble(obj, key, fallback);
    }

    private static void parseSignboard(JsonObject obj, String packName, String file) {
        String texture = normalizeSignboardTexture(getString(obj, "texture"));
        if (texture == null || texture.isBlank()) {
            return;
        }
        String name = file.replace(".json", "");
        String id = InstalledObjectCategory.SIGNBOARD.name().toLowerCase(Locale.ROOT) + ":" + packName + ":" + name;
        int frame = (int) getDouble(obj, "frame", 1.0);
        // Legacy behavior.
        int backTexture = (int) getDouble(obj, "backTexture", 0.0);
        InstalledObjectDefinition def = new InstalledObjectDefinition(
            id,
            name,
            packName,
            InstalledObjectCategory.SIGNBOARD,
            "",
            "",
            texture,
            Map.of(),
            Vec3.ZERO,
            1.0F,
            false,
            (float) getDouble(obj, "width", 1.0),
            (float) getDouble(obj, "height", 1.0),
            (float) getDouble(obj, "depth", 0.125),
            texture,
            "",
            List.of(),
            Vec3.ZERO,
            frame,
            backTexture
        );
        // Legacy behavior.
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

    /** 本家 ItemInstalledObject.IstlObjType: JSON の接頭辞と machineType / ornamentType / connectorType だけで決まる。 */
    static InstalledObjectCategory categoryFor(JsonObject obj, String lowerFile) {
        int separator = lowerFile.indexOf('_');
        return switch (separator < 0 ? "" : lowerFile.substring(0, separator)) {
            case "modelsignal" -> InstalledObjectCategory.SIGNAL;
            case "modelwire" -> InstalledObjectCategory.WIRE;
            case "modelflag" -> InstalledObjectCategory.FLAG;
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

    private static JsonObject getObject(JsonObject object, String key) {
        if (object == null || key == null || key.isBlank()) {
            return null;
        }
        return object.has(key) && object.get(key).isJsonObject() ? object.getAsJsonObject(key) : null;
    }

    private static String getString(JsonObject object, String key) {
        if (object == null || key == null || key.isBlank()) {
            return null;
        }
        return object.has(key) && object.get(key).isJsonPrimitive() ? object.get(key).getAsString() : null;
    }

    private static float getFloat(JsonObject object, String key, float fallback) {
        try {
            return object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsFloat() : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private static boolean getBoolean(JsonObject object, String key, boolean fallback) {
        if (object == null || key == null || key.isBlank()) {
            return fallback;
        }
        if (!object.has(key)) {
            return fallback;
        }
        try {
            return object.get(key).getAsBoolean();
        } catch (Exception e) {
            return fallback;
        }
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

    private static float parseFloat(JsonObject object, String key, float fallback) {
        return (float) getDouble(object, key, fallback);
    }

    private static Vec3 parseVec3(JsonObject object, String key, double scale) {
        if (object == null || !object.has(key) || !object.get(key).isJsonArray()) {
            return Vec3.ZERO;
        }
        JsonArray array = object.getAsJsonArray(key);
        if (array.size() < 3) {
            return Vec3.ZERO;
        }
        try {
            return new Vec3(array.get(0).getAsDouble() * scale, array.get(1).getAsDouble() * scale, array.get(2).getAsDouble() * scale);
        } catch (Exception e) {
            return Vec3.ZERO;
        }
    }

    private static Map<String, String> parseTextures(JsonObject modelObj) {
        if (modelObj == null || !modelObj.has("textures") || !modelObj.get("textures").isJsonArray()) {
            return Map.of();
        }
        Map<String, String> textures = new HashMap<>();
        JsonArray array = modelObj.getAsJsonArray("textures");
        for (JsonElement element : array) {
            if (!element.isJsonArray()) {
                continue;
            }
            JsonArray pair = element.getAsJsonArray();
            if (pair.size() < 2) {
                continue;
            }
            String material = pair.get(0).getAsString();
            String texture = pair.get(1).getAsString();
            if (!material.isBlank() && !texture.isBlank()) {
                textures.put(material, encodeTextureDescriptor(pair));
            }
        }
        return textures;
    }

    private static List<String> parseRenderObjects(JsonObject... objects) {
        List<String> result = new ArrayList<>();
        for (JsonObject object : objects) {
            if (object == null || !object.has("objects") || !object.get("objects").isJsonArray()) {
                continue;
            }
            JsonArray array = object.getAsJsonArray("objects");
            for (JsonElement element : array) {
                if (!element.isJsonPrimitive()) {
                    continue;
                }
                String value = element.getAsString();
                if (value != null && !value.isBlank() && result.stream().noneMatch(value::equalsIgnoreCase)) {
                    result.add(value.trim());
                }
            }
        }
        return List.copyOf(result);
    }

    private static String encodeTextureDescriptor(JsonArray pair) {
        return com.portofino.realtrainmodunofficial.modelpack.LegacyTextureDescriptor.encode(pair);
    }

    /** 本家 ModelSetSignal.parseLightParts: "S(レベル) I(点滅間隔) P(部品 部品 ...)" をレベル順に並べる。 */
    static List<InstalledObjectDefinition.LightParts> parseSignalLights(JsonObject obj) {
        if (!obj.has("lights") || !obj.get("lights").isJsonArray()) {
            return List.of();
        }
        List<InstalledObjectDefinition.LightParts> lights = new ArrayList<>();
        for (JsonElement element : obj.getAsJsonArray("lights")) {
            String line = element.getAsString();
            lights.add(new InstalledObjectDefinition.LightParts(
                Integer.parseInt(firstGroup(LIGHT_STATE_PATTERN, line)),
                Integer.parseInt(firstGroup(LIGHT_INTERVAL_PATTERN, line)),
                List.of(firstGroup(LIGHT_PARTS_PATTERN, line).split(" "))));
        }
        lights.sort(java.util.Comparator.comparingInt(InstalledObjectDefinition.LightParts::signalLevel));
        return List.copyOf(lights);
    }

    private static String firstGroup(Pattern pattern, String line) {
        Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }

    public static Path resolvePackPath(String packName) {
        return RailPackLoader.resolvePackPath(packName);
    }

    private record EntryData(String path, byte[] bytes) {
    }

    private record NestedArchive(String name, byte[] bytes) {
    }
}
