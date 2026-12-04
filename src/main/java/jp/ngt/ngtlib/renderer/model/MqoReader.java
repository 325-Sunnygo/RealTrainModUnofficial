package jp.ngt.ngtlib.renderer.model;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** MQO (Metasequoia) fast zero-regex parser */
public final class MqoReader {
    private static final Charset SHIFT_JIS = resolveShiftJis();

    private MqoReader() {
    }

    private static Charset resolveShiftJis() {
        try {
            return Charset.forName("Shift_JIS");
        } catch (Exception e) {
            return Charset.defaultCharset();
        }
    }

    public interface Handler {
        default void material(int index, String name, String texPath, float r, float g, float b, float a) {
        }

        default void objectStart(String name) {
        }

        default void facet(float angle) {
        }

        default void mirrorAxis(int axis) {
        }

        default void verticesStart() {
        }

        default void vertex(float x, float y, float z) {
        }

        default void face(int count, int materialId, int[] vertexIndices, float[] uvs) {
        }
    }

    public static String extractText(byte[] bytes, String name) throws IOException {
        if (bytes == null) {
            return null;
        }
        if (bytes.length > 4 && bytes[0] == 'P' && bytes[1] == 'K') {
            try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mqo")) {
                        return new String(zip.readAllBytes(), SHIFT_JIS);
                    }
                }
            }
            return null;
        }
        return new String(bytes, SHIFT_JIS);
    }

    public static void read(String text, Handler handler) {
        if (text == null || handler == null) {
            return;
        }
        int len = text.length();
        int chunk = 0; // 0=outer, 1=vertex, 2=face, 3=Material, 4=BVertex
        int materialIndex = 0;
        int lineStart = 0;
        while (lineStart < len) {
            int nl = text.indexOf('\n', lineStart);
            int lineEnd = nl < 0 ? len : nl;
            int s = lineStart;
            int e = lineEnd;
            lineStart = lineEnd + 1;

            while (s < e && text.charAt(s) <= ' ') s++;
            while (e > s && text.charAt(e - 1) <= ' ') e--;
            if (s == e) continue;
            if (e - s >= 2 && text.charAt(s) == '/' && text.charAt(s + 1) == '/') continue;

            if (e - s == 1 && text.charAt(s) == '{') continue;
            if (text.charAt(s) == '}') {
                chunk = 0;
                continue;
            }

            if (chunk != 0) {
                switch (chunk) {
                    case 1 -> readVertex(text, s, e, handler);
                    case 2 -> readFace(text, s, e, handler);
                    case 3 -> materialIndex = readMaterial(text, s, e, materialIndex, handler);
                    default -> { }
                }
                continue;
            }

            if (regionMatches(text, s, e, "Material ")) {
                chunk = 3;
                materialIndex = 0;
            } else if (regionMatches(text, s, e, "vertex ")) {
                chunk = 1;
                handler.verticesStart();
            } else if (regionMatches(text, s, e, "BVertex")) {
                chunk = 4;
            } else if (regionMatches(text, s, e, "face ")) {
                chunk = 2;
            } else if (regionMatches(text, s, e, "Object ")) {
                int q1 = text.indexOf('"', s + 7);
                int q2 = q1 >= 0 && q1 + 1 < e ? text.indexOf('"', q1 + 1) : -1;
                if (q2 > q1 && q2 < e) {
                    handler.objectStart(text.substring(q1 + 1, q2));
                }
            } else if (regionMatches(text, s, e, "facet ")) {
                int vs = skipSpaces(text, s + 6, e);
                int ve = nextSpace(text, vs, e);
                if (ve > vs) {
                    try {
                        handler.facet(Float.parseFloat(text.substring(vs, ve)));
                    } catch (NumberFormatException ignored) {
                    }
                }
            } else if (regionMatches(text, s, e, "mirror_axis ")) {
                int vs = skipSpaces(text, s + 12, e);
                int ve = nextSpace(text, vs, e);
                if (ve > vs) {
                    try {
                        handler.mirrorAxis(Integer.parseInt(text.substring(vs, ve)));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
    }

    private static void readVertex(String t, int s, int e, Handler handler) {
        int a1 = skipSpaces(t, s, e);
        int b1 = nextSpace(t, a1, e);
        int a2 = skipSpaces(t, b1, e);
        int b2 = nextSpace(t, a2, e);
        if (b1 <= a1 || b2 <= a2) return;
        int a3 = skipSpaces(t, b2, e);
        int b3 = nextSpace(t, a3, e);
        try {
            float x = Float.parseFloat(t.substring(a1, b1));
            float y = Float.parseFloat(t.substring(a2, b2));
            float z = b3 > a3 ? Float.parseFloat(t.substring(a3, b3)) : 0.0F;
            handler.vertex(x, y, z);
        } catch (NumberFormatException ignored) {
        }
    }

    private static void readFace(String t, int s, int e, Handler handler) {
        int sp = nextSpace(t, s, e);
        if (sp <= s || sp >= e) return;
        int count;
        try {
            count = Integer.parseInt(t.substring(s, sp));
        } catch (NumberFormatException ex) {
            return;
        }
        if (count < 3) return;

        int vStart = indexOfSub(t, sp, e, "V(");
        if (vStart < 0) return;
        int vOpen = vStart + 2;
        int vClose = t.indexOf(')', vOpen);
        if (vClose < 0 || vClose > e) return;

        int[] indices = new int[count];
        int pos = vOpen;
        try {
            for (int i = 0; i < count; i++) {
                pos = skipSpaces(t, pos, vClose);
                int tokEnd = nextSpace(t, pos, vClose);
                if (tokEnd <= pos) return;
                indices[i] = Integer.parseInt(t.substring(pos, tokEnd));
                pos = tokEnd;
            }
        } catch (NumberFormatException ex) {
            return;
        }

        int materialId = 0;
        int mStart = indexOfSub(t, sp, e, "M(");
        if (mStart >= 0) {
            int mOpen = mStart + 2;
            int mClose = t.indexOf(')', mOpen);
            if (mClose > mOpen && mClose <= e) {
                try {
                    materialId = Integer.parseInt(t.substring(mOpen, mClose).trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }

        float[] uvs = null;
        int uvStart = indexOfSub(t, sp, e, "UV(");
        if (uvStart >= 0) {
            int uOpen = uvStart + 3;
            int uClose = t.indexOf(')', uOpen);
            if (uClose > uOpen && uClose <= e) {
                uvs = new float[count * 2];
                int upos = uOpen;
                try {
                    for (int i = 0; i < count * 2; i++) {
                        upos = skipSpaces(t, upos, uClose);
                        int tokEnd = nextSpace(t, upos, uClose);
                        if (tokEnd <= upos) {
                            uvs = null;
                            break;
                        }
                        uvs[i] = Float.parseFloat(t.substring(upos, tokEnd));
                        upos = tokEnd;
                    }
                } catch (NumberFormatException ex) {
                    uvs = null;
                }
            }
        }
        handler.face(count, materialId, indices, uvs);
    }

    private static int readMaterial(String t, int s, int e, int index, Handler handler) {
        int tokEnd = nextSpace(t, s, e);
        if (tokEnd <= s) return index;
        String rawName = t.substring(s, tokEnd);
        String name = rawName.indexOf('"') >= 0 ? rawName.replace("\"", "") : rawName;
        if (name.isBlank()) return index;

        String texPath = null;
        int texIdx = indexOfSub(t, tokEnd, e, "tex(\"");
        if (texIdx >= 0) {
            int pStart = texIdx + 5;
            int pEnd = t.indexOf('"', pStart);
            if (pEnd >= pStart && pEnd <= e) {
                texPath = t.substring(pStart, pEnd);
            }
        }

        float r = 1.0F, g = 1.0F, b = 1.0F, a = 1.0F;
        int colIdx = indexOfSub(t, tokEnd, e, "col(");
        if (colIdx >= 0) {
            int cOpen = colIdx + 4;
            int cClose = t.indexOf(')', cOpen);
            if (cClose > cOpen && cClose <= e) {
                try {
                    int p0 = skipSpaces(t, cOpen, cClose);
                    int q0 = nextSpace(t, p0, cClose);
                    int p1 = skipSpaces(t, q0, cClose);
                    int q1 = nextSpace(t, p1, cClose);
                    int p2 = skipSpaces(t, q1, cClose);
                    int q2 = nextSpace(t, p2, cClose);
                    int p3 = skipSpaces(t, q2, cClose);
                    int q3 = nextSpace(t, p3, cClose);
                    if (q3 > p3) {
                        r = Float.parseFloat(t.substring(p0, q0));
                        g = Float.parseFloat(t.substring(p1, q1));
                        b = Float.parseFloat(t.substring(p2, q2));
                        a = Float.parseFloat(t.substring(p3, q3));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        handler.material(index, name, texPath, r, g, b, a);
        return index + 1;
    }

    private static boolean regionMatches(String t, int s, int e, String prefix) {
        return e - s >= prefix.length() && t.regionMatches(s, prefix, 0, prefix.length());
    }

    private static int skipSpaces(String t, int pos, int end) {
        while (pos < end && t.charAt(pos) <= ' ') pos++;
        return pos;
    }

    private static int nextSpace(String t, int pos, int end) {
        while (pos < end && t.charAt(pos) > ' ') pos++;
        return pos;
    }

    private static int indexOfSub(String t, int start, int end, String sub) {
        int idx = t.indexOf(sub, start);
        return idx >= 0 && idx + sub.length() <= end ? idx : -1;
    }
}
