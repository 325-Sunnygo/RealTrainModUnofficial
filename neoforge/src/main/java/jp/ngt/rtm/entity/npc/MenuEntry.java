package jp.ngt.rtm.entity.npc;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** お品書きの 1 品 */
public class MenuEntry {
    public final ItemStack item;
    public final int price;
    public final int maxCount;

    public MenuEntry(Object stack, int price) {
        this(jp.ngt.mccompat.ItemStackCompat.unwrap(stack), price);
    }

    public MenuEntry(ItemStack item, int price) {
        this.item = item;
        this.price = price;
        this.maxCount = Math.max(1, 64 / Math.max(1, item.getCount()));
    }

    /** 品物で比べる */
    @Override
    public int hashCode() {
        return this.item.getItem().hashCode();
    }

    @Override
    public boolean equals(Object object) {
        if (object instanceof jp.ngt.mccompat.ItemStackCompat || object instanceof ItemStack) {
            return ItemStack.matches(this.item, jp.ngt.mccompat.ItemStackCompat.unwrap(object));
        }
        return this == object;
    }

    public CompoundTag writeToNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.put("item", this.item.save(provider, new CompoundTag()));
        nbt.putInt("price", this.price);
        return nbt;
    }

    public static MenuEntry readFromNBT(CompoundTag nbt, HolderLookup.Provider provider) {
        ItemStack item = ItemStack.parseOptional(provider, nbt.getCompound("item"));
        if (item.isEmpty()) {
            return null;
        }
        return new MenuEntry(item, nbt.getInt("price"));
    }

    public jp.ngt.mccompat.nbt.NBTTagCompound writeToNBT() {
        return new jp.ngt.mccompat.nbt.NBTTagCompound(this.writeToNBT(jp.ngt.mccompat.LegacyItemForms.registries()));
    }

    public static MenuEntry readFromNBT(Object nbt) {
        return readFromNBT(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt), jp.ngt.mccompat.LegacyItemForms.registries());
    }
}
