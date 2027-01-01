package com.portofino.realtrainmodunofficial.script.legacy;

import com.portofino.realtrainmodunofficial.mixin.ChunkMapAccessor;
import com.portofino.realtrainmodunofficial.mixin.ServerEntityAccessor;
import jp.ngt.mccompat.LegacyBlockIds;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.mccompat.world.Village;
import jp.ngt.mccompat.world.WorldListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

/** 発射装置・文字・AI・村・チャンク管理・地形・宝箱の条件 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyPlaceMembers {
    private LegacyPlaceMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(BlockSource.class, OfSource.class, null);
        registry.add(DispenseItemBehavior.class, null, DispenseStatics.class);
        registry.add(MutableComponent.class, OfText.class, TextStatics.class);
        registry.add(ComponentUtils.class, null, TextUtilStatics.class);
        registry.add(Packet.class, OfPacket.class, PacketStatics.class);
        registry.add(PacketUtils.class, null, PacketThread.class);
        registry.add(ServerStatus.class, OfStatus.class, null);
        registry.add(ServerStatus.Players.class, OfStatusPlayers.class, null);
        registry.add(ServerStatus.Version.class, OfStatusVersion.class, null);
        registry.add(ServerFunctionManager.class, OfFunctions.class, null);
        registry.add(BlockableEventLoop.class, OfThread.class, null);
        registry.add(ProfilerFiller.class, OfProfiler.class, null);
        registry.add(Level.class, OfLevel.class, null);
        registry.add(net.minecraft.world.level.storage.loot.LootParams.Builder.class, OfLootBuilder.class, null);
        registry.add(net.minecraft.world.level.block.RailState.class, OfRail.class, null);
        registry.add(ChunkMap.class, OfChunkMap.class, ChunkMapStatics.class);
        registry.add(ChunkHolder.class, OfHolder.class, null);
        registry.add(ServerEntity.class, OfTracked.class, null);
        registry.add(EntityDimensions.class, OfDimensions.class, null);
        registry.add(BodyRotationControl.class, OfBody.class, null);
        registry.add(EatBlockGoal.class, OfEat.class, null);
        registry.add(WrappedGoal.class, OfGoalEntry.class, null);
        registry.add(net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal.class, OfSit.class, null);
        registry.add(TemptGoal.class, OfTempt.class, null);
        registry.add(Sensing.class, OfSenses.class, null);
        registry.add(RangedBowAttackGoal.class, OfBowGoal.class, null);
        registry.add(net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal.class, OfCaravan.class, null);
        registry.add(TargetGoal.class, OfTargetGoal.class, TargetGoalStatics.class);
        registry.add(FlyingPathNavigation.class, OfFlying.class, null);
        registry.add(PoiManager.class, OfVillages.class, VillagesStatics.class);
        registry.add(net.minecraft.world.entity.vehicle.MinecartSpawner.class, OfSpawnerCart.class, null);
        registry.add(Spider.SpiderEffectsGroupData.class, OfSpiderGroup.class, null);
        registry.add(Zombie.ZombieGroupData.class, OfZombieGroup.class, null);
        registry.add(ChatVisiblity.class, OfChatVisibility.class, ChatVisibilityStatics.class);
        registry.add(Slot.class, null, BrewingStatics.class);
        registry.add(SpawnPlacements.class, null, SpawnStatics.class);
        registry.add(Boat.Type.class, OfBoatType.class, null);
        registry.add(AbstractMinecart.Type.class, OfCartType.class, CartTypeStatics.class);
        registry.add(Enchantment.class, OfEnchantment.class, EnchantmentStatics.class);
        registry.add(ColorResolver.class, OfColor.class, null);
        registry.add(RailShape.class, OfRailShape.class, RailShapeStatics.class);
        registry.add(ChorusPlantBlock.class, OfChorus.class, ChorusStatics.class);
        registry.add(PortalShape.class, OfPortal.class, null);
        registry.add(StructureMode.class, OfMode.class, ModeStatics.class);
        registry.add(BlockState.class, OfState.class, null);
        registry.add(SoundType.class, OfSound.class, null);
        registry.add(JukeboxBlockEntity.class, OfJukebox.class, null);
        registry.add(DataLayer.class, OfNibble.class, null);
        registry.add(RegionFile.class, OfRegion.class, null);
        registry.add(DebugLevelSource.class, null, DebugStatics.class);
        registry.add(ChunkGenerator.class, OfGenerator.class, null);
        registry.add(ProtoChunk.class, OfPrimer.class, null);
        registry.add(BiomeGenerationSettings.class, OfDecorator.class, null);
        registry.add(FlatLevelGeneratorSettings.class, OfFlat.class, FlatStatics.class);
        registry.add(FlatLayerInfo.class, OfLayer.class, null);
        registry.add(PathFinder.class, OfFinder.class, null);
        registry.add(NodeEvaluator.class, OfNodes.class, null);
        registry.add(MapItemSavedData.HoldingPlayer.class, OfMapHolder.class, null);
        registry.add(MapDecoration.class, OfMapMark.class, null);
        registry.add(MapDecorationType.class, OfMapMarkType.class, MapMarkTypeStatics.class);
        registry.add(LootTable.class, null, LootTableStatics.class);
        registry.add(LootPool.class, OfPool.class, null);
        registry.add(LootContext.class, OfLootContext.class, null);
        registry.add(LootContext.EntityTarget.class, null, LootTargetStatics.class);
        registry.add(UniformGenerator.class, OfRange.class, null);
        registry.add(LootItemFunction.class, OfLootFunction.class, null);
        registry.add(LootItemCondition.class, OfLootCondition.class, null);
        registry.add(Team.CollisionRule.class, null, CollisionStatics.class);
        registry.add(Team.Visibility.class, null, VisibilityStatics.class);
        registry.add(ObjectiveCriteria.RenderType.class, OfRenderType.class, RenderTypeStatics.class);
    }

    private static MinecraftServer server() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    private static RandomSource random(Object random) {
        return random instanceof Random old ? RandomSource.create(old.nextLong()) : random instanceof RandomSource now ? now : RandomSource.create();
    }

    private static Level level(Object world) { return (Level) LegacyValues.unwrap(world); }

    // ---- 発射装置と文字

    public static final class OfSource {
        public static Object func_82618_k(BlockSource s) { return WorldCompat.of(s.level()); }
        public static double func_82615_a(BlockSource s) { return s.pos().getX() + 0.5D; }
        public static double func_82617_b(BlockSource s) { return s.pos().getY() + 0.5D; }
        public static double func_82616_c(BlockSource s) { return s.pos().getZ() + 0.5D; }
        public static int func_82623_d(BlockSource s) { return s.pos().getX(); }
        public static int func_82622_e(BlockSource s) { return s.pos().getY(); }
        public static int func_82621_f(BlockSource s) { return s.pos().getZ(); }
        public static int func_82620_h(BlockSource s) { return LegacyBlockIds.meta(s.state()); }
        public static Object func_150835_j(BlockSource s) { return s.blockEntity(); }
        public static BlockPos func_180699_d(BlockSource s) { return s.pos(); }
        public static BlockState func_189992_e(BlockSource s) { return s.state(); }
    }

    public static final class DispenseStatics {
        public static Object field_82483_a() { return DispenseItemBehavior.NOOP; }
    }

    public static final class OfText {
        public static Object func_150257_a(MutableComponent t, Object text) { return t.append((Component) LegacyValues.unwrap(text)); }
        public static Object func_150258_a(MutableComponent t, String text) { return t.append(text); }
        public static Object func_150255_a(MutableComponent t, Style style) { return t.setStyle(style); }
        public static Object func_150259_f(MutableComponent t) { return t.copy(); }
        public static String func_193633_h(MutableComponent t) { return t.getContents() instanceof KeybindContents key ? key.getName() : ""; }
        public static String func_179995_g(MutableComponent t) { return t.getContents() instanceof ScoreContents score ? score.getName() : ""; }
        public static String func_179994_h(MutableComponent t) { return t.getContents() instanceof ScoreContents score ? score.getObjective() : ""; }
        public static String func_179992_g(MutableComponent t) { return t.getContents() instanceof SelectorContents selector ? selector.getPattern() : ""; }
        /** setValue, resolve: 値は表示するときに今の点数から決まる */
        public static void func_179997_b(MutableComponent t, String value) { t.withStyle(style -> style.withInsertion(value)); }
        public static void func_186876_a(MutableComponent t, Object sender) { }
    }

    public static final class TextStatics {
        public static Iterator<?> func_150262_a(Iterable<?> texts) { List<Object> result = new ArrayList<>(); texts.forEach(each -> result.add(((Component) LegacyValues.unwrap(each)).copy())); return result.iterator(); }
        public static Object field_193637_b() { return (java.util.function.Function<String, java.util.function.Supplier<String>>) key -> () -> Component.keybind(key).getString(); }
    }

    public static final class TextUtilStatics {
        /** 点数や相手の指定を文字へ */
        public static Object func_179985_a(Object sender, Component text, Entity entity) {
            Entity source = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(sender);
            try {
                return ComponentUtils.updateForEntity(source == null ? server().createCommandSourceStack() : source.createCommandSourceStack().withPermission(2), text, entity, 0);
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                return text;
            }
        }
    }

    // ---- 通信とサーバー

    public static final class OfPacket {
        public static boolean func_148836_a(Packet<?> p) { return p.isTerminal(); }
        public static String func_148835_b(Packet<?> p) { return p.toString(); }
    }

    public static final class PacketStatics {
        public static void func_148838_a(io.netty.buffer.ByteBuf buffer, byte[] data) { buffer.writeShort(data.length).writeBytes(data); }
        public static byte[] func_148834_a(io.netty.buffer.ByteBuf buffer) { byte[] data = new byte[buffer.readShort()]; buffer.readBytes(data); return data; }
    }

    public static final class PacketThread {
        /** もう主の流れの上で動くので、そのまま続ける */
        public static void func_180031_a(Object packet, Object handler, Object thread) { }
    }

    public static final class OfStatus {
        public static Component func_151317_a(ServerStatus s) { return s.description(); }
        public static Object func_151318_b(ServerStatus s) { return s.players().orElse(null); }
        public static Object func_151322_c(ServerStatus s) { return s.version().orElse(null); }
        public static String func_151316_d(ServerStatus s) { return s.favicon().map(each -> "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(each.iconBytes())).orElse(null); }
        public static void func_151315_a(ServerStatus s, Component text) { server().setMotd(text.getString()); server().invalidateStatus(); }
        public static void func_151319_a(ServerStatus s, Object players) { server().invalidateStatus(); }
        public static void func_151321_a(ServerStatus s, Object version) { server().invalidateStatus(); }
        public static void func_151320_a(ServerStatus s, String icon) { server().invalidateStatus(); }
    }

    public static final class OfStatusPlayers {
        public static int func_151332_a(ServerStatus.Players p) { return p.max(); }
        public static int func_151333_b(ServerStatus.Players p) { return p.online(); }
        public static Object[] func_151331_c(ServerStatus.Players p) { return p.sample().toArray(new com.mojang.authlib.GameProfile[0]); }
        public static void func_151330_a(ServerStatus.Players p, Object profiles) { server().invalidateStatus(); }
    }

    public static final class OfStatusVersion {
        public static String func_151303_a(ServerStatus.Version v) { return v.name(); }
        public static int func_151304_b(ServerStatus.Version v) { return v.protocol(); }
    }

    public static final class OfFunctions {
        public static Object func_193058_a(ServerFunctionManager m, ResourceLocation id) { return m.get(id).orElse(null); }
        public static Object func_193062_a(ServerFunctionManager m) { return new LegacyWorldMembers.Commands(server()); }
        public static int func_193065_c(ServerFunctionManager m) { return server().getGameRules().getInt(net.minecraft.world.level.GameRules.RULE_MAX_COMMAND_CHAIN_LENGTH); }
        public static Map<Object, Object> func_193066_d(ServerFunctionManager m) { Map<Object, Object> result = new java.util.HashMap<>(); m.getFunctionNames().forEach(id -> result.put(id, m.get(id).orElse(null))); return result; }
        @SuppressWarnings("unchecked")
        public static int func_194019_a(ServerFunctionManager m, Object function, Object sender) {
            Entity source = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(sender);
            m.execute((net.minecraft.commands.functions.CommandFunction<net.minecraft.commands.CommandSourceStack>) function, (source == null ? m.getGameLoopSender() : source.createCommandSourceStack()).withPermission(2).withSuppressedOutput());
            return 1;
        }
        public static void func_193059_f(ServerFunctionManager m) { server().reloadResources(server().getPackRepository().getSelectedIds()); }
    }

    public static final class OfThread {
        public static Object func_152344_a(BlockableEventLoop<?> t, Runnable task) { return t.submit(task); }
        public static boolean func_152345_ab(BlockableEventLoop<?> t) { return t.isSameThread(); }
    }

    public static final class OfProfiler {
        public static boolean field_76327_a(ProfilerFiller p) { return p != net.minecraft.util.profiling.InactiveProfiler.INSTANCE; }
        public static void func_76317_a(ProfilerFiller p) { }
        public static List<?> func_76321_b(ProfilerFiller p, String path) { return p instanceof net.minecraft.util.profiling.ProfileCollector collector ? collector.getResults().getTimes(path) : List.of(); }
        public static void func_76318_c(ProfilerFiller p, String name) { p.popPush(name); }
        public static String func_76322_c(ProfilerFiller p) { return p instanceof net.minecraft.util.profiling.ActiveProfiler ? "root" : "[UNKNOWN]"; }
    }

    // ---- チャンクと相手の管理

    private static ServerLevel level(ChunkMap map) {
        for (ServerLevel each : server().getAllLevels()) if (each.getChunkSource().chunkMap == map) return each;
        return server().overworld();
    }

    private static ServerLevel level(ChunkHolder holder) {
        for (ServerLevel each : server().getAllLevels()) if (((ChunkMapAccessor) each.getChunkSource().chunkMap).rtmu$chunks().get(holder.getPos().toLong()) == holder) return each;
        return server().overworld();
    }

    private static List<ServerPlayer> watching(ChunkHolder holder) { return level(holder).getChunkSource().chunkMap.getPlayers(holder.getPos(), false); }

    public static final class OfChunkMap {
        public static Object func_72688_a(ChunkMap m) { return WorldCompat.of(level(m)); }
        public static Iterator<?> func_187300_b(ChunkMap m) { return ((ChunkMapAccessor) m).rtmu$chunks().values().stream().map(ChunkHolder::getTickingChunk).filter(java.util.Objects::nonNull).iterator(); }
        /** 毎 tick の仕事はサーバーがする */
        public static void func_72693_b(ChunkMap m) { }
        public static boolean func_152621_a(ChunkMap m, int x, int z) { return ((ChunkMapAccessor) m).rtmu$chunks().containsKey(ChunkPos.asLong(x, z)); }
        public static Object func_187301_b(ChunkMap m, int x, int z) { return ((ChunkMapAccessor) m).rtmu$chunks().get(ChunkPos.asLong(x, z)); }
        public static void func_151250_a(ChunkMap m, int x, int y, int z) { func_180244_a(m, new BlockPos(x, y, z)); }
        public static void func_180244_a(ChunkMap m, BlockPos p) { level(m).getChunkSource().blockChanged(p); }
        public static void func_72683_a(ChunkMap m, ServerPlayer player) { m.move(player); }
        public static void func_72691_b(ChunkMap m, ServerPlayer player) { m.move(player); }
        public static void func_72695_c(ChunkMap m, ServerPlayer player) { }
        public static void func_72685_d(ChunkMap m, ServerPlayer player) { m.move(player); }
        public static boolean func_72694_a(ChunkMap m, ServerPlayer player, int x, int z) { return m.getPlayers(new ChunkPos(x, z), false).contains(player); }
        public static void func_152622_a(ChunkMap m, int radius) { level(m).getChunkSource().setViewDistance(radius); }
        public static void func_187304_a(ChunkMap m, Object holder) { }
        public static void func_187305_b(ChunkMap m, Object holder) { }
    }

    public static final class ChunkMapStatics {
        public static int func_72686_a(int chunks) { return chunks * 16 - 16; }
    }

    public static final class OfHolder {
        public static ChunkPos func_187264_a(ChunkHolder h) { return h.getPos(); }
        private static void show(ChunkHolder h, ServerPlayer player) { LevelChunk chunk = h.getTickingChunk(); if (chunk != null) player.connection.send(new ClientboundLevelChunkWithLightPacket(chunk, level(h).getLightEngine(), null, null)); }
        public static void func_187276_a(ChunkHolder h, ServerPlayer player) { show(h, player); }
        public static void func_73255_a(ChunkHolder h, ServerPlayer player) { show(h, player); }
        public static void func_187277_b(ChunkHolder h, ServerPlayer player) { player.connection.send(new net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket(h.getPos())); }
        public static void func_73252_b(ChunkHolder h, ServerPlayer player) { func_187277_b(h, player); }
        public static boolean func_187268_a(ChunkHolder h, boolean create) { return h.getTickingChunk() != null; }
        public static boolean func_187272_b(ChunkHolder h) { watching(h).forEach(player -> show(h, player)); return true; }
        public static void func_187278_c(ChunkHolder h, ServerPlayer player) { show(h, player); }
        public static void func_187279_c(ChunkHolder h) { LevelChunk chunk = h.getTickingChunk(); if (chunk != null) chunk.incrementInhabitedTime(1); }
        public static void func_111194_a(ChunkHolder h) { func_187279_c(h); }
        /** blockChanged: チャンク内の座標 */
        public static void func_187265_a(ChunkHolder h, int x, int y, int z) { h.blockChanged(h.getPos().getBlockAt(x, y, z)); }
        public static void func_151253_a(ChunkHolder h, int x, int y, int z) { func_187265_a(h, x, y, z); }
        public static void func_187267_a(ChunkHolder h, Packet<?> packet) { watching(h).forEach(player -> player.connection.send(packet)); }
        public static void func_151251_a(ChunkHolder h, Packet<?> packet) { func_187267_a(h, packet); }
        public static void func_187280_d(ChunkHolder h) { LevelChunk chunk = h.getTickingChunk(); if (chunk != null) h.broadcastChanges(chunk); }
        public static void func_73254_a(ChunkHolder h) { func_187280_d(h); }
        public static boolean func_187275_d(ChunkHolder h, ServerPlayer player) { return watching(h).contains(player); }
        public static boolean func_187269_a(ChunkHolder h, java.util.function.Predicate<ServerPlayer> test) { return watching(h).stream().anyMatch(test); }
        public static boolean func_187271_a(ChunkHolder h, double range, java.util.function.Predicate<ServerPlayer> test) { return watching(h).stream().anyMatch(player -> test.test(player) && distance(h, player) < range * range); }
        public static boolean func_187274_e(ChunkHolder h) { return h.getTickingChunk() != null; }
        public static LevelChunk func_187266_f(ChunkHolder h) { return h.getTickingChunk(); }
        public static double func_187270_g(ChunkHolder h) { return watching(h).stream().mapToDouble(player -> distance(h, player)).min().orElse(Double.MAX_VALUE); }
        private static double distance(ChunkHolder h, ServerPlayer player) { double x = h.getPos().getMiddleBlockX() - player.getX(), z = h.getPos().getMiddleBlockZ() - player.getZ(); return x * x + z * z; }
    }

    public static final class OfTracked {
        private static Entity entity(ServerEntity t) { return ((ServerEntityAccessor) t).rtmu$entity(); }
        private static List<ServerPlayer> players(ServerEntity t) { return entity(t).level() instanceof ServerLevel level ? level.getChunkSource().chunkMap.getPlayers(entity(t).chunkPosition(), false) : List.of(); }
        public static Entity field_73132_a(ServerEntity t) { return entity(t); }
        public static Entity func_187260_b(ServerEntity t) { return entity(t); }
        public static int field_73130_b(ServerEntity t) { return entity(t).getType().clientTrackingRange() * 16; }
        public static int field_73131_c(ServerEntity t) { return ((ServerEntityAccessor) t).rtmu$interval(); }
        public static int field_73128_d(ServerEntity t) { return (int) Math.floor(t.getPositionBase().x * 32.0D); }
        public static int field_73129_e(ServerEntity t) { return (int) Math.floor(t.getPositionBase().y * 32.0D); }
        public static int field_73126_f(ServerEntity t) { return (int) Math.floor(t.getPositionBase().z * 32.0D); }
        public static int field_73127_g(ServerEntity t) { return (int) (t.getLastSentYRot() * 256.0F / 360.0F); }
        public static int field_73139_h(ServerEntity t) { return (int) (t.getLastSentXRot() * 256.0F / 360.0F); }
        public static int field_73140_i(ServerEntity t) { return (int) (t.getLastSentYHeadRot() * 256.0F / 360.0F); }
        public static double field_73137_j(ServerEntity t) { return t.getLastSentMovement().x; }
        public static double field_73138_k(ServerEntity t) { return t.getLastSentMovement().y; }
        public static double field_73135_l(ServerEntity t) { return t.getLastSentMovement().z; }
        public static int field_73136_m(ServerEntity t) { return ((ServerEntityAccessor) t).rtmu$ticks(); }
        public static boolean field_73133_n(ServerEntity t) { return true; }
        public static Set<ServerPlayer> field_73134_o(ServerEntity t) { return new java.util.HashSet<>(players(t)); }
        public static void func_73122_a(ServerEntity t, List<?> players) { t.sendChanges(); }
        public static void func_151259_a(ServerEntity t, Packet<?> packet) { players(t).stream().filter(player -> player != entity(t)).forEach(player -> player.connection.send(packet)); }
        public static void func_151261_b(ServerEntity t, Packet<?> packet) { func_151259_a(t, packet); if (entity(t) instanceof ServerPlayer player) player.connection.send(packet); }
        public static void func_73119_a(ServerEntity t) { func_151259_a(t, new ClientboundRemoveEntitiesPacket(entity(t).getId())); }
        public static void func_73118_a(ServerEntity t, ServerPlayer player) { t.removePairing(player); }
        public static void func_73117_b(ServerEntity t, ServerPlayer player) { if (func_180233_c(t, player)) t.addPairing(player); }
        public static void func_73125_b(ServerEntity t, List<?> players) { players.forEach(each -> { if (LegacyValues.unwrap(each) instanceof ServerPlayer player) func_73117_b(t, player); }); }
        public static void func_73123_c(ServerEntity t, ServerPlayer player) { t.removePairing(player); }
        public static boolean func_180233_c(ServerEntity t, ServerPlayer player) { return entity(t).broadcastToPlayer(player) && player.distanceToSqr(entity(t)) < (double) field_73130_b(t) * field_73130_b(t); }
        public static void func_187259_a(ServerEntity t, int range) { }
        public static void func_187261_c(ServerEntity t) { }
    }

    public static final class OfLevel {
        /** addWorldAccess, removeWorldAccess (addEventListener) */
        public static void func_72954_a(Level w, WorldListener listener) { WorldListener.add(w, listener); }
        public static void func_72848_b(Level w, WorldListener listener) { WorldListener.remove(w, listener); }
    }

    public static final class OfRail {
        public static List<BlockPos> func_185763_a(net.minecraft.world.level.block.RailState r) { return r.getConnections(); }
        public static Object func_180364_a(net.minecraft.world.level.block.RailState r, boolean powered, boolean first) { return r.place(powered, first, RailShape.NORTH_SOUTH); }
        public static void func_150655_a(net.minecraft.world.level.block.RailState r, boolean powered, boolean first) { func_180364_a(r, powered, first); }
        public static BlockState func_180362_b(net.minecraft.world.level.block.RailState r) { return r.getState(); }
    }

    // ---- AI と村

    public static final class OfDimensions {
        /** multiplyBy32AndRound */
        public static int func_75630_a(EntityDimensions d, double value) { return net.minecraft.util.Mth.floor(value * 32.0D); }
    }

    public static final class OfBody {
        public static void func_75664_a(BodyRotationControl b) { b.clientTick(); }
    }

    public static final class OfEat {
        public static int func_151499_f(EatBlockGoal g) { return g.getEatAnimationTick(); }
    }

    public static final class OfGoalEntry {
        public static Object field_75733_a(WrappedGoal g) { return g.getGoal(); }
        public static int field_75731_b(WrappedGoal g) { return g.getPriority(); }
        public static boolean field_188524_c(WrappedGoal g) { return g.isRunning(); }
    }

    public static final class OfSit {
        /** setSitting: 持ち主の Entity へ */
        public static void func_75270_a(net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal g, boolean sit) {
            for (ServerLevel level : server().getAllLevels()) for (Entity each : level.getAllEntities()) {
                if (each instanceof TamableAnimal animal && animal.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() == g)) { animal.setOrderedToSit(sit); return; }
            }
        }
    }

    public static final class OfTempt {
        public static boolean func_75277_f(TemptGoal g) { return g.isRunning(); }
    }

    public static final class OfSenses {
        public static void func_75523_a(Sensing s) { s.tick(); }
        public static boolean func_75522_a(Sensing s, Entity entity) { return s.hasLineOfSight(entity); }
    }

    public static final class OfBowGoal {
        public static void func_189428_b(RangedBowAttackGoal<?> g, int ticks) { g.setMinAttackInterval(ticks); }
    }

    public static final class OfCaravan {
        public static Object field_190859_a(net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal g) { return g.llama; }
    }

    public static final class OfTargetGoal {
        public static Object func_190882_b(TargetGoal g, int ticks) { return g.setUnseenMemoryTicks(ticks); }
    }

    public static final class TargetGoalStatics {
        public static boolean func_179445_a(Mob mob, LivingEntity target, boolean invulnerable, boolean sight) {
            if (target == null || target == mob || !target.isAlive() || !mob.canAttackType(target.getType()) || mob.isAlliedTo(target)) return false;
            if (!invulnerable && target instanceof Player player && player.getAbilities().invulnerable) return false;
            return !sight || mob.getSensing().hasLineOfSight(target);
        }
    }

    public static final class OfFlying {
        public static void func_192879_a(FlyingPathNavigation n, boolean on) { n.setCanOpenDoors(on); }
        public static void func_192878_b(FlyingPathNavigation n, boolean on) { n.setCanPassDoors(on); }
        public static void func_192877_c(FlyingPathNavigation n, boolean on) { n.setCanFloat(on); }
        public static boolean func_192880_g(FlyingPathNavigation n) { return n.canFloat(); }
    }

    public static final class OfVillages {
        private static ServerLevel level(PoiManager m) { for (ServerLevel each : server().getAllLevels()) if (each.getPoiManager() == m) return each; return server().overworld(); }
        public static Object func_75550_a(PoiManager m, int x, int y, int z, int range) { return func_176056_a(m, new BlockPos(x, y, z), range); }
        public static Object func_176056_a(PoiManager m, BlockPos p, int range) { return Village.nearest(level(m), p, range); }
        public static List<?> func_75540_b(PoiManager m) { return Village.all(level(m)); }
        /** 村の印は今は自分で登録される */
        public static void func_82566_a(PoiManager m, Object world) { }
        public static void func_75551_a(PoiManager m, int x, int y, int z) { }
        public static void func_176060_a(PoiManager m, BlockPos p) { }
        public static void func_75544_a(PoiManager m) { }
    }

    public static final class VillagesStatics {
        public static String func_176062_a(Object provider) { return "villages"; }
    }

    public static final class OfSpawnerCart {
        public static Object func_98039_d(net.minecraft.world.entity.vehicle.MinecartSpawner c) { return c.getSpawner(); }
    }

    public static final class OfSpiderGroup {
        public static int field_111105_a(Spider.SpiderEffectsGroupData g) { return g.effect == null ? 0 : net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getId(g.effect.value()) + 1; }
        public static void func_111104_a(Spider.SpiderEffectsGroupData g, Object random) { g.setRandomEffect(random(random)); }
    }

    public static final class OfZombieGroup {
        public static boolean field_142046_b(Zombie.ZombieGroupData g) { return false; }
    }

    public static final class OfChatVisibility {
        public static int func_151428_a(ChatVisiblity v) { return v.getId(); }
        public static String func_151429_b(ChatVisiblity v) { return v.getKey(); }
    }

    public static final class ChatVisibilityStatics {
        public static Object func_151426_a(int id) { return ChatVisiblity.byId(id); }
    }

    public static final class BrewingStatics {
        public static boolean func_75243_a_(ItemStack stack) { return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE); }
        public static boolean func_185004_b_(ItemStack stack) { return stack.is(Items.BLAZE_POWDER); }
    }

    public static final class SpawnStatics {
        public static Object func_180109_a(Object type) { return type instanceof net.minecraft.world.entity.EntityType<?> found ? SpawnPlacements.getPlacementType(found) : null; }
    }

    public static final class OfBoatType {
        public static int func_184982_b(Boat.Type t) { return t.ordinal(); }
    }

    public static final class OfCartType {
        public static int func_184956_a(AbstractMinecart.Type t) { return t.ordinal(); }
        public static String func_184954_b(AbstractMinecart.Type t) {
            return switch (t) {
                case RIDEABLE -> "MinecartRideable";
                case CHEST -> "MinecartChest";
                case FURNACE -> "MinecartFurnace";
                case TNT -> "MinecartTNT";
                case SPAWNER -> "MinecartSpawner";
                case HOPPER -> "MinecartHopper";
                case COMMAND_BLOCK -> "MinecartCommandBlock";
            };
        }
    }

    public static final class CartTypeStatics {
        public static Object func_184955_a(int id) { AbstractMinecart.Type[] all = AbstractMinecart.Type.values(); return all[id >= 0 && id < all.length ? id : 0]; }
    }

    // ---- エンチャント

    public static final class OfEnchantment {
        private static boolean is(Enchantment e, ResourceKey<Enchantment> key) { return LegacyMobMembers.registries().registryOrThrow(Registries.ENCHANTMENT).get(key) == e; }
        /** damageType: 0 鋭さ 1 聖なる力 2 虫 */
        public static int field_77361_a(Enchantment e) { return is(e, Enchantments.SMITE) ? 1 : is(e, Enchantments.BANE_OF_ARTHROPODS) ? 2 : 0; }
        /** protectionType: 0 全部 1 火 2 落下 3 爆発 4 飛び道具 */
        public static int field_77356_a(Enchantment e) { return is(e, Enchantments.FIRE_PROTECTION) ? 1 : is(e, Enchantments.FEATHER_FALLING) ? 2 : is(e, Enchantments.BLAST_PROTECTION) ? 3 : is(e, Enchantments.PROJECTILE_PROTECTION) ? 4 : 0; }
    }

    public static final class EnchantmentStatics {
        private static int level(ResourceKey<Enchantment> key, Entity entity) { return entity instanceof LivingEntity living ? EnchantmentHelper.getEnchantmentLevel(LegacyMobMembers.registries().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), living) : 0; }
        public static boolean func_92097_a(ItemStack stack, int level, Object random) { return !(stack.getItem() instanceof net.minecraft.world.item.ArmorItem && random(random).nextFloat() < 0.6F) && random(random).nextInt(level + 1) > 0; }
        public static int func_92093_a(Entity entity, int ticks) { int level = level(Enchantments.FIRE_PROTECTION, entity); return level > 0 ? ticks - net.minecraft.util.Mth.floor(ticks * level * 0.15F) : ticks; }
        public static double func_92092_a(Entity entity, double value) { int level = level(Enchantments.BLAST_PROTECTION, entity); return level > 0 ? value - net.minecraft.util.Mth.floor(value * level * 0.15F) : value; }
        public static boolean func_92094_a(int level, Object random) { return level > 0 && random(random).nextFloat() < 0.15F * level; }
        public static int func_92095_b(int level, Object random) { return level > 10 ? level - 10 : 1 + random(random).nextInt(4); }
        /** 足元の水を凍らせる */
        public static void func_185266_a(LivingEntity entity, Level world, BlockPos p, int level) {
            if (!entity.onGround()) return;
            int range = Math.min(16, 2 + level);
            BlockState ice = net.minecraft.world.level.block.Blocks.FROSTED_ICE.defaultBlockState();
            for (BlockPos each : BlockPos.betweenClosed(p.offset(-range, -1, -range), p.offset(range, -1, range))) {
                if (each.closerToCenterThan(entity.position(), range) && world.getBlockState(each.above()).isAir() && world.getBlockState(each).is(net.minecraft.world.level.block.Blocks.WATER) && world.getFluidState(each).isSource() && world.isUnobstructed(ice, each, net.minecraft.world.phys.shapes.CollisionContext.empty())) {
                    world.setBlockAndUpdate(each, ice);
                    world.scheduleTick(each.immutable(), net.minecraft.world.level.block.Blocks.FROSTED_ICE, net.minecraft.util.Mth.nextInt(entity.getRandom(), 60, 120));
                }
            }
        }
        public static float func_191526_e(int level) { return 1.0F - 1.0F / (level + 1); }
    }

    // ---- ブロック

    public static final class OfColor {
        public static int func_180283_a(ColorResolver r, Biome biome, BlockPos p) { return r.getColor(biome, p.getX(), p.getZ()); }
    }

    public static final class OfRailShape {
        public static int func_177015_a(RailShape s) { return s.ordinal(); }
        public static boolean func_177018_c(RailShape s) { return s.isAscending(); }
    }

    public static final class RailShapeStatics {
        public static Object func_177016_a(int meta) { RailShape[] all = RailShape.values(); return all[meta >= 0 && meta < all.length ? meta : 0]; }
    }

    public static final class OfChorus {
        public static boolean func_185608_b(ChorusPlantBlock b, Level w, BlockPos p) { return b.defaultBlockState().canSurvive(w, p); }
    }

    public static final class ChorusStatics {
        public static Object field_185609_a() { return ChorusPlantBlock.NORTH; }
        public static Object field_185610_b() { return ChorusPlantBlock.EAST; }
        public static Object field_185611_c() { return ChorusPlantBlock.SOUTH; }
        public static Object field_185612_d() { return ChorusPlantBlock.WEST; }
        public static Object field_185613_e() { return ChorusPlantBlock.UP; }
        public static Object field_185614_f() { return ChorusPlantBlock.DOWN; }
    }

    public static final class OfPortal {
        /** 中の大きさ。見つからなければ 0 */
        public static int func_181100_a(PortalShape s) { return s.isValid() ? 3 : 0; }
        public static int func_181101_b(PortalShape s) { return s.isValid() ? 2 : 0; }
    }

    public static final class OfMode {
        public static int func_185110_a(StructureMode m) { return m.ordinal(); }
    }

    public static final class ModeStatics {
        public static Object func_185108_a(int id) { StructureMode[] all = StructureMode.values(); return all[id >= 0 && id < all.length ? id : 0]; }
    }

    public static final class OfState {
        public static boolean func_189547_a(BlockState s, Level w, BlockPos p, int id, int value) { return s.triggerEvent(w, p, id, value); }
        public static void func_189546_a(BlockState s, Level w, BlockPos p, Block block, BlockPos from) { s.handleNeighborChanged(w, p, block, from, false); }
        public static void func_177235_a(BlockState s, Map<?, ?> states) { }
    }

    /** 1.7.10 の音の名前 */
    public static final class OfSound {
        private static String name(SoundType s) {
            String path = s.getBreakSound().getLocation().getPath();
            String name = path.substring(path.indexOf('.') + 1, path.lastIndexOf('.'));
            return switch (name) {
                case "wool" -> "cloth";
                case "metal", "glass" -> "stone";
                default -> name;
            };
        }
        public static String field_150501_a(SoundType s) { return name(s); }
        public static float field_150499_b(SoundType s) { return s.getVolume(); }
        public static float field_150500_c(SoundType s) { return s.getPitch(); }
        public static float func_150497_c(SoundType s) { return (s.getVolume() + 1.0F) / 2.0F; }
        public static float func_150494_d(SoundType s) { return s.getPitch() * 0.8F; }
        public static String func_150495_a(SoundType s) { return s == SoundType.GLASS ? "dig.glass" : "dig." + name(s); }
        public static String func_150498_e(SoundType s) { return "step." + name(s); }
        public static String func_150496_b(SoundType s) { return s == SoundType.ANVIL ? "random.anvil_land" : func_150495_a(s); }
    }

    public static final class OfJukebox {
        public static ItemStack func_145856_a(JukeboxBlockEntity j) { return j.getTheItem(); }
        public static void func_145857_a(JukeboxBlockEntity j, ItemStack stack) { j.setSongItemWithoutPlaying(stack == null ? ItemStack.EMPTY : stack); }
    }

    public static final class OfNibble {
        public static byte[] field_76689_a(DataLayer d) { return d.getData(); }
        public static int func_76686_a(DataLayer d, int x, int y, int z) { return d.get(x, y, z); }
    }

    // ---- 地形

    public static final class OfRegion {
        public static Object func_76704_a(RegionFile r, int x, int z) throws java.io.IOException { return r.getChunkDataInputStream(new ChunkPos(x, z)); }
        public static Object func_76710_b(RegionFile r, int x, int z) throws java.io.IOException { return r.getChunkDataOutputStream(new ChunkPos(x, z)); }
        public static boolean func_76709_c(RegionFile r, int x, int z) { return r.hasChunk(new ChunkPos(x, z)); }
        public static void func_76708_c(RegionFile r) throws java.io.IOException { r.close(); }
    }

    public static final class DebugStatics {
        public static BlockState func_177461_b(int x, int z) { return DebugLevelSource.getBlockStateFor(x, z); }
    }

    private static ServerLevel level(ChunkGenerator generator) {
        for (ServerLevel each : server().getAllLevels()) if (each.getChunkSource().getGenerator() == generator) return each;
        return server().overworld();
    }

    /** チャンクは今のサーバーが作る。頼まれたらその世界の物を返す */
    public static final class OfGenerator {
        private static LevelChunk chunk(ChunkGenerator g, int x, int z) { return level(g).getChunk(x, z); }
        public static LevelChunk func_73158_c(ChunkGenerator g, int x, int z) { return chunk(g, x, z); }
        public static LevelChunk func_73154_d(ChunkGenerator g, int x, int z) { return chunk(g, x, z); }
        public static LevelChunk func_185932_a(ChunkGenerator g, int x, int z) { return chunk(g, x, z); }
        public static boolean func_73149_a(ChunkGenerator g, int x, int z) { return true; }
        public static boolean func_73151_a(ChunkGenerator g, boolean all, Object progress) { return true; }
        public static void func_104112_b(ChunkGenerator g) { }
        public static boolean func_73157_c(ChunkGenerator g) { return true; }
        public static String func_73148_d(ChunkGenerator g) { return g instanceof net.minecraft.world.level.levelgen.FlatLevelSource ? "FlatLevelSource" : "RandomLevelSource"; }
        public static int func_73152_e(ChunkGenerator g) { return 0; }
        public static void func_185931_b(ChunkGenerator g, int x, int z) { chunk(g, x, z); }
        public static boolean func_185933_a(ChunkGenerator g, Object chunk, int x, int z) { return false; }
        public static void func_180514_a(ChunkGenerator g, Object chunk, int x, int z) { }
        public static List<?> func_177458_a(ChunkGenerator g, MobCategory type, BlockPos p) { ServerLevel level = level(g); return g.getMobsAt(level.getBiome(p), level.structureManager(), type, p).unwrap(); }
        public static BlockPos func_180513_a(ChunkGenerator g, Object world, String name, BlockPos p, boolean unexplored) { return ((ServerLevel) level(world)).findNearestMapStructure(tag(name), p, 100, unexplored); }
        public static boolean func_193414_a(ChunkGenerator g, Object world, String name, BlockPos p) { return ((ServerLevel) level(world)).structureManager().getStructureWithPieceAt(p, tag(name)).isValid(); }
        /** 大きな島のほかか */
        public static boolean func_185961_c(ChunkGenerator g, int x, int z) { return (long) x * x + (long) z * z > 4096L; }
        private static net.minecraft.tags.TagKey<Structure> tag(String name) {
            return switch (name) {
                case "Stronghold" -> net.minecraft.tags.StructureTags.EYE_OF_ENDER_LOCATED;
                case "Mansion" -> net.minecraft.tags.StructureTags.ON_WOODLAND_EXPLORER_MAPS;
                case "Monument" -> net.minecraft.tags.StructureTags.ON_OCEAN_EXPLORER_MAPS;
                case "Mineshaft" -> net.minecraft.tags.StructureTags.MINESHAFT;
                default -> net.minecraft.tags.StructureTags.VILLAGE;
            };
        }
    }

    public static final class OfPrimer {
        public static BlockState func_177856_a(ProtoChunk c, int x, int y, int z) { return c.getBlockState(c.getPos().getBlockAt(x, y, z)); }
        public static void func_177855_a(ProtoChunk c, int x, int y, int z, BlockState state) { c.setBlockState(c.getPos().getBlockAt(x, y, z), state, false); }
        public static int func_186138_a(ProtoChunk c, int x, int z) { for (int y = c.getMaxBuildHeight() - 1; y >= c.getMinBuildHeight(); y--) if (!func_177856_a(c, x, y, z).isAir()) return y; return 0; }
    }

    public static final class OfDecorator {
        public static boolean field_76808_K(BiomeGenerationSettings s) { return true; }
        /** そのチャンクの飾り付けを今の決まりでする */
        public static void func_150512_a(BiomeGenerationSettings s, Object world, Object random, Object biome, int x, int z) { func_180292_a(s, world, random, biome, new BlockPos(x, 0, z)); }
        public static void func_180292_a(BiomeGenerationSettings s, Object world, Object random, Object biome, BlockPos p) {
            if (!(level(world) instanceof ServerLevel level)) return;
            RandomSource source = random(random);
            for (var step : s.features()) for (var feature : step) feature.value().placeWithBiomeCheck(level, level.getChunkSource().getGenerator(), source, p.atY(level.getMinBuildHeight()));
        }
    }

    public static final class OfFlat {
        public static int func_82648_a(FlatLevelGeneratorSettings f) { return jp.ngt.mccompat.BiomeGenBase.idOf(f.getBiome()); }
        public static void func_82647_a(FlatLevelGeneratorSettings f, int biome) { }
        public static Map<?, ?> func_82644_b(FlatLevelGeneratorSettings f) { return new java.util.HashMap<>(Map.of("village", Map.of())); }
        public static List<?> func_82650_c(FlatLevelGeneratorSettings f) { return f.getLayersInfo(); }
        public static void func_82645_d(FlatLevelGeneratorSettings f) { f.updateLayers(); }
    }

    public static final class FlatStatics {
        public static Object func_82649_e() { var all = LegacyMobMembers.registries(); return FlatLevelGeneratorSettings.getDefault(all.lookupOrThrow(Registries.BIOME), all.lookupOrThrow(Registries.STRUCTURE_SET), all.lookupOrThrow(Registries.PLACED_FEATURE)); }
        /** 3;7,2x3,2;1;village か minecraft:bedrock,3*minecraft:dirt */
        public static Object func_82651_a(String text) {
            FlatLevelGeneratorSettings base = (FlatLevelGeneratorSettings) func_82649_e();
            String[] part = text.split(";");
            String layers = part.length > 1 ? part[1] : part[0];
            List<FlatLayerInfo> made = new ArrayList<>();
            for (String each : layers.split(",")) {
                java.util.regex.Matcher match = java.util.regex.Pattern.compile("(?:(\\d+)[x*])?(.+?)(?::(\\d+))?").matcher(each.trim());
                if (!match.matches()) return base;
                String name = match.group(2);
                int meta = match.group(3) == null ? 0 : Integer.parseInt(match.group(3));
                BlockState state = name.matches("\\d+") ? LegacyBlockIds.state(Integer.parseInt(name), meta) : net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(ResourceLocation.parse(name)).defaultBlockState();
                made.add(new FlatLayerInfo(match.group(1) == null ? 1 : Integer.parseInt(match.group(1)), state == null ? net.minecraft.world.level.block.Blocks.AIR : state.getBlock()));
            }
            return base.withBiomeAndLayers(made, base.structureOverrides(), base.getBiome());
        }
    }

    public static final class OfLayer {
        private static final Map<FlatLayerInfo, Integer> BOTTOM = new WeakHashMap<>();
        public static int func_82657_a(FlatLayerInfo l) { return l.getHeight(); }
        public static Object func_151536_b(FlatLayerInfo l) { return l.getBlockState().getBlock(); }
        public static int func_82658_c(FlatLayerInfo l) { return LegacyBlockIds.meta(l.getBlockState()); }
        public static int func_82656_d(FlatLayerInfo l) { return BOTTOM.getOrDefault(l, 0); }
        public static void func_82660_d(FlatLayerInfo l, int y) { BOTTOM.put(l, y); }
        public static BlockState func_175900_c(FlatLayerInfo l) { return l.getBlockState(); }
    }

    public static final class OfFinder {
        private static Object path(Object entity, BlockPos p, float range) { return jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(entity) instanceof Mob mob ? mob.getNavigation().createPath(Set.of(p), 1) : null; }
        public static Object func_75856_a(PathFinder f, Object entity, Entity target, float range) { return path(entity, target.blockPosition(), range); }
        public static Object func_75859_a(PathFinder f, Object entity, int x, int y, int z, float range) { return path(entity, new BlockPos(x, y, z), range); }
        public static Object func_186333_a(PathFinder f, Object world, Object entity, Entity target, float range) { return path(entity, target.blockPosition(), range); }
        public static Object func_186336_a(PathFinder f, Object world, Object entity, BlockPos p, float range) { return path(entity, p, range); }
    }

    public static final class OfNodes {
        public static void func_186315_a(NodeEvaluator n, Object world, Mob mob) { n.prepare(new net.minecraft.world.level.PathNavigationRegion(mob.level(), mob.blockPosition().offset(-32, -16, -32), mob.blockPosition().offset(32, 16, 32)), mob); }
        public static Object func_186325_a(NodeEvaluator n, double x, double y, double z) { return n.getTarget(x, y, z); }
        public static int func_186320_a(NodeEvaluator n, net.minecraft.world.level.pathfinder.Node[] found, net.minecraft.world.level.pathfinder.Node from, net.minecraft.world.level.pathfinder.Node to, float range) { return n.getNeighbors(found, from); }
        public static Object func_186319_a(NodeEvaluator n, Object world, int x, int y, int z, Mob mob, int width, int height, int depth, boolean open, boolean enter) { return n.getPathType(mob, new BlockPos(x, y, z)); }
        public static Object func_186330_a(NodeEvaluator n, Object world, int x, int y, int z) { return n.getPathType(new net.minecraft.world.level.pathfinder.PathfindingContext(level(world), cow(level(world))), x, y, z); }
        public static Object func_193577_a(NodeEvaluator n, Object world, int x, int y, int z, int width, int height, int depth, boolean open, boolean enter, java.util.EnumSet<net.minecraft.world.level.pathfinder.PathType> types, net.minecraft.world.level.pathfinder.PathType now, BlockPos p) { Object type = func_186330_a(n, world, x, y, z); types.add((net.minecraft.world.level.pathfinder.PathType) type); return type; }
        public static Object func_193578_a(NodeEvaluator n, Object world, int x, int y, int z, net.minecraft.world.level.pathfinder.PathType now) { return now == net.minecraft.world.level.pathfinder.PathType.WALKABLE ? func_186330_a(n, world, x, y, z) : now; }
        private static Mob cow(Level level) { return net.minecraft.world.entity.EntityType.COW.create(level); }
    }

    // ---- 地図

    public static final class OfMapHolder {
        public static Object func_176101_a(MapItemSavedData.HoldingPlayer h, ItemStack stack) { var id = stack.get(net.minecraft.core.component.DataComponents.MAP_ID); MapItemSavedData data = id == null ? null : h.player.level().getMapData(id); return data == null ? null : data.getUpdatePacket(id, h.player); }
        public static byte[] func_76204_a(MapItemSavedData.HoldingPlayer h, ItemStack stack) { return null; }
        public static void func_176102_a(MapItemSavedData.HoldingPlayer h, int x, int y) { h.step = 0; }
        public static int[] field_76209_b(MapItemSavedData.HoldingPlayer h) { return new int[128]; }
        public static int[] field_76210_c(MapItemSavedData.HoldingPlayer h) { int[] rows = new int[128]; Arrays.fill(rows, 127); return rows; }
    }

    public static final class OfMapMark {
        public static byte field_76216_a(MapDecoration d) { return OfMapMarkType.func_191163_a(d.type().value()); }
        public static byte field_76214_b(MapDecoration d) { return d.x(); }
        public static byte field_76215_c(MapDecoration d) { return d.y(); }
        public static byte field_76212_d(MapDecoration d) { return d.rot(); }
    }

    private static final List<net.minecraft.core.Holder<MapDecorationType>> MARKS = List.of(MapDecorationTypes.PLAYER, MapDecorationTypes.FRAME, MapDecorationTypes.RED_MARKER, MapDecorationTypes.BLUE_MARKER, MapDecorationTypes.TARGET_X, MapDecorationTypes.TARGET_POINT, MapDecorationTypes.PLAYER_OFF_MAP, MapDecorationTypes.PLAYER_OFF_LIMITS, MapDecorationTypes.WOODLAND_MANSION, MapDecorationTypes.OCEAN_MONUMENT);

    public static final class OfMapMarkType {
        public static byte func_191163_a(MapDecorationType t) { for (int i = 0; i < MARKS.size(); i++) if (MARKS.get(i).value() == t) return (byte) i; return 0; }
        public static boolean func_191160_b(MapDecorationType t) { return t.showOnItemFrame(); }
        public static boolean func_191162_c(MapDecorationType t) { return t.hasMapColor(); }
        public static int func_191161_d(MapDecorationType t) { return t.mapColor(); }
    }

    public static final class MapMarkTypeStatics {
        public static Object func_191159_a(byte id) { return MARKS.get(Math.clamp(id, 0, MARKS.size() - 1)).value(); }
    }

    // ---- 宝箱の表

    public static final class LootTableStatics {
        public static Object field_186464_a() { return LootTable.EMPTY; }
    }

    public static final class OfPool {
        public static void func_186449_b(LootPool p, Collection<ItemStack> result, Object random, LootContext context) { p.addRandomItems(result::add, context); }
    }

    public static final class OfLootContext {
        private static Entity entity(LootContext c, LootContext.EntityTarget target) { return c.getParamOrNull(target.getParam()); }
        public static Entity func_186493_a(LootContext c) { return entity(c, LootContext.EntityTarget.THIS); }
        public static Entity func_186495_b(LootContext c) { return c.getParamOrNull(LootContextParams.LAST_DAMAGE_PLAYER); }
        public static Entity func_186492_c(LootContext c) { return entity(c, LootContext.EntityTarget.ATTACKER); }
        public static boolean func_186496_a(LootContext c, LootTable table) { return c.pushVisitedElement(LootContext.createVisitedEntry(table)); }
        public static void func_186490_b(LootContext c, LootTable table) { c.popVisitedElement(LootContext.createVisitedEntry(table)); }
        public static Object func_186497_e(LootContext c) { return c.getLevel().getServer().reloadableRegistries(); }
        public static float func_186491_f(LootContext c) { return c.getLuck(); }
        public static Entity func_186494_a(LootContext c, LootContext.EntityTarget target) { return entity(c, target); }
    }

    public static final class OfLootBuilder {
        private static final net.minecraft.world.level.storage.loot.parameters.LootContextParamSet ANY = new net.minecraft.world.level.storage.loot.parameters.LootContextParamSet.Builder().optional(LootContextParams.THIS_ENTITY)
            .optional(LootContextParams.LAST_DAMAGE_PLAYER).optional(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.ATTACKING_ENTITY).optional(LootContextParams.DIRECT_ATTACKING_ENTITY).optional(LootContextParams.ORIGIN).build();
        public static Object func_186469_a(net.minecraft.world.level.storage.loot.LootParams.Builder b, float luck) { return b.withLuck(luck); }
        public static Object func_186472_a(net.minecraft.world.level.storage.loot.LootParams.Builder b, Entity entity) { return b.withOptionalParameter(LootContextParams.THIS_ENTITY, entity).withOptionalParameter(LootContextParams.ORIGIN, entity.position()); }
        public static Object func_186470_a(net.minecraft.world.level.storage.loot.LootParams.Builder b, Player player) { return b.withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, player); }
        public static Object func_186473_a(net.minecraft.world.level.storage.loot.LootParams.Builder b, net.minecraft.world.damagesource.DamageSource source) {
            return b.withOptionalParameter(LootContextParams.DAMAGE_SOURCE, source).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
        }
        public static Object func_186471_a(net.minecraft.world.level.storage.loot.LootParams.Builder b) { return b.create(ANY); }
    }

    public static final class LootTargetStatics {
        public static Object func_186482_a(String name) { return LootContext.EntityTarget.getByName(name.equals("killer") ? "attacker" : name.equals("killer_player") ? "attacking_player" : name); }
    }

    public static final class OfRange {
        private static float value(NumberProvider n) { return n instanceof ConstantValue constant ? constant.value() : n instanceof UniformGenerator range ? value(range.min()) : 0.0F; }
        public static float func_186509_a(UniformGenerator r) { return value(r.min()); }
        public static float func_186512_b(UniformGenerator r) { return value(r.max()); }
        public static int func_186511_a(UniformGenerator r, Object random) { return net.minecraft.util.Mth.nextInt(random(random), net.minecraft.util.Mth.floor(value(r.min())), net.minecraft.util.Mth.floor(value(r.max()))); }
        public static float func_186507_b(UniformGenerator r, Object random) { return net.minecraft.util.Mth.nextFloat(random(random), value(r.min()), value(r.max())); }
        public static boolean func_186510_a(UniformGenerator r, int value) { return value >= value(r.min()) && value <= value(r.max()); }
    }

    public static final class OfLootFunction {
        public static ItemStack func_186553_a(LootItemFunction f, ItemStack stack, Object random, LootContext context) { return f.apply(stack, context); }
        public static Object[] func_186554_a(LootItemFunction f) { return new LootItemCondition[0]; }
    }

    public static final class OfLootCondition {
        public static boolean func_186618_a(LootItemCondition c, Object random, LootContext context) { return c.test(context); }
    }

    // ---- 点数板

    public static final class CollisionStatics {
        public static String[] func_186687_a() { return Arrays.stream(Team.CollisionRule.values()).map(each -> each.name).toArray(String[]::new); }
    }

    public static final class VisibilityStatics {
        public static String[] func_178825_a() { return Team.Visibility.getAllNames(); }
    }

    public static final class OfRenderType {
        public static String func_178796_a(ObjectiveCriteria.RenderType t) { return t.getId(); }
    }

    public static final class RenderTypeStatics {
        public static Object func_178795_a(String name) { return ObjectiveCriteria.RenderType.byId(name); }
    }
}
