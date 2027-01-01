package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.mccompat.gui.GuiTextField;
import jp.ngt.mccompat.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** 本家 GuiScreenCustom */
public abstract class GuiScreenCustom extends GuiScreen {
    protected int xSize, ySize;
    private final TextFields input = new TextFields();
    protected final List<GuiTextFieldCustom> textFields = this.input.fields;
    protected final List<GuiSlotCustom> slotList = new ArrayList<>();

    @Override
    public void func_73866_w_() {
        Keyboard.enableRepeatEvents(true);
        this.textFields.clear();
    }

    public List<Object> getButtonList() {
        return this.field_146292_n;
    }

    public List<GuiTextFieldCustom> getTextFields() {
        return this.textFields;
    }

    /** 今の入力欄 */
    public GuiTextField getCurrentTextField() {
        return this.input.current;
    }

    @Override
    public void func_146281_b() {
        Keyboard.enableRepeatEvents(false);
    }

    public GuiTextFieldCustom setTextField(int x, int y, int width, int height, String text) {
        return this.input.add(new GuiTextFieldCustom(this.field_146289_q, x, y, width, height, this), text);
    }

    public GuiNumberField setNumberField(int x, int y, int width, int height, String text, boolean allowFloat) {
        return this.input.add(new GuiNumberField(this.field_146289_q, x, y, width, height, this, allowFloat), text);
    }

    @Override
    public void func_146284_a(GuiButton button) {
        this.slotList.forEach(slot -> slot.actionPerformed(button));
    }

    @Override
    public void func_73864_a(int x, int y, int button) {
        super.func_73864_a(x, y, button);
        this.input.click(x, y, button, this::onTextFieldClicked);
    }

    protected void onTextFieldClicked(GuiTextField field) {
    }

    /** 一覧の中を押した時、最初に呼ばれる */
    protected void onElementClicked(int index, boolean doubleClicked) {
    }

    @Override
    public void func_73869_a(char c, int key) {
        if (!this.input.type(c, key)) {
            super.func_73869_a(c, key);
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
        this.slotList.forEach(slot -> slot.drawScreen(mouseX, mouseY, partialTicks));
        this.textFields.forEach(field -> field.drawTextBox(mouseX, mouseY));
        this.drawGuiContainerForegroundLayer(mouseX, mouseY);
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
    }

    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
    }

    @Override
    public void func_73876_c() {
        this.input.tick();
    }

    public float getZLevel() {
        return this.field_73735_i;
    }

    public float getFieldValue(GuiTextFieldCustom field, float defaultValue) {
        try {
            return Float.parseFloat(field.func_146179_b());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static void drawHoveringTextS(List<String> lines, int x, int y, GuiScreen screen) {
        screen.func_146283_a(lines, x, y);
    }
}
