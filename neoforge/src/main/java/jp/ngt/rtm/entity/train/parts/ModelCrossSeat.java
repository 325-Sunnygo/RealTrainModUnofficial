package jp.ngt.rtm.entity.train.parts;

import jp.ngt.mccompat.client.ModelBaseCompat;
import jp.ngt.mccompat.client.ModelRendererCompat;

/** 座席の形 (本家の ModelCrossSeat) */
public final class ModelCrossSeat extends ModelBaseCompat {
    private final ModelRendererCompat seat;
    private final ModelRendererCompat cushion;
    /** 背もたれ。向きで倒れる */
    public final ModelRendererCompat back;

    public ModelCrossSeat() {
        this.field_78090_t = 64;
        this.field_78089_u = 64;
        this.seat = this.box(0, 31, -7.0F, -5.0F, 0.0F, 14, 5, 10);
        this.seat.func_78793_a(0.0F, 0.0F, -1.0F);
        this.cushion = this.box(0, 16, -8.0F, -3.0F, 0.0F, 16, 3, 12);
        this.cushion.func_78793_a(0.0F, -5.0F, -2.0F);
        this.back = this.box(0, 0, -8.0F, -27.0F, -1.5F, 16, 13, 3);
        this.back.func_78793_a(0.0F, 6.0F, 4.0F);
        this.back.field_78795_f = -0.296706F;
    }

    @Override
    public void render(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.seat.func_78785_a(scale);
        this.cushion.func_78785_a(scale);
        this.back.func_78785_a(scale);
    }
}
