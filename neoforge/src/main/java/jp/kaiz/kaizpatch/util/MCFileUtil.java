package jp.kaiz.kaizpatch.util;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTText;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** テキストの読み込み。resource は File か ResourceLocation */
public class MCFileUtil {
    public static final Companion Companion = new Companion();
    private static final Pattern LINE = Pattern.compile("\r\n|[\n\r\u2028\u2029\u0085]");

    public static String readText(File file) throws IOException { return readText(file, false); }
    public static String readText(Object resource) throws IOException { return readText(resource, false); }

    public static String readText(File file, boolean indention) throws IOException {
        return read(NGTFileLoader.getInputStreamFromFile(file), indention ? System.lineSeparator() : "");
    }

    public static String readText(Object resource, boolean indention) throws IOException {
        InputStream stream = NGTFileLoader.getInputStream(resource);
        if (stream == null) throw new FileNotFoundException(String.valueOf(resource));
        return read(stream, indention ? System.lineSeparator() : "");
    }

    public static List<String> readTextList(File file) throws IOException { return lines(readText(file, true)); }
    public static List<String> readTextList(Object resource) throws IOException { return lines(readText(resource, true)); }

    private static List<String> lines(String text) {
        return new ArrayList<>(Arrays.asList(text.split(Pattern.quote(System.lineSeparator()), -1)));
    }

    private static String read(InputStream stream, String separator) throws IOException {
        try (stream) {
            return LINE.matcher(NGTText.decodeText(stream.readAllBytes())).replaceAll(Matcher.quoteReplacement(separator));
        }
    }

    public static final class Companion {
        private Companion() {
        }

        public String readText(File file) throws IOException { return MCFileUtil.readText(file); }
        public String readText(Object resource) throws IOException { return MCFileUtil.readText(resource); }
        public String readText(File file, boolean indention) throws IOException { return MCFileUtil.readText(file, indention); }
        public String readText(Object resource, boolean indention) throws IOException { return MCFileUtil.readText(resource, indention); }
        public List<String> readTextList(File file) throws IOException { return MCFileUtil.readTextList(file); }
        public List<String> readTextList(Object resource) throws IOException { return MCFileUtil.readTextList(resource); }
    }
}
