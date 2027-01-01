package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.authlib.GameProfile;
import jp.ngt.mccompat.ChunkCoordinates;
import jp.ngt.mccompat.EnumSkyBlock;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.mccompat.WorldCompat.ChunkProviderCompat;
import jp.ngt.mccompat.WorldCompat.ProviderCompat;
import jp.ngt.mccompat.world.BiomeProvider;
import jp.ngt.mccompat.world.WorldSettings;
import jp.ngt.mccompat.world.WorldType;
import net.minecraft.CrashReport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.ServerOpList;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/** 世界・チャンク・サーバーの残り */
public final class LegacyLevelMembers {
    private LegacyLevelMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(MinecraftServer.class, OfServer.class, ServerStatics.class);
        registry.add(ChunkProviderCompat.class, OfChunkProvider.class, null);
        registry.add(ServerLevel.class, OfServerLevel.class, null);
        registry.add(ServerPlayerGameMode.class, OfInteraction.class, null);
        registry.add(GameProfileCache.class, OfProfiles.class, ProfileStatics.class);
        registry.add(PlayerList.class, OfPlayerList.class, null);
        registry.add(ServerOpList.class, OfOps.class, null);
        registry.add(UserBanList.class, OfBans.class, null);
        registry.add(UserWhiteList.class, OfWhiteList.class, null);
        registry.add(net.minecraft.server.players.StoredUserList.class, OfUserList.class, null);
        registry.add(Explosion.class, OfExplosion.class, null);
        registry.add(GameRules.class, OfRules.class, null);
        registry.add(Level.class, OfLevel.class, null);
        registry.add(net.minecraft.world.level.NaturalSpawner.class, null, SpawnerStatics.class);
        registry.add(net.minecraft.world.level.portal.PortalForcer.class, OfTeleporter.class, null);
        registry.add(LevelReader.class, OfReader.class, null);
        registry.add(Biome.class, OfBiome.class, BiomeStatics.class);
        registry.add(jp.ngt.mccompat.BiomeGenBase.class, null, LegacyMiscMembers.BiomeStatics.class);
        registry.add(jp.ngt.mccompat.BiomeGenBase.class, null, BiomeStatics.class);
        registry.add(WorldBorder.class, OfBorder.class, null);
        registry.add(DataLayer.class, OfNibbles.class, null);
        registry.add(LevelChunk.class, OfChunk.class, ChunkStatics.class);
        registry.add(LevelChunkSection.class, OfSection.class, null);
        registry.add(ProviderCompat.class, OfProvider.class, ProviderStatics.class);
        registry.add(net.minecraft.world.level.dimension.DimensionType.class, OfDimensionType.class, DimensionTypeStatics.class);
        registry.add(SavedData.class, OfSavedData.class, null);
        registry.add(MapDecoration.class, OfMapDecoration.class, null);
        registry.add(MapItemSavedData.class, OfMap.class, MapStatics.class);
        registry.add(LevelStorageSource.class, OfSaves.class, null);
        registry.add(LevelData.class, OfLevelData.class, LevelDataStatics.class);
        registry.add(LevelSummary.class, OfSummary.class, null);
        registry.add(net.minecraft.world.level.ChunkPos.class, OfChunkPos.class, null);
    }

    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    /** 名前に合う構造物の一番近い場所 */
    private static BlockPos structure(Level level, String name, BlockPos from) {
        if (!(level instanceof ServerLevel server)) {
            return null;
        }
        List<Holder<Structure>> found = new ArrayList<>();
        server.registryAccess().registryOrThrow(Registries.STRUCTURE).holders().filter(s -> named(s.key().location().getPath(), name)).forEach(found::add);
        var nearest = found.isEmpty() ? null : server.getChunkSource().getGenerator().findNearestMapStructure(server, HolderSet.direct(found), from, 100, false);
        return nearest == null ? null : nearest.getFirst();
    }

    private static boolean named(String path, String name) {
        return switch (name) {
            case "Temple" -> path.endsWith("pyramid") || path.equals("swamp_hut") || path.equals("igloo");
            case "EndCity" -> path.equals("end_city");
            default -> path.contains(name.toLowerCase(java.util.Locale.ROOT));
        };
    }

    public static final class OfServer {
        public static Object field_71321_q(MinecraftServer s) { return new LegacyWorldMembers.Commands(s); }
        public static long[][] field_71312_k(MinecraftServer s) { return new long[][]{s.getTickTimesNanos(), s.getTickTimesNanos(), s.getTickTimesNanos()}; }
        public static Collection<?> field_175589_i(MinecraftServer s) { return new java.util.ArrayDeque<>(); }
        public static Object func_175582_h(MinecraftServer s) { return new LegacyWorldMembers.Commands(s); }
        public static boolean func_184106_y(MinecraftServer s) { return func_184109_z(s).isFile(); }
        public static File func_184109_z(MinecraftServer s) { return s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ICON_FILE).toFile(); }
        public static void func_71240_o(MinecraftServer s) { s.halt(false); }
        public static CrashReport func_71230_b(MinecraftServer s, CrashReport report) { s.fillSystemReport(report.getSystemReport()); return report; }
        public static List<String> func_184104_a(MinecraftServer s, Object sender, String text, BlockPos pos, boolean command) { return func_71248_a(s, sender, text); }
        public static List<String> func_71248_a(MinecraftServer s, Object sender, String text) {
            if (!text.startsWith("/")) {
                String start = text.substring(text.lastIndexOf(' ') + 1).toLowerCase(java.util.Locale.ROOT);
                return java.util.Arrays.stream(s.getPlayerNames()).filter(name -> name.toLowerCase(java.util.Locale.ROOT).startsWith(start)).toList();
            }
            var dispatcher = s.getCommands().getDispatcher();
            return dispatcher.getCompletionSuggestions(dispatcher.parse(text.substring(1), s.createCommandSourceStack())).join()
                .getList().stream().map(com.mojang.brigadier.suggestion.Suggestion::getText).toList();
        }
        public static Object func_71250_E(MinecraftServer s) { return s.getKeyPair(); }
        public static void func_71204_b(MinecraftServer s, boolean demo) { s.setDemo(demo); }
        public static String func_147133_T(MinecraftServer s) { return s.getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::url).orElse(""); }
        public static String func_175581_ab(MinecraftServer s) { return s.getServerResourcePack().map(MinecraftServer.ServerResourcePackInfo::hash).orElse(""); }
        public static boolean func_190518_ac(MinecraftServer s) { return s.getPreventProxyConnections(); }
        public static void func_71251_e(MinecraftServer s, boolean allow) { s.getAllLevels().forEach(level -> level.setSpawnSettings(s.isSpawningMonsters(), allow)); }
        public static void func_184105_a(MinecraftServer s, PlayerList list) { s.setPlayerList(list); }
        public static void func_152361_a(MinecraftServer s, PlayerList list) { s.setPlayerList(list); }
        public static Object func_147137_ag(MinecraftServer s) { return s.getConnection(); }
        public static String func_71206_a(MinecraftServer s, GameType type, boolean cheats) {
            int port = net.minecraft.util.HttpUtil.getAvailablePort();
            return s.publishServer(type, cheats, port) ? String.valueOf(port) : null;
        }
        public static Object func_110454_ao(MinecraftServer s) { return java.net.Proxy.NO_PROXY; }
        public static void func_193031_aM(MinecraftServer s) { s.reloadResources(s.getPackRepository().getSelectedIds()); }
        public static void func_71272_O(MinecraftServer s) { s.halt(false); }
        public static boolean func_96290_a(MinecraftServer s, Level w, int x, int y, int z, Player p) { return w instanceof ServerLevel level && s.isUnderSpawnProtection(level, at(x, y, z), p); }
        public static boolean func_147136_ar(MinecraftServer s) { return s.getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS); }
    }

    public static final class ServerStatics {
        public static File field_152367_a() { return new File("usercache.json"); }
    }

    public static final class OfChunkProvider {
        public static Collection<Object> func_189548_a(ChunkProviderCompat p) { return func_152380_a(p); }
        public static List<Object> func_152380_a(ChunkProviderCompat p) {
            List<Object> result = new ArrayList<>();
            if (p.level() instanceof ServerLevel level) {
                ((com.portofino.realtrainmodunofficial.mixin.ChunkMapAccessor) level.getChunkSource().chunkMap).rtmu$chunks().values().forEach(holder -> { if (holder.getTickingChunk() != null) result.add(holder.getTickingChunk()); });
            }
            return result;
        }
        public static boolean func_186027_a(ChunkProviderCompat p, boolean all) { if (p.level() instanceof ServerLevel level) level.getChunkSource().save(all); return true; }
        public static void func_104112_b(ChunkProviderCompat p) { func_186027_a(p, true); }
        public static List<?> func_177458_a(ChunkProviderCompat p, MobCategory type, BlockPos pos) { return p.level().getBiome(pos).value().getMobSettings().getMobs(type).unwrap(); }
        public static BlockPos func_180513_a(ChunkProviderCompat p, Level w, String name, BlockPos pos, boolean unexplored) { return structure(w, name, pos); }
        public static boolean func_193413_a(ChunkProviderCompat p, Level w, String name, BlockPos pos) {
            return w instanceof ServerLevel level && level.structureManager().getStructureWithPieceAt(pos,
                holder -> holder.unwrapKey().filter(key -> named(key.location().getPath(), name)).isPresent()).isValid();
        }
    }

    public static final class OfServerLevel {
        public static Object func_175734_a(ServerLevel w, MobCategory type, BlockPos pos) { return w.getBiome(pos).value().getMobSettings().getMobs(type).getRandom(w.random).orElse(null); }
        public static Object func_73057_a(ServerLevel w, MobCategory type, int x, int y, int z) { return func_175734_a(w, type, at(x, y, z)); }
        public static boolean func_175732_a(ServerLevel w, MobCategory type, MobSpawnSettings.SpawnerData entry, BlockPos pos) { return w.getBiome(pos).value().getMobSettings().getMobs(type).unwrap().contains(entry); }
        public static void func_104140_m(ServerLevel w) { w.save(null, true, false); }
        public static void func_73041_k(ServerLevel w) { w.save(null, true, false); }
        public static Object func_73039_n(ServerLevel w) { return new EntityTracker(w); }
        public static void func_184161_a(ServerLevel w, ServerPlayer player, jp.ngt.mccompat.EnumParticleTypes type, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int[] args) {
            w.sendParticles(player, type.with(0.0D, 0.0D, 0.0D, args), far, x, y, z, count, dx, dy, dz, speed);
        }
        public static Object field_73059_b(ServerLevel w) { return new ChunkProviderCompat(w); }
        public static List<BlockEntity> func_147486_a(ServerLevel w, int x1, int y1, int z1, int x2, int y2, int z2) {
            List<BlockEntity> result = new ArrayList<>();
            for (int cx = x1 >> 4; cx <= x2 - 1 >> 4; cx++) {
                for (int cz = z1 >> 4; cz <= z2 - 1 >> 4; cz++) {
                    if (w.getChunkSource().getChunkNow(cx, cz) instanceof LevelChunk chunk) {
                        for (BlockEntity tile : chunk.getBlockEntities().values()) {
                            BlockPos p = tile.getBlockPos();
                            if (p.getX() >= x1 && p.getY() >= y1 && p.getZ() >= z1 && p.getX() < x2 && p.getY() < y2 && p.getZ() < z2) result.add(tile);
                        }
                    }
                }
            }
            return result;
        }
        public static ChunkCoordinates func_73054_j(ServerLevel w) { return w.dimension() == Level.END ? new ChunkCoordinates(100, 50, 0) : null; }
    }

    /** エンティティの同期 */
    public record EntityTracker(ServerLevel level) {
        public void func_151247_a(Entity entity, net.minecraft.network.protocol.Packet<?> packet) { this.level.getChunkSource().broadcast(entity, packet); }
        public void func_151248_b(Entity entity, net.minecraft.network.protocol.Packet<?> packet) { this.level.getChunkSource().broadcastAndSend(entity, packet); }
        public java.util.Set<ServerPlayer> getTrackingPlayers(Entity entity) {
            return new java.util.HashSet<>(this.level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false));
        }
        public void func_72786_a(Entity entity) { }
        public void func_72790_b(Entity entity) { }
    }

    public static final class OfInteraction {
        private static ServerPlayer player(ServerPlayerGameMode m) {
            return ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers().stream().filter(p -> p.gameMode == m).findFirst().orElse(null);
        }
        public static Level field_73092_a(ServerPlayerGameMode m) { ServerPlayer p = player(m); return p == null ? null : p.level(); }
        public static Player field_73090_b(ServerPlayerGameMode m) { return player(m); }
        public static void func_73076_a(ServerPlayerGameMode m, GameType type) { ServerPlayer p = player(m); if (p != null) p.setGameMode(type); }
        public static void func_73077_b(ServerPlayerGameMode m, GameType type) { if (m.getGameModeForPlayer() == GameType.DEFAULT_MODE) func_73076_a(m, type); }
        private static void act(ServerPlayerGameMode m, BlockPos pos, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action action, Direction side) {
            ServerPlayer p = player(m);
            if (p != null) m.handleBlockBreakAction(pos, action, side, p.level().getMaxBuildHeight(), 0);
        }
        public static void func_180784_a(ServerPlayerGameMode m, BlockPos pos, Direction side) { act(m, pos, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, side); }
        public static void func_180785_a(ServerPlayerGameMode m, BlockPos pos) { act(m, pos, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, Direction.UP); }
        public static void func_180238_e(ServerPlayerGameMode m) { act(m, BlockPos.ZERO, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, Direction.UP); }
        public static void func_73074_a(ServerPlayerGameMode m, int x, int y, int z, int side) { func_180784_a(m, at(x, y, z), Direction.from3DDataValue(side)); }
        public static void func_73082_a(ServerPlayerGameMode m, int x, int y, int z) { func_180785_a(m, at(x, y, z)); }
        public static void func_73073_c(ServerPlayerGameMode m, int x, int y, int z) { func_180238_e(m); }
        public static boolean func_73084_b(ServerPlayerGameMode m, int x, int y, int z) { return m.destroyBlock(at(x, y, z)); }
        public static Object func_187251_a(ServerPlayerGameMode m, Player p, Level w, ItemStack stack, InteractionHand hand, BlockPos pos, Direction side, float x, float y, float z) {
            return m.useItemOn((ServerPlayer) p, w, stack, hand, new BlockHitResult(new Vec3(pos.getX() + x, pos.getY() + y, pos.getZ() + z), side, pos, false));
        }
        public static boolean func_73085_a(ServerPlayerGameMode m, Player p, Level w, ItemStack stack) { return m.useItem((ServerPlayer) p, w, stack, InteractionHand.MAIN_HAND).consumesAction(); }
        public static boolean func_73078_a(ServerPlayerGameMode m, Player p, Level w, ItemStack stack, int x, int y, int z, int side, float hx, float hy, float hz) {
            return m.useItemOn((ServerPlayer) p, w, stack, InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(x + hx, y + hy, z + hz), Direction.from3DDataValue(side), at(x, y, z), false)).consumesAction();
        }
    }

    public static final class OfProfiles {
        public static String[] func_152654_a(GameProfileCache c) { return ServerLifecycleHooks.getCurrentServer().getPlayerNames(); }
    }

    public static final class ProfileStatics {
        public static Object field_152659_a() { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z"); }
    }

    public static final class OfPlayerList {
        public static void func_72358_d(PlayerList l, ServerPlayer p) { p.serverLevel().getChunkSource().move(p); }
        public static String func_148542_a(PlayerList l, java.net.SocketAddress address, GameProfile profile) { Component reason = l.canPlayerLogin(address, profile); return reason == null ? null : reason.getString(); }
        public static ServerPlayer func_148545_a(PlayerList l, GameProfile profile) { return l.getPlayerForLogin(profile, net.minecraft.server.level.ClientInformation.createDefault()); }
        public static ServerPlayer func_72368_a(PlayerList l, ServerPlayer p, int dimension, boolean keep) { return l.respawn(p, keep, Entity.RemovalReason.KILLED); }
        public static void func_187242_a(PlayerList l, ServerPlayer p, int dimension) { func_72356_a(l, p, dimension); }
        public static void func_72356_a(PlayerList l, ServerPlayer p, int dimension) { p.teleportTo(LegacyWorldMembers.level(l.getServer(), dimension), p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot()); }
        public static void func_82448_a(PlayerList l, Entity e, Object from, ServerLevel to) { e.teleportTo(to, e.getX(), e.getY(), e.getZ(), java.util.Set.of(), e.getYRot(), e.getXRot()); }
        public static void func_177453_a(PlayerList l, Player p, Component text) { l.broadcastSystemToTeam(p, text); }
        public static void func_177452_b(PlayerList l, Player p, Component text) { l.broadcastSystemToAllExceptTeam(p, text); }
        public static void func_152601_d(PlayerList l, GameProfile profile) { l.getWhiteList().add(new UserWhiteListEntry(profile)); }
        public static void func_152597_c(PlayerList l, GameProfile profile) { l.getWhiteList().remove(profile); }
        public static String[] func_72373_m(PlayerList l) {
            String[] files = l.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).toFile().list((dir, name) -> name.endsWith(".dat"));
            return files == null ? new String[0] : java.util.Arrays.stream(files).map(name -> name.substring(0, name.length() - 4)).toArray(String[]::new);
        }
        public static void func_152604_a(PlayerList l, GameType type) { l.getServer().setDefaultGameType(type); }
        public static String func_152609_b(PlayerList l, boolean ids) { return LegacyServerMembers.OfPlayerList.func_181058_b(l, ids); }
        public static List<ServerPlayer> func_82449_a(PlayerList l, ChunkCoordinates center, int min, int max, int count, int gameType, int minLevel, int maxLevel, Map<?, ?> scores, String name, String team, Level w) {
            Vec3 from = new Vec3(center.posX + 0.5D, center.posY + 0.5D, center.posZ + 0.5D);
            List<ServerPlayer> found = new ArrayList<>(l.getPlayers().stream().filter(p -> (w == null || p.level() == w)
                && (min <= 0 || p.distanceToSqr(from) >= (double) min * min) && (max <= 0 || p.distanceToSqr(from) <= (double) max * max)
                && (gameType < 0 || p.gameMode.getGameModeForPlayer().getId() == gameType) && p.experienceLevel >= minLevel && p.experienceLevel <= maxLevel
                && (name == null || name.startsWith("!") != p.getGameProfile().getName().equalsIgnoreCase(name.replace("!", "")))
                && (team == null || team.startsWith("!") != team.replace("!", "").equals(p.getTeam() == null ? "" : p.getTeam().getName())))
                .sorted(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(from))).toList());
            if (count < 0) java.util.Collections.reverse(found);
            return count == 0 ? found : found.subList(0, Math.min(Math.abs(count), found.size()));
        }
        public static void func_72362_j(PlayerList l) { l.reloadWhiteList(); }
    }

    public static final class OfOps {
        public static int func_187452_a(ServerOpList l, GameProfile profile) { ServerOpListEntry entry = l.get(profile); return entry == null ? 0 : entry.getLevel(); }
        public static GameProfile func_152700_a(ServerOpList l, String name) { return OfUserList.named(l, name); }
    }

    public static final class OfBans {
        public static GameProfile func_152703_a(UserBanList l, String name) {
            return l.getEntries().stream().filter(entry -> entry.getDisplayName().getString().equalsIgnoreCase(name)).findFirst()
                .flatMap(entry -> ServerLifecycleHooks.getCurrentServer().getProfileCache().get(name)).orElse(null);
        }
    }

    public static final class OfWhiteList {
        public static GameProfile func_152706_a(UserWhiteList l, String name) { return OfUserList.named(l, name); }
    }

    public static final class OfUserList {
        private static GameProfile named(net.minecraft.server.players.StoredUserList<GameProfile, ?> l, String name) {
            return ServerLifecycleHooks.getCurrentServer().getProfileCache().get(name).filter(profile -> l.get(profile) != null).orElse(null);
        }
    }

    public static final class OfExplosion {
        public static LivingEntity func_94613_c(Explosion e) { return e.getIndirectSourceEntity(); }
        public static boolean field_82755_b(Explosion e) { return e.interactsWithBlocks(); }
        public static double field_77284_b(Explosion e) { return e.center().x; }
        public static double field_77285_c(Explosion e) { return e.center().y; }
        public static double field_77282_d(Explosion e) { return e.center().z; }
        public static Entity field_77283_e(Explosion e) { return e.getDirectSourceEntity(); }
        public static float field_77280_f(Explosion e) { return e.radius(); }
        public static List<BlockPos> field_77281_g(Explosion e) { return e.getToBlow(); }
    }

    public static final class OfRules {
        /** 新しい規則は本家の起動時にしか足せない */
        public static void func_180262_a(GameRules r, String name, String value, Object type) { LegacyServerMembers.OfGameRules.func_82764_b(r, name, value); }
        public static void func_82769_a(GameRules r, String name, String value) { LegacyServerMembers.OfGameRules.func_82764_b(r, name, value); }
        public static void func_82768_a(GameRules r, CompoundTag tag) { tag.getAllKeys().forEach(name -> LegacyServerMembers.OfGameRules.func_82764_b(r, name, tag.getString(name))); }
    }

    public static final class OfLevel {
        public static Object field_175730_i(Level w) { return LegacyMembers.find(Level.class, false, "field_147482_g", false).get(w); }
        public static Level func_175643_b(Level w) { return w; }
        public static BiomeProvider func_72959_q(Level w) { return new BiomeProvider(w); }
        public static boolean func_175711_a(Level w, BoundingBox box) { return w.hasChunksAt(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()); }
        public static boolean func_175639_b(Level w, BoundingBox box, boolean allowEmpty) { return func_175711_a(w, box); }
        public static void func_190522_c(Level w, BlockPos p, Block block) { w.getBlockState(p).updateNeighbourShapes(w, p, 2); }
        public static void func_190529_b(Level w, BlockPos p, Block block, BlockPos from) { w.neighborShapeChanged(Direction.getNearest(from.getX() - p.getX(), from.getY() - p.getY(), from.getZ() - p.getZ()), w.getBlockState(from), p, from, 3, 512); }
        public static boolean func_184145_b(Level w, BlockPos p, Block block) { return w.getBlockTicks().hasScheduledTick(p, block); }
        public static void func_175654_a(Level w, BlockPos p, Block block, int delay, int priority) { w.scheduleTick(p, block, delay, net.minecraft.world.ticks.TickPriority.byValue(priority)); }
        public static void func_147446_b(Level w, int x, int y, int z, Block block, int delay, int priority) { func_175654_a(w, at(x, y, z), block, delay, priority); }
        public static void func_147448_a(Level w, Collection<?> tiles) { tiles.forEach(tile -> w.setBlockEntity((BlockEntity) tile)); }
        public static boolean func_72918_a(Level w, AABB box, Object material, Entity e) { return e.updateFluidHeightAndDoFluidPushing(net.minecraft.tags.FluidTags.WATER, 0.014D); }
        public static void func_147457_a(Level w, BlockEntity tile) { tile.setRemoved(); }
        public static void func_189507_a(Level w, BlockPos p, BlockState state, Random random) { if (w instanceof ServerLevel level) state.tick(level, p, RandomSource.create(random.nextLong())); }
        public static Player func_184150_a(Level w, double x, double y, double z, double horizontal, double vertical, java.util.function.Function<Object, Object> visibility, Predicate<Object> filter) {
            return w.players().stream().filter(p -> !p.getAbilities().invulnerable && p.isAlive() && !p.isSpectator() && (filter == null || filter.test(p))
                && p.distanceToSqr(x, p.getY(), z) < horizontal * horizontal && Math.abs(p.getY() - y) < vertical)
                .min(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(x, y, z))).orElse(null);
        }
        public static void func_72897_h(Level w, Entity e) { w.getChunk(e.chunkPosition().x, e.chunkPosition().z); w.addFreshEntity(e); }
        public static Object func_72860_G(Level w) { return w.getServer() == null ? null : new SaveHandler(w.getServer()); }
        public static void func_72823_a(Level w, String name, SavedData data) { if (w instanceof ServerLevel level) level.getDataStorage().set(name, data); }
        public static int func_72841_b(Level w, String name) { return w.getFreeMapId().id(); }
        public static Random func_72843_D(Level w, int x, int z, int salt) { return new Random(x * 341873128712L + z * 132897987541L + LegacyServerMembers.OfLevelData.func_76063_b(w.getLevelData()) + salt); }
        public static void func_92088_a(Level w, double x, double y, double z, double mx, double my, double mz, CompoundTag tag) {
            List<net.minecraft.world.item.component.FireworkExplosion> bursts = new ArrayList<>();
            if (tag != null) {
                for (net.minecraft.nbt.Tag entry : tag.getList("Explosions", 10)) {
                    CompoundTag e = (CompoundTag) entry;
                    bursts.add(new net.minecraft.world.item.component.FireworkExplosion(net.minecraft.world.item.component.FireworkExplosion.Shape.byId(e.getByte("Type")),
                        new it.unimi.dsi.fastutil.ints.IntArrayList(e.getIntArray("Colors")), new it.unimi.dsi.fastutil.ints.IntArrayList(e.getIntArray("FadeColors")), e.getBoolean("Trail"), e.getBoolean("Flicker")));
                }
            }
            w.createFireworks(x, y, z, mx, my, mz, bursts);
        }
        public static void func_175702_c(Level w, int v) { w.setSkyFlashTime(v); }
        public static void field_73016_r(Level w, int v) { w.setSkyFlashTime(v); }
        public static Object func_175714_ae(Level w) { return w instanceof ServerLevel level ? level.getPoiManager() : null; }
        public static Object field_72982_D(Level w) { return func_175714_ae(w); }
        public static Object func_184146_ak(Level w) { return w.getServer() == null ? null : w.getServer().reloadableRegistries(); }
        public static BlockPos func_190528_a(Level w, String name, BlockPos from, boolean unexplored) { return structure(w, name, from); }
        public static Object func_147440_b(Level w, String name, int x, int y, int z) { return structure(w, name, at(x, y, z)); }
        public static void func_72934_a(Level w, String name, int x, int y, int z) {
            var disc = name == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("music_disc_" + name.replace("records.", "")));
            var song = disc == null ? null : net.minecraft.world.item.JukeboxSong.fromStack(w.registryAccess(), new ItemStack(disc)).orElse(null);
            if (song == null) w.levelEvent(1011, at(x, y, z), 0);
            else w.levelEvent(1010, at(x, y, z), w.registryAccess().registryOrThrow(Registries.JUKEBOX_SONG).getId(song.value()));
        }
        public static List<AABB> func_147461_a(Level w, AABB box) { List<AABB> result = new ArrayList<>(); w.getBlockCollisions(null, box).forEach(shape -> result.addAll(shape.toAabbs())); return result; }
        public static boolean func_72884_u(Level w, int x, int y, int z) { return func_72834_c(w, x, y, z, false); }
        public static boolean func_72850_v(Level w, int x, int y, int z) { return func_72834_c(w, x, y, z, true); }
        public static boolean func_72834_c(Level w, int x, int y, int z, boolean edge) { return w.getBiome(at(x, y, z)).value().shouldFreeze(w, at(x, y, z), edge); }
        public static boolean func_147478_e(Level w, int x, int y, int z, boolean light) { return w.getBiome(at(x, y, z)).value().shouldSnow(w, at(x, y, z)); }
        public static void func_72868_a(Level w, List<?> entities) { entities.forEach(e -> w.addFreshEntity((Entity) e)); }
        public static void func_72828_b(Level w, List<?> entities) { entities.forEach(e -> ((Entity) e).discard()); }
        public static Object func_72865_a(Level w, Entity from, Entity to, float range, boolean doors, boolean breaking, boolean water, boolean swim) { return from instanceof Mob mob ? mob.getNavigation().createPath(to, 0) : null; }
        public static Object func_72844_a(Level w, Entity from, int x, int y, int z, float range, boolean doors, boolean breaking, boolean water, boolean swim) { return from instanceof Mob mob ? mob.getNavigation().createPath(at(x, y, z), 0) : null; }
        public static boolean func_72958_C(Level w, int x, int y, int z) { return OfBiome.func_76736_e(w.getBiome(at(x, y, z)).value()); }
        public static void func_82739_e(Level w, int id, int x, int y, int z, int data) { LegacyEvents.old(id, data).playAll(w, at(x, y, z)); }
        public static float func_147462_b(Level w, double x, double y, double z) { return func_147473_B(w, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }
        public static float func_147473_B(Level w, int x, int y, int z) { return w.getCurrentDifficultyAt(at(x, y, z)).getSpecialMultiplier(); }
    }

    /** 保存先 */
    public record SaveHandler(MinecraftServer server) {
        private File file(net.minecraft.world.level.storage.LevelResource resource) { return this.server.getWorldPath(resource).toFile(); }
        public File func_75765_b() { return this.file(net.minecraft.world.level.storage.LevelResource.ROOT); }
        public File func_75758_b(String name) { return new File(this.func_75765_b(), "data/" + name + ".dat"); }
        public String func_75760_g() { return this.func_75765_b().toPath().normalize().getFileName().toString(); }
        public LevelData func_75757_d() { return this.server.overworld().getLevelData(); }
        public void func_75759_a() { this.server.saveEverything(true, true, true); }
        public String[] func_75754_f() { return OfPlayerList.func_72373_m(this.server.getPlayerList()); }
        public SaveHandler func_75756_e() { return this; }
        public void func_75762_c() { }
    }

    public static final class SpawnerStatics {
        public static boolean func_185331_a(BlockState s) { return !s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && !s.isSignalSource() && s.getFluidState().isEmpty(); }
        public static boolean func_180267_a(Object type, Level w, BlockPos p) { return w.getBlockState(p.below()).isFaceSturdy(w, p.below(), Direction.UP) && func_185331_a(w.getBlockState(p)) && func_185331_a(w.getBlockState(p.above())); }
        public static boolean func_77190_a(Object type, Level w, int x, int y, int z) { return func_180267_a(type, w, at(x, y, z)); }
        public static void func_77191_a(Level w, Object biome, int x, int z, int width, int length, Random random) {
            if (w instanceof ServerLevel level) net.minecraft.world.level.NaturalSpawner.spawnMobsForChunkGeneration(level, level.getBiome(at(x, 64, z)), new net.minecraft.world.level.ChunkPos(x >> 4, z >> 4), level.random);
        }
    }

    public static final class OfTeleporter {
        private static boolean existing(net.minecraft.world.level.portal.PortalForcer t, Entity e) {
            var found = t.findClosestPortalPosition(e.blockPosition(), e.level().dimension() == Level.NETHER, e.level().getWorldBorder());
            found.ifPresent(p -> e.teleportTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D));
            return found.isPresent();
        }
        public static void func_180266_a(net.minecraft.world.level.portal.PortalForcer t, Entity e, float yaw) { if (!existing(t, e)) { func_85188_a(t, e); existing(t, e); } }
        public static boolean func_180620_b(net.minecraft.world.level.portal.PortalForcer t, Entity e, float yaw) { return existing(t, e); }
        public static boolean func_85188_a(net.minecraft.world.level.portal.PortalForcer t, Entity e) { return t.createPortal(e.blockPosition(), e.getDirection().getAxis()).isPresent(); }
        public static void func_77185_a(net.minecraft.world.level.portal.PortalForcer t, Entity e, double x, double y, double z, float yaw) { func_180266_a(t, e, yaw); }
        public static boolean func_77184_b(net.minecraft.world.level.portal.PortalForcer t, Entity e, double x, double y, double z, float yaw) { return existing(t, e); }
    }

    /** ChunkCache */
    public static final class OfReader {
        public static BlockEntity func_190300_a(LevelReader w, BlockPos p, Object type) { return w.getBlockEntity(p); }
        public static int func_175628_b(LevelReader w, EnumSkyBlock type, BlockPos p) { return w.getBrightness(LegacyWorldMembers.layer(type), p); }
        public static int func_72810_a(LevelReader w, EnumSkyBlock type, int x, int y, int z) { return func_175628_b(w, type, at(x, y, z)); }
        public static int func_72812_b(LevelReader w, EnumSkyBlock type, int x, int y, int z) { return func_175628_b(w, type, at(x, y, z)); }
    }

    public static final class OfBiome {
        private static final java.util.Map<Biome, Float> DOWNFALL = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
        /** 湿り気。外からは読めないので通信用の形から取る */
        public static float downfall(Biome b) {
            return DOWNFALL.computeIfAbsent(b, key -> Biome.NETWORK_CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, key).result().map(tag -> ((CompoundTag) tag).getFloat("downfall")).orElse(0.5F));
        }
        /** 地表と、そのすぐ下 */
        private static BlockState surface(Biome b, boolean top) {
            var key = LegacyWorldMembers.OfBiome.key(b);
            String name = key == null ? "" : key.location().getPath();
            return (name.contains("desert") || name.contains("beach") ? net.minecraft.world.level.block.Blocks.SAND
                : name.contains("badlands") ? net.minecraft.world.level.block.Blocks.RED_SAND
                : name.contains("nether") || name.contains("crimson") || name.contains("warped") ? net.minecraft.world.level.block.Blocks.NETHERRACK
                : name.contains("end") ? net.minecraft.world.level.block.Blocks.END_STONE
                : !top ? net.minecraft.world.level.block.Blocks.DIRT
                : name.contains("mushroom") ? net.minecraft.world.level.block.Blocks.MYCELIUM : net.minecraft.world.level.block.Blocks.GRASS_BLOCK).defaultBlockState();
        }
        public static BlockState field_76752_A(Biome b) { return surface(b, true); }
        public static BlockState field_76753_B(Biome b) { return surface(b, false); }
        public static Object field_76760_I(Biome b) { return b.getGenerationSettings(); }
        public static Object func_180623_a(Biome b, Random random, BlockPos p) { return random.nextInt(3) > 0 ? net.minecraft.world.level.block.Blocks.DANDELION : net.minecraft.world.level.block.Blocks.POPPY; }
        public static String func_150572_a(Biome b, Random random, int x, int y, int z) { return random.nextInt(3) > 0 ? "dandelion" : "poppy"; }
        public static List<?> func_76747_a(Biome b, MobCategory type) { return b.getMobSettings().getMobs(type).unwrap(); }
        public static boolean func_76736_e(Biome b) { return downfall(b) > 0.85F; }
        public static float func_76741_f(Biome b) { return b.getMobSettings().getCreatureProbability(); }
        public static Object func_150562_l(Biome b) { return Biome.class; }
        public static String func_150561_m(Biome b) { return b.getBaseTemperature() < 0.2F ? "COLD" : b.getBaseTemperature() < 1.0F ? "MEDIUM" : "WARM"; }
        public static float func_185355_j(Biome b) { return 0.1F; }
        public static float field_76748_D(Biome b) { return 0.1F; }
        public static float func_185360_m(Biome b) { return 0.2F; }
        public static float field_76749_E(Biome b) { return 0.2F; }
        public static float func_76727_i(Biome b) { return downfall(b); }
        public static int func_76744_g(Biome b) { return (int) (func_76727_i(b) * 65536.0F); }
        public static float func_150564_a(Biome b, int x, int y, int z) { return b.getBaseTemperature(); }
        public static int field_76790_z(Biome b) { return b.getFoliageColor(); }
        public static int field_150609_ah(Biome b) { return b.getFoliageColor(); }
        public static boolean func_150569_a(Biome b, Object other) { return b == LegacyValues.unwrap(other); }
    }

    public static final class BiomeStatics {
        public static Object field_185377_q() { return LegacyWorldMembers.OfBiome.registry(); }
        public static Object field_185373_j() { return Map.of(); }
        public static Object field_150597_n() { return LegacyWorldMembers.OfBiome.registry().stream().collect(java.util.stream.Collectors.toSet()); }
        public static Object func_150565_n() {
            Biome[] result = new Biome[256];
            for (int i = 0; i < result.length; i++) result[i] = jp.ngt.mccompat.BiomeGenBase.keyOf(i) == null ? null : LegacyWorldMembers.OfBiome.registry().get(jp.ngt.mccompat.BiomeGenBase.keyOf(i));
            return result;
        }
    }

    public static final class OfBorder {
        public static double func_177731_f(WorldBorder b) { return b.getCenterX(); }
        public static double func_177721_g(WorldBorder b) { return b.getCenterZ(); }
    }

    public static final class OfNibbles {
        public static int func_177480_a(DataLayer d, int i) { return d.get(i & 15, i >> 8 & 15, i >> 4 & 15); }
        public static void func_177482_a(DataLayer d, int i, int v) { d.set(i & 15, i >> 8 & 15, i >> 4 & 15, v); }
        public static byte[] field_76585_a(DataLayer d) { return d.getData(); }
    }

    public static final class OfChunk {
        private static BlockPos pos(LevelChunk c, int x, int y, int z) { return new BlockPos(c.getPos().getBlockX(x & 15), y, c.getPos().getBlockZ(z & 15)); }
        private static Level level(LevelChunk c) { return c.getLevel(); }
        public static void func_177431_a(LevelChunk c, EnumSkyBlock type, BlockPos p, int v) { level(c).getLightEngine().checkBlock(p); }
        public static void func_76633_a(LevelChunk c, EnumSkyBlock type, int x, int y, int z, int v) { level(c).getLightEngine().checkBlock(pos(c, x, y, z)); }
        public static int func_76629_c(LevelChunk c, int x, int y, int z, int amount) { return level(c).getRawBrightness(pos(c, x, y, z), amount); }
        public static boolean func_76619_d(LevelChunk c, int x, int y, int z) { return level(c).canSeeSky(pos(c, x, y, z)); }
        public static void func_76622_b(LevelChunk c, Entity e) { e.discard(); }
        public static void func_76608_a(LevelChunk c, Entity e, int index) { e.discard(); }
        private static AABB box(LevelChunk c) { return new AABB(c.getPos().getMinBlockX(), c.getMinBuildHeight(), c.getPos().getMinBlockZ(), c.getPos().getMaxBlockX() + 1, c.getMaxBuildHeight(), c.getPos().getMaxBlockZ() + 1); }
        private static void collect(LevelChunk c, Class<?> type, Entity except, AABB box, List<Object> out, Predicate<Object> filter) {
            for (Entity e : level(c).getEntities(except, box, e -> e.chunkPosition().equals(c.getPos()))) {
                if (type.isInstance(e) && (filter == null || filter.test(e))) out.add(e);
            }
        }
        public static void func_177414_a(LevelChunk c, Entity except, AABB box, List<Object> out, Predicate<Object> filter) { collect(c, Entity.class, except, box, out, filter); }
        public static void func_76588_a(LevelChunk c, Entity except, AABB box, List<Object> out, Predicate<Object> filter) { collect(c, Entity.class, except, box, out, filter); }
        public static void func_177430_a(LevelChunk c, Class<?> type, AABB box, List<Object> out, Predicate<Object> filter) { collect(c, type, null, box, out, filter); }
        public static void func_76618_a(LevelChunk c, Class<?> type, AABB box, List<Object> out, Predicate<Object> filter) { collect(c, type, null, box, out, filter); }
        public static List<Entity>[] field_76645_j(LevelChunk c) { return func_177429_s(c); }
        @SuppressWarnings("unchecked")
        public static List<Entity>[] func_177429_s(LevelChunk c) {
            List<Entity>[] result = new List[c.getSectionsCount()];
            java.util.Arrays.setAll(result, i -> new ArrayList<>());
            for (Entity e : level(c).getEntities(null, box(c))) result[Math.clamp(c.getSectionIndex(e.getBlockY()), 0, result.length - 1)].add(e);
            return result;
        }
        public static boolean field_76644_m(LevelChunk c) { return !level(c).getEntities((Entity) null, box(c), e -> true).isEmpty(); }
        public static Random func_76617_a(LevelChunk c, long salt) {
            int x = c.getPos().x, z = c.getPos().z;
            return new Random(LegacyServerMembers.OfLevelData.func_76063_b(level(c).getLevelData()) + x * x * 4987142 + x * 5947611 + z * z * 4392871L + z * 389711 ^ salt);
        }
        public static void func_76602_a(LevelChunk c, Object sections) { System.arraycopy(sections, 0, c.getSections(), 0, Math.min(java.lang.reflect.Array.getLength(sections), c.getSections().length)); c.setUnsaved(true); }
        public static void func_177421_e(LevelChunk c, boolean v) { c.setLightCorrect(v); }
        public static int[] field_76638_b(LevelChunk c) { int[] r = new int[256]; for (int i = 0; i < 256; i++) r[i] = func_76626_d(c, i & 15, i >> 4); return r; }
        public static int func_76626_d(LevelChunk c, int x, int z) { return c.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15) + 1; }
        public static boolean[] field_76639_c(LevelChunk c) { return new boolean[256]; }
        public static boolean field_150814_l(LevelChunk c) { return c.isLightCorrect(); }
        public static long field_76641_n(LevelChunk c) { return level(c).getGameTime(); }
        public static boolean field_76642_o(LevelChunk c) { return c.isUnsaved(); }
        public static int field_82912_p(LevelChunk c) { return LegacyMiscMembers.OfChunk.func_177442_v(c); }
        public static boolean func_150807_a(LevelChunk c, int x, int y, int z, Block block, int meta) { return LegacyWorldMembers.set(level(c), pos(c, x, y, z), LegacyWorldMembers.state(block, meta), 3); }
        public static boolean func_76589_b(LevelChunk c, int x, int y, int z, int meta) { return LegacyWorldMembers.set(level(c), pos(c, x, y, z), LegacyWorldMembers.state(c.getBlockState(pos(c, x, y, z)).getBlock(), meta), 3); }
        public static BlockEntity func_150806_e(LevelChunk c, int x, int y, int z) { return c.getBlockEntity(pos(c, x, y, z)); }
        public static void func_150812_a(LevelChunk c, int x, int y, int z, BlockEntity tile) { level(c).setBlockEntity(tile); }
        public static void func_150805_f(LevelChunk c, int x, int y, int z) { c.removeBlockEntity(pos(c, x, y, z)); }
        public static Biome func_76591_a(LevelChunk c, int x, int z, Object provider) { return level(c).getBiome(pos(c, x, 64, z)).value(); }
    }

    public static final class ChunkStatics {
    }

    public static final class OfSection {
        /** 区画の位置はチャンクから逆に引く */
        private static int[] find(LevelChunkSection s) {
            for (ServerLevel w : ServerLifecycleHooks.getCurrentServer().getAllLevels()) {
                for (Object chunk : OfChunkProvider.func_152380_a(new ChunkProviderCompat(w))) {
                    LevelChunk c = (LevelChunk) chunk;
                    int index = java.util.Arrays.asList(c.getSections()).indexOf(s);
                    if (index >= 0) return new int[]{c.getPos().getMinBlockX(), c.getSectionYFromSectionIndex(index) << 4, c.getPos().getMinBlockZ(), LegacyWorldMembers.dimension(w)};
                }
            }
            return null;
        }
        private static DataLayer light(LevelChunkSection s, LightLayer layer) {
            int[] at = find(s);
            DataLayer data = at == null ? null : LegacyWorldMembers.level(ServerLifecycleHooks.getCurrentServer(), at[3]).getLightEngine().getLayerListener(layer)
                .getDataLayerData(net.minecraft.core.SectionPos.of(at(at[0], at[1], at[2])));
            return data == null ? new DataLayer() : data;
        }
        public static int func_76662_d(LevelChunkSection s) { int[] at = find(s); return at == null ? 0 : at[1]; }
        public static int func_76670_c(LevelChunkSection s, int x, int y, int z) { return light(s, LightLayer.SKY).get(x, y, z); }
        public static int func_76674_d(LevelChunkSection s, int x, int y, int z) { return light(s, LightLayer.BLOCK).get(x, y, z); }
        public static DataLayer func_76671_l(LevelChunkSection s) { return light(s, LightLayer.SKY); }
        public static DataLayer func_76661_k(LevelChunkSection s) { return light(s, LightLayer.BLOCK); }
        public static Block func_150819_a(LevelChunkSection s, int x, int y, int z) { return s.getBlockState(x, y, z).getBlock(); }
        public static void func_150818_a(LevelChunkSection s, int x, int y, int z, Block block) { s.setBlockState(x, y, z, block.defaultBlockState(), false); }
        public static int func_76665_b(LevelChunkSection s, int x, int y, int z) { return jp.ngt.mccompat.init.Blocks.metaOf(s.getBlockState(x, y, z)); }
        public static void func_76654_b(LevelChunkSection s, int x, int y, int z, int meta) { s.setBlockState(x, y, z, LegacyWorldMembers.state(s.getBlockState(x, y, z).getBlock(), meta), false); }
        private static int id(LevelChunkSection s, int i) { return LegacyBlockMembers.BlockStatics.func_149682_b(s.getBlockState(i & 15, i >> 8, i >> 4 & 15).getBlock()); }
        public static byte[] func_76658_g(LevelChunkSection s) { byte[] r = new byte[4096]; for (int i = 0; i < 4096; i++) r[i] = (byte) id(s, i); return r; }
        private static DataLayer nibbles(java.util.function.IntUnaryOperator value) { DataLayer r = new DataLayer(); for (int i = 0; i < 4096; i++) r.set(i & 15, i >> 8, i >> 4 & 15, value.applyAsInt(i) & 15); return r; }
        public static DataLayer func_76660_i(LevelChunkSection s) { return nibbles(i -> id(s, i) >> 8); }
        public static DataLayer func_76667_m(LevelChunkSection s) { return func_76660_i(s); }
        public static DataLayer func_76669_j(LevelChunkSection s) { return nibbles(i -> func_76665_b(s, i & 15, i >> 8, i >> 4 & 15)); }
        public static void func_76664_a(LevelChunkSection s, byte[] ids) { for (int i = 0; i < 4096; i++) func_150818_a(s, i & 15, i >> 8, i >> 4 & 15, LegacyBlockMembers.BlockStatics.func_149729_e(ids[i] & 255)); }
        public static void func_76668_b(LevelChunkSection s, DataLayer v) { for (int i = 0; i < 4096; i++) func_76654_b(s, i & 15, i >> 8, i >> 4 & 15, v.get(i & 15, i >> 8, i >> 4 & 15)); }
    }

    public static final class OfProvider {
        public static Object func_186060_c(ProviderCompat p) { return new ChunkProviderCompat(p.level()); }
        public static Object func_76555_c(ProviderCompat p) { return new ChunkProviderCompat(p.level()); }
        public static boolean func_76566_a(ProviderCompat p, int x, int z) { return !p.level().getBlockState(p.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at(x, 0, z)).below()).getFluidState().is(net.minecraft.tags.FluidTags.WATER); }
        public static float[] func_76560_a(ProviderCompat p, float celestial, float partial) {
            float height = net.minecraft.util.Mth.cos(celestial * ((float) Math.PI * 2.0F));
            if (height < -0.4F || height > 0.4F) return null;
            float rate = height / 0.4F * 0.5F + 0.5F;
            float alpha = 1.0F - (1.0F - net.minecraft.util.Mth.sin(rate * (float) Math.PI)) * 0.99F;
            return new float[]{rate * 0.3F + 0.7F, rate * rate * 0.7F + 0.2F, 0.2F, alpha * alpha};
        }
        public static Vec3 func_76562_b(ProviderCompat p, float celestial, float partial) {
            if (p.field_76574_g == -1) return new Vec3(0.2D, 0.03D, 0.03D);
            float light = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.cos(celestial * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
            return new Vec3(0.7529412F * (light * 0.94F + 0.06F), 0.84705883F * (light * 0.94F + 0.06F), 1.0F * (light * 0.91F + 0.09F));
        }
        public static boolean func_76561_g(ProviderCompat p) { return p.field_76574_g != 1; }
        public static BlockPos func_177496_h(ProviderCompat p) { return p.field_76574_g == 1 ? at(100, 50, 0) : null; }
        public static ChunkCoordinates func_76554_h(ProviderCompat p) { return p.field_76574_g == 1 ? new ChunkCoordinates(100, 50, 0) : null; }
        public static double func_76565_k(ProviderCompat p) { return p.level().getLevelData() instanceof ServerLevelData ? 0.03125D : 1.0D; }
        public static boolean func_76568_b(ProviderCompat p, int x, int z) { return p.field_76574_g == -1; }
        public static boolean func_76564_j(ProviderCompat p) { return p.field_76574_g == 0; }
        public static BiomeProvider func_177499_m(ProviderCompat p) { return new BiomeProvider(p.level()); }
        public static BiomeProvider field_76578_c(ProviderCompat p) { return new BiomeProvider(p.level()); }
        public static boolean func_177500_n(ProviderCompat p) { return p.level().dimensionType().ultraWarm(); }
        public static WorldBorder func_177501_r(ProviderCompat p) { return p.level().getWorldBorder(); }
        public static boolean func_186056_c(ProviderCompat p, int x, int z) { return !p.level().hasChunk(x, z); }
        public static WorldType field_76577_b(ProviderCompat p) { return WorldType.current(); }
    }

    public static final class ProviderStatics {
        public static float[] field_111203_a() { return new float[]{1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F}; }
        public static Object func_76570_a(int dimension) { return WorldCompat.of(LegacyWorldMembers.level(ServerLifecycleHooks.getCurrentServer(), dimension)).field_73011_w; }
    }

    public static final class OfDimensionType {
        private static int id(net.minecraft.world.level.dimension.DimensionType t) { return t.ultraWarm() ? -1 : t.hasSkyLight() ? 0 : 1; }
        public static int func_186068_a(net.minecraft.world.level.dimension.DimensionType t) { return id(t); }
        public static String func_186065_b(net.minecraft.world.level.dimension.DimensionType t) { return id(t) == 0 ? "overworld" : id(t) < 0 ? "the_nether" : "the_end"; }
        public static String func_186067_c(net.minecraft.world.level.dimension.DimensionType t) { return id(t) == 0 ? "" : id(t) < 0 ? "_nether" : "_end"; }
        public static Object func_186070_d(net.minecraft.world.level.dimension.DimensionType t) { return ProviderStatics.func_76570_a(id(t)); }
    }

    public static final class DimensionTypeStatics {
        public static Object func_186069_a(int id) { return LegacyWorldMembers.level(ServerLifecycleHooks.getCurrentServer(), id).dimensionType(); }
        public static Object func_193417_a(String name) { return func_186069_a(name.equals("the_nether") ? -1 : name.equals("the_end") ? 1 : 0); }
    }

    public static final class OfSavedData {
        public static String field_76190_i(SavedData d) { return d instanceof MapItemSavedData ? "map" : d.getClass().getSimpleName(); }
        public static CompoundTag func_189551_b(SavedData d, CompoundTag tag) { return d.save(tag, ServerLifecycleHooks.getCurrentServer().registryAccess()); }
    }

    public static final class OfMapDecoration {
        public static byte func_176110_a(MapDecoration d) { return (byte) net.minecraft.core.registries.BuiltInRegistries.MAP_DECORATION_TYPE.getId(d.type().value()); }
        public static byte func_176111_d(MapDecoration d) { return d.rot(); }
    }

    public static final class OfMap {
        public static int field_76201_a(MapItemSavedData m) { return m.centerX; }
        public static int field_76199_b(MapItemSavedData m) { return m.centerZ; }
        public static List<?> field_76196_g(MapItemSavedData m) { return new ArrayList<>(); }
        public static Map<?, ?> field_76203_h(MapItemSavedData m) { Map<Object, Object> result = new java.util.LinkedHashMap<>(); int i = 0; for (MapDecoration d : m.getDecorations()) result.put("icon-" + i++, d); return result; }
        public static Object func_176052_a(MapItemSavedData m, ItemStack stack, Level w, Player p) { var id = stack.get(net.minecraft.core.component.DataComponents.MAP_ID); return id == null ? null : m.getUpdatePacket(id, p); }
        public static void func_176053_a(MapItemSavedData m, int x, int y) { m.setColor(x, y, m.colors[x + y * 128]); m.setDirty(); }
        public static void func_76194_a(MapItemSavedData m, int x, int y1, int y2) { func_176053_a(m, x, y1); func_176053_a(m, x, y2); }
        public static byte[] func_76193_a(MapItemSavedData m, ItemStack stack, Level w, Player p) { return m.colors.clone(); }
        public static void func_76192_a(MapItemSavedData m, byte[] data) { if (data.length == m.colors.length) m.colors = data; }
    }

    public static final class MapStatics {
        public static void func_191094_a(ItemStack stack, BlockPos p, String name, Object type) {
            if (LegacyValues.unwrap(type) instanceof net.minecraft.world.level.saveddata.maps.MapDecorationType decoration) {
                MapItemSavedData.addTargetDecoration(stack, p, name, net.minecraft.core.registries.BuiltInRegistries.MAP_DECORATION_TYPE.wrapAsHolder(decoration));
            }
        }
    }

    public static final class OfSaves {
        private static java.nio.file.Path folder(LevelStorageSource s, String name) { return s.getBaseDir().resolve(name); }
        public static List<?> func_75799_b(LevelStorageSource s) { return s.loadLevelSummaries(s.findLevelCandidates()).join(); }
        public static Object func_75803_c(LevelStorageSource s, String name) { return func_75799_b(s).stream().filter(v -> ((LevelSummary) v).getLevelId().equals(name)).findFirst().orElse(null); }
        public static void func_75806_a(LevelStorageSource s, String name, String title) { try (var access = s.createAccess(name)) { access.renameLevel(title); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); } }
        public static boolean func_154335_d(LevelStorageSource s, String name) { return s.isNewLevelIdAcceptable(name); }
        public static boolean func_75802_e(LevelStorageSource s, String name) { try (var access = s.createAccess(name)) { access.deleteLevel(); return true; } catch (java.io.IOException e) { return false; } }
        public static Object func_75804_a(LevelStorageSource s, String name, boolean players) { MinecraftServer server = ServerLifecycleHooks.getCurrentServer(); return server == null ? null : new SaveHandler(server); }
        public static File func_186352_b(LevelStorageSource s, String name, String file) { return folder(s, name).resolve(file).toFile(); }
    }

    public static final class OfLevelData {
        private static WorldBorder border() { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); return s == null ? new WorldBorder() : s.overworld().getWorldBorder(); }
        public static void func_176127_a(LevelData d, WorldSettings settings) { LegacyServerMembers.OfLevelData.func_76060_a(d, settings.func_77162_e()); }
        public static CompoundTag func_76082_a(LevelData d, CompoundTag player) { return func_76066_a(d); }
        public static CompoundTag func_76066_a(LevelData d) {
            MinecraftServer s = ServerLifecycleHooks.getCurrentServer();
            return s == null ? new CompoundTag() : s.getWorldData().createTag(s.registryAccess(), func_76072_h(d));
        }
        public static CompoundTag func_76072_h(LevelData d) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); return s == null ? null : s.getWorldData().getLoadedPlayerTag(); }
        public static double func_176120_C(LevelData d) { return border().getCenterX(); }
        public static double func_176126_D(LevelData d) { return border().getCenterZ(); }
        public static double func_176137_E(LevelData d) { return border().getSize(); }
        public static void func_176145_a(LevelData d, double v) { border().setSize(v); }
        public static long func_176134_F(LevelData d) { return border().getLerpRemainingTime(); }
        public static void func_176135_e(LevelData d, long v) { border().lerpSizeBetween(border().getSize(), border().getLerpTarget(), v); }
        public static double func_176132_G(LevelData d) { return border().getLerpTarget(); }
        public static void func_176118_b(LevelData d, double v) { border().lerpSizeBetween(border().getSize(), v, border().getLerpRemainingTime()); }
        public static void func_176141_c(LevelData d, double v) { border().setCenter(border().getCenterX(), v); }
        public static void func_176124_d(LevelData d, double v) { border().setCenter(v, border().getCenterZ()); }
        public static double func_176138_H(LevelData d) { return border().getDamageSafeZone(); }
        public static void func_176129_e(LevelData d, double v) { border().setDamageSafeZone(v); }
        public static double func_176140_I(LevelData d) { return border().getDamagePerBlock(); }
        public static void func_176125_f(LevelData d, double v) { border().setDamagePerBlock(v); }
        public static int func_176131_J(LevelData d) { return border().getWarningBlocks(); }
        public static int func_176139_K(LevelData d) { return border().getWarningTime(); }
        public static void func_176122_j(LevelData d, int v) { border().setWarningBlocks(v); }
        public static void func_176136_k(LevelData d, int v) { border().setWarningTime(v); }
        public static void func_176144_a(LevelData d, Difficulty v) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); if (s != null) s.setDifficulty(v, true); }
        public static void func_180783_e(LevelData d, boolean v) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); if (s != null) s.setDifficultyLocked(v); }
        public static CompoundTag func_186347_a(LevelData d, Object type) { return new CompoundTag(); }
        public static int func_186344_K(LevelData d) { return net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion(); }
        public static boolean func_186343_L(LevelData d) { return !net.minecraft.SharedConstants.getCurrentVersion().isStable(); }
        public static String func_186346_M(LevelData d) { return net.minecraft.SharedConstants.getCurrentVersion().getName(); }
    }

    public static final class LevelDataStatics {
        public static Object field_176156_a() { return Difficulty.NORMAL; }
    }

    public static final class OfSummary {
        public static long func_154336_c(LevelSummary s) { return 0L; }
        public static boolean func_75785_d(LevelSummary s) { return s.requiresManualConversion(); }
        public static boolean func_75783_h(LevelSummary s) { return s.hasCommands(); }
        public static String func_186357_i(LevelSummary s) { return s.getWorldVersionName().getString(); }
        public static boolean func_186355_l(LevelSummary s) { return s.shouldBackup(); }
        public static boolean func_186356_m(LevelSummary s) { return s.isDowngrade(); }
    }

    public static final class OfChunkPos {
        public static int func_77273_a(net.minecraft.world.level.ChunkPos p) { return p.getMiddleBlockX(); }
        public static int func_77274_b(net.minecraft.world.level.ChunkPos p) { return p.getMiddleBlockZ(); }
        public static Object func_151349_a(net.minecraft.world.level.ChunkPos p, int y) { return at(p.getMiddleBlockX(), y, p.getMiddleBlockZ()); }
    }
}
