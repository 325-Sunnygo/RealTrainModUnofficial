package com.portofino.realtrainmodunofficial.menu;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialMenus;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** レールアイテムの設定 */
public class RailItemMenu extends AbstractContainerMenu {
    private final SimpleContainer ballast = new SimpleContainer(1);
    private final Inventory inventory;
    private final int railSlot;
    /** 設定中のレールの枠。動かせない */
    private final int lockedSlot;

    public RailItemMenu(int containerId, Inventory inventory) {
        super(RealTrainModUnofficialMenus.RAIL_ITEM.get(), containerId);
        this.inventory = inventory;
        this.railSlot = inventory.selected;
        this.lockedSlot = 28 + this.railSlot;
        this.addSlot(new Slot(this.ballast, 0, 104, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 120 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 178));
        }
    }

    public RailItemMenu(Object inventory) {
        this(-1, (Inventory) inventory);
    }

    public ItemStack getRailItem() {
        return this.inventory.getItem(this.railSlot);
    }

    public ItemStack getBallastStack() {
        return this.getBallast();
    }

    public void clearBallastStack() {
        this.clearBallast();
    }

    public void clearBallastStackClient() {
        this.clearBallast();
    }

    public RailProperty getCurrentProperty() {
        return this.getProperty();
    }

    public RailProperty getProperty() {
        RailProperty property = ItemRail.getProperty(this.getRailItem());
        return property == null ? ItemRail.getDefaultProperty() : property;
    }

    public ItemStack getBallast() {
        return this.ballast.getItem(0);
    }

    public void clearBallast() {
        this.ballast.setItem(0, ItemStack.EMPTY);
    }

    private boolean setBallast(ItemStack stack) {
        if (Block.byItem(stack.getItem()) == Blocks.AIR) {
            return false;
        }
        this.ballast.setItem(0, stack.copyWithCount(1));
        return true;
    }

    public void apply(float height, boolean noBallast) {
        ItemStack rail = this.getRailItem();
        if (rail.getItem() instanceof ItemRail && Float.isFinite(height)) {
            ItemRail.writePropToItem(this.createAppliedProperty(height, noBallast), rail);
        }
    }

    public RailProperty createAppliedProperty(float height, boolean noBallast) {
        RailProperty current = this.getProperty();
        Block block = current.block;
        int metadata = current.blockMetadata;
        if (noBallast) {
            block = Blocks.AIR;
            metadata = 0;
        } else if (!this.getBallast().isEmpty()) {
            block = Block.byItem(this.getBallast().getItem());
            metadata = 0;
        }
        return new RailProperty(current.railModel, block, metadata, height, current.autoSplit);
    }

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (slotId == this.lockedSlot || type == ClickType.SWAP && button == this.railSlot) {
            return;
        }
        if (slotId == 0) {
            this.setBallast(this.getCarried());
            return;
        }
        super.clicked(slotId, button, type, player);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return slot.index != 0 && slot.index != this.lockedSlot;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index != 0 && index != this.lockedSlot) {
            this.setBallast(this.slots.get(index).getItem());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.getRailItem().getItem() instanceof ItemRail;
    }
}
