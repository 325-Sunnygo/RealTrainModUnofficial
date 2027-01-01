package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** 旧 GuiButton */
public class GuiButton extends Gui {
    /** buttonTextures */
    public static final ResourceLocation field_146122_a = new ResourceLocation("textures/gui/widgets.png");

    /** width, height */
    public int field_146120_f, field_146121_g;
    /** xPosition, yPosition */
    public int field_146128_h, field_146129_i;
    /** displayString */
    public String field_146126_j;
    /** id */
    public int field_146127_k;
    /** enabled, visible */
    public boolean field_146124_l = true, field_146125_m = true;
    /** hovered */
    public boolean field_146123_n;
    public int packedFGColour;

    public GuiButton(int id, int x, int y, Object text) {
        this(id, x, y, 200, 20, text);
    }

    public GuiButton(int id, int x, int y, int width, int height, Object text) {
        this.field_146127_k = id;
        this.field_146128_h = x;
        this.field_146129_i = y;
        this.field_146120_f = width;
        this.field_146121_g = height;
        this.field_146126_j = String.valueOf(text);
    }

    /** getHoverState。0: 使えない, 1: 普通, 2: 上にある */
    public int func_146114_a(boolean hovered) {
        return !this.field_146124_l ? 0 : hovered ? 2 : 1;
    }

    /** drawButton */
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        NGTUtilClient.bindTexture(field_146122_a);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        this.field_146123_n = this.contains(mouseX, mouseY);
        int v = 46 + this.func_146114_a(this.field_146123_n) * 20;
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        int half = this.field_146120_f / 2;
        this.func_73729_b(this.field_146128_h, this.field_146129_i, 0, v, half, this.field_146121_g);
        this.func_73729_b(this.field_146128_h + half, this.field_146129_i, 200 - half, v, half, this.field_146121_g);
        this.func_146119_b(minecraft, mouseX, mouseY);
        int color = this.packedFGColour != 0 ? this.packedFGColour
            : !this.field_146124_l ? 0xA0A0A0 : this.field_146123_n ? 0xFFFFA0 : 0xE0E0E0;
        this.func_73732_a(null, this.field_146126_j, this.field_146128_h + half, this.field_146129_i + (this.field_146121_g - 8) / 2, color);
    }

    /** 1.12.2 の drawButton */
    public void func_191745_a(Object minecraft, int mouseX, int mouseY, float partialTicks) {
        this.func_146112_a(minecraft, mouseX, mouseY);
    }

    /** mouseDragged */
    public void func_146119_b(Object minecraft, int mouseX, int mouseY) {
    }

    /** mouseReleased */
    public void func_146118_a(int mouseX, int mouseY) {
    }

    /** mousePressed */
    public boolean func_146116_c(Object minecraft, int mouseX, int mouseY) {
        return this.field_146124_l && this.field_146125_m && this.contains(mouseX, mouseY);
    }

    protected final boolean contains(int x, int y) {
        return x >= this.field_146128_h && y >= this.field_146129_i
            && x < this.field_146128_h + this.field_146120_f && y < this.field_146129_i + this.field_146121_g;
    }

    /** isMouseOver */
    public boolean func_146115_a() {
        return this.field_146123_n;
    }

    /** drawButtonForegroundLayer */
    public void func_146111_b(int mouseX, int mouseY) {
    }

    /** playPressSound */
    public void func_146113_a(Object soundHandler) {
        Minecraft.func_71410_x().func_147118_V().func_147682_a(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** getButtonWidth */
    public int func_146117_b() {
        return this.field_146120_f;
    }

    /** setWidth */
    public void func_175211_a(int width) {
        this.field_146120_f = width;
    }

    /** getButtonHeight */
    public int func_154310_c() {
        return this.field_146121_g;
    }
}
