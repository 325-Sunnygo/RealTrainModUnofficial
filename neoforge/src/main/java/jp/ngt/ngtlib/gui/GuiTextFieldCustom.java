package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.mccompat.gui.GuiTextField;

import java.util.ArrayList;
import java.util.List;

/** 説明の出る入力欄 */
public class GuiTextFieldCustom extends GuiTextField {
    private final GuiScreen screen;
    private final List<String> tips = new ArrayList<>();
    /** 文字を出すだけ */
    protected boolean isDisplayMode;
    private TextFieldListner listner;
    private TextFieldListener listener;

    /** 1.12.2: 押された時 */
    public interface TextFieldListner {
        void onClick();
    }

    /** 1.12.2: 文字が変わった時 */
    public interface TextFieldListener {
        void onChange(GuiTextFieldCustom field);
    }

    public GuiTextFieldCustom(Object font, int x, int y, int width, int height, GuiScreen screen) {
        super(font, x, y, width, height);
        this.screen = screen;
    }

    /** 1.12.2: 番号付き */
    public GuiTextFieldCustom(int id, Object font, int x, int y, int width, int height, GuiScreen screen) {
        this(font, x, y, width, height, screen);
    }

    public void setListner(TextFieldListner par1) {
        this.listner = par1;
    }

    public void setListener(TextFieldListener par1) {
        this.listener = par1;
    }

    private void changed() {
        if (this.listener != null) {
            this.listener.onChange(this);
        }
    }

    @Override
    public void func_146180_a(String value) {
        super.func_146180_a(value);
        this.changed();
    }

    @Override
    public void func_146191_b(String value) {
        super.func_146191_b(value);
        this.changed();
    }

    @Override
    public void func_146175_b(int count) {
        super.func_146175_b(count);
        this.changed();
    }

    @Override
    public boolean func_146192_a(int x, int y, int button) {
        boolean inside = super.func_146192_a(x, y, button);
        if (this.focused && button == 0 && this.listner != null) {
            this.listner.onClick();
        }
        return inside;
    }

    public void setDisplayMode(boolean display) {
        this.isDisplayMode = display;
        this.func_146184_c(!display);
    }

    public void drawTextBox(int mouseX, int mouseY) {
        this.func_146194_f();
        boolean hovered = mouseX >= this.field_146209_f && mouseX < this.field_146209_f + this.field_146218_h
            && mouseY >= this.field_146210_g && mouseY < this.field_146210_g + this.field_146219_i;
        if (hovered && !this.tips.isEmpty() && this.visible) {
            this.screen.func_146283_a(this.tips, mouseX, mouseY);
        }
    }

    @Override
    public void func_146194_f() {
        if (this.isDisplayMode) {
            this.func_73731_b(null, this.text, this.field_146209_f, this.field_146210_g + (this.field_146219_i - 8) / 2, this.enabledColor);
        } else {
            super.func_146194_f();
        }
    }

    @Override
    public void func_146195_b(boolean focus) {
        if (!this.isDisplayMode) {
            this.func_146196_d();
            super.func_146195_b(focus);
        }
    }

    public GuiTextFieldCustom addTips(String tip) {
        this.tips.add(tip);
        return this;
    }
}
