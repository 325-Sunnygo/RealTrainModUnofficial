package jp.ngt.ngtlib.io;

import java.util.ArrayList;
import java.util.List;

/** テキストの読み書き */
public final class NGTText {

    public NGTText() {
    }

    public static List<String> readText(java.io.File file, String encoding) {
        return readTextL(file, encoding);
    }

    public static List<String> readText(Object resource, String encoding) {
        try (java.io.InputStream in = NGTFileLoader.getInputStream(resource)) {
            return in == null ? new ArrayList<>() : readTextL(in, encoding);
        } catch (java.io.IOException failure) {
            return new ArrayList<>();
        }
    }

    public static String readText(java.io.File file, boolean indention, String encoding) {
        return append(readText(file, encoding), indention);
    }

    public static String readText(java.io.File file, boolean indention) {
        return append(readTextL(file, ""), indention);
    }

    public static String[] readText(java.io.File file) {
        return readTextL(file, "").toArray(String[]::new);
    }

    public static List<String> readText(Object resource) {
        return readTextLines(resource);
    }

    public static List<String> readTextLines(Object resource) {
        return readText(resource, "");
    }

    private static final java.nio.charset.Charset MS932_CHARSET;
    static {
        java.nio.charset.Charset cs = null;
        try {
            cs = java.nio.charset.Charset.forName("MS932");
        } catch (Exception ignored) {
        }
        MS932_CHARSET = cs;
    }

    public static String decodeText(byte[] bytes) {
        String utf8 = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        if (utf8.indexOf('\ufffd') >= 0 && MS932_CHARSET != null) {
            return new String(bytes, MS932_CHARSET);
        }
        return utf8;
    }

    private static final String LINE_SEPARATOR_PATTERN = "\r\n|[\n\r\u2028\u2029\u0085]";
    private static final java.util.regex.Pattern LINE_SEPARATOR_REGEX = java.util.regex.Pattern.compile(LINE_SEPARATOR_PATTERN);

    public static String append(java.util.List<String> list, boolean indention) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            sb.append(s);
            if (indention) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    public static String getText(Object resource, boolean indention) {
        try (java.io.InputStream in = NGTFileLoader.getInputStream(resource)) {
            if (in == null) {
                return "";
            }
            return LINE_SEPARATOR_REGEX.matcher(decodeText(in.readAllBytes()))
                    .replaceAll(indention ? "\n" : "");
        } catch (Exception ignored) {
            return "";
        }
    }

    public static List<String> readTextL(java.io.File file, String encoding) {
        try {
            return readTextL(NGTFileLoader.getInputStreamFromFile(file), encoding);
        } catch (java.io.IOException failure) {
            return new ArrayList<>();
        }
    }

    /** encoding が空なら UTF-8 か SJIS */
    public static List<String> readTextL(java.io.InputStream is, String encoding) {
        try (is) {
            byte[] bytes = is.readAllBytes();
            String text = encoding == null || encoding.isEmpty() ? decodeText(bytes) : new String(bytes, java.nio.charset.Charset.forName(encoding));
            List<String> lines = new ArrayList<>(java.util.Arrays.asList(LINE_SEPARATOR_REGEX.split(text, -1)));
            if (lines.getLast().isEmpty()) lines.removeLast();
            return lines;
        } catch (java.io.IOException failure) {
            return new ArrayList<>();
        }
    }

    public static String[][] readCSV(java.io.File file, String encoding) {
        return readText(file, encoding).stream().map(line -> line.split(",")).toArray(String[][]::new);
    }

    public static boolean writeToText(java.io.File file, String... texts) {
        try (java.io.PrintWriter pw = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String t : texts) {
                pw.println(t);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
