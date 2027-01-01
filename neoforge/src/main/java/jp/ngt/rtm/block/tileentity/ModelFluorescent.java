package jp.ngt.rtm.block.tileentity;

import jp.ngt.mccompat.client.ModelBaseCompat;
import jp.ngt.mccompat.client.ModelRendererCompat;

/** 蛍光灯。4 番だけ覆いが付く */
public class ModelFluorescent extends ModelBaseCompat {
    private final ModelRendererCompat body = this.box(0, 0, -7.0F, -1.0F, -1.0F, 14, 2, 2);
    private final ModelRendererCompat cover = this.box(0, 4, -7.0F, -2.0F, -2.0F, 14, 4, 4);
    private final ModelRendererCompat coverLeft = this.box(0, 12, -8.0F, -2.0F, -2.0F, 1, 4, 4);
    private final ModelRendererCompat coverRight = this.box(0, 12, 7.0F, -2.0F, -2.0F, 1, 4, 4);
    private final ModelRendererCompat left = this.box(0, 16, -8.0F, -1.0F, -1.0F, 1, 2, 2);
    private final ModelRendererCompat right = this.box(0, 16, 7.0F, -1.0F, -1.0F, 1, 2, 2);

    /** pass 1 は光る管、他は端 */
    public void render(int meta, int pass, float scale) {
        if (pass == 1) {
            this.body.func_78785_a(scale);
            if (meta == 4) {
                this.cover.func_78785_a(scale);
            }
            return;
        }
        (meta == 4 ? this.coverLeft : this.left).func_78785_a(scale);
        (meta == 4 ? this.coverRight : this.right).func_78785_a(scale);
    }

    @Override
    public void render(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.render(4, 0, scale);
        this.render(4, 1, scale);
    }
}
