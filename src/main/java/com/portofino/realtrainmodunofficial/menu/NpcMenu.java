package com.portofino.realtrainmodunofficial.menu;

import com.mojang.datafixers.util.Pair;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialMenus;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcRegistry;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.npc.InventoryNPC;
import jp.ngt.rtm.entity.npc.Menu;
import jp.ngt.rtm.entity.npc.MenuEntry;
import jp.ngt.rtm.item.ItemMoney;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** 本家 ContainerNPC と、GuiSalesperson のうち品物を動かす部分 */
public class NpcMenu extends AbstractContainerMenu {
    /** 本家 GuiSalesperson.MIN_SLOT_INDEX: ここから先が NPC の持ち物 */
    public static final int NPC_SLOT = 40;
    private static final ResourceLocation[] ARMOR_ICONS = {
        InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
        InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    /** クライアントでは null。実体は {@link #findNpc} で引く。 */
    private final EntityNPC npc;
    /** 実体 ID。同期は 16 bit ずつなので 2 つに分ける。 */
    private final ContainerData entityId = new SimpleContainerData(2);

    public NpcMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null);
    }

    public NpcMenu(int containerId, Inventory inventory, EntityNPC npc) {
        super(RealTrainModUnofficialMenus.NPC.get(), containerId);
        this.npc = npc;
        Container items = npc == null ? new SimpleContainer(InventoryNPC.MAIN_SIZE + 4) : npc.inventory;
        int id = npc == null ? -1 : npc.getId();
        this.entityId.set(0, id & 0xFFFF);
        this.entityId.set(1, id >>> 16);
        this.addDataSlots(this.entityId);

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 142 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 200));
        }
        for (int i = 0; i < 4; ++i) {
            this.addSlot(new ArmorSlot(items, i));
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(items, col + row * 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    public EntityNPC findNpc(Level level) {
        if (this.npc != null) {
            return this.npc;
        }
        int id = this.entityId.get(0) & 0xFFFF | this.entityId.get(1) << 16;
        return level.getEntity(id) instanceof EntityNPC found ? found : null;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.npc == null || this.npc.inventory.stillValid(player);
    }

    /** ◀▶: モデルの番号がそのままボタン番号 */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        List<NpcDefinition> models = NpcRegistry.getAll();
        if (this.npc == null || button < 0 || button >= models.size()) {
            return false;
        }
        this.npc.setModelId(models.get(button).getId());
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index < 36 ? !this.moveItemStackTo(stack, NPC_SLOT, this.slots.size(), false)
                : !this.moveItemStackTo(stack, 0, 36, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    // ---- 販売員・買取員

    /** NPC の持ち物に入っているお金の合計 */
    public int countMoney() {
        int amount = 0;
        for (int i = NPC_SLOT; i < this.slots.size(); i++) {
            ItemStack stack = this.slots.get(i).getItem();
            if (stack.getItem() instanceof ItemMoney money) {
                amount += ItemMoney.MoneyType.getPrice(money.variant) * stack.getCount();
            }
        }
        return amount;
    }

    /** 買い取り額。お金が混ざっていたら -1 */
    public int countSalePayment(Menu menu) {
        int payment = 0;
        for (int i = NPC_SLOT; i < this.slots.size(); i++) {
            ItemStack stack = this.slots.get(i).getItem();
            if (stack.getItem() instanceof ItemMoney) {
                return -1;
            }
            payment += salePrice(menu, stack);
        }
        return payment;
    }

    private static int salePrice(Menu menu, ItemStack stack) {
        for (MenuEntry entry : menu.getList()) {
            if (entry.item.getCount() == 1 && ItemStack.isSameItem(entry.item, stack)) {
                return entry.price * stack.getCount();
            }
        }
        return 0;
    }

    public boolean buy(Player player, MenuEntry entry, int count) {
        int price = entry.price * count;
        int money = this.countMoney();
        if (money < price) {
            return false;
        }
        for (int i = NPC_SLOT; i < this.slots.size(); i++) {
            if (this.slots.get(i).getItem().getItem() instanceof ItemMoney) {
                this.slots.get(i).set(ItemStack.EMPTY);
            }
        }
        this.put(player, entry.item.copyWithCount(entry.item.getCount() * count));
        this.payBack(player, money - price);
        return true;
    }

    public boolean sell(Player player, Menu menu) {
        int payment = this.countSalePayment(menu);
        if (payment <= 0) {
            return false;
        }
        for (int i = NPC_SLOT; i < this.slots.size(); i++) {
            if (salePrice(menu, this.slots.get(i).getItem()) > 0) {
                this.slots.get(i).set(ItemStack.EMPTY);
            }
        }
        this.payBack(player, payment);
        return true;
    }

    private void payBack(Player player, int amount) {
        for (int id = ItemMoney.MoneyType.values().length - 1; id >= 0 && amount > 0; id--) {
            int price = ItemMoney.MoneyType.getPrice(id);
            int count = amount / price;
            amount -= count * price;
            while (count > 0) {
                int size = Math.min(count, 64);
                this.put(player, new ItemStack(RealTrainModUnofficialItems.MONEY_ITEMS.get(id).get(), size));
                count -= size;
            }
        }
    }

    /** NPC の空き枠へ。無ければプレイヤーへ渡す。 */
    private void put(Player player, ItemStack stack) {
        for (int i = NPC_SLOT; i < this.slots.size(); i++) {
            if (!this.slots.get(i).hasItem()) {
                this.slots.get(i).set(stack);
                return;
            }
        }
        player.getInventory().placeItemBackInInventory(stack);
    }

    private static final class ArmorSlot extends Slot {
        private final int type;

        ArmorSlot(Container items, int type) {
            super(items, InventoryNPC.MAIN_SIZE + type, 8, 8 + type * 18);
            this.type = type;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            Equipable equipable = Equipable.get(stack);
            EquipmentSlot slot = InventoryNPC.ARMOR[this.type];
            return equipable != null && equipable.getEquipmentSlot() == slot;
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
            return Pair.of(InventoryMenu.BLOCK_ATLAS, ARMOR_ICONS[this.type]);
        }
    }
}
