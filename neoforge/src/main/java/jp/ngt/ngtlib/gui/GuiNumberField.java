package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiScreen;

import java.util.regex.Pattern;

/** 数だけ入る欄 */
public class GuiNumberField extends GuiTextFieldCustom {
    private static final Pattern WHOLE = Pattern.compile("[+-]?\\d*");
    private static final Pattern DECIMAL = Pattern.compile("[+-]?\\d*\\.?\\d*");

    private final boolean allowFloat;

    public GuiNumberField(Object font, int x, int y, int width, int height, GuiScreen screen, boolean allowFloat) {
        super(font, x, y, width, height, screen);
        this.allowFloat = allowFloat;
    }

    @Override
    protected boolean accepts(String value) {
        return (this.allowFloat ? DECIMAL : WHOLE).matcher(value).matches();
    }

    @Override
    public void func_146180_a(String value) {
        if (this.accepts(value)) {
            super.func_146180_a(value);
        }
    }
}
