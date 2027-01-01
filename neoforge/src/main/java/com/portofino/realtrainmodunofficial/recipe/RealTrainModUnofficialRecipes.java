package com.portofino.realtrainmodunofficial.recipe;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 作業台レシピの登録 */
public final class RealTrainModUnofficialRecipes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, RealTrainModUnofficial.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, RealTrainModUnofficial.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<WorkBenchRecipe>> WORK_BENCH_TYPE =
        RECIPE_TYPES.register("work_bench", () -> new RecipeType<WorkBenchRecipe>() {
            @Override
            public String toString() {
                return RealTrainModUnofficial.MODID + ":work_bench";
            }
        });

    public static final DeferredHolder<RecipeSerializer<?>, WorkBenchRecipe.Serializer> WORK_BENCH_SERIALIZER =
        RECIPE_SERIALIZERS.register("work_bench", WorkBenchRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RepairRecipe.Serializer> REPAIR_SERIALIZER =
        RECIPE_SERIALIZERS.register("repair", RepairRecipe.Serializer::new);

    private RealTrainModUnofficialRecipes() {
    }
}
