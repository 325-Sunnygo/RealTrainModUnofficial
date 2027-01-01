package jp.ngt.mccompat.item;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** 防具の素材 */
@SuppressWarnings("unused")
public enum ArmorMaterial {
    LEATHER(ArmorMaterials.LEATHER, "leather", 5, Items.LEATHER),
    CHAIN(ArmorMaterials.CHAIN, "chainmail", 15, Items.IRON_INGOT),
    IRON(ArmorMaterials.IRON, "iron", 15, Items.IRON_INGOT),
    GOLD(ArmorMaterials.GOLD, "gold", 7, Items.GOLD_INGOT),
    DIAMOND(ArmorMaterials.DIAMOND, "diamond", 33, Items.DIAMOND);

    /** 1.7.10 の名前 */
    public static final ArmorMaterial CLOTH = LEATHER;

    private final Holder<net.minecraft.world.item.ArmorMaterial> material;
    private final String name;
    private final int durability;
    private final Item repair;

    ArmorMaterial(Holder<net.minecraft.world.item.ArmorMaterial> material, String name, int durability, Item repair) {
        this.material = material;
        this.name = name;
        this.durability = durability;
        this.repair = repair;
    }

    public static ArmorMaterial of(Holder<net.minecraft.world.item.ArmorMaterial> material) {
        for (ArmorMaterial each : values()) if (each.material.is(material.unwrapKey().orElseThrow())) return each;
        return DIAMOND;
    }

    /** 1.7.10 は 0 頭 ～ 3 足、1.12.2 は部位 */
    private static ArmorItem.Type slot(Object slot) {
        if (slot instanceof EquipmentSlot found) return switch (found) {
            case HEAD -> ArmorItem.Type.HELMET;
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            default -> ArmorItem.Type.BOOTS;
        };
        return ArmorItem.Type.values()[((Number) slot).intValue()];
    }

    public int func_78046_a(Object slot) { return new int[]{11, 16, 15, 13}[slot(slot).ordinal()] * this.durability; }
    public int func_78044_b(Object slot) { return this.material.value().getDefense(slot(slot)); }
    public int func_78045_a() { return this.material.value().enchantmentValue(); }
    public Item func_151685_b() { return this.repair; }
    public Object func_185017_b() { return this.material.value().equipSound().value(); }
    public String func_179242_c() { return this.name; }
    public float func_189416_e() { return this.material.value().toughness(); }
}
