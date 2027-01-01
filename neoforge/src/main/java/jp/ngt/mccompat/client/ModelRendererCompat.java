package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;

import java.util.ArrayList;
import java.util.List;

/** ModelRenderer。回せる箱 */
public class ModelRendererCompat {
    /** textureWidth・Height */
    public float field_78801_a, field_78799_b;
    /** rotationPointX・Y・Z */
    public float field_78800_c, field_78797_d, field_78798_e;
    /** rotateAngleX・Y・Z */
    public float field_78795_f, field_78796_g, field_78808_h;
    /** offsetX・Y・Z */
    public float field_82906_o, field_82908_p, field_82907_q;
    /** mirror。足した後の箱には効かない */
    public boolean field_78809_i;
    /** showModel */
    public boolean field_78806_j = true;
    /** isHidden */
    public boolean field_78807_k;
    /** childModels */
    public List<ModelRendererCompat> field_78805_m;

    private int u, v;
    private final ModelBaseCompat model;
    /** cubeList, boxName */
    public List<ModelBoxCompat> field_78804_l = new ArrayList<>();
    public final String field_78802_n;

    public ModelRendererCompat(ModelBaseCompat model) {
        this(model, 0, 0);
    }

    public ModelRendererCompat(ModelBaseCompat model, String name) {
        this(model, 0, 0, name);
    }

    public ModelRendererCompat(ModelBaseCompat model, int u, int v) {
        this(model, u, v, null);
    }

    private ModelRendererCompat(ModelBaseCompat model, int u, int v, String name) {
        this.model = model;
        this.field_78802_n = name;
        this.field_78801_a = model.field_78090_t;
        this.field_78799_b = model.field_78089_u;
        model.field_78092_r.add(this);
        this.func_78784_a(u, v);
    }

    /** setTextureOffset */
    public ModelRendererCompat func_78784_a(int u, int v) {
        this.u = u;
        this.v = v;
        return this;
    }

    /** setTextureSize */
    public ModelRendererCompat func_78787_b(int width, int height) {
        this.field_78801_a = width;
        this.field_78799_b = height;
        return this;
    }

    /** setRotationPoint */
    public void func_78793_a(float x, float y, float z) {
        this.field_78800_c = x;
        this.field_78797_d = y;
        this.field_78798_e = z;
    }

    /** addChild */
    public void func_78792_a(ModelRendererCompat child) {
        if (this.field_78805_m == null) {
            this.field_78805_m = new ArrayList<>();
        }
        this.field_78805_m.add(child);
    }

    /** addBox */
    public ModelRendererCompat func_78789_a(float x, float y, float z, int width, int height, int depth) {
        this.func_78790_a(x, y, z, width, height, depth, 0.0F);
        return this;
    }

    /** addBox: 名前で画像の位置を決める */
    public ModelRendererCompat func_78786_a(String name, float x, float y, float z, int width, int height, int depth) {
        ModelBaseCompat.TextureOffset offset = this.model.func_78084_a(this.field_78802_n + "." + name);
        return this.func_78784_a(offset.field_78783_a, offset.field_78782_b).func_78789_a(x, y, z, width, height, depth);
    }

    /** addBox: 左右を逆にする */
    public ModelRendererCompat func_178769_a(float x, float y, float z, int width, int height, int depth, boolean mirror) {
        boolean old = this.field_78809_i;
        this.field_78809_i = mirror;
        this.func_78789_a(x, y, z, width, height, depth);
        this.field_78809_i = old;
        return this;
    }

    /** addBox。inflate だけ膨らむ */
    public void func_78790_a(float x, float y, float z, int width, int height, int depth, float inflate) {
        this.field_78804_l.add(new ModelBoxCompat(this, this.u, this.v, x, y, z, width, height, depth, inflate));
    }

    /** render */
    public void func_78785_a(float scale) {
        if (this.field_78807_k || !this.field_78806_j) {
            return;
        }
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(this.field_82906_o, this.field_82908_p, this.field_82907_q);
        this.func_78794_c(scale);
        this.draw(scale);
        if (this.field_78805_m != null) {
            this.field_78805_m.forEach(child -> child.func_78785_a(scale));
        }
        GL11Facade.glPopMatrix();
    }

    /** renderWithRotation */
    public void func_78791_b(float scale) {
        if (this.field_78807_k || !this.field_78806_j) {
            return;
        }
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(this.field_78800_c * scale, this.field_78797_d * scale, this.field_78798_e * scale);
        rotate(this.field_78796_g, 0.0F, 1.0F, 0.0F);
        rotate(this.field_78795_f, 1.0F, 0.0F, 0.0F);
        rotate(this.field_78808_h, 0.0F, 0.0F, 1.0F);
        this.draw(scale);
        GL11Facade.glPopMatrix();
    }

    /** postRender。この箱の位置へ動かす */
    public void func_78794_c(float scale) {
        GL11Facade.glTranslatef(this.field_78800_c * scale, this.field_78797_d * scale, this.field_78798_e * scale);
        rotate(this.field_78808_h, 0.0F, 0.0F, 1.0F);
        rotate(this.field_78796_g, 0.0F, 1.0F, 0.0F);
        rotate(this.field_78795_f, 1.0F, 0.0F, 0.0F);
    }

    private static void rotate(float angle, float x, float y, float z) {
        if (angle != 0.0F) {
            GL11Facade.glRotatef(Math.toDegrees(angle), x, y, z);
        }
    }

    private void draw(float scale) {
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        for (ModelBoxCompat box : this.field_78804_l) {
            box.put(tessellator, scale);
        }
        tessellator.draw();
    }
}
