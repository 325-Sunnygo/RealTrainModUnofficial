package jp.ngt.rtm.gui.vendor;

import com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen;
import jp.ngt.mccompat.gui.GuiButton;

/** 支払い。本家も何も並べない */
public class VendorScreenPayment extends VendorScreen {
    public VendorScreenPayment(TicketVendorScreen vendor) {
        super(vendor);
    }

    @Override
    public void init(int guiLeft, int guiTop) {
    }

    @Override
    public void onClickButton(GuiButton button) {
    }
}
