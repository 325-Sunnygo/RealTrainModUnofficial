package jp.ngt.ngtlib.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;

/** 縦に並ぶ一覧 */
public class GuiSlotCustom {
    private static final long DOUBLE_CLICK = 250L;
    /** 上下の影 */
    private static final int SHADE = 4;
    private static final int BAR = 6;

    protected final GuiScreenCustom parentScreen;
    protected final Minecraft mc;
    public int width, height, top, bottom, right, left;
    public int slotWidth;
    public final int slotHeight;
    private int scrollUpButtonID, scrollDownButtonID;
    protected int mouseX, mouseY;
    protected boolean centerListVertically = true;
    /** -2: 一覧の外, -1: 離している, 0 以上: 掴んだ高さ */
    private float initialClickY = -2.0F;
    private float scrollMultiplier;
    private float amountScrolled;
    private int selectedElement = -1;
    private long lastClicked;
    private boolean showSelectionBox = true;
    private boolean hasListHeader;
    public int headerPadding;
    private boolean enabled = true;
    public int selectedElementNum = -1;
    public SlotElement[] elements;

    public GuiSlotCustom(GuiScreenCustom screen, int top, int bottom, int left, int right, int slotWidth, int slotHeight, SlotElement[] elements) {
        this.parentScreen = screen;
        this.mc = screen.field_146297_k;
        this.width = right - left;
        this.height = bottom - top;
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
        this.slotWidth = slotWidth;
        this.slotHeight = slotHeight;
        this.elements = elements;
    }

    public void setElements(SlotElement[] elements) {
        this.elements = elements;
    }

    public void func_148122_a(int width, int height, int top, int bottom) {
        this.width = width;
        this.height = height;
        this.top = top;
        this.bottom = bottom;
        this.left = 0;
        this.right = width;
    }

    public void setShowSelectionBox(boolean show) {
        this.showSelectionBox = show;
    }

    protected void setHasListHeader(boolean has, int padding) {
        this.hasListHeader = has;
        this.headerPadding = has ? padding : 0;
    }

    protected int getSize() {
        return this.elements.length;
    }

    protected int getContentHeight() {
        return this.getSize() * this.slotHeight + this.headerPadding;
    }

    protected int getScrollBarX() {
        return this.right - BAR;
    }

    protected void elementClicked(int index, boolean doubleClicked, int x, int y) {
        this.selectedElementNum = index;
        this.parentScreen.onElementClicked(index, doubleClicked);
        this.elements[index].onClicked(index, doubleClicked);
    }

    protected boolean isSelected(int index) {
        return index == this.selectedElementNum;
    }

    protected void drawBackground() {
    }

    protected void drawSlot(int index, int x, int y, int height, Object tessellator, int mouseX, int mouseY) {
        this.elements[index].draw(this.mc, x, y, this.parentScreen.getZLevel());
    }

    protected void drawListHeader(int x, int y, Object tessellator) {
    }

    protected void func_148132_a(int x, int y) {
    }

    protected void func_148142_b(int mouseX, int mouseY) {
    }

    /** その場所の番号。無ければ -1 */
    public int func_148124_c(int x, int y) {
        int center = this.left + this.width / 2;
        int inside = y - this.top - this.headerPadding + (int) this.amountScrolled - 4;
        int index = inside / this.slotHeight;
        return x < this.getScrollBarX() && x >= center - this.slotWidth / 2 && x <= center + this.slotWidth / 2
            && inside >= 0 && index < this.getSize() ? index : -1;
    }

    public void registerScrollButtons(int up, int down) {
        this.scrollUpButtonID = up;
        this.scrollDownButtonID = down;
    }

    private void bindAmountScrolled() {
        int max = this.func_148135_f();
        if (max < 0) {
            max = this.centerListVertically ? max / 2 : 0;
        }
        this.amountScrolled = Math.min(Math.max(this.amountScrolled, 0.0F), max);
    }

    /** 隠れている高さ */
    public int func_148135_f() {
        return this.getContentHeight() - (this.bottom - this.top - 4);
    }

    public int getAmountScrolled() {
        return (int) this.amountScrolled;
    }

    public boolean func_148141_e(int y) {
        return y >= this.top && y <= this.bottom;
    }

    public void scrollBy(int amount) {
        this.amountScrolled += amount;
        this.bindAmountScrolled();
        this.initialClickY = -2.0F;
    }

    public void actionPerformed(GuiButton button) {
        if (button.field_146124_l && button.field_146127_k == this.scrollUpButtonID) {
            this.scrollBy(-(this.slotHeight * 2 / 3));
        } else if (button.field_146124_l && button.field_146127_k == this.scrollDownButtonID) {
            this.scrollBy(this.slotHeight * 2 / 3);
        }
    }

    /** つまみの高さ */
    private int thumb() {
        int view = this.bottom - this.top;
        return Math.min(Math.max(view * view / Math.max(this.getContentHeight(), 1), 32), view - 8);
    }

    private void grab(int x, int y) {
        if (this.initialClickY >= 0.0F) {
            this.amountScrolled -= (y - this.initialClickY) * this.scrollMultiplier;
            this.initialClickY = y;
            return;
        }
        if (this.initialClickY != -1.0F) {
            return;
        }
        int inside = y - this.top - this.headerPadding + (int) this.amountScrolled - 4;
        int index = inside / this.slotHeight;
        this.initialClickY = y;
        if (inside >= 0 && index < this.getSize()) {
            long now = System.currentTimeMillis();
            this.elementClicked(index, index == this.selectedElement && now - this.lastClicked < DOUBLE_CLICK, x, y);
            this.selectedElement = index;
            this.lastClicked = now;
        } else if (inside < 0) {
            this.func_148132_a(x - this.left, y - this.top + (int) this.amountScrolled - 4);
            this.initialClickY = -2.0F;
        }
        boolean bar = x >= this.getScrollBarX() && x <= this.getScrollBarX() + BAR;
        this.scrollMultiplier = bar
            ? -1.0F / ((float) (this.bottom - this.top - this.thumb()) / Math.max(this.func_148135_f(), 1)) : 1.0F;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.drawBackground();
        int turned = Mouse.getDWheel();
        if (mouseX > this.left && mouseX < this.right && mouseY > this.top && mouseY < this.bottom) {
            if (Mouse.isButtonDown(0) && this.func_148125_i()) {
                this.grab(mouseX, mouseY);
            } else {
                this.amountScrolled -= Integer.signum(turned) * this.slotHeight / 2.0F;
                this.initialClickY = -1.0F;
            }
        }
        this.bindAmountScrolled();
        NGTTessellator tessellator = NGTTessellator.instance;
        GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
        GL11Facade.glDisable(GL11Facade.GL_FOG);
        this.drawContainerBackground(tessellator);
        int x = this.left + this.width / 2 - this.slotWidth / 2 + 2;
        int y = this.top + 4 - (int) this.amountScrolled;
        if (this.hasListHeader) {
            this.drawListHeader(x, y, tessellator);
        }
        this.drawSelectionBox(x, y, mouseX, mouseY);
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        this.overlayBackground(0, this.top, 255, 255);
        this.overlayBackground(this.bottom, this.height, 255, 255);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glShadeModel(GL11Facade.GL_SMOOTH);
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        shade(tessellator, this.left, this.right, this.top + SHADE, 0, this.top, 255);
        shade(tessellator, this.left, this.right, this.bottom, 255, this.bottom - SHADE, 0);
        this.drawScrollBar(tessellator);
        this.func_148142_b(mouseX, mouseY);
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glShadeModel(GL11Facade.GL_FLAT);
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
    }

    private static void shade(NGTTessellator tessellator, int left, int right, int low, int lowAlpha, int high, int highAlpha) {
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(0, lowAlpha);
        tessellator.addVertexWithUV(left, low, 0.0F, 0.0F, 1.0F);
        tessellator.addVertexWithUV(right, low, 0.0F, 1.0F, 1.0F);
        tessellator.setColorRGBA_I(0, highAlpha);
        tessellator.addVertexWithUV(right, high, 0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(left, high, 0.0F, 0.0F, 0.0F);
        tessellator.draw();
    }

    private void drawScrollBar(NGTTessellator tessellator) {
        int hidden = this.func_148135_f();
        if (hidden <= 0) {
            return;
        }
        int x = this.getScrollBarX(), thumb = this.thumb();
        int y = Math.max((int) this.amountScrolled * (this.bottom - this.top - thumb) / hidden + this.top, this.top);
        rect(tessellator, x, this.top, x + BAR, this.bottom, 0x000000);
        rect(tessellator, x, y, x + BAR, y + thumb, 0x808080);
        rect(tessellator, x, y, x + BAR - 1, y + thumb - 1, 0xC0C0C0);
    }

    private static void rect(NGTTessellator tessellator, int left, int top, int right, int bottom, int color) {
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(color, 255);
        tessellator.addVertexWithUV(left, bottom, 0.0F, 0.0F, 1.0F);
        tessellator.addVertexWithUV(right, bottom, 0.0F, 1.0F, 1.0F);
        tessellator.addVertexWithUV(right, top, 0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(left, top, 0.0F, 0.0F, 0.0F);
        tessellator.draw();
    }

    public void func_148143_b(boolean enable) {
        this.enabled = enable;
    }

    public boolean func_148125_i() {
        return this.enabled;
    }

    protected void drawSelectionBox(int x, int y, int mouseX, int mouseY) {
        NGTTessellator tessellator = NGTTessellator.instance;
        int inner = this.slotHeight - 4;
        for (int i = 0; i < this.getSize(); i++) {
            int slotY = y + i * this.slotHeight + this.headerPadding;
            if (slotY > this.bottom || slotY + inner < this.top) {
                continue;
            }
            if (this.showSelectionBox && this.isSelected(i)) {
                int from = this.left + this.width / 2 - this.slotWidth / 2, to = this.left + this.width / 2 + this.slotWidth / 2;
                GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
                rect(tessellator, from, slotY - 2, to, slotY + inner + 2, 0x808080);
                rect(tessellator, from + 1, slotY - 1, to - 1, slotY + inner + 1, 0x000000);
                GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
                GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
            }
            this.drawSlot(i, x, slotY, inner, tessellator, mouseX, mouseY);
        }
    }

    private void overlayBackground(int from, int to, int toAlpha, int fromAlpha) {
        this.dirt(NGTTessellator.instance, this.left, from, this.left + this.width, to, 0x404040, 0);
    }

    protected void drawContainerBackground(Object tessellator) {
        this.dirt(NGTTessellator.instance, this.left, this.top, this.right, this.bottom, 0x202020, (int) this.amountScrolled);
    }

    private void dirt(NGTTessellator tessellator, int left, int top, int right, int bottom, int color, int shift) {
        NGTUtilClient.bindTexture(Gui.field_110325_k);
        float unit = 32.0F;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(color, 255);
        tessellator.addVertexWithUV(left, bottom, 0.0F, left / unit, (bottom + shift) / unit);
        tessellator.addVertexWithUV(right, bottom, 0.0F, right / unit, (bottom + shift) / unit);
        tessellator.addVertexWithUV(right, top, 0.0F, right / unit, (top + shift) / unit);
        tessellator.addVertexWithUV(left, top, 0.0F, left / unit, (top + shift) / unit);
        tessellator.draw();
    }

    public void setSlotXBoundsFromLeft(int left) {
        this.left = left;
        this.right = left + this.width;
    }

    /** 一覧の 1 行 */
    public abstract static class SlotElement {
        public abstract void draw(Minecraft minecraft, int x, int y, float z);

        public abstract void onClicked(int index, boolean doubleClicked);
    }
}
