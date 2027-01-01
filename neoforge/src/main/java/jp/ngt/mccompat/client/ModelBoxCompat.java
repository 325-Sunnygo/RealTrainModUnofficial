package jp.ngt.mccompat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** ModelBox。6 枚の面 */
public class ModelBoxCompat {
    /** posX1, posY1, posZ1, posX2, posY2, posZ2 */
    public final float field_78252_a, field_78250_b, field_78251_c, field_78248_d, field_78249_e, field_78246_f;
    /** boxName */
    public String field_78247_g;
    private final List<Quad> quads = new ArrayList<>(6);

    public ModelBoxCompat(ModelRendererCompat part, int u, int v, float x, float y, float z, int width, int height, int depth, float inflate) {
        this(part, u, v, x, y, z, width, height, depth, inflate, part.field_78809_i);
    }

    public ModelBoxCompat(ModelRendererCompat part, int u, int v, float x, float y, float z, int width, int height, int depth, float inflate, boolean mirror) {
        this.field_78252_a = x;
        this.field_78250_b = y;
        this.field_78251_c = z;
        this.field_78248_d = x + width;
        this.field_78249_e = y + height;
        this.field_78246_f = z + depth;
        float x0 = x - inflate, y0 = y - inflate, z0 = z - inflate;
        float x1 = x + width + inflate, y1 = y + height + inflate, z1 = z + depth + inflate;
        if (mirror) {
            float swap = x0;
            x0 = x1;
            x1 = swap;
        }
        Vertex a = new Vertex(x0, y0, z0, 0, 0), b = new Vertex(x1, y0, z0, 0, 0), c = new Vertex(x1, y1, z0, 0, 0), d = new Vertex(x0, y1, z0, 0, 0);
        Vertex e = new Vertex(x0, y0, z1, 0, 0), f = new Vertex(x1, y0, z1, 0, 0), g = new Vertex(x1, y1, z1, 0, 0), h = new Vertex(x0, y1, z1, 0, 0);
        int u1 = u + depth, u2 = u1 + width, u3 = u2 + depth, v1 = v + depth, v2 = v1 + height;
        float w = part.field_78801_a, t = part.field_78799_b;
        this.quads.add(new Quad(new Vertex[]{f, b, c, g}, u2, v1, u3, v2, w, t));
        this.quads.add(new Quad(new Vertex[]{a, e, h, d}, u, v1, u1, v2, w, t));
        this.quads.add(new Quad(new Vertex[]{f, e, a, b}, u1, v, u2, v1, w, t));
        this.quads.add(new Quad(new Vertex[]{c, d, h, g}, u2, v1, u2 + width, v, w, t));
        this.quads.add(new Quad(new Vertex[]{b, a, d, c}, u1, v1, u2, v2, w, t));
        this.quads.add(new Quad(new Vertex[]{e, f, g, h}, u3, v1, u3 + width, v2, w, t));
        if (mirror) {
            this.quads.forEach(Quad::func_78235_a);
        }
    }

    /** 今の箱を写す */
    ModelBoxCompat(ModelPart.Cube cube, float inflate) {
        this.field_78252_a = cube.minX;
        this.field_78250_b = cube.minY;
        this.field_78251_c = cube.minZ;
        this.field_78248_d = cube.maxX;
        this.field_78249_e = cube.maxY;
        this.field_78246_f = cube.maxZ;
        List<Vertex> corners = new ArrayList<>(24);
        cube.compile(new PoseStack().last(), new Reader((x, y, z, u, v) -> corners.add(new Vertex(
            grow(x * 16.0F, cube.minX + cube.maxX, inflate), grow(y * 16.0F, cube.minY + cube.maxY, inflate), grow(z * 16.0F, cube.minZ + cube.maxZ, inflate), u, v))), 0, 0, -1);
        for (int i = 0; i + 3 < corners.size(); i += 4) {
            this.quads.add(new Quad(corners.subList(i, i + 4).toArray(new Vertex[0])));
        }
    }

    private static float grow(float at, float middle, float inflate) { return at * 2.0F > middle ? at + inflate : at - inflate; }

    /** setBoxName */
    public ModelBoxCompat func_78244_a(String name) {
        this.field_78247_g = name;
        return this;
    }

    /** render */
    public void func_78245_a(Object tessellator, float scale) { this.quads.forEach(quad -> quad.func_78236_a(tessellator, scale)); }
    public void func_178780_a(Object buffer, float scale) { this.func_78245_a(buffer, scale); }

    void put(NGTTessellator tessellator, float scale) {
        for (Quad quad : this.quads) {
            quad.put(tessellator, scale);
        }
    }

    /** PositionTextureVertex */
    public static final class Vertex {
        /** vector3D */
        public Vec3 field_78243_a;
        /** texturePositionX, texturePositionY */
        public float field_78241_b, field_78242_c;

        public Vertex(float x, float y, float z, float u, float v) {
            this(new Vec3(x, y, z), u, v);
        }

        public Vertex(Vertex from, float u, float v) {
            this(from.field_78243_a, u, v);
        }

        public Vertex(Vec3 at, float u, float v) {
            this.field_78243_a = at;
            this.field_78241_b = u;
            this.field_78242_c = v;
        }

        /** setTexturePosition */
        public Vertex func_78240_a(float u, float v) { return new Vertex(this, u, v); }
    }

    /** TexturedQuad */
    public static final class Quad {
        /** vertexPositions, nVertices */
        public Vertex[] field_78239_a;
        public int field_78237_b;
        private final Vector3f normal = new Vector3f();

        public Quad(Vertex[] corners) {
            this.field_78239_a = corners;
            this.field_78237_b = corners.length;
            this.turn();
        }

        public Quad(Vertex[] corners, int u0, int v0, int u1, int v1, float width, float height) {
            this(new Vertex[]{corners[0].func_78240_a(u1 / width, v0 / height), corners[1].func_78240_a(u0 / width, v0 / height),
                corners[2].func_78240_a(u0 / width, v1 / height), corners[3].func_78240_a(u1 / width, v1 / height)});
        }

        private void turn() {
            Vec3 middle = this.field_78239_a[1].field_78243_a;
            Vec3 n = this.field_78239_a[2].field_78243_a.subtract(middle).cross(this.field_78239_a[0].field_78243_a.subtract(middle)).normalize();
            this.normal.set((float) n.x, (float) n.y, (float) n.z);
        }

        /** flipFace */
        public void func_78235_a() {
            java.util.Collections.reverse(java.util.Arrays.asList(this.field_78239_a));
            this.turn();
        }

        /** draw */
        public void func_78236_a(Object tessellator, float scale) {
            NGTTessellator.instance.startDrawingQuads();
            this.put(NGTTessellator.instance, scale);
            NGTTessellator.instance.draw();
        }
        public void func_178765_a(Object buffer, float scale) { this.func_78236_a(buffer, scale); }

        private void put(NGTTessellator tessellator, float scale) {
            tessellator.setNormal(this.normal.x(), this.normal.y(), this.normal.z());
            for (Vertex at : this.field_78239_a) {
                tessellator.addVertexWithUV((float) at.field_78243_a.x * scale, (float) at.field_78243_a.y * scale, (float) at.field_78243_a.z * scale, at.field_78241_b, at.field_78242_c);
            }
        }
    }

    private interface Corner {
        void add(float x, float y, float z, float u, float v);
    }

    /** 角だけ受け取る */
    private record Reader(Corner corner) implements VertexConsumer {
        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) { this.corner.add(x, y, z, u, v); }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) { return this; }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) { return this; }

        @Override
        public VertexConsumer setUv(float u, float v) { return this; }

        @Override
        public VertexConsumer setUv1(int u, int v) { return this; }

        @Override
        public VertexConsumer setUv2(int u, int v) { return this; }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) { return this; }
    }
}
