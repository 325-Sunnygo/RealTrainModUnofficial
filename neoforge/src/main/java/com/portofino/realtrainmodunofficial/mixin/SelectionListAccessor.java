package com.portofino.realtrainmodunofficial.mixin;

import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 一覧の 1 行の高さ */
@Mixin(AbstractSelectionList.class)
public interface SelectionListAccessor {
    @Accessor("itemHeight")
    int rtmu$itemHeight();
}
