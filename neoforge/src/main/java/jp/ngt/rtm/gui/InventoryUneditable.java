package jp.ngt.rtm.gui;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 見せるだけの入れ物 */
public class InventoryUneditable extends SimpleContainer {
    public InventoryUneditable(Object container, int size) {
        super(size);
    }

    public InventoryUneditable(Object container, int width, int height) {
        super(width * height);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return false;
    }
}
