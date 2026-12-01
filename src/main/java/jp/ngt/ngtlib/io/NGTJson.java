package jp.ngt.ngtlib.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * original KaizPatchX jp.ngt.ngtlib.io.NGTJson
 * json string Gson cfg class directly
 * ( RTMU JSON )
 */
public final class NGTJson {
    private NGTJson() {
    }

    /**
     * json fromobject generate
     *
     * @throws NGTFileLoadException json
     */
    public static <T> T getObjectFromJson(String json, Class<T> clazz) throws NGTFileLoadException {
        try {
            return getGson().fromJson(json, clazz);
        } catch (Exception e) {
            String message = "Can't load json : " + json + " (" + e.getMessage() + ")";
            throw new NGTFileLoadException(message, e);
        }
    }

    public static String getJsonFromObject(Object object) {
        return getGson().toJson(object);
    }

    private static Gson getGson() {
        return new GsonBuilder().setPrettyPrinting().create();
    }
}
