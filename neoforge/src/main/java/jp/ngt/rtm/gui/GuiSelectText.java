package jp.ngt.rtm.gui;

import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.gui.GuiScreenCustom;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

/** 文字を並べて選ぶ画面 */
public class GuiSelectText extends GuiScreenCustom {
    private static final int BI_OFFSET = 100;
    private static final int ROW = 20;

    private final Screen parent;
    private final SelectListener listener;
    private final List<String> list;
    private int currentScroll;

    public GuiSelectText(Object parent, List<String> list, SelectListener listener) {
        this.parent = (Screen) parent;
        this.listener = listener;
        this.list = list;
    }

    @Override
    public void func_73866_w_() {
        for (int i = 0; i < this.list.size(); i++) {
            this.field_146292_n.add(new GuiButton(BI_OFFSET + i, 10, (i - this.currentScroll) * ROW, 200, ROW, this.list.get(i)));
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override
    public void func_146284_a(GuiButton button) {
        int index = button.field_146127_k - BI_OFFSET;
        if (index >= 0 && index < this.list.size()) {
            this.listener.select(this.list.get(index));
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void func_146274_d() {
        super.func_146274_d();
        int scroll = Math.clamp(this.currentScroll - Integer.signum(Mouse.getEventDWheel()), 0, Math.max(0, this.list.size() - 1));
        if (scroll != this.currentScroll) {
            int move = (this.currentScroll - scroll) * ROW;
            this.currentScroll = scroll;
            this.field_146292_n.forEach(button -> ((GuiButton) button).field_146129_i += move);
        }
    }

    public interface SelectListener {
        void select(String value);
    }
}
