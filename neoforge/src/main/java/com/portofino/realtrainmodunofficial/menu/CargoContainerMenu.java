package com.portofino.realtrainmodunofficial.menu;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialMenus;
import jp.ngt.rtm.entity.train.parts.EntityContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** コンテナの中身。1 枠 1024 個まで */
public class CargoContainerMenu extends ChestMenu {
    public CargoContainerMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(EntityContainer.SLOTS) {
            @Override
            public int getMaxStackSize() {
                return EntityContainer.STACK_LIMIT;
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return EntityContainer.STACK_LIMIT;
            }
        });
    }

    public CargoContainerMenu(int id, Inventory inventory, Container container) {
        super(RealTrainModUnofficialMenus.CARGO_CONTAINER.get(), id, inventory, container, EntityContainer.SLOTS / 9);
    }

    /** 親のコンストラクタから呼ばれる */
    @Override
    protected Slot addSlot(Slot slot) {
        return super.addSlot(slot.container instanceof Inventory ? slot
            : new CargoSlot(slot.container, slot.getContainerSlot(), slot.x, slot.y));
    }

    private static final class CargoSlot extends Slot {
        CargoSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public int getMaxStackSize() {
            return EntityContainer.STACK_LIMIT;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return EntityContainer.STACK_LIMIT;
        }
    }
}
