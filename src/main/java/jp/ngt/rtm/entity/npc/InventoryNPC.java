package jp.ngt.rtm.entity.npc;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 本家 InventoryNPC: 0 = 手持ち、1-26 = 持ち物、27-30 = 防具。手持ちと防具は実体の装備欄そのもの。 */
public class InventoryNPC implements Container {
    public static final int MAIN_SIZE = 27;
    public static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final EntityNPC npc;
    private final NonNullList<ItemStack> items = NonNullList.withSize(MAIN_SIZE, ItemStack.EMPTY);

    public InventoryNPC(EntityNPC npc) {
        this.npc = npc;
    }

    private static EquipmentSlot equipment(int index) {
        return index == 0 ? EquipmentSlot.MAINHAND : index >= MAIN_SIZE ? ARMOR[index - MAIN_SIZE] : null;
    }

    @Override
    public int getContainerSize() {
        return MAIN_SIZE + ARMOR.length;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        EquipmentSlot slot = equipment(index);
        return slot != null ? this.npc.getItemBySlot(slot) : this.items.get(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack stack = this.getItem(index);
        if (stack.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = stack.split(count);
        if (stack.isEmpty()) {
            this.setItem(index, ItemStack.EMPTY);
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        ItemStack stack = this.getItem(index);
        this.setItem(index, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        EquipmentSlot slot = equipment(index);
        if (slot != null) {
            this.npc.setItemSlot(slot, stack);
        } else {
            this.items.set(index, stack);
        }
    }

    @Override
    public void setChanged() {
        this.npc.onInventoryChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.npc.isAlive() && player.distanceToSqr(this.npc) < 64.0D;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.setItem(i, ItemStack.EMPTY);
        }
    }

    ListTag save(HolderLookup.Provider provider) {
        return ContainerHelper.saveAllItems(new CompoundTag(), this.items, provider).getList("Items", 10);
    }

    void load(ListTag list, HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.put("Items", list);
        this.items.clear();
        ContainerHelper.loadAllItems(nbt, this.items, provider);
    }

    /** 装備以外を落とす */
    void dropItems() {
        for (int i = 1; i < MAIN_SIZE; i++) {
            this.npc.spawnAtLocation(this.removeItemNoUpdate(i), 0.5F);
        }
    }
}
