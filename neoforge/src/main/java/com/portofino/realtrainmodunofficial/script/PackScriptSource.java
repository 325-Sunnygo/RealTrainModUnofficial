package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.rtm.modelpack.ModelPackManager;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** スクリプト本文の前処理 */
public final class PackScriptSource {

    /** 足す物は無い (LegacyScope が担当) */
    public static final String PRELUDE = "";

    /** (int) の真似。負の高さだと 1 段上にずれる */
    private static final Pattern INT_CAST = Pattern.compile(
            "([=(,:?\\[]|\\breturn)(\\s*)([\\w.]+)\\s*<\\s*0\\s*\\?\\s*Math\\.ceil\\(\\3\\)\\s*:\\s*Math\\.floor\\(\\3\\)");

    private PackScriptSource() {
    }

    /** 1.7.10 に無かった負の高さに合わせる。Math.ceil のある文だけ見る */
    static String floorHeights(String source) {
        if (!source.contains("Math.ceil(")) return source;
        StringBuilder fixed = new StringBuilder(source.length());
        int done = 0;
        for (int ceil; (ceil = source.indexOf("Math.ceil(", done)) >= 0; ) {
            int from = ceil;
            int to = ceil;
            while (from > done && !endsStatement(source.charAt(from - 1))) from--;
            while (to < source.length() && !endsStatement(source.charAt(to))) to++;
            fixed.append(source, done, from).append(INT_CAST.matcher(source.substring(from, to)).replaceAll("$1$2Math.floor($3)"));
            done = to;
        }
        return fixed.append(source, done, source.length()).toString();
    }

    private static boolean endsStatement(char c) { return c == ';' || c == '{' || c == '}'; }

    /** パックのファイルを include まで開いた本文 */
    public static String load(String path, String pack) {
        String source = ModelPackManager.INSTANCE.getScript(path, pack);
        if (source == null) throw new IllegalStateException("Script not found: " + path);
        return prepare(source, path);
    }

    public static String prepare(String source) {
        return prepare(source, null);
    }

    public static String prepare(String source, String path) {
        return prepare(source, path, NGTFileLoader::findAsset);
    }

    public static String prepare(String source, String path, java.util.function.Function<String, byte[]> loader) {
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
