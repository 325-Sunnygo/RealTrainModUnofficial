package jp.ngt.mccompat.gui;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.resources.ResourceLocation;

/** GuiButtonToggle。入と切で画像が違うボタン */
public class GuiButtonToggle extends GuiButton {
    /** resourceLocation, stateTriggered, xTexStart, yTexStart, xDiffTex, yDiffTex */
    public ResourceLocation field_191760_o;
    public boolean field_191755_p;
    public int field_191756_q, field_191757_r, field_191758_s, field_191759_t;

    public GuiButtonToggle(int id, int x, int y, int width, int height, boolean state) {
        super(id, x, y, width, height, "");
        this.field_191755_p = state;
    }

    /** initTextureValues */
    public void func_191751_a(int u, int v, int du, int dv, ResourceLocation texture) {
        this.field_191756_q = u;
        this.field_191757_r = v;
        this.field_191758_s = du;
        this.field_191759_t = dv;
        this.field_191760_o = texture;
    }

    /** setStateTriggered, isStateTriggered, setPosition */
    public void func_191753_b(boolean state) { this.field_191755_p = state; }

    public boolean func_191754_c() { return this.field_191755_p; }

    public void func_191752_c(int x, int y) {
        this.field_146128_h = x;
        this.field_146129_i = y;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        this.field_146123_n = this.contains(mouseX, mouseY);
        NGTUtilClient.bindTexture(this.field_191760_o);
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        this.func_73729_b(this.field_146128_h, this.field_146129_i, this.field_191756_q + (this.field_191755_p ? this.field_191758_s : 0),
            this.field_191757_r + (this.field_146123_n ? this.field_191759_t : 0), this.field_146120_f, this.field_146121_g);
        GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
    }
}
