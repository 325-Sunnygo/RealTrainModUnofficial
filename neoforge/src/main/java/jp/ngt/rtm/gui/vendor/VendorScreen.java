package jp.ngt.rtm.gui.vendor;

import com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen;
import jp.ngt.mccompat.gui.GuiButton;

/** 券売機の 1 ページ */
public abstract class VendorScreen {
    protected TicketVendorScreen vendor;

    public VendorScreen(TicketVendorScreen vendor) {
        this.vendor = vendor;
    }

    /** ボタンを並べる */
    public abstract void init(int guiLeft, int guiTop);

    public abstract void onClickButton(GuiButton button);

    public void drawScreen() {
    }
}
