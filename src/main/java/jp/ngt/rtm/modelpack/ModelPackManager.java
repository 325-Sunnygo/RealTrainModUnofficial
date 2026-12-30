package jp.ngt.rtm.modelpack;

import jp.ngt.ngtlib.io.NGTJson;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import jp.ngt.rtm.modelpack.cfg.VehicleConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetTrain;
import jp.ngt.rtm.modelpack.modelset.ModelSetVehicle;

/** jp.ngt.rtm.modelpack.ModelPackManager scriptcompatibility */
public final class ModelPackManager {
    public static final ModelPackManager INSTANCE = new ModelPackManager();

    /**
     * KaizPatchX processing : registerModelset(type, json) json Gson
     * (NGTJson.getObjectFromJson) by cfg class directlyload cfg.init() rear
     * ModelSet generate register
     */
    private final java.util.Map<String, java.util.Map<String, ModelSetBase>> registeredModelSetMap =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, TypeEntry> typeMap = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, ModelSetBase> dummyMap = new java.util.concurrent.ConcurrentHashMap<>();

    static {
        // Legacy behavior.
        INSTANCE.registerType("ModelTrain", TrainConfig.class, ModelSetTrain.class);
        INSTANCE.registerType("ModelVehicle", VehicleConfig.class, ModelSetVehicle.class);
    }

    private ModelPackManager() {
    }

    public jp.ngt.mccompat.ResourceLocation getResource(String domain, String path) {
        return new jp.ngt.mccompat.ResourceLocation(domain, path);
    }

    /** getResource(String): "domain:path" ( dom */
    public jp.ngt.mccompat.ResourceLocation getResource(String path) {
        String domain = "minecraft";
        if (path != null && path.contains(":")) {
            String[] sa = path.split(":", 2);
            domain = sa[0];
            path = sa[1];
        }
        return getResource(domain, path);
    }

    /** ResourceLocation */
    public String getScript(Object resource) {
        if (resource == null) {
            return null;
        }
        if (resource instanceof String s) {
            return getScript(s);
        }
        if (resource instanceof jp.ngt.mccompat.ResourceLocation rl) {
            return getScript(rl.toString());
        }
        if (resource instanceof net.minecraft.resources.ResourceLocation rl) {
            return getScript(rl.toString());
        }
        return getScript(String.valueOf(resource));
    }

    /** SC_INCLUDE: //include <path> decompress */
    private static final java.util.regex.Pattern SC_INCLUDE =
            java.util.regex.Pattern.compile("//include <(.+)>");

    /** scriptCache: fileName → include decompress */
    private final java.util.Map<String, String> scriptCache = new java.util.concurrent.ConcurrentHashMap<>();

    /** ModelPackManager.getScript(String) */
    public String getScript(String path) {
        if (path == null) {
            return null;
        }
        return this.loadScript(path);
    }

    /** ModelPackManager.loadScript (include + */
    private String loadScript(String fileName) {
        String cached = this.scriptCache.get(fileName);
        if (cached != null) {
            return cached;
        }

        byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset(fileName);
        if (bytes == null) {
            return null;
        }
        // Legacy behavior.
        String rawScript = jp.ngt.ngtlib.io.NGTText.decodeText(bytes)
                .replaceAll("\r\n|[\n\r\u2028\u2029\u0085]", "\n");
        while (true) {
            java.util.regex.Matcher matcher = SC_INCLUDE.matcher(rawScript);
            if (!matcher.find()) {
                break;
            }
            String includePath = matcher.group(1);
            String rep = this.loadScript(includePath);
            if (rep == null) {
                throw new IllegalStateException(
                        "Missing script include: " + includePath + " (required by " + fileName + ")");
            }
            rawScript = matcher.replaceFirst(java.util.regex.Matcher.quoteReplacement(rep));
        }

        this.scriptCache.put(fileName, rawScript);
        return rawScript;
    }

    /** cachediscard ( for) */
    public void clearScriptCache() {
        this.scriptCache.clear();
    }

    /** getModelSet(type, name) */
    /* original ModelPackManager same model ModelSet 1 … */
    private final java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> trainModelSets =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> vehicleModelSets =
            new java.util.concurrent.ConcurrentHashMap<>();

    private final java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> scriptOnlyModelSets =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** NPC / / etc. ModelConfig directly for */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getScriptOnlyModelSet(
            String key, String name, String modelType, String serverScriptPath,
            String guiScriptPath, String guiTexture, String buttonTexture) {
        return this.getScriptOnlyModelSet(key, name, modelType, serverScriptPath,
                guiScriptPath, guiTexture, buttonTexture, null, null);
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getScriptOnlyModelSet(
            String key, String name, String modelType, String serverScriptPath,
            String guiScriptPath, String guiTexture, String buttonTexture,
            float[] offset, float[] modelBodyPos) {
        if (key == null) {
            key = name;
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> cached = this.scriptOnlyModelSets.get(key);
        if (cached != null) {
            return cached;
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> created =
                new jp.ngt.rtm.modelpack.modelset.ModelSetScriptOnly(
                        name, modelType, serverScriptPath, guiScriptPath, guiTexture, buttonTexture,
                        offset, modelBodyPos);
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> previous = this.scriptOnlyModelSets.putIfAbsent(key, created);
        return previous != null ? previous : created;
    }

    /** delete/ load ModelSet */
    public void forgetModelSet(String name) {
        if (name == null) {
            return;
        }
        this.trainModelSets.remove(name);
        this.vehicleModelSets.remove(name);
        this.scriptOnlyModelSets.remove(name);
    }

    public void clearModelSetCache() {
        this.registeredModelSetMap.values().forEach(java.util.Map::clear);
        this.trainModelSets.clear();
        this.vehicleModelSets.clear();
        this.scriptOnlyModelSets.clear();
        jp.ngt.rtm.rail.util.RailProperty.clearModelSetCache();
        this.clearScriptCache();
    }

    private static boolean isClientDist() {
        try {
            return net.neoforged.fml.loading.FMLEnvironment.dist.isClient();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 本家 dummyMap: パックが無いモデル名にはダミーを返し、車両はそのまま残す。 */
    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dummyTrain;
    private jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dummyVehicle;

    private synchronized jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dummyTrain() {
        if (this.dummyTrain == null) {
            this.dummyTrain = isClientDist()
                    ? new jp.ngt.rtm.modelpack.modelset.ModelSetTrainClient()
                    : new jp.ngt.rtm.modelpack.modelset.ModelSetTrain();
        }
        return this.dummyTrain;
    }

    private synchronized jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> dummyVehicle() {
        if (this.dummyVehicle == null) {
            this.dummyVehicle = isClientDist()
                    ? new jp.ngt.rtm.modelpack.modelset.ModelSetVehicleClient()
                    : new jp.ngt.rtm.modelpack.modelset.ModelSetVehicle();
        }
        return this.dummyVehicle;
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getTrainModelSet(String name) {
        if (name == null || name.isEmpty()) {
            return this.dummyTrain();
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> existing = this.trainModelSets.get(name);
        if (existing != null) {
            return existing;
        }
        com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition def =
                com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(name);
        if (def == null) {
            return this.dummyTrain();
        }
        jp.ngt.rtm.modelpack.cfg.TrainConfig tc = def.getTrainConfig();
        jp.ngt.rtm.modelpack.cfg.VehicleConfig vc = def.getVehicleConfig();
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> created;
        boolean client = isClientDist();
        try {
            if (tc != null) {
                created = client
                        ? new jp.ngt.rtm.modelpack.modelset.ModelSetTrainClient(tc)
                        : new jp.ngt.rtm.modelpack.modelset.ModelSetTrain(tc);
            } else if (vc != null) {
                created = client
                        ? new jp.ngt.rtm.modelpack.modelset.ModelSetVehicleClient(vc)
                        : new jp.ngt.rtm.modelpack.modelset.ModelSetVehicle(vc);
            } else {
                throw new ModelPackException("Train config not found", name);
            }
        } catch (ModelPackException e) {
            throw e;
        } catch (Throwable t) {
            throw new ModelPackException("Failed to construct train model", name, t);
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> previous = this.trainModelSets.putIfAbsent(name, created);
        return previous != null ? previous : created;
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getVehicleModelSet(String name) {
        if (name == null || name.isEmpty()) {
            return this.dummyVehicle();
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> existing = this.vehicleModelSets.get(name);
        if (existing != null) {
            return existing;
        }
        com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition def =
                com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getById(name);
        if (def == null) {
            return this.dummyVehicle();
        }
        jp.ngt.rtm.modelpack.cfg.VehicleConfig vc = def.getVehicleConfig();
        jp.ngt.rtm.modelpack.cfg.TrainConfig tc = def.getTrainConfig();
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> created;
        boolean client = isClientDist();
        try {
            if (tc != null) {
                created = client
                        ? new jp.ngt.rtm.modelpack.modelset.ModelSetTrainClient(tc)
                        : new jp.ngt.rtm.modelpack.modelset.ModelSetTrain(tc);
            } else if (vc != null) {
                created = client
                        ? new jp.ngt.rtm.modelpack.modelset.ModelSetVehicleClient(vc)
                        : new jp.ngt.rtm.modelpack.modelset.ModelSetVehicle(vc);
            } else {
                throw new ModelPackException("Vehicle config not found", name);
            }
        } catch (ModelPackException e) {
            throw e;
        } catch (Throwable t) {
            throw new ModelPackException("Failed to construct vehicle model", name, t);
        }
        jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> previous = this.vehicleModelSets.putIfAbsent(name, created);
        return previous != null ? previous : created;
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getModelSet(String type, String name) {
        // KaizPatchX processing register register ModelSet return
        java.util.Map<String, ModelSetBase> registered = this.registeredModelSetMap.get(type);
        if (registered != null && name != null) {
            ModelSetBase set = registered.get(name);
            if (set != null) {
                return set;
            }
        }
        if("ModelTrain".equals(type)) {
            return getTrainModelSet(name);
        }
        if("ModelVehicle".equals(type)) {
            return getVehicleModelSet(name);
        }
        if("ModelRail".equals(type)) {
            var definition=com.portofino.realtrainmodunofficial.rail.RailRegistry.getById(name);
            return definition==null?new jp.ngt.rtm.modelpack.modelset.ModelSetRail():new jp.ngt.rtm.rail.util.RailProperty(name,net.minecraft.world.level.block.Blocks.GRAVEL,0,0.0625F).getModelSet();
        }
        com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def =
            com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getByBareName(
                name, com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.INSULATOR);
        return new ModelSetShim(def);
    }

    /** getModelSet return value: getConfig.wirePos (double[3]) … */
    public static final class ModelSetShim extends jp.ngt.rtm.modelpack.modelset.ModelSetBase<ConfigShim> {
        private final ConfigShim config;
        private final boolean missing;

        ModelSetShim(com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def) {
            super(new ConfigShim(def));
            this.config = new ConfigShim(def);this.missing=def==null;
        }

        public ConfigShim getDummyConfig() {return new ConfigShim(null);}
        @Override public boolean isDummy() {return missing;}
        public ConfigShim getConfig() {
            return config;
        }
    }

    public static final class ConfigShim {
        /** ConnectorConfig.wirePos ([x,y,z]) */
        public final double[] wirePos;
        private final String name;

        ConfigShim(com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def) {
            if (def != null && def.getWireAttachPos() != null) {
                net.minecraft.world.phys.Vec3 wp = def.getWireAttachPos();
                this.wirePos = new double[]{wp.x, wp.y, wp.z};
            } else {
                this.wirePos = new double[]{0.0D, -0.5D, 0.0D};  // 本家の既定 (モデル無し碍子)
            }
            this.name = def == null ? "" : def.getBareName();
        }

        public String getName() {
            return name;
        }
    }

    /** originalgetType: key( return) */
    public String getType(String type) {
        return type;
    }

    /** originalgetModelList: register (string key) / support= */
    public java.util.List<Object> getModelList(Object type) {
        if (type instanceof String s && this.typeMap.containsKey(s)) {
            return new java.util.ArrayList<>(this.getModelList(s));
        }
        return new java.util.ArrayList<>();
    }

    /** originalgetModelFile: model return( ) */
    public jp.ngt.ngtlib.renderer.model.PolygonModel getModelFile(String key) {
        try {
            byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset(key);
            if (bytes == null) {
                bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset("models/" + key);
            }
            if (bytes != null) {
                return jp.ngt.ngtlib.renderer.model.ModelLoader.parse(bytes, key);
            }
        } catch (Exception ignored) {
        }
        return new jp.ngt.ngtlib.renderer.model.PolygonModel();
    }

    /** originalloadModel */
    public jp.ngt.ngtlib.renderer.model.PolygonModel loadModel(String modelName, int drawMode, boolean addModelMap, Object cfg) {
        return getModelFile(modelName);
    }

    /** originalregisterType(Object): scriptcompatibility no-op */
    public void registerType(String type, Object cfg, Object set) {
    }

    /** originaladdModelSetName: no-op */
    public void addModelSetName(int count, String type, String name) {
    }

    /** originalregisterModelset(Object...): scriptcompatibility no-op */
    public void registerModelset(Object... args) {
    }

    // ---- KaizPatchX processing (registerType / registerModelset / getModelList) ----

    /** ModelSet register ( registerType processing) */
    public void registerType(String type, Class<? extends ModelConfig> cfg, Class<? extends ModelSetBase> set) {
        TypeEntry entry = new TypeEntry(cfg, set);
        this.typeMap.put(type, entry);
        this.registeredModelSetMap.put(type, new java.util.concurrent.ConcurrentHashMap<>());
        ModelSetBase dummy = this.getNewModelSet(entry, new Class[]{});
        this.dummyMap.put(type, dummy);
    }

    /** json frommodel register ( registerModelset processing) @return model */
    public String registerModelset(String type, String json) {
        return this.registerModelset(type, json, null);
    }

    public String registerModelset(String type, String json, String sourceFile) {
        TypeEntry entry = this.typeMap.get(type);
        if (entry == null) {
            throw new ModelPackException("Unknown model type", type);
        }
        ModelConfig cfg = NGTJson.getObjectFromJson(json, entry.cfgClass);
        cfg.init();
        ModelSetBase set = this.getNewModelSet(entry, new Class[]{entry.cfgClass}, cfg);
        String name = cfg.getName();
        if (name == null || name.isEmpty()) {
            throw new ModelPackException("Model name is missing", sourceFile);
        }
        this.registeredModelSetMap.get(type).compute(name, (n, previousSet) -> set);
        return name;
    }

    private ModelSetBase getNewModelSet(TypeEntry entry, Class[] parameterTypes, Object... parameters) {
        try {
            java.lang.reflect.Constructor cons0 = entry.modelsetClass.getConstructor(parameterTypes);
            return (ModelSetBase) cons0.newInstance(parameters);
        } catch (ReflectiveOperationException e) {
            String name = "";
            if (parameters.length > 0) {
                name = ((ModelConfig) parameters[0]).getName();
            }
            throw new ModelPackException("On construct ModelSet", name, e);
        }
    }

    /** getModelList(String): register ModelSet name */
    public java.util.List<ModelSetBase> getModelList(String type) {
        java.util.Map<String, ModelSetBase> map = this.registeredModelSetMap.get(type);
        java.util.List<ModelSetBase> list = new java.util.ArrayList<>();
        if (map != null) {
            list.addAll(map.values());
        }
        list.sort(java.util.Comparator.comparing(o -> String.valueOf(((ModelConfig) o.getConfig()).getName())));
        return list;
    }

    public static class TypeEntry {
        public final Class<? extends ModelConfig> cfgClass;
        public final Class<? extends ModelSetBase> modelsetClass;

        public TypeEntry(Class<? extends ModelConfig> cls1, Class<? extends ModelSetBase> cls2) {
            this.cfgClass = cls1;
            this.modelsetClass = cls2;
        }
    }

    /** originalsendModelSetsToClient: no-op */
    public void sendModelSetsToClient(Object... args) {
    }

    /** originalsetModelFile: no-op */
    public void setModelFile(Object... args) {
    }

    /** (1.12.2) */
    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSet(Object type, String name) {
        return this.getModelSet(String.valueOf(type), name);
    }
}
