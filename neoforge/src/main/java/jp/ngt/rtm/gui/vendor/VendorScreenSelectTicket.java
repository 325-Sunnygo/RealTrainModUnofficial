package jp.ngt.rtm.gui.vendor;

import com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.rtm.gui.GuiButtonColored;

/** 切符か回数券か */
public class VendorScreenSelectTicket extends VendorScreen {
    private static final int TICKET = 10, BOOK = 11;

    public VendorScreenSelectTicket(TicketVendorScreen vendor) {
        super(vendor);
    }

    @Override
    public void init(int guiLeft, int guiTop) {
        this.vendor.addButton(new GuiButtonColored(TICKET, guiLeft + 24, guiTop + 20, 100, 50, "Ticket", 0x00FFFF, 0x000000));
        this.vendor.addButton(new GuiButtonColored(BOOK, guiLeft + 132, guiTop + 20, 100, 50, "Ticket book", 0x50FF30, 0x000000));
    }

    @Override
    public void onClickButton(GuiButton button) {
        if (button.field_146127_k == TICKET) {
            this.vendor.setVendorScreen(new VendorScreenSelectPrice(this.vendor, "Ticket"));
        } else if (button.field_146127_k == BOOK) {
            this.vendor.setVendorScreen(new VendorScreenSelectPrice(this.vendor, "TicketBook"));
        }
    }
}
