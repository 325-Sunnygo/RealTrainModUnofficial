package jp.ngt.rtm.entity.train.parts;

import jp.ngt.mccompat.client.ModelBaseCompat;

/** 荷台の板 (本家 RenderTie.ModelTie) */
public class ModelTie extends ModelBaseCompat {
    public ModelTie() {
        this.field_78090_t = 256;
        this.field_78089_u = 64;
        this.box(0, 0, -20.0F, -2.0F, -20.0F, 40, 2, 40);
    }

    @Override
    public void render(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.field_78092_r.forEach(box -> box.func_78785_a(scale));
    }
}
