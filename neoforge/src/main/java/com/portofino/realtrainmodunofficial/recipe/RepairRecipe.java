package com.portofino.realtrainmodunofficial.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.ngtlib.item.ItemUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** 弾倉へ弾を 1 発込める */
public class RepairRecipe extends CustomRecipe {
    private final Item tool, material;
    private final int variant;

    public RepairRecipe(Item tool, Item material, int variant) {
        super(CraftingBookCategory.EQUIPMENT);
        this.tool = tool;
        this.material = material;
        this.variant = variant;
    }

    /** 本家: 道具と材料 */
    public RepairRecipe(Object tool, Object material) {
        this((Item) tool, ItemStackCompat.unwrap(material).getItem(), LegacyItemForms.damage(ItemStackCompat.unwrap(material)));
    }

    /** {傷んだ道具, 材料, 空…} */
    public ItemStack[] getToolAndMaterial(int size) {
        ItemStack[] stacks = ItemUtil.getEmptyArray(size);
        stacks[0] = LegacyItemForms.stack(this.tool, 1, 2);
        stacks[1] = LegacyItemForms.stack(this.material, 1, this.variant);
        return stacks;
    }

    /** 弾倉と弾が 1 つずつの時だけ、弾倉を返す */
    private ItemStack findTool(CraftingInput input) {
        ItemStack found = ItemStack.EMPTY;
        boolean loaded = false;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (found.isEmpty() && stack.is(this.tool) && stack.isDamaged()) {
                found = stack;
            } else if (!loaded && stack.is(this.material) && stack.getOrDefault(RealTrainModUnofficialComponents.ITEM_VARIANT.get(), 0) == this.variant) {
                loaded = true;
            } else {
                return ItemStack.EMPTY;
            }
        }
        return loaded ? found : ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !this.findTool(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack tool = this.findTool(input).copyWithCount(1);
        tool.setDamageValue(tool.getDamageValue() - 1);
        return tool;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RealTrainModUnofficialRecipes.REPAIR_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<RepairRecipe> {
        private static final MapCodec<RepairRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("tool").forGetter(recipe -> recipe.tool),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("material").forGetter(recipe -> recipe.material),
            Codec.INT.optionalFieldOf("variant", 0).forGetter(recipe -> recipe.variant)
        ).apply(instance, RepairRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, RepairRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), recipe -> recipe.tool,
            ByteBufCodecs.registry(Registries.ITEM), recipe -> recipe.material,
            ByteBufCodecs.VAR_INT, recipe -> recipe.variant, RepairRecipe::new);

        @Override
        public MapCodec<RepairRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RepairRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
