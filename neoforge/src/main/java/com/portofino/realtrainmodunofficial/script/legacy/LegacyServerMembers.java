package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.authlib.GameProfile;
import jp.ngt.mccompat.world.WorldType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

/** サーバー・ワールド情報・ゲームルール */
@SuppressWarnings("unused")
public final class LegacyServerMembers {
    private LegacyServerMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(MinecraftServer.class, OfServer.class, null);
        registry.add(PlayerList.class, OfPlayerList.class, null);
        registry.add(LevelData.class, OfLevelData.class, null);
        registry.add(GameRules.class, OfGameRules.class, null);
        registry.add(GameType.class, OfGameType.class, GameTypeStatics.class);
        registry.add(Level.class, OfLevel.class, null);
        registry.add(ServerLevel.class, OfServerLevel.class, null);
    }

    public static final class OfServer {
        /** getMOTD */
        public static String func_71273_Y(MinecraftServer s) { return s.getMotd(); }
        public static void func_71205_p(MinecraftServer s, String text) { s.setMotd(text); }
        /** isSinglePlayer */
        public static boolean func_71264_H(MinecraftServer s) { return s.isSingleplayer(); }
        public static boolean func_71262_S(MinecraftServer s) { return s.isDedicatedServer(); }
        /** getCurrentPlayerCount */
        public static int func_71233_x(MinecraftServer s) { return s.getPlayerCount(); }
        public static int func_71275_y(MinecraftServer s) { return s.getMaxPlayers(); }
        /** getAllUsernames */
        public static String[] func_71213_z(MinecraftServer s) { return s.getPlayerNames(); }
        public static GameProfile[] func_152357_F(MinecraftServer s) { return OfPlayerList.func_152600_g(s.getPlayerList()); }
        /** getMinecraftVersion */
        public static String func_71249_w(MinecraftServer s) { return s.getServerVersion(); }
        /** getBuildLimit */
        public static int func_71207_Z(MinecraftServer s) { return s.overworld().getMaxBuildHeight(); }
        /** isServerRunning */
        public static boolean func_71278_l(MinecraftServer s) { return s.isRunning(); }
        public static boolean func_71241_aa(MinecraftServer s) { return s.isStopped(); }
        public static boolean field_71316_v(MinecraftServer s) { return s.isStopped(); }
        public static boolean field_71296_Q(MinecraftServer s) { return s.isReady(); }
        public static boolean func_71200_ad(MinecraftServer s) { return s.isReady(); }
        public static int field_71315_w(MinecraftServer s) { return s.getTickCount(); }
        public static long[] field_71311_j(MinecraftServer s) { return s.getTickTimesNanos(); }
        /** getGameType */
        public static GameType func_71265_f(MinecraftServer s) { return s.getDefaultGameType(); }
        public static void func_71235_a(MinecraftServer s, GameType type) { s.setDefaultGameType(type); }
        public static boolean func_104056_am(MinecraftServer s) { return s.getForcedGameType() != null; }
        /** isHardcore */
        public static boolean func_71199_h(MinecraftServer s) { return s.isHardcore(); }
        public static void func_147139_a(MinecraftServer s, Difficulty difficulty) { s.setDifficulty(difficulty, true); }
        /** canStructuresSpawn */
        public static boolean func_71225_e(MinecraftServer s) { return s.getWorldData().worldGenOptions().generateStructures(); }
        public static boolean func_71193_K(MinecraftServer s) { return s.getWorldData().getDifficulty() != Difficulty.PEACEFUL; }
        public static boolean func_71268_U(MinecraftServer s) { return s.isSpawningAnimals(); }
        public static boolean func_71220_V(MinecraftServer s) { return s.areNpcsEnabled(); }
        /** isPVPEnabled */
        public static boolean func_71219_W(MinecraftServer s) { return s.isPvpAllowed(); }
        public static void func_71188_g(MinecraftServer s, boolean v) { s.setPvpAllowed(v); }
        /** isFlightAllowed */
        public static boolean func_71231_X(MinecraftServer s) { return s.isFlightAllowed(); }
        public static void func_71245_h(MinecraftServer s, boolean v) { s.setFlightAllowed(v); }
        public static boolean func_71255_r(MinecraftServer s) { return true; }
        /** isServerInOnlineMode */
        public static boolean func_71266_T(MinecraftServer s) { return s.usesAuthentication(); }
        public static void func_71229_d(MinecraftServer s, boolean v) { s.setUsesAuthentication(v); }
        public static boolean func_82356_Z(MinecraftServer s) { return s.isCommandBlockEnabled(); }
        public static int func_82357_ak(MinecraftServer s) { return s.getSpawnProtectionRadius(); }
        public static int func_184108_a(MinecraftServer s, ServerLevel w) { return s.getSpawnRadius(w); }
        public static int func_110455_j(MinecraftServer s) { return s.getOperatorUserPermissionLevel(); }
        public static int func_143007_ar(MinecraftServer s) { return s.getPlayerIdleTimeout(); }
        public static void func_143006_e(MinecraftServer s, int minutes) { s.setPlayerIdleTimeout(minutes); }
        public static boolean func_71242_L(MinecraftServer s) { return s.isDemo(); }
        /** getServerHostname, getPort */
        public static String func_71211_k(MinecraftServer s) { return s.getLocalIp(); }
        public static int func_71215_F(MinecraftServer s) { return s.getPort(); }
        public static void func_71208_b(MinecraftServer s, int port) { s.setPort(port); }
        /** getFile */
        public static java.io.File func_71209_f(MinecraftServer s, String name) { return s.getFile(name).toFile(); }
        public static java.io.File func_71238_n(MinecraftServer s) { return s.getServerDirectory().toFile(); }
        /** saveAllWorlds */
        public static void func_71267_a(MinecraftServer s, boolean quiet) { s.saveAllChunks(quiet, true, false); }
        /** initiateShutdown */
        public static void func_71263_m(MinecraftServer s) { s.halt(false); }
        /** getServerThread */
        public static Thread func_175583_aK(MinecraftServer s) { return s.getRunningThread(); }
        public static Thread field_175590_aa(MinecraftServer s) { return s.getRunningThread(); }
        public static long func_175587_aJ(MinecraftServer s) { return System.currentTimeMillis(); }
        /** callFromMainThread */
        public static Object func_175586_a(MinecraftServer s, Callable<?> task) { return s.submit(() -> call(task)); }
        public static int func_175580_aG(MinecraftServer s) { return s.getAbsoluteMaxWorldSize(); }
        public static int func_175577_aI(MinecraftServer s) { return s.getCompressionThreshold(); }
        public static Object func_147130_as(MinecraftServer s) { return s.getSessionService(); }
        public static Object func_152359_aw(MinecraftServer s) { return s.getProfileRepository(); }
        public static Object func_147134_at(MinecraftServer s) { return s.getStatus(); }
        public static void func_147132_au(MinecraftServer s) { s.invalidateStatus(); }
        public static Object func_191949_aK(MinecraftServer s) { return s.getAdvancements(); }
        public static Object func_193030_aL(MinecraftServer s) { return s.getFunctions(); }
        public static boolean func_181034_q(MinecraftServer s) { return s.shouldRconBroadcast(); }
        public static boolean func_183002_r(MinecraftServer s) { return s.shouldInformAdmins(); }
        public static boolean func_175579_a(MinecraftServer s, ServerLevel w, BlockPos p, Player player) { return s.isUnderSpawnProtection(w, p, player); }
        /** logInfo */
        public static void func_71244_g(MinecraftServer s, String text) { jp.ngt.ngtlib.io.NGTLog.debug(text); }
        public static void func_71236_h(MinecraftServer s, String text) { jp.ngt.ngtlib.io.NGTLog.debug(text); }
        public static void func_71198_k(MinecraftServer s, String text) { jp.ngt.ngtlib.io.NGTLog.debug(text); }
        public static void func_71201_j(MinecraftServer s, String text) { jp.ngt.ngtlib.io.NGTLog.debug(text); }
        /** getBannedPlayers 等は PlayerList 側 */
        public static boolean func_174792_t_(MinecraftServer s) { return s.getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK); }
    }

    static Object call(Callable<?> task) {
        try {
            return task.call();
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static final class OfPlayerList {
        /** playerEntityList */
        public static List<ServerPlayer> field_72404_b(PlayerList l) { return l.getPlayers(); }
        public static List<ServerPlayer> func_181057_v(PlayerList l) { return l.getPlayers(); }
        public static MinecraftServer func_72365_p(PlayerList l) { return l.getServer(); }
        public static ServerPlayer func_152612_a(PlayerList l, String name) { return l.getPlayerByName(name); }
        public static ServerPlayer func_177451_a(PlayerList l, UUID id) { return l.getPlayer(id); }
        /** sendChatMsg */
        public static void func_148539_a(PlayerList l, Component text) { l.broadcastSystemMessage(text, false); }
        public static void func_148544_a(PlayerList l, Component text, boolean system) { l.broadcastSystemMessage(text, false); }
        /** sendPacketToAllPlayers */
        public static void func_148540_a(PlayerList l, Packet<?> packet) { l.broadcastAll(packet); }
        public static void func_148537_a(PlayerList l, Packet<?> packet, int dimension) {
            l.broadcastAll(packet, LegacyWorldMembers.level(l.getServer(), dimension).dimension());
        }
        /** sendToAllNear */
        public static void func_148541_a(PlayerList l, double x, double y, double z, double range, int dimension, Packet<?> packet) {
            l.broadcast(null, x, y, z, range, LegacyWorldMembers.level(l.getServer(), dimension).dimension(), packet);
        }
        public static void func_148543_a(PlayerList l, Player except, double x, double y, double z, double range, int dimension, Packet<?> packet) {
            l.broadcast(except, x, y, z, range, LegacyWorldMembers.level(l.getServer(), dimension).dimension(), packet);
        }
        public static int func_72394_k(PlayerList l) { return l.getPlayerCount(); }
        public static int func_72352_l(PlayerList l) { return l.getMaxPlayers(); }
        public static String[] func_72369_d(PlayerList l) { return l.getPlayerNamesArray(); }
        public static GameProfile[] func_152600_g(PlayerList l) { return l.getPlayers().stream().map(Player::getGameProfile).toArray(GameProfile[]::new); }
        public static String func_181058_b(PlayerList l, boolean ids) {
            return l.getPlayers().stream().map(p -> p.getGameProfile().getName() + (ids ? " (" + p.getUUID() + ")" : ""))
                .collect(java.util.stream.Collectors.joining(", "));
        }
        public static int func_72395_o(PlayerList l) { return l.getViewDistance(); }
        public static void func_152611_a(PlayerList l, int distance) { l.setViewDistance(distance); }
        public static int func_72372_a(PlayerList l) { return l.getViewDistance() * 16; }
        public static void func_72389_g(PlayerList l) { l.saveAll(); }
        /** addOp, removeOp, canSendCommands */
        public static void func_152605_a(PlayerList l, GameProfile profile) { l.op(profile); }
        public static void func_152610_b(PlayerList l, GameProfile profile) { l.deop(profile); }
        public static boolean func_152596_g(PlayerList l, GameProfile profile) { return l.isOp(profile); }
        public static boolean func_152607_e(PlayerList l, GameProfile profile) { return l.isWhiteListed(profile); }
        public static Object func_152608_h(PlayerList l) { return l.getBans(); }
        public static Object func_72363_f(PlayerList l) { return l.getIpBans(); }
        public static Object func_152603_m(PlayerList l) { return l.getOps(); }
        public static String[] func_152606_n(PlayerList l) { return l.getOpNames(); }
        public static Object func_152599_k(PlayerList l) { return l.getWhiteList(); }
        public static String[] func_152598_l(PlayerList l) { return l.getWhiteListNames(); }
        public static void func_72371_a(PlayerList l, boolean v) { l.setUsingWhiteList(v); }
        public static void func_72387_b(PlayerList l, boolean v) { l.setAllowCommandsForAllPlayers(v); }
    }

    public static final class OfLevelData {
        private static ServerLevelData server(LevelData d) { return d instanceof ServerLevelData data ? data : null; }

        private static void spawn(LevelData d, int x, int y, int z) {
            if (d instanceof WritableLevelData data) data.setSpawn(new BlockPos(x, y, z), d.getSpawnAngle());
        }

        /** getSeed。画面側は 0 */
        public static long func_76063_b(LevelData d) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); return s == null ? 0L : s.getWorldData().worldGenOptions().seed(); }
        /** getSpawnX */
        public static int func_76079_c(LevelData d) { return d.getSpawnPos().getX(); }
        public static int func_76075_d(LevelData d) { return d.getSpawnPos().getY(); }
        public static int func_76074_e(LevelData d) { return d.getSpawnPos().getZ(); }
        public static void func_76058_a(LevelData d, int v) { spawn(d, v, func_76075_d(d), func_76074_e(d)); }
        public static void func_76056_b(LevelData d, int v) { spawn(d, func_76079_c(d), v, func_76074_e(d)); }
        public static void func_76087_c(LevelData d, int v) { spawn(d, func_76079_c(d), func_76075_d(d), v); }
        public static void func_76081_a(LevelData d, int x, int y, int z) { spawn(d, x, y, z); }
        public static void func_176143_a(LevelData d, BlockPos p) { spawn(d, p.getX(), p.getY(), p.getZ()); }
        /** getWorldTotalTime, getWorldTime */
        public static long func_82573_f(LevelData d) { return d.getGameTime(); }
        public static long func_76073_f(LevelData d) { return d.getDayTime(); }
        public static void func_82572_b(LevelData d, long v) { if (server(d) != null) server(d).setGameTime(v); }
        public static void func_76068_b(LevelData d, long v) { if (server(d) != null) server(d).setDayTime(v); }
        /** getWorldName */
        public static String func_76065_j(LevelData d) { return server(d) == null ? "MpServer" : server(d).getLevelName(); }
        public static int func_76088_k(LevelData d) { return 19133; }
        public static long func_76057_l(LevelData d) { return System.currentTimeMillis(); }
        public static long func_76092_g(LevelData d) { return 0L; }
        /** isRaining, isThundering */
        public static boolean func_76059_o(LevelData d) { return d.isRaining(); }
        public static void func_76084_b(LevelData d, boolean v) { d.setRaining(v); }
        public static boolean func_76061_m(LevelData d) { return d.isThundering(); }
        public static void func_76069_a(LevelData d, boolean v) { if (server(d) != null) server(d).setThundering(v); }
        public static int func_76083_p(LevelData d) { return server(d) == null ? 0 : server(d).getRainTime(); }
        public static void func_76080_g(LevelData d, int v) { if (server(d) != null) server(d).setRainTime(v); }
        public static int func_76071_n(LevelData d) { return server(d) == null ? 0 : server(d).getThunderTime(); }
        public static void func_76090_f(LevelData d, int v) { if (server(d) != null) server(d).setThunderTime(v); }
        public static int func_176133_A(LevelData d) { return server(d) == null ? 0 : server(d).getClearWeatherTime(); }
        public static void func_176142_i(LevelData d, int v) { if (server(d) != null) server(d).setClearWeatherTime(v); }
        /** getGameType */
        public static GameType func_76077_q(LevelData d) { return server(d) == null ? GameType.SURVIVAL : server(d).getGameType(); }
        public static void func_76060_a(LevelData d, GameType v) { if (server(d) != null) server(d).setGameType(v); }
        public static boolean func_76093_s(LevelData d) { return d.isHardcore(); }
        public static Difficulty func_176130_y(LevelData d) { return d.getDifficulty(); }
        public static boolean func_176123_z(LevelData d) { return d.isDifficultyLocked(); }
        public static GameRules func_82574_x(LevelData d) { return d.getGameRules(); }
        public static boolean func_76070_v(LevelData d) { return server(d) == null || server(d).isInitialized(); }
        public static boolean func_76089_r(LevelData d) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); return s != null && OfServer.func_71225_e(s); }
        /** areCommandsAllowed */
        public static boolean func_76086_u(LevelData d) { MinecraftServer s = ServerLifecycleHooks.getCurrentServer(); return s != null && s.getWorldData().isAllowCommands(); }
        /** getTerrainType */
        public static WorldType func_76067_t(LevelData d) { return WorldType.current(); }
        public static String func_82571_y(LevelData d) { return ""; }
    }

    public static final class OfGameRules {
        /** 名前で探す。無ければ null */
        private static GameRules.Key<?> key(String name) {
            List<GameRules.Key<?>> found = new ArrayList<>();
            GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
                @Override
                public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                    if (name == null || key.getId().equals(name)) found.add(key);
                }
            });
            if (name == null) {
                KEYS.addAll(found);
            }
            return found.isEmpty() ? null : found.getFirst();
        }

        private static final List<GameRules.Key<?>> KEYS = new ArrayList<>();

        private static GameRules.Value<?> value(GameRules r, String name) { GameRules.Key<?> key = key(name); return key == null ? null : r.getRule(key); }

        /** getGameRuleStringValue */
        public static String func_82767_a(GameRules r, String name) { GameRules.Value<?> v = value(r, name); return v == null ? "" : v.serialize(); }
        public static boolean func_82766_b(GameRules r, String name) { return value(r, name) instanceof GameRules.BooleanValue v && v.get(); }
        public static int func_180263_c(GameRules r, String name) { return value(r, name) instanceof GameRules.IntegerValue v ? v.get() : 0; }
        public static boolean func_82765_e(GameRules r, String name) { return name != null && key(name) != null; }
        public static synchronized String[] func_82763_b(GameRules r) { if (KEYS.isEmpty()) key(null); return KEYS.stream().map(GameRules.Key::getId).toArray(String[]::new); }
        /** setOrCreateGameRule */
        public static void func_82764_b(GameRules r, String name, String text) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            switch (value(r, name)) {
                case GameRules.BooleanValue v -> v.set(Boolean.parseBoolean(text), server);
                case GameRules.IntegerValue v -> v.set(Integer.parseInt(text.trim()), server);
                case null, default -> { }
            }
        }
    }

    public static final class OfGameType {
        public static int field_77154_e(GameType t) { return t.getId(); }
        public static String field_77151_f(GameType t) { return t.getName(); }
    }

    public static final class GameTypeStatics {
        public static GameType func_77146_a(int id) { return GameType.byId(id); }
        public static GameType func_77142_a(String name) { return GameType.byName(name); }
        public static GameType func_185328_a(String name, GameType other) { return GameType.byName(name, other); }
        public static GameType func_185329_a(int id, GameType other) { return id < 0 || id > 3 ? other : GameType.byId(id); }
    }

    public static final class OfLevel {
        /** isAreaLoaded */
        public static boolean func_175663_a(Level w, int x1, int y1, int z1, int x2, int y2, int z2, boolean allowEmpty) { return w.hasChunksAt(x1, y1, z1, x2, y2, z2); }
        /** setTotalWorldTime */
        public static void func_82738_a(Level w, long time) { LegacyServerMembers.OfLevelData.func_82572_b(w.getLevelData(), time); }
        /** getBlockDensity */
        public static float func_72842_a(Level w, net.minecraft.world.phys.Vec3 from, AABB box) {
            return LegacyWorldMembers.entities(w).stream().filter(e -> e.getBoundingBox().equals(box)).findFirst()
                .map(e -> net.minecraft.world.level.Explosion.getSeenPercent(from, e)).orElse(1.0F);
        }
        public static boolean func_147470_e(Level w, AABB box) {
            return BlockPos.betweenClosedStream(box).anyMatch(p -> w.getBlockState(p).is(Blocks.FIRE) || w.getBlockState(p).is(Blocks.LAVA));
        }
        /** canBlockFreeze */
        public static boolean func_175670_e(Level w, BlockPos p, boolean byWater) { return w.getBiome(p).value().shouldFreeze(w, p, byWater); }
        public static boolean func_175675_v(Level w, BlockPos p) { return func_175670_e(w, p, false); }
        public static boolean func_175662_w(Level w, BlockPos p) { return func_175670_e(w, p, true); }
        public static boolean func_175708_f(Level w, BlockPos p, boolean light) { return w.getBiome(p).value().shouldSnow(w, p); }
        public static boolean func_180502_D(Level w, BlockPos p) { return w.getBiome(p).value().hasPrecipitation(); }
        public static boolean func_191503_g(Level w, Entity e) { return w.getWorldBorder().isWithinBounds(e.getBoundingBox()); }
        /** isWater */
        public static boolean func_175696_F(Level w, BlockPos p) { return w.getBlockState(p).is(Blocks.WATER); }
        /** getWorldType */
        public static WorldType func_175624_G(Level w) { return WorldType.current(); }
        public static int func_82734_g(Level w, int x, int z) { return w.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z); }
        /** unloadEntities, loadEntities */
        public static void func_175681_c(Level w, Collection<?> entities) { entities.forEach(e -> ((Entity) LegacyValues.unwrap(e)).discard()); }
        public static void func_175650_b(Level w, Collection<?> entities) { entities.forEach(e -> w.addFreshEntity((Entity) LegacyValues.unwrap(e))); }
        public static void func_72866_a(Level w, Entity e, boolean force) { e.tick(); }
        public static void func_175692_b(Level w, int v) { }
        /** playRecord */
        public static void func_184149_a(Level w, BlockPos p, net.minecraft.sounds.SoundEvent sound) { if (sound != null) w.playSound(null, p, sound, net.minecraft.sounds.SoundSource.RECORDS, 4.0F, 1.0F); }
        /** spawnAlwaysVisibleParticle */
        public static void func_190523_a(Level w, int id, double x, double y, double z, double vx, double vy, double vz, int... data) { func_175720_a(w, id, true, x, y, z, vx, vy, vz, data); }
        public static void func_175720_a(Level w, int id, boolean far, double x, double y, double z, double vx, double vy, double vz, int... data) {
            jp.ngt.mccompat.EnumParticleTypes[] types = jp.ngt.mccompat.EnumParticleTypes.values();
            if (id >= 0 && id < types.length) LegacyWorldMembers.OfLevel.func_175682_a(w, types[id], far, x, y, z, vx, vy, vz, data);
        }
        public static Player func_184142_a(Level w, Entity e, double xz, double y) { return w.getNearestPlayer(e, xz); }
        public static Player func_184139_a(Level w, BlockPos p, double xz, double y) { return w.getNearestPlayer(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, xz, false); }
    }

    public static final class OfServerLevel {
        /** saveAllChunks */
        public static void func_73044_a(ServerLevel w, boolean all, Object progress) { w.save(null, false, false); }
        public static boolean func_73056_e(ServerLevel w) { return !w.players().isEmpty() && w.players().stream().allMatch(Player::isSleepingLongEnough); }
        public static void func_73053_d(ServerLevel w) { w.players().stream().filter(Player::isSleeping).forEach(p -> p.stopSleepInBed(false, false)); }
        public static void func_73051_P(ServerLevel w) { w.resetWeatherCycle(); }
        public static Object func_184164_w(ServerLevel w) { return w.getChunkSource().chunkMap; }
        public static Object func_73040_p(ServerLevel w) { return w.getChunkSource().chunkMap; }
        public static Object func_191952_z(ServerLevel w) { return w.getServer().getAdvancements(); }
        public static Object func_193037_A(ServerLevel w) { return w.getServer().getFunctions(); }
        public static boolean func_175738_ah(ServerLevel w) { return w.getServer().areNpcsEnabled(); }
        public static boolean func_175735_ai(ServerLevel w) { return w.getServer().isSpawningAnimals(); }
    }
}
