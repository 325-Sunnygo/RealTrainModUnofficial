package com.portofino.realtrainmodunofficial.item;

import net.minecraft.world.item.ItemStack;

/** IC カード */
public class IcCardItem extends jp.ngt.rtm.item.ItemTicket {

    public IcCardItem() {
        super(2, new Properties().stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
