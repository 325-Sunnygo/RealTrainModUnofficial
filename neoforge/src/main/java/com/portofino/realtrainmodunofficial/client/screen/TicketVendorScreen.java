package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.client.screen.widget.LegacyButtonWidget;
import com.portofino.realtrainmodunofficial.menu.TicketVendorMenu;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.rtm.gui.vendor.VendorScreen;
import jp.ngt.rtm.gui.vendor.VendorScreenSelectTicket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 券売機 */
public class TicketVendorScreen extends RtmContainerScreen<TicketVendorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/ticketvendor.png");

    private VendorScreen vendorScreen = new VendorScreenSelectTicket(this);

    public TicketVendorScreen(TicketVendorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 256, 228);
    }

    public TicketVendorScreen(Object inventory, Object vendor) {
        this(new TicketVendorMenu(RtmGuis.NO_MENU, RtmGuis.inventory()), RtmGuis.inventory(), Component.empty());
    }

    @Override
    protected void init() {
        super.init();
        this.vendorScreen.init(this.leftPos, this.topPos);
    }

    public void addButton(GuiButton button) {
        this.addRenderableWidget(new LegacyButtonWidget(button, pressed -> this.vendorScreen.onClickButton(pressed)));
    }

    /** 1.12.2 の addButton */
    public void addButtonToGUI(GuiButton button) {
        this.addButton(button);
    }

    public void setVendorScreen(VendorScreen screen) {
        this.vendorScreen = screen;
        this.rebuildWidgets();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }
}
