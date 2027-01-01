package jp.ngt.mccompat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import java.util.HashMap;
import java.util.Map;

/** 旧 BiomeGenBase と番号の対応 */
public final class BiomeGenBase {
    private static final Map<String, ResourceKey<Biome>> FIELDS = new HashMap<>();
    private static final Map<Integer, ResourceKey<Biome>> IDS = new HashMap<>();
    /** 今の名前 → 一番若い番号 */
    private static final Map<ResourceKey<Biome>, Integer> NUMBERS = new HashMap<>();

    static {
        // SRG 名 番号 今の名前
        for (String line : """
            field_76771_b 0 ocean
            field_76772_c 1 plains
            field_76769_d 2 desert
            field_76770_e 3 windswept_hills
            field_76767_f 4 forest
            field_76768_g 5 taiga
            field_76780_h 6 swamp
            field_76781_i 7 river
            field_76778_j 8 nether_wastes
            field_76779_k 9 the_end
            field_76776_l 10 frozen_ocean
            field_76777_m 11 frozen_river
            field_76774_n 12 snowy_plains
            field_76775_o 13 snowy_slopes
            field_76789_p 14 mushroom_fields
            field_76788_q 15 mushroom_fields
            field_76787_r 16 beach
            field_76786_s 17 desert
            field_76785_t 18 forest
            field_76784_u 19 taiga
            field_76783_v 20 windswept_hills
            field_76782_w 21 jungle
            field_76792_x 22 jungle
            field_150574_L 23 sparse_jungle
            field_150575_M 24 deep_ocean
            field_150576_N 25 stony_shore
            field_150577_O 26 snowy_beach
            field_150583_P 27 birch_forest
            field_150582_Q 28 birch_forest
            field_150585_R 29 dark_forest
            field_150584_S 30 snowy_taiga
            field_150579_T 31 snowy_taiga
            field_150578_U 32 old_growth_pine_taiga
            field_150581_V 33 old_growth_pine_taiga
            field_150580_W 34 windswept_forest
            field_150588_X 35 savanna
            field_150587_Y 36 savanna_plateau
            field_150589_Z 37 badlands
            field_150607_aa 38 wooded_badlands
            field_150608_ab 39 badlands
            field_185440_P 127 the_void
            field_185441_Q 129 sunflower_plains
            field_185442_R 130 desert
            field_185443_S 131 windswept_gravelly_hills
            field_185444_T 132 flower_forest
            field_150590_f 133 taiga
            field_150599_m 134 swamp
            field_185445_W 140 ice_spikes
            field_185446_X 149 jungle
            field_185447_Y 151 sparse_jungle
            field_185448_Z 155 old_growth_birch_forest
            field_185429_aa 156 old_growth_birch_forest
            field_185430_ab 157 dark_forest
            field_185431_ac 158 snowy_taiga
            field_185432_ad 160 old_growth_spruce_taiga
            field_185433_ae 161 old_growth_spruce_taiga
            field_185434_af 162 windswept_gravelly_hills
            field_185435_ag 163 windswept_savanna
            field_185436_ah 164 windswept_savanna
            field_185437_ai 165 eroded_badlands
            field_185438_aj 166 wooded_badlands
            field_185439_ak 167 badlands
            """.split("\n")) {
            String[] part = line.split(" ");
            int id = Integer.parseInt(part[1]);
            ResourceKey<Biome> key = ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace(part[2]));
            FIELDS.put(part[0], key);
            IDS.put(id, key);
            NUMBERS.merge(key, id, Math::min);
        }
        FIELDS.put("field_180279_ad", IDS.get(0));
    }

    private BiomeGenBase() {
    }

    /** 無ければ null */
    public static ResourceKey<Biome> field(String name) {
        return FIELDS.get(name);
    }

    /** 知らないバイオームは平原 */
    public static int idOf(ResourceKey<Biome> key) {
        return NUMBERS.getOrDefault(key, 1);
    }

    public static int idOf(Holder<Biome> biome) {
        return biome == null ? 1 : idOf(biome.unwrapKey().orElse(null));
    }

    public static ResourceKey<Biome> keyOf(int id) {
        return IDS.getOrDefault(id, IDS.get(1));
    }
}
