package com.portofino.realtrainmodunofficial.client.sound;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.zip.ZipFile;

public final class ExternalSoundPackBridge {
    private static final String PACK_ID = "realtrainmodunofficial:external_sound_bridge";
    private static final Component PACK_TITLE = Component.literal("RTM External Sounds");
    private static final Path GENERATED_PACK_ROOT = FMLPaths.GAMEDIR.get()
        .resolve("config")
        .resolve("realtrainmodunofficial")
        .resolve("generated_sound_pack");

    private ExternalSoundPackBridge() {
    }

    /** generate ( state rear etc. call) */
    public static void rebuild() {
        rebuildGeneratedPack();
    }

    public static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path packRoot = rebuildGeneratedPack();
        if (packRoot == null) {
            return;
        }
        Pack pack = Pack.readMetaAndCreate(
            new PackLocationInfo(PACK_ID, PACK_TITLE, PackSource.BUILT_IN, Optional.empty()),
            new PathPackResources.PathResourcesSupplier(packRoot),
            PackType.CLIENT_RESOURCES,
            new PackSelectionConfig(true, Pack.Position.TOP, false)
        );
        if (pack == null) {
            RealTrainModUnofficial.LOGGER.warn("Generated external sound bridge pack could not be registered");
            return;
        }
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }

    private static Path rebuildGeneratedPack() {
        try {
            deleteDirectoryIfExists(GENERATED_PACK_ROOT);
            Files.createDirectories(GENERATED_PACK_ROOT);
            Map<String, JsonObject> mergedSoundDefs = new HashMap<>();
            CATEGORIES.clear();
            readBuiltInCategories();
            for (Path candidate : collectCandidatePacks()) {
                try {
                    if (Files.isDirectory(candidate)) {
                        collectFromDirectory(candidate, mergedSoundDefs);
                    } else if (isSupportedArchive(candidate)) {
                        collectFromArchive(candidate, mergedSoundDefs);
                    }
                } catch (Exception e) {
                    RealTrainModUnofficial.LOGGER.warn("Could not read sounds of {}", candidate.getFileName(), e);
                }
            }
            writeMergedSoundsJson(mergedSoundDefs);
            // pack.mcmeta enabled return
            writePackMeta();
            return GENERATED_PACK_ROOT;
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Could not build external sound bridge pack", e);
            return null;
        }
    }

    private static List<Path> collectCandidatePacks() {
        Path gameDir = FMLPaths.GAMEDIR.get();
        List<Path> roots = List.of(
            gameDir.resolve("mods"),
            gameDir.resolve("mods").resolve("modelpacks"),
            gameDir.resolve("content"),
            gameDir.resolve("vehicle_packs"),
            com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get(),
            gameDir.resolve("config").resolve("realtrainmodunofficial"),
            gameDir.resolve("config").resolve("realtrainmodunofficial").resolve("vehicle_packs"),
            gameDir.resolve("config").resolve("realtrainmodunofficial").resolve("packs"),
            gameDir.resolve("config").resolve("realtrainmodunofficial").resolve("rail_packs")
        );
        Set<Path> unique = new LinkedHashSet<>();
        for (Path root : com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackStorage.withActiveRoot(roots)) {
            if (!Files.isDirectory(root)) {
                continue;
            }
            try (var stream = Files.list(root)) {
                stream.forEach(path -> {
                    if (!path.equals(GENERATED_PACK_ROOT)) {
                        unique.add(path);
                    }
                });
            } catch (IOException e) {
            }
        }
        return new ArrayList<>(unique);
    }

    /** パック 1 つ分。開いたままにするファイルは無い。 */
    private interface PackFile {
        byte[] read() throws IOException;
    }

    private static void collectFromDirectory(Path packDir, Map<String, JsonObject> mergedSoundDefs) throws IOException {
        Map<String, PackFile> files = new java.util.LinkedHashMap<>();
        try (var walk = Files.walk(packDir)) {
            for (Path source : walk.filter(Files::isRegularFile).toList()) {
                files.put(normalize(packDir.relativize(source).toString()), () -> Files.readAllBytes(source));
            }
        }
        collect(files, namespaceFromPackName(packDir.getFileName().toString()), false, mergedSoundDefs);
    }

    private static void collectFromArchive(Path archive, Map<String, JsonObject> mergedSoundDefs) throws IOException {
        try {
            collectFromArchive(archive, StandardCharsets.UTF_8, mergedSoundDefs);
        } catch (java.util.zip.ZipException | IllegalArgumentException e) {
            // 日本語のファイル名を含む zip
            collectFromArchive(archive, java.nio.charset.Charset.forName("MS932"), mergedSoundDefs);
        }
    }

    private static void collectFromArchive(Path archive, java.nio.charset.Charset charset,
                                           Map<String, JsonObject> mergedSoundDefs) throws IOException {
        try (ZipFile zip = new ZipFile(archive.toFile(), charset)) {
            Map<String, PackFile> files = new java.util.LinkedHashMap<>();
            zip.stream().filter(entry -> !entry.isDirectory()).forEach(entry -> files.put(normalize(entry.getName()), () -> {
                try (InputStream input = zip.getInputStream(entry)) {
                    return input.readAllBytes();
                }
            }));
            collect(files, namespaceFromPackName(archive.getFileName().toString()),
                    archive.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"), mergedSoundDefs);
        }
    }

    /**
     * 本家 RTMResourceHandler と同じく、assets/ドメイン/ の下のどこにあっても sounds.json を読む
     * (sounds/sounds.json に置いているパックが多い)。鳴らせるのは sounds.json に書かれた音だけ。
     */
    private static void collect(Map<String, PackFile> files, String rootNamespace, boolean modJar,
                                Map<String, JsonObject> mergedSoundDefs) throws IOException {
        Map<String, Set<String>> copied = new HashMap<>();
        Map<String, String> byName = new HashMap<>();
        List<Map.Entry<String, String>> definitions = new ArrayList<>();
        for (Map.Entry<String, PackFile> file : files.entrySet()) {
            String path = file.getKey();
            String lower = path.toLowerCase(Locale.ROOT);
            int assets = lower.startsWith("assets/") ? 0 : lower.indexOf("/assets/") + 1;
            String namespace;
            String inner;
            if (assets > 0 || lower.startsWith("assets/")) {
                int start = assets + "assets/".length();
                int end = path.indexOf('/', start);
                if (end < 0) {
                    continue;
                }
                namespace = sanitizeSoundPath(path.substring(start, end));
                inner = path.substring(end + 1);
            } else {
                namespace = rootNamespace;
                inner = path;
            }
            // jar はほかの mod のことが多い。本家と同じく sound_ で始まるドメインだけ扱う
            if (modJar && !namespace.startsWith("sound_")) {
                continue;
            }
            String innerLower = inner.toLowerCase(Locale.ROOT);
            if (innerLower.equals("sounds.json") || innerLower.endsWith("/sounds.json")) {
                definitions.add(Map.entry(namespace, path));
            } else if (innerLower.endsWith(".ogg")) {
                byName.put(sanitizeSoundPath(inner.substring(inner.lastIndexOf('/') + 1)), path);
                if (innerLower.startsWith("sounds/")) {
                    String sound = sanitizeSoundPath(inner.substring("sounds/".length()));
                    write(namespace, sound, file.getValue());
                    copied.computeIfAbsent(namespace, ignored -> new java.util.HashSet<>()).add(sound);
                }
            }
        }
        for (Map.Entry<String, String> definition : definitions) {
            String namespace = definition.getKey();
            JsonObject events = mergeSoundDefinitions(namespace,
                    com.portofino.realtrainmodunofficial.util.PackTextDecoder.decodeJson(files.get(definition.getValue()).read()),
                    mergedSoundDefs);
            // 本家 RTMResourceManager はファイル名だけで探すので、フォルダが違っていても鳴る
            Set<String> present = copied.computeIfAbsent(namespace, ignored -> new java.util.HashSet<>());
            for (String sound : ownSounds(namespace, events)) {
                String source = present.contains(sound) ? null : byName.get(sound.substring(sound.lastIndexOf('/') + 1));
                if (source != null) {
                    write(namespace, sound, files.get(source));
                    present.add(sound);
                }
            }
        }
    }

    private static List<String> ownSounds(String namespace, JsonObject events) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, JsonElement> event : events.entrySet()) {
            if (event.getValue().isJsonObject() && event.getValue().getAsJsonObject().get("sounds") instanceof JsonArray sounds) {
                for (JsonElement sound : sounds) {
                    JsonElement name = sound.isJsonObject() ? sound.getAsJsonObject().get("name") : sound;
                    if (name != null && name.isJsonPrimitive() && name.getAsString().startsWith(namespace + ":")) {
                        result.add(name.getAsString().substring(namespace.length() + 1) + ".ogg");
                    }
                }
            }
        }
        return result;
    }

    private static void write(String namespace, String sound, PackFile source) throws IOException {
        Path target = GENERATED_PACK_ROOT.resolve("assets").resolve(namespace).resolve("sounds").resolve(sound).normalize();
        if (!target.startsWith(GENERATED_PACK_ROOT)) {
            return;
        }
        Files.createDirectories(target.getParent());
        Files.write(target, source.read());
    }

    /** 1.7.10 は音量の区分を sounds.json の category で決める。無ければ master。 */
    private static final Map<String, net.minecraft.sounds.SoundSource> CATEGORIES =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static net.minecraft.sounds.SoundSource categoryOf(net.minecraft.resources.ResourceLocation sound) {
        return CATEGORIES.getOrDefault(sound.toString(), net.minecraft.sounds.SoundSource.MASTER);
    }

    private static void readCategories(String namespace, JsonObject events) {
        for (Map.Entry<String, JsonElement> event : events.entrySet()) {
            if (event.getValue().isJsonObject() && event.getValue().getAsJsonObject().get("category") instanceof
                    com.google.gson.JsonPrimitive category) {
                for (net.minecraft.sounds.SoundSource source : net.minecraft.sounds.SoundSource.values()) {
                    if (source.getName().equals(category.getAsString())) {
                        CATEGORIES.put(namespace + ":" + event.getKey(), source);
                    }
                }
            }
        }
    }

    private static void readBuiltInCategories() {
        try (InputStream input = ExternalSoundPackBridge.class.getResourceAsStream("/assets/rtm/sounds.json")) {
            if (input != null) {
                readCategories("rtm", JsonParser.parseString(
                        new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject());
            }
        } catch (IOException | RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Could not read the bundled sounds.json", e);
        }
    }

    /** ResourceLocation path ( ) safe */
    public static String sanitizeSoundPath(String s) {
        if (s == null) {
            return "";
        }
        String lower = s.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '/' || c == '.' || c == '_' || c == '-') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        return sb.toString();
    }

    private static JsonObject mergeSoundDefinitions(String namespace, String jsonText, Map<String, JsonObject> mergedSoundDefs) {
        JsonObject events = new JsonObject();
        try {
            JsonElement parsed = JsonParser.parseString(jsonText);
            if (parsed.isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : parsed.getAsJsonObject().entrySet()) {
                    events.add(sanitizeSoundPath(entry.getKey()), normalizeSoundEvent(namespace, entry.getValue()));
                }
            }
        } catch (RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Could not read sounds.json of {}", namespace, e);
        }
        JsonObject target = mergedSoundDefs.computeIfAbsent(namespace, ignored -> new JsonObject());
        events.entrySet().forEach(entry -> target.add(entry.getKey(), entry.getValue()));
        readCategories(namespace, events);
        return events;
    }

    private static JsonElement normalizeSoundEvent(String namespace, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return element;
        }
        if (element.isJsonArray()) {
            JsonArray result = new JsonArray();
            for (JsonElement child : element.getAsJsonArray()) {
                result.add(normalizeSoundEvent(namespace, child));
            }
            return result;
        }
        if (!element.isJsonObject()) {
            return element.deepCopy();
        }
        JsonObject copy = element.getAsJsonObject().deepCopy();
        JsonElement sounds = copy.get("sounds");
        if (sounds != null && sounds.isJsonArray()) {
            JsonArray normalizedSounds = new JsonArray();
            for (JsonElement soundEntry : sounds.getAsJsonArray()) {
                normalizedSounds.add(normalizeSoundReference(namespace, soundEntry));
            }
            copy.add("sounds", normalizedSounds);
        }
        return copy;
    }

    private static JsonElement normalizeSoundReference(String namespace, JsonElement soundEntry) {
        if (soundEntry == null || soundEntry.isJsonNull()) {
            return soundEntry;
        }
        if (soundEntry.isJsonPrimitive() && soundEntry.getAsJsonPrimitive().isString()) {
            return new com.google.gson.JsonPrimitive(namespacedSoundPath(namespace, soundEntry.getAsString()));
        }
        if (!soundEntry.isJsonObject()) {
            return soundEntry.deepCopy();
        }
        JsonObject copy = soundEntry.getAsJsonObject().deepCopy();
        JsonElement name = copy.get("name");
        if (name != null && name.isJsonPrimitive() && name.getAsJsonPrimitive().isString()) {
            copy.addProperty("name", namespacedSoundPath(namespace, name.getAsString()));
        }
        return copy;
    }

    private static String namespacedSoundPath(String namespace, String raw) {
        if (raw == null || raw.isBlank()) {
            return raw;
        }
        // already "ns:path" name name front ( …
        int colon = raw.indexOf(':');
        String ns = colon >= 0 ? raw.substring(0, colon) : namespace;
        String path = colon >= 0 ? raw.substring(colon + 1) : raw;
        if (ns == null || ns.isBlank() || "minecraft".equalsIgnoreCase(ns)) {
            return raw;
        }
        return sanitizeSoundPath(ns) + ":" + sanitizeSoundPath(path);
    }

    /** generate name (sound_mugenlib, rtm ) */
    private static final java.util.Set<String> GENERATED_NAMESPACES = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public static java.util.Set<String> generatedNamespaces() {
        return GENERATED_NAMESPACES;
    }

    private static boolean writeMergedSoundsJson(Map<String, JsonObject> mergedSoundDefs) throws IOException {
        boolean wroteAny = false;
        for (Map.Entry<String, JsonObject> entry : mergedSoundDefs.entrySet()) {
            GENERATED_NAMESPACES.add(entry.getKey());
            Path target = GENERATED_PACK_ROOT.resolve("assets").resolve(entry.getKey()).resolve("sounds.json");
            Files.createDirectories(target.getParent());
            Files.writeString(
                target,
                entry.getValue().toString(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            );
            wroteAny = true;
        }
        return wroteAny;
    }

    private static void writePackMeta() throws IOException {
        int packFormat = SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES);
        String packMeta = """
            {
              "pack": {
                "pack_format": %d,
                "description": "RTM external sound bridge"
              }
            }
            """.formatted(packFormat);
        Files.writeString(
            GENERATED_PACK_ROOT.resolve("pack.mcmeta"),
            packMeta,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE
        );
    }

    private static String normalize(String raw) {
        return raw.replace('\\', '/').replaceFirst("^/+", "");
    }

    private static String namespaceFromPackName(String packName) {
        String base = packName == null ? "rtm_pack" : packName;
        int dot = base.lastIndexOf('.');
        if (dot > 0) {
            base = base.substring(0, dot);
        }
        String normalized = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        return normalized.isBlank() ? "rtm_pack" : normalized;
    }

    private static boolean isSupportedArchive(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".zip") || name.endsWith(".jar");
    }

    private static void deleteDirectoryIfExists(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
