package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.gui.GuiButton;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** 説明の出るボタン */
public class GuiButtonCustom extends GuiButton {
    private final List<String> tips = new ArrayList<>();

    public GuiButtonCustom(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    public GuiButtonCustom(int id, int x, int y, int width, int height, String text, Object screen) {
        this(id, x, y, width, height, text);
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        super.func_146112_a(minecraft, mouseX, mouseY);
        if (this.field_146123_n && this.field_146125_m) {
            var window = Minecraft.getInstance().getWindow();
            this.tooltip(this.tips, mouseX, mouseY, window.getGuiScaledWidth(), window.getGuiScaledHeight());
        }
    }

    public GuiButtonCustom addTips(String tip) {
        if (tip != null) {
            this.tips.add(tip);
        }
        return this;
    }
}
