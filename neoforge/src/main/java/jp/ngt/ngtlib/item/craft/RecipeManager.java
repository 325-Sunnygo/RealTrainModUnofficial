package jp.ngt.ngtlib.item.craft;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.recipe.RepairRecipe;
import com.portofino.realtrainmodunofficial.recipe.WorkBenchRecipe;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.ngtlib.item.ItemUtil;
import jp.ngt.ngtlib.util.NGTUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** スクリプトから足すレシピ */
public final class RecipeManager {
    public static final RecipeManager INSTANCE = new RecipeManager();
    private static final int SIZE = 5;

    private final List<Object> recipes = new ArrayList<>();
    private final List<RecipeHolder<?>> holders = new ArrayList<>();

    private RecipeManager() {
    }

    /** objs: 並びの文字列、続けて文字と材料 */
    public static ShapedRecipes55 addRecipe(Object output, Object... objs) {
        List<String> rows = new ArrayList<>();
        int i = 0;
        if (objs[0] instanceof Object[] array) {
            for (Object row : array) {
                rows.add(row.toString());
            }
            i = 1;
        } else {
            // 1 文字は材料の記号
            while (i < objs.length && objs[i] instanceof CharSequence row && (rows.isEmpty() || row.length() == rows.getFirst().length())
                && (i + 1 >= objs.length || objs[i + 1] instanceof CharSequence || objs[i + 1] instanceof Character)) {
                rows.add(row.toString());
                i++;
            }
        }
        Map<Character, ItemStack> map = new HashMap<>();
        for (; i + 1 < objs.length; i += 2) {
            map.put(objs[i].toString().charAt(0), stack(objs[i + 1]));
        }
        int width = rows.getFirst().length();
        ItemStack[] stacks = ItemUtil.getEmptyArray(width * rows.size());
        for (int k = 0; k < stacks.length; k++) {
            stacks[k] = map.getOrDefault(rows.get(k / width).charAt(k % width), ItemStack.EMPTY);
        }
        ShapedRecipes55 recipe = new ShapedRecipes55(width, rows.size(), stacks, output);
        INSTANCE.addRecipeToManager(recipe);
        return recipe;
    }

    private static ItemStack stack(Object value) {
        ItemStack stack = value instanceof ItemLike item ? new ItemStack(item) : ItemStackCompat.unwrap(value);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public synchronized Object addRecipeToManager(Object recipe) {
        this.recipes.add(recipe);
        Recipe<?> real = recipe instanceof ShapedRecipes55 shaped ? shaped.recipe : recipe instanceof Recipe<?> other ? other : null;
        if (real != null) {
            this.holders.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "script/" + this.holders.size()), real));
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                server.execute(() -> this.apply(server));
            }
        }
        return recipe;
    }

    /** ワールドのレシピへ入れる */
    public synchronized void apply(MinecraftServer server) {
        if (this.holders.isEmpty()) {
            return;
        }
        List<RecipeHolder<?>> all = new ArrayList<>(server.getRecipeManager().getRecipes());
        all.removeAll(this.holders);
        all.addAll(this.holders);
        server.getRecipeManager().replaceRecipes(all);
        server.getPlayerList().broadcastAll(new net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket(all));
    }

    public List<Object> getRecipeList() {
        return this.recipes;
    }

    /** 出来上がりから探す。無ければ null */
    public Object getRecipe(Object target) {
        ItemStack wanted = ItemStackCompat.unwrap(target);
        for (Object recipe : this.recipes) {
            if (recipe instanceof ShapedRecipes55 shaped && ItemUtil.isItemEqual(shaped.recipe.result(), wanted)) {
                return recipe;
            }
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        HolderLookup.Provider registries = server != null ? server.registryAccess() : jp.ngt.mccompat.LegacyItemForms.registries();
        net.minecraft.world.item.crafting.RecipeManager manager = server != null ? server.getRecipeManager()
            : NGTUtil.getClientWorld() == null ? null : jp.ngt.ngtlib.block.BlockUtil.toLevel(NGTUtil.getClientWorld()).getRecipeManager();
        if (manager == null || registries == null) {
            return null;
        }
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            ItemStack output = holder.value().getResultItem(registries);
            if (output != null && !output.isEmpty() && ItemUtil.isItemEqual(output, wanted)) {
                return holder.value();
            }
        }
        return null;
    }

    /** 5x5 に並べた材料 */
    public ItemStack[] getRecipeItems(Object recipe) {
        if (recipe instanceof ShapedRecipes55 shaped) {
            return shaped.getRecipeItems();
        }
        if (recipe instanceof RepairRecipe repair) {
            return repair.getToolAndMaterial(SIZE * SIZE);
        }
        ItemStack[] stacks = ItemUtil.getEmptyArray(SIZE * SIZE);
        if (!(recipe instanceof Recipe<?> real)) {
            return stacks;
        }
        List<Ingredient> list = real.getIngredients();
        int width = real instanceof WorkBenchRecipe bench ? bench.patternWidth() : real instanceof ShapedRecipe shaped ? shaped.getWidth() : SIZE;
        for (int i = 0; i < list.size(); i++) {
            int slot = i / width * SIZE + i % width;
            if (slot < stacks.length && !list.get(i).isEmpty()) {
                stacks[slot] = list.get(i).getItems()[0];
            }
        }
        return stacks;
    }
}
