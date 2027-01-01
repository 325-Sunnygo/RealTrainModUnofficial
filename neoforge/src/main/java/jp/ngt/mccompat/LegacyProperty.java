package jp.ngt.mccompat;

import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** 今は別のブロックに分かれた、旧 BlockState の値。メタ値から読む */
public final class LegacyProperty {
    /** SRG 名 名前 メタ値のマスク 旧い型/値の一覧 (番号順か 値=メタ値) */
    private static final String TABLE = """
        field_176581_a color 15 dye
        field_192426_a color 15 dye
        field_176547_a color 15 dye
        field_176245_a color 15 dye
        field_176330_a color 15 dye
        field_176591_a level 3 0,1,2,3
        field_176505_b damage 12 0=0,1=4,2=8
        field_176386_a variant 3 BlockDirt$DirtType/dirt,coarse_dirt,podzol
        field_176493_a variant 7 BlockDoublePlant$EnumPlantType/sunflower,syringa,double_grass,double_fern,double_rose,paeonia
        field_176444_a legacy_data 15 0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15
        field_176443_b contents 15 BlockFlowerPot$EnumFlowerType/empty,rose,blue_orchid,allium,houstonia,red_tulip,orange_tulip,white_tulip,pink_tulip,oxeye_daisy,dandelion,oak_sapling,spruce_sapling,birch_sapling,jungle_sapling,acacia_sapling
        field_176554_a half 8 bottom=0,top=8
        field_176380_a variant 15 BlockHugeMushroom$EnumType/all_inside,north_west,north,north_east,west,center,east,south_west,south,south_east,stem,all_outside=14,all_stem=15
        field_176237_a decayable 4 true=0,false=4
        field_176236_b check_decay 8 true=8,false=0
        field_176299_a axis 12 BlockLog$EnumAxis/y=0,x=4,z=8,none=12
        field_176378_a variant 7 BlockSilverfish$EnumType/stone,cobblestone,stone_brick,mossy_brick,cracked_brick,chiseled_brick
        field_176240_P variant 3 BlockPlanks$EnumType/acacia,dark_oak
        field_176300_b variant 3 BlockPlanks$EnumType/acacia,dark_oak
        field_176239_P variant 3 BlockPlanks$EnumType/oak,spruce,birch,jungle
        field_176301_b variant 3 BlockPlanks$EnumType/oak,spruce,birch,jungle
        field_176383_a variant 7 BlockPlanks$EnumType/oak,spruce,birch,jungle,acacia,dark_oak
        field_176557_b variant 7 BlockPlanks$EnumType/oak,spruce,birch,jungle,acacia,dark_oak
        field_176480_a type 7 BlockPlanks$EnumType/oak,spruce,birch,jungle,acacia,dark_oak
        field_176558_b seamless 8 true=8,false=0
        field_176555_b seamless 8 true=8,false=0
        field_176559_M variant 7 BlockStoneSlabNew$EnumType/red_sandstone
        field_176556_M variant 7 BlockStoneSlab$EnumType/stone,sandstone,wood_old,cobblestone,brick,stone_brick,nether_brick,quartz
        field_185678_d variant 7 BlockPurpurSlab$Variant/default
        field_176336_a type 3 BlockRedSandstone$EnumType/red_sandstone,chiseled_red_sandstone,smooth_red_sandstone
        field_176297_a type 3 BlockSandStone$EnumType/sandstone,chiseled_sandstone,smooth_sandstone
        field_176504_a variant 1 BlockSand$EnumType/sand,red_sand
        field_176417_b nodrop 8 true=8,false=0
        field_176313_a wet 1 false,true
        field_176249_a variant 3 BlockStoneBrick$EnumType/stonebrick,mossy_stonebrick,cracked_stonebrick,chiseled_stonebrick
        field_176497_a type 3 BlockTallGrass$EnumType/dead_bush,tall_grass,fern
        field_176247_a variant 7 BlockStone$EnumType/stone,granite,smooth_granite,diorite,smooth_diorite,andesite,smooth_andesite
        field_176335_a variant 7 BlockQuartz$EnumType/default,chiseled,lines_y,lines_x,lines_z
        field_176332_a variant 3 BlockPrismarine$EnumType/prismarine,prismarine_bricks,dark_prismarine
        field_176255_P variant 1 BlockWall$EnumType/cobblestone,mossy_cobblestone
        field_176596_a facing 7 east=1,west=2,south=3,north=4,up=5
        field_176284_a facing 3 north,south,west,east
        field_176360_a facing 7 BlockLever$EnumOrientation/down_x,east,west,south,north,up_z,up_x,down_z
        """;
    private static final Map<String, LegacyProperty> PROPERTIES = new HashMap<>();

    static {
        for (String line : TABLE.split("\n")) {
            String[] part = line.split(" ");
            PROPERTIES.put(part[0], new LegacyProperty(part[1], Integer.parseInt(part[2]), part[3]));
        }
    }

    private final String name;
    private final int mask;
    /** 値 → メタ値 */
    private final Map<Object, Integer> values = new LinkedHashMap<>();

    private LegacyProperty(String name, int mask, String list) {
        this.name = name;
        this.mask = mask;
        if (list.equals("dye")) {
            for (DyeColor color : DyeColor.values()) {
                this.values.put(color, color.getId());
            }
            return;
        }
        int slash = list.indexOf('/');
        String type = slash < 0 ? null : list.substring(0, slash);
        String[] parts = list.substring(slash + 1).split(",");
        for (int i = 0; i < parts.length; i++) {
            int split = parts[i].indexOf('=');
            String text = split < 0 ? parts[i] : parts[i].substring(0, split);
            this.values.put(type != null ? LegacyVariant.byText(type, text) : value(name, text), split < 0 ? i : Integer.parseInt(parts[i].substring(split + 1)));
        }
    }

    private static Object value(String name, String text) {
        Direction side = name.equals("facing") ? Direction.byName(text) : null;
        return side != null ? side : text.equals("true") ? Boolean.TRUE : text.equals("false") ? (Object) Boolean.FALSE
            : Character.isDigit(text.charAt(0)) ? (Object) Integer.parseInt(text) : text;
    }

    /** 無ければ null */
    public static LegacyProperty find(String srg) {
        return PROPERTIES.get(srg);
    }

    public Object get(BlockState state) {
        int meta = Blocks.metaOf(state) & this.mask;
        for (Map.Entry<Object, Integer> entry : this.values.entrySet()) {
            if (entry.getValue() == meta) {
                return entry.getKey();
            }
        }
        return this.values.keySet().iterator().next();
    }

    public BlockState with(BlockState state, Object value) {
        for (Map.Entry<Object, Integer> entry : this.values.entrySet()) {
            if (entry.getKey().equals(value) || entry.getKey().toString().equalsIgnoreCase(String.valueOf(value))) {
                return Blocks.stateFor(state.getBlock(), Blocks.metaOf(state) & ~this.mask | entry.getValue());
            }
        }
        return state;
    }

    /** getName、getAllowedValues */
    public String func_177701_a() { return this.name; }
    public Collection<Object> func_177700_c() { return this.values.keySet(); }

    @Override
    public String toString() {
        return this.name;
    }
}
