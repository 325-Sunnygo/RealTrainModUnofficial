package jp.apple.appleextended.script.api.gif;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.io.ResourceLocationCustom;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** スクリプトから GIF を描く */
public final class ScriptGifRenderer {
    /** 読めなかった物は空 */
    private static final Map<String, Optional<GifAnimation>> CACHE = new ConcurrentHashMap<>();

    private ScriptGifRenderer() {
    }

    /** vertices: [[x, y, z] が 4 つ] */
    public static void setGif(Object vertices, String path) {
        float[][] points = points(vertices);
        if (points != null && path != null) {
            CACHE.computeIfAbsent(path, ScriptGifRenderer::load).ifPresent(gif -> gif.render(points));
        }
    }

    private static Optional<GifAnimation> load(String path) {
        try (InputStream stream = NGTFileLoader.getInputStream(new ResourceLocationCustom(path))) {
            return stream == null ? Optional.empty() : Optional.of(new GifAnimation(stream));
        } catch (IOException e) {
            NGTLog.debug("[ScriptGifRenderer] %s : %s", path, e);
            return Optional.empty();
        }
    }

    private static float[][] points(Object vertices) {
        if (vertices instanceof float[][] array) {
            return array;
        }
        if (!(vertices instanceof ScriptObjectMirror outer) || !outer.isArray() || outer.size() < 4) {
            return null;
        }
        float[][] points = new float[4][3];
        for (int i = 0; i < 4; i++) {
            if (!(outer.getSlot(i) instanceof ScriptObjectMirror inner) || !inner.isArray()) {
                return null;
            }
            for (int j = 0; j < 3; j++) {
                points[i][j] = inner.getSlot(j) instanceof Number number ? number.floatValue() : 0.0F;
            }
        }
        return points;
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
