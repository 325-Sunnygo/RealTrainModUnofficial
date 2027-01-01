package com.portofino.realtrainmodunofficial.script;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SpongeBlock;
import net.minecraft.world.level.block.WetSpongeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Set;
import java.util.function.Predicate;

/** 旧バニラのクラスのうち、今は専用のクラスが無い物。中身で見分ける */
final class LegacyKinds {
    private LegacyKinds() {
    }

    static void register() {
        block("BlockColored", b -> path(b).matches("(?!.*(glazed|powder)).+_(wool|terracotta|concrete)"));
        block("BlockDirt", b -> b == Blocks.DIRT || b == Blocks.COARSE_DIRT || b == Blocks.PODZOL);
        block("BlockStone", b -> path(b).matches("stone|(polished_)?(granite|diorite|andesite)"));
        block("BlockQuartz", b -> path(b).matches("quartz_block|chiseled_quartz_block|quartz_pillar"));
        block("BlockPrismarine", b -> path(b).matches("prismarine|prismarine_bricks|dark_prismarine"));
        block("BlockGravel", b -> b == Blocks.GRAVEL);
        block("BlockSand", b -> b == Blocks.SAND || b == Blocks.RED_SAND);
        block("BlockSandStone", b -> path(b).matches("(cut_|chiseled_|smooth_)?sandstone"));
        block("BlockRedSandstone", b -> path(b).matches("(cut_|chiseled_|smooth_)?red_sandstone"));
        block("BlockStoneBrick", b -> path(b).matches("(mossy_|cracked_|chiseled_)?stone_bricks"));
        block("BlockOre", b -> path(b).endsWith("_ore") && !path(b).contains("redstone"));
        block("BlockPlanks", b -> b.defaultBlockState().is(BlockTags.PLANKS));
        block("BlockWood", b -> b.defaultBlockState().is(BlockTags.PLANKS));
        block("BlockLog", b -> b.defaultBlockState().is(BlockTags.LOGS));
        block("BlockOldLog", b -> b.defaultBlockState().is(BlockTags.LOGS) && !newWood(b));
        block("BlockNewLog", b -> b.defaultBlockState().is(BlockTags.LOGS) && newWood(b));
        block("BlockOldLeaf", b -> b instanceof LeavesBlock && !newWood(b));
        block("BlockNewLeaf", b -> b instanceof LeavesBlock && newWood(b));
        block("BlockWoodSlab", b -> b.defaultBlockState().is(BlockTags.WOODEN_SLABS));
        block("BlockStoneSlab", b -> b instanceof SlabBlock && !b.defaultBlockState().is(BlockTags.WOODEN_SLABS) && !path(b).contains("red_sandstone"));
        block("BlockStoneSlabNew", b -> b == Blocks.RED_SANDSTONE_SLAB);
        block("BlockSponge", b -> b instanceof SpongeBlock || b instanceof WetSpongeBlock);
        block("BlockGlass", b -> b == Blocks.GLASS);

        item("ItemAppleGold", i -> i == Items.GOLDEN_APPLE || i == Items.ENCHANTED_GOLDEN_APPLE);
        item("ItemDye", i -> i instanceof DyeItem || i == Items.BONE_MEAL || i == Items.INK_SAC || i == Items.LAPIS_LAZULI || i == Items.COCOA_BEANS);
        item("ItemSkull", i -> i instanceof BlockItem block && block.getBlock() instanceof AbstractSkullBlock);
        item("ItemSimpleFoiled", i -> i == Items.NETHER_STAR || i == Items.EXPERIENCE_BOTTLE);
        item("ItemFood", i -> i.components().has(DataComponents.FOOD));
        item("ItemSoup", i -> i == Items.MUSHROOM_STEW || i == Items.RABBIT_STEW || i == Items.BEETROOT_SOUP);
        item("ItemCoal", i -> i == Items.COAL || i == Items.CHARCOAL);
        item("ItemFishFood", i -> Set.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.COOKED_COD, Items.COOKED_SALMON).contains(i));
        item("ItemCloth", i -> i instanceof BlockItem && BuiltInRegistries.ITEM.getKey(i).getPath().matches(".+_(wool|carpet|terracotta|stained_glass|stained_glass_pane|concrete)"));
        item("ItemColored", i -> i instanceof BlockItem block && (block.getBlock() == Blocks.VINE || block.getBlock() == Blocks.SHORT_GRASS || block.getBlock() == Blocks.FERN));
        item("ItemLeaves", i -> i instanceof BlockItem block && block.getBlock() instanceof LeavesBlock);
        item("ItemSlab", i -> i instanceof BlockItem block && block.getBlock() instanceof SlabBlock);

        kind("entity.boss.IBossDisplayData", LivingEntity.class, e -> e instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon || e instanceof net.minecraft.world.entity.boss.wither.WitherBoss);
        kind("tileentity.TileEntityFlowerPot", BlockEntity.class, t -> t.getBlockState().getBlock() instanceof FlowerPotBlock);
        kind("tileentity.TileEntityNote", BlockEntity.class, t -> t.getBlockState().getBlock() instanceof NoteBlock);
        kind("util.ITickable", BlockEntity.class, LegacyKinds::ticks);
        kind("client.player.inventory.LocalBlockIntercommunication", net.minecraft.world.MenuProvider.class, t -> true);
    }

    private static <T extends BlockEntity> boolean ticks(T tile) {
        @SuppressWarnings("unchecked")
        var type = (net.minecraft.world.level.block.entity.BlockEntityType<T>) tile.getType();
        return tile.getLevel() != null && tile.getBlockState().getTicker(tile.getLevel(), type) != null;
    }

    private static String path(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static boolean newWood(Block block) {
        return path(block).contains("acacia") || path(block).contains("dark_oak");
    }

    private static void block(String name, Predicate<Block> test) {
        kind("block." + name, Block.class, test);
    }

    private static void item(String name, Predicate<Item> test) {
        kind("item." + name, Item.class, test);
    }

    private static <T> void kind(String name, Class<T> type, Predicate<T> test) {
        LegacyTileType.kind("net.minecraft." + name, type, test);
    }
}
