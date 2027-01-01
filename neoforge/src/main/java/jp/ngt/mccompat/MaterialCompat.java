package jp.ngt.mccompat;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Fluids;

/** 旧 Material */
public final class MaterialCompat {
    /** air */
    public static final MaterialCompat field_151579_a = new MaterialCompat("air");
    /** grass */
    public static final MaterialCompat field_151577_b = new MaterialCompat("grass");
    /** ground */
    public static final MaterialCompat field_151578_c = new MaterialCompat("ground");
    /** wood */
    public static final MaterialCompat field_151575_d = new MaterialCompat("wood");
    /** rock */
    public static final MaterialCompat field_151576_e = new MaterialCompat("rock");
    /** iron */
    public static final MaterialCompat field_151573_f = new MaterialCompat("iron");
    /** anvil */
    public static final MaterialCompat field_151574_g = new MaterialCompat("anvil");
    /** water */
    public static final MaterialCompat field_151586_h = new MaterialCompat("water");
    /** lava */
    public static final MaterialCompat field_151587_i = new MaterialCompat("lava");
    /** leaves */
    public static final MaterialCompat field_151584_j = new MaterialCompat("leaves");
    /** plants */
    public static final MaterialCompat field_151585_k = new MaterialCompat("plants");
    /** vine */
    public static final MaterialCompat field_151582_l = new MaterialCompat("vine");
    /** sponge */
    public static final MaterialCompat field_151583_m = new MaterialCompat("sponge");
    /** cloth */
    public static final MaterialCompat field_151580_n = new MaterialCompat("cloth");
    /** fire */
    public static final MaterialCompat field_151581_o = new MaterialCompat("fire");
    /** sand */
    public static final MaterialCompat field_151595_p = new MaterialCompat("sand");
    /** circuits */
    public static final MaterialCompat field_151594_q = new MaterialCompat("circuits");
    /** carpet */
    public static final MaterialCompat field_151593_r = new MaterialCompat("carpet");
    /** glass */
    public static final MaterialCompat field_151592_s = new MaterialCompat("glass");
    /** redstoneLight */
    public static final MaterialCompat field_151591_t = new MaterialCompat("redstoneLight");
    /** tnt */
    public static final MaterialCompat field_151590_u = new MaterialCompat("tnt");
    /** coral */
    public static final MaterialCompat field_151589_v = new MaterialCompat("coral");
    /** ice */
    public static final MaterialCompat field_151588_w = new MaterialCompat("ice");
    /** packedIce */
    public static final MaterialCompat field_151598_x = new MaterialCompat("packedIce");
    /** snow */
    public static final MaterialCompat field_151597_y = new MaterialCompat("snow");
    /** craftedSnow */
    public static final MaterialCompat field_151596_z = new MaterialCompat("craftedSnow");
    /** cactus */
    public static final MaterialCompat field_151570_A = new MaterialCompat("cactus");
    /** clay */
    public static final MaterialCompat field_151571_B = new MaterialCompat("clay");
    /** gourd */
    public static final MaterialCompat field_151572_C = new MaterialCompat("gourd");
    /** dragonEgg */
    public static final MaterialCompat field_151566_D = new MaterialCompat("dragonEgg");
    /** portal */
    public static final MaterialCompat field_151567_E = new MaterialCompat("portal");
    /** cake */
    public static final MaterialCompat field_151568_F = new MaterialCompat("cake");
    /** web */
    public static final MaterialCompat field_151569_G = new MaterialCompat("web");
    /** piston */
    public static final MaterialCompat field_76233_E = new MaterialCompat("piston");
    /** barrier */
    public static final MaterialCompat field_175972_I = new MaterialCompat("barrier");
    /** structureVoid */
    public static final MaterialCompat field_189963_J = new MaterialCompat("structureVoid");

    private final String name;

    public MaterialCompat(String name) {
        this.name = name;
    }

    public static MaterialCompat of(BlockState state) {
        Block block = state.getBlock();
        if (state.isAir()) return field_151579_a;
        if (block instanceof jp.ngt.rtm.rail.BlockLargeRailBase) return jp.ngt.rtm.RTMMaterial.rail;
        if (block instanceof jp.ngt.rtm.block.BlockFireBrick || block instanceof jp.ngt.rtm.block.BlockBrickSlab || block instanceof jp.ngt.rtm.block.BlockMetalSlab
            || block instanceof jp.ngt.rtm.block.BlockSlot || block instanceof jp.ngt.rtm.block.BlockPipe) return jp.ngt.rtm.RTMMaterial.fireproof;
        if (block instanceof jp.ngt.rtm.block.BlockFurnaceFire) return jp.ngt.rtm.RTMMaterial.melted;
        if (block instanceof jp.ngt.rtm.block.BlockMeltedMetal) return field_151587_i;
        if (state.getFluidState().is(Fluids.WATER) && block instanceof LiquidBlock) return field_151586_h;
        if (block instanceof LiquidBlock) return field_151587_i;
        if (state.is(BlockTags.LEAVES)) return field_151584_j;
        if (state.is(BlockTags.WOOL)) return field_151580_n;
        if (state.is(BlockTags.WOOL_CARPETS)) return field_151593_r;
        if (state.is(BlockTags.SAND) || block instanceof FallingBlock && !(block instanceof AnvilBlock)) return field_151595_p;
        if (block instanceof GrassBlock || block instanceof MyceliumBlock) return field_151577_b;
        if (state.is(BlockTags.DIRT) || block instanceof FarmBlock) return field_151578_c;
        if (block instanceof AnvilBlock) return field_151574_g;
        if (block instanceof net.minecraft.world.level.block.piston.PistonBaseBlock || block instanceof net.minecraft.world.level.block.piston.PistonHeadBlock) return field_76233_E;
        if (block instanceof BaseFireBlock) return field_151581_o;
        if (block instanceof VineBlock) return field_151582_l;
        if (block instanceof SpongeBlock || block instanceof WetSpongeBlock) return field_151583_m;
        if (block instanceof RedstoneLampBlock) return field_151591_t;
        if (block instanceof TntBlock) return field_151590_u;
        if (block instanceof IceBlock) return field_151588_w;
        if (state.is(BlockTags.ICE)) return field_151598_x;
        if (block == Blocks.SNOW) return field_151597_y;
        if (block == Blocks.SNOW_BLOCK) return field_151596_z;
        if (block instanceof CactusBlock) return field_151570_A;
        if (block == Blocks.CLAY) return field_151571_B;
        if (block instanceof PumpkinBlock || block instanceof CarvedPumpkinBlock || block == Blocks.MELON) return field_151572_C;
        if (block instanceof DragonEggBlock) return field_151566_D;
        if (block instanceof NetherPortalBlock || block instanceof EndPortalBlock) return field_151567_E;
        if (block instanceof CakeBlock) return field_151568_F;
        if (block instanceof WebBlock) return field_151569_G;
        if (block instanceof BarrierBlock) return field_175972_I;
        if (block instanceof StructureVoidBlock) return field_189963_J;
        if (block instanceof DiodeBlock || block instanceof RedStoneWireBlock || block instanceof BaseTorchBlock || block instanceof LeverBlock
            || block instanceof ButtonBlock || block instanceof BaseRailBlock || block instanceof LadderBlock || block instanceof FlowerPotBlock) {
            return field_151594_q;
        }
        if (block instanceof BushBlock) return field_151585_k;
        SoundType sound = state.getSoundType();
        if (sound == SoundType.GLASS) return field_151592_s;
        if (sound == SoundType.METAL) return field_151573_f;
        if (sound == SoundType.WOOD) return field_151575_d;
        return state.instrument() == NoteBlockInstrument.BASS ? field_151575_d : field_151576_e;
    }

    /** isLiquid */
    public boolean func_76224_d() {
        return this == field_151586_h || this == field_151587_i;
    }

    /** isSolid */
    public boolean func_76220_a() {
        return !(this.func_76224_d() || this == field_151579_a || this == field_151585_k || this == field_151582_l || this == field_151581_o
            || this == field_151594_q || this == field_151593_r || this == field_151597_y || this == field_151567_E);
    }

    /** blocksLight */
    public boolean func_76228_b() {
        return this.func_76220_a();
    }

    /** blocksMovement */
    public boolean func_76230_c() {
        return this.func_76220_a();
    }

    /** getCanBurn */
    public boolean func_76217_h() {
        return this == field_151575_d || this == field_151584_j || this == field_151580_n || this == field_151590_u || this == field_151582_l
            || this == field_151593_r;
    }

    /** isReplaceable */
    public boolean func_76222_j() {
        return this == field_151579_a || this.func_76224_d() || this == field_151582_l || this == field_151581_o || this == field_151597_y;
    }

    /** isOpaque */
    public boolean func_76218_k() {
        return this.func_76220_a() && this != field_151592_s && this != field_151584_j && this != field_151588_w && this != field_151590_u;
    }

    /** isToolNotRequired */
    public boolean func_76229_l() {
        return this != field_151576_e && this != field_151573_f && this != field_151574_g && this != field_151597_y
            && this != field_151596_z && this != field_151569_G;
    }

    @Override
    public String toString() {
        return this.name;
    }

    /** getPushReaction */
    public net.minecraft.world.level.material.PushReaction func_186274_m() {
        return net.minecraft.world.level.material.PushReaction.values()[this.func_76227_m()];
    }

    /** getMaterialMobility: 0 動く、1 壊れる、2 動かない */
    public int func_76227_m() {
        return java.util.Set.of("anvil", "portal", "barrier").contains(this.name) ? 2 : java.util.Set.of("water", "lava", "leaves", "plants", "vine", "fire", "circuits", "snow", "cactus", "gourd", "dragonEgg", "cake", "web").contains(this.name) ? 1 : 0;
    }

    /** getMaterialMapColor */
    public net.minecraft.world.level.material.MapColor func_151565_r() {
        return net.minecraft.world.level.material.MapColor.byId(switch (this.name) {
            case "grass" -> 1;
            case "sand" -> 2;
            case "cloth", "web", "sponge" -> 3;
            case "lava", "tnt" -> 4;
            case "ice", "packedIce" -> 5;
            case "iron", "anvil" -> 6;
            case "leaves", "plants", "vine", "coral", "cactus", "gourd", "dragonEgg" -> 7;
            case "snow", "craftedSnow" -> 8;
            case "clay" -> 9;
            case "ground" -> 10;
            case "rock", "piston", "barrier" -> 11;
            case "water" -> 12;
            case "wood" -> 13;
            default -> 0;
        });
    }

    /** isAdventureModeExempt */
    public boolean func_85157_q() {
        return this.func_76229_l();
    }
}
