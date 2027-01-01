package jp.ngt.mccompat.item;

import jp.ngt.mccompat.Vec3Compat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.Vec3;

/** 旧アイテム・旧 Entity の小さな型 */
@SuppressWarnings("unused")
public final class LegacyItemKinds {
    private LegacyItemKinds() {
    }

    /** EnumEnchantmentType: 付けられる物 */
    public enum EnchantmentTarget {
        ALL, ARMOR, ARMOR_FEET, ARMOR_LEGS, ARMOR_CHEST, ARMOR_HEAD, WEAPON, DIGGER, FISHING_ROD, BREAKABLE, BOW, WEARABLE;

        /** 1.7.10 の名前 */
        public static final EnchantmentTarget all = ALL, armor = ARMOR, armor_feet = ARMOR_FEET, armor_legs = ARMOR_LEGS, armor_torso = ARMOR_CHEST, armor_head = ARMOR_HEAD, weapon = WEAPON, digger = DIGGER, fishing_rod = FISHING_ROD, breakable = BREAKABLE, bow = BOW;

        private static boolean worn(Item item, EquipmentSlot slot) { return item instanceof ArmorItem armor && armor.getEquipmentSlot() == slot; }
        public boolean func_77557_a(Item item) {
            return switch (this) {
                case ALL -> true;
                case ARMOR -> item instanceof ArmorItem;
                case ARMOR_FEET -> worn(item, EquipmentSlot.FEET);
                case ARMOR_LEGS -> worn(item, EquipmentSlot.LEGS);
                case ARMOR_CHEST -> worn(item, EquipmentSlot.CHEST);
                case ARMOR_HEAD -> worn(item, EquipmentSlot.HEAD);
                case WEAPON -> item instanceof SwordItem;
                case DIGGER -> item instanceof DiggerItem;
                case FISHING_ROD -> item instanceof FishingRodItem;
                case BREAKABLE -> new ItemStack(item).isDamageableItem();
                case BOW -> item instanceof BowItem;
                case WEARABLE -> item instanceof net.minecraft.world.item.Equipable || item instanceof net.minecraft.world.item.BlockItem block && block.getBlock() instanceof net.minecraft.world.item.Equipable;
            };
        }
    }

    /** Enchantment.Rarity */
    public enum Rarity {
        COMMON(10), UNCOMMON(5), RARE(2), VERY_RARE(1);

        private final int weight;
        Rarity(int weight) { this.weight = weight; }
        public int func_185270_a() { return this.weight; }
    }

    public enum HorseArmorType {
        NONE(0, null, ""), IRON(5, "iron", "meo"), GOLD(7, "gold", "goo"), DIAMOND(11, "diamond", "dio");

        private final int protection;
        private final String texture, hash;
        HorseArmorType(int protection, String name, String hash) { this.protection = protection; this.texture = name == null ? null : "textures/entity/horse/armor/horse_armor_" + name + ".png"; this.hash = hash; }
        public int func_188579_a() { return this.ordinal(); }
        public String func_188573_b() { return this.hash; }
        public int func_188578_c() { return this.protection; }
        public String func_188574_d() { return this.texture; }
        public static HorseArmorType func_188575_a(int id) { return values()[Math.clamp(id, 0, 3)]; }
        public static HorseArmorType func_188576_a(Item item) { return item == Items.IRON_HORSE_ARMOR ? IRON : item == Items.GOLDEN_HORSE_ARMOR ? GOLD : item == Items.DIAMOND_HORSE_ARMOR ? DIAMOND : NONE; }
        public static HorseArmorType func_188580_a(ItemStack stack) { return func_188576_a(stack.getItem()); }
        public static boolean func_188577_b(Item item) { return func_188576_a(item) != NONE; }
    }

    public enum SpellType {
        NONE, SUMMON_VEX, FANGS, WOLOLO, DISAPPEAR, BLINDNESS;

        public static SpellType func_193337_a(int id) { return values()[id >= 0 && id < 6 ? id : 0]; }
    }

    /** EntityEggInfo */
    public static final class EggInfo {
        public final Object field_75613_a;
        public final int field_75611_b, field_75612_c;
        public final Object field_151512_d, field_151513_e;

        /** id: 1.7.10 は番号 */
        public EggInfo(Object id, EntityType<?> type) {
            SpawnEggItem egg = SpawnEggItem.byId(type);
            this.field_75613_a = id;
            this.field_75611_b = egg == null ? 0 : egg.getColor(0) & 0xFFFFFF;
            this.field_75612_c = egg == null ? 0 : egg.getColor(1) & 0xFFFFFF;
            this.field_151512_d = Stats.ENTITY_KILLED.get(type);
            this.field_151513_e = Stats.ENTITY_KILLED_BY.get(type);
        }
    }

    public static final class RandomPositionGenerator {
        private static Vec3Compat give(Vec3 found) { return found == null ? null : new Vec3Compat(found.x, found.y, found.z); }
        private static Vec3 take(Object at) { return at instanceof Vec3Compat old ? new Vec3(old.field_72450_a, old.field_72448_b, old.field_72449_c) : (Vec3) at; }
        public static Vec3Compat func_75463_a(PathfinderMob mob, int width, int height) { return give(DefaultRandomPos.getPos(mob, width, height)); }
        public static Vec3Compat func_191377_b(PathfinderMob mob, int width, int height) { return give(LandRandomPos.getPos(mob, width, height)); }
        public static Vec3Compat func_75464_a(PathfinderMob mob, int width, int height, Object at) { return give(DefaultRandomPos.getPosTowards(mob, width, height, take(at), Math.PI / 2.0D)); }
        public static Vec3Compat func_75461_b(PathfinderMob mob, int width, int height, Object at) { return give(DefaultRandomPos.getPosAway(mob, width, height, take(at))); }
    }

    /** ItemRecord の static */
    public static final class Records {
        private static Item disc(String name) { Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("music_disc_" + name)); return item == Items.AIR ? null : item; }
        public static Item func_150926_b(String name) { return disc(name.substring(name.lastIndexOf('.') + 1)); }
        public static Item func_185074_a(SoundEvent sound) { return func_150926_b(sound.getLocation().getPath()); }
    }

    /** BossStatus: 画面の上のボスの体力 */
    public static final class BossStatus {
        public static float field_82828_a;
        public static int field_82826_b;
        public static String field_82827_c;
        public static boolean field_82825_d;
        public static void func_82824_a(net.minecraft.world.entity.LivingEntity boss, boolean color) {
            field_82828_a = boss.getHealth() / boss.getMaxHealth();
            field_82826_b = 100;
            field_82827_c = boss.getDisplayName().getString();
            field_82825_d = color;
        }
    }
}
