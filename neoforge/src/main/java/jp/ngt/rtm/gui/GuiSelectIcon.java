package jp.ngt.rtm.gui;

import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.gui.GuiScreenCustom;
import jp.ngt.rtm.gui.GuiButtonIcon.IconElement;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** 絵を並べて選ぶ画面 */
public class GuiSelectIcon extends GuiScreenCustom {
    private static final int FIRST_BUTTON_ID = 1000;

    private final Screen parent;
    private final List<IconElement> icons;
    private final int iconSize;

    public GuiSelectIcon(Object parent, List<IconElement> icons, int iconSize) {
        this.parent = (Screen) parent;
        this.icons = icons;
        this.iconSize = iconSize;
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        int columns = Math.max(this.width / this.iconSize, 1);
        for (int i = 0; i < this.icons.size(); i++) {
            this.field_146292_n.add(new GuiButtonIcon(FIRST_BUTTON_ID + i, i % columns * this.iconSize, i / columns * this.iconSize,
                this.iconSize, this.iconSize, this.icons.get(i)));
        }
    }

    @Override
    public void func_146284_a(GuiButton button) {
        if (button instanceof GuiButtonIcon icon) {
            icon.icon.onClick();
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void func_146274_d() {
        super.func_146274_d();
        int scroll = Mouse.getEventDWheel();
        if (scroll != 0) {
            this.field_146292_n.forEach(button -> ((GuiButtonIcon) button).moveButton(scroll));
        }
    }

    @Override
    public void func_73869_a(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            this.minecraft.setScreen(this.parent);
        } else {
            super.func_73869_a(c, key);
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }
}
