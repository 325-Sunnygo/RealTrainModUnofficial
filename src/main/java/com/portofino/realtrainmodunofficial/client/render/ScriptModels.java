package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureCoordinate;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.ngtlib.renderer.model.Vertex;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * スクリプトに渡すモデル。同じファイルは 1 つを共有する (本家 ModelObject と同じ)。
 * init で形を書き換えるスクリプトだけが自分専用の物を持つ。
 */
final class ScriptModels {
    /** これらに触れないスクリプトは、形を書き換えようがない。 */
    private static final Pattern TOUCHES_MODEL = Pattern.compile("\\.\\s*model\\b|getModelObject|modelObj");

    private record Key(String file, VecAccuracy accuracy) {
    }

    private record Shared(WeakReference<PolygonModel> model, long signature) {
    }

    private static final Map<Key, Shared> MODELS = new HashMap<>();

    private ScriptModels() {
    }

    static boolean mayModify(String source) {
        return TOUCHES_MODEL.matcher(source).find();
    }

    static synchronized void invalidateAll() {
        MODELS.clear();
    }

    /** @param isolated init で書き換える可能性があるので、共有物を渡さない */
    static synchronized PolygonModel load(String file, VecAccuracy accuracy, boolean isolated) {
        if (file == null || file.isBlank()) {
            return new PolygonModel();
        }
        Key key = new Key(file, accuracy);
        PolygonModel shared = shared(key);
        if (shared != null) {
            return isolated ? isolatedCopy(shared) : shared;
        }
        PolygonModel model = parse(file, accuracy);
        if (!isolated) {
            MODELS.put(key, new Shared(new WeakReference<>(model), signature(model)));
        } else {
            // 初回は解析した物をそのまま使い、settle で共有に回す。
            MODELS.put(key, new Shared(new WeakReference<>(null), signature(model)));
        }
        return model;
    }

    /** init の後に呼ぶ。書き換えられていなければ共有物に戻す。 */
    static synchronized PolygonModel settle(PolygonModel model, String file, VecAccuracy accuracy) {
        Key key = new Key(file, accuracy);
        Shared entry = MODELS.get(key);
        if (entry == null || entry.signature != signature(model)) {
            return model;
        }
        PolygonModel shared = entry.model.get();
        if (shared != null) {
            return shared;
        }
        MODELS.put(key, new Shared(new WeakReference<>(model), entry.signature));
        return model;
    }

    private static PolygonModel shared(Key key) {
        Shared entry = MODELS.get(key);
        return entry == null ? null : entry.model.get();
    }

    private static PolygonModel parse(String file, VecAccuracy accuracy) {
        try {
            byte[] bytes = NGTFileLoader.findAsset("models/" + file);
            if (bytes == null) {
                bytes = NGTFileLoader.findAsset(file);
            }
            PolygonModel model = bytes == null ? null : ModelLoader.parse(bytes, file, accuracy, 4);
            return model == null ? new PolygonModel() : model;
        } catch (IOException | RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Script model not readable: {}", file, e);
            return new PolygonModel();
        }
    }

    /** 頂点の共有関係と法線を保ったまま複製する。 */
    private static PolygonModel isolatedCopy(PolygonModel source) {
        PolygonModel copy = new PolygonModel();
        copy.accuracy = source.accuracy;
        copy.drawMode = source.drawMode;
        copy.fileName = source.fileName;
        copy.sizeBox = source.sizeBox.clone();
        copy.materials.putAll(source.materials);
        Map<Vertex, Vertex> vertices = new IdentityHashMap<>();
        source.vertices.forEach(vertex -> copy.vertices.add(copy(vertex, vertices)));
        for (GroupObject group : source.groupObjects) {
            GroupObject target = new GroupObject(group.name, group.drawMode);
            target.smoothingAngle = group.smoothingAngle;
            for (Face face : group.faces) {
                target.faces.add(copy(face, vertices));
            }
            copy.groupObjects.add(target);
        }
        return copy;
    }

    private static Face copy(Face source, Map<Vertex, Vertex> vertices) {
        Face face = new Face(source.vertices.length, source.materialId);
        TextureCoordinate[] coordinates = source.getTextureCoordinates();
        for (int i = 0; i < source.vertices.length; i++) {
            face.addVertex(i, copy(source.vertices[i], vertices), coordinates[i] == null ? null : coordinates[i].copy());
        }
        face.faceNormal = copy(source.faceNormal, vertices);
        if (source.vertexNormals != null) {
            face.vertexNormals = new Vertex[source.vertexNormals.length];
            for (int i = 0; i < face.vertexNormals.length; i++) {
                face.vertexNormals[i] = copy(source.vertexNormals[i], vertices);
            }
        }
        return face;
    }

    private static Vertex copy(Vertex source, Map<Vertex, Vertex> vertices) {
        return source == null ? null : vertices.computeIfAbsent(source, Vertex::copy);
    }

    /** 本家 ModelObject.createModelSignature */
    private static long signature(PolygonModel model) {
        long hash = model.groupObjects.size();
        for (GroupObject group : model.groupObjects) {
            hash = 31L * hash + group.name.hashCode();
            hash = 31L * hash + group.faces.size();
            for (Face face : group.faces) {
                hash = 31L * hash + face.materialId;
                TextureCoordinate[] coordinates = face.getTextureCoordinates();
                for (int i = 0; i < face.vertices.length; i++) {
                    hash = mix(hash, face.vertices[i]);
                    TextureCoordinate coordinate = coordinates[i];
                    if (coordinate != null) {
                        hash = 31L * hash + Float.floatToRawIntBits(coordinate.getU());
                        hash = 31L * hash + Float.floatToRawIntBits(coordinate.getV());
                    }
                }
            }
        }
        return hash;
    }

    private static long mix(long hash, Vertex vertex) {
        if (vertex == null) {
            return 31L * hash;
        }
        hash = 1099511628211L * hash + Float.floatToRawIntBits(vertex.getX());
        hash = 1099511628211L * hash + Float.floatToRawIntBits(vertex.getY());
        return 1099511628211L * hash + Float.floatToRawIntBits(vertex.getZ());
    }
}
