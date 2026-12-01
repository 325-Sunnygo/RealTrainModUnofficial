package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.renderer.GLRecorder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** jp.ngt.ngtlib.renderer.model.PolygonModel */
public class PolygonModel implements IModelNGT {
    public jp.ngt.ngtlib.io.FileType getType() { return jp.ngt.ngtlib.io.FileType.getType(this.fileName); }
    public final List<GroupObject> groupObjects = new ArrayList<>();
    /** vertex */
    public final List<Vertex> vertices = new ArrayList<>();
    /** coordinates script LOW/MEDIUM keep */
    public VecAccuracy accuracy = VecAccuracy.MEDIUM;
    /** outer {minX,minY,minZ,maxX,maxY,maxZ} */
    public float[] sizeBox = new float[6];
    /** renderingmode (GL_TRIANGLES=4 / GL_QUADS=7) */
    public int drawMode = 4;
    /** load file */
    public String fileName = "";
    /** group */
    public GroupObject currentGroupObject;
    /** material → Material */
    public final java.util.Map<String, Material> materials = new java.util.LinkedHashMap<>();

    public GroupObject getGroupObject(String name) {
        for (GroupObject group : this.groupObjects) {
            if (group.name.equalsIgnoreCase(name)) {
                return group;
            }
        }
        return null;
    }

    public List<GroupObject> getGroupObjects(String... names) {
        if (names == null || names.length == 0) {
            return this.groupObjects;
        }
        List<GroupObject> out = new ArrayList<>();
        for (String name : names) {
            GroupObject g = this.getGroupObject(name);
            if (g != null) {
                out.add(g);
            }
        }
        return out;
    }

    /** getGroupObjects: group */
    public List<GroupObject> getGroupObjects() {
        return this.groupObjects;
    }

    public java.util.Map<String, Material> getMaterials() {
        return this.materials;
    }

    public int getDrawMode() {
        return this.drawMode;
    }

    public String getFileName() {
        return this.fileName;
    }

    /** getSize: outer return */
    public float[] getSize() {
        return this.sizeBox;
    }

    /** calcSizeBox: vertex 1 outer */
    public void calcSizeBox(Vertex vtx) {
        if (vtx == null) {
            return;
        }
        if (vtx.getX() < this.sizeBox[0]) {
            this.sizeBox[0] = vtx.getX();
        } else if (vtx.getX() > this.sizeBox[3]) {
            this.sizeBox[3] = vtx.getX();
        }
        if (vtx.getY() < this.sizeBox[1]) {
            this.sizeBox[1] = vtx.getY();
        } else if (vtx.getY() > this.sizeBox[4]) {
            this.sizeBox[4] = vtx.getY();
        }
        if (vtx.getZ() < this.sizeBox[2]) {
            this.sizeBox[2] = vtx.getZ();
        } else if (vtx.getZ() > this.sizeBox[5]) {
            this.sizeBox[5] = vtx.getZ();
        }
    }

    /** getFloat: "-NAN" MQO 0 */
    public float getFloat(String s) {
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException | NullPointerException e) {
            return 0.0F;
        }
    }

    /** split(target, char): 1 */
    public String[] split(String target, char regex) {
        return this.split(target, String.valueOf(regex));
    }

    /** split(target, String): exclude */
    public String[] split(String target, String regex) {
        if (target == null || target.isEmpty()) {
            return new String[0];
        }
        List<String> out = new ArrayList<>();
        int from = 0;
        int hit;
        while ((hit = target.indexOf(regex, from)) >= 0) {
            out.add(target.substring(from, hit));
            from = hit + regex.length();
        }
        out.add(target.substring(from));
        return out.toArray(new String[0]);
    }

    /** tessellateAll: group vertex tessellator (draw */
    public void tessellateAll(Object tessellator, boolean smoothing) {
        for (GroupObject group : this.groupObjects) {
            group.render(tessellator, smoothing);
        }
    }

    /** renderOnly: group rendering */
    public void renderOnly(boolean smoothing, String... groupNames) {
        if (groupNames == null) {
            return;
        }
        for (String name : groupNames) {
            this.renderPart(smoothing, name);
        }
    }

    /** deepCopy: group/ /vertex to model return */
    public PolygonModel deepCopy() {
        PolygonModel copy = new PolygonModel();
        copy.accuracy = this.accuracy;
        copy.drawMode = this.drawMode;
        copy.fileName = this.fileName;
        System.arraycopy(this.sizeBox, 0, copy.sizeBox, 0, this.sizeBox.length);
        copy.materials.putAll(this.materials);
        for (GroupObject group : this.groupObjects) {
            copy.groupObjects.add(group.copy(group.name));
        }
        return copy;
    }

    public void renderPart(boolean smoothing, String objName) {
        GLRecorder rec = GLRecorder.active();
        if (rec != null && objName != null) {
            rec.drawModelGroup(this, objName.toLowerCase(Locale.ROOT), smoothing);
        }
    }

    public void renderPart(String objName) {
        this.renderPart(false, objName);
    }

    /** grouprendering */
    public void renderAll() {
        this.renderAll(false);
    }

    /** renderAll(smoothing) */
    public void renderAll(boolean smoothing) {
        GLRecorder rec = GLRecorder.active();
        if (rec != null) {
            for (GroupObject group : this.groupObjects) {
                rec.drawModelGroup(this, group.name.toLowerCase(Locale.ROOT), smoothing);
            }
        }
    }
}
