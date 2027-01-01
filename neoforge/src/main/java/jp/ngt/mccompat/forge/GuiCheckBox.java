package jp.ngt.mccompat.forge;

import jp.ngt.mccompat.gui.GuiButton;
import net.minecraft.client.Minecraft;

/** 旧 GuiCheckBox */
@SuppressWarnings("unused")
public class GuiCheckBox extends GuiButton {
    private static final int SIZE = 11;
    private boolean checked;

    public GuiCheckBox(int id, int x, int y, Object text, boolean checked) {
        super(id, x, y, SIZE + 2 + Minecraft.getInstance().font.width(String.valueOf(text)), SIZE, text);
        this.checked = checked;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        int x = this.field_146128_h, y = this.field_146129_i;
        func_73734_a(x, y, x + SIZE, y + SIZE, 0xFFA0A0A0);
        func_73734_a(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, 0xFF000000);
        if (this.checked) {
            this.func_73732_a(null, "x", x + SIZE / 2 + 1, y + 1, 0xE0E0E0);
        }
        this.func_73731_b(null, this.field_146126_j, x + SIZE + 2, y + 2, this.field_146124_l ? 0xE0E0E0 : 0xA0A0A0);
    }

    /** mousePressed */
    @Override
    public boolean func_146116_c(Object minecraft, int mouseX, int mouseY) {
        boolean pressed = super.func_146116_c(minecraft, mouseX, mouseY);
        this.checked ^= pressed;
        return pressed;
    }

    public boolean isChecked() { return this.checked; }
    public void setIsChecked(boolean value) { this.checked = value; }
}
