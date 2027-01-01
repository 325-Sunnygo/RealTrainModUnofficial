package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTRenderHelper;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

/** 一覧から選ぶ画面 */
public class GuiSelect extends GuiScreenCustom {
    private static final int CANCEL = 1;

    protected final Screen prevScreen;
    protected final GuiSlotCustom slotCustom;

    public GuiSelect(Object previous, GuiSlotCustom.SlotElement[] elements) {
        this.prevScreen = (Screen) previous;
        var window = net.minecraft.client.Minecraft.getInstance().getWindow();
        int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
        this.slotCustom = new GuiSlotCustom(this, 10, h - 30, 40, w - 40, w - 80, 24, elements);
        this.slotCustom.registerScrollButtons(4, 5);
        this.slotList.add(this.slotCustom);
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        this.field_146292_n.add(new GuiButton(CANCEL, this.width / 2 - 75, this.height - 28, 150, 20, I18n.get("gui.cancel")));
    }

    @Override
    public void func_146284_a(GuiButton button) {
        if (button.field_146127_k == CANCEL) {
            this.closeScreen();
        }
        super.func_146284_a(button);
    }

    @Override
    protected void onElementClicked(int index, boolean doubleClicked) {
        if (doubleClicked) {
            this.closeScreen();
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    protected void closeScreen() {
        this.minecraft.setScreen(this.prevScreen);
    }

    /** アイテムの絵が付いた行 */
    public static class SlotElementItem<T> extends GuiSlotCustom.SlotElement {
        public ISelector selector;
        public T item;
        public String name;
        public Object iconItem;

        public SlotElementItem(ISelector selector, T item, String name, Object icon) {
            this.selector = selector;
            this.item = item;
            this.name = name;
            this.iconItem = icon;
        }

        @Override
        public void draw(Minecraft minecraft, int x, int y, float z) {
            func_148171_c(minecraft, x + 1, y + 1, 0, 0, z);
            NGTRenderHelper.getItemRenderer().renderItemIntoGUI(null, null, this.iconItem, x + 2, y + 2);
            minecraft.field_71466_p.func_78276_b(this.name, x + 23, y + 6, 0xFFFFFF);
        }

        /** アイテムの枠 */
        public static void func_148171_c(Object minecraft, int x, int y, int u, int v, float z) {
            NGTUtilClient.bindTexture(Gui.field_110323_l);
            GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
            Gui.func_152125_a(x, y, u, v, 18, 18, 18, 18, 128.0F, 128.0F);
        }

        @Override
        public void onClicked(int index, boolean doubleClicked) {
            if (doubleClicked) {
                this.selector.select(this.item);
            }
        }
    }

    /** 選ばれた物を受け取る */
    public interface ISelector {
        void select(Object item);
    }
}
