package jp.ngt.mccompat.client;

import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 旧い絵の名前 (1.7.10: grass_top、1.12.2: blocks/grass_top) */
public final class LegacySprites {
    /** {旧い形, 今の形}。* は色や木の名前 */
    private static final String[][] FAMILIES = {{"planks_*", "*_planks"}, {"log_*_top", "*_log_top"}, {"log_*", "*_log"}, {"leaves_*", "*_leaves"}, {"sapling_*", "*_sapling"},
        {"wool_colored_*", "*_wool"}, {"hardened_clay_stained_*", "*_terracotta"}, {"concrete_powder_*", "*_concrete_powder"}, {"concrete_*", "*_concrete"},
        {"glazed_terracotta_*", "*_glazed_terracotta"}, {"glass_pane_top_*", "*_stained_glass_pane_top"}, {"glass_*", "*_stained_glass"}, {"shulker_top_*", "*_shulker_box"},
        {"door_*_upper", "*_door_top"}, {"door_*_lower", "*_door_bottom"}, {"ice_*", "*_ice"}, {"stone_*_smooth", "polished_*"}, {"flower_tulip_*", "*_tulip"}, {"flower_*", "*"},
        {"mushroom_block_skin_*", "*_mushroom_block"}, {"mushroom_*", "*_mushroom"}};
    private static final Map<String, String> NAMES = new HashMap<>();
    /** アトラスを読み直すと実体が変わるので名前だけ覚える */
    private static final Map<String, ResourceLocation> FOUND = new ConcurrentHashMap<>();

    static {
        for (String line : """
            grass_top grass_block_top
            grass_side grass_block_side
            grass_side_overlay grass_block_side_overlay
            grass_side_snowed grass_block_snow
            stonebrick stone_bricks
            stonebrick_mossy mossy_stone_bricks
            stonebrick_cracked cracked_stone_bricks
            stonebrick_carved chiseled_stone_bricks
            cobblestone_mossy mossy_cobblestone
            brick bricks
            nether_brick nether_bricks
            red_nether_brick red_nether_bricks
            end_bricks end_stone_bricks
            hardened_clay terracotta
            stone_granite granite
            stone_diorite diorite
            stone_andesite andesite
            stone_slab_top smooth_stone
            stone_slab_side smooth_stone_slab_side
            sandstone_normal sandstone
            sandstone_carved chiseled_sandstone
            sandstone_smooth cut_sandstone
            red_sandstone_normal red_sandstone
            red_sandstone_carved chiseled_red_sandstone
            red_sandstone_smooth cut_red_sandstone
            quartz_block_lines quartz_pillar
            quartz_block_lines_top quartz_pillar_top
            quartz_block_chiseled chiseled_quartz_block
            quartz_block_chiseled_top chiseled_quartz_block_top
            quartz_ore nether_quartz_ore
            dirt_podzol_top podzol_top
            dirt_podzol_side podzol_side
            grass_path_top dirt_path_top
            grass_path_side dirt_path_side
            farmland_dry farmland
            farmland_wet farmland_moist
            tallgrass short_grass
            deadbush dead_bush
            waterlily lily_pad
            reeds sugar_cane
            web cobweb
            noteblock note_block
            mob_spawner spawner
            slime slime_block
            portal nether_portal
            trapdoor oak_trapdoor
            trip_wire tripwire
            trip_wire_source tripwire_hook
            torch_on torch
            redstone_torch_on redstone_torch
            redstone_lamp_off redstone_lamp
            repeater_off repeater
            comparator_off comparator
            furnace_front_off furnace_front
            dispenser_front_horizontal dispenser_front
            dropper_front_horizontal dropper_front
            piston_top_normal piston_top
            rail_normal rail
            rail_normal_turned rail_corner
            rail_golden powered_rail
            rail_golden_powered powered_rail_on
            rail_detector detector_rail
            rail_detector_powered detector_rail_on
            rail_activator activator_rail
            rail_activator_powered activator_rail_on
            pumpkin_face_off carved_pumpkin
            pumpkin_face_on jack_o_lantern
            prismarine_dark dark_prismarine
            prismarine_rough prismarine
            sponge_wet wet_sponge
            anvil_base anvil
            anvil_top_damaged_0 anvil_top
            itemframe_background item_frame
            flower_rose poppy
            flower_dandelion dandelion
            flower_houstonia azure_bluet
            """.split("\n")) {
            String[] part = line.split(" ");
            NAMES.put(part[0], part[1]);
        }
    }

    private LegacySprites() {
    }

    /** 無ければ紫と黒の絵 */
    public static TextureAtlasSprite find(TextureAtlas atlas, String name) {
        ResourceLocation known = FOUND.get(name);
        if (known != null) {
            return atlas.getSprite(known);
        }
        int colon = name.indexOf(':');
        String space = colon < 0 ? "minecraft" : name.substring(0, colon).toLowerCase(Locale.ROOT);
        String path = name.substring(colon + 1).toLowerCase(Locale.ROOT).replaceFirst("^blocks/", "block/").replaceFirst("^items/", "item/");
        if (path.indexOf('/') < 0) {
            path = "block/" + path;
        }
        int slash = path.lastIndexOf('/') + 1;
        ResourceLocation id = ResourceLocation.tryBuild(space, path);
        if (id == null) {
            id = MissingTextureAtlasSprite.getLocation();
        } else if (missing(atlas, id) && "minecraft".equals(space)) {
            id = id.withPath(path.substring(0, slash) + rename(path.substring(slash)));
        }
        FOUND.put(name, id);
        return atlas.getSprite(id);
    }

    private static boolean missing(TextureAtlas atlas, ResourceLocation id) {
        return atlas.getSprite(id).contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    public static String rename(String name) {
        String direct = NAMES.get(name);
        if (direct != null) {
            return direct;
        }
        for (String[] family : FAMILIES) {
            int star = family[0].indexOf('*');
            String head = family[0].substring(0, star);
            String tail = family[0].substring(star + 1);
            if (name.length() > head.length() + tail.length() && name.startsWith(head) && name.endsWith(tail)) {
                String kind = name.substring(head.length(), name.length() - tail.length());
                return family[1].replace("*", switch (kind) {
                    case "silver" -> "light_gray";
                    case "big_oak" -> "dark_oak";
                    case "wood" -> "oak";
                    default -> kind;
                });
            }
        }
        return name;
    }
}
