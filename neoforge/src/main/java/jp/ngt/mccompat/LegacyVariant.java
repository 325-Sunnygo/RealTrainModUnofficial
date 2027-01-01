package jp.ngt.mccompat;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 1.12.2 の BlockPlanks.EnumType など。同じ種類の物はいつも同じ 1 つ */
@SuppressWarnings("unused")
public final class LegacyVariant {
    /** 型 番号から引く SRG 名 ブロックの番号 定数名=名前/翻訳名/番号 (続きの番号と同じ名前は省く) */
    private static final String TABLE = """
        BlockPlanks$EnumType func_176837_a 5 OAK,SPRUCE,BIRCH,JUNGLE,ACACIA,DARK_OAK=dark_oak/big_oak
        BlockDirt$DirtType func_176924_a 3 DIRT=dirt/default,COARSE_DIRT=coarse_dirt/coarse,PODZOL
        BlockDoublePlant$EnumPlantType func_176938_a 175 SUNFLOWER,SYRINGA,GRASS=double_grass/grass,FERN=double_fern/fern,ROSE=double_rose/rose,PAEONIA
        BlockFlower$EnumFlowerColor - 38 YELLOW,RED
        BlockFlower$EnumFlowerType - 38 DANDELION=dandelion/dandelion/0,POPPY=poppy/poppy/0,BLUE_ORCHID=blue_orchid/blueOrchid,ALLIUM,HOUSTONIA,RED_TULIP=red_tulip/tulipRed,ORANGE_TULIP=orange_tulip/tulipOrange,WHITE_TULIP=white_tulip/tulipWhite,PINK_TULIP=pink_tulip/tulipPink,OXEYE_DAISY=oxeye_daisy/oxeyeDaisy
        BlockFlowerPot$EnumFlowerType - 140 EMPTY,POPPY=rose,BLUE_ORCHID,ALLIUM,HOUSTONIA,RED_TULIP,ORANGE_TULIP,WHITE_TULIP,PINK_TULIP,OXEYE_DAISY,DANDELION,OAK_SAPLING,SPRUCE_SAPLING,BIRCH_SAPLING,JUNGLE_SAPLING,ACACIA_SAPLING,DARK_OAK_SAPLING,MUSHROOM_RED,MUSHROOM_BROWN,DEAD_BUSH,FERN,CACTUS
        BlockHugeMushroom$EnumType func_176895_a 99 NORTH_WEST=north_west/north_west/1,NORTH,NORTH_EAST,WEST,CENTER,EAST,SOUTH_WEST,SOUTH,SOUTH_EAST,STEM,ALL_INSIDE=all_inside/all_inside/0,ALL_OUTSIDE=all_outside/all_outside/14,ALL_STEM
        BlockLever$EnumOrientation func_176853_a 69 DOWN_X,EAST,WEST,SOUTH,NORTH,UP_Z,UP_X,DOWN_Z
        BlockLog$EnumAxis - 17 X,Y,Z,NONE
        BlockPrismarine$EnumType func_176810_a 168 ROUGH=prismarine/rough,BRICKS=prismarine_bricks/bricks,DARK=dark_prismarine/dark
        BlockPurpurSlab$Variant - 205 DEFAULT
        BlockQuartz$EnumType func_176794_a 155 DEFAULT,CHISELED,LINES_Y,LINES_X,LINES_Z
        BlockRedSandstone$EnumType func_176825_a 179 DEFAULT=red_sandstone/default,CHISELED=chiseled_red_sandstone/chiseled,SMOOTH=smooth_red_sandstone/smooth
        BlockSand$EnumType func_176686_a 12 SAND=sand/default,RED_SAND=red_sand/red
        BlockSandStone$EnumType func_176673_a 24 DEFAULT=sandstone/default,CHISELED=chiseled_sandstone/chiseled,SMOOTH=smooth_sandstone/smooth
        BlockSilverfish$EnumType func_176879_a 97 STONE,COBBLESTONE=cobblestone/cobble,STONEBRICK=stone_brick/brick,MOSSY_STONEBRICK=mossy_brick/mossybrick,CRACKED_STONEBRICK=cracked_brick/crackedbrick,CHISELED_STONEBRICK=chiseled_brick/chiseledbrick
        BlockStone$EnumType func_176643_a 1 STONE,GRANITE,GRANITE_SMOOTH=smooth_granite/graniteSmooth,DIORITE,DIORITE_SMOOTH=smooth_diorite/dioriteSmooth,ANDESITE,ANDESITE_SMOOTH=smooth_andesite/andesiteSmooth
        BlockStoneBrick$EnumType func_176613_a 98 DEFAULT=stonebrick/default,MOSSY=mossy_stonebrick/mossy,CRACKED=cracked_stonebrick/cracked,CHISELED=chiseled_stonebrick/chiseled
        BlockStoneSlab$EnumType func_176625_a 44 STONE,SAND=sandstone/sand,WOOD=wood_old/wood,COBBLESTONE=cobblestone/cobble,BRICK,SMOOTHBRICK=stone_brick/smoothStoneBrick,NETHERBRICK=nether_brick/netherBrick,QUARTZ
        BlockStoneSlabNew$EnumType func_176916_a 182 RED_SANDSTONE
        BlockTallGrass$EnumType func_177045_a 31 DEAD_BUSH,GRASS=tall_grass,FERN
        BlockWall$EnumType func_176660_a 139 NORMAL=cobblestone/normal,MOSSY=mossy_cobblestone/mossy
        ItemFishFood$FishType func_150974_a 0 COD,SALMON,CLOWNFISH,PUFFERFISH
        """;
    private static final Map<String, List<LegacyVariant>> TYPES = new LinkedHashMap<>();
    private static final Map<String, String> BY_META = new LinkedHashMap<>();

    static {
        for (String line : TABLE.split("\n")) {
            String[] part = line.split(" ");
            List<LegacyVariant> made = new ArrayList<>();
            int meta = 0;
            for (String each : part[3].split(",")) {
                String[] name = each.split("=");
                String[] text = name.length > 1 ? name[1].split("/") : new String[]{name[0].toLowerCase(java.util.Locale.ROOT)};
                meta = text.length > 2 ? Integer.parseInt(text[2]) : meta;
                made.add(new LegacyVariant(part[0], name[0], text[0], text.length > 1 ? text[1] : text[0], meta++, Integer.parseInt(part[2]), made.size()));
            }
            TYPES.put(part[0], List.copyOf(made));
            BY_META.put(part[0], part[1]);
        }
    }

    private final String type, name, text, key;
    private final int meta, block, order;

    private LegacyVariant(String type, String name, String text, String key, int meta, int block, int order) {
        this.type = type;
        this.name = name;
        this.text = text;
        this.key = key;
        this.meta = meta;
        this.block = block;
        this.order = order;
    }

    public static Map<String, List<LegacyVariant>> types() { return TYPES; }

    /** 無ければ最初の物 */
    public static LegacyVariant byMeta(String type, int meta) {
        for (LegacyVariant each : TYPES.get(type)) if (each.meta == meta) return each;
        return TYPES.get(type).getFirst();
    }

    public static LegacyVariant byText(String type, String text) {
        for (LegacyVariant each : TYPES.get(type)) if (each.text.equals(text)) return each;
        throw new IllegalArgumentException(type + " " + text);
    }

    /** そのクラスだけの static な関数。無ければ null */
    public static Object call(String type, String srg, Object[] args) {
        if (srg.equals(BY_META.get(type))) return byMeta(type, ((Number) args[0]).intValue());
        return switch (srg) {
            case "values" -> TYPES.get(type).toArray(new LegacyVariant[0]);
            case "valueOf" -> TYPES.get(type).stream().filter(each -> each.name.equals(args[0])).findFirst().orElseThrow(() -> new IllegalArgumentException("No enum constant " + type + "." + args[0]));
            // ItemStack から魚の種類
            case "func_150978_a" -> {
                ItemStack stack = ItemStackCompat.unwrap(args[0]);
                yield byMeta(type, stack.is(Items.SALMON) || stack.is(Items.COOKED_SALMON) ? 1 : stack.is(Items.TROPICAL_FISH) ? 2 : stack.is(Items.PUFFERFISH) ? 3 : 0);
            }
            // レバー: 付いた面と向き
            case "func_176856_a" -> {
                Direction on = (Direction) args[0], facing = (Direction) args[1];
                yield byText(type, switch (on) {
                    case DOWN -> facing.getAxis() == Direction.Axis.X ? "down_x" : "down_z";
                    case UP -> facing.getAxis() == Direction.Axis.X ? "up_x" : "up_z";
                    default -> on.getSerializedName();
                });
            }
            case "func_176870_a" -> byText(type, ((Direction.Axis) args[0]).getSerializedName());
            case "func_176878_a" -> TYPES.get(type).stream().filter(each -> each.func_176883_d() == args[0]).findFirst().orElse(TYPES.get(type).getFirst());
            // 花: 色の中の番号、色の全部
            case "func_176967_a" -> byColor(type, args[0]).stream().filter(each -> each.meta == ((Number) args[1]).intValue()).findFirst().orElse(byColor(type, args[0]).getFirst());
            case "func_176966_a" -> byColor(type, args[0]).toArray(new LegacyVariant[0]);
            default -> null;
        };
    }

    private static List<LegacyVariant> byColor(String type, Object color) { return TYPES.get(type).stream().filter(each -> each.func_176964_a() == color).toList(); }

    /** そのクラスの static な関数の名前 */
    public static List<String> functions(String type) {
        List<String> result = new ArrayList<>(List.of("values", "valueOf"));
        if (!BY_META.get(type).equals("-")) result.add(BY_META.get(type));
        result.addAll(switch (type) {
            case "ItemFishFood$FishType" -> List.of("func_150978_a");
            case "BlockLever$EnumOrientation" -> List.of("func_176856_a");
            case "BlockLog$EnumAxis" -> List.of("func_176870_a");
            case "BlockSilverfish$EnumType" -> List.of("func_176878_a");
            case "BlockFlower$EnumFlowerType" -> List.of("func_176967_a", "func_176966_a");
            default -> List.<String>of();
        });
        return result;
    }

    public boolean is(String type) { return this.type.equals(type); }

    public String name() { return this.name; }
    public int ordinal() { return this.order; }
    public int compareTo(LegacyVariant other) { return this.order - other.order; }
    public String func_176610_l() { return this.text; }

    /** getMetadata */
    public int func_176839_a() { return this.meta; }
    public int func_176925_a() { return this.meta; }
    public int func_176936_a() { return this.meta; }
    public int func_176968_b() { return this.meta; }
    public int func_176896_a() { return this.meta; }
    public int func_176855_a() { return this.meta; }
    public int func_176807_a() { return this.meta; }
    public int func_176796_a() { return this.meta; }
    public int func_176827_a() { return this.meta; }
    public int func_176688_a() { return this.meta; }
    public int func_176675_a() { return this.meta; }
    public int func_176881_a() { return this.meta; }
    public int func_176642_a() { return this.meta; }
    public int func_176612_a() { return this.meta; }
    public int func_176624_a() { return this.meta; }
    public int func_176915_a() { return this.meta; }
    public int func_177044_a() { return this.meta; }
    public int func_176657_a() { return this.meta; }
    public int func_150976_a() { return this.meta; }

    /** getTranslationKey */
    public String func_176840_c() { return this.key; }
    public String func_176927_c() { return this.key; }
    public String func_176939_c() { return this.key; }
    public String func_176963_d() { return this.key; }
    public String func_176809_c() { return this.key; }
    public String func_176828_c() { return this.key; }
    public String func_176685_d() { return this.key; }
    public String func_176676_c() { return this.key; }
    public String func_176882_c() { return this.key; }
    public String func_176644_c() { return this.key; }
    public String func_176614_c() { return this.key; }
    public String func_176627_c() { return this.key; }
    public String func_176918_c() { return this.key; }
    public String func_176659_c() { return this.key; }
    public String func_150972_b() { return this.key; }

    /** getMapColor */
    private Object color() { return LegacyBlockIds.state(this.block, this.meta).getBlock().defaultMapColor(); }
    public Object func_181070_c() { return this.color(); }
    public Object func_181066_d() { return this.color(); }
    public Object func_176687_c() { return this.color(); }
    public Object func_181072_c() { return this.color(); }
    public Object func_181074_c() { return this.color(); }
    public Object func_181068_c() { return this.color(); }

    /** isNatural、砂ぼこりの色、レバーの面、虫食い石の見た目 */
    public boolean func_190912_e() { return !this.name.endsWith("_SMOOTH"); }
    public int func_189865_a() { return this.meta == 0 ? 0xFFDBD3A0 : 0xFFA95821; }
    public Direction func_176852_c() { Direction side = Direction.byName(this.text); return side != null ? side : this.text.startsWith("up") ? Direction.UP : Direction.DOWN; }
    public BlockState func_176883_d() { return this.meta == 0 ? Blocks.STONE.defaultBlockState() : this.meta == 1 ? Blocks.COBBLESTONE.defaultBlockState() : LegacyBlockIds.state(98, this.meta - 2); }
    /** 花の色、そのブロック */
    public LegacyVariant func_176964_a() { return TYPES.get("BlockFlower$EnumFlowerColor").get(this.name.equals("DANDELION") ? 0 : 1); }
    public Block func_180346_a() { return this.name.equals("YELLOW") ? Blocks.DANDELION : Blocks.POPPY; }

    /** 魚: 回復量と満腹度、焼けるか */
    public int func_150975_c() { return this.meta < 2 ? 2 : 1; }
    public float func_150967_d() { return 0.1F; }
    public int func_150970_e() { return this.meta == 0 ? 5 : this.meta == 1 ? 6 : 0; }
    public float func_150977_f() { return this.meta == 0 ? 0.6F : this.meta == 1 ? 0.8F : 0.0F; }
    public boolean func_150973_i() { return this.meta < 2; }
    public void func_150968_a(Object register) { }
    /** 生と焼いた物 */
    public ItemStack fish(boolean cooked) { return new ItemStack(cooked ? this.meta == 0 ? Items.COOKED_COD : Items.COOKED_SALMON : List.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH).get(this.meta)); }

    @Override
    public String toString() { return this.text; }
}
