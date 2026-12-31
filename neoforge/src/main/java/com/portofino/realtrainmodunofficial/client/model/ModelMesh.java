package com.portofino.realtrainmodunofficial.client.model;

import com.portofino.realtrainmodunofficial.client.render.gpu.Engine;
import com.portofino.realtrainmodunofficial.client.render.gpu.Geometry;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureCoordinate;
import jp.ngt.ngtlib.renderer.model.Vertex;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** 描く形にしたモデル。画像は持たない */
public final class ModelMesh {
    private static final int LIMIT = 4096;

    /** 部品のうち 1 材質分。from から to がその材質のピース */
    public record Run(int material, int from, int to, Geometry.Pieces pieces) {}

    private final Supplier<PolygonModel> source;
    private final boolean smooth;
    /** 名前の組 → 描く物。組は使い回される */
    private final Map<Set<String>, Run[]> runs = new IdentityHashMap<>();
    private Run[] whole;
    private Geometry geometry;
    private int version;
    /** 材質、部品の順 */
    private String[] names;
    private int[] materials;

    public ModelMesh(Supplier<PolygonModel> source, boolean smooth) {
        this.source = source;
        this.smooth = smooth;
    }

    public void close() {
        Engine.close(this.geometry);
        this.geometry = null;
        this.runs.clear();
        this.whole = null;
        this.version++;
    }

    /** 変わったら find し直す */
    public int version() {
        if (this.geometry == null) {
            this.build();
        } else if (!this.geometry.current()) {
            Geometry old = this.geometry;
            this.close();
            this.geometry = old.converted();
        }
        return this.version;
    }

    /** names が null なら全部。材質の番号順 */
    public Run[] find(Set<String> names) {
        this.version();
        if (names == null) return this.whole == null ? this.whole = this.collect(null) : this.whole;
        Run[] known = this.runs.get(names);
        if (known == null) {
            if (this.runs.size() >= LIMIT) this.runs.clear();
            this.runs.put(names, known = this.collect(names));
        }
        return known;
    }

    private Run[] collect(Set<String> names) {
        List<Run> found = new ArrayList<>();
        int from = 0;
        while (from < this.materials.length) {
            int to = from;
            BitSet used = new BitSet();
            for (; to < this.materials.length && this.materials[to] == this.materials[from]; to++) {
                if (names == null || names.contains(this.names[to])) used.set(to);
            }
            if (!used.isEmpty()) found.add(new Run(this.materials[from], from, to, this.geometry.pieces(used.stream().toArray())));
            from = to;
        }
        return found.toArray(Run[]::new);
    }

    private void build() {
        PolygonModel model = this.source.get();
        if (this.smooth) model.calcVertexNormals();
        List<GroupObject> groups = model.getGroupObjects();
        BitSet[] used = new BitSet[groups.size()];
        BitSet all = new BitSet();
        for (int i = 0; i < used.length; i++) {
            used[i] = new BitSet();
            for (Face face : groups.get(i).faces) used[i].set(face.materialId & 255);
            all.or(used[i]);
        }
        var out = new Geometry.Builder();
        List<String> names = new ArrayList<>();
        List<Integer> materials = new ArrayList<>();
        for (int material = all.nextSetBit(0); material >= 0; material = all.nextSetBit(material + 1)) {
            for (int i = 0; i < used.length; i++) {
                if (!used[i].get(material)) continue;
                out.piece();
                names.add(groups.get(i).name);
                materials.add(material);
                for (Face face : groups.get(i).faces) if ((face.materialId & 255) == material) this.add(out, face);
            }
        }
        this.geometry = out.build();
        this.names = names.toArray(String[]::new);
        this.materials = materials.stream().mapToInt(Integer::intValue).toArray();
    }

    /** 三角形の並びか四角形 */
    private void add(Geometry.Builder out, Face face) {
        int size = face.vertices.length;
        int[] index = new int[size];
        for (int i = 0; i < size; i++) {
            Vertex at = face.vertices[i], normal = this.smooth ? face.vertexNormals[i] : face.faceNormal;
            TextureCoordinate uv = face.textureCoordinates[i];
            index[i] = out.vertex(at.x, at.y, at.z, uv == null ? 0 : uv.getU(), uv == null ? 0 : uv.getV(),
                normal.x, normal.y, normal.z, face.colors == null ? -1 : face.colors[i], face.lights == null ? 0 : face.lights[i]);
        }
        if (size % 3 == 0) {
            for (int i = 0; i < size; i += 3) out.triangle(index[i], index[i + 1], index[i + 2]);
        } else {
            for (int i = 1; i + 1 < size; i++) out.triangle(index[0], index[i], index[i + 1]);
        }
    }
}
