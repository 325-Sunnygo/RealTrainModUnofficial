package com.portofino.realtrainmodunofficial.script.legacy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** 進捗・達成条件・レシピ本 (1.12.2) */
@SuppressWarnings("unused")
public final class LegacyAdvancementMembers {
    private LegacyAdvancementMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(AdvancementHolder.class, OfAdvancement.class, null);
        registry.add(Advancement.Builder.class, OfBuilder.class, BuilderStatics.class);
        registry.add(AdvancementProgress.class, OfProgress.class, ProgressStatics.class);
        registry.add(AdvancementRewards.class, OfRewards.class, RewardStatics.class);
        registry.add(Criterion.class, OfCriterion.class, CriterionStatics.class);
        registry.add(CriterionProgress.class, OfCriterionProgress.class, CriterionProgressStatics.class);
        registry.add(DisplayInfo.class, OfDisplay.class, DisplayStatics.class);
        registry.add(PlayerAdvancements.class, OfPlayer.class, null);
        registry.add(ServerAdvancementManager.class, OfManager.class, null);
        registry.add(CriteriaTriggers.class, null, TriggerStatics.class);
        registry.add(CriterionTrigger.class, OfTrigger.class, null);
        registry.add(CriterionTrigger.class, OfFire.class, null);
        registry.add(DamagePredicate.class, OfPredicate.class, AnyDamage.class);
        registry.add(DamageSourcePredicate.class, OfPredicate.class, AnySource.class);
        registry.add(DistancePredicate.class, OfPredicate.class, AnyDistance.class);
        registry.add(EnchantmentPredicate.class, OfPredicate.class, AnyEnchantment.class);
        registry.add(EntityPredicate.class, OfPredicate.class, AnyEntity.class);
        registry.add(ItemPredicate.class, OfPredicate.class, AnyItem.class);
        registry.add(LocationPredicate.class, OfPredicate.class, AnyLocation.class);
        registry.add(MobEffectsPredicate.class, OfPredicate.class, AnyEffects.class);
        registry.add(MinMaxBounds.class, OfPredicate.class, AnyBounds.class);
        registry.add(RecipeBook.class, OfRecipes.class, null);
    }

    private static <T> T parse(Codec<T> codec, JsonElement json) {
        return json == null || json.isJsonNull() ? null : codec.parse(RegistryOps.create(JsonOps.INSTANCE, LegacyMobMembers.registries()), json).getOrThrow();
    }

    static RegistryFriendlyByteBuf buffer(FriendlyByteBuf b) {
        return b instanceof RegistryFriendlyByteBuf known ? known : new RegistryFriendlyByteBuf(b, LegacyMobMembers.registries());
    }

    private static ServerAdvancementManager manager() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().getAdvancements();
    }

    private static net.minecraft.resources.ResourceKey<Level> world(Object id) {
        return LegacyWorldMembers.OfServer.func_71218_a(net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(), id instanceof Number number ? number.intValue() : LegacyLevelMembers.OfDimensionType.func_186068_a((net.minecraft.world.level.dimension.DimensionType) id)).dimension();
    }

    static RecipeHolder<?> holder(Object recipe) {
        if (recipe instanceof RecipeHolder<?> known) return known;
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer().getRecipeManager().getRecipes().stream().filter(each -> each.value() == recipe).findFirst().orElseThrow();
    }

    public static final class OfAdvancement {
        public static ResourceLocation func_192067_g(AdvancementHolder a) { return a.id(); }
        /** getParent, getChildren */
        public static Object func_192070_b(AdvancementHolder a) { return a.value().parent().map(id -> manager().get(id)).orElse(null); }
        public static Object func_192069_e(AdvancementHolder a) {
            List<AdvancementHolder> result = new ArrayList<>();
            AdvancementNode node = manager().tree().get(a);
            if (node != null) node.children().forEach(each -> result.add(each.holder()));
            return result;
        }
        public static void func_192071_a(AdvancementHolder a, AdvancementHolder child) { }
        public static Object func_192068_c(AdvancementHolder a) { return a.value().display().orElse(null); }
        public static Object func_192072_d(AdvancementHolder a) { return a.value().rewards(); }
        public static Map<?, ?> func_192073_f(AdvancementHolder a) { return a.value().criteria(); }
        public static int func_193124_g(AdvancementHolder a) { return a.value().requirements().size(); }
        public static String[][] func_192074_h(AdvancementHolder a) { return a.value().requirements().requirements().stream().map(each -> each.toArray(String[]::new)).toArray(String[][]::new); }
        public static Component func_193123_j(AdvancementHolder a) { return Advancement.name(a); }
        /** copy */
        public static Object func_192075_a(AdvancementHolder a) {
            Advancement.Builder builder = Advancement.Builder.advancement().rewards(a.value().rewards()).requirements(a.value().requirements());
            a.value().parent().ifPresent(builder::parent);
            a.value().display().ifPresent(builder::display);
            a.value().criteria().forEach(builder::addCriterion);
            return builder;
        }
    }

    public static final class OfBuilder {
        /** resolveParent, build */
        public static boolean func_192058_a(Advancement.Builder b, Object find) { return true; }
        public static Object func_192056_a(Advancement.Builder b, ResourceLocation id) { return b.build(id); }
        public static void func_192057_a(Advancement.Builder b, FriendlyByteBuf buffer) { AdvancementHolder.STREAM_CODEC.encode(buffer(buffer), b.build(ResourceLocation.withDefaultNamespace("script"))); }
    }

    public static final class BuilderStatics {
        public static Object func_192059_a(JsonObject json, Object context) { return OfAdvancement.func_192075_a(new AdvancementHolder(ResourceLocation.withDefaultNamespace("script"), parse(Advancement.CODEC, json))); }
        public static Object func_192060_b(FriendlyByteBuf buffer) { return OfAdvancement.func_192075_a(AdvancementHolder.STREAM_CODEC.decode(buffer(buffer))); }
    }

    public static final class OfProgress {
        public static void func_192099_a(AdvancementProgress p, Map<?, ?> criteria, Object groups) {
            List<List<String>> needs = new ArrayList<>();
            for (Object group : (Object[]) groups) needs.add(java.util.Arrays.stream((Object[]) group).map(String::valueOf).toList());
            p.update(new AdvancementRequirements(needs));
        }
        public static boolean func_192105_a(AdvancementProgress p) { return p.isDone(); }
        public static boolean func_192108_b(AdvancementProgress p) { return p.hasProgress(); }
        public static boolean func_192109_a(AdvancementProgress p, String name) { return p.grantProgress(name); }
        public static boolean func_192101_b(AdvancementProgress p, String name) { return p.revokeProgress(name); }
        public static void func_192104_a(AdvancementProgress p, FriendlyByteBuf buffer) { p.serializeToNetwork(buffer); }
        public static Object func_192106_c(AdvancementProgress p, String name) { return p.getCriterion(name); }
        public static float func_192103_c(AdvancementProgress p) { return p.getPercent(); }
        public static String func_193126_d(AdvancementProgress p) { return p.getProgressText() == null ? null : p.getProgressText().getString(); }
        public static Object func_192107_d(AdvancementProgress p) { return p.getRemainingCriteria(); }
        public static Object func_192102_e(AdvancementProgress p) { return p.getCompletedCriteria(); }
        public static Date func_193128_g(AdvancementProgress p) { return date(p.getFirstProgressDate()); }
        static Date date(java.time.Instant time) { return time == null ? null : Date.from(time); }
    }

    public static final class ProgressStatics {
        public static Object func_192100_b(FriendlyByteBuf buffer) { return AdvancementProgress.fromNetwork(buffer); }
    }

    public static final class OfRewards {
        public static void func_192113_a(AdvancementRewards r, ServerPlayer player) { r.grant(player); }
    }

    public static final class RewardStatics {
        public static Object field_192114_a() { return AdvancementRewards.EMPTY; }
    }

    public static final class OfCriterion {
        public static Object func_192143_a(Criterion<?> c) { return c.triggerInstance(); }
        public static void func_192140_a(Criterion<?> c, FriendlyByteBuf buffer) { }
    }

    public static final class CriterionStatics {
        public static Object func_192145_a(JsonObject json, Object context) { return parse(Criterion.CODEC, json); }
        public static Map<String, Object> func_192144_b(JsonObject json, Object context) {
            Map<String, Object> result = new java.util.LinkedHashMap<>();
            json.entrySet().forEach(each -> result.put(each.getKey(), parse(Criterion.CODEC, each.getValue())));
            return result;
        }
        /** 昔も名前しか送らない */
        public static Object func_192146_b(FriendlyByteBuf buffer) { return new Criterion<>(CriteriaTriggers.IMPOSSIBLE, new ImpossibleTrigger.TriggerInstance()); }
        public static Map<String, Object> func_192142_c(FriendlyByteBuf buffer) { return buffer.readMap(FriendlyByteBuf::readUtf, CriterionStatics::func_192146_b); }
        public static void func_192141_a(Map<?, ?> criteria, FriendlyByteBuf buffer) {
            buffer.writeVarInt(criteria.size());
            criteria.keySet().forEach(name -> buffer.writeUtf(String.valueOf(name)));
        }
    }

    public static final class OfCriterionProgress {
        public static boolean func_192151_a(CriterionProgress p) { return p.isDone(); }
        public static void func_192153_b(CriterionProgress p) { p.grant(); }
        public static void func_192154_c(CriterionProgress p) { p.revoke(); }
        public static Date func_193140_d(CriterionProgress p) { return OfProgress.date(p.getObtained()); }
        public static void func_192150_a(CriterionProgress p, FriendlyByteBuf buffer) { p.serializeToNetwork(buffer); }
        public static JsonElement func_192148_e(CriterionProgress p) {
            return p.getObtained() == null ? com.google.gson.JsonNull.INSTANCE : new JsonPrimitive(CriterionProgressStatics.FORMAT.format(p.getObtained().atZone(java.time.ZoneId.systemDefault())));
        }
    }

    public static final class CriterionProgressStatics {
        private static final java.time.format.DateTimeFormatter FORMAT = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", java.util.Locale.ROOT);
        public static Object func_192149_a(FriendlyByteBuf buffer, Object progress) { return CriterionProgress.fromNetwork(buffer); }
        public static Object func_192152_a(Object progress, String time) { return new CriterionProgress(java.time.ZonedDateTime.parse(time, FORMAT).toInstant()); }
    }

    public static final class OfDisplay {
        public static void func_192292_a(DisplayInfo d, float x, float y) { d.setLocation(x, y); }
        public static Component func_192297_a(DisplayInfo d) { return d.getTitle(); }
        public static Component func_193222_b(DisplayInfo d) { return d.getDescription(); }
        public static ItemStack func_192298_b(DisplayInfo d) { return d.getIcon(); }
        public static Object func_192293_c(DisplayInfo d) { return d.getBackground().orElse(null); }
        public static Object func_192291_d(DisplayInfo d) { return d.getType(); }
        public static float func_192299_e(DisplayInfo d) { return d.getX(); }
        public static float func_192296_f(DisplayInfo d) { return d.getY(); }
        public static boolean func_193223_h(DisplayInfo d) { return d.shouldShowToast(); }
        public static boolean func_193220_i(DisplayInfo d) { return d.shouldAnnounceChat(); }
        public static boolean func_193224_j(DisplayInfo d) { return d.isHidden(); }
        public static void func_192290_a(DisplayInfo d, FriendlyByteBuf buffer) { DisplayInfo.STREAM_CODEC.encode(buffer(buffer), d); }
    }

    public static final class DisplayStatics {
        public static Object func_192294_a(JsonObject json, Object context) { return parse(DisplayInfo.CODEC, json); }
        public static Object func_192295_b(FriendlyByteBuf buffer) { return DisplayInfo.STREAM_CODEC.decode(buffer(buffer)); }
    }

    public static final class OfPlayer {
        /** grantCriterion, revokeCriterion, getProgress, setSelectedTab */
        public static boolean func_192750_a(PlayerAdvancements p, AdvancementHolder a, String name) { return p.award(a, name); }
        public static boolean func_192744_b(PlayerAdvancements p, AdvancementHolder a, String name) { return p.revoke(a, name); }
        public static Object func_192747_a(PlayerAdvancements p, AdvancementHolder a) { return p.getOrStartProgress(a); }
        public static void func_194220_a(PlayerAdvancements p, AdvancementHolder a) { p.setSelectedTab(a); }
        public static void func_192749_b(PlayerAdvancements p) { p.save(); }
        public static void func_192741_b(PlayerAdvancements p, ServerPlayer player) { p.flushDirty(player); }
        public static void func_193766_b(PlayerAdvancements p) { p.reload(manager()); }
        public static void func_192745_a(PlayerAdvancements p) { p.stopListening(); }
        public static void func_192739_a(PlayerAdvancements p, ServerPlayer player) { p.setPlayer(player); }
    }

    public static final class OfManager {
        public static Object func_192778_a(ServerAdvancementManager m, ResourceLocation id) { return m.get(id); }
        public static Object func_192780_b(ServerAdvancementManager m) { return m.getAllAdvancements(); }
        public static void func_192779_a(ServerAdvancementManager m) { }
        public static boolean func_193767_b(ServerAdvancementManager m) { return false; }
    }

    public static final class TriggerStatics {
        public static Object field_192121_a() { return CriteriaTriggers.IMPOSSIBLE; }
        public static Object field_192122_b() { return CriteriaTriggers.PLAYER_KILLED_ENTITY; }
        public static Object field_192123_c() { return CriteriaTriggers.ENTITY_KILLED_PLAYER; }
        public static Object field_192124_d() { return CriteriaTriggers.ENTER_BLOCK; }
        public static Object field_192125_e() { return CriteriaTriggers.INVENTORY_CHANGED; }
        public static Object field_192126_f() { return CriteriaTriggers.RECIPE_UNLOCKED; }
        public static Object field_192127_g() { return CriteriaTriggers.PLAYER_HURT_ENTITY; }
        public static Object field_192128_h() { return CriteriaTriggers.ENTITY_HURT_PLAYER; }
        public static Object field_192129_i() { return CriteriaTriggers.ENCHANTED_ITEM; }
        public static Object field_192130_j() { return CriteriaTriggers.BREWED_POTION; }
        public static Object field_192131_k() { return CriteriaTriggers.CONSTRUCT_BEACON; }
        public static Object field_192132_l() { return CriteriaTriggers.USED_ENDER_EYE; }
        public static Object field_192133_m() { return CriteriaTriggers.SUMMONED_ENTITY; }
        public static Object field_192134_n() { return CriteriaTriggers.BRED_ANIMALS; }
        public static Object field_192135_o() { return CriteriaTriggers.LOCATION; }
        public static Object field_192136_p() { return CriteriaTriggers.SLEPT_IN_BED; }
        public static Object field_192137_q() { return CriteriaTriggers.CURED_ZOMBIE_VILLAGER; }
        public static Object field_192138_r() { return CriteriaTriggers.TRADE; }
        public static Object field_193132_s() { return CriteriaTriggers.ITEM_DURABILITY_CHANGED; }
        public static Object field_193133_t() { return CriteriaTriggers.LEVITATION; }
        public static Object field_193134_u() { return CriteriaTriggers.CHANGED_DIMENSION; }
        public static Object field_193135_v() { return CriteriaTriggers.TICK; }
        public static Object field_193136_w() { return CriteriaTriggers.TAME_ANIMAL; }
        public static Object field_193137_x() { return CriteriaTriggers.PLACED_BLOCK; }
        public static Object field_193138_y() { return CriteriaTriggers.CONSUME_ITEM; }
        public static Object field_193139_z() { return CriteriaTriggers.EFFECTS_CHANGED; }
        public static Object field_193130_A() { return CriteriaTriggers.USED_TOTEM; }
        public static Object field_193131_B() { return CriteriaTriggers.NETHER_TRAVEL; }
        public static Object func_192119_a(ResourceLocation id) { return BuiltInRegistries.TRIGGER_TYPES.get(id); }
        public static Object func_192120_a() { return BuiltInRegistries.TRIGGER_TYPES; }
    }

    public static final class OfTrigger {
        public static ResourceLocation func_192163_a(CriterionTrigger<?> t) { return BuiltInRegistries.TRIGGER_TYPES.getKey(t); }
        /** deserializeInstance */
        public static Object func_192166_a(CriterionTrigger<?> t, JsonObject json, Object context) { return parse(t.codec(), json); }
        /** addListener, removeListener */
        @SuppressWarnings("unchecked")
        public static void func_192165_a(CriterionTrigger<?> t, PlayerAdvancements player, CriterionTrigger.Listener<?> listener) { ((CriterionTrigger<CriterionTriggerInstance>) t).addPlayerListener(player, (CriterionTrigger.Listener<CriterionTriggerInstance>) listener); }
        @SuppressWarnings("unchecked")
        public static void func_192164_b(CriterionTrigger<?> t, PlayerAdvancements player, CriterionTrigger.Listener<?> listener) { ((CriterionTrigger<CriterionTriggerInstance>) t).removePlayerListener(player, (CriterionTrigger.Listener<CriterionTriggerInstance>) listener); }
        public static void func_192167_a(CriterionTrigger<?> t, PlayerAdvancements player) { t.removePlayerListeners(player); }
    }

    /** trigger: 条件を満たした知らせ */
    public static final class OfFire {
        public static void func_192168_a(BredAnimalsTrigger t, ServerPlayer p, Animal a, Animal b, AgeableMob child) { t.trigger(p, a, b, child); }
        public static void func_192173_a(BrewedPotionTrigger t, ServerPlayer p, Potion potion) { t.trigger(p, BuiltInRegistries.POTION.wrapAsHolder(potion)); }
        public static void func_193143_a(ChangeDimensionTrigger t, ServerPlayer p, Object from, Object to) { t.trigger(p, world(from), world(to)); }
        public static void func_192180_a(ConstructBeaconTrigger t, ServerPlayer p, BeaconBlockEntity beacon) { t.trigger(p, beacon.getUpdateTag(p.registryAccess()).getInt("Levels")); }
        public static void func_193148_a(ConsumeItemTrigger t, ServerPlayer p, ItemStack stack) { t.trigger(p, stack); }
        public static void func_192183_a(CuredZombieVillagerTrigger t, ServerPlayer p, Zombie zombie, Villager villager) { t.trigger(p, zombie, villager); }
        public static void func_193153_a(EffectsChangedTrigger t, ServerPlayer p) { t.trigger(p, null); }
        public static void func_192190_a(EnchantedItemTrigger t, ServerPlayer p, ItemStack stack, int levels) { t.trigger(p, stack, levels); }
        public static void func_192193_a(EnterBlockTrigger t, ServerPlayer p, BlockState state) { t.trigger(p, state); }
        public static void func_192200_a(EntityHurtPlayerTrigger t, ServerPlayer p, DamageSource source, float dealt, float taken, boolean blocked) { t.trigger(p, source, dealt, taken, blocked); }
        public static void func_192208_a(InventoryChangeTrigger t, ServerPlayer p, Inventory inventory) { t.trigger(p, inventory, p.getMainHandItem()); }
        public static void func_193158_a(ItemDurabilityTrigger t, ServerPlayer p, ItemStack stack, int damage) { t.trigger(p, stack, damage); }
        public static void func_192211_a(KilledTrigger t, ServerPlayer p, Entity entity, DamageSource source) { t.trigger(p, entity, source); }
        public static void func_193162_a(LevitationTrigger t, ServerPlayer p, Vec3 from, int time) { t.trigger(p, from, time); }
        public static void func_192220_a(PlayerHurtEntityTrigger t, ServerPlayer p, Entity entity, DamageSource source, float dealt, float taken, boolean blocked) { t.trigger(p, entity, source, dealt, taken, blocked); }
        public static void func_192225_a(RecipeUnlockedTrigger t, ServerPlayer p, Object recipe) { t.trigger(p, holder(recipe)); }
        public static void func_192229_a(SummonedEntityTrigger t, ServerPlayer p, Entity entity) { t.trigger(p, entity); }
        public static void func_193178_a(TameAnimalTrigger t, ServerPlayer p, Animal animal) { t.trigger(p, animal); }
        public static void func_192239_a(UsedEnderEyeTrigger t, ServerPlayer p, BlockPos pos) { t.trigger(p, pos); }
        public static void func_193187_a(UsedTotemTrigger t, ServerPlayer p, ItemStack stack) { t.trigger(p, stack); }
        public static void func_192215_a(PlayerTrigger t, ServerPlayer p) { t.trigger(p); }
        public static void func_193182_a(PlayerTrigger t, ServerPlayer p) { t.trigger(p); }
        public static void func_193173_a(ItemUsedOnLocationTrigger t, ServerPlayer p, BlockPos pos, ItemStack stack) { t.trigger(p, pos, stack); }
        public static void func_193168_a(DistanceTrigger t, ServerPlayer p, Vec3 from) { t.trigger(p, from); }
        public static void func_192234_a(TradeTrigger t, ServerPlayer p, Villager villager, ItemStack stack) { t.trigger(p, villager, stack); }
    }

    /** test */
    public static final class OfPredicate {
        public static boolean func_192365_a(DamagePredicate p, ServerPlayer player, DamageSource source, float dealt, float taken, boolean blocked) { return p.matches(player, source, dealt, taken, blocked); }
        public static boolean func_193418_a(DamageSourcePredicate p, ServerPlayer player, DamageSource source) { return p.matches(player, source); }
        public static boolean func_193422_a(DistancePredicate p, double x0, double y0, double z0, double x1, double y1, double z1) { return p.matches(x0, y0, z0, x1, y1, z1); }
        public static boolean func_192463_a(EnchantmentPredicate p, Map<?, ?> levels) {
            return levels.entrySet().stream().anyMatch(each -> p.enchantments().isEmpty() || p.enchantments().get().stream().anyMatch(holder -> holder.value() == LegacyValues.unwrap(each.getKey()) && p.level().matches(((Number) each.getValue()).intValue())));
        }
        public static boolean func_192482_a(EntityPredicate p, ServerPlayer player, Entity entity) { return p.matches(player, entity); }
        public static boolean func_192493_a(ItemPredicate p, ItemStack stack) { return p.test(stack); }
        public static boolean func_193452_a(LocationPredicate p, ServerLevel level, double x, double y, double z) { return p.matches(level, x, y, z); }
        public static boolean func_193453_a(LocationPredicate p, ServerLevel level, float x, float y, float z) { return p.matches(level, x, y, z); }
        public static boolean func_193469_a(MobEffectsPredicate p, Entity entity) { return p.matches(entity); }
        public static boolean func_193472_a(MobEffectsPredicate p, LivingEntity entity) { return p.matches(entity); }
        public static boolean func_193470_a(MobEffectsPredicate p, Map<?, ?> effects) {
            Map<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>, net.minecraft.world.effect.MobEffectInstance> now = new java.util.HashMap<>();
            effects.forEach((effect, value) -> now.put(BuiltInRegistries.MOB_EFFECT.wrapAsHolder((net.minecraft.world.effect.MobEffect) LegacyValues.unwrap(effect)), (net.minecraft.world.effect.MobEffectInstance) value));
            return p.matches(now);
        }
        public static boolean func_192514_a(MinMaxBounds.Doubles p, float value) { return p.matches(value); }
        public static boolean func_192513_a(MinMaxBounds.Doubles p, double value) { return p.matchesSqr(value); }
    }

    public static final class AnyDamage {
        public static Object field_192366_a() { return DamagePredicate.Builder.damageInstance().build(); }
        public static Object func_192364_a(JsonElement json) { DamagePredicate found = parse(DamagePredicate.CODEC, json); return found == null ? field_192366_a() : found; }
    }

    public static final class AnySource {
        public static Object field_192449_a() { return DamageSourcePredicate.Builder.damageType().build(); }
        public static Object func_192447_a(JsonElement json) { DamageSourcePredicate found = parse(DamageSourcePredicate.CODEC, json); return found == null ? field_192449_a() : found; }
    }

    public static final class AnyDistance {
        public static Object field_193423_a() { return DistancePredicate.absolute(MinMaxBounds.Doubles.ANY); }
        public static Object func_193421_a(JsonElement json) { DistancePredicate found = parse(DistancePredicate.CODEC, json); return found == null ? field_193423_a() : found; }
    }

    public static final class AnyEnchantment {
        public static Object field_192466_a() { return new EnchantmentPredicate(java.util.Optional.empty(), MinMaxBounds.Ints.ANY); }
        public static Object func_192464_a(JsonElement json) { EnchantmentPredicate found = parse(EnchantmentPredicate.CODEC, json); return found == null ? field_192466_a() : found; }
        public static Object[] func_192465_b(JsonElement json) { return each(json).stream().map(AnyEnchantment::func_192464_a).toArray(EnchantmentPredicate[]::new); }
    }

    public static final class AnyEntity {
        public static Object field_192483_a() { return EntityPredicate.Builder.entity().build(); }
        public static Object func_192481_a(JsonElement json) { EntityPredicate found = parse(EntityPredicate.CODEC, json); return found == null ? field_192483_a() : found; }
    }

    public static final class AnyItem {
        public static Object field_192495_a() { return ItemPredicate.Builder.item().build(); }
        public static Object func_192492_a(JsonElement json) { ItemPredicate found = parse(ItemPredicate.CODEC, json); return found == null ? field_192495_a() : found; }
        public static Object[] func_192494_b(JsonElement json) { return each(json).stream().map(AnyItem::func_192492_a).toArray(ItemPredicate[]::new); }
    }

    public static final class AnyLocation {
        public static Object field_193455_a() { return LocationPredicate.Builder.location().build(); }
        public static Object func_193454_a(JsonElement json) { LocationPredicate found = parse(LocationPredicate.CODEC, json); return found == null ? field_193455_a() : found; }
    }

    public static final class AnyEffects {
        public static Object field_193473_a() { return new MobEffectsPredicate(Map.of()); }
        public static Object func_193471_a(JsonElement json) { MobEffectsPredicate found = parse(MobEffectsPredicate.CODEC, json); return found == null ? field_193473_a() : found; }
    }

    public static final class AnyBounds {
        public static Object field_192516_a() { return MinMaxBounds.Doubles.ANY; }
        public static Object func_192515_a(JsonElement json) { MinMaxBounds.Doubles found = parse(MinMaxBounds.Doubles.CODEC, json); return found == null ? field_192516_a() : found; }
    }

    private static List<JsonElement> each(JsonElement json) {
        return json instanceof JsonArray array ? array.asList() : List.of();
    }

    public static final class OfRecipes {
        /** unlock, isUnlocked, lock, isNew, markSeen, markNew */
        public static void func_194073_a(RecipeBook b, Object recipe) { b.add(holder(recipe)); }
        public static boolean func_193830_f(RecipeBook b, Object recipe) { return b.contains(holder(recipe)); }
        public static void func_193831_b(RecipeBook b, Object recipe) { b.remove(holder(recipe)); }
        public static boolean func_194076_e(RecipeBook b, Object recipe) { return b.willHighlight(holder(recipe)); }
        public static void func_194074_f(RecipeBook b, Object recipe) { b.removeHighlight(holder(recipe)); }
        public static void func_193825_e(RecipeBook b, Object recipe) { b.addHighlight(holder(recipe)); }
        /** isGuiOpen, isFilteringCraftable */
        public static boolean func_192812_b(RecipeBook b) { return b.isOpen(RecipeBookType.CRAFTING); }
        public static void func_192813_a(RecipeBook b, boolean open) { b.setOpen(RecipeBookType.CRAFTING, open); }
        public static boolean func_192815_c(RecipeBook b) { return b.isFiltering(RecipeBookType.CRAFTING); }
        public static void func_192810_b(RecipeBook b, boolean filter) { b.setFiltering(RecipeBookType.CRAFTING, filter); }
    }
}
