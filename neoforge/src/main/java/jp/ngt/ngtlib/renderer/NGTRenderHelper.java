package jp.ngt.ngtlib.renderer;

import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.TextureCoordinate;
import jp.ngt.ngtlib.renderer.model.Vertex;

import java.nio.FloatBuffer;

/** 本家 NGTRenderHelper */
@SuppressWarnings("unused")
public final class NGTRenderHelper {
    private NGTRenderHelper() {
    }

    public static LegacyItemRenderer getItemRenderer() {
        return LegacyItemRenderer.INSTANCE;
    }

    public static void renderCustomModel(Object model, byte material, boolean smoothing, String... names) {
        renderCustomModelEveryParts(model,material,false,smoothing,names);
    }
    public static void renderCustomModelAll(Object model, byte material, boolean smoothing) {
        renderCustomModelEveryParts(model,material,false,smoothing);
    }
    public static void renderCustomModelExcept(Object model, byte material, boolean smoothing, String... names) {
        renderCustomModelEveryParts(model,material,true,smoothing,names);
    }
    public static void renderCustomModelEveryParts(Object model, byte material, boolean except, boolean smoothing, String... names) {
        renderCustomModelEveryParts(model,material,except,smoothing,GL11Facade.GL_TRIANGLES,names);
    }
    public static void renderCustomModelEveryParts(Object model, byte material, boolean except, boolean smoothing, int mode, String... names) {
        if (!(model instanceof jp.ngt.ngtlib.renderer.model.IModelNGT polygon)) {
            throw new IllegalArgumentException("Expected a polygon model");
        }
        IRenderer renderer=PolygonRenderer.INSTANCE;
        renderer.startDrawing(mode);
        for(GroupObject group:polygon.getGroupObjects()) {
            boolean selected=names==null || names.length==0 || (java.util.Arrays.asList(names).contains(group.name) != except);
            if(!selected) continue;
            for(Face face:group.faces) if(face.materialId==material) addFace(face,renderer,smoothing);
        }
        renderer.draw();
    }

    public static void addFace(Face face, IRenderer tessellator, boolean smoothing) {
        addFaceWithMatrix(face, tessellator, null, -1, smoothing);
    }

    public static void addFaceWithMatrix(Face face, IRenderer tessellator, FloatBuffer matrix, int index, boolean smoothing) {
        if (!smoothing) tessellator.setNormal(face.faceNormal.x, face.faceNormal.y, face.faceNormal.z);
        for (int i = 0; i < face.vertices.length; i++) {
            if (smoothing) tessellator.setNormal(face.vertexNormals[i].x, face.vertexNormals[i].y, face.vertexNormals[i].z);
            Vertex vertex = face.vertices[i];
            TextureCoordinate coordinate = face.textureCoordinates[i];
            float u = coordinate == null ? 0.0F : coordinate.getU(), v = coordinate == null ? 0.0F : coordinate.getV();
            if (matrix == null) tessellator.addVertexWithUV(vertex.x, vertex.y, vertex.z, u, v);
            else addVertexWithMatrix(vertex.x, vertex.y, vertex.z, u, v, tessellator, matrix, index);
        }
    }

    public static void addQuadGuiFaceWithUV(float minX, float minY, float maxX, float maxY, float z,
                                            float uMin, float vMin, float uMax, float vMax) {
        NGTTessellator t = NGTTessellator.instance;
        t.addVertexWithUV(minX, maxY, z, uMin, vMax);
        t.addVertexWithUV(maxX, maxY, z, uMax, vMax);
        t.addVertexWithUV(maxX, minY, z, uMax, vMin);
        t.addVertexWithUV(minX, minY, z, uMin, vMin);
    }

    public static void addQuadGuiFace(float minX, float minY, float maxX, float maxY, float z) {
        NGTTessellator t = NGTTessellator.instance;
        t.addVertex(minX, maxY, z);
        t.addVertex(maxX, maxY, z);
        t.addVertex(maxX, minY, z);
        t.addVertex(minX, minY, z);
    }

    public static void addQuadGuiFaceWithSize(float minX, float minY, float width, float height, float z) {
        addQuadGuiFace(minX, minY, minX + width, minY + height, z);
    }

    public static void addQuadGuiFrame(float minX, float minY, float maxX, float maxY, float z) {
        NGTTessellator t = NGTTessellator.instance;
        t.addVertex(minX, maxY, z);
        t.addVertex(maxX, maxY, z);
        t.addVertex(maxX, maxY, z);
        t.addVertex(maxX, minY, z);
        t.addVertex(maxX, minY, z);
        t.addVertex(minX, minY, z);
        t.addVertex(minX, minY, z);
        t.addVertex(minX, maxY, z);
    }

    public static void addQuadGuiFrameWithSize(float minX, float minY, float width, float height, float z) {
        addQuadGuiFrame(minX, minY, minX + width, minY + height, z);
    }

    public static void setColor(int color) {
        GLRecorder rec = GLRecorder.active();
        if (rec != null) {
            rec.color((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
        }
    }

    public static FloatBuffer translate(FloatBuffer buffer, float moveX, float moveY, float moveZ) {
        return multiplyMatrix(buffer, new float[][]{
                {1.0F, 0.0F, 0.0F, 0.0F},
                {0.0F, 1.0F, 0.0F, 0.0F},
                {0.0F, 0.0F, 1.0F, 0.0F},
                {moveX, moveY, moveZ, 1.0F}});
    }

    public static FloatBuffer rotate(FloatBuffer buffer, float angle, char coordinate) {
        float sin = NGTMath.getSin(angle);
        float cos = NGTMath.getCos(angle);
        switch (coordinate) {
            case 'X', 'x' -> {
                return multiplyMatrix(buffer, new float[][]{
                        {1.0F, 0.0F, 0.0F, 0.0F},
                        {0.0F, cos, sin, 0.0F},
                        {0.0F, -sin, cos, 0.0F},
                        {0.0F, 0.0F, 0.0F, 1.0F}});
            }
            case 'Y', 'y' -> {
                return multiplyMatrix(buffer, new float[][]{
                        {cos, 0.0F, -sin, 0.0F},
                        {0.0F, 1.0F, 0.0F, 0.0F},
                        {sin, 0.0F, cos, 0.0F},
                        {0.0F, 0.0F, 0.0F, 1.0F}});
            }
            case 'Z', 'z' -> {
                return multiplyMatrix(buffer, new float[][]{
                        {cos, sin, 0.0F, 0.0F},
                        {-sin, cos, 0.0F, 0.0F},
                        {0.0F, 0.0F, 1.0F, 0.0F},
                        {0.0F, 0.0F, 0.0F, 1.0F}});
            }
            default -> {
                return buffer;
            }
        }
    }

    private static FloatBuffer multiplyMatrix(FloatBuffer fb, float[][] fa) {
        FloatBuffer buffer = FloatBuffer.allocate(16);
        for (int i = 0; i < 4; ++i) {
            for (int j = 0; j < 4; ++j) {
                float f = fb.get(j) * fa[i][0] + fb.get(4 + j) * fa[i][1]
                        + fb.get(8 + j) * fa[i][2] + fb.get(12 + j) * fa[i][3];
                buffer.put(i * 4 + j, f);
            }
        }
        return buffer;
    }

    public static void addVertexWithMatrix(float x, float y, float z, float u, float v, IRenderer tessellator, FloatBuffer matrix, int index) {
        int i = index << 4;
        tessellator.addVertexWithUV(
            x * matrix.get(i) + y * matrix.get(i + 4) + z * matrix.get(i + 8) + matrix.get(i + 12),
            x * matrix.get(i + 1) + y * matrix.get(i + 5) + z * matrix.get(i + 9) + matrix.get(i + 13),
            x * matrix.get(i + 2) + y * matrix.get(i + 6) + z * matrix.get(i + 10) + matrix.get(i + 14), u, v);
    }
}
