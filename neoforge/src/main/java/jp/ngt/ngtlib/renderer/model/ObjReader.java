package jp.ngt.ngtlib.renderer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** OBJ (本家 ObjModel) */
final class ObjReader extends ModelReader {
    private static final float SMOOTHING = 60.0F;

    private final List<Vertex> vertices = new ArrayList<>();
    private final List<TextureCoordinate> coordinates = new ArrayList<>();
    private byte material;

    ObjReader(PolygonModel model) { super(model); }

    void materials(byte[] mtl) {
        Map<String, Material> materials = this.model.getMaterials();
        decode(mtl).lines().map(String::trim).filter(line -> line.startsWith("newmtl")).map(line -> line.split("\\s+"))
            .filter(words -> words.length > 1 && words[0].equals("newmtl"))
            .forEach(words -> materials.put(words[1], new Material((byte) materials.size(), null)));
    }

    @Override
    void line(int start, int end) {
        int next = this.second(start, end);
        if (this.starts(start, end, "f")) this.face(next, end);
        else if (this.starts(start, end, "vt")) this.coordinate(next, end);
        else if (this.starts(start, end, "v")) this.vertex(next, end);
        else if (this.starts(start, end, "g") || this.starts(start, end, "o")) this.begin(this.text.substring(next, end), SMOOTHING);
        else if (this.starts(start, end, "usemtl")) {
            Material known = this.model.getMaterials().get(this.text.substring(next, this.wordEnd(next, end)));
            if (known != null) this.material = known.id;
        }
    }

    private void vertex(int x, int end) {
        int xEnd = this.wordEnd(x, end), y = this.word(xEnd, end), yEnd = this.wordEnd(y, end);
        int z = this.word(yEnd, end), zEnd = this.wordEnd(z, end);
        // 4 つ目がある行は飛ばす (本家)
        if (zEnd != end) return;
        Vertex vertex = Vertex.create(this.number(x, xEnd), this.number(y, yEnd), this.number(z, zEnd), this.model.accuracy);
        this.vertices.add(vertex);
        this.model.calcSizeBox(vertex);
    }

    private void coordinate(int u, int end) {
        int uEnd = this.wordEnd(u, end), v = this.word(uEnd, end);
        this.coordinates.add(TextureCoordinate.create(this.number(u, uEnd), 1.0F - this.number(v, this.wordEnd(v, end)), this.model.accuracy));
    }

    private void face(int start, int end) {
        if (this.group == null) this.begin("Default", SMOOTHING);
        int[] at = new int[4];
        int count = 0;
        for (int i = start; i < end; i = this.word(this.wordEnd(i, end), end)) {
            if (count == at.length) at = java.util.Arrays.copyOf(at, count * 2);
            at[count++] = i;
        }
        if (count < 3) throw new IllegalArgumentException("Broken face");
        Face face = new Face((count - 2) * 3, this.material);
        for (int i = 0; i < face.vertices.length; i++) {
            int corner = at[i % 3 == 0 ? 0 : i / 3 + i % 3], stop = this.wordEnd(corner, end);
            int slash = this.stop(corner, stop), next = this.stop(Math.min(slash + 1, stop), stop);
            face.addVertex(i, this.vertices.get(this.integer(corner, slash) - 1),
                next > slash + 1 ? this.coordinates.get(this.integer(slash + 1, next) - 1) : null);
        }
        face.calculateFaceNormal(this.model.accuracy);
        this.group.faces.add(face);
    }

    /** 次の / */
    private int stop(int at, int end) {
        while (at < end && this.text.charAt(at) != '/') at++;
        return at;
    }
}
