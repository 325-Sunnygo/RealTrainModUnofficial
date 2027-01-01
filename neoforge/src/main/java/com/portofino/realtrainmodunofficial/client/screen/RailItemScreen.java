package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import com.portofino.realtrainmodunofficial.network.RailItemPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** レールアイテムの設定 */
public class RailItemScreen extends RtmContainerScreen<RailItemMenu> {
    private static final int TEXT = 0x404040;

    private EditBox heightField;
    private boolean noBallast;

    public RailItemScreen(RailItemMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 202);
    }

    public RailItemScreen(Object inventory) {
        this(new RailItemMenu(RtmGuis.NO_MENU, RtmGuis.inventory()), RtmGuis.inventory(), Component.empty());
    }

    @Override
    protected void init() {
        String height = this.heightField == null ? String.valueOf(this.menu.getProperty().blockHeight) : this.heightField.getValue();
        super.init();
        this.heightField = this.addRenderableWidget(
            new EditBox(this.font, this.leftPos + 128, this.topPos + 58, 38, 20, Component.literal("Height")));
        this.heightField.setValue(height);
        this.addRenderableWidget(Button.builder(Component.literal("Apply"), b -> this.apply())
            .bounds(this.leftPos + 8, this.topPos + 84, 78, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.onClose())
            .bounds(this.leftPos + 90, this.topPos + 84, 78, 20).build());
        this.addRenderableWidget(Checkbox.builder(Component.literal("No Ballast"), this.font)
            .pos(this.leftPos + 8, this.topPos + 62).selected(this.noBallast)
            .onValueChange((box, value) -> {
                this.noBallast = value;
                if (value) {
                    this.menu.clearBallast();
                }
            }).build());
    }

    private void apply() {
        float height;
        try {
            height = Float.parseFloat(this.heightField.getValue());
        } catch (NumberFormatException e) {
            height = this.menu.getProperty().blockHeight;
        }
        PacketDistributor.sendToServer(new RailItemPayload(height, this.noBallast));
        this.onClose();
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int button, ClickType type) {
        super.slotClicked(slot, slotId, button, type);
        if (this.noBallast && !this.menu.getBallast().isEmpty()) {
            this.noBallast = false;
            this.rebuildWidgets();
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER) {
            this.apply();
            return true;
        }
        if (this.heightField.isFocused() && key != GLFW.GLFW_KEY_ESCAPE) {
            return this.heightField.keyPressed(key, scanCode, modifiers) || this.heightField.canConsumeInput();
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.pose().pushPose();
        g.pose().translate(this.leftPos, this.topPos, 0.0F);
        g.fill(0, 0, this.imageWidth, this.imageHeight, 0xFFC6C6C6);
        g.fill(0, 0, this.imageWidth, 1, 0xFFFFFFFF);
        g.fill(0, 0, 1, this.imageHeight, 0xFFFFFFFF);
        g.fill(this.imageWidth - 1, 0, this.imageWidth, this.imageHeight, 0xFF555555);
        g.fill(0, this.imageHeight - 1, this.imageWidth, this.imageHeight, 0xFF555555);
        g.fill(3, 3, this.imageWidth - 3, this.imageHeight - 3, 0xFFB8B8B8);
        slotFrame(g, 55, 34);
        for (Slot slot : this.menu.slots) {
            slotFrame(g, slot.x - 1, slot.y - 1);
        }
        g.pose().popPose();
    }

    private static void slotFrame(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, 0xFF373737);
        g.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, "Rail Settings", 8, 6, TEXT, false);
        g.drawString(this.font, "Model: " + this.menu.getProperty().railModel, 8, 18, TEXT, false);
        g.drawString(this.font, "->", 82, 40, TEXT, false);
        g.drawString(this.font, "Height", 94, 64, TEXT, false);
        g.drawString(this.font, "Inventory", 8, this.imageHeight - 94, TEXT, false);
        ItemStack current = new ItemStack(this.menu.getProperty().blockState().getBlock());
        if (!current.isEmpty()) {
            g.renderItem(current, 56, 35);
            // 変えない時は今の道床を薄く出す
            if (!this.noBallast && this.menu.getBallast().isEmpty()) {
                g.renderItem(current, 104, 35);
                g.pose().pushPose();
                g.pose().translate(0.0F, 0.0F, 200.0F);
                g.fill(104, 35, 120, 51, 0xCCB8B8B8);
                g.pose().popPose();
            }
        }
    }
}
