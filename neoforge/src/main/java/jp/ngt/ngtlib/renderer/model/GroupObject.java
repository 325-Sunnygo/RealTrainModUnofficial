package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.renderer.IRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 部品 */
public final class GroupObject {
    public String name;
    public byte drawMode;
    public float smoothingAngle;
    public List<Face> faces = new ArrayList<>();

    public GroupObject(int drawMode) { this("", drawMode); }

    public GroupObject(String name, int drawMode) {
        this.name = name;
        this.drawMode = (byte) drawMode;
    }

    /** 面と、その頂点の番号 */
    public static final class FaceSet {
        public final Face face;
        public final int index;

        public FaceSet(Face face, int index) {
            this.face = face;
            this.index = index;
        }
    }

    public void calcVertexNormals(VecAccuracy accuracy) {
        Map<Vertex, List<Face>> sharing = new HashMap<>(this.faces.size() * 4);
        for (Face face : this.faces) {
            if (face.faceNormal == null) face.calculateFaceNormal(accuracy);
            for (int i = 0; i < face.vertices.length; i++) {
                if (i > 2 && i % 3 != 2) continue;
                List<Face> list = sharing.computeIfAbsent(face.vertices[i], key -> new ArrayList<>());
                if (!list.contains(face)) list.add(face);
            }
        }
        float angleCos = NGTMath.cos(this.smoothingAngle);
        for (Face face : this.faces) face.calcVertexNormals(sharing, angleCos, accuracy);
    }

    public void render(boolean smoothing) {
        if (this.faces.isEmpty()) return;
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(this.drawMode);
        this.render(tessellator, smoothing);
        tessellator.draw();
    }

    public void render(IRenderer tessellator, boolean smoothing) {
        for (Face face : this.faces) face.addFaceForRender(tessellator, smoothing);
    }

    /** スムージング角は写さない (本家) */
    public GroupObject copy(String name) {
        GroupObject copy = new GroupObject(name, this.drawMode);
        for (Face face : this.faces) copy.faces.add(face.copy());
        return copy;
    }
}
