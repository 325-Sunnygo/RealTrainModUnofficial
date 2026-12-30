package jp.ngt.ngtlib.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * original KaizPatchX jp.ngt.ngtlib.io.NGTJson
 * json string Gson cfg class directly
 * ( RTMU JSON )
 */
public final class NGTJson {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private NGTJson() {
    }

    /**
     * json fromobject generate
     *
     * @throws NGTFileLoadException json
     */
    public static <T> T getObjectFromJson(String json, Class<T> clazz) throws NGTFileLoadException {
        try {
            return GSON.fromJson(json, clazz);
        } catch (Exception e) {
            String message = "Can't load json : " + json + " (" + e.getMessage() + ")";
            throw new NGTFileLoadException(message, e);
        }
    }

    public static String getJsonFromObject(Object object) {
        return GSON.toJson(object);
    }

    public static String readFromJson(java.io.File file) {
        try {
            return java.nio.file.Files.readString(file.toPath());
        } catch (java.io.IOException e) {
            NGTLog.debug("[NGTJson] " + e);
            return "";
        }
    }

    public static void writeToJson(String json, java.io.File file) {
        try {
            java.nio.file.Files.writeString(file.toPath(), json);
        } catch (java.io.IOException e) {
            NGTLog.debug("[NGTJson] " + e);
        }
    }
}
