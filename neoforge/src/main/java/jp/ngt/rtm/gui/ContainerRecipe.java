package jp.ngt.rtm.gui;

import com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen;
import com.portofino.realtrainmodunofficial.recipe.WorkBenchRecipe;
import jp.ngt.ngtlib.item.craft.RecipeManager;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 作業台のアイテム一覧とレシピ */
public class ContainerRecipe extends AbstractContainerMenu {
    private static final int ROWS = 9;
    private static final int COLUMNS = 9;
    private static final int GRID = 5;

    private final WorkBenchScreen gui;
    public InventoryUneditable invItems = new InventoryUneditable(this, COLUMNS, ROWS);
    public InventoryUneditable invCraftSample = new InventoryUneditable(this, GRID * GRID + 1);
    private ItemStack selectedItem = ItemStack.EMPTY;

    public ContainerRecipe(WorkBenchScreen gui, Object world, Object workBench) {
        super(null, -1);
        this.gui = gui;
        this.setCurrentPage(1);
    }

    /** 1: アイテム一覧, 2: レシピ */
    public void setCurrentPage(int page) {
        this.slots.clear();
        WorkBenchRecipe recipe = page != 2 || this.selectedItem.isEmpty() ? null : WorkBenchScreen.recipes().stream()
            .filter(candidate -> ItemStack.isSameItem(candidate.result(), this.selectedItem)).findFirst().orElse(null);
        this.gui.setPageIndex(page == 2 && recipe == null ? 1 : page);
        if (recipe != null) {
            this.sample(this.invCraftSample, 0, 138, 80, recipe.result());
            ItemStack[] items = RecipeManager.INSTANCE.getRecipeItems(recipe);
            for (int i = 0; i < items.length; i++) {
                this.sample(this.invCraftSample, i + 1, 8 + i % GRID * 18, 44 + i / GRID * 18, items[i]);
            }
        } else if (page == 1 || page == 2) {
            this.setItemList(0);
        }
    }

    public static int getMaxScroll() {
        return Mth.positiveCeilDiv(WorkBenchScreen.recipes().size(), COLUMNS) - ROWS;
    }

    public void setItemList(int scroll) {
        this.slots.clear();
        List<WorkBenchRecipe> recipes = WorkBenchScreen.recipes();
        for (int i = 0; i < ROWS * COLUMNS && scroll * COLUMNS + i < recipes.size(); i++) {
            this.sample(this.invItems, i, 8 + i % COLUMNS * 18, 8 + i / COLUMNS * 18, recipes.get(scroll * COLUMNS + i).result().copyWithCount(1));
        }
    }

    private void sample(Container container, int index, int x, int y, ItemStack stack) {
        Slot slot = new SlotSample(container, this, index, x, y);
        slot.index = this.slots.size();
        this.slots.add(slot);
        container.setItem(index, stack);
    }

    public void onSlotClicked(Slot slot) {
        if (slot.hasItem()) {
            this.selectedItem = slot.getItem();
            this.setCurrentPage(2);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    public static class SlotSample extends Slot {
        public SlotSample(Object inventory, ContainerRecipe container, int index, int x, int y) {
            super((Container) inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
