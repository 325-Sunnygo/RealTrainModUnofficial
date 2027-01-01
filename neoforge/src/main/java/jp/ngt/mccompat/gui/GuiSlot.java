package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.client.TessellatorCompat;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.util.Mth;

/** GuiSlot。上下に動く一覧 */
public abstract class GuiSlot implements GuiDraw {
    /** mc, width, height, top, bottom, right, left, slotHeight, mouseX, mouseY */
    public final Object field_148161_k;
    public int field_148155_a, field_148158_l, field_148153_b, field_148154_c, field_148151_d, field_148152_e, field_148150_g, field_148162_h;
    public final int field_148149_f;
    /** centerListVertically, showSelectionBox, hasListHeader, visible, enabled */
    public boolean field_148163_i = true, field_148166_t = true, field_148165_u, field_178041_q = true, field_148164_v = true;
    /** headerPadding, initialClickY, selectedElement, scrollUp・DownButtonID */
    public int field_148160_j, field_148157_o = -2, field_148168_r = -1, field_148159_m, field_148156_n;
    /** scrollMultiplier, amountScrolled */
    public float field_148170_p, field_148169_q;
    public long field_148167_s;

    public GuiSlot(Object minecraft, int width, int height, int top, int bottom, int slotHeight) {
        this.field_148161_k = minecraft;
        this.field_148149_f = slotHeight;
        this.func_148122_a(width, height, top, bottom);
    }

    /** setDimensions */
    public void func_148122_a(int width, int height, int top, int bottom) {
        this.field_148155_a = this.field_148151_d = width;
        this.field_148158_l = height;
        this.field_148153_b = top;
        this.field_148154_c = bottom;
        this.field_148152_e = 0;
    }

    @Override
    public float depth() { return 0.0F; }

    /** getSize, elementClicked, isSelected, drawBackground */
    public abstract int func_148127_b();

    public abstract void func_148144_a(int index, boolean doubleClick, int mouseX, int mouseY);

    public abstract boolean func_148131_a(int index);

    public abstract void func_148123_a();

    /** drawSlot: 1.12.2, 1.7.10 */
    public void func_192637_a(int index, int x, int y, int height, int mouseX, int mouseY, float partialTicks) {
        this.func_148126_a(index, x, y, height, TessellatorCompat.field_78398_a, mouseX, mouseY);
    }

    public void func_148126_a(int index, int x, int y, int height, Object tessellator, int mouseX, int mouseY) { }

    /** drawListHeader, clickedHeader, renderDecorations, updateItemPos */
    public void func_148129_a(int x, int y, Object tessellator) { }

    public void func_148132_a(int x, int y) { }

    public void func_148142_b(int mouseX, int mouseY) { }

    public void func_192639_a(int index, int x, int y, float partialTicks) { }

    /** setShowSelectionBox, setHasListHeader */
    public void func_148130_a(boolean show) { this.field_148166_t = show; }

    public void func_193651_b(boolean show) { this.field_148166_t = show; }

    public void func_148133_a(boolean header, int padding) {
        this.field_148165_u = header;
        this.field_148160_j = header ? padding : 0;
    }

    /** getContentHeight, getListWidth, getScrollBarX, getSlotHeight */
    public int func_148138_e() { return this.func_148127_b() * this.field_148149_f + this.field_148160_j; }

    public int func_148139_c() { return 220; }

    public int func_148137_d() { return this.field_148155_a / 2 + 124; }

    public int func_148146_j() { return this.field_148149_f; }

    /** getMaxScroll, getAmountScrolled, scrollBy */
    public int func_148135_f() { return Math.max(0, this.func_148138_e() - (this.field_148154_c - this.field_148153_b - 4)); }

    public int func_148148_g() { return (int) this.field_148169_q; }

    public void func_148145_f(int amount) {
        this.field_148169_q += amount;
        this.func_148121_k();
        this.field_148157_o = -2;
    }

    /** bindAmountScrolled */
    public void func_148121_k() { this.field_148169_q = Mth.clamp(this.field_148169_q, 0.0F, this.func_148135_f()); }

    /** registerScrollButtons, setSlotXBoundsFromLeft, setEnabled, getEnabled */
    public void func_148134_d(int up, int down) {
        this.field_148159_m = up;
        this.field_148156_n = down;
    }

    public void func_148140_g(int left) {
        this.field_148152_e = left;
        this.field_148151_d = left + this.field_148155_a;
    }

    public void func_148143_b(boolean value) { this.field_148164_v = value; }

    public boolean func_148125_i() { return this.field_148164_v; }

    /** isMouseYWithinSlotBounds */
    public boolean func_148141_e(int y) {
        return y >= this.field_148153_b && y <= this.field_148154_c && this.field_148150_g >= this.field_148152_e && this.field_148150_g <= this.field_148151_d;
    }

    /** getSlotIndexFromScreenCoords */
    public int func_148124_c(int x, int y) {
        int center = this.field_148152_e + this.field_148155_a / 2, half = this.func_148139_c() / 2;
        int at = y - this.field_148153_b - this.field_148160_j + this.func_148148_g() - 4, index = at / this.field_148149_f;
        return x < this.func_148137_d() && x >= center - half && x <= center + half && at >= 0 && index < this.func_148127_b() ? index : -1;
    }

    /** actionPerformed: 上下のボタン */
    public void func_148147_a(GuiButton button) {
        if (button.field_146124_l && (button.field_146127_k == this.field_148159_m || button.field_146127_k == this.field_148156_n)) {
            this.func_148145_f((button.field_146127_k == this.field_148159_m ? -2 : 2) * this.field_148149_f / 3);
        }
    }

    /** handleMouseInput */
    public void func_178039_p() {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.func_148141_e(this.field_148162_h)) {
            this.field_148169_q += wheel > 0 ? -this.field_148149_f / 2.0F : this.field_148149_f / 2.0F;
        }
    }

    private void mouse() {
        if (!this.field_148164_v || !Mouse.isButtonDown(0)) {
            this.field_148157_o = -1;
            return;
        }
        if (this.field_148157_o == -1) {
            this.press();
        } else if (this.field_148157_o >= 0) {
            this.field_148169_q -= (this.field_148162_h - this.field_148157_o) * this.field_148170_p;
            this.field_148157_o = this.field_148162_h;
        }
    }

    private void press() {
        this.field_148157_o = -2;
        if (!this.func_148141_e(this.field_148162_h)) {
            return;
        }
        int x = this.field_148152_e + this.field_148155_a / 2 - this.func_148139_c() / 2, bar = this.func_148137_d();
        int index = this.func_148124_c(this.field_148150_g, this.field_148162_h);
        if (index >= 0) {
            long now = System.currentTimeMillis();
            this.func_148144_a(index, index == this.field_148168_r && now - this.field_148167_s < 250L, this.field_148150_g, this.field_148162_h);
            this.field_148168_r = index;
            this.field_148167_s = now;
        } else if (this.field_148150_g >= x && this.field_148150_g <= x + this.func_148139_c()) {
            this.func_148132_a(this.field_148150_g - x, this.field_148162_h - this.field_148153_b + this.func_148148_g() - 4);
        }
        this.field_148157_o = this.field_148162_h;
        this.field_148170_p = 1.0F;
        if (this.field_148150_g >= bar && this.field_148150_g <= bar + 6) {
            int view = this.field_148154_c - this.field_148153_b;
            this.field_148170_p = -Math.max(this.func_148135_f(), 1) / (float) (view - Mth.clamp(view * view / Math.max(this.func_148138_e(), 1), 32, view - 8));
        }
    }

    /** drawScreen */
    public void func_148128_a(int mouseX, int mouseY, float partialTicks) {
        if (!this.field_178041_q) {
            return;
        }
        this.field_148150_g = mouseX;
        this.field_148162_h = mouseY;
        this.func_148123_a();
        this.mouse();
        this.func_148121_k();
        GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
        this.dirt(this.field_148152_e, this.field_148153_b, this.field_148151_d, this.field_148154_c, 0x202020, this.func_148148_g());
        int x = this.field_148152_e + this.field_148155_a / 2 - this.func_148139_c() / 2 + 2, y = this.field_148153_b + 4 - this.func_148148_g();
        if (this.field_148165_u) {
            this.func_148129_a(x, y, TessellatorCompat.field_78398_a);
        }
        for (int i = 0; i < this.func_148127_b(); i++) {
            int slot = y + i * this.field_148149_f + this.field_148160_j, height = this.field_148149_f - 4;
            if (slot > this.field_148154_c || slot + height < this.field_148153_b) {
                this.func_192639_a(i, x, slot, partialTicks);
                continue;
            }
            if (this.field_148166_t && this.func_148131_a(i)) {
                int left = this.field_148152_e + this.field_148155_a / 2 - this.func_148139_c() / 2, right = left + this.func_148139_c();
                Gui.func_73734_a(left, slot - 2, right, slot + height + 2, 0xFF808080);
                Gui.func_73734_a(left + 1, slot - 1, right - 1, slot + height + 1, 0xFF000000);
            }
            this.func_192637_a(i, x, slot, height, mouseX, mouseY, partialTicks);
        }
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        this.func_148136_c(0, this.field_148153_b, 255, 255);
        this.func_148136_c(this.field_148154_c, this.field_148158_l, 255, 255);
        this.func_73733_a(this.field_148152_e, this.field_148153_b, this.field_148151_d, this.field_148153_b + 4, 0xFF000000, 0);
        this.func_73733_a(this.field_148152_e, this.field_148154_c - 4, this.field_148151_d, this.field_148154_c, 0, 0xFF000000);
        int over = this.func_148135_f();
        if (over > 0) {
            int view = this.field_148154_c - this.field_148153_b, bar = this.func_148137_d();
            int size = Mth.clamp(view * view / this.func_148138_e(), 32, view - 8), at = Math.max(this.func_148148_g() * (view - size) / over + this.field_148153_b, this.field_148153_b);
            Gui.func_73734_a(bar, this.field_148153_b, bar + 6, this.field_148154_c, 0xFF000000);
            Gui.func_73734_a(bar, at, bar + 6, at + size, 0xFF808080);
            Gui.func_73734_a(bar, at, bar + 5, at + size - 1, 0xFFC0C0C0);
        }
        this.func_148142_b(mouseX, mouseY);
        GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
    }

    /** overlayBackground: 一覧の外を隠す */
    public void func_148136_c(int top, int bottom, int endAlpha, int startAlpha) {
        this.dirt(this.field_148152_e, top, this.field_148152_e + this.field_148155_a, bottom, 0x404040, 0);
    }

    private void dirt(int left, int top, int right, int bottom, int color, int scroll) {
        NGTUtilClient.bindTexture(Gui.field_110325_k);
        NGTTessellator t = NGTTessellator.instance;
        t.startDrawingQuads();
        t.setColorOpaque_I(color);
        t.addVertexWithUV(left, bottom, 0.0F, left / 32.0F, (bottom + scroll) / 32.0F);
        t.addVertexWithUV(right, bottom, 0.0F, right / 32.0F, (bottom + scroll) / 32.0F);
        t.addVertexWithUV(right, top, 0.0F, right / 32.0F, (top + scroll) / 32.0F);
        t.addVertexWithUV(left, top, 0.0F, left / 32.0F, (top + scroll) / 32.0F);
        t.draw();
    }
}
