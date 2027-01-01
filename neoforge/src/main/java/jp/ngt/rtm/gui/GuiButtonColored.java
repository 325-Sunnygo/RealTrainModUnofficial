package jp.ngt.rtm.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.gui.GuiButton;

/** 単色のボタン */
public class GuiButtonColored extends GuiButton {
    private final int color, textColor;

    public GuiButtonColored(int id, int x, int y, int width, int height, String text, int color, int textColor) {
        super(id, x, y, width, height, text);
        this.color = color;
        this.textColor = textColor;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        if (!this.field_146125_m) {
            return;
        }
        int right = this.field_146128_h + this.field_146120_f, bottom = this.field_146129_i + this.field_146121_g;
        this.field_146123_n = mouseX >= this.field_146128_h && mouseY >= this.field_146129_i && mouseX < right && mouseY < bottom;
        Gui.func_73734_a(this.field_146128_h, this.field_146129_i, right, bottom, 0xFF000000 | this.color);
        this.func_146119_b(minecraft, mouseX, mouseY);
        this.func_73732_a(null, this.field_146126_j, this.field_146128_h + this.field_146120_f / 2,
            this.field_146129_i + (this.field_146121_g - 8) / 2, this.textColor);
    }
}
