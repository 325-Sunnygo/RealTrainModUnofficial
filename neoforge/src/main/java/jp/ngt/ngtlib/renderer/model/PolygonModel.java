package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.IRenderer;
import jp.ngt.ngtlib.renderer.LegacyRenderState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** MQO / OBJ のモデル */
public class PolygonModel implements IModelNGT {
    public final String fileName;
    public final int drawMode;
    public final VecAccuracy accuracy;
    public final float[] sizeBox = new float[6];
    /** 読み込みが済むと空 (本家) */
    public final List<Vertex> vertices = new ArrayList<>(0);
    public final List<GroupObject> groupObjects = new ArrayList<>(16);
    /** 本家と同じ並びにするため HashMap */
    private final Map<String, Material> materials = new HashMap<>();
    private boolean smooth, outline;
    private int outlined;

    public PolygonModel() { this("", 4, VecAccuracy.MEDIUM); }

    public PolygonModel(String fileName, int drawMode, VecAccuracy accuracy) {
        this.fileName = fileName;
        this.drawMode = drawMode;
        this.accuracy = accuracy;
    }

    /** 本家の型にする */
    static PolygonModel create(String fileName, int drawMode, VecAccuracy accuracy) {
        FileType type = FileType.getType(fileName.toLowerCase(java.util.Locale.ROOT));
        if (type == FileType.OBJ) return new ObjModel(fileName, drawMode, accuracy);
        if (type == FileType.MQOZ) return new MqozModel(fileName, drawMode, accuracy);
        return type == FileType.MQO ? new MqoModel(fileName, drawMode, accuracy) : new PolygonModel(fileName, drawMode, accuracy);
    }

    @Override public FileType getType() { return FileType.getType(this.fileName); }
    @Override public int getDrawMode() { return this.drawMode; }
    @Override public List<GroupObject> getGroupObjects() { return this.groupObjects; }
    @Override public Map<String, Material> getMaterials() { return this.materials; }
    /** 1.12.2 */
    public final float[] getSize() { return this.sizeBox; }

    /** 読んだままの形か。共有のメッシュで描ける */
    private boolean untouched() {
        if (!this.outline || this.groupObjects.size() != this.outlined) return false;
        for (GroupObject group : this.groupObjects) if (!(group.faces instanceof LazyFaces lazy) || lazy.touched()) return false;
        return true;
    }

    void calcSizeBox(Vertex vertex) {
        grow(0, vertex.x);
        grow(1, vertex.y);
        grow(2, vertex.z);
    }

    private void grow(int axis, float value) {
        if (value < this.sizeBox[axis]) this.sizeBox[axis] = value;
        else if (value > this.sizeBox[axis + 3]) this.sizeBox[axis + 3] = value;
    }

    /** 滑らかに描く時だけ要る */
    public synchronized void calcVertexNormals() {
        if (this.smooth) return;
        for (GroupObject group : this.groupObjects) group.calcVertexNormals(this.accuracy);
        this.smooth = true;
    }

    public void tessellateAll(IRenderer tessellator, boolean smoothing) {
        for (GroupObject group : this.groupObjects) group.render(tessellator, smoothing);
    }

    @Override
    public void renderAll(boolean smoothing) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) return;
        if (smoothing) recorder.state().shade(LegacyRenderState.SMOOTH);
        if (this.untouched()) recorder.renderGroups(null, this, GLRecorder.ANY);
        else for (GroupObject group : this.groupObjects) recorder.drawModelGroup(group, smoothing);
        if (smoothing) recorder.state().shade(LegacyRenderState.FLAT);
    }

    /** 同じ名前を 2 つ渡すと 2 回描く (本家) */
    @Override
    public void renderOnly(boolean smoothing, String... names) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) return;
        if (smoothing) recorder.state().shade(LegacyRenderState.SMOOTH);
        boolean shared = this.untouched();
        for (String name : names) {
            Set<String> found = shared ? new LinkedHashSet<>() : Set.of();
            for (GroupObject group : this.groupObjects) {
                if (!name.equalsIgnoreCase(group.name)) continue;
                if (shared) found.add(group.name);
                else recorder.drawModelGroup(group, smoothing);
            }
            if (!found.isEmpty()) recorder.renderGroups(GLRecorder.sharedNames(found), this, GLRecorder.ANY);
        }
        if (smoothing) recorder.state().shade(LegacyRenderState.FLAT);
    }

    /** 見つけると SMOOTH のまま (本家) */
    @Override
    public void renderPart(boolean smoothing, String name) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) return;
        if (smoothing) recorder.state().shade(LegacyRenderState.SMOOTH);
        for (GroupObject group : this.groupObjects) {
            if (name.equalsIgnoreCase(group.name)) {
                boolean single = this.untouched() && this.groupObjects.stream().filter(other -> other.name.equals(group.name)).count() == 1;
                if (single) recorder.renderGroups(GLRecorder.sharedNames(Set.of(group.name)), this, GLRecorder.ANY);
                else recorder.drawModelGroup(group, smoothing);
                return;
            }
        }
        if (smoothing) recorder.state().shade(LegacyRenderState.FLAT);
    }

    /** 法線は計算し直す */
    public PolygonModel deepCopy() {
        PolygonModel copy = this.header();
        for (GroupObject group : this.groupObjects) {
            GroupObject target = copy.group(group);
            for (Face face : group.faces) target.faces.add(face.copy(this.accuracy));
        }
        copy.calcVertexNormals();
        return copy;
    }

    /** スクリプトに見せるモデル。面は使う時に source から読む */
    public PolygonModel outline(Supplier<PolygonModel> source) {
        FileType type = this.getType();
        if (type == FileType.NGTO || type == FileType.NGTZ || type == FileType.CLASS) return new ShapeModel(this);
        PolygonModel copy = this.header();
        for (int i = 0; i < this.groupObjects.size(); i++) {
            int index = i;
            copy.group(this.groupObjects.get(i)).faces = new LazyFaces(() -> {
                PolygonModel full = source.get();
                full.calcVertexNormals();
                return full.groupObjects.get(index).faces;
            });
        }
        copy.smooth = copy.outline = true;
        copy.outlined = copy.groupObjects.size();
        return copy;
    }

    private PolygonModel header() {
        PolygonModel copy = create(this.fileName, this.drawMode, this.accuracy);
        System.arraycopy(this.sizeBox, 0, copy.sizeBox, 0, this.sizeBox.length);
        this.materials.forEach((name, material) -> copy.materials.put(name, new Material(material.id, material.texture)));
        return copy;
    }

    private GroupObject group(GroupObject source) {
        GroupObject group = new GroupObject(source.name, source.drawMode);
        group.smoothingAngle = source.smoothingAngle;
        this.groupObjects.add(group);
        return group;
    }

    long estimateMemoryBytes() {
        long bytes = 256L + this.materials.size() * 160L;
        for (GroupObject group : this.groupObjects) {
            for (Face face : group.faces) bytes += 120L + face.vertices.length * (face.vertexNormals == null ? 40L : 80L);
        }
        return bytes;
    }
}
