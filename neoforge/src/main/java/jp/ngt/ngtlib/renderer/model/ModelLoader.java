package jp.ngt.ngtlib.renderer.model;

import com.portofino.realtrainmodunofficial.util.ConfiguredModelCache;
import jp.ngt.ngtlib.io.NGTFileLoader;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** モデルを読む (本家 ModelLoader) */
public final class ModelLoader {
    private static final int TRIANGLES = 4;
    private static final ConfiguredModelCache<PolygonModel> PARSED = new ConfiguredModelCache<>(PolygonModel::estimateMemoryBytes, model -> {});
    private static final Map<String, Object> READING = new ConcurrentHashMap<>();

    public ModelLoader() {
    }

    /** 毎回別の物を返す */
    public static PolygonModel loadModel(Object resource, VecAccuracy accuracy) { return loadModel(resource, accuracy, new Object[0]); }

    /** options: 描画の種類 */
    public static PolygonModel loadModel(Object resource, VecAccuracy accuracy, Object... options) {
        int mode = drawMode(options);
        if (resource instanceof File file) {
            File mtl = new File(file.getParentFile(), companion(file.getName()));
            try {
                return parse(Files.readAllBytes(file.toPath()), mtl.isFile() && !mtl.equals(file) ? Files.readAllBytes(mtl.toPath()) : null,
                    file.getName(), accuracy, mode);
            } catch (IOException failure) {
                throw new ModelFormatException("Failed to load model : " + file.getName(), failure);
            }
        }
        PolygonModel model = shared(String.valueOf(resource), null, accuracy, mode);
        return model == null ? null : model.deepCopy();
    }

    /** 1.12.2 */
    public static PolygonModel loadModel__NGTLIB(Object resource, VecAccuracy accuracy, Object... options) {
        return loadModel(resource, accuracy, options);
    }

    /** 共有の物。書き換えない */
    public static PolygonModel shared(String path, String pack, VecAccuracy accuracy, int mode) {
        String key = key(path, pack, accuracy, mode);
        PolygonModel known = PARSED.get(key);
        if (known != null) return known;
        // 同じファイルは 1 つのスレッドだけが読む
        Object reading = READING.computeIfAbsent(key, k -> new Object());
        synchronized (reading) {
            try {
                return PARSED.computeIfAbsent(key, k -> parse(path, pack, accuracy, mode));
            } finally {
                READING.remove(key, reading);
            }
        }
    }

    private static PolygonModel parse(String path, String pack, VecAccuracy accuracy, int mode) {
        byte[] bytes = NGTFileLoader.findAsset(path, pack);
        if (bytes == null) throw new ModelFormatException("Failed to load model : " + path, new FileNotFoundException(path));
        String mtl = companion(path);
        return read(bytes, mtl.equals(path) ? null : NGTFileLoader.findAsset(mtl, pack), path, accuracy, mode);
    }

    public static void clear() { PARSED.clear(); }

    /** 読んであれば返す。書き換えない */
    public static PolygonModel cached(String path, String pack, VecAccuracy accuracy) {
        return PARSED.get(key(path, pack, accuracy, TRIANGLES));
    }

    public static void cache(String path, String pack, VecAccuracy accuracy, PolygonModel model) {
        PARSED.put(key(path, pack, accuracy, TRIANGLES), model);
    }

    private static String key(String path, String pack, VecAccuracy accuracy, int mode) {
        return NGTFileLoader.assetKey(path, pack) + "|" + accuracy + "|" + mode;
    }

    /** streams: モデル, MTL */
    public static PolygonModel loadModel(InputStream[] streams, String name, VecAccuracy accuracy, Object... options) {
        try {
            byte[] mtl = streams.length > 1 && streams[1] != null ? streams[1].readAllBytes() : null;
            return parse(streams[0].readAllBytes(), mtl, name, accuracy, drawMode(options));
        } catch (IOException failure) {
            throw new ModelFormatException("Failed to load model : " + name, failure);
        }
    }

    public static PolygonModel parse(byte[] bytes, String name) { return parse(bytes, null, name, VecAccuracy.MEDIUM, TRIANGLES); }

    public static PolygonModel parse(byte[] bytes, byte[] mtl, String name, VecAccuracy accuracy, int drawMode) {
        PolygonModel model = read(bytes, mtl, name, accuracy, drawMode);
        if (model != null) model.calcVertexNormals();
        return model;
    }

    /** 頂点の法線はまだ無い。知らない種類なら null */
    public static PolygonModel read(byte[] bytes, byte[] mtl, String name, VecAccuracy accuracy, int drawMode) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith("obj")) {
            var reader = new ObjReader(PolygonModel.create(name, TRIANGLES, accuracy));
            if (mtl != null) reader.materials(mtl);
            return reader.read(ModelReader.decode(bytes));
        }
        boolean zip = lower.endsWith("mqoz");
        if (!zip && !lower.endsWith("mqo")) return null;
        return new MqoReader(PolygonModel.create(name, zip ? TRIANGLES : drawMode, accuracy)).read(ModelReader.decode(zip ? unzip(bytes, name) : bytes));
    }

    /** 隣の MTL */
    private static String companion(String path) { return path.replace(".obj", ".mtl"); }

    private static byte[] unzip(byte[] bytes, String name) {
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                if (entry.getName().endsWith("mqo")) return zip.readAllBytes();
            }
        } catch (IOException failure) {
            throw new ModelFormatException("Exception on reading MQOZ : " + name, failure);
        }
        throw new ModelFormatException("No MQO in " + name);
    }

    private static int drawMode(Object options) {
        return switch (options) {
            case Number value -> value.intValue();
            case Object[] array when array.length > 0 -> drawMode(array[0]);
            case List<?> list when !list.isEmpty() -> drawMode(list.get(0));
            case ScriptObjectMirror array when array.isArray() && array.hasSlot(0) -> drawMode(array.getSlot(0));
            case null, default -> TRIANGLES;
        };
    }
}
