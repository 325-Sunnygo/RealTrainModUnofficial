package jp.ngt.ngtlib.item.craft;

import com.portofino.realtrainmodunofficial.recipe.WorkBenchPattern;
import com.portofino.realtrainmodunofficial.recipe.WorkBenchRecipe;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.ngtlib.item.ItemUtil;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

/** 5x5 までの並びのレシピ */
public class ShapedRecipes55 {
    private static final int SIZE = 5;
    public final int recipeWidth, recipeHeight;
    public final ItemStack[] recipeItems;
    private final ItemStack recipeOutput;
    /** 遊べる形 */
    public final WorkBenchRecipe recipe;

    public ShapedRecipes55(int width, int height, Object[] items, Object output) {
        this.recipeWidth = width;
        this.recipeHeight = height;
        this.recipeItems = new ItemStack[width * height];
        NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
        for (int i = 0; i < this.recipeItems.length; i++) {
            ItemStack stack = items[i] == null ? null : ItemStackCompat.unwrap(items[i]);
            this.recipeItems[i] = stack == null ? ItemStack.EMPTY : stack;
            if (!this.recipeItems[i].isEmpty()) {
                ingredients.set(i, Ingredient.of(this.recipeItems[i]));
            }
        }
        this.recipeOutput = ItemStackCompat.unwrap(output);
        this.recipe = new WorkBenchRecipe("", CraftingBookCategory.MISC, new WorkBenchPattern(width, height, ingredients), this.recipeOutput);
    }

    /** getRecipeOutput */
    public Object func_77571_b() {
        return new ItemStackCompat(this.recipeOutput);
    }

    /** 5x5 に並べた材料 */
    public ItemStack[] getRecipeItems() {
        ItemStack[] stacks = ItemUtil.getEmptyArray(SIZE * SIZE);
        for (int i = 0; i < SIZE && i < this.recipeHeight; ++i) {
            System.arraycopy(this.recipeItems, i * this.recipeWidth, stacks, i * SIZE, Math.min(SIZE, this.recipeWidth));
        }
        return stacks;
    }
}
