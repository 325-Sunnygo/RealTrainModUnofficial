package com.portofino.realtrainmodunofficial.client.model;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.client.render.VertexWriter;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import com.portofino.realtrainmodunofficial.script.TrainScriptSystem;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.BufferedInputStream;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.w3c.dom.Node;

/** Metasequoia (.mqo) loader aligned with legacy mod… */
public final class MqoModelLoader {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MqoModelLoader.class);
    /** mesh mode VBO vertex VertexConsumer */
    public static boolean captureMode;

    private static final float RTM_DEFAULT_SMOOTHING_ANGLE = 60.0F;

    /** renderingframenumber pass1 pass0 apply check */
    private static long renderFrame;

    /** every frame 1 (DeferredTranslucentRenderer AFTER… */
    public static void advanceRenderFrame() {
        renderFrame++;
    }
    private static final String TEXTURE_META_SEPARATOR = "|ptmeta=";
    /** MQO material col(r g b a) 4 (opaque ) */
    private static final com.portofino.realtrainmodunofficial.util.ConfiguredModelCache<MqoModel> MODEL_CACHE =
        new com.portofino.realtrainmodunofficial.util.ConfiguredModelCache<>(MqoModel::estimateMemoryBytes,MqoModel::closeGpuResources);
    private static final Set<String> FAILED_MODEL_KEYS = ConcurrentHashMap.newKeySet();
    private static final Map<String, String> SOUND_SCRIPT_SOURCE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, TextureInfo> TEXTURE_INFO_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ScriptTextureData> SCRIPT_TEXTURE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ResourceSearchResult> RESOURCE_SEARCH_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> SHADER_MOD_IDS = Set.of("iris", "oculus");
    private static volatile List<Path> sharedPackCandidates;
    private static ResourceLocation fallbackWhite;
    private static int bakedFilterLogCount = 0;
    private static volatile long shaderPipelineCacheUntilMillis;
    private static volatile boolean shaderPipelineCacheValue;
    private static final ResourceSearchResult MISSING_RESOURCE = new ResourceSearchResult(null, null, "__missing__");

    private static void logModelLoadDetail(String phase, String pattern, Object... args) {
    }

    private static Object[] prependArg(String first, Object[] rest) {
        Object[] merged = new Object[rest.length + 1];
        merged[0] = first;
        System.arraycopy(rest, 0, merged, 1, rest.length);
        return merged;
    }

    public static void invalidateModels() {MODEL_CACHE.clear();FAILED_MODEL_KEYS.clear();SOUND_SCRIPT_SOURCE_CACHE.clear();TEXTURE_INFO_CACHE.clear();SCRIPT_TEXTURE_CACHE.clear();RESOURCE_SEARCH_CACHE.clear();sharedPackCandidates=null;}
    private MqoModelLoader() {
    }

    public static MqoModel loadModelForRail(RailDefinition def) {
        if (def == null) return null;
        String key = "r|" + def.getPackName() + "|" + def.getModelFile() + "|" + def.getTextureOverrides().hashCode();
        if (FAILED_MODEL_KEYS.contains(key)) {
            return null;
        }
        MqoModel cached = getCachedModel(key);
        if (cached != null) {
            return cached;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        MqoModel model = packPath == null ? null
            : loadInternal(packPath, def.getModelFile(), def.getTextureOverrides(), false);
        if (model != null) {
            // ★OpList ( B) script

            cacheModel(key, model);
        } else {
            FAILED_MODEL_KEYS.add(key);
        }
        return model;
    }


    private static final Map<VehicleDefinition, MqoModel> VEHICLE_MODEL_FAST_CACHE =
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    public static MqoModel loadModelForVehicle(VehicleDefinition def) {
        if (def == null) {
            LOGGER.warn("loadModelForVehicle: def is null");
            return null;
        }
        MqoModel fastCached = VEHICLE_MODEL_FAST_CACHE.get(def);
        if (fastCached != null) {
            return fastCached;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        if (packPath == null) {
            LOGGER.warn("loadModelForVehicle: packPath is null for pack {}", def.getPackName());
            return null;
        }
        String scriptPath = resolveVehicleRenderScriptPath(packPath, def);
        String soundScriptPath = def.getSoundScriptPath() != null ? def.getSoundScriptPath() : "";
        // legacy script init trainName/modelName …
        String key = "v|" + def.getId() + "|" + def.getPackName() + "|" + def.getModelFile() + "|" + def.getTextureOverrides().hashCode() + "|" + scriptPath.hashCode() + "|" + soundScriptPath.hashCode() + "|accuracy="+def.getModelAccuracy()+"|smooth="+def.isSmoothing();
        if (FAILED_MODEL_KEYS.contains(key)) {
            return null;
        }
        MqoModel cached = getCachedModel(key);
        if (cached != null) {
            VEHICLE_MODEL_FAST_CACHE.put(def, cached);
            return cached;
        }
        MqoModel model = loadInternal(packPath, def.getModelFile(), def.getTextureOverrides(), def.isSmoothing(), def.getModelScale(),def.getModelAccuracy());
        if (model != null) {
            attachScriptModelGraph(model, def.getModelFile(),def.getModelAccuracy());
            cacheModel(key, model);
            VEHICLE_MODEL_FAST_CACHE.put(def, model);
        } else {
            LOGGER.warn("loadModelForVehicle: model is null");
            FAILED_MODEL_KEYS.add(key);
        }
        return model;
    }

    /** script processing avoid */
    public static MqoModel loadModelForVehicleNoScript(VehicleDefinition def) {
        if (def == null) {
            return null;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        if (packPath == null) {
            return null;
        }
        String key = "vns|" + def.getId() + "|" + def.getPackName() + "|" + def.getModelFile() + "|" + def.getTextureOverrides().hashCode()+"|accuracy="+def.getModelAccuracy()+"|smooth="+def.isSmoothing();
        if (FAILED_MODEL_KEYS.contains(key)) {
            return null;
        }
        MqoModel cached = getCachedModel(key);
        if (cached != null) {
            return cached;
        }
        MqoModel model = loadInternal(packPath, def.getModelFile(), def.getTextureOverrides(), def.isSmoothing(),1F,def.getModelAccuracy());
        if (model != null) {
            cacheModel(key, model);
        } else {
            FAILED_MODEL_KEYS.add(key);
        }
        return model;
    }

    private static String resolveVehicleRenderScriptPath(Path packPath, VehicleDefinition def) {
        if (def == null) {
            return "";
        }
        String explicit = normalizeScriptPath(def.getScriptPath());
        if (!explicit.isBlank()) {
            return explicit;
        }
        String inferred = inferVehicleRenderScriptPath(packPath, def.getId(), def.getModelFile());
        if (!inferred.isBlank()) {
            return inferred;
        }
        return "";
    }

    private static String inferVehicleRenderScriptPath(Path packPath, String vehicleId, String modelFile) {
        if (packPath == null || !Files.exists(packPath)) {
            return "";
        }
        LinkedHashSet<String> candidates = new LinkedHashSet<>();
        for (String token : List.of(vehicleId, modelFile)) {
            String family = inferVehicleScriptFamily(token);
            if (family.isBlank()) {
                continue;
            }
            candidates.add("assets/minecraft/scripts/render_" + family + ".js");
            candidates.add("scripts/render_" + family + ".js");
            candidates.add("assets/minecraft/scripts/" + family + ".js");
            candidates.add("scripts/" + family + ".js");
        }
        for (String candidate : candidates) {
            try {
                if (Files.isDirectory(packPath)) {
                    Path file = resolveFilePathInPack(packPath, candidate);
                    if (file != null && Files.exists(file)) {
                        return candidate;
                    }
                } else {
                    try (ZipFile zip = new ZipFile(packPath.toFile())) {
                        if (findEntry(zip, candidate) != null) {
                            return candidate;
                        }
                    }
                }
            } catch (IOException ignored) {
            }
        }
        return "";
    }

    private static String inferVehicleScriptFamily(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String base = raw.replace('\\', '/');
        int slash = base.lastIndexOf('/');
        if (slash >= 0) {
            base = base.substring(slash + 1);
        }
        int dot = base.lastIndexOf('.');
        if (dot > 0) {
            base = base.substring(0, dot);
        }
        base = base.toLowerCase(Locale.ROOT);
        if (base.startsWith("modeltrain_")) {
            base = base.substring("modeltrain_".length());
        }
        base = base.replaceFirst("_(?:mc|mcp\\d+|p\\d+)$", "");
        return base;
    }

    public static ScriptEngine loadServerScriptForVehicle(VehicleDefinition def) {
        if (def == null || !def.hasServerScript()) {
            return null;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        if (packPath == null) {
            return null;
        }
        String scriptPath = def.getServerScriptPath();
        String key = "server|" + def.getId() + "|" + def.getPackName() + "|" + scriptPath;
        String scriptSource = SOUND_SCRIPT_SOURCE_CACHE.computeIfAbsent(key, ignored -> {
            String loaded = loadStandaloneScriptSource(packPath, scriptPath);
            return loaded == null ? "" : loaded;
        });
        if (scriptSource == null || scriptSource.isBlank()) {
            return null;
        }
        return TrainScriptSystem.loadStandaloneScript(scriptPath, scriptSource, def.getId());
    }

    public static ScriptEngine loadSoundScriptForVehicle(VehicleDefinition def) {
        if (def == null || !def.hasSoundScript()) {
            return null;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        if (packPath == null) {
            return null;
        }
        String scriptPath = def.getSoundScriptPath();
        String key = "sound|" + def.getId() + "|" + def.getPackName() + "|" + scriptPath;
        String scriptSource = SOUND_SCRIPT_SOURCE_CACHE.computeIfAbsent(key, ignored -> {
            String loaded = loadStandaloneScriptSource(packPath, scriptPath);
            return loaded == null ? "" : loaded;
        });
        if (scriptSource == null || scriptSource.isBlank()) {
            return null;
        }
        return TrainScriptSystem.loadStandaloneScript(scriptPath, scriptSource, def.getId());
    }

    public static MqoModel loadModelForVehiclePart(VehicleDefinition def, String modelFile, Map<String, String> textureOverrides) {
        return loadModelForVehiclePart(def, modelFile, textureOverrides, "");
    }

    public static MqoModel loadModelForVehiclePart(VehicleDefinition def, String modelFile, Map<String, String> textureOverrides, String scriptPath) {
        if (def == null || modelFile == null || modelFile.isBlank()) return null;
        Map<String, String> tex = textureOverrides == null ? Map.of() : textureOverrides;
        String script = scriptPath == null ? "" : scriptPath;
        String key = "vp|" + def.getPackName() + "|" + modelFile + "|" + tex.hashCode() + "|accuracy="+def.getModelAccuracy()+"|smooth="+def.isSmoothing()+"|" + script.hashCode();
        MqoModel cached = getCachedModel(key);
        if (cached != null) {
            return cached;
        }
        Path packPath = RailPackLoader.resolvePackPath(def.getPackName());
        MqoModel model = loadInternal(packPath, modelFile, tex, def.isSmoothing(),1F,def.getModelAccuracy());
        if (model != null) {
            if (!script.isBlank()) {
            }
            cacheModel(key, model);
        }
        return model;
    }

    /** Java implementationmodel (ModelBogie.class ) MQO same */
    /** .ngto ( ) model */
    private static MqoModel buildNgtoModel(ResourceSearchResult resource, String modelFile, float voxelScale) {
        try {
            byte[] bytes = readBytes(resource);
            // ★fixRTM cache ( )
            String diskId = DiskCache.idForBytes(bytes, "ngto|" + modelFile + "|" + voxelScale);
            MqoModel diskHit = DiskCache.load(diskId, null);
            if (diskHit != null) {
                return diskHit;
            }
            List<NgtoModelGeometry.Part> parts = NgtoModelGeometry.buildParts(bytes, modelFile, voxelScale);
            if (parts.isEmpty()) {
                LOGGER.warn("NGTO produced no geometry: {}", modelFile);
                return null;
            }
            ResourceLocation atlas = net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;
            List<Batch> batches = new ArrayList<>();
            for (NgtoModelGeometry.Part part : parts) {
                // .ngtz script from rendering group
                addNgtoBatch(batches, part.opaque(), atlas, part.name(), false);
                addNgtoBatch(batches, part.translucent(), atlas, part.name(), true);
            }
            if (batches.isEmpty()) {
                return null;
            }
            MqoModel built = new MqoModel(batches, List.of(atlas));
            built.voxelModel = true;
            DiskCache.store(diskId, built);
            return built;
        } catch (Exception e) {
            LOGGER.warn("Failed to load NGTO {}", modelFile, e);
            return null;
        }
    }

    private static void addNgtoBatch(List<Batch> out, float[] data, ResourceLocation texture,
                                     String groupName, boolean translucent) {
        if (data == null || data.length == 0) {
            return;
        }
        float minU = Float.POSITIVE_INFINITY;
        float maxU = Float.NEGATIVE_INFINITY;
        float minV = Float.POSITIVE_INFINITY;
        float maxV = Float.NEGATIVE_INFINITY;
        for (int i = 0; i + NgtoModelGeometry.STRIDE <= data.length; i += NgtoModelGeometry.STRIDE) {
            minU = Math.min(minU, data[i + 6]);
            maxU = Math.max(maxU, data[i + 6]);
            minV = Math.min(minV, data[i + 7]);
            maxV = Math.max(maxV, data[i + 7]);
        }
        out.add(new Batch(out.size(), groupName, texture, new ResourceLocation[0], data,
            data.length / NgtoModelGeometry.STRIDE, 0, translucent, minU, maxU, minV, maxV));
    }

    private static byte[] readBytes(ResourceSearchResult resource) throws IOException {
        if (resource.filePath() != null) {
            return Files.readAllBytes(resource.filePath());
        }
        try (ZipFile zip = new ZipFile(resource.packPath().toFile())) {
            ZipEntry entry = zip.getEntry(resource.zipEntryName());
            if (entry == null) {
                throw new IOException("Missing zip entry: " + resource.zipEntryName());
            }
            try (InputStream in = zip.getInputStream(entry)) {
                return in.readAllBytes();
            }
        }
    }

    private static MqoModel buildClassModel(Path packPath, String modelFile, Map<String, String> textureOverrides) {
        TextureOpener classOpener = new TextureOpener() {
            @Override
            public InputStream open(String rel) throws Exception {
                return openTexture(packPath, rel);
            }

            @Override
            public String getPackKey() {
                return packPath == null ? "" : packPath.toString();
            }
        };
        // ★fixRTM cache (Java model)
        String diskId = DiskCache.id("class|" + modelFile, textureOverrides, false);
        MqoModel diskHit = DiskCache.load(diskId, path -> {
            TextureBinding b = TextureBinding.parse(path);
            ResourceLocation loc = resolveClassModelTexture(packPath, b.path());
            ResourceLocation[] em = resolveLegacyLightTextures(b, classOpener);
            return new TextureInfo(loc, em, false);
        });
        if (diskHit != null) {
            return diskHit;
        }
        float[] data = ClassModelGeometry.build(modelFile);
        if (data == null || data.length == 0) {
            LOGGER.warn("Built-in class model produced no geometry: {}", modelFile);
            return null;
        }
        String texturePath = null;
        if (textureOverrides != null) {
            texturePath = firstNonBlankValue(textureOverrides.get("default"), textureOverrides.get(""));
            if (texturePath == null) {
                for (String value : textureOverrides.values()) {
                    if (value != null && !value.isBlank()) {
                        texturePath = value;
                        break;
                    }
                }
            }
        }
        if (texturePath == null || texturePath.isBlank()) {
            texturePath = ClassModelGeometry.defaultTexture(modelFile);
        }
        // ★ option path "|ptmeta=..." (VehiclePa…
        TextureBinding classBinding = TextureBinding.parse(texturePath);
        ResourceLocation texture = resolveClassModelTexture(packPath, classBinding.path());
        // Light original ***_light0/1/2 ( array emissivepath …
        ResourceLocation[] classEmissive = resolveLegacyLightTextures(classBinding, classOpener);
        float minU = Float.POSITIVE_INFINITY;
        float maxU = Float.NEGATIVE_INFINITY;
        float minV = Float.POSITIVE_INFINITY;
        float maxV = Float.NEGATIVE_INFINITY;
        for (int i = 0; i + ClassModelGeometry.STRIDE <= data.length; i += ClassModelGeometry.STRIDE) {
            minU = Math.min(minU, data[i + 6]);
            maxU = Math.max(maxU, data[i + 6]);
            minV = Math.min(minV, data[i + 7]);
            maxV = Math.max(maxV, data[i + 7]);
        }
        boolean classTranslucent = classBinding != null && classBinding.options().contains("alphablend");
        Batch batch = new Batch(0, ClassModelGeometry.groupName(modelFile), texture, classEmissive,
            data, data.length / ClassModelGeometry.STRIDE, 0, classTranslucent, minU, maxU, minV, maxV);
        batch.lightOptionDeclared = classBinding != null && classBinding.hasLightTextures();
        batch.noSubTextures = classBinding != null && classBinding.noSubTextures();
        // cache texture register path
        batch.textureSourcePath = classBinding.path();
        MqoModel classResult = new MqoModel(List.of(batch), List.of(texture));
        DiskCache.store(diskId, classResult);
        return classResult;
    }

    private static String firstNonBlankValue(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        return b != null && !b.isBlank() ? b : null;
    }

    /** minecraft:textures/entity/minecart.png name … */
    private static ResourceLocation resolveClassModelTexture(Path packPath, String texturePath) {
        if (texturePath == null || texturePath.isBlank()) {
            return fallbackTexture();
        }
        if (texturePath.indexOf(':') >= 0) {
            ResourceLocation direct = ResourceLocation.tryParse(texturePath);
            if (direct != null) {
                return direct;
            }
        }
        ResourceLocation resolved = resolvePackTexture(packPath, texturePath);
        if (resolved != null && !resolved.equals(fallbackTexture())) {
            return resolved;
        }
        // Comment translated.
        ResourceLocation vanilla = ResourceLocation.tryParse("minecraft:" + texturePath);
        if (vanilla != null && Minecraft.getInstance() != null
                && Minecraft.getInstance().getResourceManager().getResource(vanilla).isPresent()) {
            return vanilla;
        }
        return resolved != null ? resolved : fallbackTexture();
    }

    public static ResourceLocation resolvePackTexture(String packName, String texturePath) {
        if (packName == null || packName.isBlank() || texturePath == null || texturePath.isBlank()) {
            return fallbackTexture();
        }
        Path packPath = RailPackLoader.resolvePackPath(packName);
        if (packPath == null) {
            return fallbackTexture();
        }
        return resolvePackTexture(packPath, texturePath);
    }

    /** path (#loadInternal) from */
    private static ResourceLocation resolvePackTexture(Path packPath, String texturePath) {
        if (packPath == null || texturePath == null || texturePath.isBlank()) {
            return fallbackTexture();
        }
        // RTMU add: GIF direction / etc. directly
        if (texturePath.toLowerCase(Locale.ROOT).endsWith(".gif")) {
            final String gifRel = texturePath;
            ResourceLocation gif = GifTextures.resolve(packPath + "|gif|" + gifRel,
                    () -> openTexture(packPath, gifRel));
            if (gif != null) {
                return gif;
            }
            // decodefailure onlydown
        }
        TextureBinding binding = TextureBinding.parse(texturePath);
        String cacheKey = packPath + "|" + binding.cacheKey();
        TextureInfo info = TEXTURE_INFO_CACHE.computeIfAbsent(cacheKey, key -> registerTextureFromZip(binding, new TextureOpener() {
            @Override
            public InputStream open(String rel) throws Exception {
                return openTexture(packPath, rel);
            }

            @Override
            public String getPackKey() {
                return packPath.toString();
            }
        }));
        return info.location;
    }

    public static MqoModel loadModelFromPack(String packName, String modelFile, Map<String, String> textureOverrides,
                                             String scriptPath, boolean smoothing) {
        if (packName == null || modelFile == null || modelFile.isBlank()) {
            return null;
        }
        Map<String, String> tex = textureOverrides == null ? Map.of() : textureOverrides;
        String key = "p|" + packName + "|" + modelFile + "|" + tex.hashCode() + "|" + smoothing + "|" + (scriptPath == null ? 0 : scriptPath.hashCode());
        if (FAILED_MODEL_KEYS.contains(key)) {
            return null;
        }
        MqoModel cached = getCachedModel(key);
        if (cached != null) {
            return cached;
        }
        Path packPath = RailPackLoader.resolvePackPath(packName);
        if (packPath == null) {
            FAILED_MODEL_KEYS.add(key);
            return null;
        }
        MqoModel model = loadInternal(packPath, modelFile, tex, smoothing);
        if (model != null) {
            cacheModel(key, model);
        } else {
            FAILED_MODEL_KEYS.add(key);
        }
        return model;
    }

    /** script passmodel ModelObject.model */
    private static void attachScriptModelGraph(MqoModel model, String modelFile,jp.ngt.ngtlib.renderer.model.VecAccuracy accuracy) {
        if (model == null || modelFile == null || modelFile.isBlank()) {
            return;
        }
        ScriptModel sm = model.getScriptModel();
        if (sm == null || sm.model != null) {
            return;
        }
        try {
            byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset("models/" + modelFile);
            if (bytes == null) {
                bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset(modelFile);
            }
            if (bytes != null) {
                sm.model = jp.ngt.ngtlib.renderer.model.ModelLoader.parse(bytes, modelFile,accuracy,4);
            }
        } catch (Exception e) {
            LOGGER.warn("[RTMU] モデルグラフを作れませんでした ({}): {}", modelFile, e.toString());
        }
    }

    private static ResourceLocation firstNonNull(ResourceLocation a, ResourceLocation b) {
        return a != null ? a : b;
    }

    private static MqoModel loadInternal(Path packPath, String modelFile, Map<String, String> textureOverrides, boolean smoothing) {
        return loadInternal(packPath, modelFile, textureOverrides, smoothing, 1.0F);
    }

    /** glScalef(scale) inner */
    private static MqoModel loadInternal(Path packPath, String modelFile, Map<String, String> textureOverrides,
                                         boolean smoothing, float voxelScale) {
        return loadInternal(packPath,modelFile,textureOverrides,smoothing,voxelScale,jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
    }
    private static MqoModel loadInternal(Path packPath,String modelFile,Map<String,String> textureOverrides,boolean smoothing,float voxelScale,jp.ngt.ngtlib.renderer.model.VecAccuracy accuracy) {
        // Legacy behavior.
        if (ClassModelGeometry.isSupported(modelFile)) {
            return buildClassModel(packPath, modelFile, textureOverrides);
        }
        if (packPath == null || !Files.exists(packPath)) return null;
        logModelLoadDetail("begin", "packPath={}, modelFile={}, smoothing={}, textureOverrides={}", packPath, modelFile, smoothing, textureOverrides);
        try {
            if (Files.isDirectory(packPath)) {
                ResourceSearchResult modelResource = findResource(modelFile, packPath);
                if (modelResource == null) {
                    LOGGER.warn("MQO not found in pack {}: {}", packPath.getFileName(), modelFile);
                    return null;
                }
                Path modelPackPath = modelResource.packPath();
                if (modelPackPath == null) {
                    LOGGER.warn("Resolved MQO had no source pack for {} from {}", modelFile, com.portofino.realtrainmodunofficial.util.LogPaths.safe(packPath));
                    return null;
                }
                logModelLoadDetail("resolved", "modelFile={} resolvedPack={} filePath={} zipEntry={}", modelFile, modelPackPath, modelResource.filePath(), modelResource.zipEntryName());
                String lowerModelFile = modelFile.toLowerCase(Locale.ROOT);
                TextureOpener opener = new TextureOpener() {
                    @Override
                    public InputStream open(String rel) throws Exception {
                        return openTexture(modelPackPath, rel);
                    }
                    @Override
                    public String getPackKey() {
                        return modelPackPath.toString();
                    }
                };
                if (lowerModelFile.endsWith(".ngto") || lowerModelFile.endsWith(".ngtz")) {
                    // Legacy behavior.
                    return buildNgtoModel(modelResource, modelFile, voxelScale);
                }
                if (lowerModelFile.endsWith(".obj")) {
                    return accuracy==jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW?bakeObjPrecision(readText(modelResource),modelFile,opener,textureOverrides,smoothing,accuracy):bakeObj(readText(modelResource), opener, textureOverrides, smoothing);
                }
                String text = lowerModelFile.endsWith(".mqoz")
                    ? readCompressedMqo(modelResource)
                    : readText(modelResource);
                return accuracy==jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW?bakeLowPrecision(text,opener,textureOverrides,smoothing):bake(text, opener, textureOverrides, smoothing);
            }
            try (ZipFile zf = new ZipFile(packPath.toFile())) {
                ResourceSearchResult modelResource = findResource(modelFile, packPath);
                if (modelResource == null) {
                    LOGGER.warn("MQO not found in pack {}: {}", packPath.getFileName(), modelFile);
                    return null;
                }
                Path modelPackPath = modelResource.packPath();
                if (modelPackPath == null) {
                    LOGGER.warn("Resolved MQO had no source pack for {} from {}", modelFile, com.portofino.realtrainmodunofficial.util.LogPaths.safe(packPath));
                    return null;
                }
                logModelLoadDetail("resolved", "modelFile={} resolvedPack={} filePath={} zipEntry={}", modelFile, modelPackPath, modelResource.filePath(), modelResource.zipEntryName());
                String lowerModelFile = modelFile.toLowerCase(Locale.ROOT);
                TextureOpener opener = new TextureOpener() {
                    @Override
                    public InputStream open(String rel) throws Exception {
                        return openTexture(modelPackPath, rel);
                    }
                    @Override
                    public String getPackKey() {
                        return modelPackPath.toString();
                    }
                };
                if (lowerModelFile.endsWith(".ngto") || lowerModelFile.endsWith(".ngtz")) {
                    // Legacy behavior.
                    return buildNgtoModel(modelResource, modelFile, voxelScale);
                }
                if (lowerModelFile.endsWith(".obj")) {
                    return accuracy==jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW?bakeObjPrecision(readText(modelResource),modelFile,opener,textureOverrides,smoothing,accuracy):bakeObj(readText(modelResource), opener, textureOverrides, smoothing);
                }
                String text = lowerModelFile.endsWith(".mqoz")
                    ? readCompressedMqo(modelResource)
                    : readText(modelResource);
                return accuracy==jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW?bakeLowPrecision(text,opener,textureOverrides,smoothing):bake(text, opener, textureOverrides, smoothing);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to load MQO {} from {}", modelFile, com.portofino.realtrainmodunofficial.util.LogPaths.safe(packPath), e);
            return null;
        }
    }

    /** log 1 1 */
    private static final java.util.Set<String> CROSS_PACK_LOGGED =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static InputStream openTexture(Path packPath, String relative) throws IOException {
        if (packPath == null) {
            return null;
        }
        if (Files.isDirectory(packPath)) {
            Path file = resolveFilePathInPack(packPath, relative);
            if (file != null) {
                return Files.newInputStream(file);
            }
        } else {
            ZipFile zip = new ZipFile(packPath.toFile());
            ZipEntry entry = findEntry(zip, relative);
            if (entry != null) {
                InputStream raw = zip.getInputStream(entry);
                return new java.io.FilterInputStream(raw) {
                    @Override
                    public void close() throws IOException {
                        super.close();
                        zip.close();
                    }
                };
            }
            zip.close();
        }
        ResourceSearchResult fallback = findResource(relative, packPath);
        if (fallback == null || packPath.equals(fallback.packPath())) {
            return null;
        }
        // from 1
        if (CROSS_PACK_LOGGED.add(packPath + "|" + relative)) {
            LOGGER.info("[RTMU] テクスチャ/資産を別パックから解決: {} → {} ({})",
                relative,
                com.portofino.realtrainmodunofficial.util.LogPaths.safe(fallback.packPath()),
                fallback.zipEntryName() != null ? fallback.zipEntryName() : fallback.filePath());
        }
        return openResource(fallback);
    }

    private static String readCompressedMqo(Path path) throws java.io.IOException {
        try (ZipFile zf = new ZipFile(path.toFile())) {
            for (ZipEntry entry : java.util.Collections.list(zf.entries())) {
                if (!entry.isDirectory() && entry.getName().toLowerCase(Locale.ROOT).endsWith(".mqo")) {
                    try (InputStream in = zf.getInputStream(entry)) {
                        return PackTextDecoder.readText(in);
                    }
                }
            }
        }
        throw new java.io.IOException("No .mqo entry found inside compressed MQO: " + path);
    }

    private static String readCompressedMqo(InputStream input) throws java.io.IOException {
        try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(new BufferedInputStream(input))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory() && entry.getName().toLowerCase(Locale.ROOT).endsWith(".mqo")) {
                    return PackTextDecoder.readText(zis);
                }
            }
        }
        throw new java.io.IOException("No .mqo entry found inside compressed MQO stream");
    }

    private static MqoModel getCachedModel(String key) {
        return key == null ? null : MODEL_CACHE.get(key);
    }

    private static void cacheModel(String key, MqoModel model) {
        if (key == null || model == null) {
            return;
        }
        MODEL_CACHE.put(key, model);
    }

    private static Path resolveFilePathInPack(Path root, String relative) throws java.io.IOException {
        if (relative == null) return null;
        String norm = relative.replace('\\', '/');
        for (String candidatePath : candidateResourcePaths(norm)) {
            Path candidate = root.resolve(candidatePath);
            if (Files.exists(candidate) && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        // ★zip (findEntry) same file
        String suffix = ("/" + norm).toLowerCase(Locale.ROOT);
        try (var stream = Files.walk(root)) {
            for (Path file : (Iterable<Path>) stream::iterator) {
                if (!Files.isRegularFile(file)) continue;
                String rel = root.relativize(file).toString().replace('\\', '/').toLowerCase(Locale.ROOT);
                if (rel.equals(norm.toLowerCase(Locale.ROOT)) || ("/" + rel).endsWith(suffix)) {
                    return file;
                }
            }
        }
        return null;
    }

    private static String normalizeScriptPath(String scriptPath) {
        if (scriptPath == null || scriptPath.isBlank()) {
            return "";
        }
        return scriptPath.replace('\\', '/').replaceFirst("^/+", "");
    }

    private static ZipEntry findEntry(ZipFile zf, String relative) {
        if (relative == null) return null;
        String norm = relative.replace('\\', '/');
        for (String candidatePath : candidateResourcePaths(norm)) {
            ZipEntry direct = zf.getEntry(candidatePath);
            if (direct != null && !direct.isDirectory()) {
                return direct;
            }
        }
        // ★file assets/<domain>/<path> …
        String suffixLower = ("/" + norm).toLowerCase(Locale.ROOT);
        ZipEntry suffixMatch = null;
        java.util.Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry ze = en.nextElement();
            if (ze.isDirectory()) continue;
            String name = ze.getName().replace('\\', '/');
            if (name.equalsIgnoreCase(norm)) {
                return ze;
            }
            if (suffixMatch == null && name.toLowerCase(Locale.ROOT).endsWith(suffixLower)) {
                suffixMatch = ze;
            }
        }
        return suffixMatch;
    }

    private static List<String> candidateResourcePaths(String norm) {
        List<String> candidates = new ArrayList<>();
        candidates.add(norm);
        candidates.add("assets/minecraft/" + norm);
        if (!norm.startsWith("textures/")) {
            candidates.add("assets/minecraft/textures/" + norm);
        }
        if (!norm.startsWith("models/") && looksLikeModelPath(norm)) {
            candidates.add("assets/minecraft/models/" + norm);
        }
        if (!norm.startsWith("scripts/") && looksLikeScriptPath(norm)) {
            candidates.add("assets/minecraft/scripts/" + norm);
        }
        return candidates;
    }

    private static boolean looksLikeModelPath(String norm) {
        String lower = norm.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mqo") || lower.endsWith(".mqoz") || lower.endsWith(".obj") || lower.endsWith(".ngto");
    }

    private static boolean looksLikeScriptPath(String norm) {
        String lower = norm.toLowerCase(Locale.ROOT);
        return lower.endsWith(".js");
    }

    private record ResourceSearchResult(Path packPath, Path filePath, String zipEntryName) {
    }

    private static ResourceSearchResult findResource(String relative, Path preferredPackPath) throws IOException {
        if (relative == null || relative.isBlank()) {
            return null;
        }
        String normalized = normalize(relative).replaceFirst("^/+", "");
        String preferredKey = preferredPackPath == null ? "" : preferredPackPath.toAbsolutePath().normalize().toString();
        String cacheKey = preferredKey + "|" + normalized;
        ResourceSearchResult cached = RESOURCE_SEARCH_CACHE.get(cacheKey);
        if (cached != null) {
            logModelLoadDetail("resource-cache", "relative={} preferredPack={} hit={} resolvedPack={} filePath={} zipEntry={}",
                normalized, preferredPackPath, cached != MISSING_RESOURCE, cached.packPath(), cached.filePath(), cached.zipEntryName());
            return cached == MISSING_RESOURCE ? null : cached;
        }
        LinkedHashSet<Path> candidates = new LinkedHashSet<>();
        if (preferredPackPath != null) {
            candidates.add(preferredPackPath.toAbsolutePath().normalize());
        }
        candidates.addAll(getSharedPackCandidates());
        // ★original same path original ModelPackManager.getResour…
        for (Path candidate : candidates) {
            logModelLoadDetail("resource-scan", "relative={} candidatePack={}", normalized, candidate);
            ResourceSearchResult found = findResourceInPack(candidate, normalized);
            if (found != null) {
                logModelLoadDetail("resource-hit", "relative={} candidatePack={} filePath={} zipEntry={}",
                    normalized, candidate, found.filePath(), found.zipEntryName());
                RESOURCE_SEARCH_CACHE.put(cacheKey, found);
                return found;
            }
        }

        logModelLoadDetail("resource-miss", "relative={} preferredPack={} searchedPacks={}", normalized, preferredPackPath, candidates);
        RESOURCE_SEARCH_CACHE.put(cacheKey, MISSING_RESOURCE);
        return null;
    }

    private static ResourceSearchResult findResourceInPack(Path packPath, String relative) throws IOException {
        if (packPath == null || relative == null || relative.isBlank() || !Files.exists(packPath)) {
            return null;
        }
        if (Files.isDirectory(packPath)) {
            Path file = resolveFilePathInPack(packPath, relative);
            return file != null ? new ResourceSearchResult(packPath, file, null) : null;
        }
        try (ZipFile zip = new ZipFile(packPath.toFile())) {
            ZipEntry entry = findEntry(zip, relative);
            return entry != null ? new ResourceSearchResult(packPath, null, entry.getName()) : null;
        } catch (IOException e) {
            return null;
        }
    }

    private static List<Path> getSharedPackCandidates() {
        List<Path> cached = sharedPackCandidates;
        if (cached != null) {
            return cached;
        }
        synchronized (MqoModelLoader.class) {
            if (sharedPackCandidates != null) {
                return sharedPackCandidates;
            }
            LinkedHashSet<Path> candidates = new LinkedHashSet<>();
            try {
                Path gameDir = Minecraft.getInstance().gameDirectory.toPath();
                addPackCandidates(candidates, gameDir);
                addPackCandidates(candidates, gameDir.resolve("mods"));
                addPackCandidates(candidates, gameDir.resolve("mods").resolve("modelpacks"));
                addPackCandidates(candidates, gameDir.resolve("content"));
                addPackCandidates(candidates, gameDir.resolve("vehicle_packs"));
                addPackCandidates(candidates, com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get());
                Path configDir = gameDir.resolve("config").resolve("realtrainmodunofficial");
                addPackCandidates(candidates, configDir);
                addPackCandidates(candidates, configDir.resolve("packs"));
                addPackCandidates(candidates, configDir.resolve("vehicle_packs"));
                addPackCandidates(candidates, configDir.resolve("rail_packs"));
                addPackCandidates(candidates, configDir.resolve("bundled_pack_cache"));
                try {
                    Path modJar = com.portofino.realtrainmodunofficial.BundledPackStore.getModJarPath();
                    if (modJar != null) {
                        candidates.add(modJar);
                    }
                } catch (Exception ignored) {}
            } catch (Exception e) {
                LOGGER.warn("Failed to build shared pack search list", e);
            }
            sharedPackCandidates = List.copyOf(candidates);
            return sharedPackCandidates;
        }
    }

    private static void addPackCandidates(LinkedHashSet<Path> candidates, Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return;
        }
        try (var stream = Files.list(dir)) {
            stream.forEach(path -> {
                try {
                    if (Files.isDirectory(path) || isSupportedArchive(path)) {
                        candidates.add(path.toAbsolutePath().normalize());
                    }
                } catch (Exception ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }

    private static boolean isSupportedArchive(Path path) {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return fileName.endsWith(".zip") || fileName.endsWith(".jar");
    }

    private static String readText(ResourceSearchResult resource) throws IOException {
        if (resource.filePath() != null) {
            return PackTextDecoder.readText(resource.filePath());
        }
        try (ZipFile zip = new ZipFile(resource.packPath().toFile())) {
            ZipEntry entry = zip.getEntry(resource.zipEntryName());
            if (entry == null) {
                throw new IOException("Missing zip entry: " + resource.zipEntryName());
            }
            try (InputStream in = zip.getInputStream(entry)) {
                return PackTextDecoder.readText(in);
            }
        }
    }

    private static String readCompressedMqo(ResourceSearchResult resource) throws IOException {
        if (resource.filePath() != null) {
            return readCompressedMqo(resource.filePath());
        }
        try (ZipFile zip = new ZipFile(resource.packPath().toFile())) {
            ZipEntry entry = zip.getEntry(resource.zipEntryName());
            if (entry == null) {
                throw new IOException("Missing zip entry: " + resource.zipEntryName());
            }
            try (InputStream in = zip.getInputStream(entry)) {
                return readCompressedMqo(in);
            }
        }
    }

    private static InputStream openResource(ResourceSearchResult resource) throws IOException {
        if (resource == null) {
            return null;
        }
        if (resource.filePath() != null) {
            return Files.newInputStream(resource.filePath());
        }
        ZipFile zip = new ZipFile(resource.packPath().toFile());
        ZipEntry entry = zip.getEntry(resource.zipEntryName());
        if (entry == null) {
            zip.close();
            return null;
        }
        InputStream raw = zip.getInputStream(entry);
        return new java.io.FilterInputStream(raw) {
            @Override
            public void close() throws IOException {
                super.close();
                zip.close();
            }
        };
    }

    private static MqoModel bakeLowPrecision(String text,TextureOpener opener,Map<String,String> overrides,boolean smoothing) throws Exception {
        var graph=jp.ngt.ngtlib.renderer.model.ModelLoader.parse(text.getBytes(java.nio.charset.StandardCharsets.UTF_8),"precision.mqo",jp.ngt.ngtlib.renderer.model.VecAccuracy.LOW,4);
        List<String> names=new ArrayList<>(),paths=new ArrayList<>();
        jp.ngt.ngtlib.renderer.model.MqoReader.read(text,new jp.ngt.ngtlib.renderer.model.MqoReader.Handler() {
            public void material(int index,String name,String texture,float r,float g,float b,float a) {names.add(name);paths.add(texture);}
        });
        return bakePrecisionGraph(graph,names,paths,opener,overrides,smoothing);
    }
    private static MqoModel bakeObjPrecision(String text,String filename,TextureOpener opener,Map<String,String> overrides,boolean smoothing,jp.ngt.ngtlib.renderer.model.VecAccuracy accuracy) throws Exception {
        byte[] material=null;String companion=filename.substring(0,filename.length()-4)+".mtl";
        try(var stream=opener.open(companion)) {if(stream!=null)material=stream.readAllBytes();} catch(java.io.IOException missingMaterial) { /* Original OBJ loading permits a missing sidecar. */ }
        var streams=new InputStream[]{new ByteArrayInputStream(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)),material==null?null:new ByteArrayInputStream(material)};
        var graph=jp.ngt.ngtlib.renderer.model.ModelLoader.loadModel(streams,filename,accuracy);
        List<String> names=new ArrayList<>(graph.materials.keySet());names.sort(java.util.Comparator.comparingInt(name->graph.materials.get(name).id&255));
        List<String> paths=new ArrayList<>(java.util.Collections.nCopies(names.size(),null));
        return bakePrecisionGraph(graph,names,paths,opener,overrides,smoothing);
    }
    private static MqoModel bakePrecisionGraph(jp.ngt.ngtlib.renderer.model.PolygonModel graph,List<String> names,List<String> paths,TextureOpener opener,Map<String,String> overrides,boolean smoothing) throws Exception {
        Map<String,BatchBuilder> builders=new LinkedHashMap<>();
        for(var group:graph.groupObjects)for(var face:group.faces) {
            int id=face.materialId & 255;var texture=resolveTexture((byte)id,names,paths,overrides,opener);
            var coords=face.getTextureCoordinates();float[] uv=new float[coords.length*2];float y=0;
            for(int i=0;i<coords.length;i++) {if(coords[i]!=null) {uv[i*2]=coords[i].getU();uv[i*2+1]=coords[i].getV();}y+=face.vertices[i].y;}
            boolean translucent=shouldTreatFaceAsTranslucent(texture,group.name,uv,coords.length,y/coords.length);
            String key=group.name+"|"+id+"|"+translucent;
            BatchBuilder builder=builders.get(key);
            if(builder==null) {
                builder=new BatchBuilder(builders.size(),group.name,texture.location,texture.emissiveTextures,id,translucent,group.smoothingAngle);
                builder.textureSourcePath=resolveTexturePath((byte)id,names,paths,overrides);
                builder.glassTranslucent=texture.hasGlassBand;builder.lightOptionDeclared=texture.lightOptionDeclared;
                builder.noSubTextures=texture.noSubTextures;builder.texHasTranslucentPixels=texture.hasAnyTranslucentPixel;
                builder.pass1Mask=texture.pass1Mask;builder.opaqueTexture=texture.opaqueLocation;builder.windowTexture=texture.windowLocation;
                builders.put(key,builder);
            }
            for(int i=0;i<face.vertices.length;i+=3)for(int k=0;k<4;k++) {
                int corner=i+Math.min(k,2);var v=face.vertices[corner];
                var n=smoothing?face.vertexNormals[corner]:face.faceNormal;
                builder.put(new Vec3(v.x,v.y,v.z),new Vector3f(n.x,n.y,n.z),uv[corner*2],uv[corner*2+1]);
            }
        }
        List<Batch> batches=new ArrayList<>();for(var builder:builders.values())batches.add(builder.bake());
        List<ResourceLocation> textures=new ArrayList<>();for(int i=0;i<names.size();i++)textures.add(resolveTexture((byte)i,names,paths,overrides,opener).location);
        return new MqoModel(batches,textures);
    }

    private static MqoModel bake(String mqoText, TextureOpener opener, Map<String, String> textureOverrides, boolean smoothing) throws Exception {
        // ★fixRTM cache: same MQO previous result (rendering )…
        String diskId = DiskCache.id(mqoText, textureOverrides, smoothing);
        MqoModel diskHit = DiskCache.load(diskId,
            path -> registerTextureFromZip(TextureBinding.parse(path), opener));
        if (diskHit != null) {
            return diskHit;
        }
        List<String> materialOrder = new ArrayList<>();
        List<String> materialTexPaths = new ArrayList<>();
        List<Float> materialAlphas = new ArrayList<>();
        List<float[]> materialColors = new ArrayList<>();
        List<Vec3> currentVerts = new ArrayList<>();
        // key = groupName + "|" + matKey so each object×mat…
        Map<String, BatchBuilder> byGroup = new LinkedHashMap<>();

        // ★MQO jp.ngt.ngtlib.renderer.model.MqoReade…
        final int[] mirrorType = {-1};
        final float[] facetAngle = {RTM_DEFAULT_SMOOTHING_ANGLE};
        final String[] groupName = {"default"};
        final Exception[] failure = new Exception[1];

        jp.ngt.ngtlib.renderer.model.MqoReader.read(mqoText, new jp.ngt.ngtlib.renderer.model.MqoReader.Handler() {
            @Override
            public void material(int index, String name, String texPath, float r, float g, float b, float a) {
                materialOrder.add(name);
                materialTexPaths.add(texPath);
                // Legacy behavior.
                materialAlphas.add(1.0F);
                materialColors.add(new float[]{1.0F, 1.0F, 1.0F});
            }

            @Override
            public void objectStart(String name) {
                mirrorType[0] = -1;
                facetAngle[0] = RTM_DEFAULT_SMOOTHING_ANGLE;
                groupName[0] = name == null || name.isEmpty() ? "default" : name;
            }

            @Override
            public void facet(float angle) {
                facetAngle[0] = angle;
            }

            @Override
            public void mirrorAxis(int axis) {
                // mirror_axis (1=X,2=Y,4=Z) check prevent
                mirrorType[0] = axis == 1 ? 0 : axis == 2 ? 1 : 2;
            }

            @Override
            public void verticesStart() {
                currentVerts.clear();
            }

            @Override
            public void vertex(float x, float y, float z) {
                currentVerts.add(new Vec3(x * 0.01F, y * 0.01F, z * 0.01F));
            }

            @Override
            public void face(int count, int materialId, int[] vertexIndices, float[] uvs) {
                if (failure[0] != null) {
                    return;
                }
                try {
                    addFace(count, materialId, vertexIndices, uvs, currentVerts, materialOrder, materialTexPaths,
                        materialAlphas, materialColors, textureOverrides, opener, mirrorType[0], groupName[0],
                        facetAngle[0], byGroup);
                } catch (Exception e) {
                    failure[0] = e;
                }
            }
        });
        if (failure[0] != null) {
            throw failure[0];
        }

        List<Batch> out = new ArrayList<>();
        applyObjectWideSmoothing(byGroup.values(), smoothing);
        for (BatchBuilder bb : byGroup.values()) {
            if (!bb.positions.isEmpty()) out.add(bb.bake());
        }
        List<ResourceLocation> materialTextures = new ArrayList<>(materialOrder.size());
        StringBuilder mapping = new StringBuilder();
        for (int i = 0; i < materialOrder.size(); i++) {
            materialTextures.add(resolveTexture((byte) i, materialOrder, materialTexPaths, textureOverrides, opener).location);
            // texture 1 model 1
            mapping.append(i == 0 ? "" : ", ")
                   .append(materialOrder.get(i)).append("->").append(resolveTexturePath(
                       (byte) i, materialOrder, materialTexPaths, textureOverrides));
        }
        LOGGER.debug("[RTMU] 材質→テクスチャ [{}]: {}", opener.getPackKey(), mapping);
        MqoModel result = new MqoModel(out, materialTextures);
        DiskCache.store(diskId, result);
        return result;
    }

    private static MqoModel bakeObj(String objText, TextureOpener opener, Map<String, String> textureOverrides, boolean smoothing) throws Exception {
        // ★fixRTM cache (.obj)
        String diskId = DiskCache.id(objText, textureOverrides, smoothing);
        MqoModel diskHit = DiskCache.load(diskId,
            path -> registerTextureFromZip(TextureBinding.parse(path), opener));
        if (diskHit != null) {
            return diskHit;
        }
        List<Vec3> vertices = new ArrayList<>();
        List<float[]> texCoords = new ArrayList<>();
        List<Vector3f> normals = new ArrayList<>();
        Map<String, String> materialTextures = new HashMap<>();
        Map<String, BatchBuilder> byGroup = new LinkedHashMap<>();
        String currentGroup = "default";
        String currentMaterial = "default";

        for (String raw : objText.split("\\R")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("mtllib ")) {
                materialTextures.putAll(loadObjMaterialLibrary(line.substring(7).trim(), opener));
                continue;
            }
            if (line.startsWith("o ") || line.startsWith("g ")) {
                String name = line.substring(2).trim();
                currentGroup = name.isBlank() ? "default" : name;
                continue;
            }
            if (line.startsWith("usemtl ")) {
                String name = line.substring(7).trim();
                currentMaterial = name.isBlank() ? "default" : name;
                continue;
            }
            if (line.startsWith("v ")) {
                String[] parts = line.substring(2).trim().split("\\s+");
                if (parts.length >= 3) {
                    vertices.add(new Vec3(
                        Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2])
                    ));
                }
                continue;
            }
            if (line.startsWith("vt ")) {
                String[] parts = line.substring(3).trim().split("\\s+");
                if (parts.length >= 2) {
                    texCoords.add(new float[]{
                        Float.parseFloat(parts[0]),
                        1.0F - Float.parseFloat(parts[1])
                    });
                }
                continue;
            }
            if (line.startsWith("vn ")) {
                String[] parts = line.substring(3).trim().split("\\s+");
                if (parts.length >= 3) {
                    Vector3f normal = new Vector3f(
                        Float.parseFloat(parts[0]),
                        Float.parseFloat(parts[1]),
                        Float.parseFloat(parts[2])
                    );
                    if (normal.lengthSquared() > 1.0E-8F) {
                        normal.normalize();
                    }
                    normals.add(normal);
                }
                continue;
            }
            if (!line.startsWith("f ")) {
                continue;
            }

            ObjFaceVertex[] faceVertices = parseObjFace(line.substring(2).trim(), vertices, texCoords, normals);
            if (faceVertices.length < 3) {
                continue;
            }

            TextureInfo textureInfo = resolveObjTexture(currentMaterial, materialTextures, textureOverrides, opener);
            float[] uvBounds = flattenUvs(faceVertices);
            float avgY = 0f;
            for (ObjFaceVertex fv : faceVertices) avgY += (float) fv.position().y;
            avgY /= faceVertices.length;
            boolean translucent = shouldTreatFaceAsTranslucent(textureInfo, currentGroup, uvBounds, faceVertices.length, avgY);
            int materialId = currentMaterial.hashCode() & 0x7FFFFFFF;
            String batchKey = currentGroup + "|" + currentMaterial + "|" + translucent;
            final String batchGroupName = currentGroup;
            BatchBuilder bb = byGroup.computeIfAbsent(batchKey,
                k -> new BatchBuilder(byGroup.size(), batchGroupName, textureInfo.location, textureInfo.emissiveTextures, materialId, translucent, 60.0F));
            bb.lightOptionDeclared |= textureInfo.lightOptionDeclared;
            bb.noSubTextures |= textureInfo.noSubTextures;
            if (bb.textureSourcePath == null) {
                bb.textureSourcePath = resolveObjTexturePath(currentMaterial, materialTextures, textureOverrides);
            }

            if (faceVertices.length == 4) {
                emitObjQuad(faceVertices[0], faceVertices[1], faceVertices[2], faceVertices[3], bb);
            } else {
                for (int i = 1; i < faceVertices.length - 1; i++) {
                    emitObjTri(faceVertices[0], faceVertices[i], faceVertices[i + 1], bb);
                }
            }
        }

        List<Batch> out = new ArrayList<>();
        LinkedHashSet<ResourceLocation> uniqueTextures = new LinkedHashSet<>();
        applyObjectWideSmoothing(byGroup.values(), smoothing);
        for (BatchBuilder bb : byGroup.values()) {
            if (!bb.positions.isEmpty()) {
                Batch batch = bb.bake();
                out.add(batch);
                uniqueTextures.add(batch.texture);
            }
        }
        MqoModel objResult = new MqoModel(out, new ArrayList<>(uniqueTextures));
        DiskCache.store(diskId, objResult);
        return objResult;
    }

    private static ObjFaceVertex[] parseObjFace(String faceSpec, List<Vec3> vertices, List<float[]> texCoords, List<Vector3f> normals) {
        String[] parts = faceSpec.split("\\s+");
        List<ObjFaceVertex> out = new ArrayList<>(parts.length);
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            String[] indices = part.split("/", -1);
            int vertexIndex = resolveObjIndex(indices.length > 0 ? indices[0] : "", vertices.size());
            if (vertexIndex < 0 || vertexIndex >= vertices.size()) {
                continue;
            }
            float u = 0.0F;
            float v = 0.0F;
            if (indices.length > 1 && !indices[1].isBlank()) {
                int texIndex = resolveObjIndex(indices[1], texCoords.size());
                if (texIndex >= 0 && texIndex < texCoords.size()) {
                    float[] uv = texCoords.get(texIndex);
                    u = uv[0];
                    v = uv[1];
                }
            }
            Vector3f normal = null;
            if (indices.length > 2 && !indices[2].isBlank()) {
                int normalIndex = resolveObjIndex(indices[2], normals.size());
                if (normalIndex >= 0 && normalIndex < normals.size()) {
                    normal = new Vector3f(normals.get(normalIndex));
                }
            }
            out.add(new ObjFaceVertex(vertices.get(vertexIndex), u, v, normal));
        }
        return out.toArray(ObjFaceVertex[]::new);
    }

    private static int resolveObjIndex(String token, int size) {
        if (token == null || token.isBlank()) {
            return -1;
        }
        int index = Integer.parseInt(token.trim());
        return index > 0 ? index - 1 : size + index;
    }

    private static float[] flattenUvs(ObjFaceVertex[] vertices) {
        float[] out = new float[vertices.length * 2];
        for (int i = 0; i < vertices.length; i++) {
            out[i * 2] = vertices[i].u();
            out[i * 2 + 1] = vertices[i].v();
        }
        return out;
    }

    private static void emitObjQuad(ObjFaceVertex v0, ObjFaceVertex v1, ObjFaceVertex v2, ObjFaceVertex v3, BatchBuilder bb) {
        Vector3f normal = chooseFaceNormal(v0, v1, v2, v3);
        putObjVertex(bb, v0, normal);
        putObjVertex(bb, v1, normal);
        putObjVertex(bb, v2, normal);
        putObjVertex(bb, v3, normal);
    }

    private static void emitObjTri(ObjFaceVertex v0, ObjFaceVertex v1, ObjFaceVertex v2, BatchBuilder bb) {
        Vector3f normal = chooseFaceNormal(v0, v1, v2, null);
        putObjVertex(bb, v0, normal);
        putObjVertex(bb, v1, normal);
        putObjVertex(bb, v2, normal);
        putObjVertex(bb, v2, normal);
    }

    private static void putObjVertex(BatchBuilder bb, ObjFaceVertex vertex, Vector3f fallbackNormal) {
        Vector3f normal = vertex.normal() != null ? new Vector3f(vertex.normal()) : new Vector3f(fallbackNormal);
        if (!FaceNormals.normalize(normal)) {
            normal.set(fallbackNormal);
            FaceNormals.normalize(normal);
        }
        bb.put(vertex.position(), normal, vertex.u(), vertex.v());
    }

    /** 0 (3 / ) check */
    private static boolean isUsableNormal(Vector3f n) {
        float max = Math.max(Math.abs(n.x), Math.max(Math.abs(n.y), Math.abs(n.z)));
        return max > 0.0F && Float.isFinite(max);
    }

    private static Vector3f chooseFaceNormal(ObjFaceVertex v0, ObjFaceVertex v1, ObjFaceVertex v2, ObjFaceVertex v3) {
        Vector3f supplied = averageSuppliedNormals(v0, v1, v2, v3);
        if (supplied != null) {
            return supplied;
        }
        Vector3f e1 = new Vector3f((float) (v1.position().x - v0.position().x), (float) (v1.position().y - v0.position().y), (float) (v1.position().z - v0.position().z));
        Vector3f e2 = new Vector3f((float) (v2.position().x - v0.position().x), (float) (v2.position().y - v0.position().y), (float) (v2.position().z - v0.position().z));
        Vector3f normal = e1.cross(e2);
        if (!isUsableNormal(normal) && v3 != null) {
            e2.set((float) (v3.position().x - v0.position().x), (float) (v3.position().y - v0.position().y), (float) (v3.position().z - v0.position().z));
            normal = e1.cross(e2);
        }
        FaceNormals.normalize(normal);
        return normal;
    }

    private static Vector3f averageSuppliedNormals(ObjFaceVertex... vertices) {
        Vector3f sum = new Vector3f();
        int count = 0;
        for (ObjFaceVertex vertex : vertices) {
            if (vertex != null && vertex.normal() != null) {
                sum.add(vertex.normal());
                count++;
            }
        }
        if (count == 0 || sum.lengthSquared() <= 1.0E-8F) {
            return null;
        }
        sum.normalize();
        return sum;
    }

    /** OBJ → texture path (resolveObjTexture same ) */
    private static String resolveObjTexturePath(String materialName, Map<String, String> materialTextures,
                                                Map<String, String> textureOverrides) {
        return jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.resolve(materialName, textureOverrides);
    }

    private static TextureInfo resolveObjTexture(String materialName, Map<String, String> materialTextures,
                                                 Map<String, String> textureOverrides, TextureOpener opener) throws Exception {
        String path = resolveObjTexturePath(materialName, materialTextures, textureOverrides);
        if (path == null) return new TextureInfo(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation(), new ResourceLocation[0], false);
        TextureBinding binding = TextureBinding.parse(path);
        String cacheKey = opener.getPackKey() + "|" + binding.cacheKey();
        logModelLoadDetail("texture-resolve-obj", "materialName={} resolvedPath={} cacheKey={}", materialName, path, cacheKey);
        return TEXTURE_INFO_CACHE.computeIfAbsent(cacheKey, k -> registerTextureFromZip(binding, opener));
    }

    private static Map<String, String> loadObjMaterialLibrary(String materialFile, TextureOpener opener) {
        Map<String, String> materials = new HashMap<>();
        if (materialFile == null || materialFile.isBlank()) {
            return materials;
        }
        try (InputStream input = opener.open(materialFile)) {
            if (input == null) {
                return materials;
            }
            String current = null;
            for (String raw : PackTextDecoder.readText(input).split("\\R")) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("newmtl ")) {
                    current = line.substring(7).trim();
                    continue;
                }
                if (current == null) {
                    continue;
                }
                if (line.startsWith("map_Kd ")) {
                    materials.put(current, line.substring(7).trim());
                } else if (line.startsWith("map_d ")) {
                    materials.putIfAbsent(current, line.substring(6).trim() + TEXTURE_META_SEPARATOR + "alphablend");
                }
            }
        } catch (Exception ignored) {
        }
        return materials;
    }

    private record ObjFaceVertex(Vec3 position, float u, float v, Vector3f normal) {
    }


    /** 1 jp.ngt.ngtlib.renderer.model.… */
    private static void addFace(
        int vertexCount,
        int materialId,
        int[] vidx,
        float[] uvs,
        List<Vec3> verts,
        List<String> materialOrder,
        List<String> materialTexPaths,
        List<Float> materialAlphas,
        List<float[]> materialColors,
        Map<String, String> textureOverrides,
        TextureOpener opener,
        int mirrorType,
        String groupName,
        float facetAngle,
        Map<String, BatchBuilder> byGroup
    ) throws Exception {
        if (vertexCount < 3 || vidx == null) return;
        byte matId = (byte) materialId;
        TextureInfo textureInfo = resolveTexture(matId, materialOrder, materialTexPaths, textureOverrides, opener);
        float matAlpha = (matId & 0xFF) < materialAlphas.size() ? materialAlphas.get(matId & 0xFF) : 1.0F;
        int matKey = matId & 0xFF;
        if (uvs != null && uvs.length < vertexCount * 2) uvs = null;
        float avgY = 0f;
        float faceMinY = Float.MAX_VALUE, faceMaxY = -Float.MAX_VALUE;
        {
            int cnt = Math.min(vertexCount, vidx.length);
            for (int i = 0; i < cnt; i++) {
                try {
                    float vy = (float) verts.get(vidx[i]).y;
                    avgY += vy;
                    if (vy < faceMinY) faceMinY = vy;
                    if (vy > faceMaxY) faceMaxY = vy;
                } catch (Exception ignored) {}
            }
            if (cnt > 0) avgY /= cnt;
        }
        // material col a<1 = translucent
        boolean translucent = matAlpha < 0.99F
            || shouldTreatFaceAsTranslucent(textureInfo, groupName, uvs, vertexCount, avgY);
        String batchKey = groupName + "|" + matKey + "|" + translucent;
        int batchOrder = byGroup.size();
        float baseAlpha = matAlpha;
        float[] matColor = matKey < materialColors.size() ? materialColors.get(matKey) : null;
        final float colR = matColor != null ? matColor[0] : 1.0F;
        final float colG = matColor != null ? matColor[1] : 1.0F;
        final float colB = matColor != null ? matColor[2] : 1.0F;
        BatchBuilder bb = byGroup.computeIfAbsent(batchKey, k -> {
            BatchBuilder b = new BatchBuilder(batchOrder, groupName, textureInfo.location, textureInfo.emissiveTextures, matKey, translucent, facetAngle);
            // cache texture register path
            b.textureSourcePath = resolveTexturePath(matId, materialOrder, materialTexPaths, textureOverrides);
            b.baseAlpha = baseAlpha;
            b.baseColorR = colR;
            b.baseColorG = colG;
            b.baseColorB = colB;
            b.glassTranslucent = textureInfo.hasGlassBand;
            b.lightOptionDeclared = textureInfo.lightOptionDeclared;
            b.noSubTextures = textureInfo.noSubTextures;
            b.texHasTranslucentPixels = textureInfo.hasAnyTranslucentPixel;
            b.pass1Mask = textureInfo.pass1Mask;
            b.opaqueTexture = textureInfo.opaqueLocation;
            b.windowTexture = textureInfo.windowLocation;
            return b;
        });

        addPolygonFan(verts, vidx, uvs, vertexCount, bb, mirrorType);
    }



    private static void addQuad(List<Vec3> verts, int[] vidx, float[] uvs, byte matId, BatchBuilder bb, int mirrorType) {
        int[] ix = new int[4];
        for (int i = 0; i < 4; i++) ix[i] = vidx[i];
        Vec3[] p = new Vec3[4];
        float[] u = new float[4];
        float[] v = new float[4];
        for (int i = 0; i < 4; i++) {
            int si = 3 - i;
            p[si] = verts.get(ix[i]);
            if (uvs != null) {
                u[si] = uvs[i * 2];
                v[si] = uvs[i * 2 + 1];
            }
        }
        emitQuad(p[0], p[1], p[2], p[3], u[0], v[0], u[1], v[1], u[2], v[2], u[3], v[3], bb, mirrorType);
    }

    private static void emitQuad(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3,
                                  float u0, float v0, float u1, float v1,
                                  float u2, float v2, float u3, float v3,
                                  BatchBuilder bb, int mirrorType) {
        Vector3f e1 = new Vector3f((float) (p1.x - p0.x), (float) (p1.y - p0.y), (float) (p1.z - p0.z));
        Vector3f e2 = new Vector3f((float) (p2.x - p0.x), (float) (p2.y - p0.y), (float) (p2.z - p0.z));
        Vector3f n = e1.cross(e2);
        // ★ |n|^2 1e-10 value …
        if(bb.currentFaceNormal!=null)n.set(bb.currentFaceNormal);else FaceNormals.normalize(n);
        bb.sourceQuads.set(bb.positions.size()/32);
        bb.put(p0, n, u0, v0);
        bb.put(p1, n, u1, v1);
        bb.put(p2, n, u2, v2);
        bb.put(p3, n, u3, v3);
        if (mirrorType >= 0 && mirrorType <= 2) {
            Vec3 mp0 = mirror(p0, mirrorType);
            Vec3 mp3 = mirror(p3, mirrorType);
            Vec3 mp2 = mirror(p2, mirrorType);
            Vec3 mp1 = mirror(p1, mirrorType);
                Vector3f mn = mirrorN(n, mirrorType);
            bb.sourceQuads.set(bb.positions.size()/32);
            bb.put(mp0, mn, u0, v0);
            bb.put(mp3, mn, u3, v3);
            bb.put(mp2, mn, u2, v2);
            bb.put(mp1, mn, u1, v1);
        }
    }

    private static void addPolygonFan(List<Vec3> verts, int[] vidx, float[] uvs, int vertexCount, BatchBuilder bb, int mirrorType) {
        int[] order = jp.ngt.ngtlib.renderer.model.LegacyPolygon.triangleIndices(vertexCount);
        float[] triangles = new float[order.length * 3];
        for (int i = 0; i < order.length; i++) {
            Vec3 vertex = verts.get(vidx[order[i]]);
            triangles[i * 3] = (float) vertex.x;
            triangles[i * 3 + 1] = (float) vertex.y;
            triangles[i * 3 + 2] = (float) vertex.z;
        }
        float[] normal = jp.ngt.ngtlib.renderer.model.LegacyPolygon.faceNormal(triangles);
        bb.currentFaceNormal = new Vector3f(normal[0], normal[1], normal[2]);
        bb.currentLogicalFace = new Object();
        bb.currentMirrorFace = new Object();
        try {
            if(vertexCount==4) {
                int a=0,b=3,c=2,d=1;
                emitQuad(verts.get(vidx[a]),verts.get(vidx[b]),verts.get(vidx[c]),verts.get(vidx[d]),
                    uvs==null?0:uvs[a*2],uvs==null?0:uvs[a*2+1],uvs==null?0:uvs[b*2],uvs==null?0:uvs[b*2+1],
                    uvs==null?0:uvs[c*2],uvs==null?0:uvs[c*2+1],uvs==null?0:uvs[d*2],uvs==null?0:uvs[d*2+1],bb,mirrorType);
                return;
            }
            for (int i = 0; i < order.length; i += 3) {
                int a = order[i], b = order[i + 1], c = order[i + 2];
                emitTri(verts.get(vidx[a]), verts.get(vidx[b]), verts.get(vidx[c]),
                        uvs == null ? 0 : uvs[a * 2], uvs == null ? 0 : uvs[a * 2 + 1],
                        uvs == null ? 0 : uvs[b * 2], uvs == null ? 0 : uvs[b * 2 + 1],
                        uvs == null ? 0 : uvs[c * 2], uvs == null ? 0 : uvs[c * 2 + 1], bb, -1);
            }
            if(mirrorType>=0 && mirrorType<=2) {
                // Face.getMirror reverses the complete source face,…
                bb.currentLogicalFace=bb.currentMirrorFace;
                bb.currentFaceNormal=mirrorN(bb.currentFaceNormal,mirrorType);
                for(int i=0;i<order.length;i+=3) {
                    int a=order[i==0?0:order.length-i];
                    int b=order[order.length-i-1],c=order[order.length-i-2];
                    emitTri(mirror(verts.get(vidx[a]),mirrorType),mirror(verts.get(vidx[b]),mirrorType),
                            mirror(verts.get(vidx[c]),mirrorType),
                            uvs==null?0:uvs[a*2],uvs==null?0:uvs[a*2+1],
                            uvs==null?0:uvs[b*2],uvs==null?0:uvs[b*2+1],
                            uvs==null?0:uvs[c*2],uvs==null?0:uvs[c*2+1],bb,-1);
                }
            }
        } finally {
            bb.currentFaceNormal = null;
            bb.currentLogicalFace = null;
            bb.currentMirrorFace = null;
        }
    }

    private static void emitTri(Vec3 p0, Vec3 p1, Vec3 p2, float u0, float v0, float u1, float v1, float u2, float v2, BatchBuilder bb, int mirrorType) {
        Vector3f e1 = new Vector3f((float) (p1.x - p0.x), (float) (p1.y - p0.y), (float) (p1.z - p0.z));
        Vector3f e2 = new Vector3f((float) (p2.x - p0.x), (float) (p2.y - p0.y), (float) (p2.z - p0.z));
        Vector3f n = e1.cross(e2);
        // ★ |n|^2 1e-10 value …
        if (bb.currentFaceNormal != null) n.set(bb.currentFaceNormal);
        else FaceNormals.normalize(n);
        if (bb.currentLogicalFace != null) bb.logicalFaces.put(bb.positions.size() / 32, bb.currentLogicalFace);
        // QUADSmode 4vertex/ required → 3vertex (v0,v1,v2…
        bb.put(p0, n, u0, v0);
        bb.put(p1, n, u1, v1);
        bb.put(p2, n, u2, v2);
        bb.put(p2, n, u2, v2);
        if (mirrorType >= 0 && mirrorType <= 2) {
            Vec3 mp0 = mirror(p0, mirrorType);
            Vec3 mp2 = mirror(p2, mirrorType);
            Vec3 mp1 = mirror(p1, mirrorType);
                if (bb.currentMirrorFace != null) bb.logicalFaces.put(bb.positions.size() / 32, bb.currentMirrorFace);
            Vector3f mn = mirrorN(n, mirrorType);
            bb.put(mp0, mn, u0, v0);
            bb.put(mp2, mn, u2, v2);
            bb.put(mp1, mn, u1, v1);
            bb.put(mp1, mn, u1, v1);
        }
    }

    private static Vec3 mirror(Vec3 p, int type) {
        float x = (float) p.x;
        float y = (float) p.y;
        float z = (float) p.z;
        float[] m = switch (type) {
            case 0 -> new float[]{-1, 1, 1};
            case 1 -> new float[]{1, -1, 1};
            default -> new float[]{1, 1, -1};
        };
        return new Vec3(x * m[0], y * m[1], z * m[2]);
    }

    private static Vector3f mirrorN(Vector3f n, int type) {
        float[] m = switch (type) {
            case 0 -> new float[]{-1, 1, 1};
            case 1 -> new float[]{1, -1, 1};
            default -> new float[]{1, 1, -1};
        };
        Vector3f o = new Vector3f(n.x * m[0], n.y * m[1], n.z * m[2]);
        FaceNormals.normalize(o);
        return o;
    }

    private static boolean isFaceOnMirrorPlane(Vec3[] points, int mirrorType) {
        if (mirrorType < 0 || mirrorType > 2) return false;
        double epsilon = 1.0e-5;
        for (Vec3 p : points) {
            double value = mirrorType == 0 ? p.x : mirrorType == 1 ? p.y : p.z;
            if (Math.abs(value) > epsilon) {
                return false;
            }
        }
        return true;
    }



    private static String matchGroup(Pattern pat, String line) {
        Matcher mm = pat.matcher(line);
        return mm.find() ? mm.group(1) : null;
    }

    /** #resolveTexture sameorder path (log for load ) */
    private static String resolveTexturePath(byte matId, List<String> materialOrder, List<String> materialTexPaths,
                                             Map<String, String> overrides) {
        int index = matId & 255;
        String name = index < materialOrder.size() ? materialOrder.get(index) : null;
        return jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.resolve(name, overrides);
    }

    private static TextureInfo resolveTexture(byte matId, List<String> materialOrder, List<String> materialTexPaths, Map<String, String> overrides, TextureOpener opener) throws Exception {
        int idx = matId & 255;
        String matName = idx < materialOrder.size() ? materialOrder.get(idx) : null;
        String path = resolveTexturePath(matId, materialOrder, materialTexPaths, overrides);
        if (path == null) {
            org.slf4j.LoggerFactory.getLogger(MqoModelLoader.class).warn("No configured texture for material {} (index {})", matName, idx);
            return new TextureInfo(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation(), new ResourceLocation[0], false);
        }
        final String resolvedPath = path;
        final String resolvedMatName = matName;
        TextureBinding binding = TextureBinding.parse(resolvedPath);
        String cacheKey = opener.getPackKey() + "|" + binding.cacheKey();
        return TEXTURE_INFO_CACHE.computeIfAbsent(cacheKey, k -> {
            logModelLoadDetail("texture-resolve-mqo", "matId={} matName={} resolvedPath={}", matId, resolvedMatName, resolvedPath);
            return registerTextureFromZip(binding, opener);
        });
    }

    // ★loadScriptForModel

    private static ScriptEngine loadStandaloneScript(Path packPath, String scriptPath, String modelName) {
        if (packPath == null) {
            return null;
        }
        String source = loadStandaloneScriptSource(packPath, scriptPath);
        if (source == null || source.isBlank()) {
            return null;
        }
        return TrainScriptSystem.loadStandaloneScript(scriptPath, source, modelName);
    }

    private static String loadStandaloneScriptSource(Path packPath, String scriptPath) {
        if (packPath == null) {
            return null;
        }
        String normalized = normalizeScriptPath(scriptPath);
        String leaf = normalized.contains("/") ? normalized.substring(normalized.lastIndexOf('/') + 1) : normalized;
        boolean hasExplicitPath = !normalized.isBlank();

        try {
            if (hasExplicitPath) {
                String legacyScript = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScript(normalized);
                if (legacyScript == null || legacyScript.isBlank()) {
                    legacyScript = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScript(leaf);
                }
                if (legacyScript != null && !legacyScript.isBlank()) {
                    return legacyScript;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            if (Files.isDirectory(packPath)) {
                Path scriptFile = null;
                if (hasExplicitPath) {
                    scriptFile = resolveFilePathInPack(packPath, normalized);
                    if (scriptFile == null) {
                        scriptFile = resolveFilePathInPack(packPath, leaf);
                    }
                }
                if (scriptFile != null && Files.exists(scriptFile)) {
                    String script = PackTextDecoder.readText(scriptFile);
                    script = preprocessScriptIncludesForDirectory(scriptFile, rootDirectory(packPath));
                    return script;
                }
                if (hasExplicitPath) {
                    ResourceSearchResult external = findResource(normalized, packPath);
                    if (external != null) {
                        return readText(external);
                    }
                }
            } else {
                try (ZipFile zf = new ZipFile(packPath.toFile())) {
                    ZipEntry entry = null;
                    if (hasExplicitPath) {
                        entry = findEntry(zf, normalized);
                        if (entry == null && !leaf.isBlank()) {
                            entry = findEntry(zf, leaf);
                        }
                    }
                    if (entry != null) {
                        try (InputStream in = zf.getInputStream(entry)) {
                            String script = PackTextDecoder.readText(in);
                            script = preprocessScriptIncludesForZip(zf, entry.getName(), script);
                            return script;
                        }
                    }
                    if (hasExplicitPath) {
                        ResourceSearchResult external = findResource(normalized, packPath);
                        if (external != null) {
                            return readText(external);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to load standalone script {} from {}", scriptPath, com.portofino.realtrainmodunofficial.util.LogPaths.safe(packPath), e);
        }
        return null;
    }


    private static Path rootDirectory(Path packPath) {
        if (packPath == null) {
            return null;
        }
        return Files.isDirectory(packPath) ? packPath : packPath.getParent();
    }

    private static String preprocessScriptIncludesForDirectory(Path scriptFile, Path root) {
        try {
            return preprocessScriptIncludes(
                PackTextDecoder.readText(scriptFile),
                normalize(scriptFile.toString()),
                includePath -> resolveIncludeFromDirectory(scriptFile, root, includePath)
            );
        } catch (Exception e) {
            return safeRead(scriptFile);
        }
    }

    private static String safeRead(Path path) {
        try {
            return PackTextDecoder.readText(path);
        } catch (IOException e) {
            return "";
        }
    }

    private static String preprocessScriptIncludesForZip(ZipFile zipFile, String entryName, String content) {
        return preprocessScriptIncludes(content, normalize(entryName), includePath -> resolveIncludeFromZip(zipFile, entryName, includePath));
    }

    private static String preprocessScriptIncludes(String content, String scriptIdentifier, IncludeResolver resolver) {
        return preprocessScriptIncludes(content, scriptIdentifier, resolver, new HashSet<>());
    }

    private static final Pattern INCLUDE_DIRECTIVE =
            Pattern.compile("(?m)^\\s*//\\s*include\\s*<([^>]+)>\\s*$");

    /** include singlepath decompress */
    private static String preprocessScriptIncludes(String content, String scriptIdentifier, IncludeResolver resolver, Set<String> visiting) {
        if (content == null || content.isBlank()) {
            return content;
        }
        if (!visiting.add(scriptIdentifier)) {
            // : inner decompress ( )
            return "";
        }
        try {
            Matcher matcher = INCLUDE_DIRECTIVE.matcher(content);
            StringBuilder sb = new StringBuilder(content.length());
            while (matcher.find()) {
                String includeTarget = matcher.group(1).trim();
                String replacement = "";
                try {
                    IncludeSource includeSource = resolver.resolve(includeTarget);
                    if (includeSource != null && includeSource.content() != null) {
                        replacement = preprocessScriptIncludes(includeSource.content(), includeSource.identifier(), resolver, visiting);
                    }
                } catch (Exception e) {
                    LOGGER.warn("Failed to resolve include '{}' in {}", includeTarget, scriptIdentifier, e);
                }
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement == null ? "" : replacement));
            }
            matcher.appendTail(sb);
            return sb.toString();
        } finally {
            visiting.remove(scriptIdentifier);
        }
    }

    private static IncludeSource resolveIncludeFromDirectory(Path scriptFile, Path root, String includePath) throws IOException {
        String normalizedInclude = normalize(includePath);
        Path parent = scriptFile.getParent();

        if (parent != null) {
            Path relative = parent.resolve(normalizedInclude).normalize();
            if (Files.exists(relative) && Files.isRegularFile(relative)) {
                return new IncludeSource(normalize(relative.toString()), PackTextDecoder.readText(relative));
            }
        }

        if (root != null) {
            Path rootResolved = root.resolve(normalizedInclude).normalize();
            if (Files.exists(rootResolved) && Files.isRegularFile(rootResolved)) {
                return new IncludeSource(normalize(rootResolved.toString()), PackTextDecoder.readText(rootResolved));
            }
            Path found = resolveFilePathInPack(root, normalizedInclude);
            if (found != null) {
                return new IncludeSource(normalize(found.toString()), PackTextDecoder.readText(found));
            }
            // assets/<namespace>/ from (RTM //include as…
            try {
                String rel = normalize(root.relativize(scriptFile).toString());
                String assetsRoot = assetsNamespaceRoot(rel);
                if (!assetsRoot.isEmpty()) {
                    Path p = root.resolve(assetsRoot + normalizedInclude).normalize();
                    if (Files.exists(p) && Files.isRegularFile(p)) {
                        return new IncludeSource(normalize(p.toString()), PackTextDecoder.readText(p));
                    }
                }
            } catch (Exception ignored) {
            }
        }

        return null;
    }

    private static IncludeSource resolveIncludeFromZip(ZipFile zipFile, String currentEntryName, String includePath) throws IOException {
        String normalizedInclude = normalize(includePath);
        String current = normalize(currentEntryName);
        String parent = "";
        int slash = current.lastIndexOf('/');
        if (slash >= 0) {
            parent = current.substring(0, slash + 1);
        }

        ZipEntry relative = findEntry(zipFile, parent + normalizedInclude);
        if (relative == null) {
            relative = findEntry(zipFile, normalizedInclude);
        }
        if (relative == null) {
            // / path from assets from
            String assetsRoot = assetsNamespaceRoot(current);
            if (!assetsRoot.isEmpty()) {
                relative = findEntry(zipFile, assetsRoot + normalizedInclude);
            }
        }
        if (relative == null) {
            return null;
        }

        try (InputStream in = zipFile.getInputStream(relative)) {
            return new IncludeSource(normalize(relative.getName()), PackTextDecoder.readText(in));
        }
    }

    private static String normalize(String path) {
        return path == null ? "" : path.replace('\\', '/');
    }

    /** "assets/minecraft/scripts/..." → "assets/minecraf… */
    private static String assetsNamespaceRoot(String entryName) {
        String n = normalize(entryName);
        if (!n.startsWith("assets/")) return "";
        int second = n.indexOf('/', "assets/".length());
        return second >= 0 ? n.substring(0, second + 1) : "";
    }

    @FunctionalInterface
    private interface IncludeResolver {
        IncludeSource resolve(String includePath) throws Exception;
    }

    private record IncludeSource(String identifier, String content) {}


    private static ZipEntry findFallbackScriptEntry(ZipFile zf) {
        if (zf == null) return null;
        ZipEntry fallback = null;
        java.util.Enumeration<? extends ZipEntry> entries = zf.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            if (entry.isDirectory()) continue;
            String name = entry.getName().replace('\\', '/');
            if (!(name.toLowerCase(Locale.ROOT).contains("/scripts/") && name.toLowerCase(Locale.ROOT).endsWith(".js"))) continue;
            if (fallback != null) {
                return null;
            }
            fallback = entry;
        }
        return fallback;
    }

    private static final int PASS1_MASK_RES = 128;

    /** down for 2x2 texture(setShaderColor color ) */
    private static volatile ResourceLocation whiteTextureLoc;

    private static ResourceLocation getCapWhiteTexture() {
        ResourceLocation loc = whiteTextureLoc;
        if (loc != null) return loc;
        com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(2, 2, false);
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 2; x++) {
                img.setPixelRGBA(x, y, 0xFFFFFFFF);
            }
        }
        loc = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "dynamic/white");
        com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(loc, img);
        whiteTextureLoc = loc;
        return loc;
    }

    /** TextureManager register rendering outer from rendering */
    private static String textureResourceId(String key) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(key.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static com.portofino.realtrainmodunofficial.client.render.LegacyTextureSampling textureSampling(String path,TextureOpener opener) {
        try (InputStream metadata=opener.open(path+".mcmeta")) {
            return com.portofino.realtrainmodunofficial.client.render.LegacyTextureSampling.read(metadata);
        } catch (Exception malformed) {
            LOGGER.warn("Invalid texture metadata for {}: {}",path,malformed.toString());
            return com.portofino.realtrainmodunofficial.client.render.LegacyTextureSampling.DEFAULT;
        }
    }

    private record AlphaScanResult(boolean partialAlpha, boolean glassBand, boolean anyTranslucent, java.util.BitSet pass1Mask) {}

    private static AlphaScanResult scanTextureAlpha(com.mojang.blaze3d.platform.NativeImage img, boolean needPass1Mask) {
        boolean partialAlpha = false, glassBand = false, anyTranslucent = false;
        java.util.BitSet mask = null;
        try {
            if (img.format() != com.mojang.blaze3d.platform.NativeImage.Format.RGBA) {
                return new AlphaScanResult(false, false, false, null);
            }
            int w = img.getWidth(), h = img.getHeight();
            if (w <= 0 || h <= 0) {
                return new AlphaScanResult(false, false, false, null);
            }
            int stepX = Math.max(1, w / 128);
            int stepY = Math.max(1, h / 128);
            int sampled = 0, partial = 0, band = 0;
            if (needPass1Mask) {
                mask = new java.util.BitSet(PASS1_MASK_RES * PASS1_MASK_RES);
                for (int y = 0; y < h; y++) {
                    boolean sampleY = (y % stepY) == 0;
                    int my0 = y * PASS1_MASK_RES / h;
                    int my1 = Math.min(PASS1_MASK_RES - 1, ((y + 1) * PASS1_MASK_RES - 1) / h);
                    for (int x = 0; x < w; x++) {
                        int a = (img.getPixelRGBA(x, y) >>> 24) & 0xFF;
                        if (sampleY && (x % stepX) == 0) {
                            sampled++;
                            if (a >= 8 && a <= 247) partial++;
                            if (a >= 32 && a <= 224) band++;
                        }
                        if (a > 0x00 && a < 0xFF) {
                            if (a < 0xF0) anyTranslucent = true;
                            int mx0 = x * PASS1_MASK_RES / w;
                            int mx1 = Math.min(PASS1_MASK_RES - 1, ((x + 1) * PASS1_MASK_RES - 1) / w);
                            for (int my = my0; my <= my1; my++) {
                                int row = my * PASS1_MASK_RES;
                                for (int mx = mx0; mx <= mx1; mx++) {
                                    mask.set(row + mx);
                                }
                            }
                        }
                    }
                }
                if (mask.isEmpty()) mask = null;
            } else {
                for (int y = 0; y < h; y += stepY) {
                    for (int x = 0; x < w; x += stepX) {
                        int a = (img.getPixelRGBA(x, y) >>> 24) & 0xFF;
                        sampled++;
                        if (a >= 8 && a <= 247) partial++;
                        if (a >= 32 && a <= 224) band++;
                        if (a > 0x00 && a < 0xF0) anyTranslucent = true;
                    }
                }
            }
            partialAlpha = sampled > 0 && (partial * 100) >= (sampled * 3);
            glassBand = sampled > 0 && (band * 1000L) >= (sampled * 15L);
        } catch (Throwable ignored) {
        }
        return new AlphaScanResult(partialAlpha, glassBand, anyTranslucent, mask);
    }

    private static TextureInfo registerTextureFromZip(TextureBinding binding, TextureOpener opener) {
        boolean alphaBlendOption = binding.options().contains("alphablend");
        try (InputStream in = opener.open(binding.path())) {
            if (in != null) {
                byte[] data = in.readAllBytes();
                com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(new ByteArrayInputStream(data));
                AlphaScanResult alpha = scanTextureAlpha(img, alphaBlendOption);
                boolean splitAlpha = alphaBlendOption;
                ResourceLocation[] legacyLights = resolveLegacyLightTextures(binding, opener, img);

                // fromregister (rendering ) img
                String key = textureResourceId(opener.getPackKey() + "|" + binding.path());
                ResourceLocation baseLoc = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID,
                    "dynamic/mqo/" + key);
                ResourceLocation opaqueLoc = baseLoc;
                ResourceLocation windowLoc = baseLoc;
                com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(baseLoc, img, textureSampling(binding.path(),opener));
                TextureInfo info = new TextureInfo(baseLoc, legacyLights, splitAlpha, alpha.partialAlpha(), alpha.glassBand(), opaqueLoc, windowLoc);
                info.lightOptionDeclared = binding.hasLightTextures();
                info.noSubTextures = binding.noSubTextures();
                info.hasAnyTranslucentPixel = alpha.anyTranslucent();
                info.pass1Mask = alpha.pass1Mask();
                return info;
            }
        } catch (Exception e) {
            // ★ / etc.)
            LOGGER.warn("[RTMU] テクスチャを読めませんでした (missing texture): {} ({})",
                binding.path(), e.toString());
            return new TextureInfo(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation(), new ResourceLocation[0], false);
        }
        LOGGER.warn("[RTMU] テクスチャが見つかりません (missing texture): {}", binding.path());
        return new TextureInfo(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation(), new ResourceLocation[0], false);
    }

    private static ResourceLocation[] resolveLegacyLightTextures(TextureBinding binding, TextureOpener opener) {
        return resolveLegacyLightTextures(binding, opener, null);
    }

    private static ResourceLocation[] resolveLegacyLightTextures(TextureBinding binding, TextureOpener opener,
                                                                 com.mojang.blaze3d.platform.NativeImage baseImg) {
        if (binding == null || !binding.hasLightTextures()) {
            return new ResourceLocation[0];
        }
        // ★original TextureSet subTextures[pass.id - 2] position
        List<String> explicitPaths = binding.lightTexturePaths();
        int count = explicitPaths.isEmpty() ? 3 : explicitPaths.size();
        ResourceLocation[] slots = new ResourceLocation[count];
        for (int i = 0; i < count; i++) {
            String candidate = i < explicitPaths.size() ? explicitPaths.get(i) : deriveLegacyLightTexturePath(binding.path(), i);
            if (candidate == null || candidate.isBlank()) {
                continue;
            }
            slots[i] = tryLoadOptionalTexture(candidate, opener, binding.cacheKey() + "#light" + i, baseImg);
        }
        return slots;
    }

    private static String deriveLegacyLightTexturePath(String basePath, int index) {
        if (basePath == null || basePath.isBlank()) {
            return "";
        }
        int dot = basePath.lastIndexOf('.');
        if (dot < 0) {
            return basePath + "_light" + index;
        }
        return basePath.substring(0, dot) + "_light" + index + basePath.substring(dot);
    }

    private static ResourceLocation loadOptionalTexture(String path, TextureOpener opener, String cacheKeySuffix) {
        try (InputStream in = opener.open(path)) {
            if (in == null) {
                return fallbackTexture();
            }
            byte[] data = in.readAllBytes();
            com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(new ByteArrayInputStream(data));
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
                RealTrainModUnofficial.MODID,
                "dynamic/mqo/" + textureResourceId(opener.getPackKey() + "|" + path)
            );
            com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(loc, img, textureSampling(path,opener));
            return loc;
        } catch (Exception ignored) {
            return fallbackTexture();
        }
    }

    /** texture opaque emissivetexture */
    private static final java.util.Set<ResourceLocation> EMISSIVE_COVERS_BASE =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** #EMISSIVE_COVERS_BASE */
    static boolean isFullyOpaqueEmissive(ResourceLocation loc) {
        return loc != null && EMISSIVE_COVERS_BASE.contains(loc);
    }

    /** α==255 emissivetexture α==255 */
    private static boolean emissiveCoversBase(com.mojang.blaze3d.platform.NativeImage base,
                                              com.mojang.blaze3d.platform.NativeImage light) {
        if (base == null || light == null) {
            return false;
        }
        int bw = base.getWidth(), bh = base.getHeight();
        int lw = light.getWidth(), lh = light.getHeight();
        if (bw <= 0 || bh <= 0 || lw <= 0 || lh <= 0) {
            return false;
        }
        for (int y = 0; y < bh; y++) {
            int ly = lh == bh ? y : (int) ((long) y * lh / bh);
            for (int x = 0; x < bw; x++) {
                if (((base.getPixelRGBA(x, y) >> 24) & 0xFF) != 0xFF) {
                    continue;
                }
                int lx = lw == bw ? x : (int) ((long) x * lw / bw);
                if (((light.getPixelRGBA(lx, ly) >> 24) & 0xFF) != 0xFF) {
                    return false;
                }
            }
        }
        return true;
    }

    /** vehicle emissivepath (RenderPass.LIGHT) frame group */
    private static java.util.Set<String> lightCoveredGroups;

    /** worldrendering dedicated finally null return */
    public static void setLightCoveredGroups(java.util.Set<String> groups) {
        lightCoveredGroups = groups;
    }


    private static ResourceLocation tryLoadOptionalTexture(String path, TextureOpener opener, String cacheKeySuffix) {
        return tryLoadOptionalTexture(path, opener, cacheKeySuffix, null);
    }

    private static ResourceLocation tryLoadOptionalTexture(String path, TextureOpener opener, String cacheKeySuffix,
                                                           com.mojang.blaze3d.platform.NativeImage baseImg) {
        try (InputStream in = opener.open(path)) {
            if (in == null) {
                return null;
            }
            byte[] data = in.readAllBytes();
            com.mojang.blaze3d.platform.NativeImage img = com.mojang.blaze3d.platform.NativeImage.read(new ByteArrayInputStream(data));
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
                RealTrainModUnofficial.MODID,
                "dynamic/mqo/" + textureResourceId(opener.getPackKey() + "|" + path)
            );
            // Inspect CPU image data before upload/ownership tr…
            if (baseImg != null && emissiveCoversBase(baseImg, img)) {
                EMISSIVE_COVERS_BASE.add(loc);
            }
            com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(loc, img, textureSampling(path,opener));
            return loc;
        } catch (Exception ignored) {
            return null;
        }
    }


    private static boolean shouldTreatFaceAsTranslucent(TextureInfo textureInfo, String groupName, float[] uvs, int vertexCount, float avgY) {
        if (textureInfo == null) {
            return false;
        }
        if (textureInfo.isTranslucent) {
            return true;
        }
        // RTM packs often mark full-body SL/rod textures as…
        return false;
    }

    private static boolean isLegacyTransparentGroupName(String lowerGroupName) {
        if (lowerGroupName == null || lowerGroupName.isBlank()) {
            return false;
        }
        return lowerGroupName.equals("alpha")
            || lowerGroupName.equals("a")
            || lowerGroupName.startsWith("alpha_")
            || lowerGroupName.contains("glass")
            || lowerGroupName.contains("window")
            || lowerGroupName.contains("wind")
            || lowerGroupName.contains("trans")
            || lowerGroupName.contains("light")
            || lowerGroupName.contains("lamp")
            || lowerGroupName.contains("marker");
    }

    private static boolean isWindowsAbsolutePath(String path) {
        if (path == null || path.length() < 2) return false;
        char c = path.charAt(0);
        return ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) && path.charAt(1) == ':';
    }

    /** vertexconvert CPU constant */
    private static final boolean PIN_CPU_TRANSFORM = false;

    /** rendering vehicle doCulling script (VehicleScriptRenderers… */
    public static boolean shouldCullModelFaces(Object rawEntity) {
        // replay entity null for rendering vehicle fromdoCulling
        Object entity = rawEntity != null ? rawEntity
            : com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle();
        if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase train) {
            VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
            return def != null && def.isDoCulling();
        }
        // object (catenary/crossing/ /signal) original same ModelObject.render…
        if (entity instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity io) {
            com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def = io.getDefinition();
            return def != null && def.isDoCulling();
        }
        // false( ) original doCulling
        return false;
    }


    private static ResourceLocation fallbackTexture() {
        if (fallbackWhite != null) return fallbackWhite;
        try {
            com.mojang.blaze3d.platform.NativeImage img = new com.mojang.blaze3d.platform.NativeImage(4, 4, false);
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 4; x++) {
                    img.setPixelRGBA(x, y, 0xFFFFFFFF);
                }
            }
            fallbackWhite = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "dynamic/mqo/_white");
            com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(
                fallbackWhite, img);
        } catch (Exception e) {
            fallbackWhite = TextureManager.INTENTIONAL_MISSING_TEXTURE;
        }
        return fallbackWhite;
    }

    public static ResourceLocation getScriptTexture(String domain, String path, int frameIndex) {
        if (path == null || path.isBlank()) {
            return fallbackTexture();
        }
        ScriptTextureData data = getScriptTextureData(domain, path);
        if (data.frames().isEmpty()) {
            return fallbackTexture();
        }
        int index = Math.floorMod(frameIndex, data.frames().size());
        return data.frames().get(index);
    }

    public static ScriptTextureData getScriptTextureData(String domain, String path) {
        if (path == null || path.isBlank()) {
            return ScriptTextureData.fallback(fallbackTexture());
        }
        String namespace = domain == null || domain.isBlank() ? "minecraft" : domain;
        String normalizedPath = path.replace('\\', '/');
        String cacheKey = namespace + ":" + normalizedPath;
        return SCRIPT_TEXTURE_CACHE.computeIfAbsent(cacheKey, key -> loadScriptTextureData(namespace, normalizedPath));
    }

    public static ResourceLocation getScriptTextureByTick(String domain, String path, double tick, double fps) {
        ScriptTextureData data = getScriptTextureData(domain, path);
        if (data.frames().isEmpty()) {
            return fallbackTexture();
        }
        int index = data.resolveFrameIndex(tick, fps);
        return data.frames().get(index);
    }

    public static ResourceLocation getWhiteTexture() {
        return fallbackTexture();
    }

    private static ScriptTextureData loadScriptTextureData(String domain, String path) {
        try {
            String lower = path.toLowerCase(Locale.ROOT);
            if (lower.endsWith(".gif")) {
                try (InputStream in = openScriptTextureStream(domain, path)) {
                    if (in == null) {
                        return ScriptTextureData.fallback(fallbackTexture());
                    }
                    return registerGifFrames(domain, path, in);
                }
            }
            if (lower.endsWith(".mp4")) {
                byte[] bytes = openScriptTextureBytes(domain, path);
                if (bytes == null || bytes.length == 0) {
                    return ScriptTextureData.fallback(fallbackTexture());
                }
                return registerMp4Frames(domain, path, bytes);
            }
            ScriptTextureData sequence = tryRegisterSequenceFrames(domain, path);
            if (sequence != null) {
                return sequence;
            }
            try (InputStream in = openScriptTextureStream(domain, path)) {
                if (in == null) {
                    return ScriptTextureData.fallback(fallbackTexture());
                }
                BufferedImage image = ImageIO.read(in);
                ResourceLocation frame = registerBufferedImage(domain, path, 0, image);
                return new ScriptTextureData(List.of(frame), List.of(50), image != null ? image.getWidth() : 1, image != null ? image.getHeight() : 1, 20.0D);
            }
        } catch (Exception e) {
            LOGGER.warn("Could not load script texture {}:{}: {}", domain, path, e.getMessage());
            return ScriptTextureData.fallback(fallbackTexture());
        }
    }

    private static InputStream openScriptTextureStream(String domain, String path) throws IOException {
        String normalizedPath = path.replace('\\', '/').replaceFirst("^/+", "");
        String resolvedDomain = domain == null || domain.isBlank() ? "minecraft" : domain;
        ResourceLocation resourceLocation = isVanillaResourcePathSafe(resolvedDomain, normalizedPath)
            ? ResourceLocation.tryBuild(resolvedDomain, normalizedPath)
            : null;
        if (resourceLocation != null) {
            var resource = Minecraft.getInstance().getResourceManager().getResource(resourceLocation);
            if (resource.isPresent()) {
                return resource.get().open();
            }
        }
        String entryName = "assets/" + resolvedDomain + "/" + normalizedPath;
        for (Path packDir : new Path[]{
                Minecraft.getInstance().gameDirectory.toPath().resolve("mods"),
                com.portofino.realtrainmodunofficial.DefaultAssetsFolder.get()}) {
            if (!Files.isDirectory(packDir)) {
                continue;
            }
            try (var files = Files.list(packDir)) {
                for (Path file : files.toList()) {
                    String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                    if (!name.endsWith(".zip") && !name.endsWith(".jar")) {
                        continue;
                    }
                    ZipFile zip = new ZipFile(file.toFile());
                    ZipEntry entry = findEntry(zip, entryName);
                    if (entry == null) {
                        zip.close();
                        continue;
                    }
                    InputStream raw = zip.getInputStream(entry);
                    return new java.io.FilterInputStream(raw) {
                        @Override
                        public void close() throws IOException {
                            super.close();
                            zip.close();
                        }
                    };
                }
            }
        }
        return null;
    }

    private static boolean isVanillaResourcePathSafe(String namespace, String path) {
        if (namespace == null || path == null || namespace.isBlank() || path.isBlank()) {
            return false;
        }
        for (int i = 0; i < namespace.length(); i++) {
            char c = namespace.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.')) {
                return false;
            }
        }
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == '.' || c == '/')) {
                return false;
            }
        }
        return true;
    }

    private static byte[] openScriptTextureBytes(String domain, String path) throws IOException {
        try (InputStream in = openScriptTextureStream(domain, path)) {
            return in == null ? null : in.readAllBytes();
        }
    }

    private static ScriptTextureData tryRegisterSequenceFrames(String domain, String path) throws IOException {
        if (!path.contains("%")) {
            return null;
        }
        List<ResourceLocation> frames = new ArrayList<>();
        int width = 1;
        int height = 1;
        for (int i = 0; i < 512; i++) {
            String resolved = String.format(Locale.ROOT, path, i);
            byte[] bytes = openScriptTextureBytes(domain, resolved);
            if (bytes == null || bytes.length == 0) {
                break;
            }
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image == null) {
                break;
            }
            width = image.getWidth();
            height = image.getHeight();
            frames.add(registerBufferedImage(domain, resolved, i, image));
        }
        if (frames.isEmpty()) {
            return null;
        }
        List<Integer> delays = new ArrayList<>(frames.size());
        for (int i = 0; i < frames.size(); i++) {
            delays.add(50);
        }
        return new ScriptTextureData(frames, delays, width, height, 20.0D);
    }

    private static ScriptTextureData registerGifFrames(String domain, String path, InputStream in) throws IOException {
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
        if (!readers.hasNext()) {
            return ScriptTextureData.fallback(fallbackTexture());
        }
        ImageReader reader = readers.next();
        List<ResourceLocation> frames = new ArrayList<>();
        List<Integer> delays = new ArrayList<>();
        int width = 1;
        int height = 1;
        try (ImageInputStream imageInput = ImageIO.createImageInputStream(in)) {
            reader.setInput(imageInput);
            int count = reader.getNumImages(true);
            BufferedImage composed = null;
            java.awt.Graphics2D graphics = null;
            for (int i = 0; i < count; i++) {
                BufferedImage frame = reader.read(i);
                width = frame.getWidth();
                height = frame.getHeight();
                if (composed == null) {
                    composed = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
                    graphics = composed.createGraphics();
                }
                int left = 0;
                int top = 0;
                int delayMs = 50;
                try {
                    Node root = reader.getImageMetadata(i).getAsTree(reader.getImageMetadata(i).getNativeMetadataFormatName());
                    Node desc = findGifMetadataNode(root, "ImageDescriptor");
                    if (desc != null && desc.getAttributes() != null) {
                        Node leftNode = desc.getAttributes().getNamedItem("imageLeftPosition");
                        Node topNode = desc.getAttributes().getNamedItem("imageTopPosition");
                        if (leftNode != null) left = Integer.parseInt(leftNode.getNodeValue());
                        if (topNode != null) top = Integer.parseInt(topNode.getNodeValue());
                    }
                    Node gce = findGifMetadataNode(root, "GraphicControlExtension");
                    if (gce != null && gce.getAttributes() != null) {
                        Node delayNode = gce.getAttributes().getNamedItem("delayTime");
                        if (delayNode != null) {
                            delayMs = Math.max(20, Integer.parseInt(delayNode.getNodeValue()) * 10);
                        }
                    }
                } catch (Exception ignored) {
                }
                graphics.drawImage(frame, left, top, null);
                BufferedImage snapshot = new BufferedImage(composed.getWidth(), composed.getHeight(), BufferedImage.TYPE_INT_ARGB);
                snapshot.setData(composed.getData());
                frames.add(registerBufferedImage(domain, path, i, snapshot));
                delays.add(delayMs);
            }
            if (graphics != null) {
                graphics.dispose();
            }
        } finally {
            reader.dispose();
        }
        return new ScriptTextureData(frames, delays, width, height, 20.0D);
    }

    private static ScriptTextureData registerMp4Frames(String domain, String path, byte[] bytes) throws IOException {
        // MP4 support requires optional jcodec library - di…
        return ScriptTextureData.fallback(fallbackTexture());
    }

    private static Node findGifMetadataNode(Node root, String nodeName) {
        if (root == null) {
            return null;
        }
        if (nodeName.equalsIgnoreCase(root.getNodeName())) {
            return root;
        }
        Node child = root.getFirstChild();
        while (child != null) {
            Node found = findGifMetadataNode(child, nodeName);
            if (found != null) {
                return found;
            }
            child = child.getNextSibling();
        }
        return null;
    }

    private static ResourceLocation registerBufferedImage(String domain, String path, int frame, BufferedImage image) {
        if (image == null) {
            return fallbackTexture();
        }
        com.mojang.blaze3d.platform.NativeImage nativeImage = new com.mojang.blaze3d.platform.NativeImage(image.getWidth(), image.getHeight(), true);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                nativeImage.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
            }
        }
        String safe = Integer.toHexString((domain + ":" + path + "#" + frame).hashCode());
        ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "dynamic/script/" + safe);
        com.portofino.realtrainmodunofficial.client.render.DynamicTextureRegistry.register(loc, nativeImage);
        return loc;
    }

    public record ScriptTextureData(List<ResourceLocation> frames, List<Integer> delaysMs, int width, int height, double defaultFps) {
        public static ScriptTextureData fallback(ResourceLocation texture) {
            return new ScriptTextureData(List.of(texture), List.of(50), 1, 1, 20.0D);
        }

        public int resolveFrameIndex(double tick, double fpsOverride) {
            if (frames.isEmpty()) {
                return 0;
            }
            if (delaysMs.size() == frames.size()) {
                long millis = Math.max(0L, Math.round(tick * 50.0D));
                long total = 0L;
                for (int delay : delaysMs) {
                    total += Math.max(1, delay);
                }
                if (total > 0L) {
                    long wrapped = millis % total;
                    long cursor = 0L;
                    for (int i = 0; i < delaysMs.size(); i++) {
                        cursor += Math.max(1, delaysMs.get(i));
                        if (wrapped < cursor) {
                            return i;
                        }
                    }
                }
            }
            double fps = fpsOverride > 0.0D ? fpsOverride : defaultFps;
            return Math.floorMod((int) Math.floor((tick / 20.0D) * fps), frames.size());
        }
    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        renderModel(model, poseStack, buffer, packedLight, null);
    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, Object entity) {
        if (model == null) return;
        model.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, null, null, entity);
    }

    public static void renderModelPreferScript(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, Object entity) {
        if (model == null) return;
        model.renderPreferScript(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, null, null, entity);
    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, GroupTransform groupTransform, Object entity) {
        if (model == null) return;
        model.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, null, groupTransform, entity);
    }

    /** #loadModelFromModResources cache */
    private static final Map<String, MqoModel> MOD_RESOURCE_MODELS = new java.util.concurrent.ConcurrentHashMap<>();

    /** mod jar frommodel ( ) */
    public static MqoModel loadModelFromModResources(String modelPath, String texturePath) {
        String key = modelPath + "|" + texturePath;
        MqoModel cached = MOD_RESOURCE_MODELS.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            String base = "/assets/" + RealTrainModUnofficial.MODID + "/";
            java.io.InputStream in = com.portofino.realtrainmodunofficial.util.BundledResourceStreams.open(MqoModelLoader.class,base + modelPath);
            if (in == null) {
                LOGGER.warn("mod 内モデルが見つからない: {}", modelPath);
                return null;
            }
            String text;
            try (java.io.InputStream stream = in) {
                text = PackTextDecoder.readText(stream);
            }
            TextureOpener opener = new TextureOpener() {
                @Override
                public InputStream open(String rel) {
                    // 1 return
                    return com.portofino.realtrainmodunofficial.util.BundledResourceStreams.open(MqoModelLoader.class,base + texturePath);
                }
                @Override
                public String getPackKey() {
                    return "rtmu-mod:" + texturePath;
                }
            };
            Map<String, String> overrides = Map.of("default", texturePath);
            MqoModel model = modelPath.toLowerCase(Locale.ROOT).endsWith(".obj")
                ? bakeObj(text, opener, overrides, true)
                : bake(text, opener, overrides, true);
            if (model != null) {
                MOD_RESOURCE_MODELS.put(key, model);
            }
            return model;
        } catch (Exception e) {
            LOGGER.warn("mod 内モデルの読み込みに失敗: {}", modelPath, e);
            return null;
        }
    }

    @FunctionalInterface
    private interface TextureOpener {
        InputStream open(String path) throws Exception;
        default String getPackKey() {
            return "";
        }
    }

    private static final class TextureInfo {
        final ResourceLocation location;
        final ResourceLocation[] emissiveTextures;
        final boolean isTranslucent;
        /** texture (0/255 outer) true= translucent( ) */
        final boolean hasPartialAlpha;
        /** true rendering */
        final boolean hasGlassBand;
        /** RTM pass0(opaquerendering) fortexture AlphaBlend same */
        final ResourceLocation opaqueLocation;
        /** RTM pass1(translucent) fortexture */
        final ResourceLocation windowLocation;
        /** translucent 1 ( check up ) */
        boolean hasAnyTranslucentPixel;
        /** pass1 color null= rendering */
        java.util.BitSet pass1Mask;
        /** texture Light option */
        boolean lightOptionDeclared;
        boolean noSubTextures;

        TextureInfo(ResourceLocation location, ResourceLocation[] emissiveTextures, boolean isTranslucent) {
            this(location, emissiveTextures, isTranslucent, false, false, location, location);
        }

        TextureInfo(ResourceLocation location, ResourceLocation[] emissiveTextures, boolean isTranslucent, boolean hasPartialAlpha) {
            this(location, emissiveTextures, isTranslucent, hasPartialAlpha, false, location, location);
        }

        TextureInfo(ResourceLocation location, ResourceLocation[] emissiveTextures, boolean isTranslucent, boolean hasPartialAlpha, boolean hasGlassBand) {
            this(location, emissiveTextures, isTranslucent, hasPartialAlpha, hasGlassBand, location, location);
        }

        TextureInfo(ResourceLocation location, ResourceLocation[] emissiveTextures, boolean isTranslucent, boolean hasPartialAlpha, boolean hasGlassBand, ResourceLocation opaqueLocation, ResourceLocation windowLocation) {
            this.location = location;
            this.emissiveTextures = emissiveTextures == null ? new ResourceLocation[0] : emissiveTextures;
            this.isTranslucent = isTranslucent;
            this.hasPartialAlpha = hasPartialAlpha;
            this.hasGlassBand = hasGlassBand;
            this.opaqueLocation = opaqueLocation == null ? location : opaqueLocation;
            this.windowLocation = windowLocation == null ? location : windowLocation;
            this.hasAnyTranslucentPixel = hasPartialAlpha || hasGlassBand;
        }

        ResourceLocation emissiveTextureForPass(int pass) {
            int index = pass - 2;
            if (index < 0 || index >= emissiveTextures.length) {
                return null;
            }
            return emissiveTextures[index];
        }

    }

    private record TextureBinding(String path, Set<String> options, List<String> lightTexturePaths) {
        static TextureBinding parse(String raw) {
            if (raw == null || raw.isBlank()) {
                return new TextureBinding("textures/misc/white.png", Set.of(), List.of());
            }
            int metaIndex = raw.indexOf(TEXTURE_META_SEPARATOR);
            if (metaIndex < 0) {
                return new TextureBinding(raw, Set.of(), List.of());
            }
            String path = raw.substring(0, metaIndex);
            String metadata = raw.substring(metaIndex + TEXTURE_META_SEPARATOR.length());
            if (metadata.isBlank()) {
                return new TextureBinding(path, Set.of(), List.of());
            }
            String[] tokens = metadata.split(",", -1);
            String declared = tokens[0];
            Set<String> options = new LinkedHashSet<>();
            if (declared.contains("Light")) options.add("light");
            if (declared.contains("AlphaBlend")) options.add("alphablend");
            List<String> lights = tokens.length <= 1 ? List.of()
                    : java.util.Arrays.asList(java.util.Arrays.copyOfRange(tokens, 1, tokens.length));
            return new TextureBinding(path, Set.copyOf(options), List.copyOf(lights));
        }

        /** emissivetexture path (option ) */
        private static boolean looksLikeTexturePath(String token) {
            if (token.indexOf('/') >= 0 || token.indexOf('\\') >= 0) {
                return true;
            }
            String lower = token.toLowerCase(Locale.ROOT);
            return lower.endsWith(".png") || lower.endsWith(".jpg")
                || lower.endsWith(".jpeg") || lower.endsWith(".tga");
        }

        boolean hasLightTextures() {
            return options.contains("light") || !lightTexturePaths.isEmpty();
        }

        /** TextureSet.subTextures == null */
        boolean noSubTextures() {
            return !hasLightTextures();
        }

        String cacheKey() {
            if (options.isEmpty() && lightTexturePaths.isEmpty()) {
                return path;
            }
            String flags = (options.contains("light") ? "Light" : "")
                    + (options.contains("alphablend") ? "AlphaBlend" : "");
            return path + TEXTURE_META_SEPARATOR + flags
                    + (lightTexturePaths.isEmpty() ? "" : "," + String.join(",", lightTexturePaths));
        }
    }

    /** group group rendering return */
    @FunctionalInterface
    public interface GroupPredicate {
        boolean shouldRender(String groupName);
    }

    /** group group add convert function */
    @FunctionalInterface
    public interface GroupTransform {
        void apply(PoseStack poseStack, String groupName);
        default int drawOrder(String groupName) { return 0; }
        /** convert group push/pop check */
        default boolean mayModify(String groupName) {
            return true;
        }
    }

    /** object apply (material ) */
    private static void applyObjectWideSmoothing(Collection<BatchBuilder> builders, boolean smoothing) {
        if (builders == null || builders.isEmpty()) {
            return;
        }
        // smoothing=false : depthBias for position normal …
        Map<String, List<BatchBuilder>> byObject = new LinkedHashMap<>();
        for (BatchBuilder bb : builders) {
            if (bb != null && !bb.positions.isEmpty()) {
                byObject.computeIfAbsent(bb.groupName, k -> new ArrayList<>()).add(bb);
            }
        }
        for (List<BatchBuilder> cluster : byObject.values()) {
            applySmoothNormalsAcrossBatches(cluster, smoothing);
        }
    }

    /** 1 ( 4vertexchunk) normal normal */
    private record SmoothFace(BatchBuilder builder, int firstVertex, Vector3f normal, Object logicalFace) {}

    /** vertexnormalcalculate count facet or less normal */
    private static void applySmoothNormalsAcrossBatches(Collection<BatchBuilder> builders, boolean smoothing) {
        if (builders == null || builders.isEmpty()) {
            return;
        }
        List<SmoothFace> faces = new ArrayList<>();
        // shadow for: original same coordinates vertex
        Map<PosKey, List<SmoothFace>> byExactPosition = new HashMap<>();
        Map<PosKey, List<SmoothFace>> byGridPosition = new HashMap<>();
        for (BatchBuilder builder : builders) {
            if (builder == null || builder.positions.isEmpty()) {
                continue;
            }
            int vertexCount = builder.positions.size() / 8;
            builder.biasNormals = new float[vertexCount * 3];
            for (int first = 0; first + 3 < vertexCount; first += 4) {
                Vector3f normal = new Vector3f(
                    builder.positions.get(first * 8 + 3),
                    builder.positions.get(first * 8 + 4),
                    builder.positions.get(first * 8 + 5)
                );
                if (normal.lengthSquared() > 1.0E-8F) {
                    normal.normalize();
                } else {
                    normal.set(0.0F, 1.0F, 0.0F);
                }
                SmoothFace face = new SmoothFace(builder, first, normal, builder.logicalFaces.getOrDefault(first / 4, new Object()));
                faces.add(face);
                for (int k = 0; k < 4; k++) {
                    int offset = (first + k) * 8;
                    register(byExactPosition, exactPositionKey(builder.positions, offset), face);
                    register(byGridPosition, gridPositionKey(builder.positions, offset), face);
                }
            }
        }
        java.util.stream.Stream<SmoothFace> stream = faces.size() > 4096
            ? faces.parallelStream()
            : faces.stream();
        stream.forEach(face -> {
            // Legacy behavior.
            float cosThreshold = (float) Math.cos(Math.toRadians(face.builder.smoothingAngle));
            for (int k = 0; k < 4; k++) {
                int vi = face.firstVertex + k;
                int o = vi * 8;
                // Legacy behavior.
                Vector3f shade = new Vector3f(face.normal);
                // depthBias direction: position (facet value )
                Vector3f bias = new Vector3f(face.normal);
                List<SmoothFace> exact = byExactPosition.get(exactPositionKey(face.builder.positions, o));
                if (exact != null && smoothing) {
                    Set<Object> counted = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    counted.add(face.logicalFace);
                    for (SmoothFace other : exact) {
                        if (counted.add(other.logicalFace) && face.normal.dot(other.normal) >= cosThreshold) {
                            shade.add(other.normal);
                        }
                    }
                }
                List<SmoothFace> grid = byGridPosition.get(gridPositionKey(face.builder.positions, o));
                if (grid != null) {
                    for (SmoothFace other : grid) {
                        if (other != face) {
                            bias.add(other.normal);
                        }
                    }
                }
                if (bias.lengthSquared() > 1.0E-8F) {
                    bias.normalize();
                } else {
                    bias.set(face.normal);
                }
                // (SmoothFace.normal) only write
                face.builder.biasNormals[vi * 3] = bias.x;
                face.builder.biasNormals[vi * 3 + 1] = bias.y;
                face.builder.biasNormals[vi * 3 + 2] = bias.z;
                if (smoothing) {
                    if (shade.lengthSquared() > 1.0E-8F) {
                        shade.normalize();
                    } else {
                        shade.set(face.normal);
                    }
                    face.builder.positions.set(o + 3, shade.x);
                    face.builder.positions.set(o + 4, shade.y);
                    face.builder.positions.set(o + 5, shade.z);
                }
            }
        });
    }

    /** vertex checkkey 1mm same */
    private record PosKey(int x, int y, int z) {}

    private static void register(Map<PosKey, List<SmoothFace>> map, PosKey key, SmoothFace face) {
        List<SmoothFace> list = map.computeIfAbsent(key, ignored -> new ArrayList<>());
        // Legacy behavior.
        if (list.isEmpty() || list.get(list.size() - 1) != face) {
            list.add(face);
        }
    }

    /** shadow for vertexkey same coordinates */
    private static PosKey exactPositionKey(List<Float> positions, int offset) {
        return new PosKey(
            Float.floatToIntBits(zeroNormalized(positions.get(offset))),
            Float.floatToIntBits(zeroNormalized(positions.get(offset + 1))),
            Float.floatToIntBits(zeroNormalized(positions.get(offset + 2))));
    }

    /** depthBias direction for vertexkey 1mm */
    private static PosKey gridPositionKey(List<Float> positions, int offset) {
        return new PosKey(
            Math.round(positions.get(offset) * 1000.0F),
            Math.round(positions.get(offset + 1) * 1000.0F),
            Math.round(positions.get(offset + 2) * 1000.0F));
    }

    private static float zeroNormalized(float value) {
        return value == 0.0F ? 0.0F : value;
    }

    private static final class BatchBuilder {
        final java.util.BitSet sourceQuads=new java.util.BitSet();
        final Map<Integer, Object> logicalFaces = new HashMap<>();
        Object currentLogicalFace, currentMirrorFace;
        Vector3f currentFaceNormal;
        final int order;
        final String groupName;
        final ResourceLocation texture;
        final ResourceLocation[] emissiveTextures;
        final boolean translucent;
        final int materialId;
        final float smoothingAngle;
        /** material col opaque (1.0=opaque) translucent <1 rendering color α */
        float baseAlpha = 1.0F;
        /** material col RGB (color ) outer rendering vertexcolor */
        float baseColorR = 1.0F;
        float baseColorG = 1.0F;
        float baseColorB = 1.0F;
        /** texture = translucent */
        boolean glassTranslucent = false;
        /** texture ( / ) */
        boolean texHasTranslucentPixels = false;
        /** pass1 color (MqoModelLoader#buildPass1M… */
        java.util.BitSet pass1Mask = null;
        /** depthBias for vertexnormal( position ) */
        float[] biasNormals = null;
        /** RTM pass0(opaquerendering) for test texture */
        ResourceLocation opaqueTexture = null;
        /** RTM pass1(translucent) for onlytexture */
        ResourceLocation windowTexture = null;
        final List<Float> positions = new ArrayList<>();
        final Set<String> faceSignatures = new HashSet<>();
        float minU = Float.POSITIVE_INFINITY;
        float maxU = Float.NEGATIVE_INFINITY;
        float minV = Float.POSITIVE_INFINITY;
        float maxV = Float.NEGATIVE_INFINITY;

        /** TextureInfo#lightOptionDeclared */
        boolean lightOptionDeclared;
        /** TextureInfo#noSubTextures */
        boolean noSubTextures;
        /** cache for: texture path ( register … */
        String textureSourcePath;

        BatchBuilder(int order, String groupName, ResourceLocation texture, ResourceLocation[] emissiveTextures, int materialId, boolean translucent, float smoothingAngle) {
            this.order = order;
            this.groupName = groupName;
            this.texture = texture;
            this.emissiveTextures = emissiveTextures == null ? new ResourceLocation[0] : emissiveTextures;
            this.materialId = materialId;
            this.translucent = translucent;
            this.smoothingAngle = smoothingAngle;
        }

        void put(Vec3 p, Vector3f n, float u, float v) {
            positions.add((float) p.x);
            positions.add((float) p.y);
            positions.add((float) p.z);
            positions.add(n.x);
            positions.add(n.y);
            positions.add(n.z);
            positions.add(u);
            positions.add(v);
            minU = Math.min(minU, u);
            maxU = Math.max(maxU, u);
            minV = Math.min(minV, v);
            maxV = Math.max(maxV, v);
        }

        boolean markFace(Vec3[] points, float[] uv) {
            StringBuilder builder = new StringBuilder(points.length * 40);
            for (int i = 0; i < points.length; i++) {
                Vec3 point = points[i];
                builder.append(Float.floatToIntBits((float) point.x)).append(':')
                    .append(Float.floatToIntBits((float) point.y)).append(':')
                    .append(Float.floatToIntBits((float) point.z)).append(':');
                if (uv != null && uv.length >= (i + 1) * 2) {
                    builder.append(Float.floatToIntBits(uv[i * 2])).append(':')
                        .append(Float.floatToIntBits(uv[i * 2 + 1]));
                }
                builder.append('|');
            }
            return faceSignatures.add(builder.toString());
        }

        // applyObjectWideSmoothing (object original )…
        Batch bake() {
            float[] data = new float[positions.size()];
            for (int i = 0; i < positions.size(); i++) data[i] = positions.get(i);
            float safeMinU = Float.isFinite(minU) ? minU : 0.0F;
            float safeMaxU = Float.isFinite(maxU) ? maxU : 1.0F;
            float safeMinV = Float.isFinite(minV) ? minV : 0.0F;
            float safeMaxV = Float.isFinite(maxV) ? maxV : 1.0F;
            Batch built = new Batch(order, groupName, texture, emissiveTextures, data, data.length / 8, materialId, translucent, safeMinU, safeMaxU, safeMinV, safeMaxV);
            built.sourceQuads=(java.util.BitSet)this.sourceQuads.clone();
            built.lightOptionDeclared = this.lightOptionDeclared;
            built.noSubTextures = this.noSubTextures;
            built.textureSourcePath = this.textureSourcePath;
            built.baseAlpha = baseAlpha;
            built.baseColorR = baseColorR;
            built.baseColorG = baseColorG;
            built.baseColorB = baseColorB;
            built.glassTranslucent = glassTranslucent;
            built.texHasTranslucentPixels = texHasTranslucentPixels;
            built.pass1Mask = pass1Mask;
            built.biasNormals = biasNormals;
            built.opaqueTexture = opaqueTexture != null ? opaqueTexture : texture;
            built.windowTexture = windowTexture != null ? windowTexture : texture;
            return built;
        }

    }

    // ===================== fixRTM : model …
    /** fixRTM CachedPolygonModel */
    /** cache texture function (model ) */
    @FunctionalInterface
    private interface TextureResolver {
        TextureInfo resolve(String sourcePath) throws Exception;
    }

    private static final class DiskCache {
        private static final int MAGIC = 0x52544D43; // "RTMC"
        private static final int VERSION = 8;
        private static Path cacheDir;
        private static boolean cacheDirResolved;

        private DiskCache() {
        }

        private static Path dir() {
            if (!cacheDirResolved) {
                cacheDirResolved = true;
                try {
                    cacheDir = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get()
                        .resolve("realtrainmodunofficial").resolve("model_cache");
                    Files.createDirectories(cacheDir);
                } catch (Throwable t) {
                    cacheDir = null;
                }
            }
            return cacheDir;
        }

        static String id(String source, Map<String, String> overrides, boolean smoothing) {
            if (source == null) {
                return null;
            }
            try {
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
                md.update((byte) (smoothing ? 1 : 0));
                md.update(String.valueOf(overrides == null ? 0 : overrides.hashCode())
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8));
                md.update(source.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder(40);
                for (byte b : md.digest()) {
                    sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
                }
                return sb.toString();
            } catch (Throwable t) {
                return null;
            }
        }

        /** (.ngto/.ngtz) for */
        static String idForBytes(byte[] bytes, String extra) {
            if (bytes == null) {
                return null;
            }
            try {
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-1");
                md.update(String.valueOf(extra).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                md.update(bytes);
                StringBuilder sb = new StringBuilder(40);
                for (byte b : md.digest()) {
                    sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
                }
                return sb.toString();
            } catch (Throwable t) {
                return null;
            }
        }

        static MqoModel load(String id, TextureResolver resolver) {
            if (id == null) {
                return null;
            }
            Path dir = dir();
            if (dir == null) {
                return null;
            }
            Path file = dir.resolve(id + ".bin");
            if (!Files.isRegularFile(file)) {
                return null;
            }
            try (java.io.DataInputStream in = new java.io.DataInputStream(
                    new java.util.zip.GZIPInputStream(Files.newInputStream(file)))) {
                if (in.readInt() != MAGIC || in.readInt() != VERSION) {
                    return null;
                }
                boolean voxel = in.readInt() != 0;
                int count = in.readInt();
                if (count <= 0 || count > 100_000) {
                    return null;
                }
                List<Batch> batches = new ArrayList<>(count);
                java.util.LinkedHashSet<ResourceLocation> textures = new java.util.LinkedHashSet<>();
                for (int i = 0; i < count; i++) {
                    Batch b = readBatch(in, resolver);
                    if (b == null) {
                        return null; // 壊れていたらパースし直す
                    }
                    batches.add(b);
                    textures.add(b.texture);
                }
                MqoModel model = new MqoModel(batches, new ArrayList<>(textures));
                model.voxelModel = voxel;
                return model;
            } catch (Throwable t) {
                return null; // 壊れたキャッシュは無視 (従来パースへフォールバック)
            }
        }

        static void store(String id, MqoModel model) {
            if (id == null || model == null) {
                return;
            }
            Path dir = dir();
            if (dir == null) {
                return;
            }
            Path file = dir.resolve(id + ".bin");
            // write collision file
            Path tmp = dir.resolve(id + "." + Thread.currentThread().getId() + ".tmp");
            try (java.io.DataOutputStream out = new java.io.DataOutputStream(
                    new java.util.zip.GZIPOutputStream(Files.newOutputStream(tmp)))) {
                out.writeInt(MAGIC);
                out.writeInt(VERSION);
                out.writeInt(model.voxelModel ? 1 : 0);
                out.writeInt(model.batches.size());
                for (Batch b : model.batches) {
                    writeBatch(out, b);
                }
            } catch (Throwable t) {
                try { Files.deleteIfExists(tmp); } catch (Throwable ignored) { }
                return;
            }
            try {
                Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (Throwable ignored) {
            }
        }

        private static void writeBatch(java.io.DataOutputStream out, Batch b) throws java.io.IOException {
            out.writeInt(b.order);
            out.writeUTF(b.groupName == null ? "" : b.groupName);
            out.writeUTF(b.textureSourcePath == null ? "" : b.textureSourcePath);
            // path model (NGTO block ) ResourceLocation …
            out.writeUTF(b.texture == null ? "" : b.texture.toString());
            byte[] topology=b.sourceQuads.toByteArray();out.writeInt(topology.length);out.write(topology);
            out.writeInt(b.materialId);
            out.writeBoolean(b.translucent);
            out.writeFloat(b.baseAlpha);
            out.writeFloat(b.baseColorR);
            out.writeFloat(b.baseColorG);
            out.writeFloat(b.baseColorB);
            out.writeBoolean(b.glassTranslucent);
            out.writeBoolean(b.texHasTranslucentPixels);
            out.writeBoolean(b.lightOptionDeclared);
            out.writeBoolean(b.noSubTextures);
            out.writeFloat(b.minU);
            out.writeFloat(b.maxU);
            out.writeFloat(b.minV);
            out.writeFloat(b.maxV);
            out.writeInt(b.vertexCount);
            out.writeInt(b.data.length);
            for (float f : b.data) {
                out.writeFloat(f);
            }
            float[] bias = b.biasNormals;
            out.writeInt(bias == null ? -1 : bias.length);
            if (bias != null) {
                for (float f : bias) {
                    out.writeFloat(f);
                }
            }
            java.util.BitSet mask = b.pass1Mask;
            out.writeInt(mask == null ? -1 : mask.length());
            if (mask != null) {
                long[] words = mask.toLongArray();
                out.writeInt(words.length);
                for (long w : words) {
                    out.writeLong(w);
                }
            }
        }

        private static Batch readBatch(java.io.DataInputStream in, TextureResolver resolver) throws Exception {
            int order = in.readInt();
            String groupName = in.readUTF();
            String texPath = in.readUTF();
            String texLoc = in.readUTF();
            int topologyBytes=in.readInt();if(topologyBytes<0||topologyBytes>(1<<24))return null;
            java.util.BitSet sourceQuads=java.util.BitSet.valueOf(in.readNBytes(topologyBytes));
            int materialId = in.readInt();
            boolean translucent = in.readBoolean();
            float baseAlpha = in.readFloat();
            float cr = in.readFloat();
            float cg = in.readFloat();
            float cb = in.readFloat();
            boolean glass = in.readBoolean();
            boolean texTrans = in.readBoolean();
            boolean lightOpt = in.readBoolean();
            boolean noSub = in.readBoolean();
            float minU = in.readFloat();
            float maxU = in.readFloat();
            float minV = in.readFloat();
            float maxV = in.readFloat();
            int vertexCount = in.readInt();
            int len = in.readInt();
            if (len < 0 || len > (1 << 26)) {
                return null;
            }
            float[] data = new float[len];
            for (int i = 0; i < len; i++) {
                data[i] = in.readFloat();
            }
            int biasLen = in.readInt();
            float[] bias = null;
            if (biasLen >= 0) {
                bias = new float[biasLen];
                for (int i = 0; i < biasLen; i++) {
                    bias[i] = in.readFloat();
                }
            }
            int maskLen = in.readInt();
            java.util.BitSet mask = null;
            if (maskLen >= 0) {
                int words = in.readInt();
                long[] arr = new long[words];
                for (int i = 0; i < words; i++) {
                    arr[i] = in.readLong();
                }
                mask = java.util.BitSet.valueOf(arr);
            }
            // path model (MQO/OBJ/Java ) …
            ResourceLocation loc;
            ResourceLocation[] emissive;
            ResourceLocation opaqueLoc;
            ResourceLocation windowLoc;
            if (!texPath.isEmpty() && resolver != null) {
                TextureInfo info = resolver.resolve(texPath);
                loc = info.location;
                emissive = info.emissiveTextures;
                opaqueLoc = info.opaqueLocation != null ? info.opaqueLocation : info.location;
                windowLoc = info.windowLocation != null ? info.windowLocation : info.location;
            } else {
                loc = ResourceLocation.tryParse(texLoc);
                if (loc == null) {
                    return null;
                }
                emissive = new ResourceLocation[0];
                opaqueLoc = loc;
                windowLoc = loc;
            }
            Batch b = new Batch(order, groupName, loc, emissive, data, vertexCount,
                materialId, translucent, minU, maxU, minV, maxV);
            b.lightOptionDeclared = lightOpt;
            b.noSubTextures = noSub;
            b.textureSourcePath = texPath;
            b.sourceQuads=sourceQuads;
            b.baseAlpha = baseAlpha;
            b.baseColorR = cr;
            b.baseColorG = cg;
            b.baseColorB = cb;
            b.glassTranslucent = glass;
            b.texHasTranslucentPixels = texTrans;
            b.pass1Mask = mask;
            b.biasNormals = bias;
            b.opaqueTexture = opaqueLoc;
            b.windowTexture = windowLoc;
            return b;
        }
    }

    public static final class MqoModel {
        /** script pathcount pass2/3/4 emissivetexture0/1/2 support */
        private static final int LEGACY_SCRIPT_PASS_COUNT = 5;

        /** emissivepath =front last = mode2= */
        private static boolean shouldRenderEmissivePass(Object entity, int pass) {
            // Legacy behavior.
            if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain) {
                int mode = rtmTrain.getTrainStateData(
                        jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light.id);
                int dir = rtmTrain.getTrainDirection();
                boolean frontEmpty = rtmTrain.getConnectedTrain(dir) == null;
                boolean backEmpty = rtmTrain.getConnectedTrain(1 - dir) == null;
                jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = rtmTrain.getConfig();
                boolean single = cfg != null && cfg.isSingleTrain && frontEmpty && backEmpty;
                return switch (pass) {
                    case 2 -> mode == 0 || mode == 1;
                    case 3 -> single ? (mode == 1 && dir == 0) || mode == 2
                                     : (mode == 1 && frontEmpty) || mode == 2;
                    case 4 -> single ? (mode == 1 && dir == 1) || mode == 2
                                     : (mode == 1 && !frontEmpty && backEmpty) || mode == 2;
                    default -> true;
                };
            }
            return true;
        }
        private final List<Batch> batches;
        private final Map<String, List<Batch>> batchesByNormalizedGroup;

        private final ScriptModel scriptModel;
        private final Map<String, List<float[]>> groupQuadCornerCache = new ConcurrentHashMap<>();
        private final Map<String, net.minecraft.world.phys.Vec3> groupCenterCache = new ConcurrentHashMap<>();

        // down (down ) for Y XZrange delaycalculate cache
        private boolean voxelModel;
        private volatile float[] bodyCapRect; // {minX, minZ, maxX, maxZ, bottomY}
        /** PolygonModel.sizeBox {minX,minY,minZ,maxX,m */
        private volatile float[] sizeBox;

        /** PolygonModel.getSize() */
        public float[] getSizeBox() {
            float[] cached = this.sizeBox;
            if (cached != null) {
                return cached;
            }
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
            boolean any = false;
            for (Batch b : batches) {
                if (b == null || b.data == null || b.vertexCount <= 0) {
                    continue;
                }
                for (int i = 0; i < b.vertexCount; i++) {
                    int o = i * 8;
                    float x = b.data[o], y = b.data[o + 1], z = b.data[o + 2];
                    if (x < minX) minX = x; if (x > maxX) maxX = x;
                    if (y < minY) minY = y; if (y > maxY) maxY = y;
                    if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
                    any = true;
                }
            }
            float[] box = any
                ? new float[]{minX, minY, minZ, maxX, maxY, maxZ}
                : new float[]{-0.5F, 0.0F, -0.5F, 0.5F, 2.0F, 0.5F};
            this.sizeBox = box;
            return box;
        }
        private volatile boolean bodyCapComputed;
        private final boolean hasTranslucent;
        private final boolean hasOpaque;
        private final int translucentCount;
        private final int totalVertices;
        private final boolean hasLegacyLights;
        private final boolean hasLightOpt;
        private final boolean hasEmissive;
        private final Set<String> originalGroupNames;
        private final int[] uniqueMaterialIds;

        public MqoModel(List<Batch> batches, List<ResourceLocation> materialTextures) {
            // ★ original : original ModelObject.renderWithTexture …
            batches = new ArrayList<>(batches);
            batches.sort(java.util.Comparator.<Batch>comparingInt(b -> b.materialId)
                .thenComparingInt(b -> b.order));
            this.batches = batches;
            this.batchesByNormalizedGroup = buildBatchIndex(batches);
            this.scriptModel = new ScriptModel(materialTextures);

            boolean t = false, o = false, ll = false, lo = false, em = false;
            int tc = 0, vc = 0;
            Set<String> gNames = new LinkedHashSet<>();
            int[] matBuf = new int[batches.size()];
            int matCount = 0;
            int lastMat = Integer.MIN_VALUE;
            for (Batch b : batches) {
                if (b.translucent) {
                    t = true;
                    tc++;
                } else {
                    o = true;
                }
                vc += b.vertexCount;
                if (b.emissiveTextures.length > 0) {
                    ll = true;
                    em = true;
                }
                if (b.lightOptionDeclared) {
                    lo = true;
                }
                if (b.groupName != null && !b.groupName.isBlank()) {
                    gNames.add(b.groupName);
                }
                if (b.materialId != lastMat) {
                    matBuf[matCount++] = b.materialId;
                    lastMat = b.materialId;
                }
            }
            this.hasTranslucent = t;
            this.hasOpaque = o;
            this.translucentCount = tc;
            this.totalVertices = vc;
            this.hasLegacyLights = ll;
            this.hasLightOpt = lo;
            this.hasEmissive = em;
            this.originalGroupNames = java.util.Collections.unmodifiableSet(gNames);
            this.uniqueMaterialIds = java.util.Arrays.copyOf(matBuf, matCount);
        }

        /** material matId texture ( subTextures[pass-2] ) */
        public ResourceLocation lightTextureFor(int matId, int pass) {
            for (Batch batch : this.batches) {
                if (batch.materialId == matId) {
                    return batch.emissiveTextureForPass(pass);
                }
            }
            return null;
        }

        /** texture for (VehicleScriptRenderers material ) */
        public java.util.List<Batch> batchesView() { return this.batches; }

        /** ( front ) group list railscript shouldRenderObject … */
        public java.util.Set<String> getOriginalGroupNames() {
            return this.originalGroupNames;
        }

        /** bogie wheel ( )group down AABBcalculate fromexclude */
        private static boolean isUnderTruckGroup(String lowerGroupName) {
            if (lowerGroupName == null || lowerGroupName.isBlank()) return true;
            return lowerGroupName.contains("bogie") || lowerGroupName.contains("truck")
                || lowerGroupName.contains("daisya") || lowerGroupName.contains("台車")
                || lowerGroupName.contains("wheel") || lowerGroupName.contains("sharin")
                || lowerGroupName.contains("車輪") || lowerGroupName.contains("pant")
                || lowerGroupName.contains("パンタ") || lowerGroupName.contains("rod")
                || lowerGroupName.contains("axle") || lowerGroupName.contains("spring")
                || lowerGroupName.contains("coupler") || lowerGroupName.contains("連結")
                || lowerGroupName.contains("brake");
        }

        /** {minX,minZ,maxX,maxZ,bottomY} delaycalculate */
        private float[] getBodyCapRect() {
            if (bodyCapComputed) return bodyCapRect;
            synchronized (this) {
                if (!bodyCapComputed) {
                    bodyCapRect = computeBodyCapRect();
                    bodyCapComputed = true;
                }
            }
            return bodyCapRect;
        }

        private float[] computeBodyCapRect() {
            float minX = Float.MAX_VALUE, minZ = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
            boolean any = false;
            for (Batch b : batches) {
                if (b == null || b.data == null || b.vertexCount <= 0) continue;
                if (isUnderTruckGroup(b.groupNameLower)) continue;
                for (int i = 0; i < b.vertexCount; i++) {
                    int o = i * 8;
                    float x = b.data[o], y = b.data[o + 1], z = b.data[o + 2];
                    if (x < minX) minX = x; if (x > maxX) maxX = x;
                    if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
                    if (y < minY) minY = y;
                    any = true;
                }
            }
            if (!any || maxX <= minX || maxZ <= minZ) return null;
            // width inner (outer prevent)
            float insetX = (maxX - minX) * 0.02F;
            float insetZ = (maxZ - minZ) * 0.02F;
            return new float[]{minX + insetX, minZ + insetZ, maxX - insetX, maxZ - insetZ, minY};
        }

        /** */
        private void renderBodyBottomCap(PoseStack poseStack, float lightFactor) {
            float[] r = getBodyCapRect();
            if (r == null) return;
            float minX = r[0], minZ = r[1], maxX = r[2], maxZ = r[3], y = r[4];
            Matrix4f mat = poseStack.last().pose();
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, getCapWhiteTexture());
            // down lightFactor brightness
            float g = 0.16F * lightFactor;
            RenderSystem.setShaderColor(g, g, g, 1.0F);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            BufferBuilder b = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            // 2 ( front OK) from
            capVertex(b, mat, minX, y, minZ); capVertex(b, mat, maxX, y, minZ);
            capVertex(b, mat, maxX, y, maxZ); capVertex(b, mat, minX, y, maxZ);
            capVertex(b, mat, minX, y, maxZ); capVertex(b, mat, maxX, y, maxZ);
            capVertex(b, mat, maxX, y, minZ); capVertex(b, mat, minX, y, minZ);
            BufferUploader.drawWithShader(b.buildOrThrow());
        }

        private static void capVertex(BufferBuilder b, Matrix4f mat, float x, float y, float z) {
            float tx = mat.m00()*x + mat.m10()*y + mat.m20()*z + mat.m30();
            float ty = mat.m01()*x + mat.m11()*y + mat.m21()*z + mat.m31();
            float tz = mat.m02()*x + mat.m12()*y + mat.m22()*z + mat.m32();
            b.addVertex(tx, ty, tz).setUv(0.5F, 0.5F).setColor(255, 255, 255, 255);
        }

        /** down MultiBufferSource ( enabled ) */
        private void renderBodyBottomCapBuffered(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay) {
            float[] r = getBodyCapRect();
            if (r == null) return;
            float minX = r[0], minZ = r[1], maxX = r[2], maxZ = r[3], y = r[4];
            PoseStack.Pose pose = poseStack.last();
            Matrix4f mat = pose.pose();
            VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid(getCapWhiteTexture()));
            int gray = 0x29; // 暗めグレー(41) アルベド。シェーダのライティングで陰影が付く。
            capVertexBuf(vc, mat, minX, y, minZ, gray, packedLight, overlay, 0, -1, 0);
            capVertexBuf(vc, mat, maxX, y, minZ, gray, packedLight, overlay, 0, -1, 0);
            capVertexBuf(vc, mat, maxX, y, maxZ, gray, packedLight, overlay, 0, -1, 0);
            capVertexBuf(vc, mat, minX, y, maxZ, gray, packedLight, overlay, 0, -1, 0);
            capVertexBuf(vc, mat, minX, y, maxZ, gray, packedLight, overlay, 0, 1, 0);
            capVertexBuf(vc, mat, maxX, y, maxZ, gray, packedLight, overlay, 0, 1, 0);
            capVertexBuf(vc, mat, maxX, y, minZ, gray, packedLight, overlay, 0, 1, 0);
            capVertexBuf(vc, mat, minX, y, minZ, gray, packedLight, overlay, 0, 1, 0);
        }

        private static void capVertexBuf(VertexConsumer vc, Matrix4f mat, float x, float y, float z,
                                          int gray, int packedLight, int overlay, float nx, float ny, float nz) {
            VertexWriter.addVertex(vc, mat, x, y, z)
                .setColor(gray, gray, gray, 255)
                .setUv(0.5F, 0.5F)
                .setOverlay(overlay)
                .setLight(packedLight)
                .setNormal(nx, ny, nz);
        }

        long estimateMemoryBytes() {
            long bytes = 512L;
            bytes += (long) batches.size() * 160L;
            for (Batch batch : batches) {
                bytes += 64L;
                bytes += (long) batch.data.length * Float.BYTES;
                if (batch.groupName != null) {
                    bytes += (long) batch.groupName.length() * 2L;
                }
            }
            bytes += (long) scriptModel.textures.length * 64L;
            return bytes;
        }

        private static Map<String, List<Batch>> buildBatchIndex(List<Batch> batches) {
            Map<String, List<Batch>> index = new HashMap<>();
            for (Batch batch : batches) {
                String key = normalizeBatchGroupName(batch.groupName);
                index.computeIfAbsent(key, ignored -> new ArrayList<>()).add(batch);
            }
            return index;
        }

        private static String normalizeBatchGroupName(String groupName) {
            return groupName == null ? "" : groupName.trim().toLowerCase(Locale.ROOT);
        }

        private ScriptEngine scriptEngine;
        private TrainScriptSystem.ScriptModelRenderer scriptRenderer;
        private Boolean hasLegacyRenderFunction;
        private boolean legacyScriptDisabled;
        private int legacyScriptFailureCount;
        private final boolean[] observedLegacyPassActivity = new boolean[LEGACY_SCRIPT_PASS_COUNT];
        private int legacyPassObservationMask;
        // pass last from callcount
        private final int[] passSinceRecheck = new int[LEGACY_SCRIPT_PASS_COUNT];
        private static final int PASS_RECHECK_INTERVAL = 40;  // 約1秒で再観測

        public void setScriptEngine(ScriptEngine engine, TrainScriptSystem.ScriptModelRenderer renderer) {
            this.scriptEngine = engine;
            this.scriptRenderer = renderer;
            this.hasLegacyRenderFunction = null;
            this.legacyScriptDisabled = false;
            this.legacyScriptFailureCount = 0;
            this.legacyPassObservationMask = 0;
            java.util.Arrays.fill(this.observedLegacyPassActivity, false);
        }

        public void setScriptEngine(Object engine) {
            if (engine instanceof ScriptEngine scriptEngine) {
                setScriptEngine(scriptEngine, null);
            }
        }

        public ScriptEngine getScriptEngine() {
            return scriptEngine;
        }

        public boolean hasRenderScript() {
            return scriptEngine != null;
        }

        public ScriptModel getScriptModel() {
            return scriptModel;
        }

        /** AABB {minX,minY,minZ,maxX,maxY,maxZ} vertex fromcalculate */
        public float[] computeBounds() {
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
            for (Batch b : batches) {
                if (b == null || b.data == null) continue;
                for (int i = 0; i < b.vertexCount; i++) {
                    int o = i * 8;
                    float x = b.data[o], y = b.data[o + 1], z = b.data[o + 2];
                    if (x < minX) minX = x; if (x > maxX) maxX = x;
                    if (y < minY) minY = y; if (y > maxY) maxY = y;
                    if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
                }
            }
            if (minX > maxX) return new float[]{-0.5f, 0f, -0.5f, 0.5f, 2f, 0.5f};
            return new float[]{minX, minY, minZ, maxX, maxY, maxZ};
        }

        public boolean hasGroupNamed(String groupName) {
            if (groupName == null || groupName.isBlank()) {
                return false;
            }
            for (Batch batch : batches) {
                if (batch.groupName != null && batch.groupName.equalsIgnoreCase(groupName)) {
                    return true;
                }
            }
            return false;
        }

        public net.minecraft.world.phys.Vec3 getGroupCenter(String groupName) {
            String normalized = normalizeBatchGroupName(groupName);
            if (normalized.isEmpty()) {
                return null;
            }
            return groupCenterCache.computeIfAbsent(normalized, key -> {
                List<Batch> groupBatches = batchesByNormalizedGroup.get(key);
                if (groupBatches == null || groupBatches.isEmpty()) {
                    return null;
                }
                double minX = Double.POSITIVE_INFINITY;
                double minY = Double.POSITIVE_INFINITY;
                double minZ = Double.POSITIVE_INFINITY;
                double maxX = Double.NEGATIVE_INFINITY;
                double maxY = Double.NEGATIVE_INFINITY;
                double maxZ = Double.NEGATIVE_INFINITY;
                for (Batch b : groupBatches) {
                    if (b == null || b.data == null) continue;
                    for (int i = 0; i < b.vertexCount; i++) {
                        int o = i * 8;
                        double x = b.data[o];
                        double y = b.data[o + 1];
                        double z = b.data[o + 2];
                        minX = Math.min(minX, x);
                        minY = Math.min(minY, y);
                        minZ = Math.min(minZ, z);
                        maxX = Math.max(maxX, x);
                        maxY = Math.max(maxY, y);
                        maxZ = Math.max(maxZ, z);
                    }
                }
                if (!Double.isFinite(minX) || !Double.isFinite(maxX)) {
                    return null;
                }
                return new net.minecraft.world.phys.Vec3(
                    (minX + maxX) * 0.5D,
                    (minY + maxY) * 0.5D,
                    (minZ + maxZ) * 0.5D
                );
            });
        }

        /** group 4 coordinates return */
        public java.util.List<float[]> getGroupQuadCorners(java.util.Set<String> groupNames) {
            java.util.List<float[]> out = new java.util.ArrayList<>();
            if (groupNames == null || groupNames.isEmpty()) return out;
            java.util.Set<String> norm = new java.util.HashSet<>();
            for (String g : groupNames) {
                if (g != null && !g.isBlank()) norm.add(normalizeBatchGroupName(g));
            }
            if (norm.isEmpty()) {
                return out;
            }
            String cacheKey = String.join(",", new java.util.TreeSet<>(norm));
            List<float[]> cached = groupQuadCornerCache.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            for (Batch b : batches) {
                if (b == null || b.data == null) continue;
                if (!norm.contains(normalizeBatchGroupName(b.groupName))) continue;
                for (int i = 0; i + 4 <= b.vertexCount; i += 4) {
                    float[] q = new float[12];
                    for (int c = 0; c < 4; c++) {
                        int o = (i + c) * 8;
                        q[c * 3] = b.data[o];
                        q[c * 3 + 1] = b.data[o + 1];
                        q[c * 3 + 2] = b.data[o + 2];
                    }
                    out.add(q);
                }
            }
            List<float[]> immutable = List.copyOf(out);
            groupQuadCornerCache.put(cacheKey, immutable);
            return immutable;
        }

        /** MQO wheel forbogie rendering preventcheck */
        public boolean hasOwnWheelGroups() {
            for (Batch batch : batches) {
                String g = batch.groupNameLower;
                if (g == null) continue;
                if (g.startsWith("wheel") || g.contains("動輪") || g.contains("車輪")) {
                    return true;
                }
            }
            return false;
        }

        /** model front bogie .ngtz vehicle bogie bogieM_F … */
        /** model (.ngto/.ngtz) */
        public boolean isVoxelModel() {
            return this.voxelModel;
        }

        public boolean hasOwnBogieGroups() {
            for (Batch batch : batches) {
                String g = batch.groupNameLower;
                if (g == null) continue;
                if (g.contains("bogie") || g.contains("daisya") || g.contains("daisha")
                        || g.contains("sharin") || g.contains("台車")) {
                    return true;
                }
            }
            return false;
        }

        /** modelinner group ( : trim + toLowerCase) return */
        public java.util.Set<String> getAllNormalizedGroupNames() {
            java.util.Set<String> result = new java.util.LinkedHashSet<>();
            for (Batch batch : batches) {
                if (batch.groupName != null && !batch.groupName.isBlank()) {
                    result.add(batch.groupName.trim().toLowerCase(java.util.Locale.ROOT));
                }
            }
            return result;
        }

        public boolean hasTranslucentBatches() {
            return this.hasTranslucent;
        }

        public boolean hasOpaqueBatches() {
            return this.hasOpaque;
        }

        public int getBatchCount() {
            return batches.size();
        }

        public int getTranslucentBatchCount() {
            return this.translucentCount;
        }

        public int getTotalVertexCount() {
            return this.totalVertices;
        }

        public boolean hasLegacyLightTextures() {
            return this.hasLegacyLights;
        }

        public void renderNamedGroups(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                      boolean translucent, Set<String> normalizedGroupNames,
                                      TrainScriptSystem.ScriptModelRenderer scriptRenderer) {
            renderNamedGroups(poseStack, buffer, packedLight, overlay, translucent, normalizedGroupNames,
                scriptRenderer, null);
        }

        /** RTM script ( exclude ) */
        public void renderNamedGroups(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                      boolean translucent, Set<String> normalizedGroupNames,
                                      TrainScriptSystem.ScriptModelRenderer scriptRenderer,
                                      Set<String> excludedGroups) {
            if (normalizedGroupNames == null || normalizedGroupNames.isEmpty()) {
                return;
            }
            List<Batch> ordered = renderListCache.get(normalizedGroupNames);
            if (ordered == null) {
                Set<Batch> selected = new LinkedHashSet<>();
                for (String name : normalizedGroupNames) {
                    List<Batch> batches = batchesByNormalizedGroup.get(name);
                    if (batches != null && !batches.isEmpty()) {
                        selected.addAll(batches);
                    }
                }
                if (selected.isEmpty()) {
                    ordered = java.util.Collections.emptyList();
                } else {
                    ordered = new ArrayList<>(selected);
                    ordered.sort(java.util.Comparator.comparingInt(batch -> batch.order));
                }
                renderListCache.put(normalizedGroupNames, ordered);
            }
            if (ordered.isEmpty()) {
                return;
            }
            // ★emissivepath opaque _light0 group pass0
            java.util.Set<String> covered = lightCoveredGroups;
            if (covered != null && !translucent) {
                List<Batch> filtered = null;
                for (int i = 0; i < ordered.size(); i++) {
                    Batch b = ordered.get(i);
                    if (covered.contains(b.normalizedKey()) && b.isLight0FullyOpaque()) {
                        if (filtered == null) {
                            filtered = new ArrayList<>(ordered.subList(0, i));
                        }
                    } else if (filtered != null) {
                        filtered.add(b);
                    }
                }
                if (filtered != null) {
                    if (filtered.isEmpty()) {
                        return;
                    }
                    ordered = filtered;
                }
            }
            Object entity = scriptRenderer != null ? scriptRenderer.getCurrentEntity() : null;
            // door_* exclude ignore ( )
            GroupPredicate exclusionFilter = (excludedGroups == null || excludedGroups.isEmpty())
                ? null
                : groupName -> {
                    String g = groupName == null ? "" : groupName.trim().toLowerCase(Locale.ROOT);
                    if (g.startsWith("door")) {
                        return true; // ドアは除外せず常に描く (スライドで開閉、開閉アニメを対称に)
                    }
                    return !excludedGroups.contains(g);
                };
            renderSelectedBatches(ordered, poseStack, buffer, packedLight, overlay, translucent,
                exclusionFilter, null, scriptRenderer, entity);
        }

        // Set→sort Batch cache every frame sort
        private final java.util.IdentityHashMap<Set<String>, List<Batch>> renderListCache = new java.util.IdentityHashMap<>();


        /** originalLIGHTpath legacyPass 2= inner /3=front /4= */
        public void renderNamedGroupsEmissive(PoseStack poseStack, MultiBufferSource buffer,
                                              int packedLight, int overlay,
                                              Set<String> normalizedGroupNames, int legacyPass) {
            renderNamedGroupsEmissive(poseStack, buffer, packedLight, overlay, normalizedGroupNames, legacyPass, null);
        }

        public void renderNamedGroupsEmissive(PoseStack poseStack, MultiBufferSource buffer,
                                              int packedLight, int overlay,
                                              Set<String> normalizedGroupNames, int legacyPass,
                                              GroupTransform groupTransform) {
            if (normalizedGroupNames == null || normalizedGroupNames.isEmpty() || legacyPass < 2) {
                return;
            }
            // Legacy behavior.
            boolean isLightON = legacyPass > 2 || packedLight == net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
            int light = isLightON ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
            float alpha = legacyPass > 2 ? 0.8F : 1.0F;
            boolean cullFaces = shouldCullModelFaces(null);
            float[] normalOut = new float[3];
            for (int materialId : this.uniqueMaterialIds) {
            for (String name : normalizedGroupNames) {
                List<Batch> groupBatches = batchesByNormalizedGroup.get(name);
                if (groupBatches == null || groupBatches.isEmpty()) {
                    continue;
                }
                // convert (group push/pop)
                String rawGroupName = groupBatches.get(0).groupName;
                boolean willTransform = groupTransform != null && groupTransform.mayModify(rawGroupName);
                if (willTransform) {
                    poseStack.pushPose();
                    groupTransform.apply(poseStack, rawGroupName);
                }
                try {
                PoseStack.Pose pose = poseStack.last();
                Matrix4f mat = pose.pose();
                Matrix3f norm = pose.normal();
                for (Batch batch : groupBatches) {
                    if (batch.materialId != materialId) continue;
                    // ★original ModelObject.renderWithTexture (1.12.2 jp/ngt/…
                    if (!batch.lightOptionDeclared) {
                        continue;
                    }
                    ResourceLocation tex;
                    if (batch.noSubTextures) {
                        // Legacy behavior.
                        tex = batch.texture;
                    } else {
                        // Legacy behavior.
                        tex = batch.emissiveTextureForPass(legacyPass);
                        if (tex == null) {
                            // Light ***_light*.png (JRCT_K…
                            continue;
                        }
                    }
                    boolean quads = !LegacyIrisGeometry.useTriangles(com.portofino.realtrainmodunofficial.client.ShaderCompat.active(), batch.hasVaryingNormals());
                    RenderType emissiveType = com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes
                            .modelLight(tex,isLightON,cullFaces, quads ? VertexFormat.Mode.QUADS : VertexFormat.Mode.TRIANGLES);
                    if (!PIN_CPU_TRANSFORM
                            && !com.portofino.realtrainmodunofficial.client.ShaderCompat.isShaderPackInUse()
                            && drawBatchWithEntityVbo(batch, emissiveType, poseStack, light, false, 1.0F, 1.0F, 1.0F, alpha)) {
                        continue;
                    }
                    VertexConsumer vc = com.portofino.realtrainmodunofficial.client.render.LegacyShaderAttributes.wrap(buffer.getBuffer(emissiveType));
                    int[] indices=batch.triangleIndices();
                    for(int submitted=0;submitted<(quads?batch.vertexCount:indices.length);submitted++) {
                        int i=quads?submitted:indices[submitted];
                        int o = i * 8;
                        float x = batch.data[o], y = batch.data[o + 1], z = batch.data[o + 2];
                        float nx = batch.data[o + 3], ny = batch.data[o + 4], nz = batch.data[o + 5];
                        float u = batch.data[o + 6], v = batch.data[o + 7];
                        // All body passes submit identical coordinates with…
                        float tnx = norm.m00() * nx + norm.m10() * ny + norm.m20() * nz;
                        float tny = norm.m01() * nx + norm.m11() * ny + norm.m21() * nz;
                        float tnz = norm.m02() * nx + norm.m12() * ny + norm.m22() * nz;
                        normalizeNormal(tnx, tny, tnz, normalOut);
                        VertexWriter.addVertex(vc, mat, x, y, z)
                            .setColor(1.0F, 1.0F, 1.0F, alpha)
                            .setUv(u, v)
                            .setOverlay(overlay)
                            .setLight(light)
                            .setNormal(normalOut[0], normalOut[1], normalOut[2]);
                    }
                }
                } finally {
                    if (willTransform) {
                        poseStack.popPose();
                    }
                }
            }
            }
        }

        /** (0..1) */
        private static float glowDarkness(int packedLight) {
            float skyMul = 1.0F;
            net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
            if (level != null) {
                skyMul = 1.0F - Math.min(11, level.getSkyDarken()) / 11.0F;
            }
            int block = net.minecraft.client.renderer.LightTexture.block(packedLight);
            int sky = net.minecraft.client.renderer.LightTexture.sky(packedLight);
            float ambient = Math.max(block, sky * skyMul) / 15.0F;
            float d = 1.0F - Math.min(1.0F, ambient);
            return d * d;
        }

        /** up prevent */
        private static final float GLOW_MAX_EXPAND = 0.35F;

        /** emissive ( ) */
        private static void emitGlowShell(VertexConsumer vc, Matrix4f mat, Matrix3f norm, Batch batch,
                                          float scale, float lift, float alpha, int overlay, float[] normalOut) {
            for (int q = 0; q + 3 < batch.vertexCount; q += 4) {
                int base = q * 8;
                float cx = 0.0F, cy = 0.0F, cz = 0.0F;
                for (int i = 0; i < 4; i++) {
                    int o = base + i * 8;
                    cx += batch.data[o];
                    cy += batch.data[o + 1];
                    cz += batch.data[o + 2];
                }
                cx *= 0.25F;
                cy *= 0.25F;
                cz *= 0.25F;
                for (int i = 0; i < 4; i++) {
                    int o = base + i * 8;
                    float dx = batch.data[o] - cx;
                    float dy = batch.data[o + 1] - cy;
                    float dz = batch.data[o + 2] - cz;
                    float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                    // up small ( emissive prevent)
                    float grow = Math.min(dist * (scale - 1.0F), GLOW_MAX_EXPAND);
                    float factor = dist > 1.0E-4F ? (dist + grow) / dist : 1.0F;
                    float nx = batch.data[o + 3], ny = batch.data[o + 4], nz = batch.data[o + 5];
                    float inv = (float) (1.0D / Math.sqrt(Math.max(1.0E-8F, nx * nx + ny * ny + nz * nz)));
                    float x = cx + dx * factor + nx * inv * lift;
                    float y = cy + dy * factor + ny * inv * lift;
                    float z = cz + dz * factor + nz * inv * lift;
                    float tnx = norm.m00() * nx + norm.m10() * ny + norm.m20() * nz;
                    float tny = norm.m01() * nx + norm.m11() * ny + norm.m21() * nz;
                    float tnz = norm.m02() * nx + norm.m12() * ny + norm.m22() * nz;
                    normalizeNormal(tnx, tny, tnz, normalOut);
                    VertexWriter.addVertex(vc, mat, x, y, z)
                        .setColor(1.0F, 1.0F, 1.0F, alpha)
                        .setUv(batch.data[o + 6], batch.data[o + 7])
                        .setOverlay(overlay)
                        .setLight(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT)
                        .setNormal(normalOut[0], normalOut[1], normalOut[2]);
                }
            }
        }


        /** model emissive (Light) material 1 */
        /** Light option ( modelObj.light) */
        public boolean hasLightOption() {
            return this.hasLightOpt;
        }

        public boolean hasEmissiveBatches() {
            return this.hasEmissive;
        }

        /** group emissivepath Light material ***_light0/1/2.png … */
        public void renderAllGroupsEmissive(PoseStack poseStack, MultiBufferSource buffer,
                                            int packedLight, int overlay, int legacyPass,
                                            GroupPredicate groupFilter) {
            renderAllGroupsEmissive(poseStack, buffer, packedLight, overlay, legacyPass, groupFilter, null);
        }

        public void renderAllGroupsEmissive(PoseStack poseStack, MultiBufferSource buffer,
                                            int packedLight, int overlay, int legacyPass,
                                            GroupPredicate groupFilter, GroupTransform groupTransform) {
            if (legacyPass < 2 || batchesByNormalizedGroup.isEmpty()) {
                return;
            }
            Set<String> names;
            if (groupFilter == null) {
                names = batchesByNormalizedGroup.keySet();
            } else {
                names = new LinkedHashSet<>();
                for (Map.Entry<String, List<Batch>> e : batchesByNormalizedGroup.entrySet()) {
                    List<Batch> list = e.getValue();
                    if (!list.isEmpty() && groupFilter.shouldRender(list.get(0).groupName)) {
                        names.add(e.getKey());
                    }
                }
            }
            renderNamedGroupsEmissive(poseStack, buffer, packedLight, overlay, names, legacyPass, groupTransform);
        }

        /** model GPU VBO all (cache ) */
        public void closeGpuResources() {
            if (com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
                for (Batch b : batches) {
                    b.closeVbosNow();
                }
            } else {
                com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(() -> {
                    for (Batch b : batches) {
                        b.closeVbosNow();
                    }
                });
            }
        }

        private Boolean cachedHasLightGroups;

        /** (name light include)group */
        static boolean isLightGroupName(String lowerGroupName) {
            return lowerGroupName != null && lowerGroupName.contains("light");
        }

        /** group true LIGHTpath */
        public boolean hasScriptLightGroups() {
            Boolean c = cachedHasLightGroups;
            if (c == null) {
                boolean found = false;
                for (Batch b : batches) {
                    if (isLightGroupName(b.groupNameLower)) {
                        found = true;
                        break;
                    }
                }
                c = found;
                cachedHasLightGroups = c;
            }
            return c;
        }

        /** opaque ( ) */



        private boolean executeScript(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay, int pass, Object entity) {
            if (scriptEngine == null || legacyScriptDisabled) {
                return false;
            }
            try {
                if (scriptRenderer != null) {
                    scriptRenderer.setRenderContext(poseStack, buffer, packedLight, overlay, pass, entity);
                }
                // ★ (GLRecorder) script glRotatef/glTra…
                jp.ngt.ngtlib.renderer.GL11Facade.setFallbackPose(poseStack);
                // RTM script model.renderPart("...") rendering
                if (scriptModel != null && scriptRenderer != null) {
                    scriptModel.setActiveRenderer(scriptRenderer);
                }
                if (scriptRenderer != null) {
                    // renderLightEffectS rendering
                    TrainScriptSystem.ScriptModelRenderer.setActiveLightTarget(scriptRenderer);
                    // ActionParts ID for list
                    com.portofino.realtrainmodunofficial.client.ActionPartsPicker
                        .record(entity, null, scriptRenderer);
                }
                // ★ color vertex replay …
                boolean pickCapture = false;
                if (pickCapture) {
                    com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.begin(scriptRenderer);
                }
                try {
                // ★script execute count RTMU (script )
                if (scriptEngine instanceof ScriptEngine engine) {
                    int renderedBatchesBefore = scriptRenderer != null ? scriptRenderer.getRenderedBatchCount() : 0;
                    // RTM script entity.getBogie(n) / entity.field_7…
                    Object scriptEntity = scriptRenderer != null ? scriptRenderer.scriptEntityFor(entity) : entity;
                    engine.put("poseStack", null);
                    engine.put("pass", pass);
                    engine.put("entity", scriptEntity);
                    engine.put("executer", scriptEntity);
                    engine.put("executor", scriptEntity);
                    if (hasLegacyRenderFunction == null) {
                        Object renderType = engine.eval("typeof render");
                        hasLegacyRenderFunction = "function".equals(renderType)
                            || (renderType != null && "function".equals(renderType.toString()));
                    }
                    if (Boolean.TRUE.equals(hasLegacyRenderFunction)) {
                        boolean rendered;
                        if (engine instanceof Invocable invocable) {
                            try {
                                invocable.invokeFunction("render", scriptEntity, pass, null);
                                rendered = scriptRenderer == null || scriptRenderer.getRenderedBatchCount() > renderedBatchesBefore;
                                if (scriptRenderer != null) scriptRenderer.endRecording(rendered);
                                noteLegacyPassActivity(pass, rendered);
                                return rendered;
                            } catch (NoSuchMethodException ignored) {
                            }
                        }
                        engine.eval("render(entity, pass, null);");
                        rendered = scriptRenderer == null || scriptRenderer.getRenderedBatchCount() > renderedBatchesBefore;
                        if (scriptRenderer != null) scriptRenderer.endRecording(rendered);
                        noteLegacyPassActivity(pass, rendered);
                        return rendered;
                    }
                }
                } finally {
                    if (pickCapture) {
                        int pickedId = com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.finish();
                        com.portofino.realtrainmodunofficial.client.ActionPartsPicker.setHoveredId(entity, pickedId);
                    }
                }
            } catch (Exception e) {
                if (scriptRenderer != null) scriptRenderer.endRecording(false);
                // ★ : script disabled path
                legacyScriptFailureCount++;
                if (legacyScriptFailureCount >= 3) {
                    LOGGER.warn(
                        "Legacy model script failed on pass {} (retrying, no fallback).",
                        pass, e);
                } else {
                    LOGGER.warn(
                        "Legacy model script failed on pass {} ({}/3 before disabling).",
                        pass, legacyScriptFailureCount, e);
                }
            } finally {
                jp.ngt.ngtlib.renderer.GL11Facade.clearFallbackPose();
                if (scriptRenderer != null) {
                    // script pushMatrix/popMatrix end ma…
                    scriptRenderer.restoreMatrixDepth(0);
                    scriptRenderer.clearRenderContext();
                }
            }
            return false;
        }

        private void noteLegacyPassActivity(int pass, boolean rendered) {
            if (pass < 0 || pass >= LEGACY_SCRIPT_PASS_COUNT) {
                return;
            }
            legacyPassObservationMask |= 1 << pass;
            if (rendered) {
                observedLegacyPassActivity[pass] = true;
            }
        }


        private void renderInternal(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                    boolean translucent, GroupPredicate groupFilter, GroupTransform groupTransform,
                                    TrainScriptSystem.ScriptModelRenderer scriptRenderer, Object entity) {
            Object renderEntity = entity != null ? entity
                    : com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle();
            if (translucent && scriptEngine == null
                    && renderEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase
                    && com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers.deferBakedAlpha(
                        poseStack, (savedPose, target) -> renderSelectedBatches(this.batches, savedPose, target,
                            packedLight, overlay, true, groupFilter, groupTransform, scriptRenderer, renderEntity))) return;
            renderSelectedBatches(this.batches, poseStack, buffer, packedLight, overlay, translucent, groupFilter, groupTransform, scriptRenderer, entity);
        }

        private void renderSelectedBatches(List<Batch> selectedBatches, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                           boolean translucent, TrainScriptSystem.ScriptModelRenderer scriptRenderer, Object entity) {
            renderSelectedBatches(selectedBatches, poseStack, buffer, packedLight, overlay, translucent, null, null, scriptRenderer, entity);
        }

        private void renderSelectedBatches(List<Batch> selectedBatches, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                           boolean translucent, GroupPredicate groupFilter, GroupTransform groupTransform,
                                           TrainScriptSystem.ScriptModelRenderer scriptRenderer, Object entity) {
            // ★ front directly GL (fullbright) shadow mod …
            if (scriptEngine == null && groupTransform != null) {
                selectedBatches = new ArrayList<>(selectedBatches);
                selectedBatches.sort(java.util.Comparator.<Batch>comparingInt(b -> b.materialId)
                        .thenComparingInt(b -> groupTransform.drawOrder(b.groupName)).thenComparingInt(b -> b.order));
            }
            // keep value set skip
            int gr = scriptRenderer != null ? scriptRenderer.getColorRed255()   : 255;
            int gg = scriptRenderer != null ? scriptRenderer.getColorGreen255() : 255;
            int gb = scriptRenderer != null ? scriptRenderer.getColorBlue255()  : 255;
            int ga = scriptRenderer != null ? scriptRenderer.applyAlpha255(255) : 255;
            int lastBlendMode = -1; // 0=disabled, 1=blend(depthMask=false), 2=cutout(de…
            int lastCullMode = -1;  // 0=両面(cull無効), 1=片面(cull有効)。batch ごとに切替。
            boolean useCull = shouldCullModelFaces(entity);
            for (Batch batch : selectedBatches) {
                if (groupFilter != null && !groupFilter.shouldRender(batch.groupName)) {
                    continue;
                }
                int scriptPassNow = scriptRenderer != null ? scriptRenderer.getCurrentPass() : 0;
                if (translucent && !batch.translucent && scriptPassNow < 2) continue;
                // Legacy behavior.
                boolean colAlphaGlass = batch.translucent && batch.baseAlpha < 0.999F;
                if (!translucent && scriptPassNow < 2 && colAlphaGlass) {
                    continue;
                }
                if (scriptRenderer != null) {
                    scriptRenderer.currentMatId = batch.materialId;
                    scriptRenderer.onBatchRendered();
                }
                boolean willTransform = groupTransform != null && groupTransform.mayModify(batch.groupName);
                if (willTransform) {
                    poseStack.pushPose();
                }
                try {
                    if (willTransform) {
                        groupTransform.apply(poseStack, batch.groupName);
                    }

                    int scriptPass = scriptRenderer != null ? scriptRenderer.getCurrentPass() : 0;
                    boolean scriptTexture = scriptRenderer != null && scriptRenderer.getBoundTexture() != null;
                    ResourceLocation emissiveTexture = !scriptTexture && scriptPass >= 2 ? batch.emissiveTextureForPass(scriptPass) : null;
                    if (scriptPass >= 2 && !scriptTexture && emissiveTexture == null) {
                        continue;
                    }
                    String lowerGroupName = batch.groupNameLower;
                    // KaizPatchX 1.7.10 RenderVehicleBase.doRender …
                    ResourceLocation texture = scriptTexture
                        ? scriptRenderer.getBoundTexture()
                        : (emissiveTexture != null ? emissiveTexture
                            : batch.texture);

                    float depthBias = 0.0F;
                    boolean needsBlend = translucent || scriptPassNow >= 2;

                    int scriptRed   = scriptRenderer != null ? scriptRenderer.getColorRed255()   : 255;
                    int scriptGreen = scriptRenderer != null ? scriptRenderer.getColorGreen255() : 255;
                    int scriptBlue  = scriptRenderer != null ? scriptRenderer.getColorBlue255()  : 255;
                    int scriptAlpha = scriptRenderer != null ? scriptRenderer.applyAlpha255(255) : 255;
                    // material col opaque ( a<1 translucent )
                    if (batch.baseAlpha < 0.999F) {
                        scriptAlpha = Math.round(scriptAlpha * batch.baseAlpha);
                    }
                    // material col RGB (color )
                    if (batch.baseColorR < 0.999F || batch.baseColorG < 0.999F || batch.baseColorB < 0.999F) {
                        scriptRed   = Math.round(scriptRed   * batch.baseColorR);
                        scriptGreen = Math.round(scriptGreen * batch.baseColorG);
                        scriptBlue  = Math.round(scriptBlue  * batch.baseColorB);
                    }

                    // Lightmap-aware path: block entities (rails, insta…
                    boolean cullThisBatch = useCull;
                    // vehicle pass1 Forge depthMask(false) inheritance
                    RenderType renderType;
                    // Legacy behavior.
                    boolean useTriangles = LegacyIrisGeometry.useTriangles(com.portofino.realtrainmodunofficial.client.ShaderCompat.active(), batch.hasVaryingNormals());
                    if (needsBlend) {
                        // ★translucent ( )
                        renderType = com.portofino.realtrainmodunofficial.client.render.RtmuRenderTypes
                                .legacyAlphaBlend(texture, cullThisBatch);
                    } else if (useTriangles) {
                        renderType = cullThisBatch
                            ? com.portofino.realtrainmodunofficial.client.render.RtmuRenderTypes.entityCutoutTriangles(texture)
                            : com.portofino.realtrainmodunofficial.client.render.RtmuRenderTypes.entityCutoutNoCullTriangles(texture);
                    } else {
                        renderType = cullThisBatch ? RenderType.entityCutout(texture)
                            : RenderType.entityCutoutNoCull(texture);
                    }
                    Object renderEntity=entity!=null?entity:com.portofino.realtrainmodunofficial.client.DeferredTranslucentRenderer.currentVehicle();
                    if(scriptPassNow<2 && renderEntity instanceof jp.ngt.rtm.entity.train.EntityTrainBase) {
                        renderType=com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes.vehicle(
                                renderType,texture,needsBlend,cullThisBatch,true,useTriangles?VertexFormat.Mode.TRIANGLES:VertexFormat.Mode.QUADS,com.portofino.realtrainmodunofficial.client.render.LegacyColorBuffer.alpha(buffer,scriptAlpha)/255F);
                    } else {
                        renderType=com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes.select(
                                renderType,texture,needsBlend,cullThisBatch,true,useTriangles?VertexFormat.Mode.TRIANGLES:VertexFormat.Mode.QUADS);
                    }
                    // VBOfast (F8 VBO )
                    if (!PIN_CPU_TRANSFORM
                            && !captureMode
                            && scriptPassNow < 2
                            && groupTransform == null
                            && depthBias == 0.0F
                            && overlay == net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY
                            && (scriptRenderer == null || !scriptRenderer.hasUvWindow())
                            && !com.portofino.realtrainmodunofficial.client.render.InteriorLighting.isActive()
                            && !com.portofino.realtrainmodunofficial.client.ShaderCompat.isShaderPackInUse()
                            && drawBatchWithEntityVbo(batch, renderType, poseStack, packedLight, needsBlend,
                                scriptRed / 255.0F, scriptGreen / 255.0F, scriptBlue / 255.0F,
                                com.portofino.realtrainmodunofficial.client.render.LegacyColorBuffer.alpha(buffer, scriptAlpha) / 255.0F)) {
                        continue;
                    }
                    MultiBufferSource targetBuffer = buffer;
                    // ★pass1 front optimize …
                    float[] vData = batch.data;
                    float[] vBias = batch.biasNormals;
                    int vCount = batch.vertexCount;
                    if (vCount <= 0) {
                        continue;
                    }
                    VertexConsumer consumer = com.portofino.realtrainmodunofficial.client.render.LegacyShaderAttributes.wrap(targetBuffer.getBuffer(renderType));
                    PoseStack.Pose pose = poseStack.last();
                    Matrix4f mat = pose.pose();
                    Matrix3f norm = pose.normal();
                    float[] normalOut = new float[3];
                    int[] triangleIndices = batch.triangleIndices();
                    for (int submitted=0;submitted<(useTriangles?triangleIndices.length:batch.vertexCount);submitted++) {
                        int i=useTriangles?triangleIndices[submitted]:submitted;
                        int o = i * 8;
                        float x = vData[o], y = vData[o + 1], z = vData[o + 2];
                        float nx = vData[o + 3], ny = vData[o + 4], nz = vData[o + 5];
                        float u = vData[o + 6], v = vData[o + 7];
                        if (depthBias != 0.0F) {
                            // biasNormals ( position )
                            float bnx = nx, bny = ny, bnz = nz;
                            if (vBias != null) {
                                int bo = i * 3;
                                bnx = vBias[bo]; bny = vBias[bo + 1]; bnz = vBias[bo + 2];
                            }
                            float il = (float)(1.0D / Math.sqrt(Math.max(1.0E-8F, bnx*bnx + bny*bny + bnz*bnz)));
                            x += bnx*il*depthBias; y += bny*il*depthBias; z += bnz*il*depthBias;
                        }
                        if (scriptRenderer != null) {
                            u = scriptRenderer.mapU(u, batch.minU, batch.maxU);
                            v = scriptRenderer.mapV(v, batch.minV, batch.maxV);
                        }
                        float tnx = norm.m00()*nx + norm.m10()*ny + norm.m20()*nz;
                        float tny = norm.m01()*nx + norm.m11()*ny + norm.m21()*nz;
                        float tnz = norm.m02()*nx + norm.m12()*ny + norm.m22()*nz;
                        normalizeNormal(tnx, tny, tnz, normalOut);
                        // vertex Vector3f avoid(GC ) original enableCustomLighting…
                        int vr = scriptRed;
                        int vg = scriptGreen;
                        int vb = scriptBlue;
                        if (com.portofino.realtrainmodunofficial.client.render.InteriorLighting.isActive()) {
                            float f = com.portofino.realtrainmodunofficial.client.render
                                .InteriorLighting.factor(x, y, z, nx, ny, nz);
                            vr = Math.min(255, Math.round(vr * f
                                * com.portofino.realtrainmodunofficial.client.render.InteriorLighting.red()));
                            vg = Math.min(255, Math.round(vg * f
                                * com.portofino.realtrainmodunofficial.client.render.InteriorLighting.green()));
                            vb = Math.min(255, Math.round(vb * f
                                * com.portofino.realtrainmodunofficial.client.render.InteriorLighting.blue()));
                        }
                        VertexWriter.addVertex(consumer, mat, x, y, z)
                            .setColor(vr, vg, vb, scriptAlpha)
                            .setUv(u, v)
                            .setOverlay(overlay)
                            .setLight(packedLight)
                            .setNormal(normalOut[0], normalOut[1], normalOut[2]);
                    }
                } finally {
                    if (willTransform) {
                        poseStack.popPose();
                    }
                }
            }
        }

        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay) {
            render(poseStack, buffer, packedLight, overlay, null, null, null);
        }

        public void renderPreferScript(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                                       GroupPredicate groupFilter, GroupTransform groupTransform, Object entity) {
            // script baked 1 (2 rendering)
            boolean hasScript = scriptEngine != null;
            // opaque rear translucent deferTranslucent scriptrenderingdedicated
            boolean deferTrans = scriptRenderer != null;
            try {
                if (scriptRenderer != null) {
                    scriptRenderer.resetRenderStatistics();
                }
                if (deferTrans) {
                    scriptRenderer.setDeferTranslucent(true);
                }
                if (hasScript) {
                    // script render pass(0/1/2/3) call rendering prevent
                    for (int pass = 0; pass < LEGACY_SCRIPT_PASS_COUNT; pass++) {
                        // ★path RTMU (script )
                        if (pass >= 2 && !shouldRenderEmissivePass(entity, pass)) continue;
                        // ★pass1 AlphaBlend (original ModelObject.rende…
                        if (pass == 1 && !hasTranslucentBatches()
                                && !(scriptRenderer != null && scriptRenderer.hasAlphaPassContent())) {
                            continue;
                        }
                        poseStack.pushPose();
                        boolean emissivePass = pass >= 2 && (pass > 2 || !(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase));
                        int passLight = emissivePass ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
                        jp.ngt.ngtlib.renderer.GLRecorder activeRec = jp.ngt.ngtlib.renderer.GLRecorder.active();
                        if (emissivePass && activeRec != null) activeRec.brightness(0xF000F0);
                        try {
                            executeScript(poseStack, buffer, passLight, overlay, pass, entity);
                        } finally {
                            if (emissivePass && activeRec != null) activeRec.brightness(-1);
                            try { poseStack.popPose(); } catch (Throwable ignored) {}
                        }
                    }
                }
                // baked render filter (scriptedOpaqueGroups …
                GroupPredicate opaqueFilter = groupFilter;
                GroupPredicate translucentFilter = groupFilter;
                if (hasScript && scriptRenderer != null && bakedFilterLogCount < 3) {
                    bakedFilterLogCount++;
                }
                if (hasScript && scriptRenderer != null && scriptRenderer.hasScriptRenderedGroups()) {
                    opaqueFilter = groupName ->
                        (groupFilter == null || groupFilter.shouldRender(groupName))
                            && scriptRenderer.shouldRenderBakedGroup(groupName, false);
                    translucentFilter = groupName ->
                        (groupFilter == null || groupFilter.shouldRender(groupName))
                            && scriptRenderer.shouldRenderBakedGroup(groupName, true);
                }
                // bakedfront currentPass 0 return(emissivecheck apply )
                if (scriptRenderer != null) {
                    scriptRenderer.clearRenderContext();
                }
                // pass0 material (hasOpaqueBatches )
                if (hasOpaqueBatches() || hasTranslucentBatches()) {
                    renderInternal(poseStack, buffer, packedLight, overlay, false, opaqueFilter, groupTransform, scriptRenderer, entity);
                }
                if (hasTranslucentBatches() || (scriptRenderer != null && scriptRenderer.hasAlphaPassContent())) {
                    renderInternal(poseStack, buffer, packedLight, overlay, true, translucentFilter, groupTransform, scriptRenderer, entity);
                }
                // script vehicle emissivepath ( inner /front / )
                if (!hasScript && hasEmissiveBatches()) {
                    for (int pass = 2; pass < LEGACY_SCRIPT_PASS_COUNT; pass++) {
                        if (!shouldRenderEmissivePass(entity, pass)) {
                            continue;
                        }
                        int emissiveLight = (pass > 2 || !(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase))
                                ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
                        renderAllGroupsEmissive(poseStack, buffer, emissiveLight, overlay, pass, opaqueFilter, groupTransform);
                    }
                }
                // opaque(script + baked)renderingrear translucent last rendering
                if (deferTrans) {
                    scriptRenderer.flushDeferredTranslucent(poseStack, buffer);
                    scriptRenderer.setDeferTranslucent(false);
                }
            } finally {
                if (deferTrans) {
                    scriptRenderer.setDeferTranslucent(false);
                }
                if (scriptRenderer != null) {
                    scriptRenderer.clearRenderContext();
                }
            }
        }

        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay, GroupPredicate groupFilter) {
            render(poseStack, buffer, packedLight, overlay, groupFilter, null, null);
        }

        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay, GroupPredicate groupFilter, GroupTransform groupTransform) {
            render(poseStack, buffer, packedLight, overlay, groupFilter, groupTransform, null);
        }

        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay,
                           GroupPredicate groupFilter, GroupTransform groupTransform, Object entity) {
            boolean hasScript = scriptEngine != null;
            boolean scriptRendered = false;
            boolean deferTrans = true;
            try {
                if (scriptRenderer != null) {
                    scriptRenderer.resetRenderStatistics();
                }
                if (deferTrans && scriptRenderer != null) {
                    scriptRenderer.setDeferTranslucent(true);
                }
                if (hasScript) {
                    for (int pass = 0; pass < LEGACY_SCRIPT_PASS_COUNT; pass++) {
                        // emissivepath RTMU skip ( script ) inner /front /…
                        if (pass >= 2 && !shouldRenderEmissivePass(entity, pass)) continue;
                        // script poseStack (rotate/translate push…
                        poseStack.pushPose();
                        boolean emissivePass = pass >= 2 && (pass > 2 || !(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase));
                        int passLight = emissivePass ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
                        jp.ngt.ngtlib.renderer.GLRecorder activeRec = jp.ngt.ngtlib.renderer.GLRecorder.active();
                        if (emissivePass && activeRec != null) activeRec.brightness(0xF000F0);
                        try {
                            scriptRendered |= executeScript(poseStack, buffer, passLight, overlay, pass, entity);
                        } finally {
                            if (emissivePass && activeRec != null) activeRec.brightness(-1);
                            try { poseStack.popPose(); } catch (Throwable ignored) {}
                        }
                    }
                }
            } finally {
                if (scriptRenderer != null) {
                    scriptRenderer.clearRenderContext();
                }
            }
            GroupPredicate opaqueFilter = groupFilter;
            GroupPredicate translucentFilter = groupFilter;
            // baked render filter applystate visible
            if (hasScript && scriptRenderer != null && bakedFilterLogCount < 3) {
                bakedFilterLogCount++;
            }
            if (hasScript && scriptRenderer != null && scriptRenderer.hasScriptRenderedGroups()) {
                opaqueFilter = groupName ->
                    (groupFilter == null || groupFilter.shouldRender(groupName))
                        && scriptRenderer.shouldRenderBakedGroup(groupName, false);
                translucentFilter = groupName ->
                    (groupFilter == null || groupFilter.shouldRender(groupName))
                        && scriptRenderer.shouldRenderBakedGroup(groupName, true);
            }
            // Legacy behavior.
            if (hasOpaqueBatches() || hasTranslucentBatches()) {
                renderInternal(poseStack, buffer, packedLight, overlay, false, opaqueFilter, groupTransform, scriptRenderer, entity);
            }
            if (hasTranslucentBatches() || (scriptRenderer != null && scriptRenderer.hasAlphaPassContent())) {
                renderInternal(poseStack, buffer, packedLight, overlay, true, translucentFilter, groupTransform, scriptRenderer, entity);
            }
            // script vehicle emissivepath ( inner /front / )
            if (!hasScript && hasEmissiveBatches()) {
                for (int pass = 2; pass < LEGACY_SCRIPT_PASS_COUNT; pass++) {
                    if (!shouldRenderEmissivePass(entity, pass)) {
                        continue;
                    }
                    int emissiveLight = (pass > 2 || !(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase))
                            ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
                    renderAllGroupsEmissive(poseStack, buffer, emissiveLight, overlay, pass, opaqueFilter, groupTransform);
                }
            }
            if (deferTrans && scriptRenderer != null) {
                scriptRenderer.flushDeferredTranslucent(poseStack, buffer);
                scriptRenderer.setDeferTranslucent(false);
            }
        }

        private void renderColorOverlay(PoseStack poseStack, MultiBufferSource buffer, int overlay,
                                        GroupPredicate groupFilter, int red, int green, int blue, int alpha) {
            final float surfaceBias = 0.0025F;
            for (Batch batch : batches) {
                if (groupFilter != null && !groupFilter.shouldRender(batch.groupName)) continue;
                ResourceLocation texture = batch.texture != null ? batch.texture : fallbackTexture();
                VertexConsumer consumer = com.portofino.realtrainmodunofficial.client.render.LegacyShaderAttributes.wrap(
                    buffer.getBuffer(com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes.modelLight(
                        texture, true, true, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS)));
                PoseStack.Pose pose = poseStack.last();
                Matrix4f mat = pose.pose();
                Matrix3f norm = pose.normal();
                float[] normalized = new float[3];
                for (int i = 0; i < batch.vertexCount; i++) {
                    int o = i * 8;
                    float vx = batch.data[o];
                    float vy = batch.data[o + 1];
                    float vz = batch.data[o + 2];
                    float nx = batch.data[o + 3];
                    float ny = batch.data[o + 4];
                    float nz = batch.data[o + 5];
                    // biasNormals ( position )
                    float bnx = nx, bny = ny, bnz = nz;
                    if (batch.biasNormals != null) {
                        int bo = i * 3;
                        bnx = batch.biasNormals[bo]; bny = batch.biasNormals[bo + 1]; bnz = batch.biasNormals[bo + 2];
                    }
                    float localLength = (float) Math.sqrt(bnx * bnx + bny * bny + bnz * bnz);
                    if (localLength > 1.0E-6F) {
                        float scale = surfaceBias / localLength;
                        vx += bnx * scale;
                        vy += bny * scale;
                        vz += bnz * scale;
                    }
                    // emissive : normal diffuse /down 40% …
                    VertexWriter.addVertex(consumer, mat, vx, vy, vz)
                        .setColor(red, green, blue, alpha)
                        .setUv(batch.data[o + 6], batch.data[o + 7])
                        .setOverlay(overlay)
                        .setLight(0x00F000F0)
                        .setNormal(0.0F, 1.0F, 0.0F);
                }
            }
        }

        static java.lang.reflect.Field shaderLightDirsField;
        static boolean shaderLightDirsFailed;

        /** VBO due to rendering true=VBO rendering */
        private static final Matrix4f VBO_MV_SCRATCH = new Matrix4f();

        private static boolean drawBatchWithEntityVbo(Batch batch, RenderType renderType,
                                                      PoseStack poseStack, int packedLight, boolean pass1,
                                                      float r, float g, float b, float a) {
            com.mojang.blaze3d.vertex.VertexBuffer vbo = pass1
                ? batch.getOrBuildPass1EntityVbo(packedLight)
                : batch.getOrBuildEntityVbo(packedLight);
            if (vbo == null || vbo.isInvalid()) {
                return false;
            }
            Matrix4f poseMat = poseStack.last().pose();
            int props = poseMat.properties();
            boolean isIdentity = (props & org.joml.Matrix4fc.PROPERTY_IDENTITY) != 0;
            boolean rotateLights = !isIdentity && (props & org.joml.Matrix4fc.PROPERTY_TRANSLATION) == 0;
            org.joml.Vector3f origL0 = null;
            org.joml.Vector3f origL1 = null;
            if (rotateLights) {
                java.lang.reflect.Field field = shaderLightDirsField;
                if (field == null) {
                    if (shaderLightDirsFailed) {
                        return false;
                    }
                    try {
                        field = RenderSystem.class.getDeclaredField("shaderLightDirections");
                        field.setAccessible(true);
                        shaderLightDirsField = field;
                    } catch (Throwable t) {
                        shaderLightDirsFailed = true;
                        return false;
                    }
                }
                try {
                    Object dirsObj = field.get(null);
                    if (!(dirsObj instanceof org.joml.Vector3f[] dirs)
                        || dirs.length < 2 || dirs[0] == null || dirs[1] == null) {
                        return false;
                    }
                    origL0 = new org.joml.Vector3f(dirs[0]);
                    origL1 = new org.joml.Vector3f(dirs[1]);
                    org.joml.Matrix3f invRot = new org.joml.Matrix3f(poseStack.last().normal()).transpose();
                    RenderSystem.setShaderLights(
                        invRot.transform(new org.joml.Vector3f(origL0)),
                        invRot.transform(new org.joml.Vector3f(origL1)));
                } catch (Throwable t) {
                    return false;
                }
            }
            boolean tinted = r < 0.999F || g < 0.999F || b < 0.999F || a < 0.999F;
            try {
                if (tinted) {
                    RenderSystem.setShaderColor(r, g, b, a);
                }
                renderType.setupRenderState();
                try {
                    net.minecraft.client.renderer.ShaderInstance shader = RenderSystem.getShader();
                    if (shader == null) {
                        return false;
                    }
                    Matrix4f mv = isIdentity
                        ? RenderSystem.getModelViewMatrix()
                        : VBO_MV_SCRATCH.set(RenderSystem.getModelViewMatrix()).mul(poseMat);
                    vbo.bind();
                    vbo.drawWithShader(mv, RenderSystem.getProjectionMatrix(), shader);
                    com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                    return true;
                } finally {
                    renderType.clearRenderState();
                }
            } catch (Throwable t) {
                return false;
            } finally {
                if (tinted) {
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                }
                if (origL0 != null) {
                    RenderSystem.setShaderLights(origL0, origL1);
                }
            }
        }

        /** mesh rendering true=rendering */
        public static boolean drawMergedVbo(com.mojang.blaze3d.vertex.VertexBuffer vbo, RenderType renderType,
                                            PoseStack poseStack) {
            if (vbo == null || vbo.isInvalid()) {
                return false;
            }
            java.lang.reflect.Field field = shaderLightDirsField;
            if (field == null) {
                if (shaderLightDirsFailed) {
                    return false;
                }
                try {
                    field = RenderSystem.class.getDeclaredField("shaderLightDirections");
                    field.setAccessible(true);
                    shaderLightDirsField = field;
                } catch (Throwable t) {
                    shaderLightDirsFailed = true;
                    return false;
                }
            }
            org.joml.Vector3f origL0 = null;
            org.joml.Vector3f origL1 = null;
            try {
                Object dirsObj = field.get(null);
                if (!(dirsObj instanceof org.joml.Vector3f[] dirs)
                    || dirs.length < 2 || dirs[0] == null || dirs[1] == null) {
                    return false;
                }
                origL0 = new org.joml.Vector3f(dirs[0]);
                origL1 = new org.joml.Vector3f(dirs[1]);
                org.joml.Matrix3f invRot = new org.joml.Matrix3f(poseStack.last().normal()).transpose();
                RenderSystem.setShaderLights(
                    invRot.transform(new org.joml.Vector3f(origL0)),
                    invRot.transform(new org.joml.Vector3f(origL1)));
                renderType.setupRenderState();
                try {
                    net.minecraft.client.renderer.ShaderInstance shader = RenderSystem.getShader();
                    if (shader == null) {
                        return false;
                    }
                    Matrix4f mv = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose());
                    vbo.bind();
                    vbo.drawWithShader(mv, RenderSystem.getProjectionMatrix(), shader);
                    com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                    return true;
                } finally {
                    renderType.clearRenderState();
                }
            } catch (Throwable t) {
                return false;
            } finally {
                if (origL0 != null) {
                    RenderSystem.setShaderLights(origL0, origL1);
                }
            }
        }

        private static void softenNormalForVanilla(float nx, float ny, float nz, float[] out) {
            // up normal
            out[0] = 0.0F;
            out[1] = 1.0F;
            out[2] = 0.0F;
        }

        private static int resolveVertexLight(Object entity, String lowerGroupName, int packedLight) {
            return packedLight;
        }


        private static void normalizeNormal(float nx, float ny, float nz, float[] out) {
            float lenSq = nx * nx + ny * ny + nz * nz;
            if (lenSq <= 1.0E-8F) {
                out[0] = 0.0F;
                out[1] = 1.0F;
                out[2] = 0.0F;
                return;
            }
            float invLen = (float) (1.0D / Math.sqrt(lenSq));
            out[0] = nx * invLen;
            out[1] = ny * invLen;
            out[2] = nz * invLen;
        }

        private static boolean hasActiveShaderPipeline() {
            long now = System.currentTimeMillis();
            if (now < shaderPipelineCacheUntilMillis) {
                return shaderPipelineCacheValue;
            }
            boolean active = false;
            try {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object irisApi = irisApiClass.getMethod("getInstance").invoke(null);
                Object inUse = irisApiClass.getMethod("isShaderPackInUse").invoke(irisApi);
                if (inUse instanceof Boolean enabled) {
                    active = enabled;
                }
            } catch (Throwable ignored) {
            }
            shaderPipelineCacheValue = active;
            shaderPipelineCacheUntilMillis = now + 1000L;
            return active;
        }

        private static boolean shouldRenderReflectionOverlay(Object entity, Batch batch, String lowerGroupName, boolean scriptTexture) {
            return false;
        }

        private static boolean isGlassGroup(String lowerGroupName) {
            return lowerGroupName.contains("glass")
                || lowerGroupName.contains("window")
                || lowerGroupName.contains("wind");
        }

        private static boolean isLightGroup(String lowerGroupName) {
            return lowerGroupName.contains("light")
                || lowerGroupName.contains("lamp")
                || lowerGroupName.contains("marker");
        }

        private static boolean shouldUseGlassOnlyPass(Batch batch, String lowerGroupName) {
            if (batch == null || lowerGroupName == null || !batch.translucent) {
                return false;
            }
            // AlphaBlend
            return lowerGroupName.equals("alpha")
                || lowerGroupName.startsWith("alpha_")
                || lowerGroupName.contains("glass")
                || lowerGroupName.contains("window")
                || lowerGroupName.contains("wind");
        }



        private static boolean isInteriorGroup(String lowerGroupName) {
            return lowerGroupName.contains("seat")
                || lowerGroupName.contains("chair")
                || lowerGroupName.contains("bogie")
                || lowerGroupName.contains("wheel")
                || lowerGroupName.contains("pantograph")
                || lowerGroupName.contains("under")
                || lowerGroupName.contains("floor")
                || lowerGroupName.contains("panel");
        }

        private static boolean isBodyGroup(String lowerGroupName) {
            return !lowerGroupName.isBlank();
        }

        private static float getDepthBias(Batch batch, String lowerGroupName, boolean scriptTexture) {
            // ★original vertex original RenderVehicleBase / ModelObjec…
            return 0.0F;
        }


        private static boolean shouldForceLegacyAlphaCutout(Batch batch, String lowerGroupName, boolean scriptTexture) {
            if (batch == null || scriptTexture || !batch.translucent) {
                return false;
            }
            if (lowerGroupName.contains("mask") && !isLegacyDisplayGroup(lowerGroupName)) {
                return true;
            }
            // key group ( )
            if (isLegacyDisplayGroup(lowerGroupName) || isScriptDisplayGroup(lowerGroupName)) {
                return false;
            }
            boolean hasTransparencyKeyword = isLegacyTransparentGroupName(lowerGroupName);
            if (!hasTransparencyKeyword) {
                return true;
            }
            return false;
        }

        private static boolean shouldForceDisplayCutout(Batch batch, String lowerGroupName, boolean scriptTexture) {
            if (batch == null || scriptTexture || !batch.translucent) {
                return false;
            }
            return isLegacyDisplayGroup(lowerGroupName) || isScriptDisplayGroup(lowerGroupName);
        }

        private static boolean shouldForceCabCutout(Batch batch, String lowerGroupName, boolean scriptTexture) {
            if (batch == null || scriptTexture || !batch.translucent) {
                return false;
            }
            return isCabControlGroup(lowerGroupName) || lowerGroupName.equals("cabpanel");
        }

        private static boolean shouldForceShaderSafeCutout(Object entity, Batch batch, String lowerGroupName, boolean scriptTexture) {
            if (batch == null || scriptTexture || !batch.translucent || !hasActiveShaderPipeline()) {
                return false;
            }
            if (!(entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase) && !(entity instanceof InstalledObjectBlockEntity)) {
                return false;
            }
            if (isGlassGroup(lowerGroupName) || isLegacyDisplayGroup(lowerGroupName)) {
                return false;
            }
            return true;
        }

        private static boolean isLegacyDisplayGroup(String lowerGroupName) {
            if (lowerGroupName == null || lowerGroupName.isBlank()) {
                return false;
            }
            return lowerGroupName.equals("dest")
                || lowerGroupName.equals("type")
                || lowerGroupName.startsWith("dest") && lowerGroupName.length() > 4 && lowerGroupName.substring(4).chars().allMatch(Character::isDigit)
                || lowerGroupName.startsWith("type") && lowerGroupName.length() > 4 && lowerGroupName.substring(4).chars().allMatch(Character::isDigit);
        }

        private static boolean isScriptDisplayGroup(String lowerGroupName) {
            if (lowerGroupName == null || lowerGroupName.isBlank()) {
                return false;
            }
            return lowerGroupName.equals("sign")
                || lowerGroupName.startsWith("type_")
                || lowerGroupName.matches("s_[td][ab]\\d+");
        }

        private static boolean isCabControlGroup(String lowerGroupName) {
            if (lowerGroupName == null || lowerGroupName.isBlank()) {
                return false;
            }
            return lowerGroupName.equals("f")
                || lowerGroupName.equals("m")
                || lowerGroupName.equals("b")
                || lowerGroupName.equals("n")
                || lowerGroupName.equals("eb")
                || lowerGroupName.matches("b[1-7]")
                || lowerGroupName.matches("p[1-5]");
        }

        private static int computeReflectionAlpha(Matrix4f pose, float nx, float ny, float nz, float x, float y, float z, boolean glass) {
            float normalLenSq = nx * nx + ny * ny + nz * nz;
            if (normalLenSq <= 1.0E-8F) {
                return 0;
            }
            float normalInvLen = (float) (1.0D / Math.sqrt(normalLenSq));
            nx *= normalInvLen;
            ny *= normalInvLen;
            nz *= normalInvLen;

            float vx = pose.m00() * x + pose.m10() * y + pose.m20() * z + pose.m30();
            float vy = pose.m01() * x + pose.m11() * y + pose.m21() * z + pose.m31();
            float vz = pose.m02() * x + pose.m12() * y + pose.m22() * z + pose.m32();
            float viewLenSq = vx * vx + vy * vy + vz * vz;
            if (viewLenSq <= 1.0E-8F) {
                return 0;
            }
            float viewInvLen = (float) (1.0D / Math.sqrt(viewLenSq));
            vx = -vx * viewInvLen;
            vy = -vy * viewInvLen;
            vz = -vz * viewInvLen;

            float fresnel = 1.0F - Math.max(0.0F, nx * vx + ny * vy + nz * vz);
            fresnel *= fresnel;
            fresnel *= fresnel;
            float skyBias = Math.max(0.0F, ny) * 0.35F;
            float strength = glass ? 0.20F : 0.06F;
            float alpha = (fresnel * 0.8F + skyBias) * strength;
            int maxAlpha = glass ? 52 : 24;
            return Math.min(maxAlpha, Math.max(0, Math.round(alpha * 255.0F)));
        }


    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, GroupPredicate groupFilter) {
        if (model == null) return;
        model.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, groupFilter);
    }

    public static void renderModelWithoutScript(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int overlay, boolean translucent, GroupPredicate groupFilter, TrainScriptSystem.ScriptModelRenderer renderer) {
        if (model == null) return;
        model.renderInternal(poseStack, buffer, packedLight, overlay, translucent, groupFilter, null, renderer, null);
    }

    public static void renderModelWithoutScript(MqoModel model, PoseStack poseStack, MultiBufferSource buffer,
                                                int packedLight, int overlay, boolean translucent,
                                                GroupPredicate groupFilter, GroupTransform groupTransform, Object entity) {
        if (model == null) return;
        model.renderInternal(poseStack, buffer, packedLight, overlay, translucent, groupFilter, groupTransform, model.scriptRenderer, entity);
        if (!translucent && (model.hasLightOption() || model.hasEmissiveBatches())
                && !(entity instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase)) {
            model.renderAllGroupsEmissive(poseStack, buffer, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
                    overlay, jp.ngt.rtm.render.RenderPass.LIGHT.id, groupFilter, groupTransform);
        }
    }

    public static void renderModelColorOverlay(MqoModel model, PoseStack poseStack, MultiBufferSource buffer,
                                               int overlay, GroupPredicate groupFilter,
                                               int red, int green, int blue, int alpha) {
        if (model == null) return;
        model.renderColorOverlay(poseStack, buffer, overlay, groupFilter, red, green, blue, alpha);
    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, GroupPredicate groupFilter, GroupTransform groupTransform) {
        if (model == null) return;
        model.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, groupFilter, groupTransform);
    }

    public static void renderModel(MqoModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                   GroupPredicate groupFilter, GroupTransform groupTransform, Object entity) {
        if (model == null) return;
        model.renderPreferScript(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, groupFilter, groupTransform, entity);
    }

    private static final class Batch {
        final int order;
        final String groupName;
        final String groupNameLower;
        final ResourceLocation texture;
        final ResourceLocation[] emissiveTextures;
        final boolean translucent;
        public int batchMaterialId() { return this.materialId; }
        public ResourceLocation batchEmissiveForPass(int pass) { return this.emissiveTextureForPass(pass); }
        final int materialId;
        /** material col opaque (1.0=opaque) translucent <1 rendering colorα */
        float baseAlpha = 1.0F;
        /** material col RGB (color ) (1,1,1) outer rendering vertexcolor */
        float baseColorR = 1.0F;
        float baseColorG = 1.0F;
        float baseColorB = 1.0F;
        /** texture = translucent */
        boolean glassTranslucent = false;
        /** texture ( / ) */
        boolean texHasTranslucentPixels = false;
        /** pass1 color (MqoModelLoader#buildPass1M… */
        java.util.BitSet pass1Mask = null;
        /** depthBias for vertexnormal null vertexnormal */
        float[] biasNormals = null;
        /** RTM pass0(opaquerendering) for test texture */
        ResourceLocation opaqueTexture = null;
        /** RTM pass1(translucent) for onlytexture */
        ResourceLocation windowTexture = null;
        /** pass0 last framenumber */
        long lastOpaqueDrawFrame = -1L;
        final float[] data;
        final int vertexCount;
        private java.util.BitSet sourceQuads=new java.util.BitSet();
        private int[] submittedTriangles;
        private Boolean varyingNormals;
        boolean hasVaryingNormals() {
            if (varyingNormals == null) varyingNormals = LegacyIrisGeometry.hasVaryingNormals(data);
            return varyingNormals;
        }
        int[] triangleIndices() {
            if(submittedTriangles==null) {
                submittedTriangles=LegacyTriangleSubmission.indices(data,sourceQuads);
            }
            return submittedTriangles;
        }
        // scriptTexture=false frontcalculateresult
        boolean cachedForceCutoutNoScriptTex;
        float cachedDepthBiasNoScriptTex;
        boolean cachedComputed;
        final float minU;
        final float maxU;
        final float minV;
        final float maxV;
        /** cache for: texture path ( register ) */
        String textureSourcePath;

        // GPU VBO cache same batch every frame build C…

        /** TextureInfo#lightOptionDeclared */
        boolean lightOptionDeclared;
        /** TextureInfo#noSubTextures */
        boolean noSubTextures;

        /** group (emissivepath group for) delaycalculate */
        private String normalizedKeyCached;
        /** _light0 opaque delaycalculate */
        private Boolean light0OpaqueCached;

        String normalizedKey() {
            String k = normalizedKeyCached;
            if (k == null) {
                k = groupName == null ? "" : groupName.trim().toLowerCase(Locale.ROOT);
                normalizedKeyCached = k;
            }
            return k;
        }

        /** _light0 opaque */
        boolean isLight0FullyOpaque() {
            Boolean c = light0OpaqueCached;
            if (c == null) {
                ResourceLocation t = emissiveTextureForPass(jp.ngt.rtm.render.RenderPass.LIGHT.id);
                c = isFullyOpaqueEmissive(t);
                light0OpaqueCached = c;
            }
            return c;
        }

        Batch(int order, String groupName, ResourceLocation texture, ResourceLocation[] emissiveTextures, float[] data, int vertexCount, int materialId, boolean translucent,
              float minU, float maxU, float minV, float maxV) {
            this.order = order;
            this.groupName = groupName;
            this.groupNameLower = groupName == null ? "" : groupName.toLowerCase(Locale.ROOT);
            this.texture = texture;
            this.emissiveTextures = emissiveTextures == null ? new ResourceLocation[0] : emissiveTextures;
            this.translucent = translucent;
            this.materialId = materialId;
            this.data = data;
            this.vertexCount = vertexCount;
            this.minU = minU;
            this.maxU = maxU;
            this.minV = minV;
            this.maxV = maxV;
        }

        ResourceLocation emissiveTextureForPass(int pass) {
            int index = pass - 2;
            if (index < 0 || index >= emissiveTextures.length) {
                return null;
            }
            return emissiveTextures[index];
        }

        /** forVBO biasvalue cache (4 light-level slots to prevent thrashing across cars) */
        private static final int VBO_SLOTS = 4;
        private final com.mojang.blaze3d.vertex.VertexBuffer[] entityVbos = new com.mojang.blaze3d.vertex.VertexBuffer[VBO_SLOTS];
        private final int[] entityVboLights = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        private int entityVboNextSlot = 0;
        private boolean entityVboFailed;

        /** pass1 vertex (delaygenerate) */
        private float[] pass1Data;
        private float[] pass1BiasNormals;
        private int pass1VertexCount = -1;

        float[] pass1Data() {
            ensurePass1();
            return pass1Data;
        }

        /** #pass1Data support biasNormals ( for) */
        float[] pass1BiasNormals() {
            ensurePass1();
            return pass1BiasNormals;
        }

        int pass1VertexCount() {
            ensurePass1();
            return pass1VertexCount;
        }

        /** pass1 /UVrangeouter */
        private void ensurePass1() {
            if (pass1VertexCount >= 0) {
                return;
            }
            if (pass1Mask == null || data == null || vertexCount <= 0 || (vertexCount & 3) != 0) {
                pass1Data = data;
                pass1BiasNormals = biasNormals;
                pass1VertexCount = vertexCount;
                return;
            }
            float[] out = new float[data.length];
            float[] outBias = biasNormals != null ? new float[biasNormals.length] : null;
            int n = 0;
            for (int q = 0; q + 3 < vertexCount; q += 4) {
                float u0 = Float.MAX_VALUE, u1 = -Float.MAX_VALUE;
                float v0 = Float.MAX_VALUE, v1 = -Float.MAX_VALUE;
                for (int k = 0; k < 4; k++) {
                    int o = (q + k) * 8;
                    float u = data[o + 6];
                    float v = data[o + 7];
                    if (u < u0) u0 = u;
                    if (u > u1) u1 = u;
                    if (v < v0) v0 = v;
                    if (v > v1) v1 = v;
                }
                if (pass1MaskHits(u0, u1, v0, v1)) {
                    System.arraycopy(data, q * 8, out, n * 8, 32);
                    if (outBias != null) {
                        System.arraycopy(biasNormals, q * 3, outBias, n * 3, 12);
                    }
                    n += 4;
                }
            }
            pass1VertexCount = n;
            if (n == vertexCount) {
                pass1Data = data;
                pass1BiasNormals = biasNormals;
            } else {
                pass1Data = java.util.Arrays.copyOf(out, n * 8);
                pass1BiasNormals = outBias != null ? java.util.Arrays.copyOf(outBias, n * 3) : null;
            }
        }

        private boolean pass1MaskHits(float u0, float u1, float v0, float v1) {
            // UV [0,1] outer → safe
            if (!(u0 >= -0.001F && u1 <= 1.001F && v0 >= -0.001F && v1 <= 1.001F)) {
                return true;
            }
            int x0 = clampMaskIndex((int) Math.floor(u0 * PASS1_MASK_RES));
            int x1 = clampMaskIndex((int) Math.ceil(u1 * PASS1_MASK_RES));
            int y0 = clampMaskIndex((int) Math.floor(v0 * PASS1_MASK_RES));
            int y1 = clampMaskIndex((int) Math.ceil(v1 * PASS1_MASK_RES));
            for (int y = y0; y <= y1; y++) {
                int row = y * PASS1_MASK_RES;
                for (int x = x0; x <= x1; x++) {
                    if (pass1Mask.get(row + x)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private static int clampMaskIndex(int v) {
            return v < 0 ? 0 : Math.min(v, PASS1_MASK_RES - 1);
        }

        private final com.mojang.blaze3d.vertex.VertexBuffer[] pass1Vbos = new com.mojang.blaze3d.vertex.VertexBuffer[VBO_SLOTS];
        private final int[] pass1VboLights = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        private int pass1VboNextSlot = 0;

        com.mojang.blaze3d.vertex.VertexBuffer getOrBuildEntityVbo(int packedLight) {
            if (entityVboFailed || vertexCount <= 0) {
                return null;
            }
            return getOrBuildVboSlot(packedLight, data, triangleIndices(), entityVbos, entityVboLights, false);
        }

        com.mojang.blaze3d.vertex.VertexBuffer getOrBuildPass1EntityVbo(int packedLight) {
            if (entityVboFailed) {
                return null;
            }
            float[] p1Data = pass1Data();
            int p1Count = pass1VertexCount();
            if (p1Data == null || p1Count <= 0) {
                return null;
            }
            if (p1Data == data) {
                return getOrBuildEntityVbo(packedLight);
            }
            int[] indices = new int[(p1Count / 4) * 6];
            for (int q = 0, w = 0; q + 3 < p1Count; q += 4) {
                indices[w++] = q;
                indices[w++] = q + 1;
                indices[w++] = q + 2;
                indices[w++] = q;
                indices[w++] = q + 2;
                indices[w++] = q + 3;
            }
            return getOrBuildVboSlot(packedLight, p1Data, indices, pass1Vbos, pass1VboLights, true);
        }

        private com.mojang.blaze3d.vertex.VertexBuffer getOrBuildVboSlot(
                int packedLight, float[] srcData, int[] indices,
                com.mojang.blaze3d.vertex.VertexBuffer[] vbos, int[] lights, boolean pass1Slot) {
            for (int s = 0; s < VBO_SLOTS; s++) {
                com.mojang.blaze3d.vertex.VertexBuffer existing = vbos[s];
                if (existing != null && lights[s] == packedLight && !existing.isInvalid()) {
                    return existing;
                }
            }
            try {
                com.mojang.blaze3d.vertex.BufferBuilder bb = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(
                    com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES,
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY);
                for (int i : indices) {
                    int o = i * 8;
                    bb.addVertex(srcData[o], srcData[o + 1], srcData[o + 2])
                        .setColor(255, 255, 255, 255)
                        .setUv(srcData[o + 6], srcData[o + 7])
                        .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                        .setLight(packedLight)
                        .setNormal(srcData[o + 3], srcData[o + 4], srcData[o + 5]);
                }
                com.mojang.blaze3d.vertex.MeshData mesh = bb.build();
                if (mesh == null) {
                    return null;
                }
                int slot = -1;
                for (int s = 0; s < VBO_SLOTS; s++) {
                    if (vbos[s] == null || vbos[s].isInvalid()) {
                        slot = s;
                        break;
                    }
                }
                if (slot < 0) {
                    if (pass1Slot) {
                        slot = pass1VboNextSlot;
                        pass1VboNextSlot = (pass1VboNextSlot + 1) % VBO_SLOTS;
                    } else {
                        slot = entityVboNextSlot;
                        entityVboNextSlot = (entityVboNextSlot + 1) % VBO_SLOTS;
                    }
                }
                com.mojang.blaze3d.vertex.VertexBuffer vbo = vbos[slot];
                if (vbo == null || vbo.isInvalid()) {
                    vbo = new com.mojang.blaze3d.vertex.VertexBuffer(
                        com.mojang.blaze3d.vertex.VertexBuffer.Usage.STATIC);
                    vbos[slot] = vbo;
                }
                vbo.bind();
                vbo.upload(mesh);
                com.mojang.blaze3d.vertex.VertexBuffer.unbind();
                lights[slot] = packedLight;
                return vbo;
            } catch (Throwable t) {
                entityVboFailed = true;
                return null;
            }
        }


        /** GPU VBO (rendering call ) */
        void closeVbosNow() {
            for (int s = 0; s < VBO_SLOTS; s++) {
                if (entityVbos[s] != null) {
                    if (!entityVbos[s].isInvalid()) entityVbos[s].close();
                    entityVbos[s] = null;
                }
                entityVboLights[s] = Integer.MIN_VALUE;
                if (pass1Vbos[s] != null) {
                    if (!pass1Vbos[s].isInvalid()) pass1Vbos[s].close();
                    pass1Vbos[s] = null;
                }
                pass1VboLights[s] = Integer.MIN_VALUE;
            }
            entityVboNextSlot = 0;
            pass1VboNextSlot = 0;
            entityVboFailed = false;
        }
    }

    public static final class ScriptModel {
        public final ScriptMaterialTexture[] textures;
        /** jp.ngt.rtm.render.ModelObject.model model */
        public jp.ngt.ngtlib.renderer.model.PolygonModel model;
        // renderer keep(script from rendering for)
        private transient com.portofino.realtrainmodunofficial.script.TrainScriptSystem.ScriptModelRenderer activeRenderer;

        ScriptModel(List<ResourceLocation> materialTextures) {
            this.textures = new ScriptMaterialTexture[materialTextures.size()];
            for (int i = 0; i < materialTextures.size(); i++) {
                this.textures[i] = new ScriptMaterialTexture(new ScriptMaterial(materialTextures.get(i)));
            }
        }

        public void setActiveRenderer(com.portofino.realtrainmodunofficial.script.TrainScriptSystem.ScriptModelRenderer renderer) {
            this.activeRenderer = renderer;
        }

        // ---- RTM script for API ----
        public void renderPart(String group) {
            if (activeRenderer != null && group != null) activeRenderer.renderParts(group);
        }
        public void renderParts(Object groups) {
            if (activeRenderer != null && groups != null) activeRenderer.renderParts(groups);
        }
        public void renderAll() {
            // renderAll : string renderParts call specification
            if (activeRenderer != null) activeRenderer.renderParts("*");
        }
        public void renderOnly(Object groups) {
            if (activeRenderer != null && groups != null) activeRenderer.renderParts(groups);
        }
        public void render(Object groups) {
            renderParts(groups);
        }
    }

    public static final class ScriptMaterialTexture {
        public ScriptMaterial material;

        ScriptMaterialTexture(ScriptMaterial material) {
            this.material = material;
        }
    }

    public static final class ScriptMaterial {
        public Object texture;

        ScriptMaterial(ResourceLocation texture) {
            this.texture = new ScriptTexture(texture);
        }
    }

    public static final class ScriptTexture {
        public String namespace;
        public String domain;
        public String path;
        public String resourcePath;

        ScriptTexture(ResourceLocation resource) {
            this.namespace = resource.getNamespace();
            this.domain = this.namespace;
            this.path = resource.getPath();
            this.resourcePath = this.path;
        }

        public String func_110624_b() {
            return namespace;
        }

        public String func_110623_a() {
            return path;
        }
    }
}
