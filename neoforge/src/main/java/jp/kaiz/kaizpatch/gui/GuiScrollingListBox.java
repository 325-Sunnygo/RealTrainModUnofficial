package jp.kaiz.kaizpatch.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.renderer.GL11Facade;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** 前の画面に重ねて出す一覧 */
public final class GuiScrollingListBox extends GuiScreen {
    private static final int SLOT = 10, BAR = 6;

    private final GuiScreen parentScreen;
    private final int x, y, boxWidth, boxHeight;
    private final IntSupplier index;
    private final List<String> texts;
    private final IntConsumer onSelect;
    private float scroll;
    private boolean dragging;

    public GuiScrollingListBox(GuiScreen parent, int x, int y, int width, int height, IntSupplier index, List<String> texts, IntConsumer onSelect) {
        this.parentScreen = parent;
        this.x = x;
        this.y = y;
        this.boxWidth = width;
        this.boxHeight = height;
        this.index = index;
        this.texts = texts;
        this.onSelect = onSelect;
    }

    /** 画面の大きさが変わったら閉じる */
    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        this.parentScreen.resize(minecraft, width, height);
        minecraft.setScreen(this.parentScreen);
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        boolean inside = this.inRange(mouseX, mouseY);
        this.parentScreen.func_73863_a(inside ? -1 : mouseX, inside ? -1 : mouseY, partialTicks);
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(0.0D, 0.0D, 200.0D);
        Gui.func_73734_a(this.x, this.y, this.x + this.boxWidth, this.y + this.boxHeight, 0xFF101010);
        for (int i = 0; i < this.texts.size(); i++) {
            int top = this.y + 4 + i * SLOT - (int) this.scroll;
            if (top - 2 < this.y || top + SLOT - 2 > this.y + this.boxHeight) {
                continue;
            }
            if (i == this.index.getAsInt()) {
                Gui.func_73734_a(this.x, top - 2, this.x + this.boxWidth - BAR, top + SLOT - 2, 0xFF808080);
                Gui.func_73734_a(this.x + 1, top - 1, this.x + this.boxWidth - BAR - 1, top + SLOT - 3, 0xFF000000);
            }
            this.func_73732_a(null, this.texts.get(i), this.x + (this.boxWidth - BAR) / 2, top - 1, 0xFFFFFF);
        }
        int hidden = this.hidden();
        if (hidden > 0) {
            int thumb = this.thumb(), left = this.x + this.boxWidth - BAR;
            int top = this.y + (int) (this.scroll * (this.boxHeight - thumb) / hidden);
            Gui.func_73734_a(left, this.y, left + BAR, this.y + this.boxHeight, 0xFF000000);
            Gui.func_73734_a(left, top, left + BAR, top + thumb, 0xFF808080);
            Gui.func_73734_a(left, top, left + BAR - 1, top + thumb - 1, 0xFFC0C0C0);
        }
        GL11Facade.glPopMatrix();
    }

    private int hidden() {
        return this.texts.size() * SLOT - (this.boxHeight - 4);
    }

    private int thumb() {
        return Math.min(Math.max(this.boxHeight * this.boxHeight / Math.max(this.texts.size() * SLOT, 1), 32), this.boxHeight - 8);
    }

    private void scroll(float value) {
        this.scroll = Math.max(0.0F, Math.min(value, Math.max(this.hidden(), 0)));
    }

    @Override
    public void func_146274_d() {
        super.func_146274_d();
        this.scroll(this.scroll - Integer.signum(Mouse.getEventDWheel()) * SLOT);
    }

    @Override
    public void func_73864_a(int mouseX, int mouseY, int button) {
        if (!this.inRange(mouseX, mouseY)) {
            Minecraft.getInstance().setScreen(this.parentScreen);
            return;
        }
        this.dragging = mouseX >= this.x + this.boxWidth - BAR;
        int selected = (mouseY - this.y - 4 + (int) this.scroll + 2) / SLOT;
        if (!this.dragging && selected >= 0 && selected < this.texts.size() && selected != this.index.getAsInt()) {
            this.onSelect.accept(selected);
        }
    }

    @Override
    public void func_146273_a(int mouseX, int mouseY, int button, long time) {
        if (this.dragging) {
            this.scroll((float) (mouseY - this.y - this.thumb() / 2) * this.hidden() / Math.max(this.boxHeight - this.thumb(), 1));
        }
    }

    private boolean inRange(int x, int y) {
        return x >= this.x && y >= this.y && x < this.x + this.boxWidth && y < this.y + this.boxHeight;
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }
}
