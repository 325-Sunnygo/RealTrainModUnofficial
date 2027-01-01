package com.portofino.realtrainmodunofficial.script.legacy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.TreeNodePosition;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.entity.decoration.PaintingVariants;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 進捗の条件の判定・進捗の木・絵・保存・構造物の検索 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyTriggerMembers {
    private LegacyTriggerMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        for (Class<?> type : List.of(BredAnimalsTrigger.TriggerInstance.class, BrewedPotionTrigger.TriggerInstance.class, ChangeDimensionTrigger.TriggerInstance.class, ConstructBeaconTrigger.TriggerInstance.class, ConsumeItemTrigger.TriggerInstance.class, CuredZombieVillagerTrigger.TriggerInstance.class, EffectsChangedTrigger.TriggerInstance.class, EnchantedItemTrigger.TriggerInstance.class, EnterBlockTrigger.TriggerInstance.class, EntityHurtPlayerTrigger.TriggerInstance.class, InventoryChangeTrigger.TriggerInstance.class, ItemDurabilityTrigger.TriggerInstance.class, KilledTrigger.TriggerInstance.class, LevitationTrigger.TriggerInstance.class, PlayerTrigger.TriggerInstance.class, DistanceTrigger.TriggerInstance.class, ItemUsedOnLocationTrigger.TriggerInstance.class, PlayerHurtEntityTrigger.TriggerInstance.class, RecipeUnlockedTrigger.TriggerInstance.class, SummonedEntityTrigger.TriggerInstance.class, TameAnimalTrigger.TriggerInstance.class, TradeTrigger.TriggerInstance.class, UsedEnderEyeTrigger.TriggerInstance.class, UsedTotemTrigger.TriggerInstance.class)) {
            registry.add(type, OfTest.class, null);
        }
        registry.add(CriterionTriggerInstance.class, OfInstance.class, null);
        registry.add(MobEffectsPredicate.MobEffectInstancePredicate.class, OfEffect.class, EffectStatics.class);
        registry.add(NbtPredicate.class, OfNbt.class, NbtStatics.class);
        registry.add(PlayerTrigger.class, null, TickStatics.class);
        registry.add(CriterionTrigger.Listener.class, OfListener.class, null);
        registry.add(AdvancementTree.class, OfTree.class, null);
        registry.add(AdvancementType.class, OfFrame.class, FrameStatics.class);
        registry.add(TreeNodePosition.class, null, NodeStatics.class);
        registry.add(PaintingVariant.class, OfArt.class, ArtStatics.class);
        registry.add(PaintingVariants.class, null, ArtStatics.class);
        registry.add(VillageSiege.class, OfSiege.class, null);
        registry.add(MerchantOffer.class, OfOffer.class, null);
        registry.add(ChunkStorage.class, OfLoader.class, LoaderStatics.class);
        registry.add(StructureManager.class, OfStructures.class, null);
        registry.add(StructurePiece.class, OfPiece.class, null);
        registry.add(StructureStart.class, OfStart.class, null);
        registry.add(StructureProcessor.class, OfProcessor.class, null);
        registry.add(StructureTemplate.class, null, FixStatics.class);
        registry.add(BuiltInLootTables.class, null, LootStatics.class);
        registry.add(LootPoolEntryContainer.class, OfEntry.class, EntryStatics.class);
        registry.add(net.minecraft.commands.CommandSource.class, OfCommandSource.class, null);
        registry.add(net.minecraft.commands.functions.CommandFunction.class, OfFunction.class, FunctionStatics.class);
        registry.add(net.minecraft.util.ArrayListDeque.class, OfBoundList.class, null);
        registry.add(net.minecraft.network.syncher.SynchedEntityData.DataItem.class, OfDataItem.class, null);
        registry.add(net.minecraft.server.rcon.RconConsoleSource.class, null, ConsoleStatics.class);
        registry.add(ServerLevel.class, null, DemoStatics.class);
        registry.add(net.minecraft.stats.ServerStatsCounter.class, null, StatFileStatics.class);
    }

    private static MinecraftServer server() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    private static RandomSource random(Object random) {
        return random instanceof java.util.Random old ? RandomSource.create(old.nextLong()) : random instanceof RandomSource now ? now : RandomSource.create();
    }

    private static <T> T parse(com.mojang.serialization.Codec<T> codec, JsonElement json) {
        return json == null || json.isJsonNull() ? null : codec.parse(RegistryOps.create(JsonOps.INSTANCE, LegacyMobMembers.registries()), json).result().orElse(null);
    }

    // ---- 進捗

    public static final class OfTest {
        private static LootContext at(ServerPlayer p, Entity entity) { return EntityPredicate.createContext(p, entity); }
        public static boolean func_192246_a(BredAnimalsTrigger.TriggerInstance t, ServerPlayer p, Entity a, Entity b, Entity child) { return t.matches(at(p, a), at(p, b), child == null ? null : at(p, child)); }
        public static boolean func_192250_a(BrewedPotionTrigger.TriggerInstance t, Potion potion) { return t.matches(BuiltInRegistries.POTION.wrapAsHolder(potion)); }
        public static boolean func_193190_a(ChangeDimensionTrigger.TriggerInstance t, Object from, Object to) { return t.matches(world(from), world(to)); }
        private static ResourceKey<Level> world(Object type) { return LegacyValues.unwrap(type) instanceof ResourceKey<?> key ? key.cast(Registries.DIMENSION).orElse(Level.OVERWORLD) : Level.OVERWORLD; }
        public static boolean func_192252_a(ConstructBeaconTrigger.TriggerInstance t, BeaconBlockEntity beacon) { return t.matches(beacon.getUpdateTag(beacon.getLevel().registryAccess()).getInt("Levels")); }
        public static boolean func_193193_a(ConsumeItemTrigger.TriggerInstance t, ItemStack stack) { return t.matches(stack); }
        public static boolean func_192254_a(CuredZombieVillagerTrigger.TriggerInstance t, ServerPlayer p, Entity zombie, Entity villager) { return t.matches(at(p, zombie), at(p, villager)); }
        public static boolean func_193195_a(EffectsChangedTrigger.TriggerInstance t, ServerPlayer p) { return t.matches(p, null); }
        public static boolean func_192257_a(EnchantedItemTrigger.TriggerInstance t, ItemStack stack, int levels) { return t.matches(stack, levels); }
        public static boolean func_192260_a(EnterBlockTrigger.TriggerInstance t, BlockState state) { return t.matches(state); }
        public static boolean func_192263_a(EntityHurtPlayerTrigger.TriggerInstance t, ServerPlayer p, DamageSource source, float dealt, float taken, boolean blocked) { return t.matches(p, source, dealt, taken, blocked); }
        public static boolean func_192265_a(InventoryChangeTrigger.TriggerInstance t, Inventory inventory) {
            int full = 0, empty = 0, used = 0;
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (stack.isEmpty()) empty++;
                else if (stack.getCount() >= stack.getMaxStackSize()) { used++; full++; }
                else used++;
            }
            return t.matches(inventory, inventory.getSelected(), full, empty, used);
        }
        public static boolean func_193197_a(ItemDurabilityTrigger.TriggerInstance t, ItemStack stack, int damage) { return t.matches(stack, damage); }
        public static boolean func_192270_a(KilledTrigger.TriggerInstance t, ServerPlayer p, Entity entity, DamageSource source) { return t.matches(p, at(p, entity), source); }
        public static boolean func_193201_a(LevitationTrigger.TriggerInstance t, ServerPlayer p, Vec3 from, int time) { return t.matches(p, from, time); }
        /** 場所の条件: その場所にいる人で確かめる */
        public static boolean func_193204_a(PlayerTrigger.TriggerInstance t, ServerLevel level, double x, double y, double z) {
            var player = level.getNearestPlayer(x, y, z, 1.0D, false);
            return t.player().isEmpty() || player instanceof ServerPlayer found && t.player().get().matches(at(found, found));
        }
        public static boolean func_193206_a(DistanceTrigger.TriggerInstance t, ServerLevel level, Vec3 from, double x, double y, double z) { return t.matches(level, from, new Vec3(x, y, z)); }
        public static boolean func_193210_a(ItemUsedOnLocationTrigger.TriggerInstance t, BlockState state, BlockPos p, ServerLevel level, ItemStack stack) {
            var player = level.getNearestPlayer(p.getX(), p.getY(), p.getZ(), 64.0D, false);
            if (player == null) return false;
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, p.getCenter())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, state)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, stack)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ADVANCEMENT_LOCATION);
            return t.matches(new LootContext.Builder(params).create(java.util.Optional.empty()));
        }
        public static boolean func_192278_a(PlayerHurtEntityTrigger.TriggerInstance t, ServerPlayer p, Entity entity, DamageSource source, float dealt, float taken, boolean blocked) { return t.matches(p, at(p, entity), source, dealt, taken, blocked); }
        public static boolean func_193215_a(RecipeUnlockedTrigger.TriggerInstance t, Object recipe) { return t.matches(LegacyAdvancementMembers.holder(recipe)); }
        public static boolean func_192283_a(SummonedEntityTrigger.TriggerInstance t, ServerPlayer p, Entity entity) { return t.matches(at(p, entity)); }
        public static boolean func_193216_a(TameAnimalTrigger.TriggerInstance t, ServerPlayer p, Entity animal) { return t.matches(at(p, animal)); }
        public static boolean func_192285_a(TradeTrigger.TriggerInstance t, ServerPlayer p, Entity villager, ItemStack stack) { return t.matches(at(p, villager), stack); }
        public static boolean func_192288_a(UsedEnderEyeTrigger.TriggerInstance t, double distance) { return t.matches(distance); }
        public static boolean func_193218_a(UsedTotemTrigger.TriggerInstance t, ItemStack stack) { return t.matches(stack); }
    }

    public static final class OfInstance {
        /** getId: この条件を持つトリガーの名前 */
        public static Object func_192244_a(CriterionTriggerInstance t) {
            String name = t.getClass().getEnclosingClass() == null ? "" : t.getClass().getEnclosingClass().getName();
            return BuiltInRegistries.TRIGGER_TYPES.stream().filter(each -> each.getClass().getName().equals(name)).findFirst().map(BuiltInRegistries.TRIGGER_TYPES::getKey).orElse(null);
        }
    }

    public static final class OfEffect {
        public static boolean func_193463_a(MobEffectsPredicate.MobEffectInstancePredicate p, net.minecraft.world.effect.MobEffectInstance effect) { return p.matches(effect); }
    }

    public static final class EffectStatics {
        public static Object func_193464_a(JsonObject json) { return parse(MobEffectsPredicate.MobEffectInstancePredicate.CODEC, json); }
    }

    public static final class OfNbt {
        public static boolean func_193478_a(NbtPredicate p, ItemStack stack) { return p.matches(stack); }
        public static boolean func_193475_a(NbtPredicate p, Entity entity) { return p.matches(entity); }
        public static boolean func_193477_a(NbtPredicate p, Tag tag) { return p.matches(tag); }
    }

    public static final class NbtStatics {
        public static Object field_193479_a() { return new NbtPredicate(new CompoundTag()); }
        public static Object func_193476_a(JsonElement json) {
            try {
                return json == null || json.isJsonNull() ? field_193479_a() : new NbtPredicate(TagParser.parseTag(json.getAsString()));
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                throw new com.google.gson.JsonSyntaxException("Invalid nbt tag: " + e.getMessage());
            }
        }
    }

    public static final class TickStatics {
        public static Object field_193183_a() { return BuiltInRegistries.TRIGGER_TYPES.getKey(CriteriaTriggers.TICK); }
    }

    public static final class OfListener {
        public static Object func_192158_a(CriterionTrigger.Listener<?> l) { return l.trigger(); }
        public static void func_192159_a(CriterionTrigger.Listener<?> l, PlayerAdvancements player) { l.run(player); }
    }

    public static final class OfTree {
        private static ResourceLocation id(Object key) { return (ResourceLocation) LegacyValues.unwrap(key); }
        public static void func_192085_a(AdvancementTree t, Set<?> ids) { Set<ResourceLocation> gone = new java.util.HashSet<>(); ids.forEach(each -> gone.add(id(each))); t.remove(gone); }
        public static void func_192083_a(AdvancementTree t, Map<?, ?> made) {
            List<AdvancementHolder> added = new ArrayList<>();
            made.forEach((id, value) -> {
                if (value instanceof AdvancementHolder holder) added.add(holder);
                else if (value instanceof net.minecraft.advancements.Advancement.Builder builder) added.add(builder.build(id(id)));
            });
            t.addAll(added);
        }
        public static void func_192087_a(AdvancementTree t) { t.clear(); }
        public static List<Object> func_192088_b(AdvancementTree t) { List<Object> result = new ArrayList<>(); t.roots().forEach(each -> result.add(each.holder())); return result; }
        public static List<Object> func_192089_c(AdvancementTree t) { List<Object> result = new ArrayList<>(); t.nodes().forEach(each -> result.add(each.holder())); return result; }
        public static Object func_192084_a(AdvancementTree t, ResourceLocation id) { var node = t.get(id); return node == null ? null : node.holder(); }
        public static void func_192086_a(AdvancementTree t, AdvancementTree.Listener listener) { t.setListener(listener); }
    }

    public static final class OfFrame {
        public static String func_192307_a(AdvancementType t) { return t.getSerializedName(); }
        public static int func_192309_b(AdvancementType t) { return t == AdvancementType.TASK ? 0 : t == AdvancementType.CHALLENGE ? 26 : 52; }
        public static Object func_193229_c(AdvancementType t) { return t.getChatColor(); }
    }

    public static final class FrameStatics {
        public static Object func_192308_a(String name) { return AdvancementType.valueOf(name.toUpperCase(java.util.Locale.ROOT)); }
    }

    public static final class NodeStatics {
        public static void func_192323_a(Object advancement) {
            if (LegacyValues.unwrap(advancement) instanceof AdvancementHolder holder && server().getAdvancements().tree().get(holder) instanceof net.minecraft.advancements.AdvancementNode node) TreeNodePosition.run(node);
        }
    }

    // ---- Entity

    /** EnumArt */
    public static final class OfArt {
        /** 1.7.10 の名前: Kebab, Aztec2, SkullAndRoses */
        public static String field_75702_A(PaintingVariant v) {
            StringBuilder name = new StringBuilder();
            for (String part : v.assetId().getPath().split("_")) name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            return name.toString();
        }
        public static int field_75703_B(PaintingVariant v) { return v.width() * 16; }
        public static int field_75704_C(PaintingVariant v) { return v.height() * 16; }
        /** 旧い 1 枚絵の中の位置 */
        private static final Map<String, int[]> PLACE = Map.ofEntries(Map.entry("kebab", new int[]{0, 0}), Map.entry("aztec", new int[]{16, 0}), Map.entry("alban", new int[]{32, 0}), Map.entry("aztec2", new int[]{48, 0}), Map.entry("bomb", new int[]{64, 0}), Map.entry("plant", new int[]{80, 0}), Map.entry("wasteland", new int[]{96, 0}), Map.entry("pool", new int[]{0, 32}), Map.entry("courbet", new int[]{32, 32}), Map.entry("sea", new int[]{64, 32}), Map.entry("sunset", new int[]{96, 32}), Map.entry("creebet", new int[]{128, 32}), Map.entry("wanderer", new int[]{0, 64}), Map.entry("graham", new int[]{16, 64}), Map.entry("match", new int[]{0, 128}), Map.entry("bust", new int[]{32, 128}), Map.entry("stage", new int[]{64, 128}), Map.entry("void", new int[]{96, 128}), Map.entry("skull_and_roses", new int[]{128, 128}), Map.entry("wither", new int[]{160, 128}), Map.entry("fighters", new int[]{0, 96}), Map.entry("pointer", new int[]{0, 192}), Map.entry("pigscene", new int[]{64, 192}), Map.entry("burning_skull", new int[]{128, 192}), Map.entry("skeleton", new int[]{192, 64}), Map.entry("donkey_kong", new int[]{192, 112}));
        public static int field_75699_D(PaintingVariant v) { return PLACE.getOrDefault(v.assetId().getPath(), new int[2])[0]; }
        public static int field_75700_E(PaintingVariant v) { return PLACE.getOrDefault(v.assetId().getPath(), new int[2])[1]; }
    }

    public static final class ArtStatics {
        public static int field_75728_z() { return "SkullAndRoses".length(); }
        public static int field_180001_A() { return "SkullAndRoses".length(); }
    }

    public static final class OfSiege {
        public static void func_75528_a(VillageSiege s) { s.tick(server().overworld(), true, true); }
    }

    public static final class OfOffer {
        /** 作り直した中身は new で受け取る。回数だけはここで合わせる */
        public static void func_77390_a(MerchantOffer o, CompoundTag tag) { o.resetUses(); for (int i = 0; i < tag.getInt("uses"); i++) o.increaseUses(); }
    }

    // ---- 保存

    public static final class OfLoader {
        private static ServerLevel level(Object world) { return (ServerLevel) LegacyValues.unwrap(world); }
        public static LevelChunk func_75815_a(ChunkStorage s, Object world, int x, int z) { return level(world).getChunk(x, z); }
        public static void func_75816_a(ChunkStorage s, Object world, LevelChunk chunk) { s.write(chunk.getPos(), net.minecraft.world.level.chunk.storage.ChunkSerializer.write(level(world), chunk)); chunk.setUnsaved(false); }
        public static void func_75819_b(ChunkStorage s, Object world, Object chunk) { }
        public static void func_75817_a(ChunkStorage s) { }
        public static void func_75818_b(ChunkStorage s) { s.flushWorker(); }
        public static boolean func_75814_c(ChunkStorage s) { s.flushWorker(); return false; }
        public static boolean func_191063_a(ChunkStorage s, int x, int z) { return s.read(new ChunkPos(x, z)).join().isPresent(); }
    }

    public static final class LoaderStatics {
        public static void func_189889_a(Object fixer) { }
        private static Entity make(CompoundTag tag, Object world, java.util.function.Consumer<Entity> place, boolean spawn) {
            Level level = (Level) LegacyValues.unwrap(world);
            return EntityType.loadEntityRecursive(tag, level, entity -> { place.accept(entity); if (spawn) level.addFreshEntity(entity); return entity; });
        }
        public static Object func_186050_a(CompoundTag tag, Object world, Object chunk) { return make(tag, world, entity -> { }, true); }
        public static Object func_186054_a(CompoundTag tag, Object world, double x, double y, double z, boolean spawn) { return make(tag, world, entity -> entity.moveTo(x, y, z, entity.getYRot(), entity.getXRot()), spawn); }
        public static void func_186052_a(Entity entity, Object world) { ((Level) LegacyValues.unwrap(world)).addFreshEntity(entity); entity.getIndirectPassengers().forEach(((Level) LegacyValues.unwrap(world))::addFreshEntity); }
        public static Object func_186051_a(CompoundTag tag, Object world, boolean spawn) { return make(tag, world, entity -> { }, spawn); }
    }

    // ---- 構造物

    /** どの種類の構造物でも探す */
    public static final class OfStructures {
        private static ServerLevel level(Object world) { return LegacyValues.unwrap(world) instanceof ServerLevel level ? level : server().overworld(); }
        private static ServerLevel level(StructureManager m) { for (ServerLevel each : server().getAllLevels()) if (each.structureManager() == m) return each; return server().overworld(); }
        public static String func_143025_a(StructureManager m) { return "Village"; }
        public static boolean func_75051_a(StructureManager m, Object world, Object random, int x, int z) { return false; }
        public static boolean func_175794_a(StructureManager m, Object world, Object random, ChunkPos chunk) { return false; }
        public static boolean func_75048_a(StructureManager m, int x, int y, int z) { return func_175795_b(m, new BlockPos(x, y, z)); }
        public static boolean func_142038_b(StructureManager m, int x, int y, int z) { return m.hasAnyStructureAt(new BlockPos(x, y, z)); }
        public static boolean func_175795_b(StructureManager m, BlockPos p) { return m.getStructureWithPieceAt(p, structure -> true).isValid(); }
        public static boolean func_175796_a(StructureManager m, Object world, BlockPos p) { return level(world).structureManager().hasAnyStructureAt(p); }
        public static BlockPos func_180706_b(StructureManager m, Object world, BlockPos p, boolean unexplored) { return level(world).findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE, p, 100, unexplored); }
        public static Object func_151545_a(StructureManager m, Object world, int x, int y, int z) { BlockPos found = func_180706_b(m, world, new BlockPos(x, y, z), false); return found == null ? null : new jp.ngt.mccompat.ChunkCoordinates(found.getX(), found.getY(), found.getZ()); }
    }

    private static StructurePieceSerializationContext context() { return StructurePieceSerializationContext.fromLevel(server().overworld()); }

    public static final class OfPiece {
        public static CompoundTag func_143010_b(StructurePiece p) { return p.createTag(context()); }
        public static void func_143009_a(StructurePiece p, Object world, CompoundTag tag) { p.setGenDepth(tag.getInt("GD")); }
        public static void func_74861_a(StructurePiece p, StructurePiece start, List<StructurePiece> pieces, Object random) {
            p.addChildren(start, new net.minecraft.world.level.levelgen.structure.StructurePieceAccessor() {
                @Override
                public void addPiece(StructurePiece piece) { pieces.add(piece); }
                @Override
                public StructurePiece findCollisionPiece(BoundingBox box) { return StructurePiece.findCollisionPiece(pieces, box); }
            }, random(random));
        }
        public static boolean func_74875_a(StructurePiece p, Object world, Object random, BoundingBox box) {
            ServerLevel level = (ServerLevel) LegacyValues.unwrap(world);
            BlockPos center = box.getCenter();
            p.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), random(random), box, new ChunkPos(center), center);
            return true;
        }
    }

    public static final class OfStart {
        public static void func_75068_a(StructureStart s, Object world, Object random, BoundingBox box) { ServerLevel level = (ServerLevel) LegacyValues.unwrap(world); s.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(), random(random), box, new ChunkPos(box.getCenter())); }
        public static CompoundTag func_143021_a(StructureStart s, int x, int z) { return s.createTag(context(), new ChunkPos(x, z)); }
        public static void func_143022_a(StructureStart s, CompoundTag tag) { tag.merge(s.createTag(context(), s.getChunkPos())); }
        /** 中身は作ったときに決まる */
        public static void func_143020_a(StructureStart s, Object world, CompoundTag tag) { }
        public static void func_143017_b(StructureStart s, CompoundTag tag) { }
        public static void func_175787_b(StructureStart s, ChunkPos chunk) { }
    }

    public static final class OfProcessor {
        public static Object func_189943_a(StructureProcessor p, Object world, BlockPos at, StructureTemplate.StructureBlockInfo info) { return p.processBlock((Level) LegacyValues.unwrap(world), at, at, info, info, new StructurePlaceSettings()); }
    }

    public static final class FixStatics {
        public static void func_191158_a(Object fixer) { }
    }

    // ---- 宝箱の表

    public static final class LootStatics {
        private static ResourceLocation at(String path) { return ResourceLocation.withDefaultNamespace("entities/" + path); }
        public static Object field_191182_ar() { return at("husk"); }
        public static Object field_191183_as() { return at("zombie_villager"); }
        public static Object field_191184_at() { return at("villager"); }
        public static Object field_191185_au() { return at("evoker"); }
        public static Object field_191186_av() { return at("vindicator"); }
        public static Object field_191187_aw() { return at("llama"); }
        public static Object field_192561_ax() { return at("parrot"); }
        public static Object field_191188_ax() { return at("vex"); }
        public static Object field_191189_ay() { return at("ender_dragon"); }
        public static boolean func_193579_b() { return true; }
    }

    public static final class OfEntry {
        private static JsonObject json(LootPoolEntryContainer e) { return LootPoolEntries.CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, LegacyMobMembers.registries()), e).result().map(JsonElement::getAsJsonObject).orElseGet(JsonObject::new); }
        private static int number(JsonObject json, String name, int none) { return json.has(name) ? json.get(name).getAsInt() : none; }
        public static int func_186361_a(LootPoolEntryContainer e, float luck) { JsonObject json = json(e); return Math.max(net.minecraft.util.Mth.floor(number(json, "weight", 1) + number(json, "quality", 0) * luck), 0); }
        public static void func_186363_a(LootPoolEntryContainer e, Collection<ItemStack> result, Object random, LootContext context) { e.expand(context, entry -> entry.createItemStack(result::add, context)); }
    }

    public static final class EntryStatics {
        private static Object read(JsonObject json, int weight, int quality, String type) {
            JsonObject now = json.deepCopy();
            now.addProperty("type", type);
            now.addProperty("weight", weight);
            now.addProperty("quality", quality);
            if (type.equals("minecraft:loot_table") && now.has("name")) now.add("value", now.remove("name"));
            return parse(LootPoolEntries.CODEC, now);
        }
        public static Object func_186372_a(JsonObject json, Object context, int weight, int quality, Object conditions) { return read(json, weight, quality, "minecraft:empty"); }
        public static Object func_186367_a(JsonObject json, Object context, int weight, int quality, Object conditions) { return read(json, weight, quality, "minecraft:item"); }
        public static Object func_186370_a(JsonObject json, Object context, int weight, int quality, Object conditions) { return read(json, weight, quality, "minecraft:loot_table"); }
    }

    // ---- そのほか

    public static final class OfCommandSource {
        /** notifyListener: 結果を管理者へ知らせる */
        public static void func_152372_a(net.minecraft.commands.CommandSource s, Object sender, Object command, int flags, String key, Object... values) { s.sendSystemMessage(Component.translatable(key, values)); }
    }

    public static final class OfFunction {
        public static Object[] func_193528_a(net.minecraft.commands.functions.CommandFunction<?> f) { return f instanceof net.minecraft.commands.functions.PlainTextFunction<?> plain ? plain.entries().toArray() : new Object[0]; }
    }

    public static final class FunctionStatics {
        public static Object func_193527_a(Object manager, List<String> lines) {
            MinecraftServer server = server();
            return net.minecraft.commands.functions.CommandFunction.fromLines(ResourceLocation.withDefaultNamespace("script"), server.getCommands().getDispatcher(), server.createCommandSourceStack(), lines);
        }
    }

    public static final class OfBoundList {
        @SuppressWarnings("unchecked")
        public static Object func_152757_a(net.minecraft.util.ArrayListDeque<?> d, Object value) { ((net.minecraft.util.ArrayListDeque<Object>) d).addLast(value); return value; }
        public static int func_152758_b(net.minecraft.util.ArrayListDeque<?> d) { return d.capacity(); }
        public static Object[] func_152756_c(net.minecraft.util.ArrayListDeque<?> d) { return d.toArray(); }
    }

    public static final class OfDataItem {
        @SuppressWarnings("unchecked")
        public static Object func_192735_d(net.minecraft.network.syncher.SynchedEntityData.DataItem<?> d) { var item = (net.minecraft.network.syncher.SynchedEntityData.DataItem<Object>) d; return new net.minecraft.network.syncher.SynchedEntityData.DataItem<>(item.getAccessor(), item.getValue()); }
    }

    public static final class ConsoleStatics {
        public static Object field_70010_a() { return new net.minecraft.server.rcon.RconConsoleSource(server()); }
    }

    public static final class DemoStatics {
        public static Object field_73071_a() { return net.minecraft.server.MinecraftServer.DEMO_SETTINGS; }
    }

    public static final class StatFileStatics {
        public static String func_150880_a(Map<?, ?> values) { return LegacyRecordMembers.OfServerStats.func_150880_a(null, values); }
    }
}
