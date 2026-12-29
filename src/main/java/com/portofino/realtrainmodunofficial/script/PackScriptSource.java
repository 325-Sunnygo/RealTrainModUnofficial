package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.io.NGTFileLoader;

import java.util.HashSet;
import java.util.Set;

/** script commonfrontprocessing (client/server for) */
public final class PackScriptSource {

    /** 名前の解決は {@link LegacyScope} が行うので、スクリプトの前に足す物は無い。 */
    public static final String PRELUDE = "";

    private PackScriptSource() {
    }

    /** include decompress return ( exclude) */
    public static String prepare(String source) {
        return prepare(source, null);
    }

    /** ModelPackManager.loadScript same //include decompress */
    public static String prepare(String source, String path) {
        return prepare(source, path, NGTFileLoader::findAsset);
    }

    /** Allows development tools to resolve includes with… */
    public static String prepare(String source, String path, java.util.function.Function<String, byte[]> loader) {
        // KaizPatchX same: script
        return resolveIncludes(source, new HashSet<>(), loader);
    }

    public static String resolveIncludes(String source, Set<String> visited) {
        return resolveIncludes(source, visited, NGTFileLoader::findAsset);
    }

    public static String resolveIncludes(String source, Set<String> visited,
                                         java.util.function.Function<String, byte[]> loader) {
        return LegacyScriptIncludes.expand(source, visited, path -> {
            byte[] bytes = loader.apply(path);
            if (bytes == null) {
                return null;
            }
            return decode(bytes);
        });
    }

    public static String decode(byte[] bytes) {
        String text = jp.ngt.ngtlib.io.NGTText.decodeText(bytes);
        return text.startsWith("\ufeff") ? text.substring(1) : text;
    }

}
