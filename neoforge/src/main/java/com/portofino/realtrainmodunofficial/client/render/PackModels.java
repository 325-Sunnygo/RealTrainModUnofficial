package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import com.portofino.realtrainmodunofficial.client.model.ModelShapes;
import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import com.portofino.realtrainmodunofficial.script.PackScriptSource;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureCoordinate;
import jp.ngt.ngtlib.renderer.model.Vertex;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.SignalConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.render.BasicPartsRenderer;
import jp.ngt.rtm.render.BasicRailPartsRenderer;
import jp.ngt.rtm.render.BasicSignalPartsRenderer;
import jp.ngt.rtm.render.BasicVehiclePartsRenderer;
import jp.ngt.rtm.render.MCModelRenderer;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.PartsRenderer;
import jp.ngt.rtm.render.WirePartsRenderer;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** PackModel を作って覚える */
public final class PackModels {
    /** スクリプトが無い時の描き方 (本家 ModelSet〜Client) */
    public enum Kind { VEHICLE, BOGIE, OBJECT, SIGNAL, WIRE, RAIL }

    /** モデルの形に触りうる呼び出し */
    private static final Pattern TOUCHES_MODEL = Pattern.compile("\\.\\s*model\\b|getModelObject|modelObj");
    /** 作れなかった物 */
    private static final Object INVALID = new Object();
    private static final Map<Object, Object> MODELS = new IdentityHashMap<>();

    private PackModels() {}

    public static void clear() {
        for (Object model : MODELS.values()) if (model instanceof PackModel made) made.close();
        MODELS.clear();
        ModelShapes.clear();
        jp.ngt.ngtlib.event.NGTEventHandlerClient.INSTANCE.onChangeTexture();
        PackTextures.clear();
        ScriptGroups.clear();
    }

    /** owner: 定義。作れなければ null (警告は 1 回) */
    public static PackModel of(Object owner, ModelSpec spec, Supplier<ModelSetBase<?>> modelSet, Kind kind) {
        Object known = MODELS.get(owner);
        if (known == null) {
            try {
                known = spec.exists() ? create(spec, modelSet.get(), kind) : INVALID;
            } catch (Throwable broken) {
                RealTrainModUnofficial.LOGGER.warn("[RTMU] モデルを作れません: {} ({})", spec.file(), spec.script(), broken);
                known = INVALID;
            }
            MODELS.put(owner, known);
        }
        return known == INVALID ? null : (PackModel) known;
    }

    public static PackModel of(com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition definition) {
        var category = definition.getCategory();
        return of(definition, definition.getModel(), definition::getModelSet,
            category == com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.SIGNAL ? Kind.SIGNAL
                : category == com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.WIRE ? Kind.WIRE : Kind.OBJECT);
    }

    private static PackModel create(ModelSpec spec, ModelSetBase<?> modelSet, Kind kind) throws ReflectiveOperationException {
        String source = null;
        PartsRenderer renderer;
        PolygonModel shown = ModelShapes.outline(spec);
        if (spec.scripted()) {
            source = ModelPackManager.INSTANCE.getScript(spec.script(), spec.pack());
            if (source == null) throw new IllegalStateException("Script not found: " + spec.script());
            source = PackScriptSource.prepare(source, spec.script());
            renderer = PartsRenderer.getRendererWithScript(ScriptUtil.doScript(source, spec.script()), String.valueOf(kind != Kind.BOGIE));
            renderer.scriptName = spec.script();
        } else {
            renderer = switch (kind) {
                case VEHICLE -> new BasicVehiclePartsRenderer("true");
                case SIGNAL -> new BasicSignalPartsRenderer((SignalConfig) modelSet.getConfig());
                case WIRE -> new WirePartsRenderer(false);
                case RAIL -> new BasicRailPartsRenderer();
                default -> shown.getType() == FileType.CLASS ? new MCModelRenderer(String.valueOf(kind != Kind.BOGIE)) : new BasicPartsRenderer();
            };
        }
        // 形を書き換えるかもしれないなら、自分だけの写しで init (本家)
        boolean isolated = source != null && TOUCHES_MODEL.matcher(source).find() && !shown.getGroupObjects().isEmpty();
        PolygonModel model = isolated ? ModelShapes.copy(spec) : shown;
        ModelObject object = new ModelObject(model, spec.textures());
        object.renderer = renderer;
        ModelMesh mesh = ModelShapes.mesh(spec);
        if (isolated) {
            long before = signature(model);
            renderer.init(modelSet, object);
            if (before == signature(model)) {
                object.model = shown;
            } else {
                PolygonModel changed = model.deepCopy();
                object.model = changed;
                mesh = new ModelMesh(() -> changed, spec.smoothing());
                ModelShapes.show(changed, mesh);
            }
        } else {
            renderer.init(modelSet, object);
        }
        return new PackModel(spec, object, mesh, source != null && source.contains("currentMatId"));
    }

    /** 本家 createModelSignature */
    private static long signature(PolygonModel model) {
        long hash = 31L * model.drawMode + model.getGroupObjects().size();
        for (var entry : model.getMaterials().entrySet()) {
            hash += (long) entry.getKey().hashCode() * 31 + entry.getValue().id + java.util.Objects.hashCode(entry.getValue().texture);
        }
        for (GroupObject group : model.getGroupObjects()) {
            hash = 31L * hash + group.name.hashCode();
            hash = 31L * hash + group.drawMode;
            hash = 31L * hash + Float.floatToRawIntBits(group.smoothingAngle);
            hash = 31L * hash + group.faces.size();
            for (Face face : group.faces) {
                hash = 31L * hash + face.materialId;
                hash = 31L * hash + face.vertices.length;
                hash = mix(hash, face.faceNormal);
                for (int i = 0; i < face.vertices.length; i++) {
                    hash = mix(hash, face.vertices[i]);
                    TextureCoordinate uv = face.textureCoordinates[i];
                    if (uv != null) hash = 31L * (31L * hash + Float.floatToRawIntBits(uv.getU())) + Float.floatToRawIntBits(uv.getV());
                    if (face.vertexNormals != null) hash = mix(hash, face.vertexNormals[i]);
                }
            }
        }
        return hash;
    }

    private static long mix(long hash, Vertex vertex) {
        if (vertex == null) return 31L * hash;
        hash = 1099511628211L * hash + Float.floatToRawIntBits(vertex.x);
        hash = 1099511628211L * hash + Float.floatToRawIntBits(vertex.y);
        return 1099511628211L * hash + Float.floatToRawIntBits(vertex.z);
    }
}
