package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.rtm.block.BlockMachineBase;

/** 券売機 */
public class BlockTicketVendor extends BlockMachineBase {
    public BlockTicketVendor() {
        super(InstalledObjectCategory.TICKET_VENDOR, 1.0F, 5.0F);
    }
}
