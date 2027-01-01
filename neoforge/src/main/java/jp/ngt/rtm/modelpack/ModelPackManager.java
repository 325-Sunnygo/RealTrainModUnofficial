package jp.ngt.rtm.modelpack;

import jp.ngt.rtm.modelpack.cfg.FlagConfig;
import jp.ngt.rtm.modelpack.cfg.RRSConfig;
import jp.ngt.rtm.modelpack.cfg.SignboardConfig;
import jp.ngt.rtm.modelpack.modelset.TextureSetBase;
import jp.ngt.rtm.modelpack.modelset.TextureSetFlag;
import jp.ngt.rtm.modelpack.modelset.TextureSetRRS;
import jp.ngt.rtm.modelpack.modelset.TextureSetSignboard;
import jp.ngt.rtm.modelpack.texture.FlagProperty;
import jp.ngt.rtm.modelpack.texture.RRSProperty;
import jp.ngt.rtm.modelpack.texture.SignBoardProperty;
import jp.ngt.rtm.modelpack.texture.TextureManager;
import jp.ngt.rtm.modelpack.texture.TextureProperty;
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
        jp.apple.appleextended.script.ScriptLoader.clearGroovyCache();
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
        created.from(def);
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
        created.from(def);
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

    /** 無ければ null */
    public ResourceType getType(String type) {
        return ResourceType.find(type);
    }

    public java.util.List<Object> getModelList(Object type) {
        String name = String.valueOf(type);
        java.util.List<Object> textures = this.textureSets(name);
        return textures != null ? textures : this.typeMap.containsKey(name) ? new java.util.ArrayList<>(this.getModelList(name))
            : new java.util.ArrayList<>();
    }

    /** 名前ごとのモデル。パックの物は使う時に作る */
    private java.util.Map<String, java.util.function.Supplier<jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> sets(String type) {
        java.util.Map<String, java.util.function.Supplier<jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> sets = new java.util.TreeMap<>();
        java.util.List<Object> textures = this.textureSets(type);
        if (textures != null) {
            textures.forEach(value -> sets.put(((TextureSetBase<?>) value).getConfig().getName(), () -> (TextureSetBase<?>) value));
            return sets;
        }
        this.definitions(type).forEach((name, definition) -> sets.put(name, () -> this.modelSetOf(definition)));
        java.util.Map<String, ModelSetBase> registered = this.registeredModelSetMap.get(type);
        if (registered != null) {
            registered.forEach((name, set) -> sets.put(name, () -> set));
        }
        return sets;
    }

    /** パックの定義。名前の順 */
    public java.util.Map<String, Object> definitions(String type) {
        java.util.Map<String, Object> definitions = new java.util.TreeMap<>();
        for (var definition : com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry.getAll()) {
            if (type.equals(definition.getTrainConfig() != null ? "ModelTrain" : "ModelVehicle")) {
                definitions.put(definition.getId(), definition);
            }
        }
        if ("ModelRail".equals(type)) {
            com.portofino.realtrainmodunofficial.rail.RailRegistry.getAll().forEach(definition -> definitions.put(definition.getConfig().getName(), definition));
        }
        for (var definition : com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getAll()) {
            if (definition.getConfig() != null && type.equals(definition.getConfig().getModelType())) {
                definitions.put(definition.getConfig().getName(), definition);
            }
        }
        if ("ModelNPC".equals(type)) {
            com.portofino.realtrainmodunofficial.npc.NpcRegistry.getAll().forEach(definition -> definitions.put(definition.getConfig().getName(), definition));
        }
        for (var definition : com.portofino.realtrainmodunofficial.cargo.CargoRegistry.getAll()) {
            if (type.equals(definition.getConfig().getModelType())) {
                definitions.put(definition.getConfig().getName(), definition);
            }
        }
        return definitions;
    }

    /** 定義の ModelSet。無ければ null */
    public ModelSetBase<?> modelSetOf(Object definition) {
        return switch (definition) {
            case com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition vehicle ->
                this.getModelSet(vehicle.getTrainConfig() != null ? "ModelTrain" : "ModelVehicle", vehicle.getId());
            case com.portofino.realtrainmodunofficial.rail.RailDefinition rail -> rail.getModelSet();
            case com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition object -> object.getModelSet();
            case com.portofino.realtrainmodunofficial.npc.NpcDefinition npc -> npc.getModelSet();
            case com.portofino.realtrainmodunofficial.cargo.CargoDefinition cargo -> cargo.getModelSet();
            case null, default -> null;
        };
    }

    /** サーバーから届いた名前 */
    private final java.util.Map<ResourceType, java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> smpModelSetMap =
        new java.util.concurrent.ConcurrentHashMap<>();

    /** 1.12.2: allModelSetMap */
    public java.util.Map<ResourceType, java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> getAllModelSetMap() {
        java.util.Map<ResourceType, java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> map = new java.util.LinkedHashMap<>();
        for (ResourceType type : ResourceType.all()) {
            map.put(type, com.google.common.collect.Maps.transformValues(this.sets(type.name), java.util.function.Supplier::get));
        }
        return map;
    }

    /** 1.12.2: smpModelSetMap */
    public java.util.Map<ResourceType, java.util.Map<String, jp.ngt.rtm.modelpack.modelset.ResourceSet<?>>> getSmpModelSetMap() {
        return this.smpModelSetMap;
    }

    /** 1.12.2: dummyMap */
    public java.util.Map<String, ModelSetBase> getDummyMap() {
        return this.dummyMap;
    }

    /** 1.12.2: modelLoaded */
    public boolean isModelLoaded() {
        return !com.portofino.realtrainmodunofficial.rail.RailRegistry.getAll().isEmpty();
    }

    /** 1.12.2: modelConstructed */
    public boolean isModelConstructed() {
        return this.isModelLoaded();
    }

    /** サーバーのモデルの名前を全部送る */
    public void sendModelSetsToClient(Object player) {
        int count = 0;
        for (ResourceType type : ResourceType.all()) {
            for (String name : this.sets(type.name).keySet()) {
                jp.ngt.rtm.RTMCore.NETWORK_WRAPPER.sendTo(new jp.ngt.rtm.network.PacketModelSet(count++, type.name, name), player);
            }
        }
    }

    /** count: 0 なら最初から集め直す */
    public void addModelSetName(int count, String typeName, String name) {
        if (count == 0) {
            this.smpModelSetMap.clear();
        }
        ResourceType type = this.getType(typeName);
        jp.ngt.rtm.modelpack.modelset.ResourceSet<?> set = type == null ? null : this.getResourceSet(type, name);
        if (set != null && !set.isDummy()) {
            this.smpModelSetMap.computeIfAbsent(type, key -> new java.util.concurrent.ConcurrentHashMap<>()).put(name, set);
        }
    }

    /** 毎回別の物。無ければ例外 (本家) */
    public jp.ngt.ngtlib.renderer.model.PolygonModel loadModel(String modelName, int drawMode, boolean addModelMap, Object cfg) {
        var accuracy = cfg instanceof ModelConfig config ? com.portofino.realtrainmodunofficial.modelpack.ModelSpec.accuracy(config)
            : jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM;
        if (jp.ngt.ngtlib.io.FileType.CLASS.match(modelName) || jp.ngt.ngtlib.io.FileType.NGTO.match(modelName)
                || jp.ngt.ngtlib.io.FileType.NGTZ.match(modelName)) {
            return BuiltinModels.load(modelName, accuracy, cfg instanceof ModelConfig config ? config.scale : 1.0F);
        }
        return jp.ngt.ngtlib.renderer.model.ModelLoader.loadModel("models/" + modelName, accuracy, drawMode);
    }

    /** サーバーで読まない */
    private static final class BuiltinModels {
        static jp.ngt.ngtlib.renderer.model.PolygonModel load(String file, jp.ngt.ngtlib.renderer.model.VecAccuracy accuracy, float scale) {
            return com.portofino.realtrainmodunofficial.client.model.ModelShapes.load(new com.portofino.realtrainmodunofficial.modelpack.ModelSpec(
                "", file, new String[0][], "", accuracy, false, false, scale, null));
        }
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
        return this.registerModelset(type, NGTJson.getObjectFromJson(json, entry.cfgClass), json, sourceFile);
    }

    private String registerModelset(String type, ModelConfig cfg, String json, String sourceFile) {
        TypeEntry entry = this.typeMap.get(type);
        cfg.init();
        ModelSetBase set = this.getNewModelSet(entry, new Class[]{entry.cfgClass}, cfg);
        String name = cfg.getName();
        if (name == null || name.isEmpty()) {
            throw new ModelPackException("Model name is missing", sourceFile);
        }
        set.md5 = jp.ngt.ngtlib.renderer.model.EncryptedModel.getMD5(jp.ngt.ngtlib.renderer.model.EncryptedModel.formatJson(json));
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
        java.util.List<ModelSetBase> list = new java.util.ArrayList<>();
        this.sets(type).values().forEach(set -> {
            if (set.get() instanceof ModelSetBase model) {
                list.add(model);
            }
        });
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

    /** スクリプトが名前を付けて置いたモデル */
    private final java.util.Map<String, Object> modelFiles = new java.util.concurrent.ConcurrentHashMap<>();

    public void setModelFile(String name, Object model) {
        this.modelFiles.put(name, model);
    }

    /** 無ければ null */
    public Object getModelFile(String name) {
        return this.modelFiles.get(name);
    }

    public jp.ngt.rtm.modelpack.modelset.ResourceSet<?> getResourceSet(Object type, String name) {
        java.util.List<Object> textures = this.textureSets(String.valueOf(type));
        if (textures == null) {
            return this.getModelSet(String.valueOf(type), name);
        }
        for (Object set : textures) {
            if (set instanceof TextureSetBase<?> texture && texture.getConfig().texture.equals(name)) {
                return texture;
            }
        }
        return switch (String.valueOf(type)) {
            case "Flag" -> new TextureSetFlag();
            case "RRS" -> new TextureSetRRS();
            default -> new TextureSetSignboard();
        };
    }

    /** 1.12.2: 看板・旗・標識。違う種類なら null */
    private java.util.List<Object> textureSets(String type) {
        return switch (type) {
            case "SignBoard", "Signboard" -> this.textureSets(TextureManager.TexturePropertyType.SignBoard,
                property -> new TextureSetSignboard(SignboardConfig.of((SignBoardProperty) property)));
            case "Flag" -> this.textureSets(TextureManager.TexturePropertyType.Flag, property -> new TextureSetFlag(FlagConfig.of((FlagProperty) property)));
            case "RRS" -> this.textureSets(TextureManager.TexturePropertyType.RRS, property -> new TextureSetRRS(RRSConfig.of((RRSProperty) property)));
            default -> null;
        };
    }

    private java.util.List<Object> textureSets(TextureManager.TexturePropertyType type, java.util.function.Function<TextureProperty, Object> create) {
        return new java.util.ArrayList<>(TextureManager.INSTANCE.getTextureList(type).stream().map(create).toList());
    }

    /** 1.12.2 */
    @SuppressWarnings("unchecked")
    public void registerType(ResourceType type) {
        if (type.parent == null && ModelConfig.class.isAssignableFrom(type.cfgClass) && !this.typeMap.containsKey(type.name)) {
            this.registerType(type.name, (Class<? extends ModelConfig>) type.cfgClass, (Class<? extends ModelSetBase>) type.setClass);
        }
    }

    public String registerResourceSet(ResourceType type, java.io.File file) throws java.io.IOException {
        return this.registerModelset(type.name, jp.ngt.ngtlib.io.NGTText.decodeText(java.nio.file.Files.readAllBytes(file.toPath())), file.getName());
    }

    /** 読んだ設定から足す */
    public String registerResourceSet(ResourceType type, jp.ngt.rtm.modelpack.cfg.ResourceConfig cfg, String json) {
        if (cfg instanceof ModelConfig model) {
            return this.registerModelset(type.name, model, json, cfg.getName());
        }
        cfg.init();
        TextureManager.INSTANCE.register(TextureProperty.of((jp.ngt.rtm.modelpack.cfg.TextureConfig) cfg));
        return cfg.getName();
    }

    public void clearCache() {
        this.clearModelSetCache();
        jp.ngt.ngtlib.io.NGTFileLoader.invalidateAssets();
        jp.ngt.ngtlib.renderer.model.ModelLoader.clear();
    }

    /** 1.12.2: md5 は NPM の照合用 */
    public jp.ngt.ngtlib.renderer.model.IModelNGT loadModel(String modelName, int drawMode, boolean addModelMap, Object cfg, byte[] md5) {
        if (!jp.ngt.ngtlib.io.FileType.NPM.match(modelName)) {
            return this.loadModel(modelName, drawMode, addModelMap, cfg);
        }
        var accuracy = cfg instanceof ModelConfig config ? com.portofino.realtrainmodunofficial.modelpack.ModelSpec.accuracy(config)
            : jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM;
        return jp.ngt.ngtlib.renderer.model.EncryptedModel.getInstance(jp.ngt.ngtlib.io.NGTFileLoader.getInputStream("models/" + modelName), md5)
            .getModel(modelName, accuracy, drawMode);
    }
}
