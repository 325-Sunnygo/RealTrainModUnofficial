package com.portofino.realtrainmodunofficial.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** IC ( icCard) ( ) */
public class IcCardItem extends Item {

    public IcCardItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
