package jp.ngt.ngtlib.io;

import java.util.ArrayList;
import java.util.List;

/** NGTLib jp.ngt.ngtlib.io.NGTText (script */
public final class NGTText {

    private NGTText() {
    }

    /** KaizPatchX keeps the encoding parameter for sourc… */
    public static List<String> readText(Object resource, String encoding) {
        if (resource instanceof java.io.File file) {
            try {
                String text = decodeText(java.nio.file.Files.readAllBytes(file.toPath()));
                return new ArrayList<>(java.util.Arrays.asList(LINE_SEPARATOR_REGEX.split(text)));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }
        return readTextLines(resource);
    }

    public static String readText(java.io.File file, boolean indention, String encoding) {
        return append(readText(file, encoding), indention);
    }

    public static List<String> readText(Object resource) {
        return readTextLines(resource);
    }

    /** inner set (ResourceLocation / pathstring) 1 … */
    public static List<String> readTextLines(Object resource) {
        List<String> lines = new ArrayList<>();
        try (java.io.InputStream in = NGTFileLoader.getInputStream(resource)) {
            if (in == null) {
                return lines;
            }
            String text = decodeText(in.readAllBytes());
            // Legacy behavior.
            java.util.Collections.addAll(lines, LINE_SEPARATOR_REGEX.split(text, -1));
        } catch (Exception ignored) {
            // then (call include skip )
        }
        return lines;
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

    /** jp.kaiz.kaizpatch.util.MCFileUtil.readText */
    public static String decodeText(byte[] bytes) {
        String utf8 = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
        if (utf8.indexOf('\ufffd') >= 0 && MS932_CHARSET != null) {
            return new String(bytes, MS932_CHARSET);
        }
        return utf8;
    }

    private static final String LINE_SEPARATOR_PATTERN = "\r\n|[\n\r\u2028\u2029\u0085]";
    private static final java.util.regex.Pattern LINE_SEPARATOR_REGEX = java.util.regex.Pattern.compile(LINE_SEPARATOR_PATTERN);

    public static String loadText(Object resource) {
        return "";
    }

    public static String createText(Object... args) {
        return "";
    }

    public static void writeText(Object... args) {
    }

    public static void appendText(Object... args) {
    }

    public static String applyTextStyles(Object... args) {
        return args != null && args.length > 0 ? String.valueOf(args[0]) : "";
    }

    /** originalappend: coupling */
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

    /** NGTText.getText(ResourceLocation, boolean) */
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

    /** originalreadTextL: InputStream from */
    public static java.util.List<String> readTextL(java.io.InputStream is, String encoding) {
        java.util.List<String> list = new java.util.ArrayList<>();
        try {
            java.nio.charset.Charset cs = (encoding == null || encoding.isEmpty())
                ? java.nio.charset.StandardCharsets.UTF_8 : java.nio.charset.Charset.forName(encoding);
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is, cs));
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(line);
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    /** originalreadCSV */
    public static String[][] readCSV(java.io.File file, String encoding) {
        try (java.io.InputStream in = new java.io.FileInputStream(file)) {
            java.util.List<String> texts = readTextL(in, encoding);
            String[][] out = new String[texts.size()][];
            for (int i = 0; i < texts.size(); i++) {
                out[i] = texts.get(i).split(",");
            }
            return out;
        } catch (Exception e) {
            return new String[0][];
        }
    }

    /** originalwriteToText: file */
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
