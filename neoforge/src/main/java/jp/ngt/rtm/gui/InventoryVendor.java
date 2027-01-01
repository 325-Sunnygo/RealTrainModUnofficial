package jp.ngt.rtm.gui;

import net.minecraft.world.SimpleContainer;

/** 券売機の中身。お金、カード、おつり 9、切符 */
public class InventoryVendor extends SimpleContainer {
    public static final byte Slot_Size = 12, SLOT_SIZE = Slot_Size;

    public InventoryVendor(Object container) {
        super(Slot_Size);
    }
}
