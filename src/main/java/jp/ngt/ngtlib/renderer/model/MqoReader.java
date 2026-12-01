package jp.ngt.ngtlib.renderer.model;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** MQO (Metasequoia) read */
public final class MqoReader {
    private static final Pattern OBJECT_NAME = Pattern.compile("Object\\s+\"([^\"]*)\"");
    private static final Pattern TEX = Pattern.compile("tex\\(\"([^\"]*)\"\\)");
    private static final Pattern COL = Pattern.compile("col\\(([-0-9.]+)\\s+([-0-9.]+)\\s+([-0-9.]+)\\s+([-0-9.]+)\\)");
    private static final Pattern V = Pattern.compile("V\\(([^)]*)\\)");
    private static final Pattern M = Pattern.compile("M\\(([^)]*)\\)");
    private static final Pattern UV = Pattern.compile("UV\\(([^)]*)\\)");

    private MqoReader() {
    }

    /** readresult required implementation */
    public interface Handler {
        /** Material chunk 1 index M(n) number */
        default void material(int index, String name, String texPath, float r, float g, float b, float a) {
        }

        /** Object chunk start facet / mirror value */
        default void objectStart(String name) {
        }

        /** (Object inner facet) */
        default void facet(float angle) {
        }

        /** (Object inner mirror_axis) 1=X, 2=Y, 4=Z */
        default void mirrorAxis(int axis) {
        }

        /** vertex chunk start to vertex */
        default void verticesStart() {
        }

        /** vertex 1 MQO ( front) z 2 case z 0 */
        default void vertex(float x, float y, float z) {
        }

        /** 1 vertexIndices front vertex chunkinner number order MQO… */
        default void face(int count, int materialId, int[] vertexIndices, float[] uvs) {
        }
    }

    /** .mqoz (zip inner .mqo) support */
    public static String extractText(byte[] bytes, String name) throws IOException {
        if (bytes == null) {
            return null;
        }
        if (bytes.length > 4 && bytes[0] == 'P' && bytes[1] == 'K') {
            try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mqo")) {
                        return new String(zip.readAllBytes(), charset());
                    }
                }
            }
            return null;
        }
        return new String(bytes, charset());
    }

    private static Charset charset() {
        try {
            return Charset.forName("Shift_JIS");
        } catch (Exception e) {
            return Charset.defaultCharset();
        }
    }

    /** MQO 1 Handler */
    public static void read(String text, Handler handler) {
        if (text == null || handler == null) {
            return;
        }
        // 0=outer, 1=vertex, 2=face, 3=Material, 4= (BVert…
        int chunk = 0;
        int materialIndex = 0;
        for (String raw : text.split("\\R")) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("//")) {
                continue;
            }
            if (line.equals("{")) {
                continue;
            }
            if (line.startsWith("}")) {
                chunk = 0;
                continue;
            }
            if (chunk != 0) {
                switch (chunk) {
                    case 1 -> readVertex(line, handler);
                    case 2 -> readFace(line, handler);
                    case 3 -> materialIndex = readMaterial(line, materialIndex, handler);
                    default -> { }
                }
                continue;
            }
            if (line.startsWith("Material ")) {
                chunk = 3;
                materialIndex = 0;
                continue;
            }
            if (line.startsWith("vertex ")) {
                chunk = 1;
                handler.verticesStart();
                continue;
            }
            if (line.startsWith("BVertex")) {
                // vertex support chunk ( rendering )
                chunk = 4;
                continue;
            }
            if (line.startsWith("face ")) {
                chunk = 2;
                continue;
            }
            Matcher om = OBJECT_NAME.matcher(line);
            if (om.find()) {
                handler.objectStart(om.group(1));
                continue;
            }
            if (line.startsWith("facet ")) {
                String[] p = line.split("\\s+");
                if (p.length > 1) {
                    try {
                        handler.facet(Float.parseFloat(p[1]));
                    } catch (NumberFormatException ignored) {
                    }
                }
                continue;
            }
            if (line.startsWith("mirror_axis ")) {
                String[] p = line.split("\\s+");
                if (p.length > 1) {
                    try {
                        handler.mirrorAxis(Integer.parseInt(p[1]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
    }

    private static void readVertex(String line, Handler handler) {
        String[] t = line.split("\\s+");
        try {
            if (t.length == 2) {
                handler.vertex(Float.parseFloat(t[0]), Float.parseFloat(t[1]), 0.0F);
            } else if (t.length >= 3) {
                handler.vertex(Float.parseFloat(t[0]), Float.parseFloat(t[1]), Float.parseFloat(t[2]));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private static void readFace(String line, Handler handler) {
        int sp = line.indexOf(' ');
        if (sp <= 0) {
            return;
        }
        int count;
        try {
            count = Integer.parseInt(line.substring(0, sp).trim());
        } catch (NumberFormatException e) {
            return;
        }
        if (count < 3) {
            return;
        }
        Matcher vm = V.matcher(line);
        if (!vm.find()) {
            return;
        }
        String[] vt = vm.group(1).trim().split("\\s+");
        if (vt.length < count) {
            return;
        }
        int[] indices = new int[count];
        try {
            for (int i = 0; i < count; i++) {
                indices[i] = Integer.parseInt(vt[i]);
            }
        } catch (NumberFormatException e) {
            return;
        }
        int materialId = 0;
        Matcher mm = M.matcher(line);
        if (mm.find()) {
            try {
                materialId = Integer.parseInt(mm.group(1).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        float[] uvs = null;
        Matcher um = UV.matcher(line);
        if (um.find()) {
            String[] ut = um.group(1).trim().split("\\s+");
            if (ut.length >= count * 2) {
                uvs = new float[count * 2];
                try {
                    for (int i = 0; i < count * 2; i++) {
                        uvs[i] = Float.parseFloat(ut[i]);
                    }
                } catch (NumberFormatException e) {
                    uvs = null;
                }
            }
        }
        handler.face(count, materialId, indices, uvs);
    }

    private static int readMaterial(String line, int index, Handler handler) {
        String[] tok = line.split("\\s+");
        if (tok.length == 0) {
            return index;
        }
        String name = tok[0].replace("\"", "");
        if (name.isBlank()) {
            return index;
        }
        Matcher tm = TEX.matcher(line);
        String texPath = tm.find() ? tm.group(1) : null;
        float r = 1.0F, g = 1.0F, b = 1.0F, a = 1.0F;
        Matcher cm = COL.matcher(line);
        if (cm.find()) {
            try {
                r = Float.parseFloat(cm.group(1));
                g = Float.parseFloat(cm.group(2));
                b = Float.parseFloat(cm.group(3));
                a = Float.parseFloat(cm.group(4));
            } catch (NumberFormatException ignored) {
            }
        }
        handler.material(index, name, texPath, r, g, b, a);
        return index + 1;
    }
}
