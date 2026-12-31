package net.neoforged.neoforge.items;
import net.minecraft.world.item.ItemStack;

/** アイテムの出し入れ */
public interface IItemHandler { int getSlots(); ItemStack getStackInSlot(int slot); }
