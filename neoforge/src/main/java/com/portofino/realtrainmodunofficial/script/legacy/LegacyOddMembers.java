package com.portofino.realtrainmodunofficial.script.legacy;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import com.portofino.realtrainmodunofficial.mixin.CombatTrackerAccessor;
import com.portofino.realtrainmodunofficial.script.ScoreCompat;
import jp.ngt.mccompat.ChunkCoordinates;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.BossEvent;
import net.minecraft.world.LockCode;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.FutureTask;

/** 得点板・通信・登録簿・計算など、まとまりの無い残り */
public final class LegacyOddMembers {
    private LegacyOddMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(net.minecraft.world.level.block.EntityBlock.class, OfTileBlock.class, null);
        registry.add(net.minecraft.world.level.block.Block.class, null, LogStatics.class);
        registry.add(net.minecraft.world.level.block.state.predicate.BlockStatePredicate.class, OfBlockMatcher.class, null);
        registry.add(net.minecraft.world.level.saveddata.SavedData.class, OfSavedData.class, null);
        registry.add(net.minecraft.world.level.BaseCommandBlock.class, OfCommandLogic.class, null);
        registry.add(net.minecraft.server.level.ServerPlayer.class, OfClientSettings.class, null);
        registry.add(net.minecraft.network.chat.ChatType.class, null, ChatTypeStatics.class);
        registry.add(CrashReport.class, OfCrash.class, null);
        registry.add(CrashReportCategory.class, OfCrashPart.class, CrashPartStatics.class);
        registry.add(SharedConstants.class, null, CharacterStatics.class);
        registry.add(Util.class, null, UtilStatics.class);
        registry.add(LegacyWorldMembers.Commands.class, OfCommands.class, null);
        registry.add(BlockPos.MutableBlockPos.class, OfMutablePos.class, MutablePosStatics.class);
        registry.add(DispenseItemBehavior.class, OfDispense.class, null);
        registry.add(Direction.Axis.class, OfAxis.class, null);
        registry.add(Direction.Plane.class, OfPlane.class, null);
        registry.add(Registry.class, OfRegistry.class, null);
        registry.add(Language.class, null, LanguageStatics.class);
        registry.add(NbtAccounter.class, null, AccounterStatics.class);
        registry.add(NbtUtils.class, null, NbtUtilStatics.class);
        registry.add(StringTag.class, null, StringTagStatics.class);
        registry.add(Tag.class, null, TagStatics.class);
        registry.add(NbtIo.class, null, NbtIoStatics.class);
        registry.add(TagParser.class, null, ParserStatics.class);
        registry.add(Connection.class, OfConnection.class, ConnectionStatics.class);
        registry.add(ConnectionProtocol.class, null, ProtocolStatics.class);
        registry.add(FriendlyByteBuf.class, OfBuffer.class, BufferStatics.class);
        registry.add(ClickEvent.Action.class, OfClick.class, ClickStatics.class);
        registry.add(HoverEvent.Action.class, OfHoverAction.class, HoverStatics.class);
        registry.add(HoverEvent.class, OfHover.class, null);
        registry.add(EntityDataAccessor.class, OfDataKey.class, null);
        registry.add(EntityDataSerializer.class, OfSerializer.class, null);
        registry.add(SynchedEntityData.class, OfData.class, DataStatics.class);
        registry.add(LegacyLevelMembers.EntityTracker.class, OfTracker.class, TrackerStatics.class);
        registry.add(LegacyLevelMembers.SaveHandler.class, OfSaves.class, null);
        registry.add(ServerPlayer.class, OfServerPlayer.class, null);
        registry.add(ServerGamePacketListenerImpl.class, OfPlayHandler.class, null);
        registry.add(ServerLoginPacketListenerImpl.class, OfLoginHandler.class, null);
        registry.add(SoundEvent.class, null, SoundStatics.class);
        registry.add(SoundEvents.class, null, SoundListStatics.class);
        registry.add(SoundSource.class, null, CategoryStatics.class);
        registry.add(ClassInstanceMultiMap.class, OfClassMap.class, null);
        registry.add(GsonHelper.class, null, JsonStatics.class);
        registry.add(net.minecraft.util.HttpUtil.class, null, HttpStatics.class);
        registry.add(Mth.class, null, MathStatics.class);
        registry.add(StringUtil.class, null, StringStatics.class);
        registry.add(BossEvent.class, OfBoss.class, null);
        registry.add(LockCode.class, OfLock.class, null);
        registry.add(CombatTracker.class, OfCombat.class, null);
        registry.add(net.minecraft.world.entity.animal.IronGolem.class, OfGolem.class, null);
        registry.add(net.minecraft.world.item.CreativeModeTab.class, OfTab.class, TabStatics.class);
        registry.add(net.minecraft.world.level.block.Block.class, OfBlock.class, null);
        registry.add(net.minecraft.world.item.ItemStack.class, OfStack.class, null);
        registry.add(net.minecraft.world.level.Level.class, OfLevel.class, null);
        registry.add(net.minecraft.server.MinecraftServer.class, OfServer.class, null);
        registry.add(BeaconMenu.class, OfBeaconMenu.class, null);
        registry.add(MerchantMenu.class, OfMerchantMenu.class, null);
        registry.add(ShapedRecipe.class, OfShaped.class, ShapedStatics.class);
        registry.add(ShapelessRecipe.class, null, ShapelessStatics.class);
        registry.add(ChunkPos.class, OfChunkPos.class, null);
        registry.add(SpawnData.class, OfSpawnData.class, null);
        registry.add(net.minecraft.world.level.NaturalSpawner.class, null, SpawnerStatics.class);
        registry.add(net.minecraft.world.level.block.state.StateDefinition.class, null, StateStatics.class);
        registry.add(PathType.class, OfPathType.class, null);
        registry.add(Node.class, OfNode.class, null);
        registry.add(Path.class, OfPath.class, null);
        registry.add(AABB.class, OfBox.class, null);
        registry.add(Vec3.class, OfVector.class, null);
        registry.add(Objective.class, OfObjective.class, null);
        registry.add(Team.class, OfTeam.class, null);
        registry.add(PlayerTeam.class, OfPlayerTeam.class, TeamStatics.class);
        registry.add(Scoreboard.class, OfScoreboard.class, ScoreboardStatics.class);
        registry.add(ObjectiveCriteria.class, OfCriteria.class, CriteriaStatics.class);
        registry.add(IdMapper.class, OfIds.class, null);
        registry.add(BlockPos.class, OfChunkPosition.class, null);
        registry.add(ChunkCoordinates.class, OfCoordinates.class, null);
        registry.add(net.minecraft.server.players.OldUsersConverter.class, null, ConverterStatics.class);
    }

    private static String text(Component c) {
        return c == null ? "" : c.getString();
    }

    public static final class OfCrash {
        public static boolean func_147149_a(CrashReport r, File file) { return r.saveToFile(file.toPath(), net.minecraft.ReportType.CRASH); }
        public static CrashReportCategory func_85056_g(CrashReport r) { return r.addCategory("System Details"); }
    }

    public static final class OfCrashPart {
        public static void func_71500_a(CrashReportCategory c, String name, java.util.concurrent.Callable<?> value) { c.setDetail(name, () -> String.valueOf(value.call())); }
    }

    public static final class CrashPartStatics {
        private static final net.minecraft.world.level.LevelHeightAccessor HEIGHT = net.minecraft.world.level.LevelHeightAccessor.create(-64, 384);
        public static String func_85074_a(double x, double y, double z) { return CrashReportCategory.formatLocation(HEIGHT, x, y, z); }
        public static String func_180522_a(BlockPos p) { return CrashReportCategory.formatLocation(HEIGHT, p); }
        public static String func_184876_a(int x, int y, int z) { return CrashReportCategory.formatLocation(HEIGHT, x, y, z); }
        public static String func_85071_a(int x, int y, int z) { return func_184876_a(x, y, z); }
        public static void func_180523_a(CrashReportCategory c, BlockPos p, Block block, int meta) { func_175750_a(c, p, jp.ngt.mccompat.init.Blocks.stateFor(block, meta)); }
        public static void func_175750_a(CrashReportCategory c, BlockPos p, BlockState state) { CrashReportCategory.populateBlockDetails(c, HEIGHT, p, state); }
        public static void func_147153_a(CrashReportCategory c, int x, int y, int z, Block block, int meta) { func_180523_a(c, new BlockPos(x, y, z), block, meta); }
    }

    public static final class CharacterStatics {
        public static char[] field_189861_b() { return new char[]{'.', '\n', '\r', '\t', '\0', '\f', '`', '?', '*', '\\', '<', '>', '|', '"'}; }
        public static boolean func_71566_a(char c) { return StringUtil.isAllowedChatCharacter(c); }
        public static String func_71565_a(String text) { return StringUtil.filterText(text); }
    }

    public static final class UtilStatics {
        public static Object func_181617_a(FutureTask<?> task, Object logger) throws Exception { task.run(); return task.get(); }
        public static Object func_184878_a(List<?> list) { return list.getLast(); }
    }

    public static final class OfCommands {
        private static Collection<String> names(LegacyWorldMembers.Commands c) { return c.server().getCommands().getDispatcher().getRoot().getChildren().stream().map(com.mojang.brigadier.tree.CommandNode::getName).toList(); }
        private static net.minecraft.commands.CommandSourceStack source(LegacyWorldMembers.Commands c, Object sender) { Entity e = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(sender); return e == null ? c.server().createCommandSourceStack() : e.createCommandSourceStack(); }
        /** スクリプトの ICommand を足す */
        public static Object func_71560_a(LegacyWorldMembers.Commands c, jp.ngt.mccompat.command.CommandBase command) { command.register(c.server().getCommands().getDispatcher()); return command; }
        public static List<String> func_180524_a(LegacyWorldMembers.Commands c, Object sender, String typed, BlockPos at) {
            var dispatcher = c.server().getCommands().getDispatcher();
            return dispatcher.getCompletionSuggestions(dispatcher.parse(typed.startsWith("/") ? typed.substring(1) : typed, source(c, sender))).join().getList().stream().map(com.mojang.brigadier.suggestion.Suggestion::getText).toList();
        }
        public static List<String> func_71558_b(LegacyWorldMembers.Commands c, Object sender, String typed) { return func_180524_a(c, sender, typed, null); }
        public static List<String> func_71557_a(LegacyWorldMembers.Commands c, Object sender) { var source = source(c, sender); return c.server().getCommands().getDispatcher().getRoot().getChildren().stream().filter(node -> node.canUse(source)).map(com.mojang.brigadier.tree.CommandNode::getName).toList(); }
        public static void func_152372_a(LegacyWorldMembers.Commands c, Object sender, Object command, int flags, String key, Object... arguments) { source(c, sender).sendSuccess(() -> Component.translatable(key, arguments), true); }
    }

    public static final class OfMutablePos {
        public static BlockPos.MutableBlockPos func_189535_a(BlockPos.MutableBlockPos p, Entity e) { return p.set(e.getX(), e.getY(), e.getZ()); }
        public static void func_185344_t(BlockPos.MutableBlockPos p) { }
    }

    public static final class MutablePosStatics {
        public static BlockPos.MutableBlockPos func_185346_s() { return new BlockPos.MutableBlockPos(); }
        public static BlockPos.MutableBlockPos func_185345_c(double x, double y, double z) { return new BlockPos.MutableBlockPos(x, y, z); }
        public static BlockPos.MutableBlockPos func_185342_g(Vec3i p) { return new BlockPos.MutableBlockPos(p.getX(), p.getY(), p.getZ()); }
        public static BlockPos.MutableBlockPos func_185339_c(int x, int y, int z) { return new BlockPos.MutableBlockPos(x, y, z); }
    }

    public static final class OfDispense {
        public static ItemStack func_82482_a(DispenseItemBehavior b, BlockSource source, ItemStack stack) { return b.dispense(source, stack); }
    }

    public static final class OfAxis {
        public static boolean func_176720_b(Direction.Axis a) { return a.isVertical(); }
    }

    public static final class OfPlane {
        public static Direction[] func_179516_a(Direction.Plane p) { return p.stream().toArray(Direction[]::new); }
        public static Direction func_179518_a(Direction.Plane p, Random random) { Direction[] all = func_179516_a(p); return all[random.nextInt(all.length)]; }
    }

    public static final class OfRegistry {
        private static void put(Registry<Object> r, Object key, Object value) { if (!r.containsKey(ResourceLocation.parse(key.toString()))) Registry.register(r, ResourceLocation.parse(key.toString()), value); }
        public static void func_177775_a(Registry<Object> r, int id, Object key, Object value) { put(r, key, value); }
        public static void func_148756_a(Registry<Object> r, int id, String key, Object value) { put(r, key, value); }
        public static void func_82595_a(Registry<Object> r, Object key, Object value) { put(r, key, value); }
        public static Object func_186801_a(Registry<Object> r, Random random) { return r.size() == 0 ? null : r.byId(random.nextInt(r.size())); }
        public static void func_177776_a(Registry<Object> r) { }
    }

    public static final class LanguageStatics {
        private static long updated = Util.getMillis();
        public static void func_135063_a(Map<String, String> words) {
            Language old = Language.getInstance();
            Map<String, String> copy = Map.copyOf(words);
            updated = Util.getMillis();
            Language.inject(new Language() {
                @Override public String getOrDefault(String key, String fallback) { String word = copy.get(key); return word != null ? word : old.getOrDefault(key, fallback); }
                @Override public boolean has(String key) { return copy.containsKey(key) || old.has(key); }
                @Override public boolean isDefaultRightToLeft() { return old.isDefaultRightToLeft(); }
                @Override public net.minecraft.util.FormattedCharSequence getVisualOrder(net.minecraft.network.chat.FormattedText text) { return old.getVisualOrder(text); }
            });
        }
        public static long func_150510_c() { return updated; }
    }

    public static final class AccounterStatics {
        public static NbtAccounter field_152451_a() { return NbtAccounter.unlimitedHeap(); }
    }

    public static final class NbtUtilStatics {
        public static GameProfile func_152459_a(CompoundTag tag) {
            String name = tag.getString("Name");
            String id = tag.contains("Id", Tag.TAG_STRING) ? tag.getString("Id") : tag.hasUUID("Id") ? tag.getUUID("Id").toString() : "";
            if (name.isEmpty() && id.isEmpty()) return null;
            GameProfile profile = new GameProfile(id.isEmpty() ? net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name) : UUID.fromString(id), name);
            CompoundTag properties = tag.getCompound("Properties");
            for (String key : properties.getAllKeys()) {
                for (Tag each : properties.getList(key, Tag.TAG_COMPOUND)) {
                    CompoundTag value = (CompoundTag) each;
                    profile.getProperties().put(key, new com.mojang.authlib.properties.Property(key, value.getString("Value"), value.contains("Signature") ? value.getString("Signature") : null));
                }
            }
            return profile;
        }
        public static CompoundTag func_180708_a(CompoundTag tag, GameProfile profile) {
            if (!profile.getName().isEmpty()) tag.putString("Name", profile.getName());
            tag.putString("Id", profile.getId().toString());
            CompoundTag properties = new CompoundTag();
            for (String key : profile.getProperties().keySet()) {
                net.minecraft.nbt.ListTag values = new net.minecraft.nbt.ListTag();
                for (var property : profile.getProperties().get(key)) {
                    CompoundTag value = new CompoundTag();
                    value.putString("Value", property.value());
                    if (property.hasSignature()) value.putString("Signature", property.signature());
                    values.add(value);
                }
                properties.put(key, values);
            }
            if (!properties.isEmpty()) tag.put("Properties", properties);
            return tag;
        }
        public static void func_152460_a(CompoundTag tag, GameProfile profile) { func_180708_a(tag, profile); }
    }

    public static final class StringTagStatics {
        public static String func_193588_a(String text) { return StringTag.quoteAndEscape(text); }
    }

    public static final class TagStatics {
        private static final String[] NAMES = {"END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]", "LONG[]"};
        public static String[] field_82578_b() { return NAMES; }
        public static String func_193581_j(int id) { return id >= 0 && id < NAMES.length ? "TAG_" + List.of("End", "Byte", "Short", "Int", "Long", "Float", "Double", "Byte_Array", "String", "List", "Compound", "Int_Array", "Long_Array").get(id) : id == 99 ? "Any Numeric Tag" : "UNKNOWN"; }
    }

    public static final class NbtIoStatics {
        public static CompoundTag func_152457_a(byte[] data, NbtAccounter limit) throws IOException { return NbtIo.readCompressed(new java.io.ByteArrayInputStream(data), limit); }
        public static byte[] func_74798_a(CompoundTag tag) throws IOException { var out = new java.io.ByteArrayOutputStream(); NbtIo.writeCompressed(tag, out); return out.toByteArray(); }
        public static CompoundTag func_152458_a(File file, NbtAccounter limit) throws IOException { if (!file.exists()) return null; try (var in = new DataInputStream(new java.io.BufferedInputStream(new java.io.FileInputStream(file)))) { return NbtIo.read(in, limit); } }
    }

    public static final class ParserStatics {
        public static Tag func_150315_a(String text) throws Exception { return TagParser.parseTag(text); }
    }

    public static final class OfConnection {
        private static void send(Connection c, Packet<?> packet, Object... listeners) {
            c.send(packet);
            for (Object each : listeners) if (each instanceof Runnable task) task.run();
        }
        public static void func_179288_a(Connection c, Packet<?> packet, Object... listeners) { send(c, packet, listeners); }
        public static void func_150725_a(Connection c, Packet<?> packet, Object... listeners) { send(c, packet, listeners); }
        public static void func_150727_a(Connection c, javax.crypto.SecretKey key) throws Exception { c.setEncryptionKey(net.minecraft.util.Crypt.getCipher(2, key), net.minecraft.util.Crypt.getCipher(1, key)); }
        public static Component func_150730_f(Connection c) { return c.getDisconnectionDetails() == null ? null : c.getDisconnectionDetails().reason(); }
        public static void func_179289_a(Connection c, int threshold) { c.setupCompression(threshold, false); }
    }

    public static final class ConnectionStatics {
        public static Connection func_181124_a(java.net.InetAddress address, int port, boolean epoll) { return Connection.connectToServer(new java.net.InetSocketAddress(address, port), epoll, (net.minecraft.util.debugchart.LocalSampleLogger) null); }
        public static Connection func_150726_a(java.net.InetAddress address, int port) { return func_181124_a(address, port, false); }
        public static Object field_152461_c() { return Connection.PACKET_MARKER; }
        public static Object field_150734_f() { return Connection.NETWORK_WORKER_GROUP.get(); }
    }

    public static final class ProtocolStatics {
        /** -1 握手、0 遊び中、1 状態、2 ログイン */
        public static ConnectionProtocol func_150760_a(int id) { return switch (id) { case -1 -> ConnectionProtocol.HANDSHAKING; case 0 -> ConnectionProtocol.PLAY; case 1 -> ConnectionProtocol.STATUS; case 2 -> ConnectionProtocol.LOGIN; default -> null; }; }
        public static ConnectionProtocol func_150752_a(Packet<?> packet) {
            String name = packet.type().id().getPath();
            return packet.getClass().getPackageName().endsWith("login") ? ConnectionProtocol.LOGIN : packet.getClass().getPackageName().endsWith("status") ? ConnectionProtocol.STATUS : name.equals("intention") ? ConnectionProtocol.HANDSHAKING : ConnectionProtocol.PLAY;
        }
    }

    public static final class OfBuffer {
        private static RegistryFriendlyByteBuf registries(FriendlyByteBuf b) { return b instanceof RegistryFriendlyByteBuf full ? full : new RegistryFriendlyByteBuf(b, LegacyMobMembers.registries()); }
        public static Component func_179258_d(FriendlyByteBuf b) { return ComponentSerialization.TRUSTED_STREAM_CODEC.decode(registries(b)); }
        public static FriendlyByteBuf func_179256_a(FriendlyByteBuf b, Component c) { ComponentSerialization.TRUSTED_STREAM_CODEC.encode(registries(b), c); return b; }
        public static FriendlyByteBuf func_150786_a(FriendlyByteBuf b, CompoundTag tag) { b.writeNbt(tag); return b; }
        public static FriendlyByteBuf func_150788_a(FriendlyByteBuf b, ItemStack stack) { ItemStack.OPTIONAL_STREAM_CODEC.encode(registries(b), stack); return b; }
        public static ItemStack func_150791_c(FriendlyByteBuf b) { return ItemStack.OPTIONAL_STREAM_CODEC.decode(registries(b)); }
        public static void func_150785_a(FriendlyByteBuf b, String text) { b.writeUtf(text); }
    }

    public static final class BufferStatics {
        public static int func_150790_a(int value) { return VarInt.getByteSize(value); }
    }

    public static final class OfClick {
        public static String func_150673_b(ClickEvent.Action a) { return a.getSerializedName(); }
    }

    public static final class ClickStatics {
        public static ClickEvent.Action func_150672_a(String name) { return Arrays.stream(ClickEvent.Action.values()).filter(a -> a.getSerializedName().equals(name)).findFirst().orElse(null); }
    }

    public static final class OfHoverAction {
        public static String func_150685_b(HoverEvent.Action<?> a) { return a.getSerializedName(); }
    }

    public static final class HoverStatics {
        public static HoverEvent.Action<?> func_150684_a(String name) { return List.of(HoverEvent.Action.SHOW_TEXT, HoverEvent.Action.SHOW_ITEM, HoverEvent.Action.SHOW_ENTITY).stream().filter(a -> a.getSerializedName().equals(name)).findFirst().orElse(null); }
    }

    public static final class OfHover {
        public static Object func_150702_b(HoverEvent h) { return h.getValue(h.getAction()); }
    }

    public static final class OfDataKey {
        public static EntityDataSerializer<?> func_187156_b(EntityDataAccessor<?> key) { return key.serializer(); }
    }

    public static final class OfSerializer {
        public static void func_187160_a(EntityDataSerializer<Object> s, FriendlyByteBuf b, Object value) { s.codec().encode(OfBuffer.registries(b), value); }
    }

    public static final class OfData {
        /** 登録は今はエンティティの作成時だけ。値は入れられる */
        public static void func_187214_a(SynchedEntityData d, EntityDataAccessor<Object> key, Object value) { d.set(key, value); }
        public static void func_187217_b(SynchedEntityData d, EntityDataAccessor<Object> key) { d.set(key, d.get(key), true); }
        public static List<SynchedEntityData.DataValue<?>> func_187231_c(SynchedEntityData d) { return d.getNonDefaultValues(); }
        public static void func_187216_a(SynchedEntityData d, FriendlyByteBuf b) { List<SynchedEntityData.DataValue<?>> values = d.getNonDefaultValues(); DataStatics.func_187229_a(values == null ? List.of() : values, b); }
        public static void func_187230_e(SynchedEntityData d) { d.packDirty(); }
    }

    public static final class DataStatics {
        public static void func_187229_a(List<SynchedEntityData.DataValue<?>> values, FriendlyByteBuf b) { values.forEach(value -> value.write(OfBuffer.registries(b))); b.writeByte(255); }
        public static List<SynchedEntityData.DataValue<?>> func_187215_b(FriendlyByteBuf b) {
            List<SynchedEntityData.DataValue<?>> values = new ArrayList<>();
            for (int id = b.readUnsignedByte(); id != 255; id = b.readUnsignedByte()) values.add(SynchedEntityData.DataValue.read(OfBuffer.registries(b), id));
            return values;
        }
    }

    /** 追跡は Minecraft がする。見えている人への送り直しだけ */
    public static final class OfTracker {
        public static void func_72791_a(LegacyLevelMembers.EntityTracker t, Entity e, int range, int interval) { }
        public static void func_72785_a(LegacyLevelMembers.EntityTracker t, Entity e, int range, int interval, boolean velocity) { }
        public static void func_72788_a(LegacyLevelMembers.EntityTracker t) { }
        public static void func_180245_a(LegacyLevelMembers.EntityTracker t, ServerPlayer p) { t.level().getChunkSource().move(p); }
        public static void func_72787_a(LegacyLevelMembers.EntityTracker t, ServerPlayer p) { }
        public static void func_85172_a(LegacyLevelMembers.EntityTracker t, ServerPlayer p, net.minecraft.world.level.chunk.LevelChunk chunk) {
            AABB area = new AABB(chunk.getPos().getMinBlockX(), chunk.getMinBuildHeight(), chunk.getPos().getMinBlockZ(), chunk.getPos().getMaxBlockX() + 1, chunk.getMaxBuildHeight(), chunk.getPos().getMaxBlockZ() + 1);
            for (Entity e : t.level().getEntities((Entity) null, area)) {
                if (e instanceof net.minecraft.world.entity.Leashable leashed && leashed.isLeashed()) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket(e, leashed.getLeashHolder()));
                if (!e.getPassengers().isEmpty()) p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetPassengersPacket(e));
            }
        }
        public static void func_187252_a(LegacyLevelMembers.EntityTracker t, int distance) { t.level().getChunkSource().setViewDistance(distance); }
    }

    public static final class TrackerStatics {
        public static long func_187253_a(double v) { return Mth.lfloor(v * 4096.0D); }
        public static void func_187254_a(Entity e, double x, double y, double z) { e.syncPacketPositionCodec(x, y, z); }
    }

    public static final class OfSaves {
        public static void func_75755_a(LegacyLevelMembers.SaveHandler s, Object info, CompoundTag player) { s.func_75759_a(); }
        public static void func_75761_a(LegacyLevelMembers.SaveHandler s, Object info) { s.func_75759_a(); }
        public static void func_75753_a(LegacyLevelMembers.SaveHandler s, net.minecraft.world.entity.player.Player p) {
            File folder = s.server().getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_DATA_DIR).toFile();
            try {
                folder.mkdirs();
                NbtIo.writeCompressed(p.saveWithoutId(new CompoundTag()), new File(folder, p.getStringUUID() + ".dat").toPath());
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }
        public static CompoundTag func_75752_b(LegacyLevelMembers.SaveHandler s, net.minecraft.world.entity.player.Player p) { return p instanceof ServerPlayer player ? s.server().getPlayerList().load(player).orElse(null) : null; }
        public static Object func_186340_h(LegacyLevelMembers.SaveHandler s) { return s.server().getStructureManager(); }
        public static LegacyLevelMembers.SaveHandler func_75763_a(LegacyLevelMembers.SaveHandler s, Object provider) { return s; }
    }

    public static final class OfServerPlayer {
        public static double field_71131_d(ServerPlayer p) { return p.getChunkTrackingView() instanceof net.minecraft.server.level.ChunkTrackingView.Positioned view ? view.center().getMiddleBlockX() : p.getX(); }
        public static double field_71132_e(ServerPlayer p) { return p.getChunkTrackingView() instanceof net.minecraft.server.level.ChunkTrackingView.Positioned view ? view.center().getMiddleBlockZ() : p.getZ(); }
        /** 読み込んでいるチャンク */
        public static List<ChunkPos> field_71129_f(ServerPlayer p) { List<ChunkPos> result = new ArrayList<>(); p.getChunkTrackingView().forEach(result::add); return result; }
        public static void func_71116_b(ServerPlayer p) { p.initInventoryMenu(); }
        public static void func_71122_b(ServerPlayer p, double y, boolean ground) { p.doCheckFallDamage(0.0D, y, 0.0D, ground); }
        public static void func_71112_a(ServerPlayer p, net.minecraft.world.inventory.AbstractContainerMenu menu, int id, int value) { p.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket(menu.containerId, id, value)); }
        public static void func_71113_k(ServerPlayer p) { p.containerMenu.broadcastChanges(); }
        public static void func_175397_a(ServerPlayer p, String url, String hash) { p.connection.send(new net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket(UUID.nameUUIDFromBytes(url.getBytes(java.nio.charset.StandardCharsets.UTF_8)), url, hash, false, java.util.Optional.empty())); }
        public static void func_152339_d(ServerPlayer p, Entity e) { p.connection.send(new net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket(e.getId())); }
        public static void func_184848_d(ServerPlayer p, Entity e) { p.connection.send(new net.minecraft.network.protocol.game.ClientboundAddEntityPacket(e, 0, e.blockPosition())); }
        public static void func_184847_M(ServerPlayer p) { p.startFallFlying(); }
        public static void func_189103_N(ServerPlayer p) { p.stopFallFlying(); }
        public static Vec3 func_193106_Q(ServerPlayer p) { CompoundTag tag = p.saveWithoutId(new CompoundTag()).getCompound("enteredNetherPosition"); return tag.isEmpty() ? null : new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z")); }
        public static boolean field_71137_h(ServerPlayer p) { return false; }
    }

    public static final class OfPlayHandler {
        private static Connection connection(ServerGamePacketListenerImpl h) { return ((com.portofino.realtrainmodunofficial.mixin.ServerConnectionAccessor) h).rtmu$connection(); }
        /** sendPacket */
        public static void func_147359_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.Packet<?> packet) { if (packet != null) h.send(packet); }
        public static Connection field_147371_a(ServerGamePacketListenerImpl h) { return connection(h); }
        public static Connection func_147362_b(ServerGamePacketListenerImpl h) { return connection(h); }
        public static void func_194028_b(ServerGamePacketListenerImpl h, Component reason) { h.disconnect(reason); }
        public static void func_147360_c(ServerGamePacketListenerImpl h, String reason) { h.disconnect(Component.literal(reason)); }
        public static void func_147350_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.game.ServerboundSwingPacket packet) { h.handleAnimate(packet); }
        public static void func_175086_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.common.ServerboundResourcePackPacket packet) { h.handleResourcePackResponse(packet); }
        public static void func_147353_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.common.ServerboundKeepAlivePacket packet) { h.handleKeepAlive(packet); }
        public static void func_147339_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.common.ServerboundPongPacket packet) { h.handlePong(packet); }
        public static void func_147341_a(ServerGamePacketListenerImpl h, net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket packet) { h.handleCustomCommandSuggestions(packet); }
    }

    public static final class OfLoginHandler {
        public static void func_147322_a(ServerLoginPacketListenerImpl h, String reason) { h.disconnect(Component.literal(reason)); }
        public static void func_147326_c(ServerLoginPacketListenerImpl h) { }
    }

    public static final class SoundStatics {
        public static Object field_187505_a() { return BuiltInRegistries.SOUND_EVENT; }
        public static void func_187504_b() { }
    }

    public static final class SoundListStatics {
        public static SoundEvent field_187673_dD() { return SoundEvents.MUSIC_BIOME_NETHER_WASTES.value(); }
        public static SoundEvent field_193795_eQ() { return SoundEvents.PARROT_AMBIENT; }
        public static SoundEvent field_193802_eX() { return SoundEvents.PARROT_AMBIENT; }
        public static SoundEvent field_193820_fj() { return SoundEvents.PARROT_AMBIENT; }
        public static SoundEvent field_193822_fl() { return SoundEvents.PARROT_IMITATE_ZOMBIE; }
        public static SoundEvent field_187935_hi() { return SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT; }
        public static SoundEvent field_187936_hj() { return SoundEvents.ZOMBIFIED_PIGLIN_ANGRY; }
        public static SoundEvent field_187937_hk() { return SoundEvents.ZOMBIFIED_PIGLIN_DEATH; }
        public static SoundEvent field_187938_hl() { return SoundEvents.ZOMBIFIED_PIGLIN_HURT; }
    }

    public static final class CategoryStatics {
        public static SoundSource func_187950_a(String name) { return Arrays.stream(SoundSource.values()).filter(s -> s.getName().equals(name)).findFirst().orElse(null); }
        public static Set<String> func_187949_b() { Set<String> names = new java.util.LinkedHashSet<>(); for (SoundSource s : SoundSource.values()) names.add(s.getName()); return names; }
    }

    public static final class OfClassMap {
        public static Iterable<?> func_180215_b(ClassInstanceMultiMap<?> m, Class<?> type) { return m.find(type); }
    }

    public static final class JsonStatics {
        public static Object func_193838_a(Gson gson, Reader in, java.lang.reflect.Type type, boolean lenient) { var reader = new com.google.gson.stream.JsonReader(in); reader.setLenient(lenient); return gson.fromJson(reader, type); }
        public static Object func_193837_a(Gson gson, String text, java.lang.reflect.Type type, boolean lenient) { return func_193838_a(gson, new java.io.StringReader(text), type, lenient); }
        public static Object func_193841_a(Gson gson, Reader in, java.lang.reflect.Type type) { return func_193838_a(gson, in, type, false); }
        public static Object func_193840_a(Gson gson, String text, java.lang.reflect.Type type) { return func_193837_a(gson, text, type, false); }
    }

    public static final class HttpStatics {
        public static Object field_180193_a() { return Util.nonCriticalIoPool(); }
        public static String func_76179_a(Map<String, Object> fields) {
            return String.join("&", fields.entrySet().stream().map(e -> e.getKey() + (e.getValue() == null ? "" : "=" + java.net.URLEncoder.encode(e.getValue().toString(), java.nio.charset.StandardCharsets.UTF_8))).toList());
        }
        public static String func_151226_a(java.net.URL url, Map<String, Object> fields, boolean silent, java.net.Proxy proxy) {
            try {
                byte[] body = func_76179_a(fields).getBytes(java.nio.charset.StandardCharsets.UTF_8);
                var connection = (java.net.HttpURLConnection) url.openConnection(proxy == null ? java.net.Proxy.NO_PROXY : proxy);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setDoOutput(true);
                try (var out = connection.getOutputStream()) { out.write(body); }
                try (var in = connection.getInputStream()) { return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8); }
            } catch (IOException e) {
                if (!silent) com.mojang.logging.LogUtils.getLogger().error("Could not post to {}", url, e);
                return "";
            }
        }
        private static java.util.concurrent.CompletableFuture<File> download(File to, String url, int limit, java.net.Proxy proxy) {
            return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                try (var in = java.net.URI.create(url).toURL().openConnection(proxy == null ? java.net.Proxy.NO_PROXY : proxy).getInputStream()) {
                    byte[] data = in.readNBytes(limit > 0 ? limit + 1 : Integer.MAX_VALUE);
                    if (limit > 0 && data.length > limit) throw new IOException("Filesize is bigger than maximum allowed (" + limit + ")");
                    java.nio.file.Files.write(to.toPath(), data);
                    return to;
                } catch (IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            }, Util.nonCriticalIoPool());
        }
        public static Object func_180192_a(File to, String url, Map<String, String> headers, int limit, Object progress, java.net.Proxy proxy) { return download(to, url, limit, proxy); }
        public static void func_151223_a(File to, String url, Object listener, Map<String, String> headers, int limit, Object progress, java.net.Proxy proxy) { download(to, url, limit, proxy); }
    }

    public static final class MathStatics {
        public static int func_154353_e(double v) { return (int) (v >= 0.0D ? v : -v + 1.0D); }
        public static int func_76136_a(Random random, int min, int max) { return min >= max ? min : random.nextInt(max - min + 1) + min; }
        public static float func_151240_a(Random random, float min, float max) { return min >= max ? min : random.nextFloat() * (max - min) + min; }
        public static double func_82716_a(Random random, double min, double max) { return min >= max ? min : random.nextDouble() * (max - min) + min; }
        public static int func_82714_a(String text, int fallback, int min) { return Math.max(min, Mth.getInt(text, fallback)); }
        public static int func_154354_b(int v, int step) { int s = v < 0 ? -step : step; return step == 0 ? 0 : v == 0 ? step : v % s == 0 ? v : v + s - v % s; }
        public static int func_180181_b(int r, int g, int b) { return (r << 8 | g) << 8 | b; }
        public static UUID func_180182_a(Random random) { return new UUID(random.nextLong() & -61441L | 16384L, random.nextLong() & 4611686018427387903L | Long.MIN_VALUE); }
    }

    public static final class StringStatics {
        public static String func_76337_a(int ticks) { int seconds = ticks / 20; return seconds / 60 + (seconds % 60 < 10 ? ":0" : ":") + seconds % 60; }
    }

    public static final class OfBoss {
        public static float func_186738_f(BossEvent b) { return b.getProgress(); }
        public static void func_186735_a(BossEvent b, float v) { b.setProgress(Math.clamp(v, 0.0F, 1.0F)); }
    }

    public static final class OfLock {
        public static String func_180159_b(LockCode c) { return c.key(); }
    }

    public static final class OfCombat {
        private static LivingEntity owner(CombatTracker c) { return ((CombatTrackerAccessor) c).rtmu$mob(); }
        public static LivingEntity func_180135_h(CombatTracker c) { return owner(c); }
        public static LivingEntity func_94550_c(CombatTracker c) { return owner(c).getKillCredit(); }
    }

    /** どこへも送らない統計 */
    static final Object SNOOPER = new jp.ngt.mccompat.util.LegacyUtil.Snooper("rtmu", null, System.currentTimeMillis());

    public static final class OfServer {
        public static Object func_80003_ah(net.minecraft.server.MinecraftServer s) { return SNOOPER; }
    }

    public static final class OfGolem {
        /** getVillage */
        public static Object func_70852_n(net.minecraft.world.entity.animal.IronGolem e) {
            return e.level() instanceof net.minecraft.server.level.ServerLevel level ? jp.ngt.mccompat.world.Village.nearest(level, e.blockPosition(), 32) : null;
        }
    }

    public static final class OfTab {
        /** getTabColumn, isTabInFirstRow, displayAllReleventItems */
        public static int func_78020_k(net.minecraft.world.item.CreativeModeTab t) { return t.column(); }
        public static boolean func_78023_l(net.minecraft.world.item.CreativeModeTab t) { return t.row() == net.minecraft.world.item.CreativeModeTab.Row.TOP; }
        public static void func_78018_a(net.minecraft.world.item.CreativeModeTab t, java.util.List<Object> out) { out.addAll(t.getDisplayItems()); }
    }

    public static final class TabStatics {
        public static Object[] field_78032_a() { return net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.stream().toArray(net.minecraft.world.item.CreativeModeTab[]::new); }
    }

    public static final class OfBlock {
        /** getSubBlocks */
        public static void func_149666_a(net.minecraft.world.level.block.Block b, Object item, Object tab, java.util.List<Object> out) { out.add(new net.minecraft.world.item.ItemStack(b)); }
        public static void func_149666_a(net.minecraft.world.level.block.Block b, Object tab, java.util.List<Object> out) { out.add(new net.minecraft.world.item.ItemStack(b)); }
        /** getCreativeTabToDisplayOn */
        public static Object func_149708_J(net.minecraft.world.level.block.Block b) {
            return net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.stream().filter(tab -> tab.getType() == net.minecraft.world.item.CreativeModeTab.Type.CATEGORY
                && tab.getDisplayItems().stream().anyMatch(stack -> stack.is(b.asItem()))).findFirst().orElse(null);
        }
    }

    public static final class OfStack {
        /** setTranslatableName */
        public static Object func_190924_f(net.minecraft.world.item.ItemStack s, String key) {
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.translatable(key));
            return s;
        }
    }

    public static final class OfLevel {
        /** getPendingBlockUpdates */
        public static java.util.List<?> func_72920_a(net.minecraft.world.level.Level w, net.minecraft.world.level.chunk.LevelChunk chunk, boolean remove) {
            if (!(chunk.getBlockTicks() instanceof net.minecraft.world.ticks.LevelChunkTicks<net.minecraft.world.level.block.Block> ticks)) return null;
            java.util.List<?> all = ticks.getAll().toList();
            if (remove) ticks.removeIf(tick -> true);
            return all.isEmpty() ? null : all;
        }
        public static java.util.List<?> func_175712_a(net.minecraft.world.level.Level w, net.minecraft.world.level.levelgen.structure.BoundingBox box, boolean remove) {
            java.util.List<Object> out = new java.util.ArrayList<>();
            for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
                for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                    if (!(w.getChunk(x, z).getBlockTicks() instanceof net.minecraft.world.ticks.LevelChunkTicks<net.minecraft.world.level.block.Block> ticks)) continue;
                    ticks.getAll().filter(tick -> box.isInside(tick.pos())).forEach(out::add);
                    if (remove) ticks.removeIf(tick -> box.isInside(tick.pos()));
                }
            }
            return out.isEmpty() ? null : out;
        }
    }

    public static final class OfBeaconMenu {
        public static Object func_180611_e(BeaconMenu m) { return m.getSlot(0).container; }
        public static Object func_148327_e(BeaconMenu m) { return m.getSlot(0).container; }
    }

    public static final class OfMerchantMenu {
        public static Object func_75174_d(MerchantMenu m) { return m.getSlot(0).container; }
    }

    private static <T> T json(com.mojang.serialization.Codec<T> codec, com.google.gson.JsonElement json) { return codec.parse(net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE, LegacyMobMembers.registries()), json).getOrThrow(); }

    public static final class OfShaped {
        public static ShapedRecipe func_92100_c(ShapedRecipe r) { return r; }
    }

    public static final class ShapedStatics {
        public static ShapedRecipe func_193362_a(JsonObject json) { return json(net.minecraft.world.item.crafting.RecipeSerializer.SHAPED_RECIPE.codec().codec(), json); }
        public static Ingredient func_193361_a(com.google.gson.JsonElement json) { return json(Ingredient.CODEC, json); }
        /** 1.12.2 の書き方 (item, data, count) */
        public static ItemStack func_192405_a(JsonObject json, boolean count) {
            return jp.ngt.mccompat.LegacyItemForms.stack(jp.ngt.mccompat.LegacyItemForms.item(GsonHelper.getAsString(json, "item")), count ? GsonHelper.getAsInt(json, "count", 1) : 1, GsonHelper.getAsInt(json, "data", 0));
        }
    }

    public static final class ShapelessStatics {
        public static ShapelessRecipe func_193363_a(JsonObject json) { return json(net.minecraft.world.item.crafting.RecipeSerializer.SHAPELESS_RECIPE.codec().codec(), json); }
    }

    public static final class OfChunkPos {
        public static double func_185327_a(ChunkPos p, Entity e) { double dx = p.x * 16 + 8 - e.getX(), dz = p.z * 16 + 8 - e.getZ(); return dx * dx + dz * dz; }
    }

    public static final class OfSpawnData {
        public static CompoundTag func_185278_a(SpawnData d) { return (CompoundTag) SpawnData.CODEC.encodeStart(NbtOps.INSTANCE, d).getOrThrow(); }
        public static CompoundTag func_185277_b(SpawnData d) { return d.entityToSpawn(); }
    }

    public static final class SpawnerStatics {
        /** 1 回ぶんの湧き */
        public static int func_77192_a(ServerLevel w, boolean hostile, boolean peaceful, boolean animals) {
            int before = w.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.Mob.class), e -> true).size();
            for (ServerPlayer p : w.players()) for (net.minecraft.world.entity.MobCategory c : net.minecraft.world.entity.MobCategory.values()) {
                if (c == net.minecraft.world.entity.MobCategory.MISC || (c.isFriendly() ? !peaceful : !hostile) || c.isPersistent() && !animals) continue;
                net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(c, w, p.blockPosition().offset(w.random.nextInt(97) - 48, 0, w.random.nextInt(97) - 48));
            }
            return w.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.Mob.class), e -> true).size() - before;
        }
    }

    public static final class StateStatics {
        public static String func_185919_a(Block block, Property<?> property) { return property.getName(); }
    }

    public static final class OfPathType {
        public static float func_186289_a(PathType t) { return t.getMalus(); }
    }

    public static final class OfNode {
        public static float field_186284_j(Node n) { return n.walkedDistance; }
        public static void field_186284_j(Node n, float v) { n.walkedDistance = v; }
        public static float field_186285_k(Node n) { return n.costMalus; }
        public static void field_186285_k(Node n, float v) { n.costMalus = v; }
        public static float func_186281_c(Node n, Node to) { return n.distanceManhattan(to); }
    }

    public static final class OfPath {
        public static void func_75871_b(Path p, int length) { p.truncateNodes(length); }
        public static Node[] func_189966_g(Path p) { return p.debugData() == null ? new Node[0] : p.debugData().openSet(); }
        public static Node[] func_189965_h(Path p) { return p.debugData() == null ? new Node[0] : p.debugData().closedSet(); }
        public static boolean func_75880_b(Path p, Vec3 to) { Node end = p.getEndNode(); return end != null && end.x == (int) to.x && end.z == (int) to.z; }
    }

    public static final class OfBox {
        public static boolean func_186660_b(AABB b, Vec3 v) { return v.y >= b.minY && v.y <= b.maxY && v.z >= b.minZ && v.z <= b.maxZ; }
        public static boolean func_186667_c(AABB b, Vec3 v) { return v.x >= b.minX && v.x <= b.maxX && v.z >= b.minZ && v.z <= b.maxZ; }
        public static boolean func_186669_d(AABB b, Vec3 v) { return v.x >= b.minX && v.x <= b.maxX && v.y >= b.minY && v.y <= b.maxY; }
    }

    public static final class OfVector {
        private static Vec3 cut(Vec3 from, Vec3 to, double length, double start, double at) { double t = (at - start) / length; return length * length < 1.0E-7D || t < 0.0D || t > 1.0D ? null : from.lerp(to, t); }
        public static Vec3 func_72429_b(Vec3 v, Vec3 to, double x) { return cut(v, to, to.x - v.x, v.x, x); }
        public static Vec3 func_72435_c(Vec3 v, Vec3 to, double y) { return cut(v, to, to.y - v.y, v.y, y); }
        public static Vec3 func_72434_d(Vec3 v, Vec3 to, double z) { return cut(v, to, to.z - v.z, v.z, z); }
    }

    public static final class OfObjective {
        public static void func_96681_a(Objective o, String name) { o.setDisplayName(Component.literal(name)); }
        public static ObjectiveCriteria.RenderType func_178766_e(Objective o) { return o.getRenderType(); }
        public static void func_178767_a(Objective o, ObjectiveCriteria.RenderType type) { o.setRenderType(type); }
    }

    public static final class OfTeam {
        public static String func_142053_d(Team t, String name) { return TeamStatics.func_96667_a(t, name); }
    }

    public static final class OfPlayerTeam {
        public static String func_96668_e(PlayerTeam t) { return text(t.getPlayerPrefix()); }
        public static void func_96666_b(PlayerTeam t, String v) { t.setPlayerPrefix(Component.literal(v)); }
        public static String func_96663_f(PlayerTeam t) { return text(t.getPlayerSuffix()); }
        public static void func_96662_c(PlayerTeam t, String v) { t.setPlayerSuffix(Component.literal(v)); }
    }

    public static final class TeamStatics {
        public static String func_96667_a(Team t, String name) { return t instanceof PlayerTeam team ? text(team.getPlayerPrefix()) + name + text(team.getPlayerSuffix()) : name; }
    }

    public static final class OfScoreboard {
        private static ScoreHolder holder(String name) { return ScoreHolder.forNameOnly(name); }
        private static Collection<ScoreCompat> of(Scoreboard s, Objective o) { return s.listPlayerScores(o).stream().sorted(java.util.Comparator.comparingInt(PlayerScoreEntry::value)).map(e -> new ScoreCompat(s, o, e.owner())).toList(); }
        private static void resend(Scoreboard s, Objective o) { if (s instanceof ServerScoreboard server) server.onObjectiveChanged(o); }
        public static Objective func_96535_a(Scoreboard s, String name, ObjectiveCriteria criteria) { return s.addObjective(name, criteria, Component.literal(name), criteria.getDefaultRenderType(), false, null); }
        public static Collection<Objective> func_96520_a(Scoreboard s, ObjectiveCriteria criteria) { return s.getObjectives().stream().filter(o -> o.getCriteria() == criteria).toList(); }
        public static boolean func_178819_b(Scoreboard s, String name, Objective o) { return s.getPlayerScoreInfo(holder(name), o) != null; }
        public static ScoreCompat func_96529_a(Scoreboard s, String name, Objective o) { s.getOrCreatePlayerScore(holder(name), o, true); return new ScoreCompat(s, o, name); }
        public static Collection<ScoreCompat> func_96534_i(Scoreboard s, Objective o) { return of(s, o); }
        public static void func_178822_d(Scoreboard s, String name, Objective o) { if (o == null) s.resetAllPlayerScores(holder(name)); else s.resetSinglePlayerScore(holder(name), o); }
        public static void func_96515_c(Scoreboard s, String name) { s.resetAllPlayerScores(holder(name)); }
        public static Collection<ScoreCompat> func_96528_e(Scoreboard s) { List<ScoreCompat> all = new ArrayList<>(); s.getObjectives().forEach(o -> all.addAll(of(s, o))); return all; }
        public static Map<Objective, ScoreCompat> func_96510_d(Scoreboard s, String name) { Map<Objective, ScoreCompat> result = new HashMap<>(); s.listPlayerScores(holder(name)).keySet().forEach(o -> result.put(o, new ScoreCompat(s, o, name))); return result; }
        public static void func_96530_a(Scoreboard s, int slot, Objective o) { DisplaySlot found = ScoreboardStatics.slot(slot); if (found != null) s.setDisplayObjective(found, o); }
        public static Objective func_96539_a(Scoreboard s, int slot) { DisplaySlot found = ScoreboardStatics.slot(slot); return found == null ? null : s.getDisplayObjective(found); }
        public static boolean func_151392_a(Scoreboard s, String player, String team) { PlayerTeam found = s.getPlayerTeam(team); return found != null && s.addPlayerToTeam(player, found); }
        public static void func_96532_b(Scoreboard s, Objective o) { resend(s, o); }
        public static void func_96536_a(Scoreboard s, ScoreCompat score) { resend(s, score.objective()); }
        public static void func_96516_a(Scoreboard s, String name) { s.listPlayerScores(holder(name)).keySet().forEach(o -> resend(s, o)); }
        public static void func_178820_a(Scoreboard s, String name, Objective o) { resend(s, o); }
        public static void func_96547_a(Scoreboard s, Object data) { }
    }

    public static final class ScoreboardStatics {
        /** 0 一覧、1 横、2 名前の下、3〜 横 (チームの色) */
        static DisplaySlot slot(int id) { return id == 0 ? DisplaySlot.LIST : id == 1 ? DisplaySlot.SIDEBAR : id == 2 ? DisplaySlot.BELOW_NAME : id >= 3 && id < 19 ? DisplaySlot.teamColorToSlot(ChatFormatting.getById(id - 3)) : null; }
        public static String func_96517_b(int id) { return id == 0 ? "list" : id == 1 ? "sidebar" : id == 2 ? "belowName" : id >= 3 && id < 19 ? "sidebar.team." + ChatFormatting.getById(id - 3).getName() : null; }
        public static int func_96537_j(String name) { for (int i = 0; i < 19; i++) if (name.equalsIgnoreCase(func_96517_b(i))) return i; return -1; }
        public static String[] func_178821_h() { String[] names = new String[19]; Arrays.setAll(names, ScoreboardStatics::func_96517_b); return names; }
    }

    public static final class OfCriteria {
        public static int func_96635_a(ObjectiveCriteria c, List<?> players) { return 0; }
    }

    public static final class CriteriaStatics {
        public static Map<String, ObjectiveCriteria> field_96643_a() { Map<String, ObjectiveCriteria> all = new TreeMap<>(); ObjectiveCriteria.getCustomCriteriaNames().forEach(name -> all.put(name, ObjectiveCriteria.byName(name).orElseThrow())); return all; }
        public static ObjectiveCriteria[] field_178792_h() { return ObjectiveCriteria.TEAM_KILL; }
        public static ObjectiveCriteria[] field_178793_i() { return ObjectiveCriteria.KILLED_BY_TEAM; }
    }

    public static final class OfIds {
        public static boolean func_148744_b(IdMapper<?> m, int id) { return m.byId(id) != null; }
    }

    /** 旧 ChunkPosition */
    public static final class OfChunkPosition {
        public static int field_151329_a(BlockPos p) { return p.getX(); }
        public static int field_151327_b(BlockPos p) { return p.getY(); }
        public static int field_151328_c(BlockPos p) { return p.getZ(); }
    }

    public static final class OfCoordinates {
        public static float func_82371_e(ChunkCoordinates c, ChunkCoordinates to) { return c.getDistanceSquared(to.posX, to.posY, to.posZ); }
    }

    public static final class ConverterStatics {
        /** 名前から UUID */
        public static String func_152719_a(String name) { var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); var found = server == null ? java.util.Optional.<GameProfile>empty() : server.getProfileCache().get(name); return found.map(p -> p.getId().toString()).orElse(name); }
    }

    public static final class OfTileBlock {
        /** createNewTileEntity */
        public static Object func_149915_a(net.minecraft.world.level.block.EntityBlock b, Object world, int meta) {
            return b.newBlockEntity(BlockPos.ZERO, jp.ngt.mccompat.init.Blocks.stateFor((net.minecraft.world.level.block.Block) b, meta));
        }
    }

    public static final class LogStatics {
        /** BlockOldLog の種類 */
        public static String[] field_150168_M() { return new String[]{"oak", "spruce", "birch", "jungle"}; }
    }

    public static final class OfBlockMatcher {
        /** where */
        public static Object func_177637_a(net.minecraft.world.level.block.state.predicate.BlockStatePredicate p, net.minecraft.world.level.block.state.properties.Property<?> property, java.util.function.Predicate<Object> test) {
            return p.where(property, test);
        }
    }

    public static final class OfSavedData {
        /** writeToNBT */
        public static void func_76187_b(net.minecraft.world.level.saveddata.SavedData d, net.minecraft.nbt.CompoundTag tag) { d.save(tag, LegacyMobMembers.registries()); }
    }

    public static final class OfCommandLogic {
        public static void func_145758_a(net.minecraft.world.level.BaseCommandBlock b, net.minecraft.nbt.CompoundTag tag) { b.save(tag, LegacyMobMembers.registries()); }
    }

    public static final class OfClientSettings {
        /** handleClientSettings */
        public static void func_147100_a(net.minecraft.server.level.ServerPlayer p, net.minecraft.network.protocol.common.ServerboundClientInformationPacket packet) { p.updateOptions(packet.information()); }
    }

    public static final class ChatTypeStatics {
        /** byId: 0 会話, 1 知らせ, 2 下の文字 */
        public static Object func_192582_a(int id) {
            var types = LegacyMobMembers.registries().registryOrThrow(net.minecraft.core.registries.Registries.CHAT_TYPE);
            return types.get(id == 1 ? net.minecraft.network.chat.ChatType.SAY_COMMAND : id == 2 ? net.minecraft.network.chat.ChatType.EMOTE_COMMAND : net.minecraft.network.chat.ChatType.CHAT);
        }
    }
}
