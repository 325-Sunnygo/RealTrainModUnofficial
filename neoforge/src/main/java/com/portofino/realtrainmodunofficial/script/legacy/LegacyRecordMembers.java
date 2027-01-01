package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.world.Achievement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ScheduledTick;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/** 統計・取引・レシピ・効果・構造物・宝箱の表・決まり */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyRecordMembers {
    private LegacyRecordMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Stat.class, OfStat.class, StatStatics.class);
        registry.add(Stats.class, null, StatsStatics.class);
        registry.add(StatFormatter.class, OfStatFormat.class, null);
        registry.add(ServerStatsCounter.class, OfServerStats.class, null);
        registry.add(StatsCounter.class, OfStats.class, null);
        registry.add(ServerRecipeBook.class, OfServerBook.class, null);
        registry.add(MerchantOffer.class, OfOffer.class, null);
        registry.add(MerchantOffers.class, OfOffers.class, OffersStatics.class);
        registry.add(VillagerTrades.ItemListing.class, OfListing.class, null);
        registry.add(RecipeManager.class, OfRecipes.class, RecipesStatics.class);
        registry.add(EnchantmentInstance.class, OfEnchant.class, null);
        registry.add(PotionContents.class, null, PotionStatics.class);
        registry.add(GameRules.Value.class, OfRule.class, null);
        registry.add(ScheduledTick.class, OfTick.class, null);
        registry.add(MobSpawnSettings.SpawnerData.class, OfSpawn.class, null);
        registry.add(DimensionDataStorage.class, OfStorage.class, null);
        registry.add(BoundingBox.class, OfBounds.class, BoundsStatics.class);
        registry.add(StructurePiece.class, OfPiece.class, PieceStatics.class);
        registry.add(StructureStart.class, OfStart.class, null);
        registry.add(StructureTemplateManager.class, OfTemplates.class, null);
        registry.add(StructurePlaceSettings.class, OfSettings.class, null);
        registry.add(StructureTemplate.class, OfTemplate.class, TemplateStatics.class);
        registry.add(StructureTemplate.StructureBlockInfo.class, OfBlockInfo.class, null);
        registry.add(StructureTemplate.StructureEntityInfo.class, OfEntityInfo.class, null);
        registry.add(BuiltInLootTables.class, null, LootStatics.class);
        registry.add(ReloadableServerRegistries.Holder.class, OfLootTables.class, null);
        registry.add(LootTable.class, OfLootTable.class, null);
    }

    private static MinecraftServer server() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    private static RandomSource random(Object random) {
        return random instanceof Random old ? RandomSource.create(old.nextLong()) : random instanceof RandomSource now ? now : RandomSource.create();
    }

    // ---- 統計

    public static final class OfStat {
        /** 旧い id: stat.jump, stat.mineBlock.minecraft.stone */
        public static String field_75975_e(Stat<?> s) {
            return "stat." + BuiltInRegistries.STAT_TYPE.getKey(s.getType()).getPath() + "." + String.valueOf(key(s)).replace(':', '.');
        }
        @SuppressWarnings("unchecked")
        private static ResourceLocation key(Stat<?> s) { return ((net.minecraft.core.Registry<Object>) s.getType().getRegistry()).getKey(s.getValue()); }
        public static boolean field_75972_f(Stat<?> s) { return true; }
        public static Object func_75966_h(Stat<?> s) { return s; }
        public static Object func_75971_g(Stat<?> s) { return s; }
        public static boolean func_75967_d(Stat<?> s) { return false; }
        public static Component func_150951_e(Stat<?> s) {
            return s.getType() == Stats.CUSTOM ? Component.translatable("stat." + s.getValue().toString().replace(':', '.')) : s.getType().getDisplayName();
        }
        public static Component func_150955_j(Stat<?> s) { return Component.literal("[").append(func_150951_e(s)).append("]"); }
        public static Object func_150952_k(Stat<?> s) { return s; }
        public static Object func_150954_l(Stat<?> s) { return null; }
        public static Object func_150953_b(Stat<?> s, Object type) { return s; }
        public static Item func_150959_a(Stat<?> s) { return s.getValue() instanceof net.minecraft.world.level.ItemLike item ? item.asItem() : null; }
    }

    public static final class StatStatics {
        public static Object field_75980_h() { return StatFormatter.DEFAULT; }
        public static Object field_75981_i() { return StatFormatter.TIME; }
        public static Object field_75979_j() { return StatFormatter.DISTANCE; }
        public static Object field_111202_k() { return StatFormatter.DIVIDE_BY_TEN; }
    }

    public static final class OfStatFormat {
        public static String func_75843_a(StatFormatter f, int value) { return f.format(value); }
    }

    public static final class StatsStatics {
        private static Object custom(ResourceLocation id) { return Stats.CUSTOM.get(id); }
        private static List<Object> all(net.minecraft.stats.StatType<?> type) { List<Object> result = new ArrayList<>(); type.forEach(result::add); return result; }
        public static List<Object> field_75940_b() { List<Object> result = new ArrayList<>(); BuiltInRegistries.STAT_TYPE.forEach(type -> result.addAll(all(type))); return result; }
        public static List<Object> field_75941_c() { return all(Stats.CUSTOM); }
        public static List<Object> field_188094_c() { return all(Stats.CUSTOM); }
        public static List<Object> field_75938_d() { return all(Stats.ITEM_USED); }
        public static List<Object> field_188095_d() { return all(Stats.ITEM_USED); }
        public static List<Object> field_75939_e() { return all(Stats.BLOCK_MINED); }
        public static List<Object> field_188096_e() { return all(Stats.BLOCK_MINED); }
        public static Object field_75947_j() { return custom(Stats.LEAVE_GAME); }
        public static Object field_75948_k() { return custom(Stats.PLAY_TIME); }
        public static Object field_188097_g() { return custom(Stats.PLAY_TIME); }
        public static Object field_188098_h() { return custom(Stats.TIME_SINCE_DEATH); }
        public static Object field_188099_i() { return custom(Stats.CROUCH_TIME); }
        public static Object field_75945_l() { return custom(Stats.WALK_ONE_CM); }
        public static Object field_188100_j() { return custom(Stats.WALK_ONE_CM); }
        public static Object field_188101_k() { return custom(Stats.CROUCH_ONE_CM); }
        public static Object field_188102_l() { return custom(Stats.SPRINT_ONE_CM); }
        public static Object field_75946_m() { return custom(Stats.SWIM_ONE_CM); }
        public static Object field_75943_n() { return custom(Stats.FALL_ONE_CM); }
        public static Object field_75944_o() { return custom(Stats.CLIMB_ONE_CM); }
        public static Object field_188103_o() { return custom(Stats.CLIMB_ONE_CM); }
        public static Object field_75958_p() { return custom(Stats.FLY_ONE_CM); }
        public static Object field_188104_p() { return custom(Stats.FLY_ONE_CM); }
        public static Object field_75957_q() { return custom(Stats.WALK_UNDER_WATER_ONE_CM); }
        public static Object field_188105_q() { return custom(Stats.WALK_UNDER_WATER_ONE_CM); }
        public static Object field_75956_r() { return custom(Stats.MINECART_ONE_CM); }
        public static Object field_188106_r() { return custom(Stats.MINECART_ONE_CM); }
        public static Object field_75955_s() { return custom(Stats.BOAT_ONE_CM); }
        public static Object field_188107_s() { return custom(Stats.BOAT_ONE_CM); }
        public static Object field_75954_t() { return custom(Stats.PIG_ONE_CM); }
        public static Object field_188108_t() { return custom(Stats.PIG_ONE_CM); }
        public static Object field_151185_q() { return custom(Stats.HORSE_ONE_CM); }
        public static Object field_188109_u() { return custom(Stats.HORSE_ONE_CM); }
        public static Object field_188110_v() { return custom(Stats.AVIATE_ONE_CM); }
        public static Object field_75953_u() { return custom(Stats.JUMP); }
        public static Object field_75952_v() { return custom(Stats.DROP); }
        public static Object field_75951_w() { return custom(Stats.DAMAGE_DEALT); }
        public static Object field_188111_y() { return custom(Stats.DAMAGE_DEALT); }
        public static Object field_75961_x() { return custom(Stats.DAMAGE_TAKEN); }
        public static Object field_188112_z() { return custom(Stats.DAMAGE_TAKEN); }
        public static Object field_75960_y() { return custom(Stats.DEATHS); }
        public static Object field_188069_A() { return custom(Stats.DEATHS); }
        public static Object field_75959_z() { return custom(Stats.MOB_KILLS); }
        public static Object field_188070_B() { return custom(Stats.MOB_KILLS); }
        public static Object field_151186_x() { return custom(Stats.ANIMALS_BRED); }
        public static Object field_75932_A() { return custom(Stats.PLAYER_KILLS); }
        public static Object field_75933_B() { return custom(Stats.FISH_CAUGHT); }
        public static Object field_188071_E() { return custom(Stats.FISH_CAUGHT); }
        /** 釣りのごみと宝。今は釣った数だけ */
        public static Object field_151183_A() { return custom(Stats.FISH_CAUGHT); }
        public static Object field_151184_B() { return custom(Stats.FISH_CAUGHT); }
        public static Object field_188074_H() { return custom(Stats.TALKED_TO_VILLAGER); }
        public static Object field_188075_I() { return custom(Stats.TRADED_WITH_VILLAGER); }
        public static Object field_188076_J() { return custom(Stats.EAT_CAKE_SLICE); }
        public static Object field_188077_K() { return custom(Stats.FILL_CAULDRON); }
        public static Object field_188078_L() { return custom(Stats.USE_CAULDRON); }
        public static Object field_188079_M() { return custom(Stats.CLEAN_ARMOR); }
        public static Object field_188080_N() { return custom(Stats.CLEAN_BANNER); }
        public static Object field_188081_O() { return custom(Stats.INTERACT_WITH_BREWINGSTAND); }
        public static Object field_188082_P() { return custom(Stats.INTERACT_WITH_BEACON); }
        public static Object field_188083_Q() { return custom(Stats.INSPECT_DROPPER); }
        public static Object field_188084_R() { return custom(Stats.INSPECT_HOPPER); }
        public static Object field_188085_S() { return custom(Stats.INSPECT_DISPENSER); }
        public static Object field_188086_T() { return custom(Stats.PLAY_NOTEBLOCK); }
        public static Object field_188087_U() { return custom(Stats.TUNE_NOTEBLOCK); }
        public static Object field_188088_V() { return custom(Stats.POT_FLOWER); }
        public static Object field_188089_W() { return custom(Stats.TRIGGER_TRAPPED_CHEST); }
        public static Object field_188090_X() { return custom(Stats.OPEN_ENDERCHEST); }
        public static Object field_188091_Y() { return custom(Stats.ENCHANT_ITEM); }
        public static Object field_188092_Z() { return custom(Stats.PLAY_RECORD); }
        public static Object field_188061_aa() { return custom(Stats.INTERACT_WITH_FURNACE); }
        public static Object field_188062_ab() { return custom(Stats.INTERACT_WITH_CRAFTING_TABLE); }
        public static Object field_188063_ac() { return custom(Stats.OPEN_CHEST); }
        public static Object field_188064_ad() { return custom(Stats.SLEEP_IN_BED); }
        public static Object field_191272_ae() { return custom(Stats.OPEN_SHULKER_BOX); }
        /** 1.7.10: 番号で引く表 */
        private static Object[] table(java.util.function.IntFunction<Object> find) { Object[] result = new Object[32000]; for (int i = 0; i < 4096; i++) result[i] = find.apply(i); return result; }
        private static Object item(int id, net.minecraft.stats.StatType<Item> type) { Item item = Item.byId(id); return item == net.minecraft.world.item.Items.AIR ? null : type.get(item); }
        public static Object[] field_75934_C() { return table(id -> { Block block = jp.ngt.mccompat.LegacyBlockIds.block(id); return block == null ? null : Stats.BLOCK_MINED.get(block); }); }
        public static Object[] field_75928_D() { return table(id -> item(id, Stats.ITEM_CRAFTED)); }
        public static Object[] field_75929_E() { return table(id -> item(id, Stats.ITEM_USED)); }
        public static Object[] field_75930_F() { return table(id -> item(id, Stats.ITEM_BROKEN)); }
        public static Object func_188055_a(Block block) { return Stats.BLOCK_MINED.get(block); }
        public static Object func_188060_a(Item item) { return Stats.ITEM_CRAFTED.get(item); }
        public static Object func_188057_b(Item item) { return Stats.ITEM_USED.get(item); }
        public static Object func_188059_c(Item item) { return Stats.ITEM_BROKEN.get(item); }
        public static Object func_188056_d(Item item) { return Stats.ITEM_PICKED_UP.get(item); }
        public static Object func_188058_e(Item item) { return Stats.ITEM_DROPPED.get(item); }
        public static void func_151178_a() { }
        public static Object func_151182_a(EntityType<?> type) { return Stats.ENTITY_KILLED.get(type); }
        public static Object func_151176_b(EntityType<?> type) { return Stats.ENTITY_KILLED_BY.get(type); }
        /** getOneShotStat */
        public static Object func_151177_a(String id) { return field_75940_b().stream().filter(stat -> OfStat.field_75975_e((Stat<?>) stat).equals(id) || ((Stat<?>) stat).getName().equals(id)).findFirst().orElse(null); }
    }

    public static final class OfServerStats {
        private static ServerPlayer owner(ServerStatsCounter c) { return server().getPlayerList().getPlayers().stream().filter(each -> each.getStats() == c).findFirst().orElse(null); }
        /** readStatFile, saveStatFile, sendStats */
        public static void func_150882_a(ServerStatsCounter c) { }
        public static void func_150883_b(ServerStatsCounter c) { c.save(); }
        public static void func_150877_d(ServerStatsCounter c) { c.markAllDirty(); }
        public static void func_150876_a(ServerStatsCounter c, ServerPlayer player) { c.sendStats(player); }
        public static void func_150884_b(ServerStatsCounter c, ServerPlayer player) { c.sendStats(player); }
        public static Object func_150878_c(ServerStatsCounter c) { return new java.util.HashSet<>(StatsStatics.field_75940_b()); }
        public static boolean func_150879_e(ServerStatsCounter c) { return false; }
        public static Map<Object, Object> func_150881_a(ServerStatsCounter c, String json) {
            Map<Object, Object> result = new HashMap<>();
            com.google.gson.JsonParser.parseString(json).getAsJsonObject().entrySet().forEach(each -> {
                Object stat = StatsStatics.func_151177_a(each.getKey());
                if (stat != null && each.getValue().isJsonPrimitive()) result.put(stat, each.getValue().getAsInt());
            });
            return result;
        }
        public static String func_150880_a(ServerStatsCounter c, Map<?, ?> values) {
            com.google.gson.JsonObject json = new com.google.gson.JsonObject();
            values.forEach((stat, value) -> json.addProperty(OfStat.field_75975_e((Stat<?>) stat), (Number) value));
            return json.toString();
        }
        /** hasAchievementUnlocked, canUnlockAchievement */
        public static boolean func_77443_a(ServerStatsCounter c, Achievement achievement) { ServerPlayer player = owner(c); return player != null && achievement.has(player); }
        public static boolean func_77442_b(ServerStatsCounter c, Achievement achievement) { return achievement.parent() == null || func_77443_a(c, achievement.parent()); }
        public static int func_150874_c(ServerStatsCounter c, Achievement achievement) { int depth = 0; for (Achievement at = achievement.parent(); at != null && !func_77443_a(c, at); at = at.parent()) depth++; return depth; }
    }

    public static final class OfStats {
        public static int func_77444_a(StatsCounter c, Stat<?> stat) { return c.getValue(stat); }
        public static Object func_150870_b(StatsCounter c, Stat<?> stat) { return c.getValue(stat); }
        public static Object func_150872_a(StatsCounter c, Stat<?> stat, Object value) { return value; }
        public static boolean func_77443_a(StatsCounter c, Achievement achievement) { return false; }
        public static boolean func_77442_b(StatsCounter c, Achievement achievement) { return achievement.parent() == null; }
        public static int func_150874_c(StatsCounter c, Achievement achievement) { return achievement.parent() == null ? 0 : 1; }
    }

    public static final class OfServerBook {
        private static List<RecipeHolder<?>> holders(List<?> recipes) { List<RecipeHolder<?>> result = new ArrayList<>(); recipes.forEach(each -> result.add(LegacyAdvancementMembers.holder(LegacyValues.unwrap(each)))); return result; }
        public static void func_193835_a(ServerRecipeBook b, List<?> recipes, ServerPlayer player) { b.addRecipes(holders(recipes), player); }
        public static void func_193834_b(ServerRecipeBook b, List<?> recipes, ServerPlayer player) { b.removeRecipes(holders(recipes), player); }
    }

    // ---- 取引とレシピ

    public static final class OfOffer {
        public static ItemStack func_77394_a(MerchantOffer o) { return o.getCostA(); }
        public static ItemStack func_77396_b(MerchantOffer o) { return o.getCostB(); }
        public static boolean func_77398_c(MerchantOffer o) { return !o.getCostB().isEmpty(); }
        public static ItemStack func_77397_d(MerchantOffer o) { return o.getResult(); }
        public static boolean func_77393_a(MerchantOffer o, MerchantOffer other) { return o.getCostA().is(other.getCostA().getItem()) && o.getResult().is(other.getResult().getItem()) && ItemStack.isSameItem(o.getCostB(), other.getCostB()); }
        public static boolean func_77391_b(MerchantOffer o, MerchantOffer other) { return func_77393_a(o, other) && o.getCostA().getCount() == other.getCostA().getCount() && o.getCostB().getCount() == other.getCostB().getCount(); }
        public static void func_77399_f(MerchantOffer o) { o.increaseUses(); }
        /** 使える回数を足す */
        public static void func_82783_a(MerchantOffer o, int amount) { for (int i = 0; i < amount; i++) { int uses = o.getUses(); o.resetUses(); for (int k = 1; k < uses; k++) o.increaseUses(); } }
        public static boolean func_82784_g(MerchantOffer o) { return o.isOutOfStock(); }
        public static void func_82785_h(MerchantOffer o) { o.setToOutOfStock(); }
        public static int func_180321_e(MerchantOffer o) { return o.getUses(); }
        public static int func_180320_f(MerchantOffer o) { return o.getMaxUses(); }
        public static boolean func_180322_j(MerchantOffer o) { return o.shouldRewardExp(); }
        public static CompoundTag func_77395_g(MerchantOffer o) { return (CompoundTag) MerchantOffer.CODEC.encodeStart(LegacyMobMembers.registries().createSerializationContext(NbtOps.INSTANCE), o).getOrThrow(); }
    }

    public static final class OfOffers {
        public static MerchantOffer func_77203_a(MerchantOffers o, ItemStack first, ItemStack second, int index) { return o.getRecipeFor(first, second == null ? ItemStack.EMPTY : second, index); }
        public static void func_77205_a(MerchantOffers o, MerchantOffer offer) {
            for (int i = 0; i < o.size(); i++) if (OfOffer.func_77393_a(offer, o.get(i))) { if (offer.getCostA().getCount() < o.get(i).getCostA().getCount()) o.set(i, offer); return; }
            o.add(offer);
        }
        public static void func_151391_a(MerchantOffers o, FriendlyByteBuf buffer) { MerchantOffers.STREAM_CODEC.encode(LegacyAdvancementMembers.buffer(buffer), o); }
        public static void func_77201_a(MerchantOffers o, CompoundTag tag) { o.clear(); MerchantOffers.CODEC.parse(LegacyMobMembers.registries().createSerializationContext(NbtOps.INSTANCE), tag).result().ifPresent(o::addAll); }
        public static CompoundTag func_77202_a(MerchantOffers o) { return (CompoundTag) MerchantOffers.CODEC.encodeStart(LegacyMobMembers.registries().createSerializationContext(NbtOps.INSTANCE), o).getOrThrow(); }
    }

    public static final class OffersStatics {
        public static Object func_151390_b(FriendlyByteBuf buffer) { return MerchantOffers.STREAM_CODEC.decode(LegacyAdvancementMembers.buffer(buffer)); }
    }

    public static final class OfListing {
        /** addMerchantRecipe */
        public static void func_190888_a(VillagerTrades.ItemListing l, Object merchant, MerchantOffers offers, Object random) {
            MerchantOffer offer = merchant instanceof net.minecraft.world.entity.Entity entity ? l.getOffer(entity, random(random)) : null;
            if (offer != null) offers.add(offer);
        }
    }

    private static Optional<RecipeHolder<net.minecraft.world.item.crafting.CraftingRecipe>> crafting(CraftingContainer box, Level world) {
        return world.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, box.asCraftInput(), world);
    }

    public static final class OfRecipes {
        /** findMatchingRecipe, getRecipeList */
        public static ItemStack func_82787_a(RecipeManager m, CraftingContainer box, Level world) { return RecipesStatics.func_82787_a(box, world); }
        public static List<Object> func_77592_b(RecipeManager m) { List<Object> result = new ArrayList<>(); m.getAllRecipesFor(RecipeType.CRAFTING).forEach(each -> result.add(each.value())); return result; }
    }

    public static final class RecipesStatics {
        private static List<Recipe<?>> all() { return server().getRecipeManager().getRecipes().stream().sorted(java.util.Comparator.comparing(RecipeHolder::id)).<Recipe<?>>map(RecipeHolder::value).toList(); }
        public static Object func_77594_a() { return server().getRecipeManager(); }
        public static Object field_193380_a() { return all(); }
        public static boolean func_193377_a() { return true; }
        public static void func_193372_a(ResourceLocation id, Recipe<?> recipe) {
            RecipeManager manager = server().getRecipeManager();
            List<RecipeHolder<?>> recipes = new ArrayList<>(manager.getRecipes());
            recipes.removeIf(each -> each.id().equals(id));
            recipes.add(new RecipeHolder<>(id, recipe));
            manager.replaceRecipes(recipes);
        }
        public static void func_193379_a(String id, Recipe<?> recipe) { func_193372_a(ResourceLocation.parse(id), recipe); }
        public static ItemStack func_82787_a(CraftingContainer box, Level world) { return crafting(box, world).map(each -> each.value().assemble(box.asCraftInput(), world.registryAccess())).orElse(ItemStack.EMPTY); }
        public static Object func_192413_b(CraftingContainer box, Level world) { return crafting(box, world).map(RecipeHolder::value).orElse(null); }
        public static Object func_180303_b(CraftingContainer box, Level world) { return world.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, box.asCraftInput(), world); }
        public static Object func_193373_a(ResourceLocation id) { return server().getRecipeManager().byKey(id).<Object>map(RecipeHolder::value).orElse(null); }
        public static int func_193375_a(Recipe<?> recipe) { return all().indexOf(recipe); }
        public static Object func_193374_a(int id) { List<Recipe<?>> all = all(); return id >= 0 && id < all.size() ? all.get(id) : null; }
    }

    // ---- エンチャントと薬

    public static final class OfEnchant {
        public static Object field_76302_b(EnchantmentInstance e) { return e.enchantment.value(); }
        public static int field_76303_c(EnchantmentInstance e) { return e.level; }
    }

    /** PotionUtils */
    public static final class PotionStatics {
        private static PotionContents of(ItemStack stack) { return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY); }
        private static PotionContents of(CompoundTag tag) {
            List<MobEffectInstance> effects = new ArrayList<>();
            for (var each : tag.getList("CustomPotionEffects", 10)) { MobEffectInstance effect = MobEffectInstance.load((CompoundTag) each); if (effect != null) effects.add(effect); }
            return new PotionContents(tag.contains("Potion") ? BuiltInRegistries.POTION.getHolder(ResourceLocation.parse(tag.getString("Potion"))).map(each -> (Holder<Potion>) each) : Optional.empty(), Optional.empty(), effects);
        }
        private static List<MobEffectInstance> list(Iterable<MobEffectInstance> effects) { List<MobEffectInstance> result = new ArrayList<>(); effects.forEach(result::add); return result; }
        public static List<MobEffectInstance> func_185189_a(ItemStack stack) { return list(of(stack).getAllEffects()); }
        public static List<MobEffectInstance> func_185185_a(CompoundTag tag) { return list(of(tag).getAllEffects()); }
        public static List<MobEffectInstance> func_185186_a(Potion potion, Collection<?> effects) { List<MobEffectInstance> result = new ArrayList<>(potion.getEffects()); effects.forEach(each -> result.add((MobEffectInstance) LegacyValues.unwrap(each))); return result; }
        /** 自分で足した効果だけ */
        public static List<MobEffectInstance> func_185190_b(ItemStack stack) { return new ArrayList<>(of(stack).customEffects()); }
        public static List<MobEffectInstance> func_185192_b(CompoundTag tag) { return new ArrayList<>(of(tag).customEffects()); }
        public static void func_185193_a(CompoundTag tag, List<MobEffectInstance> effects) { effects.addAll(of(tag).customEffects()); }
        public static int func_190932_c(ItemStack stack) { return of(stack).getColor() & 0xFFFFFF; }
        public static int func_185183_a(Potion potion) { return PotionContents.getColor(potion.getEffects()) & 0xFFFFFF; }
        public static int func_185181_a(Collection<MobEffectInstance> effects) { return PotionContents.getColor(effects) & 0xFFFFFF; }
        public static Object func_185191_c(ItemStack stack) { return of(stack).potion().<Object>map(Holder::value).orElseGet(LegacyBasicMembers.PotionStatics::field_185229_a); }
        public static Object func_185187_c(CompoundTag tag) { return of(tag).potion().<Object>map(Holder::value).orElseGet(LegacyBasicMembers.PotionStatics::field_185229_a); }
        public static ItemStack func_185188_a(ItemStack stack, Potion potion) {
            if (BuiltInRegistries.POTION.getKey(potion) != null) stack.set(DataComponents.POTION_CONTENTS, of(stack).withPotion(BuiltInRegistries.POTION.wrapAsHolder(potion)));
            return stack;
        }
        public static ItemStack func_185184_a(ItemStack stack, Collection<?> effects) { PotionContents now = of(stack); for (Object each : effects) now = now.withEffectAdded((MobEffectInstance) LegacyValues.unwrap(each)); stack.set(DataComponents.POTION_CONTENTS, now); return stack; }
        public static void func_185182_a(ItemStack stack, List<Object> lines, float factor) { of(stack).addPotionTooltip(line -> lines.add(line.getString()), factor, 20.0F); }
    }

    // ---- 世界の決まりと予定

    public static final class OfRule {
        /** setValue, getString, getBoolean, getInt */
        public static void func_82757_a(GameRules.Value<?> v, String value) {
            if (v instanceof GameRules.BooleanValue rule) rule.set(Boolean.parseBoolean(value), server());
            else if (v instanceof GameRules.IntegerValue rule) rule.set(Integer.parseInt(value), server());
        }
        public static String func_82756_a(GameRules.Value<?> v) { return v.serialize(); }
        public static boolean func_82758_b(GameRules.Value<?> v) { return v.getCommandResult() != 0; }
        public static int func_180255_c(GameRules.Value<?> v) { return v.getCommandResult(); }
        public static String func_180254_e(GameRules.Value<?> v) { return v instanceof GameRules.BooleanValue ? "BOOLEAN_VALUE" : "NUMERICAL_VALUE"; }
    }

    public static final class OfTick {
        public static int field_77183_a(ScheduledTick<?> t) { return t.pos().getX(); }
        public static int field_77181_b(ScheduledTick<?> t) { return t.pos().getY(); }
        public static int field_77182_c(ScheduledTick<?> t) { return t.pos().getZ(); }
        public static BlockPos field_180282_a(ScheduledTick<?> t) { return t.pos(); }
        public static long field_77180_e(ScheduledTick<?> t) { return t.triggerTick(); }
        public static int field_82754_f(ScheduledTick<?> t) { return t.priority().getValue(); }
        public static Object func_77176_a(ScheduledTick<?> t, long time) { return new ScheduledTick<Object>(t.type(), t.pos(), time, t.priority(), t.subTickOrder()); }
        public static void func_82753_a(ScheduledTick<?> t, int priority) { }
        public static Object func_151351_a(ScheduledTick<?> t) { return t.type(); }
    }

    public static final class OfSpawn {
        public static Object field_76300_b(MobSpawnSettings.SpawnerData d) { return d.type.getBaseClass(); }
        public static int field_76301_c(MobSpawnSettings.SpawnerData d) { return d.minCount; }
        public static int field_76299_d(MobSpawnSettings.SpawnerData d) { return d.maxCount; }
    }

    public static final class OfStorage {
        /** loadData: 読んだ中身を new した物へ */
        public static Object func_75742_a(DimensionDataStorage s, Class<?> type, String name) {
            return s.get(new SavedData.Factory<SavedData>(() -> make(type, name), (tag, registries) -> {
                SavedData made = make(type, name);
                try {
                    type.getMethod("func_76184_a", CompoundTag.class).invoke(made, tag);
                } catch (ReflectiveOperationException ignored) {
                }
                return made;
            }, null), name);
        }
        private static SavedData make(Class<?> type, String name) {
            try {
                return (SavedData) type.getConstructor(String.class).newInstance(name);
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException(type.getName(), e);
            }
        }
        public static void func_75745_a(DimensionDataStorage s, String name, SavedData data) { s.set(name, data); }
        public static void func_75744_a(DimensionDataStorage s) { s.save(); }
        /** 名前ごとの通し番号 */
        public static int func_75743_a(DimensionDataStorage s, String name) {
            if (name.equals("map")) return server().overworld().getFreeMapId().id();
            Counter counter = s.computeIfAbsent(new SavedData.Factory<>(Counter::new, Counter::read, null), "idcounts_old");
            counter.setDirty();
            return counter.ids.merge(name, 0, (old, zero) -> old + 1);
        }
    }

    private static final class Counter extends SavedData {
        private final Map<String, Integer> ids = new HashMap<>();
        private static Counter read(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) { Counter counter = new Counter(); tag.getAllKeys().forEach(key -> counter.ids.put(key, tag.getInt(key))); return counter; }
        @Override
        public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) { this.ids.forEach(tag::putInt); return tag; }
    }

    // ---- 構造物

    public static final class OfBounds {
        public static int field_78897_a(BoundingBox b) { return b.minX(); }
        public static int field_78895_b(BoundingBox b) { return b.minY(); }
        public static int field_78896_c(BoundingBox b) { return b.minZ(); }
        public static int field_78893_d(BoundingBox b) { return b.maxX(); }
        public static int field_78894_e(BoundingBox b) { return b.maxY(); }
        public static int field_78892_f(BoundingBox b) { return b.maxZ(); }
        public static boolean func_78884_a(BoundingBox b, BoundingBox other) { return b.intersects(other); }
        public static boolean func_78885_a(BoundingBox b, int x0, int z0, int x1, int z1) { return b.intersects(x0, z0, x1, z1); }
        public static void func_78888_b(BoundingBox b, BoundingBox other) { b.encapsulate(other); }
        public static void func_78886_a(BoundingBox b, int x, int y, int z) { b.move(x, y, z); }
        public static boolean func_78890_b(BoundingBox b, int x, int y, int z) { return b.isInside(x, y, z); }
        public static boolean func_175898_b(BoundingBox b, Vec3i p) { return b.isInside(p); }
        public static int func_78883_b(BoundingBox b) { return b.getXSpan(); }
        public static int func_78882_c(BoundingBox b) { return b.getYSpan(); }
        public static int func_78880_d(BoundingBox b) { return b.getZSpan(); }
        public static int func_78881_e(BoundingBox b) { return b.getCenter().getX(); }
        public static int func_78879_f(BoundingBox b) { return b.getCenter().getY(); }
        public static int func_78891_g(BoundingBox b) { return b.getCenter().getZ(); }
        public static Vec3i func_175896_b(BoundingBox b) { return b.getLength(); }
        public static IntArrayTag func_151535_h(BoundingBox b) { return new IntArrayTag(new int[]{b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()}); }
    }

    public static final class BoundsStatics {
        public static Object func_78887_a() { return BoundingBox.infinite(); }
        /** getComponentToAddBoundingBox: 1.7.10 は 0～3 が南西北東 */
        public static Object func_78889_a(int x, int y, int z, int dx, int dy, int dz, int width, int height, int depth, int side) { return BoundingBox.orientBox(x, y, z, dx, dy, dz, width, height, depth, Direction.from2DDataValue(side)); }
        public static Object func_175897_a(int x, int y, int z, int dx, int dy, int dz, int width, int height, int depth, Direction side) { return BoundingBox.orientBox(x, y, z, dx, dy, dz, width, height, depth, side); }
        public static Object func_175899_a(int x0, int y0, int z0, int x1, int y1, int z1) { return BoundingBox.fromCorners(new Vec3i(x0, y0, z0), new Vec3i(x1, y1, z1)); }
    }

    public static final class OfPiece {
        public static BoundingBox func_74874_b(StructurePiece p) { return p.getBoundingBox(); }
        public static int func_74877_c(StructurePiece p) { return p.getGenDepth(); }
        public static BlockPos func_151553_a(StructurePiece p) { return p.getLocatorPosition(); }
        public static void func_181138_a(StructurePiece p, int x, int y, int z) { p.move(x, y, z); }
        public static Direction func_186165_e(StructurePiece p) { return p.getOrientation(); }
        public static void func_186164_a(StructurePiece p, Direction side) { p.setOrientation(side); }
    }

    public static final class PieceStatics {
        public static Object func_74883_a(List<StructurePiece> pieces, BoundingBox box) { return StructurePiece.findCollisionPiece(pieces, box); }
    }

    public static final class OfStart {
        public static BoundingBox func_75071_a(StructureStart s) { return s.getBoundingBox(); }
        public static List<?> func_75073_b(StructureStart s) { return s.getPieces(); }
        public static List<?> func_186161_c(StructureStart s) { return s.getPieces(); }
        public static boolean func_75069_d(StructureStart s) { return s.isValid(); }
        public static int func_143019_e(StructureStart s) { return s.getChunkPos().x; }
        public static int func_143018_f(StructureStart s) { return s.getChunkPos().z; }
        public static boolean func_175788_a(StructureStart s, Object chunk) { return true; }
    }

    public static final class OfTemplates {
        public static StructureTemplate func_186237_a(StructureTemplateManager m, MinecraftServer server, ResourceLocation name) { return m.getOrCreate(name); }
        public static StructureTemplate func_189942_b(StructureTemplateManager m, MinecraftServer server, ResourceLocation name) { return m.get(name).orElse(null); }
        public static boolean func_186235_b(StructureTemplateManager m, ResourceLocation name) { return m.get(name).isPresent(); }
        public static boolean func_186238_c(StructureTemplateManager m, MinecraftServer server, ResourceLocation name) { return m.save(name); }
        public static void func_189941_a(StructureTemplateManager m, ResourceLocation name) { m.remove(name); }
    }

    public static final class OfSettings {
        public static Object func_186217_a(StructurePlaceSettings s) { return s.copy(); }
        public static Object func_186214_a(StructurePlaceSettings s, Mirror mirror) { return s.setMirror(mirror); }
        public static Object func_186220_a(StructurePlaceSettings s, Rotation rotation) { return s.setRotation(rotation); }
        public static Object func_186222_a(StructurePlaceSettings s, boolean ignore) { return s.setIgnoreEntities(ignore); }
        /** 置かないブロック */
        public static Object func_186225_a(StructurePlaceSettings s, Block block) { return block == null ? s : s.addProcessor(new net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor(List.of(block))); }
        public static Object func_186218_a(StructurePlaceSettings s, net.minecraft.world.level.ChunkPos chunk) { return s.setBoundingBox(new BoundingBox(chunk.getMinBlockX(), -64, chunk.getMinBlockZ(), chunk.getMaxBlockX(), 319, chunk.getMaxBlockZ())); }
        public static Object func_186223_a(StructurePlaceSettings s, BoundingBox box) { return s.setBoundingBox(box); }
        public static Object func_189949_a(StructurePlaceSettings s, Long seed) { return s.setRandom(seed == null ? null : RandomSource.create(seed)); }
        public static Object func_189950_a(StructurePlaceSettings s, Object random) { return s.setRandom(random == null ? null : random(random)); }
        /** 一部だけ置く割合 */
        public static Object func_189946_a(StructurePlaceSettings s, float integrity) { return s.addProcessor(new net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor(Math.clamp(integrity, 0.0F, 1.0F))); }
        public static Mirror func_186212_b(StructurePlaceSettings s) { return s.getMirror(); }
        public static Rotation func_186215_c(StructurePlaceSettings s) { return s.getRotation(); }
        public static Object func_186226_b(StructurePlaceSettings s, boolean ignore) { return ignore ? s.addProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor.STRUCTURE_BLOCK) : s.popProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor.STRUCTURE_BLOCK); }
        public static boolean func_186227_h(StructurePlaceSettings s) { return s.getProcessors().contains(net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor.STRUCTURE_BLOCK); }
        public static Object func_189947_a(StructurePlaceSettings s, BlockPos p) { return s.getRandom(p); }
        public static float func_189948_f(StructurePlaceSettings s) { return 1.0F; }
        public static boolean func_186221_e(StructurePlaceSettings s) { return s.isIgnoreEntities(); }
        public static Object func_186219_f(StructurePlaceSettings s) { return null; }
        public static BoundingBox func_186213_g(StructurePlaceSettings s) { return s.getBoundingBox(); }
    }

    public static final class OfTemplate {
        public static BlockPos func_186259_a(StructureTemplate t) { return new BlockPos(t.getSize()); }
        public static void func_186252_a(StructureTemplate t, String author) { t.setAuthor(author); }
        public static String func_186261_b(StructureTemplate t) { return t.getAuthor(); }
        public static void func_186254_a(StructureTemplate t, Level w, BlockPos from, BlockPos size, boolean entities, Block ignored) { t.fillFromWorld(w, from, size, entities, ignored); }
        /** getDataBlocks */
        public static Map<BlockPos, String> func_186258_a(StructureTemplate t, BlockPos pos, StructurePlaceSettings settings) {
            Map<BlockPos, String> result = new HashMap<>();
            for (var each : t.filterBlocks(pos, settings, net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK)) if (each.nbt() != null && each.nbt().getString("mode").equals("DATA")) result.put(each.pos(), each.nbt().getString("metadata"));
            return result;
        }
        public static BlockPos func_186262_a(StructureTemplate t, StructurePlaceSettings a, BlockPos p, StructurePlaceSettings b, BlockPos q) { return t.calculateConnectedPosition(a, p, b, q); }
        /** addBlocksToWorld */
        public static void func_189962_a(StructureTemplate t, Level w, BlockPos p, StructurePlaceSettings settings, int flags) { if (w instanceof ServerLevel level) t.placeInWorld(level, p, p, settings, settings.getRandom(p), flags); }
        public static void func_189960_a(StructureTemplate t, Level w, BlockPos p, Object processor, StructurePlaceSettings settings, int flags) { func_189962_a(t, w, p, settings, flags); }
        public static void func_186253_b(StructureTemplate t, Level w, BlockPos p, StructurePlaceSettings settings) { func_189962_a(t, w, p, settings, 2); }
        public static void func_186260_a(StructureTemplate t, Level w, BlockPos p, StructurePlaceSettings settings) { func_189962_a(t, w, p, settings, 2); }
        public static BlockPos func_186257_a(StructureTemplate t, Rotation rotation) { return new BlockPos(t.getSize(rotation)); }
        public static BlockPos func_189961_a(StructureTemplate t, BlockPos p, Mirror mirror, Rotation rotation) { return t.getZeroPositionWithTransform(p, mirror, rotation); }
        public static CompoundTag func_189552_a(StructureTemplate t, CompoundTag tag) { return t.save(tag); }
        public static void func_186256_b(StructureTemplate t, CompoundTag tag) { t.load(BuiltInRegistries.BLOCK.asLookup(), tag); }
    }

    public static final class TemplateStatics {
        public static BlockPos func_186266_a(StructurePlaceSettings settings, BlockPos p) { return StructureTemplate.calculateRelativePosition(settings, p); }
        public static BlockPos func_191157_a(BlockPos p, Mirror mirror, Rotation rotation, int width, int depth) { return StructureTemplate.getZeroPositionWithTransform(p, mirror, rotation, width, depth); }
    }

    public static final class OfBlockInfo {
        public static BlockPos field_186242_a(StructureTemplate.StructureBlockInfo b) { return b.pos(); }
        public static BlockState field_186243_b(StructureTemplate.StructureBlockInfo b) { return b.state(); }
        public static CompoundTag field_186244_c(StructureTemplate.StructureBlockInfo b) { return b.nbt(); }
    }

    public static final class OfEntityInfo {
        public static Vec3 field_186247_a(StructureTemplate.StructureEntityInfo e) { return e.pos; }
        public static BlockPos field_186248_b(StructureTemplate.StructureEntityInfo e) { return e.blockPos; }
        public static CompoundTag field_186249_c(StructureTemplate.StructureEntityInfo e) { return e.nbt; }
    }

    // ---- 宝箱の表

    public static final class LootStatics {
        private static ResourceLocation at(String path) { return ResourceLocation.withDefaultNamespace(path); }
        public static Object field_186419_a() { return at("empty"); }
        public static Object field_186420_b() { return at("chests/spawn_bonus_chest"); }
        public static Object field_186421_c() { return at("chests/end_city_treasure"); }
        public static Object field_186422_d() { return at("chests/simple_dungeon"); }
        public static Object field_186423_e() { return at("chests/village/village_toolsmith"); }
        public static Object field_186424_f() { return at("chests/abandoned_mineshaft"); }
        public static Object field_186425_g() { return at("chests/nether_bridge"); }
        public static Object field_186426_h() { return at("chests/stronghold_library"); }
        public static Object field_186427_i() { return at("chests/stronghold_crossing"); }
        public static Object field_186428_j() { return at("chests/stronghold_corridor"); }
        public static Object field_186429_k() { return at("chests/desert_pyramid"); }
        public static Object field_186430_l() { return at("chests/jungle_temple"); }
        public static Object field_189420_m() { return at("chests/jungle_temple_dispenser"); }
        public static Object field_186431_m() { return at("chests/igloo_chest"); }
        public static Object field_191192_o() { return at("chests/woodland_mansion"); }
        public static Object field_186432_n() { return at("entities/witch"); }
        public static Object field_186433_o() { return at("entities/blaze"); }
        public static Object field_186434_p() { return at("entities/creeper"); }
        public static Object field_186435_q() { return at("entities/spider"); }
        public static Object field_186436_r() { return at("entities/cave_spider"); }
        public static Object field_186437_s() { return at("entities/giant"); }
        public static Object field_186438_t() { return at("entities/silverfish"); }
        public static Object field_186439_u() { return at("entities/enderman"); }
        public static Object field_186440_v() { return at("entities/guardian"); }
        public static Object field_186441_w() { return at("entities/elder_guardian"); }
        public static Object field_186442_x() { return at("entities/shulker"); }
        public static Object field_186443_y() { return at("entities/iron_golem"); }
        public static Object field_186444_z() { return at("entities/snow_golem"); }
        public static Object field_186393_A() { return at("entities/rabbit"); }
        public static Object field_186394_B() { return at("entities/chicken"); }
        public static Object field_186395_C() { return at("entities/pig"); }
        public static Object field_189969_E() { return at("entities/polar_bear"); }
        public static Object field_186396_D() { return at("entities/horse"); }
        public static Object field_191190_H() { return at("entities/donkey"); }
        public static Object field_191191_I() { return at("entities/mule"); }
        public static Object field_186397_E() { return at("entities/zombie_horse"); }
        public static Object field_186398_F() { return at("entities/skeleton_horse"); }
        public static Object field_186399_G() { return at("entities/cow"); }
        public static Object field_186400_H() { return at("entities/mooshroom"); }
        public static Object field_186401_I() { return at("entities/wolf"); }
        public static Object field_186402_J() { return at("entities/ocelot"); }
        public static Object field_186403_K() { return at("entities/sheep"); }
        private static Object sheep(String color) { return at("entities/sheep/" + color); }
        public static Object field_186404_L() { return sheep("white"); }
        public static Object field_186405_M() { return sheep("orange"); }
        public static Object field_186406_N() { return sheep("magenta"); }
        public static Object field_186407_O() { return sheep("light_blue"); }
        public static Object field_186408_P() { return sheep("yellow"); }
        public static Object field_186409_Q() { return sheep("lime"); }
        public static Object field_186410_R() { return sheep("pink"); }
        public static Object field_186411_S() { return sheep("gray"); }
        public static Object field_186412_T() { return sheep("light_gray"); }
        public static Object field_186413_U() { return sheep("cyan"); }
        public static Object field_186414_V() { return sheep("purple"); }
        public static Object field_186415_W() { return sheep("blue"); }
        public static Object field_186416_X() { return sheep("brown"); }
        public static Object field_186417_Y() { return sheep("green"); }
        public static Object field_186418_Z() { return sheep("red"); }
        public static Object field_186376_aa() { return sheep("black"); }
        public static Object field_186377_ab() { return at("entities/bat"); }
        public static Object field_186378_ac() { return at("entities/slime"); }
        public static Object field_186379_ad() { return at("entities/magma_cube"); }
        public static Object field_186380_ae() { return at("entities/ghast"); }
        public static Object field_186381_af() { return at("entities/squid"); }
        public static Object field_186382_ag() { return at("entities/endermite"); }
        public static Object field_186383_ah() { return at("entities/zombie"); }
        public static Object field_186384_ai() { return at("entities/zombified_piglin"); }
        public static Object field_186385_aj() { return at("entities/skeleton"); }
        public static Object field_186386_ak() { return at("entities/wither_skeleton"); }
        public static Object field_189968_an() { return at("entities/stray"); }
        public static Object field_186387_al() { return at("gameplay/fishing"); }
        public static Object field_186388_am() { return at("gameplay/fishing/junk"); }
        public static Object field_186389_an() { return at("gameplay/fishing/treasure"); }
        public static Object field_186390_ao() { return at("gameplay/fishing/fish"); }
        public static Object func_186375_a(ResourceLocation id) { return id; }
        public static Object func_186374_a() { return server().reloadableRegistries().getKeys(Registries.LOOT_TABLE); }
    }

    public static final class OfLootTables {
        /** getLootTableFromLocation */
        public static LootTable func_186521_a(ReloadableServerRegistries.Holder h, ResourceLocation id) { return h.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id)); }
        public static void func_186522_a(ReloadableServerRegistries.Holder h) { }
    }

    public static final class OfLootTable {
        /** generateLootForPools, fillInventory */
        public static List<ItemStack> func_186462_a(LootTable t, Object random, LootParams context) { return new ArrayList<>(t.getRandomItems(context, random(random))); }
        public static void func_186460_a(LootTable t, net.minecraft.world.Container box, Object random, LootParams context) { t.fill(box, context, random(random).nextLong()); }
    }
}
