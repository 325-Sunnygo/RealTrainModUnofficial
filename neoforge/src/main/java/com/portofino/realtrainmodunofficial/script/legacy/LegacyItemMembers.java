package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** アイテム・NBT の SRG 名 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyItemMembers {
    private LegacyItemMembers() {
    }

    private static CompoundTag tag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    public static final class OfStack {
        /** getItem: 本家で 1 つだったアイテムは同じ物を返す */
        public static Item func_77973_b(ItemStack s) { return LegacyItemForms.family(s.getItem()); }
        /** getItemDamage, getMetadata */
        public static int func_77960_j(ItemStack s) { return LegacyItemForms.damage(s); }
        public static int func_77952_i(ItemStack s) { return LegacyItemForms.damage(s); }
        /** setItemDamage */
        public static void func_77964_b(ItemStack s, int damage) { new jp.ngt.mccompat.ItemStackCompat(s).setItemDamage(damage); }
        /** stackSize */
        public static int field_77994_a(ItemStack s) { return s.getCount(); }
        public static void field_77994_a(ItemStack s, int v) { s.setCount(v); }
        /** animationsToGo */
        public static int field_77992_b(ItemStack s) { return s.getPopTime(); }
        public static void field_77992_b(ItemStack s, int v) { s.setPopTime(v); }
        /** getDisplayName */
        public static String func_82833_r(ItemStack s) { return s.getHoverName().getString(); }
        /** hasDisplayName */
        public static boolean func_82837_s(ItemStack s) { return s.has(DataComponents.CUSTOM_NAME); }
        /** setStackDisplayName */
        public static ItemStack func_151001_c(ItemStack s, String name) { s.set(DataComponents.CUSTOM_NAME, Component.literal(name)); return s; }
        /** clearCustomName */
        public static void func_135074_t(ItemStack s) { s.remove(DataComponents.CUSTOM_NAME); }
        public static boolean func_77969_a(ItemStack s, ItemStack other) { return other != null && ItemStack.isSameItem(s, other) && LegacyItemForms.damage(s) == LegacyItemForms.damage(other); }
        public static boolean func_185136_b(ItemStack s, ItemStack other) { return other != null && LegacyItemForms.family(s.getItem()) == LegacyItemForms.family(other.getItem()); }
        /** getHasSubtypes */
        public static boolean func_77981_g(ItemStack s) { return LegacyItemForms.hasSubtypes(s.getItem()); }
        /** setTagInfo */
        public static void func_77983_a(ItemStack s, String key, Tag value) { CustomData.update(DataComponents.CUSTOM_DATA, s, tag -> tag.put(key, value)); }
        /** getSubCompound */
        public static CompoundTag func_179543_a(ItemStack s, String key) { CompoundTag tag = tag(s); return tag != null && tag.contains(key, 10) ? tag.getCompound(key) : null; }
        /** getOrCreateSubCompound */
        public static CompoundTag func_190925_c(ItemStack s, String key) {
            CompoundTag found = func_179543_a(s, key);
            if (found != null) return found;
            func_77983_a(s, key, new CompoundTag());
            return func_179543_a(s, key);
        }
        /** removeSubCompound */
        public static void func_190919_e(ItemStack s, String key) { CustomData.update(DataComponents.CUSTOM_DATA, s, tag -> tag.remove(key)); }
        /** damageItem */
        public static void func_77972_a(ItemStack s, int amount, LivingEntity entity) { s.hurtAndBreak(amount, entity, net.minecraft.world.entity.EquipmentSlot.MAINHAND); }
        /** attemptDamageItem */
        public static boolean func_96631_a(ItemStack s, int amount, Object random) { s.setDamageValue(s.getDamageValue() + amount); return s.getDamageValue() >= s.getMaxDamage(); }
        /** getRepairCost */
        public static int func_82838_A(ItemStack s) { return s.getOrDefault(DataComponents.REPAIR_COST, 0); }
        public static void func_82841_c(ItemStack s, int cost) { s.set(DataComponents.REPAIR_COST, cost); }
        /** tryPlaceItemIntoWorld */
        public static boolean func_77943_a(ItemStack s, Player player, Level level, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
            BlockPos pos = new BlockPos(x, y, z);
            return s.useOn(new net.minecraft.world.item.context.UseOnContext(level, player, InteractionHand.MAIN_HAND, s, new BlockHitResult(
                new Vec3(x + hitX, y + hitY, z + hitZ), Direction.from3DDataValue(side), pos, false))).consumesAction();
        }
        /** writeToNBT */
        public static CompoundTag func_77955_b(ItemStack s, CompoundTag tag) {
            return LegacyItemForms.save(s, tag);
        }
        /** getItemUseAction */
        public static int func_94608_d(ItemStack s) { return s.getItem() instanceof net.minecraft.world.item.BlockItem ? 0 : 1; }
        /** getEnchantmentTagList */
        public static ListTag func_77986_q(ItemStack s) { return new ListTag(); }
    }

    public static final class StackStatics {
        /** EMPTY */
        public static ItemStack field_190927_a() { return ItemStack.EMPTY; }
        /** areItemStacksEqual */
        public static boolean func_77989_b(ItemStack a, ItemStack b) { return ItemStack.matches(a == null ? ItemStack.EMPTY : a, b == null ? ItemStack.EMPTY : b); }
        /** areItemStackTagsEqual */
        public static boolean func_77970_a(ItemStack a, ItemStack b) { return a == b || a != null && b != null && java.util.Objects.equals(tag(a), tag(b)); }
        public static boolean func_179545_c(ItemStack a, ItemStack b) { return a == b || a != null && b != null && OfStack.func_77969_a(a, b); }
        public static boolean func_185132_d(ItemStack a, ItemStack b) { return a == b || a != null && b != null && ItemStack.isSameItem(a, b); }
        /** copyItemStack */
        public static ItemStack func_77944_b(ItemStack stack) { return stack == null ? null : stack.copy(); }
        /** loadItemStackFromNBT */
        public static ItemStack func_77949_a(CompoundTag tag) {
            ItemStack stack = LegacyItemForms.load(tag);
            return stack.isEmpty() ? null : stack;
        }
    }

    public static final class OfItem {
        /** getUnlocalizedName */
        public static String func_77658_a(Item i) { ResourceLocation id = BuiltInRegistries.ITEM.getKey(i); return "item." + ("minecraft".equals(id.getNamespace()) ? "" : id.getNamespace() + ".") + id.getPath(); }
        /** getItemStackDisplayName */
        public static String func_77653_i(Item i, ItemStack stack) { return i.getName(stack).getString(); }
        /** getItemStackLimit */
        public static int func_77639_j(Item i) { return i.getDefaultMaxStackSize(); }
        /** getMaxDamage */
        public static int func_77612_l(Item i) { return i.components().getOrDefault(DataComponents.MAX_DAMAGE, 0); }
        /** isDamageable */
        public static boolean func_77645_m(Item i) { return func_77612_l(i) > 0; }
        /** getHasSubtypes */
        public static boolean func_77614_k(Item i) { return LegacyItemForms.hasSubtypes(i); }
        /** getMetadata */
        public static int func_77647_b(Item i, int damage) { return LegacyItemForms.hasSubtypes(i) ? damage : 0; }
        /** getSubItems */
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static void func_150895_a(Item i, Object tab, Object list) { LegacyItemForms.subItems(i).forEach(stack -> ((java.util.List) list).add(new jp.ngt.mccompat.ItemStackCompat(stack))); }
        /** getCreativeTab */
        public static Object func_77640_w(Item i) { return null; }
        /** getIconString */
        public static String func_111208_A(Item i) { ResourceLocation id = BuiltInRegistries.ITEM.getKey(i); return "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString(); }
        /** getSpriteNumber */
        public static int func_94901_k(Item i) { return 1; }
        /** getColorFromItemStack */
        public static int func_82790_a(Item i, ItemStack stack, int pass) { return 0xFFFFFF; }
        /** getPotionEffect */
        public static String func_150896_i(Item i, ItemStack stack) { return ""; }
        /** getRarity */
        public static Object func_77613_e(Item i, ItemStack stack) { return stack.getRarity(); }
        /** isFull3D */
        public static boolean func_77662_d(Item i) { return i.components().has(DataComponents.TOOL) || i.components().has(DataComponents.ATTRIBUTE_MODIFIERS); }
    }

    public static final class ItemStatics {
        /** getItemById */
        public static Item func_150899_d(int id) { return LegacyItemForms.item(id); }
        /** getIdFromItem */
        public static int func_150891_b(Item item) { return item == null ? 0 : LegacyItemForms.id(item); }
        /** getItemFromBlock */
        public static Item func_150898_a(Block block) { return LegacyItemForms.ofBlock(block); }
        /** itemRegistry */
        public static Object field_150901_e() { return jp.ngt.mccompat.LegacyRegistry.ITEMS; }
        /** getByNameOrId */
        public static Item func_111206_d(String name) {
            try {
                return LegacyItemForms.item(Integer.parseInt(name));
            } catch (NumberFormatException e) {
                return LegacyItemForms.item(name);
            }
        }
    }

    public static final class OfCompound {
        /** tagMap */
        public static Object field_74784_a(CompoundTag t) { return t.getAllKeys().stream().collect(java.util.stream.Collectors.toMap(k -> k, t::get)); }
        public static java.util.UUID func_186857_a(CompoundTag t, String key) { return new java.util.UUID(t.getLong(key + "Most"), t.getLong(key + "Least")); }
        public static boolean func_186855_b(CompoundTag t, String key) { return t.contains(key + "Most", 99) && t.contains(key + "Least", 99); }
        /** getSize */
        public static int func_186856_d(CompoundTag t) { return t.size(); }
    }

    public static final class OfList {
        /** isEmpty */
        public static boolean func_82582_d(ListTag t) { return t.isEmpty(); }
        /** get */
        public static Object func_179238_g(ListTag t, int index) { Tag tag = t.get(index); return tag instanceof CompoundTag compound ? new NBTTagCompound(compound) : tag; }
        /** getIntAt */
        public static int func_186858_c(ListTag t, int index) { return t.getInt(index); }
        public static int[] func_150306_c(ListTag t, int index) { return t.getIntArray(index); }
    }
}
