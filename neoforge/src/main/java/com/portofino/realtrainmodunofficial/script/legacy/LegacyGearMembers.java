package com.portofino.realtrainmodunofficial.script.legacy;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.LegacyItemForms;
import jp.ngt.mccompat.item.ArmorMaterial;
import jp.ngt.mccompat.item.ToolMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** アイテム・容れ物・ポーション・エンチャントの残り */
public final class LegacyGearMembers {
    private LegacyGearMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(ContainerHelper.class, null, HelperStatics.class);
        registry.add(SimpleContainer.class, OfSimple.class, null);
        registry.add(MobEffect.class, OfPotion.class, PotionStatics.class);
        registry.add(MobEffectInstance.class, OfEffect.class, null);
        registry.add(AbstractContainerMenu.class, OfMenu.class, MenuStatics.class);
        registry.add(net.minecraft.world.inventory.AnvilMenu.class, OfAnvil.class, null);
        registry.add(net.minecraft.world.inventory.EnchantmentMenu.class, OfEnchanting.class, null);
        registry.add(CraftingContainer.class, OfCrafting.class, null);
        registry.add(CraftingMenu.class, OfGrid.class, null);
        registry.add(InventoryMenu.class, OfGrid.class, null);
        registry.add(MerchantContainer.class, OfMerchant.class, null);
        registry.add(PlayerEnderChestContainer.class, OfEnderChest.class, null);
        registry.add(Slot.class, OfSlot.class, null);
        registry.add(WorldlyContainer.class, OfSided.class, null);
        registry.add(ArmorItem.class, OfArmor.class, ArmorStatics.class);
        registry.add(ArrowItem.class, OfArrow.class, null);
        registry.add(BannerItem.class, null, BannerStatics.class);
        registry.add(BlockItem.class, OfBlockItem.class, null);
        registry.add(BucketItem.class, OfBucket.class, null);
        registry.add(CreativeModeTab.class, OfTab.class, null);
        registry.add(TieredItem.class, OfTool.class, null);
        registry.add(HoeItem.class, OfTool.class, null);
        registry.add(SwordItem.class, OfTool.class, null);
        registry.add(net.minecraft.world.item.DoubleHighBlockItem.class, null, DoorStatics.class);
        registry.add(net.minecraft.world.item.DyeItem.class, null, DyeStatics.class);
        registry.add(net.minecraft.world.item.EnchantedBookItem.class, OfBook.class, BookStatics.class);
        registry.add(net.minecraft.world.item.FireworkStarItem.class, null, FireworkStatics.class);
        registry.add(Item.class, OfItem.class, ItemStatics.class);
        registry.add(ItemStack.class, OfStack.class, StackStatics.class);
        registry.add(LeadItem.class, null, LeadStatics.class);
        registry.add(MapItem.class, OfMap.class, MapStatics.class);
        registry.add(Rarity.class, OfRarity.class, null);
        registry.add(SpawnEggItem.class, null, SpawnEggStatics.class);
        registry.add(net.minecraft.world.item.WritableBookItem.class, null, WritableStatics.class);
        registry.add(net.minecraft.world.item.WrittenBookItem.class, null, WrittenStatics.class);
        registry.add(Potion.class, OfPotionType.class, PotionTypeStatics.class);
        registry.add(net.minecraft.world.item.PotionItem.class, OfPotionItem.class, PotionItemStatics.class);
        registry.add(net.minecraft.world.item.alchemy.PotionBrewing.class, null, BrewingStatics.class);
        registry.add(Ingredient.class, OfIngredient.class, IngredientStatics.class);
        registry.add(Recipe.class, OfRecipe.class, null);
        registry.add(Enchantment.class, OfEnchantment.class, EnchantmentStatics.class);
        registry.add(EnchantmentHelper.class, null, HelperEnchantStatics.class);
    }

    private static ListTag list(CompoundTag tag) {
        return tag.getList("Items", Tag.TAG_COMPOUND);
    }

    /** UUID で見分けていた物の、今の名前 */
    static net.minecraft.resources.ResourceLocation id(java.util.UUID id) {
        return net.minecraft.resources.ResourceLocation.withDefaultNamespace(id.toString());
    }

    static java.util.UUID uuid(net.minecraft.resources.ResourceLocation id) {
        return id.getPath().matches("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}") ? java.util.UUID.fromString(id.getPath()) : java.util.UUID.nameUUIDFromBytes(id.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    public static final class HelperStatics {
        public static CompoundTag func_191282_a(CompoundTag tag, NonNullList<ItemStack> items) { return func_191281_a(tag, items, true); }
        public static CompoundTag func_191281_a(CompoundTag tag, NonNullList<ItemStack> items, boolean empty) { return ContainerHelper.saveAllItems(tag, items, empty, LegacyMobMembers.registries()); }
        public static void func_191283_b(CompoundTag tag, NonNullList<ItemStack> items) {
            for (Tag entry : list(tag)) {
                int slot = ((CompoundTag) entry).getByte("Slot") & 255;
                if (slot < items.size()) items.set(slot, LegacyItemForms.load((CompoundTag) entry));
            }
        }
    }

    public static final class OfSimple {
        public static void func_110133_a(SimpleContainer c, String name) { }
    }

    public static final class OfPotion {
        public static boolean func_76397_a(MobEffect p, int duration, int amplifier) { return p.shouldApplyEffectTickThisTick(duration, amplifier); }
        public static Map<?, ?> func_111186_k(MobEffect p) { Map<Object, Object> result = new LinkedHashMap<>(); p.createModifiers(0, (attribute, modifier) -> result.put(attribute.value(), modifier)); return result; }
        public static void func_111187_a(MobEffect p, LivingEntity e, AttributeMap map, int amplifier) { p.removeAttributeModifiers(map); }
        public static void func_111185_a(MobEffect p, LivingEntity e, AttributeMap map, int amplifier) { p.addAttributeModifiers(map, amplifier); }
        public static double func_111183_a(MobEffect p, int amplifier, AttributeModifier modifier) { return modifier.amount() * (amplifier + 1); }
        public static void func_76402_a(MobEffect p, LivingEntity source, LivingEntity target, int amplifier, double amount) { p.applyInstantenousEffect(source, source, target, amplifier, amount); }
    }

    public static final class PotionStatics {
        public static Object field_188414_b() { return BuiltInRegistries.MOB_EFFECT; }
        public static MobEffect[] field_76425_a() {
            MobEffect[] result = new MobEffect[32];
            for (int i = 1; i < 24; i++) result[i] = LegacyMobMembers.PotionStatics.func_188412_a(i);
            return result;
        }
        public static MobEffect field_76434_w() { return LegacyMobMembers.PotionStatics.func_188412_a(21); }
    }

    public static final class OfEffect {
        public static void func_76457_b(MobEffectInstance e, LivingEntity target) { e.getEffect().value().applyEffectTick(target, e.getAmplifier()); }
    }

    public static final class OfMenu {
        public static List<ItemStack> field_75153_a(AbstractContainerMenu m) { return m.getItems(); }
        public static Slot func_75147_a(AbstractContainerMenu m, Container inventory, int index) { return m.slots.stream().filter(s -> s.container == inventory && s.getContainerSlot() == index).findFirst().orElse(null); }
        public static void func_75141_a(AbstractContainerMenu m, int slot, ItemStack stack) { m.getSlot(slot).set(stack == null ? ItemStack.EMPTY : stack); }
        public static void func_190896_a(AbstractContainerMenu m, List<?> items) { for (int i = 0; i < items.size(); i++) func_75141_a(m, i, ItemStackCompat.unwrap(items.get(i))); }
        public static void func_75131_a(AbstractContainerMenu m, Object[] items) { for (int i = 0; i < items.length; i++) func_75141_a(m, i, ItemStackCompat.unwrap(items[i])); }
        public static short func_75136_a(AbstractContainerMenu m, Object inventory) { return (short) m.incrementStateId(); }
        public static boolean func_75129_b(AbstractContainerMenu m, Player p) { return true; }
        public static void func_75128_a(AbstractContainerMenu m, Player p, boolean allowed) { }
        public static ItemStack func_75144_a(AbstractContainerMenu m, int slot, int button, int mode, Player p) { m.clicked(slot, button, ClickType.values()[mode], p); return m.getCarried(); }
    }

    public static final class MenuStatics {
        public static void func_94525_a(java.util.Set<Slot> slots, int mode, ItemStack stack, int carried) { stack.setCount(Math.min(stack.getMaxStackSize(), AbstractContainerMenu.getQuickCraftPlaceCount(slots, mode, stack) + carried)); }
        public static boolean func_94528_d(int mode) { return mode == 0 || mode == 1; }
    }

    public static final class OfAnvil {
        public static int field_82854_e(net.minecraft.world.inventory.AnvilMenu m) { return m.getCost(); }
    }

    public static final class OfEnchanting {
        public static Container field_75168_e(net.minecraft.world.inventory.EnchantmentMenu m) { return m.getSlot(0).container; }
        public static int field_178149_f(net.minecraft.world.inventory.EnchantmentMenu m) { return m.getEnchantmentSeed(); }
        public static long field_75166_f(net.minecraft.world.inventory.EnchantmentMenu m) { return m.getEnchantmentSeed(); }
    }

    public static final class OfCrafting {
        public static ItemStack func_70463_b(CraftingContainer c, int column, int row) { return column < 0 || column >= c.getWidth() || row < 0 || row >= c.getHeight() ? ItemStack.EMPTY : c.getItem(column + row * c.getWidth()); }
    }

    /** 作業台と手元の 2×2 */
    public static final class OfGrid {
        public static Container field_75162_e(AbstractContainerMenu m) { return m.getSlot(1).container; }
        public static Container field_75160_f(AbstractContainerMenu m) { return m.getSlot(0).container; }
        public static Container field_75181_e(AbstractContainerMenu m) { return m.getSlot(1).container; }
        public static Container field_75179_f(AbstractContainerMenu m) { return m.getSlot(0).container; }
    }

    public static final class OfMerchant {
        public static Object func_70468_h(MerchantContainer c) { return c.getActiveOffer(); }
    }

    public static final class OfEnderChest {
        public static void func_70486_a(PlayerEnderChestContainer c, ListTag tag) {
            c.clearContent();
            for (Tag entry : tag) c.setItem(((CompoundTag) entry).getByte("Slot") & 255, LegacyItemForms.load((CompoundTag) entry));
        }
        public static ListTag func_70487_g(PlayerEnderChestContainer c) { return c.createTag(LegacyMobMembers.registries()); }
    }

    public static final class OfSlot {
        public static String func_178171_c(Slot s) { return s.getNoItemIcon() == null ? null : s.getNoItemIcon().getSecond().toString(); }
        public static boolean func_75217_a(Slot s, Container inventory, int index) { return s.container == inventory && s.getContainerSlot() == index; }
        public static void func_82870_a(Slot s, Player p, ItemStack stack) { s.onTake(p, stack); }
    }

    public static final class OfSided {
        public static int[] func_94128_d(WorldlyContainer c, int side) { return c.getSlotsForFace(Direction.from3DDataValue(side)); }
        public static boolean func_102007_a(WorldlyContainer c, int slot, ItemStack stack, int side) { return c.canPlaceItemThroughFace(slot, stack, Direction.from3DDataValue(side)); }
        public static boolean func_102008_b(WorldlyContainer c, int slot, ItemStack stack, int side) { return c.canTakeItemThroughFace(slot, stack, Direction.from3DDataValue(side)); }
    }

    public static final class OfArmor {
        public static EquipmentSlot field_77881_a(ArmorItem i) { return i.getEquipmentSlot(); }
        public static int field_77879_b(ArmorItem i) { return i.getDefense(); }
        public static float field_189415_e(ArmorItem i) { return i.getToughness(); }
        public static int field_77880_c(ArmorItem i) { return List.of(ArmorMaterial.LEATHER, ArmorMaterial.CHAIN, ArmorMaterial.IRON, ArmorMaterial.DIAMOND, ArmorMaterial.GOLD).indexOf(func_82812_d(i)); }
        public static EquipmentSlot func_185083_B_(ArmorItem i) { return i.getEquipmentSlot(); }
        public static ArmorMaterial func_82812_d(ArmorItem i) { return ArmorMaterial.of(i.getMaterial()); }
        public static boolean func_82816_b_(ArmorItem i, ItemStack stack) { return stack.has(DataComponents.DYED_COLOR); }
        public static int func_82814_b(ArmorItem i, ItemStack stack) { return DyedItemColor.getOrDefault(stack, func_77880(i) ? DyedItemColor.LEATHER_COLOR : 0xFFFFFF) & 0xFFFFFF; }
        private static boolean func_77880(ArmorItem i) { return func_82812_d(i) == ArmorMaterial.LEATHER; }
        public static void func_82815_c(ArmorItem i, ItemStack stack) { stack.remove(DataComponents.DYED_COLOR); }
    }

    public static final class ArmorStatics {
        public static ItemStack func_185082_a(net.minecraft.core.dispenser.BlockSource source, ItemStack stack) { ArmorItem.dispenseArmor(source, stack); return stack; }
    }

    public static final class OfArrow {
        public static Entity func_185052_a(ArrowItem i, Level w, ItemStack stack, LivingEntity shooter) { return i.createArrow(w, stack, shooter, null); }
    }

    public static final class BannerStatics {
        public static ItemStack func_190910_a(DyeColor color, ListTag patterns) { return new ItemStack(net.minecraft.world.level.block.BannerBlock.byColor(color)); }
        public static DyeColor func_179225_h(ItemStack stack) { return stack.getItem() instanceof BannerItem banner ? banner.getColor() : DyeColor.BLACK; }
    }

    private static UseOnContext context(Player p, Level w, InteractionHand hand, ItemStack stack, BlockPos pos, Direction side, float x, float y, float z) {
        return new UseOnContext(w, p, hand, stack, new BlockHitResult(new Vec3(pos.getX() + x, pos.getY() + y, pos.getZ() + z), side, pos, false)) { };
    }

    public static final class OfBlockItem {
        public static boolean func_179222_a(BlockItem i, Level w, BlockPos pos, Direction side, Player p, ItemStack stack) {
            var context = new net.minecraft.world.item.context.BlockPlaceContext(context(p, w, InteractionHand.MAIN_HAND, stack, pos, side, 0.5F, 0.5F, 0.5F));
            return context.canPlace() && i.getBlock().defaultBlockState().canSurvive(w, context.getClickedPos());
        }
        public static boolean func_150936_a(BlockItem i, Level w, int x, int y, int z, int side, Player p, ItemStack stack) { return func_179222_a(i, w, new BlockPos(x, y, z), Direction.from3DDataValue(side), p, stack); }
    }

    public static final class OfBucket {
        public static boolean func_180616_a(BucketItem i, Player p, Level w, BlockPos pos) { return i.emptyContents(p, w, pos, null); }
        public static boolean func_77875_a(BucketItem i, Level w, int x, int y, int z) { return i.emptyContents(null, w, new BlockPos(x, y, z), null); }
    }

    public static final class OfTab {
        public static Object[] func_111225_m(CreativeModeTab t) { return new Object[0]; }
        public static boolean func_111226_a(CreativeModeTab t, Object type) { return false; }
        private static String key(CreativeModeTab t) { ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(t); return id == null ? "" : id.getPath(); }
        public static String func_78013_b(CreativeModeTab t) { return key(t); }
        public static String func_78024_c(CreativeModeTab t) { return "itemGroup." + key(t); }
        public static ItemStack func_78016_d(CreativeModeTab t) { return t.getIconItem(); }
        public static String func_78015_f(CreativeModeTab t) { return t.getBackgroundTexture().getPath().replaceAll(".*/", ""); }
    }

    public static final class OfTool {
        public static String func_77861_e(TieredItem i) { return func_150913_i(i).toString(); }
        public static String func_77842_f(TieredItem i) { return func_150913_i(i).toString(); }
        public static String func_150932_j(TieredItem i) { return func_150913_i(i).toString(); }
        public static ToolMaterial func_150913_i(TieredItem i) { return ToolMaterial.of(i.getTier()); }
        public static float func_150931_i(TieredItem i) { return i.getTier().getAttackDamageBonus(); }
    }

    public static final class DoorStatics {
        public static void func_179235_a(Level w, BlockPos pos, Direction facing, Block door, boolean right) {
            BlockState state = door.defaultBlockState().setValue(DoorBlock.FACING, facing).setValue(DoorBlock.HINGE,
                right ? net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT : net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT);
            w.setBlock(pos, state.setValue(DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 2);
            w.setBlock(pos.above(), state.setValue(DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
            w.updateNeighborsAt(pos, door);
            w.updateNeighborsAt(pos.above(), door);
        }
        public static void func_150924_a(Level w, int x, int y, int z, int side, Block door) { func_179235_a(w, new BlockPos(x, y, z), new Direction[]{Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH}[side & 3], door, false); }
    }

    public static final class DyeStatics {
        public static int[] field_150922_c() { int[] result = new int[16]; for (int i = 0; i < 16; i++) result[i] = DyeColor.byId(15 - i).getFireworkColor(); return result; }
        public static boolean func_179234_a(ItemStack stack, Level w, BlockPos pos) { return BoneMealItem.growCrop(stack, w, pos); }
        public static boolean func_150919_a(ItemStack stack, Level w, int x, int y, int z) { return func_179234_a(stack, w, new BlockPos(x, y, z)); }
        public static void func_180617_a(Level w, BlockPos pos, int amount) { BoneMealItem.addGrowthParticles(w, pos, amount == 0 ? 15 : amount); }
        public static void func_150918_a(Level w, int x, int y, int z, int amount) { func_180617_a(w, new BlockPos(x, y, z), amount); }
    }

    public static final class OfBook {
        public static void func_92113_a(Item i, Object enchantment, List<Object> out) {
            Holder<Enchantment> found = LegacyMobMembers.enchantment(enchantment);
            for (int level = found.value().getMinLevel(); level <= found.value().getMaxLevel(); level++) out.add(new ItemStackCompat(net.minecraft.world.item.EnchantedBookItem.createForEnchantment(new EnchantmentInstance(found, level))));
        }
    }

    public static final class BookStatics {
        public static ListTag func_92110_g(ItemStack stack) {
            ListTag result = new ListTag();
            EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet().forEach(e -> {
                CompoundTag tag = new CompoundTag();
                tag.putShort("id", (short) LegacyMobMembers.EnchantmentStatics.func_185258_b(e.getKey().value()));
                tag.putShort("lvl", (short) e.getIntValue());
                result.add(tag);
            });
            return result;
        }
        public static void func_92115_a(ItemStack stack, EnchantmentInstance data) { stack.enchant(data.enchantment, data.level); }
    }

    public static final class FireworkStatics {
        public static Tag func_150903_a(ItemStack stack, String name) { CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag(); return tag.getCompound("Explosion").get(name); }
        public static void func_150902_a(CompoundTag tag, List<String> out) { out.add(tag.getByte("Type") + " " + java.util.Arrays.toString(tag.getIntArray("Colors"))); }
    }

    private static EquipmentSlot slot(Object value) {
        return value instanceof EquipmentSlot slot ? slot : EquipmentSlot.MAINHAND;
    }

    private static Multimap<String, AttributeModifier> attributes(ItemStack stack, Object slot) {
        Multimap<String, AttributeModifier> result = HashMultimap.create();
        stack.forEachModifier(slot(slot), (attribute, modifier) -> result.put(attribute.value().getDescriptionId(), modifier));
        return result;
    }

    public static final class OfItem {
        private static FoodProperties food(Item i) { return i.components().get(DataComponents.FOOD); }
        public static int field_77855_a(Item i) { return food(i) == null ? 32 : food(i).eatDurationTicks(); }
        public static int func_150905_g(Item i, ItemStack stack) { return food(i) == null ? 0 : food(i).nutrition(); }
        public static float func_150906_h(Item i, ItemStack stack) { return food(i) == null || food(i).nutrition() == 0 ? 0.0F : food(i).saturation() / food(i).nutrition() / 2.0F; }
        public static boolean func_77845_h(Item i) { return i.getDefaultInstance().is(net.minecraft.tags.ItemTags.WOLF_FOOD); }
        public static Object func_180614_a(Item i, Player p, Level w, BlockPos pos, InteractionHand hand, Direction side, float x, float y, float z) { return i.useOn(context(p, w, hand, p.getItemInHand(hand), pos, side, x, y, z)); }
        public static boolean func_77648_a(Item i, ItemStack stack, Player p, Level w, int x, int y, int z, int side, float hx, float hy, float hz) {
            return i.useOn(context(p, w, InteractionHand.MAIN_HAND, stack, new BlockPos(x, y, z), Direction.from3DDataValue(side), hx, hy, hz)).consumesAction();
        }
        public static boolean func_150897_b(Item i, BlockState state) { return i.isCorrectToolForDrops(i.getDefaultInstance(), state); }
        public static void func_77624_a(Item i, ItemStack stack, Object worldOrPlayer, List<Object> out, Object flag) {
            List<Component> lines = new ArrayList<>();
            i.appendHoverText(stack, Item.TooltipContext.EMPTY, lines, net.minecraft.world.item.TooltipFlag.NORMAL);
            lines.forEach(line -> out.add(line.getString()));
        }
        public static boolean func_82788_x(Item i) { return !(i instanceof TieredItem); }
        public static Object func_111205_h(Item i, Object slot) { return attributes(i.getDefaultInstance(), slot); }
        public static boolean func_150894_a(Item i, ItemStack stack, Level w, Block block, int x, int y, int z, LivingEntity e) { return i.mineBlock(stack, w, w.getBlockState(new BlockPos(x, y, z)), new BlockPos(x, y, z), e); }
        public static boolean func_150892_m(Item i, ItemStack stack) { return LegacyMobMembers.registries() != null && stack.is(Items.NETHER_WART); }
        public static int field_77841_a(Item i) { return i == Items.CHEST_MINECART ? 1 : i == Items.FURNACE_MINECART ? 2 : i == Items.TNT_MINECART ? 3 : i == Items.HOPPER_MINECART ? 5 : i == Items.COMMAND_BLOCK_MINECART ? 6 : 0; }
    }

    public static final class ItemStatics {
        public static Item field_151135_aq() { return Items.OAK_DOOR; }
    }

    public static final class OfStack {
        public static Object func_179546_a(ItemStack s, Player p, Level w, BlockPos pos, InteractionHand hand, Direction side, float x, float y, float z) { return s.useOn(context(p, w, hand, s, pos, side, x, y, z)); }
        public static Object func_111283_C(ItemStack s, EquipmentSlot slot) { return attributes(s, slot); }
        public static void func_185129_a(ItemStack s, String name, AttributeModifier modifier, EquipmentSlot slot) {
            var attribute = BuiltInRegistries.ATTRIBUTE.holders().filter(holder -> holder.value().getDescriptionId().endsWith(name) || holder.key().location().getPath().equals(name)).findFirst();
            attribute.ifPresent(found -> s.set(DataComponents.ATTRIBUTE_MODIFIERS, s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
                .withModifierAdded(found, modifier, slot == null ? net.minecraft.world.entity.EquipmentSlotGroup.ANY : net.minecraft.world.entity.EquipmentSlotGroup.bySlot(slot))));
        }
        private static boolean allowed(ItemStack s, net.minecraft.core.component.DataComponentType<net.minecraft.world.item.AdventureModePredicate> type, Block block) {
            var predicate = s.get(type);
            ServerLevel w = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer() == null ? null : net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().overworld();
            return predicate != null && w != null && predicate.test(new net.minecraft.world.level.block.state.pattern.BlockInWorld(w, BlockPos.ZERO, false) {
                @Override
                public BlockState getState() {
                    return block.defaultBlockState();
                }
            });
        }
        public static boolean func_179544_c(ItemStack s, Block block) { return allowed(s, DataComponents.CAN_BREAK, block); }
        public static boolean func_179547_d(ItemStack s, Block block) { return allowed(s, DataComponents.CAN_PLACE_ON, block); }
        public static void func_77963_c(ItemStack s, CompoundTag tag) { ItemStack other = LegacyItemForms.load(tag); func_150996_a(s, other.getItem()); s.setCount(other.getCount()); s.applyComponents(other.getComponentsPatch()); }
        public static void func_150999_a(ItemStack s, Level w, Block block, int x, int y, int z, Player p) { s.mineBlock(w, w.getBlockState(new BlockPos(x, y, z)), new BlockPos(x, y, z), p); }
        public static void func_150996_a(ItemStack s, Item item) { ((com.portofino.realtrainmodunofficial.mixin.ItemStackAccessor) (Object) s).rtmu$setItem(item); }
    }

    public static final class StackStatics {
        public static Object field_111284_a() { return new java.text.DecimalFormat("#.##"); }
    }

    public static final class LeadStatics {
        public static boolean func_180618_a(Player p, Level w, BlockPos pos) { return LeadItem.bindPlayerMobs(p, w, pos).consumesAction(); }
        public static boolean func_150909_a(Player p, Level w, int x, int y, int z) { return func_180618_a(p, w, new BlockPos(x, y, z)); }
    }

    public static final class OfMap {
        public static MapItemSavedData func_77873_a(MapItem i, ItemStack stack, Level w) { return MapItem.getSavedData(stack, w); }
    }

    public static final class MapStatics {
        public static ItemStack func_190906_a(Level w, double x, double z, byte scale, boolean tracking, boolean unlimited) { return MapItem.create(w, (int) x, (int) z, scale, tracking, unlimited); }
        public static MapItemSavedData func_150912_a(int id, Level w) { return w.getMapData(new net.minecraft.world.level.saveddata.maps.MapId(id)); }
        public static int func_190907_h(ItemStack stack) { return stack.getOrDefault(DataComponents.MAP_COLOR, net.minecraft.world.item.component.MapItemColor.DEFAULT).rgb(); }
    }

    public static final class OfRarity {
        public static Object field_77937_e(Rarity r) { return switch (r) { case COMMON -> net.minecraft.ChatFormatting.WHITE; case UNCOMMON -> net.minecraft.ChatFormatting.YELLOW; case RARE -> net.minecraft.ChatFormatting.AQUA; default -> net.minecraft.ChatFormatting.LIGHT_PURPLE; }; }
        public static String field_77934_f(Rarity r) { return r.name().charAt(0) + r.name().substring(1).toLowerCase(java.util.Locale.ROOT); }
    }

    public static final class SpawnEggStatics {
        public static void func_185079_a(Level w, Player p, ItemStack stack, Entity e) { EntityType.updateCustomEntityTag(w, p, e, stack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY)); }
        public static Entity func_77840_a(Level w, ResourceLocation id, double x, double y, double z) {
            return w instanceof ServerLevel level ? BuiltInRegistries.ENTITY_TYPE.get(id).spawn(level, BlockPos.containing(x, y, z), MobSpawnType.SPAWN_EGG) : null;
        }
        public static void func_185078_a(ItemStack stack, ResourceLocation id) { CompoundTag tag = new CompoundTag(); tag.putString("id", id.toString()); stack.set(DataComponents.ENTITY_DATA, CustomData.of(tag)); }
        public static ResourceLocation func_190908_h(ItemStack stack) { return stack.getItem() instanceof SpawnEggItem egg ? BuiltInRegistries.ENTITY_TYPE.getKey(egg.getType(stack)) : null; }
    }

    public static final class WritableStatics {
        public static boolean func_150930_a(CompoundTag tag) {
            return tag != null && tag.contains("pages", Tag.TAG_LIST) && tag.getList("pages", Tag.TAG_STRING).stream().allMatch(page -> page.getAsString().length() <= 32767);
        }
    }

    public static final class WrittenStatics {
        public static boolean func_77828_a(CompoundTag tag) { return WritableStatics.func_150930_a(tag) && tag.contains("title", Tag.TAG_STRING) && tag.getString("title").length() <= 32 && tag.contains("author", Tag.TAG_STRING); }
        public static int func_179230_h(ItemStack stack) { var book = stack.get(DataComponents.WRITTEN_BOOK_CONTENT); return book == null ? 0 : book.generation(); }
    }

    public static final class OfPotionType {
        public static String func_185174_b(Potion p, String prefix) { return prefix + BuiltInRegistries.POTION.getKey(p).getPath(); }
    }

    public static final class PotionTypeStatics {
        public static Object field_185176_a() { return BuiltInRegistries.POTION; }
        public static Potion func_185168_a(String name) { return BuiltInRegistries.POTION.get(ResourceLocation.parse(name)); }
        public static Potion field_185229_a() { return BuiltInRegistries.POTION.get(ResourceLocation.withDefaultNamespace("water")); }
    }

    public static final class OfPotionItem {
        public static List<MobEffectInstance> func_77832_l(Item i, ItemStack stack) { List<MobEffectInstance> result = new ArrayList<>(); stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().forEach(result::add); return result; }
        public static List<MobEffectInstance> func_77834_f(Item i, int meta) { return BrewingStatics.func_77917_b(meta, false); }
        public static int func_77620_a(Item i, int meta) { return BrewingStatics.func_77915_a(meta, false); }
        public static boolean func_77833_h(Item i, int meta) { return func_77834_f(i, meta).stream().anyMatch(e -> e.getEffect().value().isInstantenous()); }
    }

    public static final class PotionItemStatics {
        public static boolean func_77831_g(int meta) { return (meta & 16384) != 0; }
    }

    /** 1.7.10 のポーションの番号 */
    public static final class BrewingStatics {
        private static final int[] EFFECTS = {0, 10, 1, 12, 19, 6, 16, 0, 18, 5, 2, 0, 7, 13, 14, 0};

        public static boolean func_77914_a(int meta, int bit) { return (meta & 1 << bit) != 0; }
        public static int func_77909_a(int meta) { return (func_77914_a(meta, 5) ? 16 : 0) | (func_77914_a(meta, 4) ? 8 : 0) | (func_77914_a(meta, 3) ? 4 : 0) | (func_77914_a(meta, 2) ? 2 : 0) | (func_77914_a(meta, 1) ? 1 : 0); }
        public static List<MobEffectInstance> func_77917_b(int meta, boolean all) {
            MobEffect effect = LegacyMobMembers.PotionStatics.func_188412_a(EFFECTS[meta & 15]);
            if (effect == null) return null;
            boolean strong = (meta & 32) != 0, extended = (meta & 64) != 0;
            int duration = effect.isInstantenous() ? 1 : (effect.isBeneficial() ? 3600 : 1800) * (extended ? 8 : 3) / 3 / (strong ? 2 : 1);
            if ((meta & 16384) != 0 && !effect.isInstantenous()) duration = duration * 3 / 4;
            return List.of(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration, strong ? 1 : 0));
        }
        public static int func_77911_a(Collection<?> effects) { return effects == null || effects.isEmpty() ? 0x385DC6 : PotionContents.getColorOptional(effects.stream().map(MobEffectInstance.class::cast).toList()).orElse(0x385DC6) & 0xFFFFFF; }
        public static int func_77915_a(int meta, boolean cached) { return func_77911_a(func_77917_b(meta, false)); }
        public static String func_77905_c(int meta) { return "potion.prefix." + new String[]{"mundane", "uninteresting", "bland", "clear", "milky", "diffuse", "artless", "thin", "awkward", "flat", "bulky", "bungling", "buttered", "smooth", "suave", "debonair", "thick", "elegant", "fancy", "charming", "dashing", "refined", "cordial", "sparkling", "potent", "foul", "odorless", "rank", "harsh", "acrid", "gross", "stinky"}[func_77909_a(meta)]; }
        /** 材料の式: ±桁 と &条件 */
        public static int func_77913_a(int meta, String formula) {
            int result = meta;
            for (java.util.regex.Matcher m = java.util.regex.Pattern.compile("([-+!&])(\\d+)").matcher(formula); m.find(); ) {
                int bit = 1 << Integer.parseInt(m.group(2));
                switch (m.group(1).charAt(0)) {
                    case '-' -> result &= ~bit;
                    case '+' -> result |= bit;
                    case '!' -> result ^= bit;
                    default -> { if ((result & bit) == 0) return 0; }
                }
            }
            return result & 32767;
        }
        public static int func_77908_a(int meta, int a, int b, int c, int d, int e) { return (func_77914_a(meta, a) ? 16 : 0) | (func_77914_a(meta, b) ? 8 : 0) | (func_77914_a(meta, c) ? 4 : 0) | (func_77914_a(meta, d) ? 2 : 0) | (func_77914_a(meta, e) ? 1 : 0); }
    }

    public static final class OfIngredient {
        public static ItemStack[] func_193365_a(Ingredient i) { return i.getItems(); }
        public static Object func_194139_b(Ingredient i) { return i.getStackingIds(); }
    }

    public static final class IngredientStatics {
        public static Object field_193370_a() { return Ingredient.EMPTY; }
        public static Ingredient func_193367_a(Item item) { return Ingredient.of(item); }
        public static Ingredient func_193368_a(Item... items) { return Ingredient.of(items); }
        public static Ingredient func_193369_a(ItemStack... stacks) { return Ingredient.of(stacks); }
    }

    public static final class OfRecipe {
        private static CraftingInput input(CraftingContainer c) { return c.asCraftInput(); }
        @SuppressWarnings("unchecked")
        public static boolean func_77569_a(Recipe<?> r, CraftingContainer c, Level w) { return ((Recipe<CraftingInput>) r).matches(input(c), w); }
        @SuppressWarnings("unchecked")
        public static ItemStack func_77572_b(Recipe<?> r, CraftingContainer c) { return ((Recipe<CraftingInput>) r).assemble(input(c), LegacyMobMembers.registries()); }
        @SuppressWarnings("unchecked")
        public static List<ItemStack> func_179532_b(Recipe<?> r, CraftingContainer c) { return ((Recipe<CraftingInput>) r).getRemainingItems(input(c)); }
        public static boolean func_194133_a(Recipe<?> r, int width, int height) { return r.canCraftInDimensions(width, height); }
        public static List<Ingredient> func_192400_c(Recipe<?> r) { return r.getIngredients(); }
        public static String func_193358_e(Recipe<?> r) { return r.getGroup(); }
        public static int func_77570_a(Recipe<?> r) { return r.getIngredients().size(); }
    }

    public static final class OfEnchantment {
        public static List<ItemStack> func_185260_a(Enchantment e, LivingEntity entity) { return new ArrayList<>(e.getSlotItems(entity).values()); }
        public static String field_77351_y(Enchantment e) { return func_77324_c(e); }
        public static String func_77324_c(Enchantment e) { return e.getWeight() >= 10 ? "COMMON" : e.getWeight() >= 5 ? "UNCOMMON" : e.getWeight() >= 2 ? "RARE" : "VERY_RARE"; }
        public static int func_77317_b(Enchantment e, int level) { return e.getMaxCost(level); }
        private static boolean is(Enchantment e, String name) { return LegacyMobMembers.enchantment(e).unwrapKey().filter(key -> key.location().getPath().equals(name)).isPresent(); }
        public static int func_77318_a(Enchantment e, int level, DamageSource source) {
            return is(e, "protection") ? level : is(e, "fire_protection") && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) ? level * 2
                : is(e, "feather_falling") && source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) ? level * 3
                : is(e, "blast_protection") && source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) || is(e, "projectile_protection") && source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) ? level * 2 : 0;
        }
        public static float func_152376_a(Enchantment e, int level, Object creature) { return is(e, "sharpness") ? 1.0F + Math.max(0, level - 1) * 0.5F : 0.0F; }
        public static boolean func_77326_a(Enchantment e, Object other) { return LegacyMobMembers.OfEnchantment.func_191560_c(e, other); }
    }

    public static final class EnchantmentStatics {
        /** 1.7.10 の定数 */
        static final Map<String, String> NAMES = Map.ofEntries(Map.entry("field_77332_c", "protection"), Map.entry("field_77330_e", "feather_falling"), Map.entry("field_77327_f", "blast_protection"),
            Map.entry("field_77328_g", "projectile_protection"), Map.entry("field_77340_h", "respiration"), Map.entry("field_77341_i", "aqua_affinity"), Map.entry("field_77338_j", "sharpness"),
            Map.entry("field_77339_k", "smite"), Map.entry("field_77336_l", "bane_of_arthropods"), Map.entry("field_77337_m", "knockback"), Map.entry("field_77335_o", "looting"),
            Map.entry("field_77349_p", "efficiency"), Map.entry("field_77348_q", "silk_touch"), Map.entry("field_77347_r", "unbreaking"), Map.entry("field_77346_s", "fortune"),
            Map.entry("field_77345_t", "power"), Map.entry("field_77344_u", "punch"), Map.entry("field_77343_v", "flame"), Map.entry("field_77342_w", "infinity"));

        public static Object field_185264_b() { return LegacyMobMembers.registries().registryOrThrow(Registries.ENCHANTMENT); }
        public static Object field_77331_b() { Enchantment[] result = new Enchantment[256]; LegacyMobMembers.ENCHANTMENTS.keySet().forEach(id -> result[id] = (Enchantment) LegacyMobMembers.EnchantmentStatics.func_185262_c(id)); return result; }
        public static Object field_92090_c() { return LegacyMobMembers.registries().registryOrThrow(Registries.ENCHANTMENT).stream().toArray(Enchantment[]::new); }
    }

    public static final class HelperEnchantStatics {
        private static int level(LivingEntity e, String name) { return LegacyMobMembers.EnchantmentHelperStatics.func_185284_a(name, e); }
        private static int level(ItemStack stack, String name) { return LegacyMobMembers.EnchantmentHelperStatics.func_77506_a(name, stack); }
        public static int func_77508_a(Object armor, DamageSource source) {
            int total = 0;
            for (Object item : armor instanceof Iterable<?> items ? items : List.of((Object[]) armor)) {
                ItemStack stack = ItemStackCompat.unwrap(item);
                if (stack != null) for (var e : stack.getEnchantments().entrySet()) total += OfEnchantment.func_77318_a(e.getKey().value(), e.getIntValue(), source);
            }
            return total;
        }
        public static float func_152377_a(ItemStack stack, Object creature) { int sharp = level(stack, "sharpness"); return sharp == 0 ? 0.0F : 1.0F + (sharp - 1) * 0.5F; }
        public static float func_77512_a(LivingEntity from, LivingEntity to) { return func_152377_a(from.getMainHandItem(), null); }
        public static float func_191527_a(LivingEntity e) { int level = level(e, "sweeping_edge"); return level == 0 ? 0.0F : 1.0F - 1.0F / (level + 1); }
        public static void func_151384_a(LivingEntity target, Entity attacker) { if (target.level() instanceof ServerLevel w) EnchantmentHelper.doPostAttackEffects(w, target, w.damageSources().mobAttack(target)); }
        public static void func_151385_b(LivingEntity attacker, Entity target) { if (target.level() instanceof ServerLevel w) EnchantmentHelper.doPostAttackEffects(w, target, w.damageSources().mobAttack(attacker)); }
        public static int func_77501_a(LivingEntity e) { return level(e, "knockback"); }
        public static int func_77507_b(LivingEntity e, LivingEntity target) { return level(e, "knockback"); }
        public static int func_90036_a(LivingEntity e) { return level(e, "fire_aspect"); }
        public static int func_185292_c(LivingEntity e) { return level(e, "respiration"); }
        public static int func_185294_d(LivingEntity e) { return level(e, "depth_strider"); }
        public static int func_185293_e(LivingEntity e) { return level(e, "efficiency"); }
        public static int func_77509_b(LivingEntity e) { return level(e, "efficiency"); }
        public static boolean func_77502_d(LivingEntity e) { return level(e, "silk_touch") > 0; }
        public static int func_77517_e(LivingEntity e) { return level(e, "fortune"); }
        public static int func_151386_g(LivingEntity e) { return level(e, "luck_of_the_sea"); }
        public static int func_151387_h(LivingEntity e) { return level(e, "lure"); }
        public static int func_191529_b(ItemStack stack) { return level(stack, "luck_of_the_sea"); }
        public static int func_191528_c(ItemStack stack) { return level(stack, "lure"); }
        public static int func_185283_h(LivingEntity e) { return level(e, "looting"); }
        public static int func_77519_f(LivingEntity e) { return level(e, "looting"); }
        public static boolean func_185287_i(LivingEntity e) { return level(e, "aqua_affinity") > 0; }
        public static boolean func_77510_g(LivingEntity e) { return level(e, "aqua_affinity") > 0; }
        public static boolean func_189869_j(LivingEntity e) { return level(e, "frost_walker") > 0; }
        public static boolean func_190938_b(ItemStack stack) { return level(stack, "binding_curse") > 0; }
        public static boolean func_190939_c(ItemStack stack) { return level(stack, "vanishing_curse") > 0; }
        public static ItemStack func_92099_a(Object enchantment, LivingEntity e) {
            return java.util.Arrays.stream(EquipmentSlot.values()).map(e::getItemBySlot).filter(stack -> LegacyMobMembers.EnchantmentHelperStatics.func_77506_a(enchantment, stack) > 0).findFirst().orElse(ItemStack.EMPTY);
        }
        public static int func_77511_a(int id, Object[] stacks) { int best = 0; for (Object stack : stacks) best = Math.max(best, LegacyMobMembers.EnchantmentHelperStatics.func_77506_a(id, ItemStackCompat.unwrap(stack))); return best; }
        private static java.util.stream.Stream<Holder<Enchantment>> all() { return LegacyMobMembers.registries().registryOrThrow(Registries.ENCHANTMENT).holders().map(holder -> holder); }
        public static int func_77514_a(Random random, int slot, int power, ItemStack stack) { return EnchantmentHelper.getEnchantmentCost(net.minecraft.util.RandomSource.create(random.nextLong()), slot, power, stack); }
        public static List<EnchantmentInstance> func_77513_b(Random random, ItemStack stack, int level, boolean treasure) { return EnchantmentHelper.selectEnchantment(net.minecraft.util.RandomSource.create(random.nextLong()), stack, level, all()); }
        public static List<EnchantmentInstance> func_185291_a(int level, ItemStack stack, boolean treasure) { return EnchantmentHelper.getAvailableEnchantmentResults(level, stack, all()); }
        public static Map<Object, EnchantmentInstance> func_77505_b(int level, ItemStack stack) {
            Map<Object, EnchantmentInstance> result = new LinkedHashMap<>();
            func_185291_a(level, stack, false).forEach(data -> result.put(LegacyMobMembers.EnchantmentStatics.func_185258_b(data.enchantment.value()), data));
            return result;
        }
    }
}
