package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.datafixers.util.Pair;
import com.portofino.realtrainmodunofficial.mixin.CombatTrackerAccessor;
import com.portofino.realtrainmodunofficial.script.ScoreCompat;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import jp.ngt.mccompat.EnumParticleTypes;
import jp.ngt.mccompat.LegacySounds;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.RecipeBookSettings;
import net.minecraft.stats.Stat;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.lang.reflect.Array;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

/** 旧パケット。new で今のパケットを作る */
@SuppressWarnings("unused")
public final class LegacyPackets {
    private static final String SERVER = "net.minecraft.network.play.server.", CLIENT = "net.minecraft.network.play.client.";

    public enum TitleType { TITLE, SUBTITLE, ACTIONBAR, TIMES, CLEAR, RESET }
    public enum BorderAction { SET_SIZE, LERP_SIZE, SET_CENTER, INITIALIZE, SET_WARNING_TIME, SET_WARNING_BLOCKS }
    public enum BossAction { ADD, REMOVE, UPDATE_PCT, UPDATE_NAME, UPDATE_STYLE, UPDATE_PROPERTIES }
    public enum CombatEvent { ENTER_COMBAT, END_COMBAT, ENTITY_DIED }
    public enum ScoreAction { CHANGE, REMOVE }
    public enum ListAction { ADD_PLAYER, UPDATE_GAME_MODE, UPDATE_LATENCY, UPDATE_DISPLAY_NAME, REMOVE_PLAYER }
    public enum RecipeInfo { SHOWN, SETTINGS }
    public enum UseAction { INTERACT, ATTACK, INTERACT_AT }
    public enum StatusAction { PERFORM_RESPAWN, REQUEST_STATS, OPEN_INVENTORY_ACHIEVEMENT }
    public enum MoveAction { START_SNEAKING, STOP_SNEAKING, STOP_SLEEPING, START_SPRINTING, STOP_SPRINTING, START_RIDING_JUMP, STOP_RIDING_JUMP, OPEN_INVENTORY, START_FALL_FLYING }
    public enum DigAction { START_DESTROY_BLOCK, ABORT_DESTROY_BLOCK, STOP_DESTROY_BLOCK, DROP_ALL_ITEMS, DROP_ITEM, RELEASE_USE_ITEM, SWAP_HELD_ITEMS }
    public enum PosFlag { X, Y, Z, Y_ROT, X_ROT }

    private LegacyPackets() {
    }

    /** 中の型。無ければ null */
    static Class<?> nested(String name) {
        if (!name.startsWith("net.minecraft.network.play.")) return null;
        return switch (name.substring(name.lastIndexOf('.') + 1)) {
            case "SPacketTitle$Type" -> TitleType.class;
            case "SPacketWorldBorder$Action" -> BorderAction.class;
            case "SPacketUpdateBossInfo$Operation" -> BossAction.class;
            case "SPacketCombatEvent$Event" -> CombatEvent.class;
            case "SPacketUpdateScore$Action" -> ScoreAction.class;
            case "SPacketPlayerListItem$Action" -> ListAction.class;
            case "SPacketRecipeBook$State" -> ClientboundRecipePacket.State.class;
            case "SPacketPlayerPosLook$EnumFlags" -> PosFlag.class;
            case "SPacketPlayerListItem$AddPlayerData" -> ClientboundPlayerInfoUpdatePacket.Entry.class;
            case "SPacketMultiBlockChange$BlockUpdateData" -> ClientboundBlockUpdatePacket.class;
            case "S20PacketEntityProperties$Snapshot", "SPacketEntityProperties$Snapshot" -> ClientboundUpdateAttributesPacket.AttributeSnapshot.class;
            case "CPacketRecipeInfo$Purpose" -> RecipeInfo.class;
            case "C02PacketUseEntity$Action", "CPacketUseEntity$Action" -> UseAction.class;
            case "C16PacketClientStatus$EnumState", "CPacketClientStatus$State" -> StatusAction.class;
            case "CPacketEntityAction$Action" -> MoveAction.class;
            case "CPacketPlayerDigging$Action" -> DigAction.class;
            case "CPacketResourcePackStatus$Action" -> ServerboundResourcePackPacket.Action.class;
            case "CPacketSeenAdvancements$Action" -> ServerboundSeenAdvancementsPacket.Action.class;
            default -> null;
        };
    }

    /** 引数。旧版の型を今の型にして取り出す */
    private record Args(Object[] values) {
        int size() { return this.values.length; }
        boolean has(int n) { return n < this.values.length && this.values[n] != null; }
        boolean number(int n) { return this.has(n) && this.values[n] instanceof Number; }
        boolean is(int n, Class<?> type) { return this.has(n) && (type.isInstance(this.values[n]) || type.isInstance(LegacyValues.unwrap(this.values[n]))); }
        <T> T get(int n, Class<T> type) {
            Object value = n < this.values.length ? LegacyValues.convert(this.values[n], type) : null;
            if (value == LegacyValues.FAILED) throw new IllegalArgumentException("argument " + n + ": " + this.values[n]);
            return type.cast(value);
        }
        double d(int n) { return ((Number) this.values[n]).doubleValue(); }
        float f(int n) { return (float) this.d(n); }
        int i(int n) { return (int) Math.floor(this.d(n)); }
        byte b(int n) { return (byte) this.i(n); }
        boolean flag(int n) { return n < this.values.length && Boolean.TRUE.equals(this.values[n]); }
        String text(int n) { return String.valueOf(this.values[n]); }
        Entity entity(int n) { return this.get(n, Entity.class); }
        Component chat(int n) { Component text = this.get(n, Component.class); return text == null ? Component.empty() : text; }
        ItemStack stack(int n) { ItemStack stack = this.get(n, ItemStack.class); return stack == null ? ItemStack.EMPTY : stack; }
        /** BlockPos か x, y, z */
        BlockPos pos(int n) { return this.number(n) ? new BlockPos(this.i(n), this.i(n + 1), this.i(n + 2)) : this.get(n, BlockPos.class); }
        /** 座標の次の番号 */
        int after(int n) { return n + (this.number(n) ? 3 : 1); }
        Direction side(int n) { return this.number(n) ? Direction.from3DDataValue(this.i(n)) : this.get(n, Direction.class); }
        InteractionHand hand(int n) { return this.has(n) ? this.get(n, InteractionHand.class) : InteractionHand.MAIN_HAND; }
        /** 配列・一覧 */
        List<Object> list(int n) {
            Object value = this.has(n) ? this.values[n] : List.of();
            List<Object> result = new ArrayList<>();
            if (value instanceof ScriptObjectMirror mirror && mirror.isArray()) result.addAll(mirror.values());
            else if (value instanceof Iterable<?> items) items.forEach(result::add);
            else if (value.getClass().isArray()) for (int i = 0; i < Array.getLength(value); i++) result.add(Array.get(value, i));
            else result.add(value);
            result.replaceAll(each -> each == null ? null : LegacyValues.unwrap(each));
            return result;
        }
        byte[] bytes(int n) {
            List<Object> list = this.list(n);
            byte[] result = new byte[list.size()];
            for (int i = 0; i < result.length; i++) result[i] = ((Number) list.get(i)).byteValue();
            return result;
        }
    }

    /** 受け取り側の登録先 */
    public interface Sink {
        void add(String name, Class<?> type, Function<Object[], Object> factory);
    }

    public static void register(Sink sink) {
        Registrar out = (type, make, names) -> {
            for (String name : names.split(" ")) sink.add((name.matches("C[0-9P].*") ? CLIENT : SERVER) + name, type, arguments -> make.apply(new Args(arguments)));
        };
        toClient(out);
        entities(out);
        toServer(out);
    }

    private interface Registrar {
        void add(Class<?> type, Function<Args, Object> make, String names);
    }

    private static void toClient(Registrar out) {
        out.add(ClientboundKeepAlivePacket.class, a -> new ClientboundKeepAlivePacket((long) a.d(0)), "S00PacketKeepAlive SPacketKeepAlive");
        out.add(ClientboundLoginPacket.class, a -> null, "S01PacketJoinGame SPacketJoinGame");
        out.add(ClientboundSystemChatPacket.class, a -> new ClientboundSystemChatPacket(a.chat(0), a.has(1) && "GAME_INFO".equals(a.text(1))), "S02PacketChat SPacketChat");
        out.add(ClientboundSetTimePacket.class, a -> new ClientboundSetTimePacket((long) a.d(0), (long) a.d(1), a.flag(2)), "S03PacketTimeUpdate SPacketTimeUpdate");
        out.add(ClientboundSetDefaultSpawnPositionPacket.class, a -> new ClientboundSetDefaultSpawnPositionPacket(a.pos(0), 0.0F), "S05PacketSpawnPosition SPacketSpawnPosition");
        out.add(ClientboundSetHealthPacket.class, a -> new ClientboundSetHealthPacket(a.f(0), a.i(1), a.f(2)), "S06PacketUpdateHealth SPacketUpdateHealth");
        out.add(ClientboundRespawnPacket.class, a -> respawn(a.i(0), a.get(a.size() - 1, GameType.class)), "S07PacketRespawn SPacketRespawn");
        // 1.7.10 の y は目の高さ
        out.add(ClientboundPlayerPositionPacket.class, a -> new ClientboundPlayerPositionPacket(a.d(0), a.d(1) - 1.62D, a.d(2), a.f(3), a.f(4), Set.of(), 0), "S08PacketPlayerPosLook");
        out.add(ClientboundPlayerPositionPacket.class, a -> {
            Set<RelativeMovement> relative = EnumSet.noneOf(RelativeMovement.class);
            a.list(5).forEach(flag -> relative.add(RelativeMovement.valueOf(String.valueOf(flag))));
            return new ClientboundPlayerPositionPacket(a.d(0), a.d(1), a.d(2), a.f(3), a.f(4), relative, a.size() > 6 ? a.i(6) : 0);
        }, "SPacketPlayerPosLook");
        out.add(ClientboundSetCarriedItemPacket.class, a -> new ClientboundSetCarriedItemPacket(a.i(0)), "S09PacketHeldItemChange SPacketHeldItemChange");
        out.add(ClientboundSetExperiencePacket.class, a -> new ClientboundSetExperiencePacket(a.f(0), a.i(1), a.i(2)), "S1FPacketSetExperience SPacketSetExperience");
        out.add(ClientboundLevelChunkWithLightPacket.class, a -> chunk(a.get(0, LevelChunk.class)), "S21PacketChunkData SPacketChunkData");
        out.add(ClientboundBundlePacket.class, a -> new ClientboundBundlePacket(a.list(0).stream().<Packet<? super ClientGamePacketListener>>map(each -> chunk((LevelChunk) each)).toList()), "S26PacketMapChunkBulk");
        out.add(ClientboundSectionBlocksUpdatePacket.class, LegacyPackets::blocks, "S22PacketMultiBlockChange SPacketMultiBlockChange");
        out.add(ClientboundBlockUpdatePacket.class, a -> a.number(0) ? new ClientboundBlockUpdatePacket(a.get(3, Level.class), a.pos(0)) : new ClientboundBlockUpdatePacket(a.get(0, Level.class), a.pos(1)), "S23PacketBlockChange SPacketBlockChange");
        out.add(ClientboundBlockEventPacket.class, a -> { int n = a.after(0); return new ClientboundBlockEventPacket(a.pos(0), a.get(n, Block.class), a.i(n + 1), a.i(n + 2)); }, "S24PacketBlockAction SPacketBlockAction");
        out.add(ClientboundBlockDestructionPacket.class, a -> new ClientboundBlockDestructionPacket(a.i(0), a.pos(1), a.i(a.after(1))), "S25PacketBlockBreakAnim SPacketBlockBreakAnim");
        out.add(ClientboundExplodePacket.class, a -> new ClientboundExplodePacket(a.d(0), a.d(1), a.d(2), a.f(3), a.list(4).stream().map(each -> (BlockPos) LegacyValues.convert(each, BlockPos.class)).toList(), a.get(5, Vec3.class),
            Explosion.BlockInteraction.DESTROY, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE), "S27PacketExplosion SPacketExplosion");
        out.add(ClientboundLevelEventPacket.class, a -> LegacyEvents.old(a.i(0), a.i(4)).packet(a.pos(1), a.flag(5)), "S28PacketEffect");
        out.add(ClientboundLevelEventPacket.class, a -> LegacyEvents.of(a.i(0), a.i(2)).packet(a.pos(1), a.flag(3)), "SPacketEffect");
        out.add(ClientboundSoundPacket.class, a -> sound(a, 0, SoundSource.MASTER, 1), "S29PacketSoundEffect");
        out.add(ClientboundSoundPacket.class, a -> sound(a, 0, a.get(1, SoundSource.class), 2), "SPacketSoundEffect SPacketCustomSound");
        out.add(ClientboundLevelParticlesPacket.class, a -> particles(EnumParticleTypes.particleByLegacyName(a.text(0)), true, a, 1), "S2APacketParticles");
        out.add(ClientboundLevelParticlesPacket.class, a -> particles(a.get(0, EnumParticleTypes.class).particle, a.flag(1), a, 2), "SPacketParticles");
        out.add(ClientboundGameEventPacket.class, a -> new ClientboundGameEventPacket(state(a.i(0)), a.f(1)), "S2BPacketChangeGameState SPacketChangeGameState");
        out.add(ClientboundOpenScreenPacket.class, a -> window(a.i(0), a.values[1], a.chat(2), a.i(3), a.size() < 5 ? 0 : a.i(a.size() - 1)), "S2DPacketOpenWindow SPacketOpenWindow");
        out.add(ClientboundContainerClosePacket.class, a -> new ClientboundContainerClosePacket(a.i(0)), "S2EPacketCloseWindow SPacketCloseWindow");
        out.add(ClientboundContainerSetSlotPacket.class, a -> new ClientboundContainerSetSlotPacket(a.i(0), 0, a.i(1), a.stack(2)), "S2FPacketSetSlot SPacketSetSlot");
        out.add(ClientboundContainerSetContentPacket.class, a -> {
            NonNullList<ItemStack> items = NonNullList.create();
            a.list(1).forEach(each -> items.add(each instanceof ItemStack stack ? stack : ItemStack.EMPTY));
            return new ClientboundContainerSetContentPacket(a.i(0), 0, items, ItemStack.EMPTY);
        }, "S30PacketWindowItems SPacketWindowItems");
        out.add(ClientboundContainerSetDataPacket.class, a -> new ClientboundContainerSetDataPacket(a.i(0), a.i(1), a.i(2)), "S31PacketWindowProperty SPacketWindowProperty");
        out.add(ClientboundPingPacket.class, a -> new ClientboundPingPacket(a.i(1)), "S32PacketConfirmTransaction SPacketConfirmTransaction");
        out.add(ClientboundBlockEntityDataPacket.class, a -> sign(a.pos(0), a.list(a.after(0))), "S33PacketUpdateSign");
        out.add(ClientboundMapItemDataPacket.class, LegacyPackets::map, "S34PacketMaps SPacketMaps");
        out.add(ClientboundBlockEntityDataPacket.class, a -> { int n = a.after(0); return tile(a.pos(0), a.i(n), a.get(n + 1, CompoundTag.class)); }, "S35PacketUpdateTileEntity SPacketUpdateTileEntity");
        out.add(ClientboundOpenSignEditorPacket.class, a -> new ClientboundOpenSignEditorPacket(a.pos(0), true), "S36PacketSignEditorOpen SPacketSignEditorOpen");
        out.add(ClientboundAwardStatsPacket.class, a -> {
            Object2IntOpenHashMap<Stat<?>> stats = new Object2IntOpenHashMap<>();
            ((Map<?, ?>) a.values[0]).forEach((stat, count) -> stats.put((Stat<?>) stat, ((Number) count).intValue()));
            return new ClientboundAwardStatsPacket(stats);
        }, "S37PacketStatistics SPacketStatistics");
        out.add(ClientboundPlayerInfoUpdatePacket.class, a -> listed(a.text(0), a.flag(1), a.i(2)), "S38PacketPlayerListItem");
        out.add(ClientboundPlayerInfoUpdatePacket.class, LegacyPackets::listed, "SPacketPlayerListItem");
        out.add(ClientboundPlayerAbilitiesPacket.class, a -> new ClientboundPlayerAbilitiesPacket(a.get(0, Abilities.class)), "S39PacketPlayerAbilities SPacketPlayerAbilities");
        out.add(ClientboundCommandSuggestionsPacket.class, a -> new ClientboundCommandSuggestionsPacket(0, 0, 0, a.list(0).stream().map(each -> new ClientboundCommandSuggestionsPacket.Entry(String.valueOf(each), Optional.empty())).toList()), "S3APacketTabComplete SPacketTabComplete");
        out.add(ClientboundSetObjectivePacket.class, a -> new ClientboundSetObjectivePacket(a.get(0, Objective.class), a.i(1)), "S3BPacketScoreboardObjective SPacketScoreboardObjective");
        out.add(ClientboundSetScorePacket.class, a -> a.values[0] instanceof ScoreCompat score && !(a.number(1) && a.i(1) == 1)
            ? new ClientboundSetScorePacket(score.name(), score.objective().getName(), score.func_96652_c(), Optional.empty(), Optional.empty())
            : new ClientboundResetScorePacket(a.values[0] instanceof ScoreCompat score ? score.name() : a.text(0), a.has(1) && !a.number(1) ? a.get(1, Objective.class).getName() : null), "S3CPacketUpdateScore SPacketUpdateScore");
        out.add(ClientboundSetDisplayObjectivePacket.class, a -> new ClientboundSetDisplayObjectivePacket(DisplaySlot.BY_ID.apply(a.i(0)), a.get(1, Objective.class)), "S3DPacketDisplayScoreboard SPacketDisplayObjective");
        out.add(ClientboundSetPlayerTeamPacket.class, LegacyPackets::team, "S3EPacketTeams SPacketTeams");
        // 今の受け手があるのは brand だけ
        out.add(ClientboundCustomPayloadPacket.class, a -> a.text(0).equals("MC|Brand") ? new ClientboundCustomPayloadPacket(new BrandPayload("rtmu")) : null, "S3FPacketCustomPayload SPacketCustomPayload");
        out.add(ClientboundDisconnectPacket.class, a -> new ClientboundDisconnectPacket(a.chat(0)), "S40PacketDisconnect SPacketDisconnect");
        out.add(ClientboundChangeDifficultyPacket.class, a -> new ClientboundChangeDifficultyPacket(a.get(0, Difficulty.class), a.flag(1)), "S41PacketServerDifficulty SPacketServerDifficulty");

        out.add(ClientboundCooldownPacket.class, a -> new ClientboundCooldownPacket(a.get(0, Item.class), a.i(1)), "SPacketCooldown");
        out.add(ClientboundSetTitleTextPacket.class, LegacyPackets::title, "SPacketTitle");
        out.add(ClientboundTabListPacket.class, a -> new ClientboundTabListPacket(a.chat(0), a.chat(1)), "SPacketPlayerListHeaderFooter");
        out.add(ClientboundForgetLevelChunkPacket.class, a -> new ClientboundForgetLevelChunkPacket(new net.minecraft.world.level.ChunkPos(a.i(0), a.i(1))), "SPacketUnloadChunk");
        out.add(ClientboundSelectAdvancementsTabPacket.class, a -> new ClientboundSelectAdvancementsTabPacket(a.get(0, ResourceLocation.class)), "SPacketSelectAdvancementsTab");
        out.add(ClientboundInitializeBorderPacket.class, a -> border(a.get(0, WorldBorder.class), a.get(1, BorderAction.class)), "SPacketWorldBorder");
        out.add(ClientboundBossEventPacket.class, a -> boss(a.get(0, BossAction.class), a.get(1, BossEvent.class)), "SPacketUpdateBossInfo");
        out.add(ClientboundPlayerCombatKillPacket.class, a -> combat(a.get(0, CombatTracker.class), a.get(1, CombatEvent.class)), "SPacketCombatEvent");
        out.add(ClientboundResourcePackPushPacket.class, a -> new ClientboundResourcePackPushPacket(UUID.nameUUIDFromBytes(a.text(0).getBytes(java.nio.charset.StandardCharsets.UTF_8)), a.text(0), a.text(1), false, Optional.empty()), "SPacketResourcePackSend");
        out.add(ClientboundPlaceGhostRecipePacket.class, a -> new ClientboundPlaceGhostRecipePacket(a.i(0), recipe(a.values[1])), "SPacketPlaceGhostRecipe");
        out.add(ClientboundRecipePacket.class, a -> {
            RecipeBookSettings settings = new RecipeBookSettings();
            settings.setOpen(net.minecraft.world.inventory.RecipeBookType.CRAFTING, a.flag(3));
            settings.setFiltering(net.minecraft.world.inventory.RecipeBookType.CRAFTING, a.flag(4));
            return new ClientboundRecipePacket(a.get(0, ClientboundRecipePacket.State.class), a.list(1).stream().map(each -> recipe(each).id()).toList(), a.list(2).stream().map(each -> recipe(each).id()).toList(), settings);
        }, "SPacketRecipeBook");
        out.add(ClientboundUpdateAdvancementsPacket.class, a -> new ClientboundUpdateAdvancementsPacket(a.flag(0), a.list(1).stream().map(AdvancementHolder.class::cast).toList(),
            a.list(2).stream().map(ResourceLocation.class::cast).collect(java.util.stream.Collectors.toSet()), progress(a.values[3])), "SPacketAdvancementInfo");
    }

    private static void entities(Registrar out) {
        out.add(ClientboundSetEquipmentPacket.class, a -> {
            EquipmentSlot slot = a.number(1) ? new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}[a.i(1)] : a.get(1, EquipmentSlot.class);
            return new ClientboundSetEquipmentPacket(a.i(0), List.of(Pair.of(slot, a.stack(2))));
        }, "S04PacketEntityEquipment SPacketEntityEquipment");
        // 寝る姿勢と枕の位置 (データ番号 6 と 14)
        out.add(ClientboundSetEntityDataPacket.class, a -> new ClientboundSetEntityDataPacket(a.entity(0).getId(), List.of(new SynchedEntityData.DataValue<>(6, EntityDataSerializers.POSE, Pose.SLEEPING),
            new SynchedEntityData.DataValue<>(14, EntityDataSerializers.OPTIONAL_BLOCK_POS, Optional.of(a.pos(1))))), "S0APacketUseBed SPacketUseBed");
        out.add(ClientboundAnimatePacket.class, a -> new ClientboundAnimatePacket(a.entity(0), a.i(1)), "S0BPacketAnimation SPacketAnimation");
        out.add(ClientboundTakeItemEntityPacket.class, a -> new ClientboundTakeItemEntityPacket(a.i(0), a.i(1), a.size() > 2 ? a.i(2) : 1), "S0DPacketCollectItem SPacketCollectItem");
        out.add(ClientboundAddEntityPacket.class, a -> spawn(a.entity(0), a.size() > 2 && a.number(2) ? a.i(2) : 0),
            "S0CPacketSpawnPlayer SPacketSpawnPlayer S0EPacketSpawnObject SPacketSpawnObject S0FPacketSpawnMob SPacketSpawnMob S10PacketSpawnPainting SPacketSpawnPainting S2CPacketSpawnGlobalEntity SPacketSpawnGlobalEntity");
        out.add(ClientboundAddExperienceOrbPacket.class, a -> {
            ExperienceOrb orb = a.get(0, ExperienceOrb.class);
            return decode(ClientboundAddExperienceOrbPacket.STREAM_CODEC, b -> b.writeVarInt(orb.getId()).writeDouble(orb.getX()).writeDouble(orb.getY()).writeDouble(orb.getZ()).writeShort(orb.getValue()));
        }, "S11PacketSpawnExperienceOrb SPacketSpawnExperienceOrb");
        out.add(ClientboundSetEntityMotionPacket.class, a -> a.size() == 1 ? new ClientboundSetEntityMotionPacket(a.entity(0)) : new ClientboundSetEntityMotionPacket(a.i(0), new Vec3(a.d(1), a.d(2), a.d(3))), "S12PacketEntityVelocity SPacketEntityVelocity");
        out.add(ClientboundRemoveEntitiesPacket.class, a -> {
            List<Object> ids = a.size() == 1 ? a.list(0) : List.of(a.values);
            return new ClientboundRemoveEntitiesPacket(ids.stream().mapToInt(id -> ((Number) id).intValue()).toArray());
        }, "S13PacketDestroyEntities SPacketDestroyEntities");
        // 1.7.10 は 1/32、1.12.2 は 1/4096 ブロック
        String look = "$S16PacketEntityLook", move = "$S15PacketEntityRelMove", both = "$S17PacketEntityLookMove";
        out.add(ClientboundMoveEntityPacket.class, a -> null, "S14PacketEntity SPacketEntity");
        out.add(ClientboundMoveEntityPacket.Rot.class, a -> new ClientboundMoveEntityPacket.Rot(a.i(0), a.b(1), a.b(2), a.flag(3)), "S14PacketEntity" + look + " SPacketEntity" + look);
        for (int scale : new int[]{128, 1}) {
            String name = scale == 1 ? "SPacketEntity" : "S14PacketEntity";
            out.add(ClientboundMoveEntityPacket.Pos.class, a -> new ClientboundMoveEntityPacket.Pos(a.i(0), (short) (a.i(1) * scale), (short) (a.i(2) * scale), (short) (a.i(3) * scale), a.flag(4)), name + move);
            out.add(ClientboundMoveEntityPacket.PosRot.class, a -> new ClientboundMoveEntityPacket.PosRot(a.i(0), (short) (a.i(1) * scale), (short) (a.i(2) * scale), (short) (a.i(3) * scale), a.b(4), a.b(5), a.flag(6)), name + both);
        }
        out.add(ClientboundTeleportEntityPacket.class, a -> a.size() == 1 ? new ClientboundTeleportEntityPacket(a.entity(0)) : decode(ClientboundTeleportEntityPacket.STREAM_CODEC,
            b -> b.writeVarInt(a.i(0)).writeDouble(a.d(1) / 32.0D).writeDouble(a.d(2) / 32.0D).writeDouble(a.d(3) / 32.0D).writeByte(a.b(4)).writeByte(a.b(5)).writeBoolean(false)), "S18PacketEntityTeleport SPacketEntityTeleport");
        out.add(ClientboundRotateHeadPacket.class, a -> new ClientboundRotateHeadPacket(a.entity(0), a.b(1)), "S19PacketEntityHeadLook SPacketEntityHeadLook");
        out.add(ClientboundEntityEventPacket.class, a -> new ClientboundEntityEventPacket(a.entity(0), a.b(1)), "S19PacketEntityStatus SPacketEntityStatus");
        out.add(ClientboundSetEntityLinkPacket.class, a -> a.i(0) == 0 ? riding(a.entity(1), a.entity(2)) : new ClientboundSetEntityLinkPacket(a.entity(1), a.entity(2)), "S1BPacketEntityAttach");
        out.add(ClientboundSetEntityLinkPacket.class, a -> new ClientboundSetEntityLinkPacket(a.entity(0), a.entity(1)), "SPacketEntityAttach");
        out.add(ClientboundSetPassengersPacket.class, a -> new ClientboundSetPassengersPacket(a.entity(0)), "SPacketSetPassengers");
        out.add(ClientboundSetEntityDataPacket.class, a -> {
            SynchedEntityData data = a.get(1, SynchedEntityData.class);
            var values = a.flag(2) ? data.getNonDefaultValues() : data.packDirty();
            return new ClientboundSetEntityDataPacket(a.i(0), values == null ? List.of() : values);
        }, "S1CPacketEntityMetadata SPacketEntityMetadata");
        out.add(ClientboundUpdateMobEffectPacket.class, a -> new ClientboundUpdateMobEffectPacket(a.i(0), a.get(1, MobEffectInstance.class), false), "S1DPacketEntityEffect SPacketEntityEffect");
        out.add(ClientboundRemoveMobEffectPacket.class, a -> new ClientboundRemoveMobEffectPacket(a.i(0), a.is(1, MobEffectInstance.class) ? a.get(1, MobEffectInstance.class).getEffect()
            : BuiltInRegistries.MOB_EFFECT.wrapAsHolder(a.get(1, MobEffect.class))), "S1EPacketRemoveEntityEffect SPacketRemoveEntityEffect");
        out.add(ClientboundUpdateAttributesPacket.class, a -> new ClientboundUpdateAttributesPacket(a.i(0), a.list(1).stream().map(AttributeInstance.class::cast).toList()), "S20PacketEntityProperties SPacketEntityProperties");
        out.add(ClientboundSetCameraPacket.class, a -> new ClientboundSetCameraPacket(a.entity(0)), "SPacketCamera");
        out.add(ClientboundMoveVehiclePacket.class, a -> new ClientboundMoveVehiclePacket(a.entity(0)), "SPacketMoveVehicle");
    }

    private static void toServer(Registrar out) {
        out.add(ServerboundKeepAlivePacket.class, a -> new ServerboundKeepAlivePacket((long) a.d(0)), "C00PacketKeepAlive CPacketKeepAlive");
        out.add(ServerboundChatPacket.class, a -> a.text(0).startsWith("/") ? new ServerboundChatCommandPacket(a.text(0).substring(1))
            : new ServerboundChatPacket(a.text(0), Instant.now(), 0L, null, new LastSeenMessages.Update(0, new BitSet())), "C01PacketChatMessage CPacketChatMessage");
        out.add(ServerboundInteractPacket.class, a -> {
            Entity target = a.entity(0);
            return a.size() == 1 || "ATTACK".equals(a.text(1)) ? ServerboundInteractPacket.createAttackPacket(target, false)
                : a.size() > 2 ? ServerboundInteractPacket.createInteractionPacket(target, false, a.hand(1), a.get(2, Vec3.class))
                : ServerboundInteractPacket.createInteractionPacket(target, false, a.is(1, InteractionHand.class) ? a.hand(1) : InteractionHand.MAIN_HAND);
        }, "C02PacketUseEntity CPacketUseEntity");
        out.add(ServerboundMovePlayerPacket.class, a -> new ServerboundMovePlayerPacket.StatusOnly(a.flag(0)), "C03PacketPlayer CPacketPlayer");
        // 1.7.10 は足の次に目の高さが入る
        out.add(ServerboundMovePlayerPacket.Pos.class, a -> new ServerboundMovePlayerPacket.Pos(a.d(0), a.d(1), a.d(3), a.flag(4)), "C03PacketPlayer$C04PacketPlayerPosition");
        out.add(ServerboundMovePlayerPacket.PosRot.class, a -> new ServerboundMovePlayerPacket.PosRot(a.d(0), a.d(1), a.d(3), a.f(4), a.f(5), a.flag(6)), "C03PacketPlayer$C06PacketPlayerPosLook");
        out.add(ServerboundMovePlayerPacket.Pos.class, a -> new ServerboundMovePlayerPacket.Pos(a.d(0), a.d(1), a.d(2), a.flag(3)), "CPacketPlayer$Position");
        out.add(ServerboundMovePlayerPacket.PosRot.class, a -> new ServerboundMovePlayerPacket.PosRot(a.d(0), a.d(1), a.d(2), a.f(3), a.f(4), a.flag(5)), "CPacketPlayer$PositionRotation");
        out.add(ServerboundMovePlayerPacket.Rot.class, a -> new ServerboundMovePlayerPacket.Rot(a.f(0), a.f(1), a.flag(2)), "C03PacketPlayer$C05PacketPlayerLook CPacketPlayer$Rotation");
        out.add(ServerboundPlayerActionPacket.class, a -> new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.values()[a.number(0) ? a.i(0) : a.get(0, DigAction.class).ordinal()], a.pos(1), a.side(a.after(1))), "C07PacketPlayerDigging CPacketPlayerDigging");
        out.add(ServerboundUseItemOnPacket.class, a -> a.i(3) == 255 ? new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, 0.0F, 0.0F) : use(a.pos(0), a.side(3), InteractionHand.MAIN_HAND, a, 5), "C08PacketPlayerBlockPlacement");
        out.add(ServerboundUseItemOnPacket.class, a -> use(a.pos(0), a.side(1), a.hand(2), a, 3), "CPacketPlayerTryUseItemOnBlock");
        out.add(ServerboundUseItemPacket.class, a -> new ServerboundUseItemPacket(a.hand(0), 0, 0.0F, 0.0F), "CPacketPlayerTryUseItem");
        out.add(ServerboundSetCarriedItemPacket.class, a -> new ServerboundSetCarriedItemPacket(a.i(0)), "C09PacketHeldItemChange CPacketHeldItemChange");
        out.add(ServerboundSwingPacket.class, a -> new ServerboundSwingPacket(a.is(0, InteractionHand.class) ? a.hand(0) : InteractionHand.MAIN_HAND), "C0APacketAnimation CPacketAnimation");
        out.add(ServerboundPlayerCommandPacket.class, a -> {
            int action = a.number(1) ? new int[]{0, 0, 1, 2, 3, 4, 5, 7}[a.i(1)] : a.get(1, MoveAction.class).ordinal();
            return new ServerboundPlayerCommandPacket(a.entity(0), ServerboundPlayerCommandPacket.Action.values()[action], a.size() > 2 ? a.i(2) : 0);
        }, "C0BPacketEntityAction CPacketEntityAction");
        out.add(ServerboundPlayerInputPacket.class, a -> new ServerboundPlayerInputPacket(a.f(0), a.f(1), a.flag(2), a.flag(3)), "C0CPacketInput CPacketInput");
        out.add(ServerboundContainerClosePacket.class, a -> new ServerboundContainerClosePacket(a.i(0)), "C0DPacketCloseWindow CPacketCloseWindow");
        out.add(ServerboundContainerClickPacket.class, a -> new ServerboundContainerClickPacket(a.i(0), 0, a.i(1), a.i(2), a.number(3) ? ClickType.values()[a.i(3)] : a.get(3, ClickType.class), a.stack(4), new Int2ObjectOpenHashMap<>()), "C0EPacketClickWindow CPacketClickWindow");
        out.add(ServerboundPongPacket.class, a -> new ServerboundPongPacket(a.i(1)), "C0FPacketConfirmTransaction CPacketConfirmTransaction");
        out.add(ServerboundSetCreativeModeSlotPacket.class, a -> new ServerboundSetCreativeModeSlotPacket(a.i(0), a.stack(1)), "C10PacketCreativeInventoryAction CPacketCreativeInventoryAction");
        out.add(ServerboundContainerButtonClickPacket.class, a -> new ServerboundContainerButtonClickPacket(a.i(0), a.i(1)), "C11PacketEnchantItem CPacketEnchantItem");
        out.add(ServerboundSignUpdatePacket.class, a -> {
            List<Object> lines = a.list(a.after(0));
            String[] text = new String[4];
            for (int i = 0; i < 4; i++) text[i] = i >= lines.size() || lines.get(i) == null ? "" : lines.get(i) instanceof Component line ? line.getString() : lines.get(i).toString();
            return new ServerboundSignUpdatePacket(a.pos(0), true, text[0], text[1], text[2], text[3]);
        }, "C12PacketUpdateSign CPacketUpdateSign");
        out.add(ServerboundPlayerAbilitiesPacket.class, a -> new ServerboundPlayerAbilitiesPacket(a.get(0, Abilities.class)), "C13PacketPlayerAbilities CPacketPlayerAbilities");
        out.add(ServerboundCommandSuggestionPacket.class, a -> new ServerboundCommandSuggestionPacket(0, a.text(0)), "C14PacketTabComplete CPacketTabComplete");
        out.add(ServerboundClientInformationPacket.class, a -> new ServerboundClientInformationPacket(new ClientInformation(a.text(0), a.i(1), a.get(2, ChatVisiblity.class), a.flag(3), a.number(4) ? a.i(4) : 127,
            a.is(5, HumanoidArm.class) ? a.get(5, HumanoidArm.class) : HumanoidArm.RIGHT, false, true)), "C15PacketClientSettings CPacketClientSettings");
        out.add(ServerboundClientCommandPacket.class, a -> new ServerboundClientCommandPacket("PERFORM_RESPAWN".equals(a.text(0)) ? ServerboundClientCommandPacket.Action.PERFORM_RESPAWN : ServerboundClientCommandPacket.Action.REQUEST_STATS), "C16PacketClientStatus CPacketClientStatus");
        out.add(ServerboundCustomPayloadPacket.class, a -> a.text(0).equals("MC|Brand") ? new ServerboundCustomPayloadPacket(new BrandPayload("rtmu")) : null, "C17PacketCustomPayload CPacketCustomPayload");
        out.add(ServerboundAcceptTeleportationPacket.class, a -> new ServerboundAcceptTeleportationPacket(a.i(0)), "CPacketConfirmTeleport");
        out.add(ServerboundMoveVehiclePacket.class, a -> new ServerboundMoveVehiclePacket(a.entity(0)), "CPacketVehicleMove");
        out.add(ServerboundPaddleBoatPacket.class, a -> new ServerboundPaddleBoatPacket(a.flag(0), a.flag(1)), "CPacketSteerBoat");
        out.add(ServerboundTeleportToEntityPacket.class, a -> new ServerboundTeleportToEntityPacket(a.get(0, UUID.class)), "CPacketSpectate");
        out.add(ServerboundPlaceRecipePacket.class, a -> new ServerboundPlaceRecipePacket(a.i(0), recipe(a.values[1]), a.flag(2)), "CPacketPlaceRecipe");
        out.add(ServerboundRecipeBookSeenRecipePacket.class, a -> a.size() == 1 ? new ServerboundRecipeBookSeenRecipePacket(recipe(a.values[0]))
            : new ServerboundRecipeBookChangeSettingsPacket(net.minecraft.world.inventory.RecipeBookType.CRAFTING, a.flag(0), a.flag(1)), "CPacketRecipeInfo");
        out.add(ServerboundResourcePackPacket.class, a -> new ServerboundResourcePackPacket(new UUID(0L, 0L), a.get(0, ServerboundResourcePackPacket.Action.class)), "CPacketResourcePackStatus");
        out.add(ServerboundSeenAdvancementsPacket.class, a -> new ServerboundSeenAdvancementsPacket(a.get(0, ServerboundSeenAdvancementsPacket.Action.class), a.get(1, ResourceLocation.class)), "CPacketSeenAdvancements");
    }

    /** 公開されていない作り方のパケット */
    private static <P> P decode(StreamCodec<? super RegistryFriendlyByteBuf, P> codec, Consumer<RegistryFriendlyByteBuf> body) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), LegacyMobMembers.registries());
        try {
            body.accept(buffer);
            return codec.decode(buffer);
        } finally {
            buffer.release();
        }
    }

    private static net.minecraft.server.MinecraftServer server() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    static ClientboundLevelChunkWithLightPacket chunk(LevelChunk chunk) {
        return new ClientboundLevelChunkWithLightPacket(chunk, chunk.getLevel().getLightEngine(), null, null);
    }

    /** (数, 位置の一覧, チャンク)。位置は x << 12 | z << 8 | y */
    private static Object blocks(Args a) {
        LevelChunk chunk = a.get(2, LevelChunk.class);
        List<Object> places = a.list(1);
        Map<Integer, ShortSet> sections = new java.util.TreeMap<>();
        for (int i = 0; i < Math.min(a.i(0), places.size()); i++) {
            int place = ((Number) places.get(i)).intValue(), y = place & 255;
            sections.computeIfAbsent(y >> 4, each -> new ShortOpenHashSet()).add(SectionPos.sectionRelativePos(new BlockPos(place >> 12 & 15, y & 15, place >> 8 & 15)));
        }
        return new ClientboundBundlePacket(sections.entrySet().stream().<Packet<? super ClientGamePacketListener>>map(entry -> new ClientboundSectionBlocksUpdatePacket(
            SectionPos.of(chunk.getPos(), entry.getKey()), entry.getValue(), chunk.getSection(chunk.getSectionIndexFromSectionY(entry.getKey())))).toList());
    }

    private static Object respawn(int dimension, GameType mode) {
        Level level = LegacyWorldMembers.level(server(), dimension);
        return new ClientboundRespawnPacket(new CommonPlayerSpawnInfo(level.dimensionTypeRegistration(), level.dimension(), 0L, mode, mode, level.isDebug(), level instanceof ServerLevel world && world.isFlat(), Optional.empty(), 0), (byte) 0);
    }

    private static Object sound(Args a, int name, SoundSource source, int n) {
        SoundEvent sound = LegacySounds.find(a.is(name, SoundEvent.class) ? a.get(name, SoundEvent.class) : a.text(name));
        Holder<SoundEvent> holder = sound == null ? Holder.direct(SoundEvent.createVariableRangeEvent(ResourceLocation.parse(a.text(name).toLowerCase(java.util.Locale.ROOT)))) : BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound);
        return new ClientboundSoundPacket(holder, source, a.d(n), a.d(n + 1), a.d(n + 2), a.f(n + 3), a.f(n + 4), 0L);
    }

    private static Object particles(ParticleOptions particle, boolean far, Args a, int n) {
        return particle == null ? null : new ClientboundLevelParticlesPacket(particle, far, a.d(n), a.d(n + 1), a.d(n + 2), a.f(n + 3), a.f(n + 4), a.f(n + 5), a.f(n + 6), a.i(n + 7));
    }

    private static ClientboundGameEventPacket.Type state(int id) {
        return switch (id) {
            case 1 -> ClientboundGameEventPacket.START_RAINING;
            case 2 -> ClientboundGameEventPacket.STOP_RAINING;
            case 3 -> ClientboundGameEventPacket.CHANGE_GAME_MODE;
            case 4 -> ClientboundGameEventPacket.WIN_GAME;
            case 5 -> ClientboundGameEventPacket.DEMO_EVENT;
            case 6 -> ClientboundGameEventPacket.ARROW_HIT_PLAYER;
            case 7 -> ClientboundGameEventPacket.RAIN_LEVEL_CHANGE;
            case 8 -> ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE;
            case 10 -> ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT;
            default -> ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE;
        };
    }

    /** 窓の種類: 1.7.10 は番号、1.12.2 は名前 */
    private static Object window(int id, Object kind, Component title, int slots, int entity) {
        String name = kind instanceof Number number ? new String[]{"chest", "crafting_table", "furnace", "dispenser", "enchanting_table", "brewing_stand", "villager", "beacon", "anvil", "hopper", "dropper", "EntityHorse"}[number.intValue()]
            : String.valueOf(kind).replace("minecraft:", "");
        if (name.equals("EntityHorse")) return new ClientboundHorseScreenOpenPacket(id, Math.max(0, (slots - 2) / 3), entity);
        MenuType<?> type = switch (name) {
            case "crafting_table" -> MenuType.CRAFTING;
            case "furnace" -> MenuType.FURNACE;
            case "dispenser", "dropper" -> MenuType.GENERIC_3x3;
            case "enchanting_table" -> MenuType.ENCHANTMENT;
            case "brewing_stand" -> MenuType.BREWING_STAND;
            case "villager" -> MenuType.MERCHANT;
            case "beacon" -> MenuType.BEACON;
            case "anvil" -> MenuType.ANVIL;
            case "hopper" -> MenuType.HOPPER;
            case "shulker_box" -> MenuType.SHULKER_BOX;
            default -> switch ((slots + 8) / 9) {
                case 0, 1 -> MenuType.GENERIC_9x1;
                case 2 -> MenuType.GENERIC_9x2;
                case 3 -> MenuType.GENERIC_9x3;
                case 4 -> MenuType.GENERIC_9x4;
                case 5 -> MenuType.GENERIC_9x5;
                default -> MenuType.GENERIC_9x6;
            };
        };
        return new ClientboundOpenScreenPacket(id, type, title);
    }

    private static Object sign(BlockPos pos, List<Object> lines) {
        SignBlockEntity sign = new SignBlockEntity(pos, Blocks.OAK_SIGN.defaultBlockState());
        SignText text = new SignText();
        for (int i = 0; i < Math.min(4, lines.size()); i++) text = text.setMessage(i, lines.get(i) instanceof Component line ? line : Component.literal(String.valueOf(lines.get(i))));
        sign.setText(text, true);
        RegistryAccess registries = LegacyMobMembers.registries();
        return tile(pos, "sign", sign.saveWithoutMetadata(registries));
    }

    private static Object tile(BlockPos pos, int kind, CompoundTag tag) {
        String id = tag.getString("id").replace("minecraft:", "");
        String fallback = switch (kind) {
            case 1 -> "mob_spawner";
            case 2 -> "command_block";
            case 3 -> "beacon";
            case 4 -> "skull";
            case 6 -> "banner";
            case 7 -> "structure_block";
            case 8 -> "end_gateway";
            case 10 -> "shulker_box";
            case 11 -> "bed";
            default -> "sign";
        };
        return tile(pos, id.isEmpty() ? fallback : id, tag);
    }

    private static Object tile(BlockPos pos, String id, CompoundTag tag) {
        ResourceLocation name = ResourceLocation.tryParse(id);
        var type = name == null ? null : BuiltInRegistries.BLOCK_ENTITY_TYPE.get(name);
        if (type == null) return null;
        return decode(ClientboundBlockEntityDataPacket.STREAM_CODEC, b -> {
            b.writeBlockPos(pos).writeVarInt(BuiltInRegistries.BLOCK_ENTITY_TYPE.getId(type));
            b.writeNbt(tag);
        });
    }

    /** 1.7.10 は (番号, 生データ)、1.12.2 は (番号, 縮尺, 追跡, 印, 色, x, z, 幅, 高さ) */
    private static Object map(Args a) {
        MapId id = new MapId(a.i(0));
        if (a.size() > 2) {
            byte[] all = a.bytes(4);
            int x = a.i(5), z = a.i(6), width = a.i(7), height = a.i(8);
            byte[] colors = new byte[width * height];
            for (int i = 0; i < width; i++) for (int j = 0; j < height; j++) colors[i + j * width] = all[x + i + (z + j) * 128];
            return new ClientboundMapItemDataPacket(id, a.b(1), false, a.list(3).stream().map(MapDecoration.class::cast).toList(), width == 0 ? null : new MapItemSavedData.MapPatch(x, z, width, height, colors));
        }
        byte[] data = a.bytes(1);
        if (data[0] == 0) {
            return new ClientboundMapItemDataPacket(id, (byte) 0, false, (Collection<MapDecoration>) null, new MapItemSavedData.MapPatch(data[1] & 255, data[2] & 255, 1, data.length - 3, java.util.Arrays.copyOfRange(data, 3, data.length)));
        }
        List<MapDecoration> marks = new ArrayList<>();
        var types = BuiltInRegistries.MAP_DECORATION_TYPE;
        for (int i = 1; data[0] == 1 && i + 2 < data.length; i += 3) marks.add(new MapDecoration(types.wrapAsHolder(types.byId(data[i] >> 4 & 15)), data[i + 1], data[i + 2], (byte) (data[i] & 15), Optional.empty()));
        return new ClientboundMapItemDataPacket(id, data[0] == 2 ? data[1] : 0, false, data[0] == 1 ? marks : null, null);
    }

    /** 1.7.10: 名前だけで一覧に載せる */
    private static Object listed(String name, boolean online, int ping) {
        ServerPlayer player = server().getPlayerList().getPlayerByName(name);
        UUID id = player != null ? player.getUUID() : net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name);
        if (!online) return new ClientboundPlayerInfoRemovePacket(List.of(id));
        return decode(ClientboundPlayerInfoUpdatePacket.STREAM_CODEC, b -> {
            b.writeEnumSet(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED, ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), ClientboundPlayerInfoUpdatePacket.Action.class);
            b.writeVarInt(1);
            b.writeUUID(id).writeUtf(name.length() > 16 ? name.substring(0, 16) : name, 16);
            b.writeVarInt(0).writeBoolean(true);
            b.writeVarInt(ping);
        });
    }

    private static Object listed(Args a) {
        List<ServerPlayer> players = new ArrayList<>();
        for (int i = 1; i < a.size(); i++) a.list(i).forEach(each -> players.add((ServerPlayer) each));
        return switch (a.get(0, ListAction.class)) {
            case ADD_PLAYER -> ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(players);
            case REMOVE_PLAYER -> new ClientboundPlayerInfoRemovePacket(players.stream().map(Entity::getUUID).toList());
            case UPDATE_GAME_MODE -> new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE), players);
            case UPDATE_LATENCY -> new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), players);
            case UPDATE_DISPLAY_NAME -> new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME), players);
        };
    }

    /** 0 作る, 1 消す, 2 変える, 3 足す, 4 外す */
    private static Object team(Args a) {
        PlayerTeam team = a.get(0, PlayerTeam.class);
        int mode = a.i(a.size() - 1);
        if (mode == 1) return ClientboundSetPlayerTeamPacket.createRemovePacket(team);
        if (mode != 3 && mode != 4) return ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(team, mode == 0);
        var action = mode == 3 ? ClientboundSetPlayerTeamPacket.Action.ADD : ClientboundSetPlayerTeamPacket.Action.REMOVE;
        return new ClientboundBundlePacket(a.list(1).stream().<Packet<? super ClientGamePacketListener>>map(name -> ClientboundSetPlayerTeamPacket.createPlayerPacket(team, String.valueOf(name), action)).toList());
    }

    private static Object title(Args a) {
        if (a.number(0)) return new ClientboundSetTitlesAnimationPacket(a.i(0), a.i(1), a.i(2));
        Packet<? super ClientGamePacketListener> text = switch (a.get(0, TitleType.class)) {
            case TITLE -> new ClientboundSetTitleTextPacket(a.chat(1));
            case SUBTITLE -> new ClientboundSetSubtitleTextPacket(a.chat(1));
            case ACTIONBAR -> new ClientboundSetActionBarTextPacket(a.chat(1));
            case TIMES -> new ClientboundSetTitlesAnimationPacket(a.i(2), a.i(3), a.i(4));
            case CLEAR -> new ClientboundClearTitlesPacket(false);
            case RESET -> new ClientboundClearTitlesPacket(true);
        };
        return a.size() == 5 && a.i(2) >= 0 && !(text instanceof ClientboundSetTitlesAnimationPacket) ? new ClientboundBundlePacket(List.of(new ClientboundSetTitlesAnimationPacket(a.i(2), a.i(3), a.i(4)), text)) : text;
    }

    private static Object border(WorldBorder border, BorderAction action) {
        return switch (action) {
            case SET_SIZE -> new ClientboundSetBorderSizePacket(border);
            case LERP_SIZE -> new ClientboundSetBorderLerpSizePacket(border);
            case SET_CENTER -> new ClientboundSetBorderCenterPacket(border);
            case INITIALIZE -> new ClientboundInitializeBorderPacket(border);
            case SET_WARNING_TIME -> new ClientboundSetBorderWarningDelayPacket(border);
            case SET_WARNING_BLOCKS -> new ClientboundSetBorderWarningDistancePacket(border);
        };
    }

    private static Object boss(BossAction action, BossEvent boss) {
        return switch (action) {
            case ADD -> ClientboundBossEventPacket.createAddPacket(boss);
            case REMOVE -> ClientboundBossEventPacket.createRemovePacket(boss.getId());
            case UPDATE_PCT -> ClientboundBossEventPacket.createUpdateProgressPacket(boss);
            case UPDATE_NAME -> ClientboundBossEventPacket.createUpdateNamePacket(boss);
            case UPDATE_STYLE -> ClientboundBossEventPacket.createUpdateStylePacket(boss);
            case UPDATE_PROPERTIES -> ClientboundBossEventPacket.createUpdatePropertiesPacket(boss);
        };
    }

    private static Object combat(CombatTracker tracker, CombatEvent event) {
        return switch (event) {
            case ENTER_COMBAT -> ClientboundPlayerCombatEnterPacket.INSTANCE;
            case END_COMBAT -> new ClientboundPlayerCombatEndPacket(tracker);
            case ENTITY_DIED -> new ClientboundPlayerCombatKillPacket(((CombatTrackerAccessor) tracker).rtmu$mob().getId(), tracker.getDeathMessage());
        };
    }

    private static Object spawn(Entity entity, int data) {
        return entity instanceof HangingEntity hanging ? new ClientboundAddEntityPacket(entity, hanging.getDirection().get3DDataValue(), hanging.getPos()) : new ClientboundAddEntityPacket(entity, data, entity.blockPosition());
    }

    /** 乗せる・降ろす */
    private static Object riding(Entity rider, Entity vehicle) {
        Entity seat = vehicle != null ? vehicle : rider.getVehicle();
        if (seat == null) return null;
        int[] riders = java.util.stream.Stream.concat(seat.getPassengers().stream().filter(each -> each != rider), java.util.stream.Stream.of(rider).filter(each -> vehicle != null)).mapToInt(Entity::getId).toArray();
        return decode(ClientboundSetPassengersPacket.STREAM_CODEC, b -> b.writeVarInt(seat.getId()).writeVarIntArray(riders));
    }

    private static Object use(BlockPos pos, Direction side, InteractionHand hand, Args a, int n) {
        return new ServerboundUseItemOnPacket(hand, new BlockHitResult(new Vec3(pos.getX() + a.d(n), pos.getY() + a.d(n + 1), pos.getZ() + a.d(n + 2)), side, pos, false), 0);
    }

    private static RecipeHolder<?> recipe(Object value) {
        if (value instanceof RecipeHolder<?> holder) return holder;
        return server().getRecipeManager().getRecipes().stream().filter(each -> each.value() == value).findFirst().orElseThrow();
    }

    private static Map<ResourceLocation, AdvancementProgress> progress(Object map) {
        Map<ResourceLocation, AdvancementProgress> result = new java.util.HashMap<>();
        ((Map<?, ?>) map).forEach((id, value) -> result.put((ResourceLocation) LegacyValues.convert(id, ResourceLocation.class), (AdvancementProgress) value));
        return result;
    }
}
