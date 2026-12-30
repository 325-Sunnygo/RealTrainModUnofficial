package jp.ngt.mccompat.init;

import net.minecraft.world.level.block.Block;

/** 1.7.10 net.minecraft.init.Blocks scriptcompatibility (SRG … */
public final class Blocks {
    private Blocks() {
    }

    /** air */
    public static final Block field_150350_a = net.minecraft.world.level.block.Blocks.AIR;
    /** stone */
    public static final Block field_150348_b = net.minecraft.world.level.block.Blocks.STONE;
    /** dirt */
    public static final Block field_150346_d = net.minecraft.world.level.block.Blocks.DIRT;
    /** grass (1.7.10 Blocks.grass) */
    public static final Block field_150349_c = net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
    /** snow_layer (1.7.10 Blocks.snow_layer, ) */
    public static final Block field_150431_aC = net.minecraft.world.level.block.Blocks.SNOW;
    /** snow (1.7.10 Blocks.snow, block) */
    public static final Block field_150433_aE = net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
    /** gravel */
    public static final Block field_150351_n = net.minecraft.world.level.block.Blocks.GRAVEL;
    /** wool */
    public static final Block field_150325_L = net.minecraft.world.level.block.Blocks.WHITE_WOOL;
    /** glass */
    public static final Block field_150359_w = net.minecraft.world.level.block.Blocks.GLASS;
    /** glowstone */
    public static final Block field_150426_aN = net.minecraft.world.level.block.Blocks.GLOWSTONE;
    /** iron_block */
    public static final Block field_150339_S = net.minecraft.world.level.block.Blocks.IRON_BLOCK;
    /** stained_hardened_clay ( color ) */
    public static final Block field_150406_ce = net.minecraft.world.level.block.Blocks.WHITE_TERRACOTTA;
    /** hardened_clay ( color ) — signal block */
    public static final Block field_150405_ch = net.minecraft.world.level.block.Blocks.TERRACOTTA;
    /** glass_pane ( color ) */
    public static final Block field_150410_aZ = net.minecraft.world.level.block.Blocks.GLASS_PANE;

    // ---- output (train serverscript ) ---- 1.7.10…

    /** redstone_block */
    public static final Block field_150451_bX = net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK;
    /** stained_glass ( = color) */
    public static final Block field_150399_cn = net.minecraft.world.level.block.Blocks.WHITE_STAINED_GLASS;
    /** stained_glass_pane ( = color) */
    public static final Block field_150397_co = net.minecraft.world.level.block.Blocks.WHITE_STAINED_GLASS_PANE;
    /** carpet ( = color) */
    public static final Block field_150404_cg = net.minecraft.world.level.block.Blocks.WHITE_CARPET;
    /** redstone_lamp ( ) */
    public static final Block field_150379_bu = net.minecraft.world.level.block.Blocks.REDSTONE_LAMP;
    /** redstone_torch */
    public static final Block field_150429_aA = net.minecraft.world.level.block.Blocks.REDSTONE_TORCH;
    /** lever */
    public static final Block field_150442_at = net.minecraft.world.level.block.Blocks.LEVER;

    // ---- 1.7.10 compatibility: 1.21 color block → ( color = block, color …
    private static final String[] COLORS_16 = {
        "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
    };
    private static final java.util.Map<Block, Block> CANON = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<Block, Integer> META = new java.util.concurrent.ConcurrentHashMap<>();

    /** color block color (1.7.10 block) colorblock return */
    /** func_149716_u = Block.hasTileEntity */
    public static boolean func_149716_u(Object block) {
        if (block instanceof net.minecraft.world.level.block.EntityBlock) {
            return true;
        }
        if (block instanceof Block b) {
            return b.defaultBlockState().hasBlockEntity();
        }
        return false;
    }

    public static Block canonical(Block block) {
        if (block == null) return null;
        Block b = CANON.get(block);
        if (b == null) { decodeColor(block); b = CANON.get(block); }
        return b;
    }

    /** color block 1.7.10 (0-15, DyeColor ) colorblock 0 */
    public static int colorMeta(Block block) {
        if (block == null) return 0;
        Integer m = META.get(block);
        if (m == null) { decodeColor(block); m = META.get(block); }
        return m;
    }

    /** 1.7.10 (block, meta) 1.21 BlockState */
    public static net.minecraft.world.level.block.state.BlockState stateFor(Block block, int meta) {
        if (block == null) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        if (meta <= 0) {
            return block.defaultBlockState();
        }
        int id = jp.ngt.mccompat.LegacyBlockIds.id(block);
        net.minecraft.world.level.block.state.BlockState legacy = jp.ngt.mccompat.LegacyBlockIds.state(id, meta);
        if (legacy != null) {
            return legacy;
        }
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        if (path.startsWith("white_")) {
            String colored = COLORS_16[meta & 15] + path.substring("white".length());
            Block b2 = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getOptional(net.minecraft.resources.ResourceLocation.withDefaultNamespace(colored))
                .orElse(null);
            if (b2 != null) {
                return b2.defaultBlockState();
            }
        }
        return block.defaultBlockState();
    }

    /** getBlockMetadata: 昔からあるブロックは当時の値、RTM などは色だけ */
    public static int metaOf(net.minecraft.world.level.block.state.BlockState state) {
        int index = jp.ngt.mccompat.LegacyBlockIds.index(state);
        return index >= 0 ? index & 15 : colorMeta(state.getBlock());
    }

    private static void decodeColor(Block block) {
        Block base = block;
        int meta = 0;
        try {
            String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
            for (int i = 0; i < COLORS_16.length; i++) {
                String prefix = COLORS_16[i] + "_";
                if (path.startsWith(prefix)) {
                    // same color color check (orange_tulip exclude)
                    Block white = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                        .getOptional(net.minecraft.resources.ResourceLocation.withDefaultNamespace(
                            "white_" + path.substring(prefix.length())))
                        .orElse(null);
                    if (white != null) { base = white; meta = i; }
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        Block legacy = jp.ngt.mccompat.LegacyBlockIds.canonical(block);
        CANON.put(block, legacy == null ? base : legacy);
        META.put(block, meta);
    }
}
