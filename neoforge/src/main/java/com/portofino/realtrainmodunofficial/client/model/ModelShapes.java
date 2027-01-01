package com.portofino.realtrainmodunofficial.client.model;

import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.ModelFormatException;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureCoordinate;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.ngtlib.renderer.model.Vertex;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** モデルの形。画像が違っても同じファイルなら 1 つ */
public final class ModelShapes {
    private record Key(String file, VecAccuracy accuracy, float scale, boolean smooth) {}

    private static final Map<Key, ModelMesh> MESHES = new HashMap<>();
    /** スクリプトに見せたモデル → 形 */
    private static final Map<PolygonModel, ModelMesh> SHOWN = new WeakHashMap<>();

    private ModelShapes() {
    }

    public static void clear() {
        MESHES.values().forEach(ModelMesh::close);
        MESHES.clear();
        SHOWN.clear();
        NgtoShapes.clear();
        ModelWarmer.clear();
        ModelLoader.clear();
    }

    /** 名前と大きさだけのモデル。面は使う時に読む */
    public static PolygonModel outline(ModelSpec spec) {
        PolygonModel model = load(spec).outline(() -> load(spec));
        SHOWN.put(model, mesh(spec));
        return model;
    }

    /** 書き換える前の全部の面 */
    public static PolygonModel copy(ModelSpec spec) { return load(spec).deepCopy(); }

    public static void show(PolygonModel model, ModelMesh mesh) { SHOWN.put(model, mesh); }

    /** 知らないモデルなら null */
    public static ModelMesh mesh(PolygonModel model) { return SHOWN.get(model); }

    public static ModelMesh mesh(ModelSpec spec) {
        var key = new Key(NGTFileLoader.assetKey(path(spec), spec.pack()), spec.accuracy(), spec.scale(), spec.smoothing());
        return MESHES.computeIfAbsent(key, k -> new ModelMesh(() -> load(spec), spec.smoothing()));
    }

    private static String path(ModelSpec spec) { return "models/" + spec.file(); }

    /** 読んだ物を控えておく形か。ブロックの形は画像の一覧が要るので、描くスレッドで作る */
    static boolean kept(ModelSpec spec) {
        String file = spec.file();
        return spec.exists() && !FileType.CLASS.match(file) && !FileType.NGTO.match(file) && !FileType.NGTZ.match(file);
    }

    /** 共有の物。書き換えない */
    public static PolygonModel load(ModelSpec spec) {
        String file = spec.file();
        if (FileType.CLASS.match(file)) return ClassModelGeometry.model(file);
        if (FileType.NGTO.match(file) || FileType.NGTZ.match(file)) {
            byte[] bytes = NGTFileLoader.findAsset(path(spec), spec.pack());
            if (bytes == null) throw new ModelFormatException("Failed to load model : " + file);
            return NgtoModelGeometry.model(bytes, file, spec.scale());
        }
        PolygonModel model = ModelLoader.shared(path(spec), spec.pack(), spec.accuracy(), 4);
        if (model == null) throw new ModelFormatException("Can't find model file : " + file);
        return model;
    }

    /** 四角形の並び。x y z nx ny nz u v。stride が 10 なら色と明るさが続く */
    static void quads(GroupObject group, float[] data, int material, int stride) {
        for (int i = 0; i + stride * 4 <= data.length; i += stride * 4) {
            Face face = new Face(4, material);
            face.vertexNormals = new Vertex[4];
            if (stride == 10) {
                face.colors = new int[4];
                face.lights = new int[4];
            }
            for (int corner = 0; corner < 4; corner++) {
                int o = i + corner * stride;
                if (stride == 10) {
                    face.colors[corner] = Float.floatToRawIntBits(data[o + 8]);
                    face.lights[corner] = Float.floatToRawIntBits(data[o + 9]);
                }
                face.addVertex(corner, Vertex.create(data[o], data[o + 1], data[o + 2], VecAccuracy.MEDIUM),
                    TextureCoordinate.create(data[o + 6], data[o + 7], VecAccuracy.MEDIUM));
                face.vertexNormals[corner] = Vertex.create(data[o + 3], data[o + 4], data[o + 5], VecAccuracy.MEDIUM);
            }
            face.faceNormal = face.vertexNormals[0];
            group.faces.add(face);
        }
    }

    /** 全部の点が入る箱 */
    static void bounds(PolygonModel model) {
        float[] box = model.sizeBox;
        Arrays.fill(box, 0);
        for (GroupObject group : model.groupObjects) {
            for (Face face : group.faces) {
                for (Vertex vertex : face.vertices) {
                    box[0] = Math.min(box[0], vertex.x);
                    box[1] = Math.min(box[1], vertex.y);
                    box[2] = Math.min(box[2], vertex.z);
                    box[3] = Math.max(box[3], vertex.x);
                    box[4] = Math.max(box[4], vertex.y);
                    box[5] = Math.max(box[5], vertex.z);
                }
            }
        }
    }
}
