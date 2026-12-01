package jp.ngt.ngtlib.renderer.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** jp.ngt.ngtlib.renderer.model.GroupObject */
public class GroupObject {
    public final String name;
    public final List<Face> faces = new ArrayList<>();
    /** renderingmode (GL_TRIANGLES=4 / GL_QUADS=7) */
    public byte drawMode = 4;
    /** ( ) 0 */
    public float smoothingAngle;

    public GroupObject(String name) {
        this.name = name == null ? "" : name;
    }

    public GroupObject(String name, int drawMode) {
        this(name);
        this.drawMode = (byte) drawMode;
    }

    public String getName() {
        return this.name;
    }

    /** calcVertexNormals: groupinner from vertex→ */
    public void calcVertexNormals(VecAccuracy accuracy) {
        Map<Vertex, List<Face>> faceMap = new HashMap<>(this.faces.size() * 4);
        for (Face face : this.faces) {
            if (face.faceNormal == null) {
                face.calculateFaceNormal(accuracy);
            }
            for (Vertex vertex : face.vertices) {
                if (vertex == null) {
                    continue;
                }
                List<Face> list = faceMap.computeIfAbsent(vertex, k -> new ArrayList<>());
                if (!list.contains(face)) {
                    list.add(face);
                }
            }
        }
        float angleCos = (float) Math.cos(Math.toRadians(this.smoothingAngle));
        for (Face face : this.faces) {
            face.calcVertexNormals(faceMap, angleCos, accuracy);
        }
    }

    /** render(smoothing): NGTTessellator rendering */
    public void render(boolean smoothing) {
        if (this.faces.isEmpty()) {
            return;
        }
        jp.ngt.ngtlib.renderer.NGTTessellator tessellator = jp.ngt.ngtlib.renderer.NGTTessellator.instance;
        tessellator.startDrawing(this.drawMode);
        this.render(tessellator, smoothing);
        tessellator.draw();
    }

    /** render(tessellator, smoothing): tessellator */
    public void render(Object tessellator, boolean smoothing) {
        for (Face face : this.faces) {
            face.addFaceForRender(tessellator, smoothing);
        }
    }

    public GroupObject copy(String newName) {
        GroupObject go = new GroupObject(newName, this.drawMode);
        go.smoothingAngle = this.smoothingAngle;
        for (Face face : this.faces) {
            go.faces.add(face.copy());
        }
        return go;
    }
}
