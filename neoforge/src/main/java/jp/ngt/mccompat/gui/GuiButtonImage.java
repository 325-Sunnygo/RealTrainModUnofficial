package jp.ngt.mccompat.gui;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.resources.ResourceLocation;

/** GuiButtonImage。画像だけのボタン */
public class GuiButtonImage extends GuiButton {
    /** resourceLocation, xTexStart, yTexStart, yDiffText */
    public final ResourceLocation field_191750_o;
    public final int field_191747_p, field_191748_q, field_191749_r;

    public GuiButtonImage(int id, int x, int y, int width, int height, int u, int v, int hoverV, ResourceLocation texture) {
        super(id, x, y, width, height, "");
        this.field_191747_p = u;
        this.field_191748_q = v;
        this.field_191749_r = hoverV;
        this.field_191750_o = texture;
    }

    /** setPosition */
    public void func_191746_c(int x, int y) {
        this.field_146128_h = x;
        this.field_146129_i = y;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        this.field_146123_n = this.contains(mouseX, mouseY);
        NGTUtilClient.bindTexture(this.field_191750_o);
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        this.func_73729_b(this.field_146128_h, this.field_146129_i, this.field_191747_p,
            this.field_191748_q + (this.field_146123_n ? this.field_191749_r : 0), this.field_146120_f, this.field_146121_g);
        GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
    }
}
