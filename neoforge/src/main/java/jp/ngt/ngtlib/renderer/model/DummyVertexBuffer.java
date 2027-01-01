package jp.ngt.ngtlib.renderer.model;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;

/** 描く代わりに面を集める。4 頂点で 1 面 */
public class DummyVertexBuffer implements VertexConsumer {
    private static final int STRIDE = 7, CORNERS = 4;
    private final List<FaceWithIndex> faces = new ArrayList<>();
    private FaceWithIndex face;
    private int corner = CORNERS;

    public DummyVertexBuffer(int bufferSize) {
    }

    private void next() {
        if (this.corner == CORNERS) {
            this.corner = 0;
            this.face = new FaceWithIndex(CORNERS, 0);
            this.faces.add(this.face);
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.next();
        this.face.vertices[this.corner] = Vertex.create(round(x), round(y), round(z), VecAccuracy.MEDIUM);
        this.face.textureCoordinates[this.corner++] = TextureCoordinate.create(0.0F, 0.0F, VecAccuracy.MEDIUM);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.face.textureCoordinates[this.corner - 1] = TextureCoordinate.create(round(u), round(v), VecAccuracy.MEDIUM);
        return this;
    }

    /** addVertexData: {x, y, z, 色, u, v, 明るさ} が 4 つ */
    public void func_178981_a(int[] vertexData) {
        int stride = Math.max(STRIDE, vertexData.length / CORNERS);
        for (int i = 0; i < CORNERS; ++i) {
            int k = i * stride;
            this.addVertex(Float.intBitsToFloat(vertexData[k]), Float.intBitsToFloat(vertexData[k + 1]), Float.intBitsToFloat(vertexData[k + 2]))
                .setUv(Float.intBitsToFloat(vertexData[k + 4]), Float.intBitsToFloat(vertexData[k + 5]));
        }
    }

    /** putPosition: 最後の面を動かす */
    public void func_178987_a(double x, double y, double z) {
        for (int i = 0; i < CORNERS; ++i) {
            Vertex vertex = this.face.vertices[i];
            this.face.vertices[i] = Vertex.create(vertex.getX() + (float) x, vertex.getY() + (float) y, vertex.getZ() + (float) z, VecAccuracy.MEDIUM);
        }
    }

    public List<FaceWithIndex> getFaces() {
        return this.faces;
    }

    private static float round(float value) {
        return Math.abs(value) < 0.0001F ? 0.0F : value;
    }

    // 色・明るさ・向きは持たない
    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }
}
