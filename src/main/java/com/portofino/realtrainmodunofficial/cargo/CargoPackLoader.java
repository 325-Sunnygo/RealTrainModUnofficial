package com.portofino.realtrainmodunofficial.cargo;

import com.portofino.realtrainmodunofficial.util.OrderedPackTasks;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** (ModelContainer_*.json / ModelFirearm_*.jso… */
public final class CargoPackLoader {

    private static final List<CargoDefinition> LOADED = new ArrayList<>();

    /** load start InstalledObjectPackLoader.load() call */
    public static synchronized void begin() {
        LOADED.clear();
    }

    /** load end */
    public static synchronized void end() {
        CargoRegistry.setDefinitions(LOADED);
        long container = LOADED.stream().filter(d -> d.getKind() == CargoDefinition.Kind.CONTAINER).count();
        long firearm = LOADED.size() - container;
        RealTrainModUnofficial.LOGGER.info("[RTMU] 貨物パック: コンテナ {} / 火砲 {}", container, firearm);
    }

    /** file true false */
    public static synchronized boolean tryParse(JsonObject obj, String lowerFile, String packName) {
        if (lowerFile.startsWith("modelcontainer_")) {
            OrderedPackTasks.publish(withTags(parseContainer(obj, lowerFile, packName), obj), LOADED::add);
            return true;
        }
        if (lowerFile.startsWith("modelfirearm_")) {
            OrderedPackTasks.publish(withTags(parseFirearm(obj, lowerFile, packName), obj), LOADED::add);
            return true;
        }
        return false;
    }

    private static CargoDefinition withTags(CargoDefinition definition, JsonObject obj) {
        definition.setTags(getString(obj, "tags"));
        return definition;
    }

    private static CargoDefinition parseContainer(JsonObject obj, String lowerFile, String packName) {
        String name = firstNonBlank(getString(obj, "containerName"), stripName(lowerFile));
        Map<String, String> tex = new LinkedHashMap<>();
        String model = resolveModel(obj, "containerModel", "containerTexture", tex);
        return new CargoDefinition(
            name, name, packName, CargoDefinition.Kind.CONTAINER,
            model, tex, getString(obj, "buttonTexture"), getBoolean(obj, "doCulling", true),
            getFloat(obj, "containerWidth", 2.5F),
            getFloat(obj, "containerHeight", 2.5F),
            getFloat(obj, "containerLength", 6.0F),
            Vec3.ZERO, Vec3.ZERO, null, null, "");
    }

    private static CargoDefinition parseFirearm(JsonObject obj, String lowerFile, String packName) {
        String name = firstNonBlank(getString(obj, "firearmName"), stripName(lowerFile));
        Map<String, String> tex = new LinkedHashMap<>();
        String model = resolveModel(obj, "firearmModel", "firearmTexture", tex);
        CargoDefinition def = new CargoDefinition(
            name, name, packName, CargoDefinition.Kind.FIREARM,
            model, tex, getString(obj, "buttonTexture"), getBoolean(obj, "doCulling", true),
            0.0F, 0.0F, 0.0F,
            getVecOrNull(obj, "muzzlePos"), getVecOrNull(obj, "playerPos"),
            getFloatArray(obj, "yaw"), getFloatArray(obj, "pitch"),
            getString(obj, "bulletType"));
        def.setFirearmParts(getPartsPos(obj, "modelPartsN"), getPartsPos(obj, "modelPartsY"),
            getPartsPos(obj, "modelPartsX"), getPartsPos(obj, "modelPartsBarrel"));
        def.setFirearmObjects(java.util.stream.Stream.of("modelPartsN", "modelPartsY", "modelPartsX", "modelPartsBarrel")
            .map(key -> getPartsObjects(obj, key)).toList());
        def.setFirearmMotion(getFloat(obj, "rotationSpeedY", 0.0F), getFloat(obj, "rotationSpeedX", 0.0F),
            getFloat(obj, "recoil", 0.0F), getBoolean(obj, "fpvMode", false));
        return def;
    }

    private static String resolveModel(JsonObject obj, String legacyModelKey, String legacyTextureKey,
                                       Map<String, String> textureOut) {
        JsonObject model = obj.has("model") && obj.get("model").isJsonObject()
            ? obj.getAsJsonObject("model") : null;
        if (model != null) {
            String file = getString(model, "modelFile");
            if (model.has("textures") && model.get("textures").isJsonArray()) {
                for (var element : model.getAsJsonArray("textures")) {
                    if (element.isJsonArray()) {
                        JsonArray pair = element.getAsJsonArray();
                        if (pair.size() >= 2) {
                            textureOut.put(pair.get(0).getAsString(), pair.get(1).getAsString());
                        }
                    }
                }
            }
            if (!file.isBlank()) {
                return file;
            }
        }
        String texture = getString(obj, legacyTextureKey);
        if (!texture.isBlank()) {
            textureOut.put("default", texture);
        }
        return getString(obj, legacyModelKey);
    }

    private static String stripName(String lowerFile) {
        String s = lowerFile;
        int under = s.indexOf('_');
        if (under >= 0) {
            s = s.substring(under + 1);
        }
        if (s.endsWith(".json")) {
            s = s.substring(0, s.length() - 5);
        }
        return s;
    }

    private static String getString(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString() : "";
    }

    private static float getFloat(JsonObject obj, String key, float fallback) {
        try {
            return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsFloat() : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private static boolean getBoolean(JsonObject obj, String key, boolean fallback) {
        try {
            return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsBoolean() : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private static float[] getFloatArray(JsonObject obj, String key) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return null;
        }
        JsonArray array = obj.getAsJsonArray(key);
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; ++i) {
            try {
                out[i] = array.get(i).getAsFloat();
            } catch (Exception e) {
                out[i] = 0.0F;
            }
        }
        return out;
    }

    /** modelPartsX: {objects:[...], pos:[x,y,z]} pos … */
    private static Vec3 getPartsPos(JsonObject obj, String key) {
        if (!obj.has(key) || !obj.get(key).isJsonObject()) {
            return Vec3.ZERO;
        }
        return getVec(obj.getAsJsonObject(key), "pos");
    }

    private static java.util.List<String> getPartsObjects(JsonObject obj, String key) {
        java.util.List<String> names = new java.util.ArrayList<>();
        if (obj.has(key) && obj.get(key).isJsonObject()) {
            JsonObject parts = obj.getAsJsonObject(key);
            if (parts.has("objects") && parts.get("objects").isJsonArray()) {
                for (var element : parts.getAsJsonArray("objects")) {
                    if (element.isJsonPrimitive()) {
                        names.add(element.getAsString());
                    }
                }
            }
        }
        return names;
    }

    /** 3 要素そろっていなければ null (既定値を使わせる) */
    private static Vec3 getVecOrNull(JsonObject obj, String key) {
        float[] a = getFloatArray(obj, key);
        return a == null || a.length != 3 ? null : new Vec3(a[0], a[1], a[2]);
    }

    private static Vec3 getVec(JsonObject obj, String key) {
        float[] a = getFloatArray(obj, key);
        return (a == null || a.length < 3) ? Vec3.ZERO : new Vec3(a[0], a[1], a[2]);
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return "";
    }

    private CargoPackLoader() {
    }
}
