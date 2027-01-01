package jp.ngt.mccompat.forge;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 旧 OreDictionary。今のタグ (c:ingots/iron など) で答える */
@SuppressWarnings("unused")
public final class OreDictionary {
    public static final int WILDCARD_VALUE = Short.MAX_VALUE;
    private static final String[][] GROUPS = {{"ingot", "ingots"}, {"nugget", "nuggets"}, {"ore", "ores"}, {"block", "storage_blocks"}, {"gem", "gems"}, {"dust", "dusts"}, {"dye", "dyes"}};

    private OreDictionary() {
    }

    /** ingotIron → c:ingots/iron */
    private static TagKey<Item> tag(String name) {
        for (String[] group : GROUPS) {
            if (name.startsWith(group[0]) && name.length() > group[0].length() && Character.isUpperCase(name.charAt(group[0].length()))) {
                return common(group[1] + "/" + snake(name.substring(group[0].length())));
            }
        }
        return switch (name) {
            case "plankWood" -> minecraft("planks");
            case "logWood" -> minecraft("logs");
            case "slabWood" -> minecraft("wooden_slabs");
            case "stairWood" -> minecraft("wooden_stairs");
            case "treeSapling" -> minecraft("saplings");
            case "treeLeaves" -> minecraft("leaves");
            case "stickWood" -> common("rods/wooden");
            case "cobblestone" -> common("cobblestones");
            case "blockGlass" -> common("glass_blocks");
            case "paneGlass" -> common("glass_panes");
            default -> common(snake(name));
        };
    }

    private static String snake(String name) {
        return name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    private static TagKey<Item> minecraft(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.withDefaultNamespace(path));
    }

    public static List<ItemStack> getOres(String name) {
        List<ItemStack> result = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(tag(name)).forEach(item -> result.add(new ItemStack(item)));
        return result;
    }

    public static boolean doesOreNameExist(String name) {
        return !getOres(name).isEmpty();
    }

    /** target が input を満たすか */
    public static boolean itemMatches(ItemStack target, ItemStack input, boolean strict) {
        return target != null && input != null && ItemStack.isSameItem(target, input);
    }
}
