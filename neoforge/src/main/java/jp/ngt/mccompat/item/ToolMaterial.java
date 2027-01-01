package jp.ngt.mccompat.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;

/** 道具の素材 */
@SuppressWarnings("unused")
public enum ToolMaterial {
    WOOD(Tiers.WOOD, 0, Blocks.OAK_PLANKS.asItem()),
    STONE(Tiers.STONE, 1, Blocks.COBBLESTONE.asItem()),
    IRON(Tiers.IRON, 2, Items.IRON_INGOT),
    EMERALD(Tiers.DIAMOND, 3, Items.DIAMOND),
    GOLD(Tiers.GOLD, 0, Items.GOLD_INGOT);

    /** 1.12.2 の名前 */
    public static final ToolMaterial DIAMOND = EMERALD;

    private final Tier tier;
    private final int level;
    private final Item repair;

    ToolMaterial(Tier tier, int level, Item repair) {
        this.tier = tier;
        this.level = level;
        this.repair = repair;
    }

    public static ToolMaterial of(Tier tier) {
        for (ToolMaterial each : values()) if (each.tier == tier) return each;
        return EMERALD;
    }

    public int func_77997_a() { return this.tier.getUses(); }
    public float func_77998_b() { return this.tier.getSpeed(); }
    public float func_78000_c() { return this.tier.getAttackDamageBonus(); }
    public int func_77996_d() { return this.level; }
    public int func_77995_e() { return this.tier.getEnchantmentValue(); }
    public Item func_150995_f() { return this.repair; }
}
