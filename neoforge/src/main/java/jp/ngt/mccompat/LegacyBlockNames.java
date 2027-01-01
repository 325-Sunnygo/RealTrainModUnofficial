package jp.ngt.mccompat;

import jp.ngt.rtm.block.BlockInstalled;
import jp.ngt.rtm.rail.BlockLargeRailCore;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** 旧ブロック名との対応 */
public final class LegacyBlockNames {
    private static final String RTMU = "realtrainmodunofficial";
    private static final Set<String> OWN_MODS = Set.of("rtm", "mcte", "ngtlib", "arse", "artpe", "appleextended", "applelib");
    /** 番号順 */
    private static final String[] VANILLA = ("air stone grass dirt cobblestone planks sapling bedrock flowing_water water flowing_lava lava sand gravel gold_ore iron_ore "
        + "coal_ore log leaves sponge glass lapis_ore lapis_block dispenser sandstone noteblock bed golden_rail detector_rail sticky_piston web tallgrass "
        + "deadbush piston piston_head wool piston_extension yellow_flower red_flower brown_mushroom red_mushroom gold_block iron_block double_stone_slab stone_slab "
        + "brick_block tnt bookshelf mossy_cobblestone obsidian torch fire mob_spawner oak_stairs chest redstone_wire diamond_ore diamond_block crafting_table wheat "
        + "farmland furnace lit_furnace standing_sign wooden_door ladder rail stone_stairs wall_sign lever stone_pressure_plate iron_door wooden_pressure_plate "
        + "redstone_ore lit_redstone_ore unlit_redstone_torch redstone_torch stone_button snow_layer ice snow cactus clay reeds jukebox fence pumpkin netherrack "
        + "soul_sand glowstone portal lit_pumpkin cake unpowered_repeater powered_repeater stained_glass trapdoor monster_egg stonebrick brown_mushroom_block "
        + "red_mushroom_block iron_bars glass_pane melon_block pumpkin_stem melon_stem vine fence_gate brick_stairs stone_brick_stairs mycelium waterlily nether_brick "
        + "nether_brick_fence nether_brick_stairs nether_wart enchanting_table brewing_stand cauldron end_portal end_portal_frame end_stone dragon_egg redstone_lamp "
        + "lit_redstone_lamp double_wooden_slab wooden_slab cocoa sandstone_stairs emerald_ore ender_chest tripwire_hook tripwire emerald_block spruce_stairs "
        + "birch_stairs jungle_stairs command_block beacon cobblestone_wall flower_pot carrots potatoes wooden_button skull anvil trapped_chest "
        + "light_weighted_pressure_plate heavy_weighted_pressure_plate unpowered_comparator powered_comparator daylight_detector redstone_block quartz_ore hopper "
        + "quartz_block quartz_stairs activator_rail dropper stained_hardened_clay stained_glass_pane leaves2 log2 acacia_stairs dark_oak_stairs slime barrier "
        + "iron_trapdoor prismarine sea_lantern hay_block carpet hardened_clay coal_block packed_ice double_plant standing_banner wall_banner "
        + "daylight_detector_inverted red_sandstone red_sandstone_stairs double_stone_slab2 stone_slab2 spruce_fence_gate birch_fence_gate jungle_fence_gate "
        + "dark_oak_fence_gate acacia_fence_gate spruce_fence birch_fence jungle_fence dark_oak_fence acacia_fence spruce_door birch_door jungle_door acacia_door "
        + "dark_oak_door end_rod chorus_plant chorus_flower purpur_block purpur_pillar purpur_stairs purpur_double_slab purpur_slab end_bricks beetroots grass_path "
        + "end_gateway repeating_command_block chain_command_block frosted_ice magma nether_wart_block red_nether_brick bone_block structure_void observer "
        + "white_shulker_box orange_shulker_box magenta_shulker_box light_blue_shulker_box yellow_shulker_box lime_shulker_box pink_shulker_box gray_shulker_box "
        + "silver_shulker_box cyan_shulker_box purple_shulker_box blue_shulker_box brown_shulker_box green_shulker_box red_shulker_box black_shulker_box "
        + "white_glazed_terracotta orange_glazed_terracotta magenta_glazed_terracotta light_blue_glazed_terracotta yellow_glazed_terracotta lime_glazed_terracotta "
        + "pink_glazed_terracotta gray_glazed_terracotta silver_glazed_terracotta cyan_glazed_terracotta purple_glazed_terracotta blue_glazed_terracotta "
        + "brown_glazed_terracotta green_glazed_terracotta red_glazed_terracotta black_glazed_terracotta concrete concrete_powder - - structure_block").split(" ");
    private static final Map<String, Integer> IDS = new HashMap<>();
    /** 本家の登録名=RTMU の登録名 (同じ物は 1 つ) */
    private static final String[] RTM = ("marker markerSwitch=marker_switch markerStraight=marker_straight markerVoid=marker_void fluorescent ironPillar=iron_pillar "
        + "insulator signal crossing Variable=variable linePole=line_pole connector powerUnit=power_unit signal_converter railroadSign=railroad_sign turnstile point "
        + "rsWire=rs_wire signboard trainWorkBench=train_workbench ticketVendor=ticket_vendor mirror mirror_cube station_core moving_machine light_block speaker "
        + "fireBrick=fire_brick hotStoveBrick=hot_stove_brick pipe slot furnaceFire=furnace_fire exhaustGas=exhaust_gas pigIron_L=pig_iron_l steel_L=steel_l slag "
        + "converterCore=converter_core converterBase=converter_base steelSlab=steel_slab brickSlab=brick_slab brickDoubleSlab=brick_double_slab "
        + "steelMaterial=steel_material scaffold scaffold_stairs framework paint flag effect plant_ornament LRBase=large_rail_base LRCore=large_rail_normal_core "
        + "LRSBase=large_rail_switch_base LRSCore=large_rail_switch_core LRLBase=large_rail_slope_base LRLCore=large_rail_slope_core turntable_core mechanism decoration").split(" ");
    private static final Map<String, String> OWN = new HashMap<>();
    private static final Map<Block, String> OWN_NAMES = new IdentityHashMap<>();
    private static final Map<String, String> MODERN_RAILS = Map.of("large_rail_base", "large_rail_base", "large_rail_core", "large_rail_normal_core",
        "large_rail_switch_base", "large_rail_switch_base", "large_rail_switch_core", "large_rail_switch_core",
        "large_rail_slope_base", "large_rail_slope_base", "large_rail_slope_core", "large_rail_slope_core", "rrs", "railroad_sign", "marker_slope", "marker");

    static {
        for (int i = 0; i < VANILLA.length; i++) IDS.put(VANILLA[i], i);
        for (String entry : RTM) {
            int split = entry.indexOf('=');
            String legacy = split < 0 ? entry : entry.substring(0, split), path = split < 0 ? entry : entry.substring(split + 1);
            OWN.put(key(legacy), path);
            BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(RTMU, path)).ifPresent(block -> OWN_NAMES.put(block, "RTM:" + legacy));
        }
        MODERN_RAILS.forEach((legacy, path) -> OWN.put(key(legacy), path));
    }

    private LegacyBlockNames() {
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT).replace("_", "");
    }

    /** 番号。無ければ -1 */
    public static int id(String name) {
        return IDS.getOrDefault(name.startsWith("minecraft:") ? name.substring(10) : name, -1);
    }

    /** 番号 0-255 の名前。無ければ null */
    static String vanilla(int id) {
        return id < VANILLA.length && !VANILLA[id].equals("-") ? "minecraft:" + VANILLA[id] : null;
    }

    /** RTM 系の名前か */
    public static boolean isOwn(String name) {
        int split = name.indexOf(':');
        return split > 0 && OWN_MODS.contains(name.substring(0, split).toLowerCase(Locale.ROOT));
    }

    private static Block own(String name) {
        String path = name.substring(name.lastIndexOf(':') + 1);
        // 末尾の番号は古いレールの見た目
        String target = OWN.getOrDefault(key(path), OWN.getOrDefault(key(path.replaceFirst("[_.]?[0-9]+$", "")), path.toLowerCase(Locale.ROOT)));
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryBuild(RTMU, target)).orElse(null);
    }

    /** 無ければ null */
    public static Block block(String name) {
        if (isOwn(name)) return own(name);
        int id = id(name);
        if (id >= 0) return LegacyBlockIds.block(id);
        ResourceLocation key = ResourceLocation.tryParse(name);
        return key == null ? null : BuiltInRegistries.BLOCK.getOptional(key).orElse(null);
    }

    /** 無ければ null */
    public static BlockState state(String name, int meta) {
        if (isOwn(name)) {
            if (meta == 1 && key(name).endsWith(":trainworkbench")) name = "rtm:rail_workbench";
            Block block = own(name);
            return block == null ? null : ownState(block, meta);
        }
        int id = id(name);
        return id < 0 ? null : LegacyBlockIds.state(id, meta);
    }

    /** 本家での名前 */
    public static String name(Block block) {
        String own = OWN_NAMES.get(block);
        if (own != null) return own;
        int id = LegacyBlockIds.id(block);
        return id < VANILLA.length ? "minecraft:" + VANILLA[id] : BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    private static boolean isOwn(Block block) {
        return RTMU.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace());
    }

    /** RTM のブロックの、メタ値になる値 */
    private static Property<?> metaProperty(Block block) {
        for (Property<?> property : block.defaultBlockState().getProperties()) {
            if (property instanceof IntegerProperty || property instanceof DirectionProperty || property == BlockLargeRailCore.SECTIONED) return property;
        }
        return null;
    }

    /** RTM のブロックでなければ null */
    public static BlockState ownState(Block block, int meta) {
        if (!isOwn(block)) return null;
        BlockState state = block.defaultBlockState();
        if (block instanceof SlabBlock) return meta < 8 || state.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE ? state : state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
        Property<?> property = metaProperty(block);
        if (property instanceof IntegerProperty number) return number.getPossibleValues().contains(meta) ? state.setValue(number, meta) : state;
        if (property instanceof DirectionProperty facing) {
            Direction side = Direction.from3DDataValue(meta & 7);
            return meta < 6 && facing.getPossibleValues().contains(side) ? state.setValue(facing, side) : state;
        }
        return property == null ? state : state.setValue(BlockLargeRailCore.SECTIONED, meta == 1);
    }

    /** RTM のブロックでなければ -1 */
    public static int ownMeta(BlockState state) {
        Block block = state.getBlock();
        if (!isOwn(block)) return -1;
        if (block instanceof SlabBlock) return state.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.TOP ? 8 : 0;
        Property<?> property = metaProperty(block);
        if (property instanceof IntegerProperty number) return state.getValue(number);
        if (property instanceof DirectionProperty facing) return state.getValue(facing).get3DDataValue();
        return property != null && state.getValue(BlockLargeRailCore.SECTIONED) ? 1 : 0;
    }

    /** スクリプトから見える BlockState */
    public static BlockState view(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return BlockInstalled.view(level, pos, level.getBlockState(pos));
    }

    /** 置く。設置物の型なら設置物になる */
    public static boolean place(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, int flags) {
        return state.getBlock() instanceof BlockInstalled ? BlockInstalled.place(level, pos, state, flags) : level.setBlock(pos, state, flags);
    }
}
