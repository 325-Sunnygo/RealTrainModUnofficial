package jp.ngt.mccompat.world;

import jp.ngt.mccompat.ItemStackCompat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** 旧 FurnaceRecipes。今のレシピで答える */
@SuppressWarnings("unused")
public final class FurnaceRecipes {
    private static final FurnaceRecipes INSTANCE = new FurnaceRecipes();

    private FurnaceRecipes() {
    }

    /** instance */
    public static FurnaceRecipes func_77602_a() {
        return INSTANCE;
    }

    /** getSmeltingResult。無ければ空 */
    public ItemStack func_151395_a(Object input) {
        SmeltingRecipe recipe = find(ItemStackCompat.unwrap(input));
        return recipe == null ? ItemStack.EMPTY : recipe.getResultItem(ServerLifecycleHooks.getCurrentServer().registryAccess()).copy();
    }

    /** getSmeltingExperience (出来た物から) */
    public float func_151398_b(Object output) {
        var server = ServerLifecycleHooks.getCurrentServer();
        ItemStack stack = ItemStackCompat.unwrap(output);
        if (server == null || stack == null) {
            return 0.0F;
        }
        return server.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING).stream().map(holder -> holder.value())
            .filter(recipe -> ItemStack.isSameItem(recipe.getResultItem(server.registryAccess()), stack)).map(SmeltingRecipe::getExperience).findFirst().orElse(0.0F);
    }

    private static SmeltingRecipe find(ItemStack input) {
        var server = ServerLifecycleHooks.getCurrentServer();
        return server == null || input == null ? null : server.getRecipeManager()
            .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), server.overworld()).map(holder -> holder.value()).orElse(null);
    }

    /** getSmeltingList */
    public java.util.Map<ItemStack, ItemStack> func_77599_b() {
        var server = ServerLifecycleHooks.getCurrentServer();
        java.util.Map<ItemStack, ItemStack> result = new java.util.LinkedHashMap<>();
        if (server != null) {
            server.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING).forEach(holder -> {
                for (ItemStack input : holder.value().getIngredients().getFirst().getItems()) {
                    result.put(input, holder.value().getResultItem(server.registryAccess()));
                }
            });
        }
        return result;
    }

    /** addSmelting。今のレシピは読み込みの時だけ足せるので、起動中は後から足す */
    public void func_151394_a(Object input, Object output, float experience) {
        var server = ServerLifecycleHooks.getCurrentServer();
        ItemStack from = ItemStackCompat.unwrap(input), to = ItemStackCompat.unwrap(output);
        if (server == null || from == null || to == null) {
            return;
        }
        var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rtm", "script_smelting_" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getId(from.getItem()));
        var recipes = new java.util.ArrayList<>(server.getRecipeManager().getRecipes());
        recipes.removeIf(holder -> holder.id().equals(id));
        recipes.add(new net.minecraft.world.item.crafting.RecipeHolder<>(id, new SmeltingRecipe("", net.minecraft.world.item.crafting.CookingBookCategory.MISC,
            net.minecraft.world.item.crafting.Ingredient.of(from), to, experience, 200)));
        server.getRecipeManager().replaceRecipes(recipes);
    }

    public void func_151396_a(net.minecraft.world.item.Item input, Object output, float experience) { this.func_151394_a(new ItemStack(input), output, experience); }
    public void func_151393_a(net.minecraft.world.level.block.Block input, Object output, float experience) { this.func_151394_a(new ItemStack(input), output, experience); }
}
