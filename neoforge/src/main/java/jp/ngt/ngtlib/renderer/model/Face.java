package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.renderer.IRenderer;
import jp.ngt.ngtlib.renderer.NGTRenderHelper;

import java.util.List;
import java.util.Map;

/** 面。三角形の並びか四角形 */
public class Face {
    private static final float[][] MIRROR = {{-1.0F, 1.0F, 1.0F}, {1.0F, -1.0F, 1.0F}, {1.0F, 1.0F, -1.0F}};

    public final byte materialId;
    public final Vertex[] vertices;
    public final TextureCoordinate[] textureCoordinates;
    public Vertex faceNormal;
    public Vertex[] vertexNormals;
    /** 頂点ごとの色 (ARGB) と明るさ。ブロックの形だけが持つ */
    public int[] colors, lights;

    public Face(int size, int material) {
        this.vertices = new Vertex[size];
        this.textureCoordinates = new TextureCoordinate[size];
        this.materialId = (byte) material;
    }

    public void addVertex(int index, Vertex vertex, TextureCoordinate coordinate) {
        this.vertices[index] = vertex;
        this.textureCoordinates[index] = coordinate;
    }

    /** 三角形ごとの法線の平均 */
    public void calculateFaceNormal(VecAccuracy accuracy) {
        double x = 0, y = 0, z = 0;
        for (int i = 0; i + 2 < this.vertices.length; i += 3) {
            Vertex a = this.vertices[i], b = this.vertices[i + 1], c = this.vertices[i + 2];
            double ax = b.x - a.x, ay = b.y - a.y, az = b.z - a.z, bx = c.x - a.x, by = c.y - a.y, bz = c.z - a.z;
            double nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            double scale = 1.0D / Math.sqrt(nx * nx + ny * ny + nz * nz);
            x += nx * scale;
            y += ny * scale;
            z += nz * scale;
        }
        this.faceNormal = Vertex.unit(x, y, z, accuracy);
    }

    /** 角度が近い面の法線を足す */
    public void calcVertexNormals(Map<Vertex, List<Face>> sharing, float angleCos, VecAccuracy accuracy) {
        this.vertexNormals = new Vertex[this.vertices.length];
        double ax = this.faceNormal.x, ay = this.faceNormal.y, az = this.faceNormal.z;
        double length = Math.sqrt(ax * ax + ay * ay + az * az);
        for (int i = 0; i < this.vertexNormals.length; i++) {
            // 扇の重なる頂点
            if (i > 2 && i % 3 < 2) {
                this.vertexNormals[i] = this.vertexNormals[i % 3 == 0 ? 0 : i - 2];
                continue;
            }
            double x = ax, y = ay, z = az;
            for (Face face : sharing.get(this.vertices[i])) {
                if (face == this) continue;
                double bx = face.faceNormal.x, by = face.faceNormal.y, bz = face.faceNormal.z;
                double cos = (ax * bx + ay * by + az * bz) / (length * Math.sqrt(bx * bx + by * by + bz * bz));
                if (cos >= angleCos) {
                    x += bx;
                    y += by;
                    z += bz;
                }
            }
            this.vertexNormals[i] = Vertex.unit(x, y, z, accuracy);
        }
    }

    public void addFaceForRender(IRenderer tessellator, boolean smoothing) {
        NGTRenderHelper.addFace(this, tessellator, smoothing);
    }

    /** type: 0 = x, 1 = y, 2 = z */
    public Face getMirror(int type, Map<Vertex, Vertex> mirrored, VecAccuracy accuracy) {
        int size = this.vertices.length;
        Face face = new Face(size, this.materialId);
        for (int i = 0; i < size; i++) {
            Vertex source = this.vertices[i];
            Vertex other = mirrored.get(source);
            if (other == null) {
                float x = source.x * MIRROR[type][0], y = source.y * MIRROR[type][1], z = source.z * MIRROR[type][2];
                // 鏡の上の頂点は共有
                boolean shared = (type == 0 ? x : type == 1 ? y : z) == 0.0F;
                other = shared ? source : Vertex.create(x, y, z, accuracy);
                mirrored.put(source, other);
            }
            face.addVertex(i > 0 ? size - i : 0, other, this.textureCoordinates[i]);
        }
        return face;
    }

    public Face copy() { return this.copy(VecAccuracy.MEDIUM); }

    Face copy(VecAccuracy accuracy) {
        Face face = new Face(this.vertices.length, this.materialId);
        for (int i = 0; i < this.vertices.length; i++) {
            TextureCoordinate coordinate = this.textureCoordinates[i];
            face.addVertex(i, this.vertices[i].copy(accuracy), coordinate == null ? null : coordinate.copy());
        }
        face.colors = this.colors;
        face.lights = this.lights;
        return face;
    }

    /** 同じ位置に重なる面は等しい */
    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof Face face && java.util.Arrays.equals(this.vertices, face.vertices);
    }

    @Override
    public int hashCode() { return java.util.Arrays.hashCode(this.vertices); }
}
