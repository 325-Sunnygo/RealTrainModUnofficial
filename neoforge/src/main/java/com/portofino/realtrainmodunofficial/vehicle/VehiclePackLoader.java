package com.portofino.realtrainmodunofficial.vehicle;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.rail.RailPackLoader;
import com.portofino.realtrainmodunofficial.util.PackTextDecoder;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 車両の JSON を読む */
public class VehiclePackLoader {
    private static final org.apache.logging.log4j.Logger LOGGER =
        org.apache.logging.log4j.LogManager.getLogger(VehiclePackLoader.class);
    private static final List<VehicleDefinition> LOADED = new ArrayList<>();
    private static final String GENERATED_SOUND_PACK_DIR = "generated_sound_pack";
    private static boolean loaded = false;

    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        LOADED.clear();

        loadFromModJar();

        java.util.List<jp.ngt.ngtlib.io.NGTFileLoader.PackEntry> entries =
            jp.ngt.ngtlib.io.NGTFileLoader.findPackEntries(VehiclePackLoader::isTrainJson);

        java.util.concurrent.ExecutorService executor;
        switch (jp.ngt.rtm.RTMConfig.loadSpeed) {
            case 1:
                executor = java.util.concurrent.Executors.newSingleThreadExecutor();
                break;
            case 3:
                executor = java.util.concurrent.Executors.newWorkStealingPool();
                break;
            default:
                executor = java.util.concurrent.Executors.newFixedThreadPool(
                    Math.max(Runtime.getRuntime().availableProcessors() / 3, 1));
                break;
        }
        try {
            for (jp.ngt.ngtlib.io.NGTFileLoader.PackEntry entry : entries) {
                if (!isAllowedContainer(entry.container())) {
                    continue;
                }
                String packName = entry.container().getFileName().toString();
                executor.submit(() -> {
                    try {
                        byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.readPackEntry(entry);
                        if (bytes != null) {
                            parseTrainJsonNow(bytes, packName, entry.entryName());
                        }
                    } catch (Throwable t) {
                        LOGGER.warn("Failed to load model json {} in {}: {}",
                            entry.entryName(), packName, t.toString());
                    }
                });
            }
        } finally {
            executor.shutdown();
        }
        try {
            executor.awaitTermination(Long.MAX_VALUE, java.util.concurrent.TimeUnit.NANOSECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        VehicleRegistry.setDefinitions(LOADED);
    }

    private static boolean isAllowedContainer(Path container) {
        String lowerName = container.getFileName() == null ? "" : container.getFileName().toString().toLowerCase(Locale.ROOT);
        if (GENERATED_SOUND_PACK_DIR.equalsIgnoreCase(lowerName)) {
            return false;
        }
        if (lowerName.contains("rtm-official-assets")) {
            return false;
        }
        if (lowerName.contains("kaizpatchx")) {
            return false;
        }
        return Files.isDirectory(container) || !com.portofino.realtrainmodunofficial.BundledPackStore.isOwnModJar(container);
    }

    private static void loadFromModJar() {
        try {
            var modFileEntry = ModList.get().getModFileById(RealTrainModUnofficial.MODID);
            if (modFileEntry == null) return;
            var modFile = modFileEntry.getFile();
            Path jsonDir = modFile.findResource("assets", "minecraft", "models", "json");
            if (jsonDir == null || !Files.isDirectory(jsonDir)) return;
            try (var stream = Files.list(jsonDir)) {
                stream.filter(Files::isRegularFile)
                    .forEach(p -> {
                        String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        if (!n.endsWith(".json")) {
                            return;
                        }
                        if (!n.startsWith("modeltrain_") && !n.startsWith("modelvehicle_")) {
                            return;
                        }
                        try {
                            byte[] bytes = Files.readAllBytes(p);
                            parseTrainJsonNow(bytes, RealTrainModUnofficial.MODID, p.getFileName().toString());
                        } catch (Exception e) {
                            LOGGER.warn("Failed to load bundled vehicle {}", p, e);
                        }
                    });
            }
        } catch (Throwable e) {
            LOGGER.warn("Could not load bundled car definitions", e);
        }
    }

    public static synchronized void reload() {
        loaded = false;
        load();
    }

    private static boolean isTrainJson(String entryName) {
        String normalized = normalize(entryName).toLowerCase(Locale.ROOT);
        if (!normalized.endsWith(".json")) {
            return false;
        }
        String leaf = normalized.substring(normalized.lastIndexOf('/') + 1);
        if (normalized.contains("/models/item/") || normalized.contains("/models/block/")) return false;
        boolean rtmStyleName = leaf.startsWith("modeltrain_") || leaf.startsWith("train_");
        boolean rtmVehicleStyleName = leaf.startsWith("modelvehicle_") || leaf.startsWith("vehicle_");
        boolean rtmStyleDir = normalized.contains("/json/") || normalized.contains("/models/json/");
        return rtmStyleName || rtmVehicleStyleName || rtmStyleDir;
    }

    private static String normalize(String raw) {
        return raw.replace('\\', '/');
    }

    private static void parseTrainJson(byte[] bytes, String packName, String sourcePath) {
        parseTrainJsonNow(bytes, packName, sourcePath);
    }
    private static void parseTrainJsonNow(byte[] bytes, String packName, String sourcePath) {
        try {
            String json = PackTextDecoder.decodeJson(bytes);
            String type = resolveModelType(normalize(sourcePath), json);
            if (type == null) {
                return; // 車両ではない
            }
            String name = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.registerModelset(type, json, packName + ":" + sourcePath);
            jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> set =
                jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet(type, name);
            publishDefinitionFromModelSet(set, packName, sourcePath, fallbackTrainId(sourcePath));
        } catch (Exception e) {
            LOGGER.warn("Failed to parse model json {} in {}: {}", sourcePath, packName, e.getMessage());
        }
    }

    private static String resolveModelType(String normalizedPath, String json) {
        String leaf = normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        String stem = leaf.endsWith(".json") ? leaf.substring(0, leaf.length() - 5) : leaf;
        String prefix = stem.split("_", 2)[0];
        switch (prefix) {
            case "modeltrain", "train" -> { return "ModelTrain"; }
            case "modelvehicle", "vehicle" -> { return "ModelVehicle"; }
            default -> { }
        }
        if (normalizedPath.contains("/json/") || normalizedPath.contains("/models/json/")) {
            if (json.contains("\"trainName\"")) return "ModelTrain";
            if (json.contains("\"vehicleType\"")) return "ModelVehicle";
        }
        return null;
    }

    private static void publishDefinitionFromModelSet(
            jp.ngt.rtm.modelpack.modelset.ModelSetBase set,
            String packName, String sourcePath, String fallbackId) {
        jp.ngt.rtm.modelpack.cfg.ModelConfig cfg = (jp.ngt.rtm.modelpack.cfg.ModelConfig) set.getConfig();
        boolean isTrain = cfg instanceof jp.ngt.rtm.modelpack.cfg.TrainConfig;
        jp.ngt.rtm.modelpack.cfg.TrainConfig trainCfg = isTrain ? (jp.ngt.rtm.modelpack.cfg.TrainConfig) cfg : null;
        jp.ngt.rtm.modelpack.cfg.VehicleConfig vehicleCfg =
            cfg instanceof jp.ngt.rtm.modelpack.cfg.VehicleConfig vc ? vc : null;
        jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig vb = cfg instanceof jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig v ? v : null;

        String id = cfg.getName();
        if (id == null || id.isBlank()) {
            id = fallbackId != null && !fallbackId.isBlank() ? fallbackId : "train";
        }
        String displayName = id;

        jp.ngt.rtm.modelpack.cfg.ModelConfig.ModelSource model =
            isTrain ? trainCfg.getModel() : (vehicleCfg != null ? vehicleCfg.model : null);
        String modelFile = model == null ? null : model.modelFile;
        if (modelFile == null || modelFile.isBlank()) {
            throw new jp.ngt.rtm.modelpack.ModelPackException("Can't load model (no modelFile)", sourcePath);
        }

        String buttonTexture = cfg.buttonTexture;
        Vec3 offset = toVec3(cfg.offset);
        float scale = cfg.scale;
        String scriptPath = model.rendererPath;
        if (scriptPath != null && scriptPath.isBlank()) {
            scriptPath = null;
        }
        String soundScriptPath = vb != null ? vb.soundScriptPath : null;

        String vehicleType = isTrain
            ? firstNonBlank(trainCfg.trainType, "")
            : firstNonBlank(vehicleCfg.vehicleType, "Car");

        List<VehicleDefinition.BogieDefinition> bogies = new ArrayList<>();
        if (isTrain) {
            float[][] bogiePos = trainCfg.getBogiePos();
            for (int i = 0; i < 2; i++) {
                jp.ngt.rtm.modelpack.cfg.ModelConfig.ModelSource bogieModel;
                try {
                    bogieModel = trainCfg.getBogieModel(i);
                } catch (RuntimeException ex) {
                    continue;
                }
                if (bogieModel == null || bogieModel.modelFile == null || bogieModel.modelFile.isBlank()) {
                    continue;
                }
                Vec3 position = (bogiePos != null && i < bogiePos.length && bogiePos[i] != null && bogiePos[i].length >= 3)
                    ? new Vec3(bogiePos[i][0], bogiePos[i][1], bogiePos[i][2]) : Vec3.ZERO;
                bogies.add(new VehicleDefinition.BogieDefinition(position));
            }
        }

        List<float[]> slotPositions = new ArrayList<>();
        if (vb != null && vb.getSlotPos() != null) {
            for (float[] p : vb.getSlotPos()) {
                if (p == null || p.length < 3) continue;
                float type = p.length >= 4 ? p[3] : 2.0F;
                slotPositions.add(new float[]{p[0], p[1], p[2], type});
            }
        }
        List<Vec3> playerPositions = new ArrayList<>();
        if (vb != null && vb.playerPos != null) {
            for (float[] p : vb.playerPos) {
                if (p != null && p.length >= 3) {
                    playerPositions.add(new Vec3(p[0], p[1], p[2]));
                }
            }
        }
        float trainDistance = isTrain ? trainCfg.trainDistance : 4.5F;
        List<VehicleDefinition.DoorAnimationDefinition> leftDoors = toDoorAnimations(vb == null ? null : vb.door_left);
        List<VehicleDefinition.DoorAnimationDefinition> rightDoors = toDoorAnimations(vb == null ? null : vb.door_right);

        List<Float> notchMaxSpeeds = toFloatList(isTrain ? trainCfg.maxSpeed : null);
        List<Float> notchAccelerations = toFloatList(isTrain ? trainCfg.accelerateions : null);
        List<Float> decelerations = toFloatList(isTrain ? trainCfg.deccelerations : null);

        List<String> rollsignNames = toStringList(vb == null ? null : vb.rollsignNames);
        List<List<String>> customButtonOptions = toCustomButtonOptions(vb);
        List<String> customButtonNames = toCustomButtonNames(customButtonOptions, vb);
        String rollsignTexture = vb == null ? null : vb.rollsignTexture;
        List<VehicleDefinition.RollsignDefinition> rollsigns = toRollsigns(vb == null ? null : vb.rollsigns);
        List<VehicleDefinition.LightDefinition> headLights = toLights(vb == null ? null : vb.headLights);
        List<VehicleDefinition.LightDefinition> tailLights = toLights(vb == null ? null : vb.tailLights);
        List<VehicleDefinition.LightDefinition> interiorLights = toLights(vb == null ? null : vb.interiorLights);

        float acceleration = isTrain ? trainCfg.accelerateion : 0.0F;
        boolean useVariableAcceleration = isTrain && trainCfg.useVariableAcceleration;
        boolean useVariableDeceleration = isTrain && trainCfg.useVariableDeceleration;
        boolean smoothing = vb != null && vb.smoothing;
        boolean doCulling = vb != null && vb.doCulling;
        boolean notDisplayCab = vb != null && vb.notDisplayCab;
        boolean singleTrain = isTrain && trainCfg.isSingleTrain;

        VehicleDefinition definition = new VehicleDefinition(
            id,
            displayName,
            packName,
            modelFile,
            buttonTexture,
            offset,
            scale,
            bogies,
            playerPositions,
            scriptPath,
            soundScriptPath,
            vehicleType,
            trainDistance,
            leftDoors,
            rightDoors,
            notchMaxSpeeds,
            acceleration,
            smoothing,
            rollsignNames,
            customButtonNames,
            customButtonOptions,
            rollsignTexture,
            rollsigns,
            headLights,
            tailLights,
            interiorLights,
            doCulling,
            notDisplayCab,
            singleTrain
        );
        definition.setModelConfig(cfg);
        definition.setGuiScriptPath(cfg.guiScriptPath == null ? "" : cfg.guiScriptPath);
        definition.setGuiTexture(cfg.guiTexture == null ? "" : cfg.guiTexture);
        definition.setCustomIconTexture(cfg.customIconTexture == null ? "" : cfg.customIconTexture);
        definition.setSlotPositions(slotPositions);
        definition.setTags(cfg.tags);
        definition.setSpeedProfile(notchAccelerations, decelerations,
                useVariableAcceleration, useVariableDeceleration);
        definition.setModelSet(set);
        synchronized (LOADED) {
            LOADED.add(definition);
        }
    }

    private static String fallbackTrainId(String sourcePath) {
        if (sourcePath == null || sourcePath.isBlank()) {
            return "train";
        }
        String normalized = normalize(sourcePath);
        String leaf = normalized.substring(normalized.lastIndexOf('/') + 1);
        int dot = leaf.lastIndexOf('.');
        return dot > 0 ? leaf.substring(0, dot) : leaf;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static Vec3 toVec3(float[] v) {
        return (v != null && v.length >= 3) ? new Vec3(v[0], v[1], v[2]) : Vec3.ZERO;
    }

    private static List<Float> toFloatList(float[] values) {
        if (values == null) {
            return List.of();
        }
        List<Float> out = new ArrayList<>(values.length);
        for (float v : values) {
            out.add(v);
        }
        return out;
    }

    private static List<String> toStringList(String[] values) {
        if (values == null) {
            return List.of();
        }
        return List.of(values);
    }

    private static List<List<String>> toCustomButtonOptions(jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig vb) {
        if (vb == null || vb.customButtons == null) {
            return List.of();
        }
        List<List<String>> result = new ArrayList<>();
        for (String[] row : vb.customButtons) {
            if (row == null) continue;
            List<String> values = new ArrayList<>();
            for (String option : row) {
                if (option != null && !option.isBlank()) {
                    values.add(option);
                }
            }
            if (!values.isEmpty()) {
                result.add(values);
            }
        }
        return result;
    }

    private static List<String> toCustomButtonNames(List<List<String>> options, jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig vb) {
        if (!options.isEmpty()) {
            List<String> labels = new ArrayList<>();
            for (List<String> optionList : options) {
                labels.add(optionList.isEmpty() ? "" : optionList.get(0));
            }
            return labels;
        }
        if (vb != null && vb.customButtonNames != null) {
            return toStringList(vb.customButtonNames);
        }
        if (vb != null && vb.buttonNames != null) {
            return toStringList(vb.buttonNames);
        }
        if (vb != null && vb.buttons != null) {
            return toStringList(vb.buttons);
        }
        return List.of();
    }

    private static List<VehicleDefinition.RollsignDefinition> toRollsigns(jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.Rollsign[] rollsigns) {
        if (rollsigns == null) {
            return List.of();
        }
        List<VehicleDefinition.RollsignDefinition> values = new ArrayList<>();
        for (jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.Rollsign rollsign : rollsigns) {
            if (rollsign == null || rollsign.uv == null || rollsign.uv.length < 4
                    || rollsign.pos == null || rollsign.pos.length == 0) {
                continue;
            }
            values.add(new VehicleDefinition.RollsignDefinition(
                rollsign.uv,
                rollsign.pos,
                rollsign.doAnimation,
                rollsign.disableLighting
            ));
        }
        return values;
    }

    private static List<VehicleDefinition.LightDefinition> toLights(jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.Light[] lights) {
        if (lights == null) {
            return List.of();
        }
        List<VehicleDefinition.LightDefinition> values = new ArrayList<>();
        for (jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.Light light : lights) {
            if (light == null || light.pos == null || light.pos.length < 3) {
                continue;
            }
            values.add(new VehicleDefinition.LightDefinition(
                light.type,
                light.color != 0 ? light.color : 0xFFFFFF,
                new Vec3(light.pos[0], light.pos[1], light.pos[2]),
                light.r != 0.0F ? light.r : 0.25F,
                light.reverse
            ));
        }
        return values;
    }

    private static List<VehicleDefinition.DoorAnimationDefinition> toDoorAnimations(jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.VehicleParts[] partsArray) {
        if (partsArray == null) {
            return List.of();
        }
        List<VehicleDefinition.DoorAnimationDefinition> out = new ArrayList<>();
        for (jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.VehicleParts parts : partsArray) {
            VehicleDefinition.DoorAnimationDefinition def = toDoorAnimation(parts);
            if (def != null) {
                out.add(def);
            }
        }
        return out;
    }

    private static VehicleDefinition.DoorAnimationDefinition toDoorAnimation(jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.VehicleParts door) {
        if (door == null) {
            return null;
        }
        List<String> objects = new ArrayList<>();
        if (door.objects != null) {
            for (String name : door.objects) {
                if (name != null && !name.isBlank()) {
                    objects.add(name);
                }
            }
        }
        List<VehicleDefinition.DoorAnimationDefinition> children = new ArrayList<>();
        if (door.childParts != null) {
            for (jp.ngt.rtm.modelpack.cfg.VehicleBaseConfig.VehicleParts child : door.childParts) {
                VehicleDefinition.DoorAnimationDefinition childDef = toDoorAnimation(child);
                if (childDef != null) {
                    children.add(childDef);
                }
            }
        }
        if (objects.isEmpty() && children.isEmpty()) {
            return null;
        }
        Vec3 pos = toVec3(door.pos);
        List<float[]> transforms = new ArrayList<>();
        if (door.transform != null) {
            for (float[] entry : door.transform) {
                if (entry != null && (entry.length == 3 || entry.length == 4)) {
                    transforms.add(entry.clone());
                }
            }
        }
        return new VehicleDefinition.DoorAnimationDefinition(
                objects, pos, firstTranslation(transforms), transforms, children);
    }

    private static Vec3 firstTranslation(List<float[]> transforms) {
        for (float[] t : transforms) {
            if (t.length == 3) {
                return new Vec3(t[0], t[1], t[2]);
            }
        }
        return Vec3.ZERO;
    }

    public static String readScriptContent(VehicleDefinition definition) {
        return readScriptContent(definition, definition == null ? null : definition.getScriptPath());
    }

    public static String readScriptContent(VehicleDefinition definition, String path) {
        if (definition == null || path == null || path.isBlank()) {
            return null;
        }
        String scriptPath = normalize(path);
        Path packPath = RailPackLoader.resolvePackPath(definition.getPackName());
        if (packPath == null) {
            return readScriptFromGlobalIndex(scriptPath);
        }
        String scriptFileName = scriptPath.contains("/") ? scriptPath.substring(scriptPath.lastIndexOf('/') + 1).toLowerCase() : scriptPath.toLowerCase();

        try {
            if (Files.isDirectory(packPath)) {
                Path resolved = resolveFilePath(packPath, scriptPath);
                if (resolved != null) {
                    return PackTextDecoder.readText(resolved);
                }
                try (var stream = Files.walk(packPath)) {
                    for (Path file : (Iterable<Path>) stream::iterator) {
                        if (!Files.isRegularFile(file)) continue;
                        String name = file.getFileName().toString().toLowerCase();
                        if (name.equals(scriptFileName)) {
                            return PackTextDecoder.readText(file);
                        }
                    }
                }
                return readScriptFromGlobalIndex(scriptPath);
            }
            String own = com.portofino.realtrainmodunofficial.util.PackScripts.read(packPath, scriptPath);
            if (own != null) {
                return own;
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to read vehicle script {} from pack {}", path, definition.getPackName(), e);
        }
        return readScriptFromGlobalIndex(scriptPath);
    }

    private static String readScriptFromGlobalIndex(String scriptPath) {
        if (scriptPath == null || scriptPath.isBlank()) {
            return null;
        }
        try {
            byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset(scriptPath);
            if (bytes != null) {
                return PackTextDecoder.readText(new java.io.ByteArrayInputStream(bytes));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static Path resolveFilePath(Path root, String relative) throws IOException {
        if (relative == null) return null;
        String norm = relative.replace('\\', '/');
        Path candidate = root.resolve(norm);
        if (Files.exists(candidate) && Files.isRegularFile(candidate)) return candidate;
        candidate = root.resolve("assets/minecraft").resolve(norm);
        if (Files.exists(candidate) && Files.isRegularFile(candidate)) return candidate;
        String leaf = norm.contains("/") ? norm.substring(norm.lastIndexOf('/') + 1) : norm;
        try (var stream = Files.walk(root)) {
            for (Path file : (Iterable<Path>) stream::iterator) {
                if (!Files.isRegularFile(file)) continue;
                String name = file.getFileName().toString();
                if (name.equalsIgnoreCase(norm) || name.equalsIgnoreCase(leaf)) return file;
            }
        }
        return null;
    }

}
