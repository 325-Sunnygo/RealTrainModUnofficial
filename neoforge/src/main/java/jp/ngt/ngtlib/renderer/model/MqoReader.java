package jp.ngt.ngtlib.renderer.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** MQO (本家 MqoModel) */
final class MqoReader extends ModelReader {
    private static final int OUTSIDE = 0, VERTEX = 1, FACE = 2, MATERIAL = 3, THUMBNAIL = 4;
    private static final Pattern BLANKS = Pattern.compile("\\s+");

    private final List<Vertex> vertices = new ArrayList<>(256);
    private final Map<Vertex, Vertex> mirrored = new HashMap<>(256);
    private Vertex[] corners = new Vertex[8];
    private TextureCoordinate[] coordinates = new TextureCoordinate[8];
    private int chunk, mirror = -1;

    MqoReader(PolygonModel model) { super(model); }

    @Override
    void line(int start, int end) {
        if (this.chunk != OUTSIDE) {
            if (this.text.charAt(start) == '}') this.chunk = OUTSIDE;
            else if (this.chunk == FACE) this.face(start, end);
            else if (this.chunk == VERTEX) this.vertex(start, end);
            else if (this.chunk == MATERIAL) this.material(start, end);
        } else if (this.starts(start, end, "vertex")) {
            this.chunk = VERTEX;
            this.vertices.clear();
        } else if (this.starts(start, end, "face")) {
            this.chunk = FACE;
        } else if (this.starts(start, end, "Material")) {
            this.chunk = MATERIAL;
        } else if (this.starts(start, end, "Object")) {
            this.object(start, end);
        } else if (this.starts(start, end, "mirror_axis")) {
            int value = this.second(start, end), axis = this.integer(value, this.wordEnd(value, end));
            this.mirror = axis == 1 ? 0 : axis == 2 ? 1 : 2;
        } else if (this.starts(start, end, "facet")) {
            int value = this.second(start, end);
            this.group.smoothingAngle = this.number(value, this.wordEnd(value, end));
        } else if (this.starts(start, end, "Thumbnail")) {
            this.chunk = THUMBNAIL;
        }
    }

    private void object(int start, int end) {
        int open = this.text.indexOf('"', start, end), close = open < 0 ? -1 : this.text.indexOf('"', open + 2, end);
        if (close < 0) throw new IllegalArgumentException("Missing object name");
        this.begin(BLANKS.matcher(this.text.substring(open + 1, close)).replaceAll(" "), 0.0F);
        this.mirror = -1;
        this.mirrored.clear();
    }

    /** 名前は空白まで。番号は並び順 */
    private void material(int start, int end) {
        int stop = this.wordEnd(start, end);
        if (stop == end) throw new IllegalArgumentException("Broken material");
        Map<String, Material> materials = this.model.getMaterials();
        materials.put(this.text.substring(start, stop).replace("\"", ""), new Material((byte) materials.size(), null));
    }

    /** 2 つか 3 つの数。cm → m */
    private void vertex(int start, int end) {
        int xEnd = this.wordEnd(start, end), y = this.word(xEnd, end), yEnd = this.wordEnd(y, end);
        int z = this.word(yEnd, end), zEnd = this.wordEnd(z, end);
        if (y == end || zEnd != end) return;
        Vertex vertex = Vertex.create(this.number(start, xEnd) * 0.01F, this.number(y, yEnd) * 0.01F,
            z == end ? 0.0F : this.number(z, zEnd) * 0.01F, this.model.accuracy);
        this.vertices.add(vertex);
        this.model.calcSizeBox(vertex);
    }

    private void face(int start, int end) {
        if (this.group == null) this.begin("Default", 0.0F);
        int material = this.materialId(start, end), count = this.integer(start, this.wordEnd(start, end));
        // 点と線は除く
        if (count < 3) return;
        boolean quad = count == 4 && this.model.drawMode == 7;
        if (!quad && this.model.drawMode != 4) throw new IllegalArgumentException("Not a quad");
        this.corners(start, end, count);
        this.coordinates(start, end, count);
        Face face = new Face(quad ? 4 : (count - 2) * 3, material);
        for (int i = 0; i < face.vertices.length; i++) {
            // 面の向きが逆
            int corner = quad ? 3 - i : (count - (i % 3 == 0 ? 0 : i / 3 + i % 3)) % count;
            face.addVertex(i, this.corners[corner], this.coordinates[corner]);
        }
        face.calculateFaceNormal(this.model.accuracy);
        this.group.faces.add(face);
        if (this.mirror >= 0) this.group.faces.add(face.getMirror(this.mirror, this.mirrored, this.model.accuracy));
    }

    /** 括弧の中。無ければ -1 */
    private int open(String name, int start, int end) {
        int at = this.text.indexOf(name, start, end);
        return at < 0 || this.close(at + name.length(), end) < 0 ? -1 : at + name.length();
    }

    private int close(int open, int end) { return this.text.indexOf(')', open + 1, end); }

    private int materialId(int start, int end) {
        int open = this.open("M(", start, end);
        return open < 0 ? 0 : this.integer(open, this.close(open, end));
    }

    private void corners(int start, int end, int count) {
        if (count > this.corners.length) this.corners = Arrays.copyOf(this.corners, count * 2);
        int at = this.open("V(", start, end), close = at < 0 ? -1 : this.close(at, end);
        for (int i = 0; i < count; i++) {
            at = this.word(at, close);
            int stop = this.wordEnd(at, close);
            this.corners[i] = this.vertices.get(this.integer(at, stop));
            at = stop;
        }
    }

    private void coordinates(int start, int end, int count) {
        if (count > this.coordinates.length) this.coordinates = Arrays.copyOf(this.coordinates, count * 2);
        int at = this.open("UV(", start, end), close = at < 0 ? -1 : this.close(at, end);
        for (int i = 0; i < count; i++) {
            float u = 0.0F, v = 0.0F;
            if (at >= 0) {
                at = this.word(at, close);
                int stop = this.wordEnd(at, close), next = this.word(stop, close);
                if (next == close) throw new IllegalArgumentException("Missing UV");
                u = this.number(at, stop);
                v = this.number(next, at = this.wordEnd(next, close));
            }
            this.coordinates[i] = TextureCoordinate.create(u, v, this.model.accuracy);
        }
    }
}
