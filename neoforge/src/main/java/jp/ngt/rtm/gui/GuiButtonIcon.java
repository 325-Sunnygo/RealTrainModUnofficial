package jp.ngt.rtm.gui;

import jp.ngt.mccompat.gui.GuiButton;

/** 絵だけのボタン */
public class GuiButtonIcon extends GuiButton {
    public final IconElement icon;

    public GuiButtonIcon(int id, int x, int y, int width, int height, IconElement icon) {
        super(id, x, y, width, height, "");
        this.icon = icon;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        this.icon.draw(this, minecraft, mouseX, mouseY);
    }

    public void moveButton(int moveY) {
        this.field_146129_i += moveY;
    }

    public float getZLevel() {
        return this.field_73735_i;
    }

    public interface IconElement {
        void draw(GuiButtonIcon button, Object minecraft, int mouseX, int mouseY);

        void onClick();
    }
}
