package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.ColoredButton;
import com.portofino.realtrainmodunofficial.menu.TicketVendorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 本家 GuiTicketVendor (VendorScreenSelectTicket → VendorScreenSelectPrice) */
public class TicketVendorScreen extends RtmContainerScreen<TicketVendorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/ticketvendor.png");

    /** 選んだ券種。-1 なら券種の選択画面 */
    private int ticket = -1;

    public TicketVendorScreen(TicketVendorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 256, 228);
    }

    @Override
    protected void init() {
        super.init();
        if (this.ticket < 0) {
            this.button(24, 20, 100, 50, "Ticket", 0x00FFFF, () -> this.select(TicketVendorMenu.BUTTON_TICKET));
            this.button(132, 20, 100, 50, "Ticket book", 0x50FF30, () -> this.select(TicketVendorMenu.BUTTON_TICKET_BOOK));
            return;
        }
        for (int i = 0; i < 20; i++) {
            this.button(10 + i % 5 * 45, 10 + i / 5 * 25, 40, 20, String.valueOf(160 + i * 60), 0x00FFFF,
                () -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, this.ticket));
        }
    }

    private void button(int x, int y, int width, int height, String text, int color, Runnable action) {
        this.addRenderableWidget(new ColoredButton(this.leftPos + x, this.topPos + y, width, height, text, color, 0x000000,
            b -> action.run()));
    }

    private void select(int ticket) {
        this.ticket = ticket;
        this.rebuildWidgets();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }
}
