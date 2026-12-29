package com.portofino.realtrainmodunofficial.menu;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialMenus;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.TicketItem;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 本家 ContainerTicketVendor */
public class TicketVendorMenu extends AbstractContainerMenu {
    public static final int BUTTON_TICKET = 0;
    public static final int BUTTON_TICKET_BOOK = 1;
    private static final int PLAYER_SLOTS = 36;

    private final SimpleContainer vendor = new SimpleContainer(12);
    private final ContainerLevelAccess access;

    public TicketVendorMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public TicketVendorMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(RealTrainModUnofficialMenus.TICKET_VENDOR.get(), containerId);
        this.access = access;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 66 + col * 18, 146 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inventory, col, 66 + col * 18, 204));
        }
        this.addSlot(new Slot(this.vendor, 0, 232, 146));
        this.addSlot(new Slot(this.vendor, 1, 232, 204));
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(this.vendor, 2 + i, 8 + i % 3 * 18, 146 + i / 3 * 18));
        }
        this.addSlot(new Slot(this.vendor, 11, 26, 204));
    }

    /** 本家は値段を選んでも何も起きない (未完成) ので、発券は RTMU の独自動作 */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_TICKET && button != BUTTON_TICKET_BOOK) {
            return false;
        }
        this.access.execute((level, pos) -> {
            TicketItem item = (button == BUTTON_TICKET_BOOK
                ? RealTrainModUnofficialItems.TICKET_BOOK_ITEM : RealTrainModUnofficialItems.TICKET_ITEM).get();
            player.getInventory().placeItemBackInInventory(item.createIssued());
        });
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity vendor
            && vendor.getCategory() == InstalledObjectCategory.TICKET_VENDOR
            && player.distanceToSqr(pos.getCenter()) <= 64.0D, true);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.vendor));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index < PLAYER_SLOTS ? !this.moveItemStackTo(stack, PLAYER_SLOTS, this.slots.size(), false)
                : !this.moveItemStackTo(stack, 0, PLAYER_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }
}
