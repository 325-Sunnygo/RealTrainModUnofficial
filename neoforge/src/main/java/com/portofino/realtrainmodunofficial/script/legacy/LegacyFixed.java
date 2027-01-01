package com.portofino.realtrainmodunofficial.script.legacy;

import java.util.HashMap;
import java.util.Map;

/** 今の Minecraft に相手が無い旧名。呼んでも止まらないように決まった値を返す */
final class LegacyFixed {
    private static final Object NONE = new Object();
    /** 呼ばれた物をそのまま返す */
    static final Object SELF = new Object();
    private static final Map<String, Object> VALUES = new HashMap<>();

    static {
        for (String line : """
            self: func_76390_b func_111184_a func_77655_b func_150943_a func_78025_a func_78014_h func_78022_j func_111229_a func_77844_a func_77848_i func_77625_d func_77664_n
            self: func_77642_a func_77637_a func_77322_b func_149663_c func_149647_a func_76231_i func_181721_a func_188413_j func_185070_a
            null: field_71302_d func_71237_c func_71195_b_ func_71247_a func_71222_d func_175584_a func_184107_a func_71190_q func_71256_s func_71224_l func_71261_m func_71246_n
            null: func_71253_a func_71194_c func_71254_M func_180507_a_ func_71257_f func_71191_d func_71223_ag func_80003_ah func_189549_a func_73241_b func_73240_a
            null: func_72355_a func_72364_a func_72375_a func_72377_c func_152686_a func_72963_a func_72974_f func_175679_n func_72954_a func_72848_b func_72939_s func_72920_a
            null: func_175712_a func_181544_b func_72906_B func_72943_a func_147450_X func_85189_a func_150567_a func_76730_b func_180624_a func_76728_a func_180622_a
            null: func_180628_b func_150573_a func_150560_b func_185356_b func_185358_q func_76603_b func_76590_a func_76631_c func_76623_d func_186030_a func_76624_a
            null: func_76607_a func_150804_b func_76613_n func_76594_o func_150809_p func_177420_a func_177446_d func_177409_g func_177432_b field_186036_a func_76657_c
            null: func_76677_d func_76659_c func_76666_d func_76676_h func_76673_a func_76558_a func_186061_a func_186062_b func_186057_q func_186059_r func_76184_a
            null: func_176054_a func_75800_d func_76062_a func_76078_e func_176128_f func_176119_g func_76085_a func_176121_c func_186345_a func_189967_a func_174885_b
            null: func_174892_a func_174891_i func_188411_k func_185257_f func_82721_a func_100012_b func_185043_a func_185045_a func_150900_l func_189868_a func_190924_f
            null: func_82842_a func_151368_a func_151367_b func_92114_b func_92112_a func_185175_b func_185207_a func_149671_p func_149708_J func_149666_a func_190948_a
            null: func_189873_a func_150122_b func_189668_a func_189675_a func_189677_a func_189678_a func_189679_b func_189699_a func_189676_a func_189683_a func_189684_a
            null: func_190593_a func_189685_a func_184293_a func_184294_a func_145979_i func_175124_c func_174880_d func_175572_n func_145757_a func_184252_d func_94581_a
            null: func_149651_a func_149639_l func_176224_k func_150073_e func_150070_b func_150086_a func_150087_e func_149797_b func_150117_b func_189705_a func_184993_a
            null: func_98277_a func_98269_i func_193056_a func_190905_a func_150196_a field_78032_a func_92116_a func_78018_a func_149954_e func_180677_d func_149957_e
            null: func_149725_f func_190962_b func_191522_a func_190533_a func_189752_a func_189754_b func_189789_b func_189790_b func_189791_c func_189787_b func_189792_b
            null: func_189801_b func_189802_b func_189783_b func_189804_b func_189784_b func_189788_b func_190694_b func_190683_c func_190699_b func_189803_b func_190700_b
            null: func_190692_b func_190693_b func_189755_b func_189782_b func_189805_a func_189738_a func_189741_a func_189742_a func_189761_b func_189775_b func_189762_b
            null: func_190768_b func_189763_b func_189764_b func_190759_b func_189756_b func_189765_b func_189766_b func_190740_b func_189759_b func_189781_b func_189757_b
            null: func_189767_b func_189772_b func_189758_c func_189774_d func_190728_b func_190663_b func_190641_b func_189776_b func_190729_b func_189779_d func_190737_b
            null: func_189785_b func_189806_a func_189657_a func_189658_a func_189747_a func_189743_a func_189656_a func_189744_a func_189745_a func_189662_a func_189659_b
            null: func_189661_a func_189664_a func_189663_a func_189666_a func_189665_a func_189660_b func_189746_a func_189669_a func_189681_a func_189670_a func_190574_b
            null: func_189671_a func_189682_a func_189673_a func_189672_a func_189674_a func_184174_b func_174821_h func_174807_aT func_174817_o func_110123_P func_180372_d
            null: func_180794_a func_111149_a func_70912_b func_82183_n func_70852_n func_191516_a func_191517_b func_190767_di func_175496_a func_193081_a func_70947_e
            null: func_70939_f func_175549_o func_82187_q field_184539_c func_70270_d func_189734_b func_189732_d func_94545_a func_94550_c func_98042_n field_98218_a
            null: func_70240_a field_76423_b field_76442_z field_76409_A field_76410_B field_76411_C field_76405_D field_76406_E field_76407_F field_76408_G field_77924_a
            null: field_150739_c field_150736_d field_150737_e field_152462_h func_174794_a func_179303_a func_150723_a func_150719_a func_179246_a func_179244_a func_150753_a
            null: func_150755_b func_150757_a func_150754_b func_194327_a func_184166_c field_180232_b field_147333_a func_181089_f func_186017_a func_186019_a func_186353_a
            null: func_96499_a func_143043_a field_181542_y func_181539_aj func_70000_a func_70001_b func_71351_a func_71378_E func_152348_aa func_193987_a func_181537_a
            null: func_71367_a func_152341_N func_152346_Z func_147231_a func_147232_a func_147233_a field_147305_a func_178836_b func_178857_c func_178846_a func_178844_b
            null: func_178843_c func_73153_a func_73155_a func_147416_a func_82695_e func_73031_a func_73025_a func_184153_a func_73022_a func_96443_a func_193249_a
            null: func_193299_a func_78264_a func_78275_b func_184870_b func_184072_a func_146404_p_ func_146406_a field_146491_f func_175180_a func_175186_a func_175176_b
            null: func_181551_a func_175185_b func_73831_a func_73830_a func_152126_a func_148246_a func_148250_a func_191205_a func_191207_a func_175249_a func_184068_a
            null: func_184067_a func_175237_a func_184051_a func_186765_a func_146230_a func_146242_c func_175264_a func_175263_a func_175259_b func_193664_a func_191783_a
            null: func_178663_a func_74583_a field_152407_Q field_152396_an field_152397_ao field_152398_ap field_152399_aq func_148605_d func_148615_a func_188714_b
            null: func_147691_a func_175158_f func_71166_b func_142020_c func_152121_a func_135058_a func_190056_a func_147543_a func_147542_a func_178628_a func_180597_a
            null: func_178631_a func_188389_a func_178632_c func_147938_a func_94178_a func_188297_a func_76979_b func_188300_b func_76976_a func_94143_a func_82422_c
            null: func_177067_a func_110934_a func_94309_g func_147641_a func_110971_a func_94217_a func_94219_l func_110966_b func_110969_c func_188538_a func_188539_a
            null: func_147963_d func_130103_l func_110968_a func_147964_a func_174943_a func_110571_b func_147633_a func_147632_b func_148056_a func_148054_b func_148057_a
            null: func_148076_a func_148074_b func_148077_a func_148075_b func_152765_a func_178120_a func_178124_c func_178121_a func_178123_a func_174970_a func_174976_a
            null: func_180447_b func_174967_a func_180449_a func_174981_a func_72703_a func_72709_b func_147584_b func_147591_f func_72733_a func_72714_a func_72718_b
            null: func_72736_c func_72717_a func_72729_a func_94140_a func_181560_a func_152430_c func_78471_a func_78478_c func_191514_d func_78480_b func_78440_a func_78447_b
            null: func_192833_a field_181718_r field_178742_e func_70589_b func_180434_a func_70536_a func_94053_h func_78874_a func_78872_b func_188785_m func_74525_a
            null: func_70539_a func_77042_a func_94241_a func_148572_a func_148573_c func_148571_a func_148729_c func_148728_d func_152777_a func_147945_b func_147948_a
            null: func_184862_a func_184861_a func_184863_a func_146318_a func_146794_g func_146796_h func_146790_a func_146789_i func_146793_a func_146795_p func_175391_a
            null: func_175393_b func_175385_b func_184075_a func_147068_g func_147035_g field_175377_u field_147089_u func_191934_b func_191931_a func_191928_b func_191932_c
            null: func_191929_d func_191933_a func_193982_e func_191930_a func_191938_e func_146383_a func_146375_g func_193024_a func_193028_a func_193029_f func_193026_g
            null: func_146541_h func_146359_e func_146358_g func_146426_g func_175288_g func_135022_a func_135043_a field_110601_c field_110621_c func_188565_b func_180601_a
            null: func_177319_a func_148530_e func_148529_f func_148526_a func_110516_a func_110518_a func_110517_b func_177570_a func_110545_a func_110538_a func_152780_c
            null: func_190073_a func_191556_a func_190076_a func_177141_a func_188360_a func_188364_a func_177105_a func_188021_a field_178590_b func_178565_b func_178570_a
            null: func_178581_b func_178579_c func_178574_d func_178582_e func_178572_f func_178580_a func_178585_h func_178566_a func_146509_g func_147892_a func_147889_b
            null: func_78910_b func_78911_c func_78908_a func_78904_d func_149269_a func_148833_a
            0: field_71303_e func_175658_ac field_73016_r field_150604_aj field_76754_C func_76076_i func_174887_a_ func_174890_g func_76392_e func_151243_f func_78020_k
            0: func_145751_f field_149833_b field_145918_i field_176248_b field_82823_k field_70724_aR func_70913_u field_70797_a field_70794_e func_184693_dc field_146044_a
            0: field_70191_b func_189733_n func_189735_o field_70532_c field_152177_g func_178835_l func_178860_m func_178847_n func_178858_o func_178855_p func_147056_g
            0: field_71157_e field_151443_J field_152405_O field_152408_R field_152409_S field_152410_T func_74539_c func_174977_a func_72719_a field_78515_b field_147708_e
            0: field_78532_q func_130086_a func_186008_a field_147073_u field_178592_a field_78922_b field_78918_f field_78919_g field_78931_h field_78932_i field_78929_j
            0: field_78930_k field_78934_v func_78909_a
            true: func_175578_N field_73250_a func_152689_b func_180264_a func_186035_j field_150815_m field_186210_e func_179869_a func_76395_i func_77630_h func_77651_p
            true: func_149652_G func_149698_L field_145984_a func_111165_e func_184697_de func_98043_aE field_78927_l field_78936_t field_78933_w
            false: func_71279_ae func_152363_m field_77286_a func_72955_a field_72987_B func_185363_b func_185352_i field_189550_d field_76640_a field_191096_f func_154334_a
            false: func_75801_b func_75805_a func_174893_q_ field_194219_b func_82817_b func_78023_l func_185040_i func_179215_a func_77623_v func_77629_n_ func_192399_d
            false: field_149832_M field_149948_a func_184257_h func_190946_v func_150050_e field_98038_p field_70135_K func_184189_br func_188553_i field_70989_bE func_175495_n
            false: func_110262_ch func_191511_j func_70941_o func_70945_p field_70459_e func_73156_b func_194071_a field_74358_q field_74355_t field_189422_N field_183509_X
            false: field_181657_aC field_151441_H field_152406_P field_74331_S func_188390_b func_188295_H_ func_147905_a func_72721_a func_72716_a field_78517_a field_148825_d
            false: func_175392_a func_175394_b func_146961_a func_177142_b func_190074_a func_190075_b func_178577_a func_78906_e field_78935_u
            '': field_82913_c field_96138_a field_146334_a func_146384_e
            1: field_176250_M
            2: field_176251_N
            3: field_176252_O
            1.0f: field_149763_I
            1.0: func_76388_g
            [minecraft:items/empty_armor_slot_helmet,minecraft:items/empty_armor_slot_chestplate,minecraft:items/empty_armor_slot_leggings,minecraft:items/empty_armor_slot_boots]: field_94603_a
            [black,red,green,brown,blue,purple,cyan,silver,gray,pink,lime,yellow,light_blue,magenta,orange,white]: field_150923_a
            [dye_powder_black,dye_powder_red,dye_powder_green,dye_powder_brown,dye_powder_blue,dye_powder_purple,dye_powder_cyan,dye_powder_silver,dye_powder_gray,dye_powder_pink,dye_powder_lime,dye_powder_yellow,dye_powder_light_blue,dye_powder_magenta,dye_powder_orange,dye_powder_white]: field_150921_b
            [intact,slightlyDamaged,veryDamaged]: field_149834_a
            [default,default,podzol]: field_150009_a
            [sunflower,syringa,grass,fern,rose,paeonia]: field_149892_a
            [flower_dandelion]: field_149859_a
            [poppy,blueOrchid,allium,houstonia,tulipRed,tulipOrange,tulipWhite,tulipPink,oxeyeDaisy]: field_149858_b
            [stone,cobble,brick,mossybrick,crackedbrick,chiseledbrick]: field_150198_a
            [acacia,big_oak]: field_150169_M
            [oak,spruce,birch,jungle]: func_150125_e
            [oak,spruce,birch,jungle,acacia,big_oak]: field_150005_b
            [default,red]: field_149838_a
            [default,chiseled,smooth]: field_150157_a
            [oak,spruce,birch,jungle,acacia,roofed_oak]: field_149882_a
            [default,mossy,cracked,chiseled]: field_150142_a
            [stonebrick,stonebrick_mossy,stonebrick_cracked,stonebrick_carved]: field_150141_b
            [stone,sand,wood,cobble,brick,smoothStoneBrick,netherBrick,quartz]: field_150006_b
            [normal,mossy]: field_150092_a
            [pulling_0,pulling_1,pulling_2]: field_94601_a
            [skeleton,wither,zombie,char,creeper]: field_94587_a
            '-0+1-2-3&4-4+13': field_77922_b
            '+0-1-2-3&4-4+13': field_77923_c
            '-0-1+2-3&4-4+13': field_77920_d
            '-0+3-4+13': field_77921_e
            '+0-1+2-3&4-4+13': field_77918_f
            '+0-1-2+3&4-4+13': field_77919_g
            '+0+1-2-3&4-4+13': field_77931_h
            '-5+6-7': field_77932_i
            '+5-6-7': field_77929_j
            '+14&13-13': field_77930_k
            '-0+1+2-3+13&4-4': field_82818_l
            '+0-1+2+3+13&4-4': field_151423_m
            0.0f: field_70139_V field_70704_bt field_71079_bU field_71082_cx field_71089_bV field_152400_J field_152401_K field_152402_L field_152403_M field_152404_N
            0.0f: field_74328_V field_74327_W field_147071_v field_147069_w field_147082_x field_147081_y field_147080_z field_147076_A field_181690_b field_181691_c
            0.0f: field_181692_d field_181693_e field_181694_f field_181695_g field_181696_h field_181697_i field_181698_j
            0.02f: field_70747_aH
            16.0f: func_111269_d
            'SIZE_2': field_70168_am
            5: field_70260_b
            0.0: field_94244_i field_94242_j
            []: func_76932_a func_146962_b func_146964_g func_146963_h
            """.split("\n")) {
            int split = line.indexOf(": ");
            Object value = parse(line.substring(0, split));
            for (String name : line.substring(split + 2).trim().split(" ")) {
                VALUES.put(name, value);
            }
        }
    }

    private LegacyFixed() {
    }

    private static Object parse(String text) {
        return switch (text) {
            case "null" -> null;
            case "self" -> SELF;
            case "true" -> true;
            case "false" -> false;
            case "[]" -> java.util.List.of();
            default -> text.startsWith("[") ? text.substring(1, text.length() - 1).split(",") : text.startsWith("'") ? text.substring(1, text.length() - 1)
                : text.endsWith("f") ? (Object) Float.parseFloat(text) : text.contains(".") ? (Object) Double.parseDouble(text) : (Object) Integer.parseInt(text);
        };
    }

    static void collect(LegacyMember member, String name) {
        Object value = VALUES.getOrDefault(name, NONE);
        if (value != NONE) {
            member.addFixed(value);
        }
    }
}
