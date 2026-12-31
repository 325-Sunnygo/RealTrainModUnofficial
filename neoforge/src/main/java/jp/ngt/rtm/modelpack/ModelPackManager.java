package jp.ngt.rtm.modelpack;

import jp.ngt.ngtlib.io.NGTJson;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import jp.ngt.rtm.modelpack.cfg.VehicleConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetTrain;
import jp.ngt.rtm.modelpack.modelset.ModelSetVehicle;

/** ModelSet の一覧 */
public final class ModelPackManager {
    public static final ModelPackManager INSTANCE = new ModelPackManager();

    private final java.util.Map<String, java.util.Map<String, ModelSetBase>> registeredModelSetMap =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, TypeEntry> typeMap = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, ModelSetBase> dummyMap = new java.util.concurrent.ConcurrentHashMap<>();

    static {
        INSTANCE.registerType("ModelTrain", TrainConfig.class, ModelSetTrain.class);
        INSTANCE.registerType("ModelVehicle", VehicleConfig.class, ModelSetVehicle.class);
        INSTANCE.registerType("ModelMachine", jp.ngt.rtm.modelpack.cfg.MachineConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetMachine.class);
        INSTANCE.registerType("ModelSignal", jp.ngt.rtm.modelpack.cfg.SignalConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetSignal.class);
        INSTANCE.registerType("ModelOrnament", jp.ngt.rtm.modelpack.cfg.OrnamentConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetOrnament.class);
        INSTANCE.registerType("ModelConnector", jp.ngt.rtm.modelpack.cfg.ConnectorConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetConnector.class);
        INSTANCE.registerType("ModelWire", jp.ngt.rtm.modelpack.cfg.WireConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetWire.class);
        INSTANCE.registerType("ModelNPC", jp.ngt.rtm.modelpack.cfg.NPCConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetNPC.class);
        INSTANCE.registerType("ModelContainer", jp.ngt.rtm.modelpack.cfg.ContainerConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetContainer.class);
        INSTANCE.registerType("ModelFirearm", jp.ngt.rtm.modelpack.cfg.FirearmConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetFirearm.class);
        INSTANCE.registerType("ModelMechanism", jp.ngt.rtm.modelpack.cfg.MechanismConfig.class, jp.ngt.rtm.modelpack.modelset.ModelSetMechanism.class);
    }

    private ModelPackManager() {
    }

    public jp.ngt.mccompat.ResourceLocation getResource(String domain, String path) {
        return new jp.ngt.mccompat.ResourceLocation(domain, path);
    }

    public jp.ngt.mccompat.ResourceLocation getResource(String path) {
        String domain = "minecraft";
        if (path != null && path.contains(":")) {
            String[] sa = path.split(":", 2);
            domain = sa[0];
            path = sa[1];
        }
        return getResource(domain, path);
    }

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

    private static final java.util.regex.Pattern SC_INCLUDE =
            java.util.regex.Pattern.compile("//include <(.+)>");

    private final java.util.Map<String, String> scriptCache = new java.util.concurrent.ConcurrentHashMap<>();

    public String getScript(String path) {
        if (path == null) {
            return null;
        }
        return this.loadScript(path);
    }

    /** 重なるファイルは pack の物 */
    public String getScript(String path, String pack) {
        return path == null ? null : this.loadScript(path, pack);
    }

    private String loadScript(String fileName) {
        return this.loadScript(fileName, null);
    }

    private String loadScript(String fileName, String pack) {
        String key = jp.ngt.ngtlib.io.NGTFileLoader.assetKey(fileName, pack);
        String cached = this.scriptCache.get(key);
        if (cached != null) {
            return cached;
        }

        byte[] bytes = jp.ngt.ngtlib.io.NGTFileLoader.findAsset(fileName, pack);
        if (bytes == null) {
            return null;
        }
        String rawScript = jp.ngt.ngtlib.io.NGTText.decodeText(bytes)
                .replaceAll("\r\n|[\n\r\u2028\u2029\u0085]", "\n");
        while (true) {
            java.util.regex.Matcher matcher = SC_INCLUDE.matcher(rawScript);
            if (!matcher.find()) {
                break;
            }
            String includePath = matcher.group(1);
            String rep = this.loadScript(includePath, pack);
            if (rep == null) {
                throw new IllegalStateException(
                        "Missing script include: " + includePath + " (required by " + fileName + ")");
            }
            rawScript = matcher.replaceFirst(java.util.regex.Matcher.quoteReplacement(rep));
        }

        this.scriptCache.put(key, rawScript);
        return rawScript;
    }

    public void clearScriptCache() {
        this.scriptCache.clear();
    }

    private final java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> trainModelSets =
            new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ModelSetBase<?>> vehicleModelSets =
            new java.util.concurrent.ConcurrentHashMap<>();

    public void forgetModelSet(String name) {
        if (name == null) {
            return;
        }
        this.trainModelSets.remove(name);
        this.vehicleModelSets.remove(name);
    }

    public void clearModelSetCache() {
        this.registeredModelSetMap.values().forEach(java.util.Map::clear);
        this.trainModelSets.clear();
        this.vehicleModelSets.clear();
        this.clearScriptCache();
    }

    private static boolean isClientDist() {
        try {
            return net.neoforged.fml.loading.FMLEnvironment.dist.isClient();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** パックが無ければダミー (本家) */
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
        for (var definition : com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getAll()) {
            var config = definition.getConfig();
            if (config != null && config.getModelType().equals(type) && config.getName().equals(name)) return definition.getModelSet();
        }
        if ("ModelNPC".equals(type)) {
            var definition = com.portofino.realtrainmodunofficial.npc.NpcRegistry.getById(name);
            if (definition != null) return definition.getModelSet();
        } else if ("ModelContainer".equals(type) || "ModelFirearm".equals(type)) {
            var definition = com.portofino.realtrainmodunofficial.cargo.CargoRegistry.getById(name);
            if (definition != null && definition.getConfig().getModelType().equals(type)) return definition.getModelSet();
        }
        // 無ければダミー (本家)
        return this.dummyMap.get(type);
    }

    public String getType(String type) {
        return type;
    }

    public java.util.List<Object> getModelList(Object type) {
        if (type instanceof String s && this.typeMap.containsKey(s)) {
            return new java.util.ArrayList<>(this.getModelList(s));
        }
        return new java.util.ArrayList<>();
    }

    /** 毎回別の物。無ければ例外 (本家) */
    public jp.ngt.ngtlib.renderer.model.PolygonModel loadModel(String modelName, int drawMode, boolean addModelMap, Object cfg) {
        var accuracy = cfg instanceof ModelConfig config ? com.portofino.realtrainmodunofficial.modelpack.ModelSpec.accuracy(config)
            : jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM;
        return jp.ngt.ngtlib.renderer.model.ModelLoader.loadModel("models/" + modelName, accuracy, drawMode);
    }

    public void registerType(String type, Object cfg, Object set) {
    }

    public void addModelSetName(int count, String type, String name) {
    }

    public void registerModelset(Object... args) {
    }

    public void registerType(String type, Class<? extends ModelConfig> cfg, Class<? extends ModelSetBase> set) {
        TypeEntry entry = new TypeEntry(cfg, set);
        this.typeMap.put(type, entry);
        this.registeredModelSetMap.put(type, new java.util.concurrent.ConcurrentHashMap<>());
        ModelSetBase dummy = this.getNewModelSet(entry, new Class[]{});
        this.dummyMap.put(type, dummy);
    }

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

    public void sendModelSetsToClient(Object... args) {
    }

    public void setModelFile(Object... args) {
    }

    public jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> getResourceSet(Object type, String name) {
        return this.getModelSet(String.valueOf(type), name);
    }
}
