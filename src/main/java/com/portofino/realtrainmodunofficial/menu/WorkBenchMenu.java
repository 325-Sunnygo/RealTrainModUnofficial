package com.portofino.realtrainmodunofficial.menu;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialMenus;
import com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * 本家 ContainerRTMWorkBench。
 * 枠: 完成品 0、見本 1、材料 2-26、ホットバー 27-35、通常は持ち物 36-62 / レール用は道床 36-40
 */
public class WorkBenchMenu extends AbstractContainerMenu {
    public static final int GRID = 5;
    public static final int BUTTON_CRAFT = 0;
    private static final int HOTBAR = 27;

    /** クライアントでは null */
    private final TileEntityTrainWorkBench bench;
    private final Player player;
    private final boolean railType;
    private final Container result = new SimpleContainer(1);
    private final Container sample = new SimpleContainer(1);
    private final Container grid;
    private final DataSlot craftingTime = this.addDataSlot(DataSlot.standalone());
    private String railModel = "1067mm_Wood";
    private float railHeight = 0.0625F;
    /** 一覧やレシピを出している間は枠を隠す (クライアントのみ) */
    public boolean slotsVisible = true;

    public WorkBenchMenu(int containerId, Inventory inventory, boolean railType) {
        this(containerId, inventory, null, railType);
    }

    public WorkBenchMenu(int containerId, Inventory inventory, TileEntityTrainWorkBench bench, boolean railType) {
        super((railType ? RealTrainModUnofficialMenus.RAIL_WORK_BENCH : RealTrainModUnofficialMenus.WORK_BENCH).get(), containerId);
        this.bench = bench;
        this.player = inventory.player;
        this.railType = railType;
        this.grid = new BenchContainer(bench == null
            ? NonNullList.withSize(TileEntityTrainWorkBench.GRID_SIZE + TileEntityTrainWorkBench.BALLAST_SIZE, ItemStack.EMPTY)
            : bench.items);

        this.addSlot(new BenchSlot(this.result, 0, 138, 38, false));
        this.addSlot(new BenchSlot(this.sample, 0, 138, 12, false));
        for (int row = 0; row < GRID; ++row) {
            for (int col = 0; col < GRID; ++col) {
                this.addSlot(new BenchSlot(this.grid, col + row * GRID, 8 + col * 18, 12 + row * 18, true));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new BenchSlot(inventory, col, 8 + col * 18, 164, true));
        }
        if (railType) {
            for (int i = 0; i < TileEntityTrainWorkBench.BALLAST_SIZE; ++i) {
                this.addSlot(new BenchSlot(this.grid, TileEntityTrainWorkBench.GRID_SIZE + i, 8 + i * 18, 104, true));
            }
        } else {
            for (int row = 0; row < 3; ++row) {
                for (int col = 0; col < 9; ++col) {
                    this.addSlot(new BenchSlot(inventory, col + row * 9 + 9, 8 + col * 18, 106 + row * 18, true));
                }
            }
        }
        this.updateSample();
    }

    public boolean isRailType() {
        return this.railType;
    }

    public int getCraftingTime() {
        return this.craftingTime.get();
    }

    public ItemStack getSample() {
        return this.sample.getItem(0);
    }

    // ---- 製作

    @Override
    public void slotsChanged(Container container) {
        this.updateSample();
    }

    private void updateSample() {
        if (this.bench == null || this.bench.isCrafting()) {
            return;
        }
        Level level = this.player.level();
        List<ItemStack> materials = this.bench.items.subList(0, TileEntityTrainWorkBench.GRID_SIZE);
        CraftingInput input = CraftingInput.of(GRID, GRID, materials);
        var recipes = level.getRecipeManager();
        ItemStack stack = recipes.getRecipeFor(RealTrainModUnofficialRecipes.WORK_BENCH_TYPE.get(), input, level)
            .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
            .or(() -> recipes.getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess())))
            .orElse(ItemStack.EMPTY);
        if (stack.is(RealTrainModUnofficialItems.RAIL_ITEM.get()) || stack.isEmpty() && this.railType && this.isCreative()) {
            stack = this.railType ? this.createRail() : ItemStack.EMPTY;
        }
        this.sample.setItem(0, stack);
    }

    private boolean isCreative() {
        return this.player.getAbilities().instabuild;
    }

    /** 道床は 5 枠とも同じブロックのときだけ付く。クリエイティブなら先頭の枠だけでよい。 */
    private ItemStack createRail() {
        List<ItemStack> ballast = this.bench.items.subList(TileEntityTrainWorkBench.GRID_SIZE, this.bench.items.size());
        Block block = Block.byItem(ballast.getFirst().getItem());
        if (!this.isCreative() && !ballast.stream().allMatch(stack -> Block.byItem(stack.getItem()) == block)) {
            return this.createRail(Blocks.AIR);
        }
        return this.createRail(block);
    }

    private ItemStack createRail(Block block) {
        ItemStack stack = new ItemStack(RealTrainModUnofficialItems.RAIL_ITEM.get());
        ItemRail.writePropToItem(new RailProperty(this.railModel, block, 0, this.railHeight), stack);
        stack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), this.railModel);
        stack.set(RealTrainModUnofficialComponents.SELECTED_BALLAST.get(), BuiltInRegistries.BLOCK.getKey(block).toString());
        return stack;
    }

    public void setRail(String model, float height) {
        if (this.railType && com.portofino.realtrainmodunofficial.rail.RailRegistry.getById(model) != null && Float.isFinite(height)) {
            this.railModel = model;
            this.railHeight = height;
            this.updateSample();
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_CRAFT || this.bench == null || this.bench.getCraftingTime() > 0 || this.bench.isCrafting()
                || !this.result.isEmpty() || this.sample.isEmpty()) {
            return false;
        }
        this.bench.startCrafting(this.isCreative());
        for (int i = 0; i < this.grid.getContainerSize(); i++) {
            this.consume(i);
        }
        this.bench.setChanged();
        return true;
    }

    private void consume(int index) {
        ItemStack stack = this.grid.getItem(index);
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remainder = stack.getItem().hasCraftingRemainingItem()
            ? new ItemStack(stack.getItem().getCraftingRemainingItem()) : ItemStack.EMPTY;
        stack.shrink(1);
        if (remainder.isEmpty()) {
            return;
        }
        if (stack.isEmpty()) {
            this.grid.setItem(index, remainder);
        } else {
            this.player.getInventory().placeItemBackInInventory(remainder);
        }
    }

    @Override
    public void broadcastChanges() {
        if (this.bench != null) {
            this.craftingTime.set(this.bench.getCraftingTime());
            if (this.bench.getCraftingTime() == TileEntityTrainWorkBench.MAX_CRAFTING_TIME && !this.sample.isEmpty()
                    && this.result.isEmpty()) {
                this.result.setItem(0, this.getSample().copy());
                if (!this.railType || !this.isCreative()) {
                    this.sample.setItem(0, ItemStack.EMPTY);
                }
            }
        }
        super.broadcastChanges();
    }

    // ---- 枠

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (slotId != 1) {
            super.clicked(slotId, button, type, player);
        }
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.result && slot.container != this.sample;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer && !this.result.isEmpty()) {
            player.drop(this.result.removeItemNoUpdate(0), false);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.bench == null || Container.stillValidBlockEntity(this.bench, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (index == 1 || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (index == 0) {
            moved = this.moveItemStackTo(stack, HOTBAR, this.railType ? HOTBAR + 9 : this.slots.size(), true);
        } else if (!this.railType && index >= HOTBAR && index < HOTBAR + 9) {
            moved = this.moveItemStackTo(stack, HOTBAR + 9, this.slots.size(), false);
        } else {
            moved = this.moveItemStackTo(stack, HOTBAR, HOTBAR + 9, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return before;
    }

    private final class BenchSlot extends Slot {
        private final boolean input;

        BenchSlot(Container container, int index, int x, int y, boolean input) {
            super(container, index, x, y);
            this.input = input;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.input;
        }

        @Override
        public boolean isActive() {
            return WorkBenchMenu.this.slotsVisible;
        }
    }

    /** 作業台の中身をそのまま見せる */
    private final class BenchContainer implements Container {
        private final NonNullList<ItemStack> items;

        BenchContainer(NonNullList<ItemStack> items) {
            this.items = items;
        }

        @Override
        public int getContainerSize() {
            return this.items.size();
        }

        @Override
        public boolean isEmpty() {
            return this.items.stream().allMatch(ItemStack::isEmpty);
        }

        @Override
        public ItemStack getItem(int index) {
            return this.items.get(index);
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            ItemStack stack = ContainerHelper.removeItem(this.items, index, count);
            if (!stack.isEmpty()) {
                this.setChanged();
            }
            return stack;
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            return ContainerHelper.takeItem(this.items, index);
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            this.items.set(index, stack);
            this.setChanged();
        }

        @Override
        public void setChanged() {
            if (WorkBenchMenu.this.bench != null) {
                WorkBenchMenu.this.bench.setChanged();
                WorkBenchMenu.this.slotsChanged(this);
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            this.items.clear();
        }
    }
}
