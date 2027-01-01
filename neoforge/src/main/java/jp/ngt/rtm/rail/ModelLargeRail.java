package jp.ngt.rtm.rail;

import jp.ngt.mccompat.client.ModelBaseCompat;

/** 枕木 1 本分のレール */
public class ModelLargeRail extends ModelBaseCompat {
    public ModelLargeRail() {
        this.field_78090_t = 128;
        this.field_78089_u = 16;
        this.box(0, 0, -17.0F, -2.0F, -2.0F, 34, 2, 4);
        this.box(76, 0, -10.0F, -4.0F, -5.0F, 1, 2, 10);
        this.box(76, 0, 9.0F, -4.0F, -5.0F, 1, 2, 10);
    }

    @Override
    public void render(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.field_78092_r.forEach(box -> box.func_78785_a(scale));
    }
}
