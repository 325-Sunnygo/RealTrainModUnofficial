package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.BiomeGenBase;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.Map;

/** 名前が変わった定数 (SRG 名 → 今の ID) */
final class LegacyConstants {
    private static final Map<String, String> BLOCKS = table("""
        field_150344_f oak_planks
        field_150345_g oak_sapling
        field_150358_i water
        field_150356_k lava
        field_150364_r oak_log
        field_150363_s acacia_log
        field_150362_t oak_leaves
        field_150361_u acacia_leaves
        field_150323_B note_block
        field_150324_C red_bed
        field_150318_D powered_rail
        field_150321_G cobweb
        field_150329_H short_grass
        field_150330_I dead_bush
        field_180384_M moving_piston
        field_150327_N dandelion
        field_150328_O poppy
        field_150334_T smooth_stone_slab
        field_150336_V bricks
        field_150470_am furnace
        field_150472_an oak_sign
        field_150446_ar cobblestone_stairs
        field_150444_as oak_wall_sign
        field_150452_aw oak_pressure_plate
        field_150439_ay redstone_ore
        field_150437_az redstone_torch
        field_150436_aH sugar_cane
        field_150428_aP jack_o_lantern
        field_150413_aR repeater
        field_150416_aS repeater
        field_150415_aT oak_trapdoor
        field_150418_aU infested_stone
        field_150417_aV stone_bricks
        field_150392_bi lily_pad
        field_150385_bj nether_bricks
        field_150374_bv redstone_lamp
        field_150373_bw oak_slab
        field_150376_bx oak_slab
        field_150471_bO oak_button
        field_150465_bP skeleton_skull
        field_150441_bU comparator
        field_150455_bV comparator
        field_180402_cm daylight_detector
        field_150449_bY nether_quartz_ore
        field_150398_cm sunflower
        field_180393_cK white_banner
        field_180394_cL white_wall_banner
        field_180388_cO red_sandstone_slab
        field_180389_cP red_sandstone_slab
        field_185770_cW purpur_slab
        field_185772_cY end_stone_bricks
        field_185774_da dirt_path
        field_189877_df magma_block
        field_189879_dh red_nether_bricks
        field_190985_dt light_gray_shulker_box
        field_192435_dJ light_gray_glazed_terracotta
        field_192443_dR white_concrete
        field_192444_dS white_concrete_powder
        field_150396_be oak_fence_gate
        field_150466_ao oak_door
        """);

    private static final Map<String, String> ITEMS = table("""
        field_151155_ap oak_sign
        field_179570_aq oak_door
        field_179569_ar spruce_door
        field_179568_as birch_door
        field_179567_at jungle_door
        field_179572_au acacia_door
        field_179571_av dark_oak_door
        field_151139_aw iron_door
        field_151135_aq oak_door
        field_151120_aE sugar_cane
        field_151115_aP cod
        field_179566_aV cooked_cod
        field_151101_aQ cooked_cod
        field_151100_aR ink_sac
        field_151105_aU cake
        field_151104_aV red_bed
        field_151107_aW repeater
        field_151067_bt brewing_stand
        field_151066_bu cauldron
        field_151063_bx pig_spawn_egg
        field_151162_bE flower_pot
        field_151144_bL skeleton_skull
        field_151152_bP firework_rocket
        field_151154_bQ firework_star
        field_151132_bS comparator
        field_151130_bT nether_brick
        field_151096_cd music_disc_13
        field_151093_ce music_disc_cat
        field_151094_cf music_disc_blocks
        field_151091_cg music_disc_chirp
        field_151092_ch music_disc_far
        field_151089_ci music_disc_mall
        field_151090_cj music_disc_mellohi
        field_151087_ck music_disc_stal
        field_151088_cl music_disc_strad
        field_151085_cm music_disc_ward
        field_151086_cn music_disc_11
        field_151084_co music_disc_wait
        field_179564_cE white_banner
        """);

    private static final Map<String, String> ENCHANTMENTS = table("""
        field_180310_c protection
        field_180309_e feather_falling
        field_185304_p looting
        field_185305_q efficiency
        field_185308_t fortune
        field_185309_u power
        field_185310_v punch
        field_185311_w flame
        field_185312_x infinity
        field_151370_z luck_of_the_sea
        field_151369_A lure
        """);

    private static final Map<String, String> TABS = table("""
        field_78030_b building_blocks
        field_78031_c functional_blocks
        field_78028_d redstone_blocks
        field_78029_e tools_and_utilities
        field_78026_f tools_and_utilities
        field_78027_g search
        field_78039_h food_and_drinks
        field_78040_i tools_and_utilities
        field_78037_j combat
        field_78038_k food_and_drinks
        field_78035_l ingredients
        field_192395_m hotbar
        field_78036_m inventory
        """);

    private LegacyConstants() {
    }

    private static Map<String, String> table(String text) {
        Map<String, String> map = new HashMap<>();
        for (String line : text.split("\n")) {
            int space = line.indexOf(' ');
            map.put(line.substring(0, space), line.substring(space + 1));
        }
        return map;
    }

    /** 無ければ null */
    static Object find(Class<?> owner, String name) {
        if (owner == Blocks.class) {
            return BLOCKS.containsKey(name) ? BuiltInRegistries.BLOCK.get(id(BLOCKS, name)) : null;
        }
        if (owner == Items.class) {
            return ITEMS.containsKey(name) ? BuiltInRegistries.ITEM.get(id(ITEMS, name)) : null;
        }
        if (owner == Enchantments.class) {
            return ENCHANTMENTS.containsKey(name) ? ResourceKey.create(Registries.ENCHANTMENT, id(ENCHANTMENTS, name)) : null;
        }
        if (owner == net.minecraft.world.item.enchantment.Enchantment.class) {
            String old = LegacyGearMembers.EnchantmentStatics.NAMES.get(name);
            return old == null ? null : LegacyMobMembers.EnchantmentStatics.func_180305_b(old);
        }
        if (owner == net.minecraft.world.level.material.MapColor.class && name.startsWith("field_")) {
            int index = java.util.Arrays.asList(LegacyKindMembers.MapColorStatics.FIELDS).indexOf(name.substring(6));
            return index < 0 ? null : net.minecraft.world.level.material.MapColor.byId(index);
        }
        if (owner == CreativeModeTab.class) {
            return TABS.containsKey(name) ? BuiltInRegistries.CREATIVE_MODE_TAB.get(id(TABS, name)) : null;
        }
        if (owner == net.minecraft.world.effect.MobEffect.class && name.startsWith("field_")) {
            LegacyMember effect = LegacyMembers.find(net.minecraft.world.effect.MobEffects.class, true, name, false);
            return effect == null ? null : effect.get(null);
        }
        var biome = owner == Biomes.class || owner == BiomeGenBase.class ? BiomeGenBase.field(name) : null;
        return biome == null || owner == Biomes.class ? biome : LegacyWorldMembers.OfBiome.registry().get(biome);
    }

    private static ResourceLocation id(Map<String, String> table, String name) {
        return ResourceLocation.withDefaultNamespace(table.get(name));
    }
}
