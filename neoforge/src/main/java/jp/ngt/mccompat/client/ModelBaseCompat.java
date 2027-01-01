package jp.ngt.mccompat.client;

import java.util.ArrayList;
import java.util.List;

/** ModelBase。箱の集まり */
public abstract class ModelBaseCompat {
    /** boxList */
    public final List<ModelRendererCompat> field_78092_r = new ArrayList<>();
    /** textureWidth */
    public int field_78090_t = 64;
    /** textureHeight */
    public int field_78089_u = 32;
    /** swingProgress, isRiding, isChild */
    public float field_78095_p;
    public boolean field_78093_q, field_78091_s = true;
    private final java.util.Map<String, TextureOffset> offsets = new java.util.HashMap<>();

    /** 名前の付いた箱の画像の位置 */
    public static final class TextureOffset {
        public final int field_78783_a, field_78782_b;

        public TextureOffset(int u, int v) {
            this.field_78783_a = u;
            this.field_78782_b = v;
        }
    }

    /** setTextureOffset, getTextureOffset */
    public void func_78085_a(String name, int u, int v) { this.offsets.put(name, new TextureOffset(u, v)); }

    public TextureOffset func_78084_a(String name) { return this.offsets.get(name); }

    /** setLivingAnimations */
    public void func_78086_a(Object entity, float swing, float amount, float partialTicks) {
    }

    /** getRandomModelBox */
    public ModelRendererCompat func_85181_a(java.util.Random random) { return this.field_78092_r.get(random.nextInt(this.field_78092_r.size())); }

    /** copyModelAngles */
    public static void func_178685_a(ModelRendererCompat from, ModelRendererCompat to) {
        to.field_78795_f = from.field_78795_f;
        to.field_78796_g = from.field_78796_g;
        to.field_78808_h = from.field_78808_h;
        to.func_78793_a(from.field_78800_c, from.field_78797_d, from.field_78798_e);
    }

    /** setModelAttributes */
    public void func_178686_a(ModelBaseCompat model) {
        this.field_78095_p = model.field_78095_p;
        this.field_78093_q = model.field_78093_q;
        this.field_78091_s = model.field_78091_s;
    }

    public void render(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
    }

    public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.render(entity, swing, amount, age, yaw, pitch, scale);
    }

    /** setRotationAngles。箱を動かすモデルが上書きする */
    public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
    }

    public void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.func_78087_a(swing, amount, age, yaw, pitch, scale, null);
    }

    /** 親の無い箱を作る */
    protected final ModelRendererCompat box(int u, int v, float x, float y, float z, int width, int height, int depth) {
        return new ModelRendererCompat(this, u, v).func_78789_a(x, y, z, width, height, depth);
    }
}
