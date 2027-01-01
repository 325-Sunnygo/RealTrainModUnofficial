package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.item.MarkerItem;
import com.portofino.realtrainmodunofficial.network.MarkerItemPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** マーカーアイテムの設定 */
public class MarkerItemScreen extends RtmScreen {
    private final int slot;
    private final int currentHeight;
    private EditBox heightField;

    public MarkerItemScreen() {
        super(Component.empty());
        Inventory inventory = Minecraft.getInstance().player.getInventory();
        this.slot = inventory.selected;
        this.currentHeight = MarkerItem.getMarkerHeight(inventory.getSelected());
    }

    public MarkerItemScreen(Object inventory) {
        this();
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("gui.apply"), b -> this.apply())
            .bounds(this.width / 2 - 105, this.height - 28, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(this.width / 2 + 5, this.height - 28, 100, 20).build());
        this.heightField = this.addRenderableWidget(new EditBox(this.font, this.width - 70, 20, 60, 20, Component.literal("Rail Height")));
        this.heightField.setFilter(text -> text.matches("-?\\d*"));
        this.heightField.setValue(String.valueOf(this.currentHeight));
        this.heightField.setHighlightPos(0);
        this.setInitialFocus(this.heightField);
    }

    private void apply() {
        int height;
        try {
            height = Integer.parseInt(this.heightField.getValue());
        } catch (NumberFormatException e) {
            height = this.currentHeight;
        }
        PacketDistributor.sendToServer(new MarkerItemPayload(this.slot, height));
        this.onClose();
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            this.apply();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        PlainText.centered(g, this.font, "Rail Height", this.width - 70, 10, 0xFFFFFF);
    }
}
