package jp.ngt.rtm.gui.vendor;

import com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.rtm.gui.GuiButtonColored;

/** 切符の値段。押しても何も起きない (本家) */
public class VendorScreenSelectPrice extends VendorScreen {
    /** options: Ticket か TicketBook */
    public VendorScreenSelectPrice(TicketVendorScreen vendor, String options) {
        super(vendor);
    }

    @Override
    public void init(int guiLeft, int guiTop) {
        for (int id = 0; id < 20; id++) {
            this.vendor.addButton(new GuiButtonColored(id, guiLeft + 10 + id % 5 * 45, guiTop + 10 + id / 5 * 25, 40, 20,
                String.valueOf(160 + id * 60), 0x00FFFF, 0x000000));
        }
    }

    @Override
    public void onClickButton(GuiButton button) {
    }
}
