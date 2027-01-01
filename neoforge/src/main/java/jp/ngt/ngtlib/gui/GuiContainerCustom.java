package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiContainer;
import jp.ngt.mccompat.gui.GuiTextField;
import jp.ngt.mccompat.input.Keyboard;

import java.util.List;

/** 本家 GuiContainerCustom */
public abstract class GuiContainerCustom extends GuiContainer {
    protected boolean drawTextBox = true;
    private final TextFields input = new TextFields();
    protected final List<GuiTextFieldCustom> textFields = this.input.fields;

    public GuiContainerCustom(Object container) {
        super(container);
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        Keyboard.enableRepeatEvents(true);
    }

    @Override
    public void func_146281_b() {
        super.func_146281_b();
        Keyboard.enableRepeatEvents(false);
    }

    public GuiTextFieldCustom setTextField(int x, int y, int width, int height, String text) {
        return this.input.add(new GuiTextFieldCustom(this.field_146289_q, x, y, width, height, this), text);
    }

    public GuiNumberField setNumberField(int x, int y, int width, int height, String text, boolean allowFloat) {
        return this.input.add(new GuiNumberField(this.field_146289_q, x, y, width, height, this, allowFloat), text);
    }

    @Override
    public void func_73864_a(int x, int y, int button) {
        super.func_73864_a(x, y, button);
        this.input.click(x, y, button, this::onTextFieldClicked);
    }

    protected void onTextFieldClicked(GuiTextField field) {
    }

    @Override
    public void func_73869_a(char c, int key) {
        if (!this.input.type(c, key)) {
            super.func_73869_a(c, key);
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        if (this.drawTextBox) {
            this.textFields.forEach(GuiTextField::func_146194_f);
        }
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override
    public void func_73876_c() {
        super.func_73876_c();
        this.input.tick();
    }
}
