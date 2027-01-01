package jp.ngt.mccompat.gui;

import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.LegacyItemRenderer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 旧 GuiContainer */
public class GuiContainer extends GuiScreen {
    /** INVENTORY_BACKGROUND */
    public static final net.minecraft.resources.ResourceLocation field_147001_a = net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
    /** xSize, ySize */
    public int field_146999_f = 176, field_147000_g = 166;
    /** guiLeft, guiTop */
    public int field_147003_i, field_147009_r;
    /** inventorySlots */
    public AbstractContainerMenu field_147002_h;
    /** theSlot */
    private Slot hovered;

    public GuiContainer(Object container) {
        this.field_147002_h = (AbstractContainerMenu) container;
    }

    @Override
    public void func_73866_w_() {
        this.field_147003_i = (this.width - this.field_146999_f) / 2;
        this.field_147009_r = (this.height - this.field_147000_g) / 2;
    }

    /** drawGuiContainerBackgroundLayer */
    public void func_146976_a(float partialTicks, int mouseX, int mouseY) {
    }

    /** drawGuiContainerForegroundLayer */
    public void func_146979_b(int mouseX, int mouseY) {
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        this.func_146976_a(partialTicks, mouseX, mouseY);
        super.func_73863_a(mouseX, mouseY, partialTicks);
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(this.field_147003_i, this.field_147009_r, 0.0D);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        this.hovered = null;
        for (Slot slot : this.field_147002_h.slots) {
            if (!slot.isActive()) {
                continue;
            }
            ItemStack stack = slot.getItem();
            LegacyItemRenderer.INSTANCE.renderItemAndEffectIntoGUI(null, null, stack, slot.x, slot.y);
            LegacyItemRenderer.INSTANCE.renderItemOverlayIntoGUI(null, null, stack, slot.x, slot.y);
            if (this.over(slot, mouseX, mouseY)) {
                this.hovered = slot;
                Gui.func_73734_a(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x80FFFFFF);
            }
        }
        this.func_146979_b(mouseX, mouseY);
        ItemStack carried = this.field_147002_h.getCarried();
        if (!carried.isEmpty()) {
            int x = mouseX - this.field_147003_i - 8, y = mouseY - this.field_147009_r - 8;
            LegacyItemRenderer.INSTANCE.renderItemAndEffectIntoGUI(null, null, carried, x, y);
            LegacyItemRenderer.INSTANCE.renderItemOverlayIntoGUI(null, null, carried, x, y);
        }
        GL11Facade.glPopMatrix();
        if (carried.isEmpty() && this.hovered != null && this.hovered.hasItem()) {
            this.func_146285_a(new ItemStackCompat(this.hovered.getItem()), mouseX, mouseY);
        }
    }

    private boolean over(Slot slot, int x, int y) {
        int left = x - this.field_147003_i - slot.x, top = y - this.field_147009_r - slot.y;
        return left >= -1 && left < 17 && top >= -1 && top < 17;
    }

    /** 開いている容器なら中身を動かす */
    private void click(Slot slot, int id, int button, ClickType type) {
        var player = this.minecraft.player;
        if (player != null && player.containerMenu == this.field_147002_h) {
            this.minecraft.gameMode.handleInventoryMouseClick(this.field_147002_h.containerId, slot == null ? id : slot.index, button, type, player);
        }
    }

    @Override
    public void func_73864_a(int x, int y, int button) {
        super.func_73864_a(x, y, button);
        Slot slot = this.field_147002_h.slots.stream().filter(each -> each.isActive() && this.over(each, x, y)).findFirst().orElse(null);
        boolean outside = x < this.field_147003_i || y < this.field_147009_r
            || x >= this.field_147003_i + this.field_146999_f || y >= this.field_147009_r + this.field_147000_g;
        if (slot != null || outside) {
            this.click(slot, AbstractContainerMenu.SLOT_CLICKED_OUTSIDE, button,
                button == 2 ? ClickType.CLONE : func_146272_n() && slot != null ? ClickType.QUICK_MOVE : ClickType.PICKUP);
        }
    }

    @Override
    public void func_73869_a(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || this.minecraft.options.keyInventory.matches(Keyboard.toGlfw(key), 0)) {
            this.minecraft.player.closeContainer();
        } else if (this.hovered != null && key >= Keyboard.KEY_1 && key <= Keyboard.KEY_9) {
            this.click(this.hovered, 0, key - Keyboard.KEY_1, ClickType.SWAP);
        }
    }

    @Override
    public void func_73876_c() {
        if (this.minecraft.player == null || !this.minecraft.player.isAlive()) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public void func_146281_b() {
        if (this.minecraft.player != null) {
            this.field_147002_h.removed(this.minecraft.player);
        }
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }
}
