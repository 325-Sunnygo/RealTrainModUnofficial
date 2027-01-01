package com.portofino.realtrainmodunofficial.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 5x5 の並び */
public record WorkBenchPattern(int width, int height, NonNullList<Ingredient> ingredients) {

    public static final int MAX_WIDTH = 5;
    public static final int MAX_HEIGHT = 5;

    /** {"item": …, "variant": …} は弾薬などの種類まで見る */
    private static final Codec<Ingredient> VARIANT = RecordCodecBuilder.create(instance -> instance.group(
        net.minecraft.core.registries.BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(ingredient -> ingredient.getItems()[0].getItem()),
        Codec.INT.fieldOf("variant").forGetter(ingredient -> variant(ingredient.getItems()[0]))
    ).apply(instance, (item, variant) -> {
        ItemStack stack = new ItemStack(item);
        stack.set(com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents.ITEM_VARIANT.get(), variant);
        return Ingredient.of(stack);
    }));
    private static final Codec<Ingredient> KEY = Codec.withAlternative(VARIANT, Ingredient.CODEC_NONEMPTY);

    private static Integer variant(ItemStack stack) {
        return stack.get(com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents.ITEM_VARIANT.get());
    }

    private static boolean test(Ingredient ingredient, ItemStack stack) {
        if (!ingredient.test(stack)) {
            return false;
        }
        Integer wanted = ingredient.isEmpty() ? null : variant(ingredient.getItems()[0]);
        return wanted == null || wanted.equals(variant(stack));
    }

    private record Raw(List<String> pattern, Map<String, Ingredient> key) {
        private static final MapCodec<Raw> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                Codec.STRING.listOf().fieldOf("pattern").forGetter(Raw::pattern),
                Codec.unboundedMap(
                        Codec.STRING.comapFlatMap(
                            s -> s.length() != 1
                                ? DataResult.error(() -> "Invalid key entry: '" + s + "' is not a single character")
                                : DataResult.success(s),
                            s -> s),
                        KEY)
                    .fieldOf("key").forGetter(Raw::key)
            ).apply(instance, Raw::new));
    }

    public static final MapCodec<WorkBenchPattern> MAP_CODEC =
        Raw.MAP_CODEC.flatXmap(WorkBenchPattern::unpack, WorkBenchPattern::pack);

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkBenchPattern> STREAM_CODEC =
        StreamCodec.of(WorkBenchPattern::toNetwork, WorkBenchPattern::fromNetwork);

    private static DataResult<WorkBenchPattern> unpack(Raw raw) {
        List<String> rows = raw.pattern();
        if (rows.isEmpty()) {
            return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
        }
        if (rows.size() > MAX_HEIGHT) {
            return DataResult.error(() -> "Invalid pattern: too many rows, " + MAX_HEIGHT + " is maximum");
        }
        int width = rows.get(0).length();
        for (String row : rows) {
            if (row.length() > MAX_WIDTH) {
                return DataResult.error(() -> "Invalid pattern: too many columns, " + MAX_WIDTH + " is maximum");
            }
            if (row.length() != width) {
                return DataResult.error(() -> "Invalid pattern: each row must be the same width");
            }
        }
        rows = trim(rows);
        width = rows.get(0).length();
        int height = rows.size();
        NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
        for (int y = 0; y < height; ++y) {
            String row = rows.get(y);
            for (int x = 0; x < width; ++x) {
                char c = row.charAt(x);
                if (c == ' ') {
                    continue;
                }
                Ingredient ingredient = raw.key().get(String.valueOf(c));
                if (ingredient == null) {
                    return DataResult.error(() -> "Pattern references symbol '" + c + "' but it's not defined in the key");
                }
                ingredients.set(x + y * width, ingredient);
            }
        }
        return DataResult.success(new WorkBenchPattern(width, height, ingredients));
    }

    /** 外側の空白を除く。置いた側も空白を除いて渡される */
    private static List<String> trim(List<String> rows) {
        int top = 0, bottom = rows.size(), left = rows.get(0).length(), right = 0;
        while (top < bottom - 1 && rows.get(top).isBlank()) {
            top++;
        }
        while (bottom > top + 1 && rows.get(bottom - 1).isBlank()) {
            bottom--;
        }
        for (String row : rows) {
            left = Math.min(left, row.length() - row.stripLeading().length());
            right = Math.max(right, row.stripTrailing().length());
        }
        List<String> out = new ArrayList<>();
        for (String row : rows.subList(top, bottom)) {
            out.add(row.substring(left, right));
        }
        return out;
    }

    private static DataResult<Raw> pack(WorkBenchPattern pattern) {
        return DataResult.error(() -> "WorkBenchPattern の書き出しには未対応");
    }

    public boolean matches(CraftingInput input) {
        if (input.width() < this.width || input.height() < this.height) {
            return false;
        }
        for (int x = 0; x <= input.width() - this.width; ++x) {
            for (int y = 0; y <= input.height() - this.height; ++y) {
                if (this.matchesAt(input, x, y, true) || this.matchesAt(input, x, y, false)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean matchesAt(CraftingInput input, int offsetX, int offsetY, boolean mirrored) {
        for (int x = 0; x < input.width(); ++x) {
            for (int y = 0; y < input.height(); ++y) {
                int px = x - offsetX;
                int py = y - offsetY;
                Ingredient ingredient = Ingredient.EMPTY;
                if (px >= 0 && py >= 0 && px < this.width && py < this.height) {
                    int index = mirrored ? (this.width - px - 1) + py * this.width : px + py * this.width;
                    ingredient = this.ingredients.get(index);
                }
                if (!test(ingredient, input.getItem(x, y))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void toNetwork(RegistryFriendlyByteBuf buf, WorkBenchPattern pattern) {
        buf.writeVarInt(pattern.width);
        buf.writeVarInt(pattern.height);
        for (Ingredient ingredient : pattern.ingredients) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    private static WorkBenchPattern fromNetwork(RegistryFriendlyByteBuf buf) {
        int width = buf.readVarInt();
        int height = buf.readVarInt();
        NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
        ingredients.replaceAll(ignored -> Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        return new WorkBenchPattern(width, height, ingredients);
    }

    public List<Ingredient> nonEmptyIngredients() {
        List<Ingredient> out = new ArrayList<>();
        for (Ingredient ingredient : this.ingredients) {
            if (!ingredient.isEmpty()) {
                out.add(ingredient);
            }
        }
        return out;
    }

    public Optional<Ingredient> at(int x, int y) {
        if (x < 0 || y < 0 || x >= this.width || y >= this.height) {
            return Optional.empty();
        }
        return Optional.of(this.ingredients.get(x + y * this.width));
    }
}
