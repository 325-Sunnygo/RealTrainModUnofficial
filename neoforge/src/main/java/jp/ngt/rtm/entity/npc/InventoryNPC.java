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

/** NPC の持ち物 (0 手、1-26 袋、27-30 防具) */
public class InventoryNPC implements Container {
    public static final int MAIN_SIZE = 27;
    public static final EquipmentSlot[] ARMOR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final EntityNPC npc;
    /** 画面を開いている */
    public boolean isOpening;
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

    /** 全部落とす */
    public void dropAllItems() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            this.npc.spawnAtLocation(this.removeItemNoUpdate(i), 0.5F);
        }
    }

    public int getTotalArmorValue() {
        return this.npc.getArmorValue();
    }

    public void damageArmor(Object entity, float damage) {
        for (EquipmentSlot slot : ARMOR) {
            this.npc.getItemBySlot(slot).hurtAndBreak((int) Math.max(damage / 4.0F, 1.0F), this.npc, slot);
        }
    }

    /** その種類のアイテムの番号。無ければ -1 */
    public int hasItem(Object type) {
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty() && (type instanceof Class<?> wanted ? this.getItem(i).getItem().getClass() == wanted : this.getItem(i).getItem() == type)) {
                return i;
            }
        }
        return -1;
    }

    public Object writeToNBT(Object list) {
        ListTag saved = this.save(this.npc.registryAccess());
        ListTag target = list instanceof jp.ngt.mccompat.nbt.NBTTagList legacy ? legacy.list : (ListTag) list;
        target.addAll(saved);
        return list;
    }

    public void readFromNBT(Object list) {
        this.load(list instanceof jp.ngt.mccompat.nbt.NBTTagList legacy ? legacy.list : (ListTag) list, this.npc.registryAccess());
    }

    /** 手と袋。書き換えると持ち物も変わる */
    public Object getMainInventory() {
        return this.slots(0, MAIN_SIZE);
    }

    /** 頭から足 */
    public Object getArmorInventory() {
        return this.slots(MAIN_SIZE, ARMOR.length);
    }

    private java.util.List<Object> slots(int start, int size) {
        return new java.util.AbstractList<>() {
            @Override
            public Object get(int index) {
                ItemStack stack = InventoryNPC.this.getItem(start + java.util.Objects.checkIndex(index, size));
                return stack.isEmpty() ? null : stack;
            }

            @Override
            public Object set(int index, Object value) {
                Object old = this.get(index);
                ItemStack stack = jp.ngt.mccompat.ItemStackCompat.unwrap(value);
                InventoryNPC.this.setItem(start + index, stack == null ? ItemStack.EMPTY : stack);
                return old;
            }

            @Override
            public int size() {
                return size;
            }
        };
    }

    @Override
    public void startOpen(Player player) {
        this.isOpening = true;
    }

    @Override
    public void stopOpen(Player player) {
        this.isOpening = false;
    }
}
