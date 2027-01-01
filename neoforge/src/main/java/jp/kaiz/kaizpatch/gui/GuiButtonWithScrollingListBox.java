package jp.kaiz.kaizpatch.gui;

import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.ngtlib.gui.GuiButtonCustom;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** 押すと一覧が開くボタン */
public class GuiButtonWithScrollingListBox extends GuiButtonCustom {
    private final IntSupplier index;
    private final List<String> texts;
    private final String format;
    private final IntConsumer onSelect;

    public GuiButtonWithScrollingListBox(int id, int x, int y, int width, int height, IntSupplier index, List<String> displayStringList,
                                         String displayFormat, IntConsumer onSelect) {
        super(id, x, y, width, height, "");
        this.index = index;
        this.texts = displayStringList;
        this.format = displayFormat;
        this.onSelect = onSelect;
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        int selected = this.index.getAsInt();
        this.field_146126_j = String.format(this.format, selected >= 0 && selected < this.texts.size() ? this.texts.get(selected) : "null");
        super.func_146112_a(minecraft, mouseX, mouseY);
    }

    @Override
    public boolean func_146116_c(Object minecraft, int mouseX, int mouseY) {
        boolean pressed = super.func_146116_c(minecraft, mouseX, mouseY);
        if (pressed && Minecraft.getInstance().screen instanceof GuiScreen screen) {
            int top = this.field_146129_i + this.field_146121_g;
            Minecraft.getInstance().setScreen(new GuiScrollingListBox(screen, this.field_146128_h, top, this.field_146120_f,
                Math.min(this.texts.size() * 10 + 10, screen.height - top - 5), this.index, this.texts, this.onSelect));
        }
        return pressed;
    }
}
