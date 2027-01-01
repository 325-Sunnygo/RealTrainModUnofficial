package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.client.GameOption;
import jp.ngt.mccompat.gui.GuiDraw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 画面・操作・音・通信の旧メンバー */
@SuppressWarnings("unused")
public final class LegacyScreenMembers {
    private LegacyScreenMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Minecraft.class, OfMinecraft.class, MinecraftStatics.class);
        registry.add(ServerStatusPinger.class, OfPinger.class, null);
        registry.add(MultiPlayerGameMode.class, OfController.class, ControllerStatics.class);
        registry.add(ClientPacketListener.class, OfConnection.class, null);
        registry.add(PlayerInfo.class, OfPlayerInfo.class, null);
        registry.add(ServerList.class, OfServerList.class, null);
        registry.add(ServerData.class, OfServerData.class, null);
        registry.add(ClientChunkCache.class, OfChunks.class, null);
        registry.add(ClientLevel.class, OfClientLevel.class, null);
        registry.add(ClientAdvancements.class, OfAdvancements.class, null);
        registry.add(Tutorial.class, OfTutorial.class, null);
        registry.add(Font.class, OfFont.class, FontStatics.class);
        registry.add(CreativeModeInventoryScreen.class, null, CreativeStatics.class);
        registry.add(InventoryScreen.class, OfInventoryScreen.class, InventoryScreenStatics.class);
        registry.add(OptionsScreen.class, OfOptionsScreen.class, null);
        registry.add(ChatScreen.class, OfChatScreen.class, null);
        registry.add(PlayerTabOverlay.class, OfTabOverlay.class, null);
        registry.add(ChatComponent.class, OfChat.class, ChatStatics.class);
        registry.add(GuiMessage.class, OfMessage.class, null);
        registry.add(SystemToast.class, null, SystemToastStatics.class);
        registry.add(RecipeToast.class, null, RecipeToastStatics.class);
        registry.add(Options.class, OfOptions.class, OptionsStatics.class);
        registry.add(net.minecraft.client.KeyMapping.class, null, KeyStatics.class);
        registry.add(MusicManager.class, OfMusic.class, null);
        registry.add(SoundEngine.class, OfEngine.class, null);
        registry.add(WeighedSoundEvents.class, OfSoundEvents.class, null);
        registry.add(SoundManager.class, OfSounds.class, null);
        registry.add(SimpleSoundInstance.class, null, SoundStatics.class);
        registry.add(SoundEventRegistration.class, OfSoundList.class, null);
        registry.add(SoundSource.class, OfCategory.class, CategoryStatics.class);
        registry.add(LocalPlayer.class, OfLocalPlayer.class, null);
        registry.add(Input.class, OfInput.class, null);
        registry.add(Hotbar.class, OfHotbar.class, HotbarStatics.class);
        registry.add(MenuProvider.class, OfMenu.class, null);
        registry.add(AbstractClientPlayer.class, OfClientPlayer.class, ClientPlayerStatics.class);
    }

    static ResourceLocation texture(String path) {
        return ResourceLocation.withDefaultNamespace("textures/" + path + ".png");
    }

    private static BlockPos pos(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static Direction side(int side) {
        return Direction.from3DDataValue(side);
    }

    public static final class OfMinecraft {
        /** creativeSettings */
        public static Object field_191950_u(Minecraft mc) { return mc.getHotbarManager(); }
        public static void func_71377_b(Minecraft mc, net.minecraft.CrashReport report) { mc.delayCrashRaw(report); }
        /** updateDisplay, resetSize */
        public static void func_175601_h(Minecraft mc) { mc.getWindow().updateDisplay(); }
        public static void func_147120_f(Minecraft mc) { mc.resizeDisplay(); }
        public static void func_71398_f(Minecraft mc) { System.gc(); }
        /** launchIntegratedServer */
        public static void func_71371_a(Minecraft mc, String folder, String name, Object settings) { mc.createWorldOpenFlows().openWorld(folder, () -> { }); }
        public static void func_71353_a(Minecraft mc, Object world, String message) { if (world == null) mc.disconnect(); }
        /** setDimensionAndSpawnPlayer */
        public static void func_71354_a(Minecraft mc, int dimension) { if (mc.player != null) mc.player.respawn(); }
        /** getFrameTimer, getPlayerUsageSnooper */
        public static Object func_181539_aj(Minecraft mc) { return FRAMES.at(mc.getFrameTimeNs()); }
        public static Object field_181542_y(Minecraft mc) { return func_181539_aj(mc); }
        private static final jp.ngt.mccompat.util.LegacyUtil.FrameTimer FRAMES = new jp.ngt.mccompat.util.LegacyUtil.FrameTimer();
        public static Object func_71378_E(Minecraft mc) { return LegacyOddMembers.SNOOPER; }
        public static Object func_181037_M(Minecraft mc) { return mc.getGameProfile().getProperties(); }
        public static Object func_147109_W(Minecraft mc) { return mc.getSituationalMusic(); }
        /** guiAchievement */
        public static Object field_71458_u(Minecraft mc) { return jp.ngt.mccompat.client.GuiAchievement.INSTANCE; }
        public static Object field_71461_s(Minecraft mc) { return jp.ngt.mccompat.client.LoadingScreenRenderer.INSTANCE; }
        /** scaledTessellator */
        public static void func_71392_a(Minecraft mc, int x, int y, int u, int v, int width, int height) {
            GuiDraw.quad(x, y, width, height, 0.0D, u / 256.0D, v / 256.0D, (u + width) / 256.0D, (v + height) / 256.0D);
        }
        /** F3 の文字 */
        public static String func_71393_m(Minecraft mc) { return mc.levelRenderer.getSectionStatistics(); }
        public static String func_71408_n(Minecraft mc) { return mc.levelRenderer.getEntityStatistics(); }
        public static String func_71388_o(Minecraft mc) { return mc.level == null ? "" : mc.level.gatherChunkSourceStats(); }
        public static String func_71374_p(Minecraft mc) { return "P: " + mc.particleEngine.countParticles() + ". T: " + (mc.level == null ? 0 : mc.level.getEntityCount()); }
        public static Object func_147106_B(Minecraft mc) { return mc.reloadResourcePacks(); }
    }

    public static final class MinecraftStatics {
        public static byte[] field_71444_a() { return new byte[0]; }
        /** stopIntegratedServer */
        public static void func_71363_D() {
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (server != null) server.halt(false);
        }
    }

    public static final class OfPinger {
        public static void func_147224_a(ServerStatusPinger p, ServerData data) throws java.net.UnknownHostException { p.pingServer(data, () -> { }, () -> { }); }
    }

    public static final class OfController {
        /** flipPlayer */
        public static void func_78745_b(MultiPlayerGameMode c, Player player) { player.setYRot(-180.0F); }
        /** processRightClickBlock, processRightClick */
        public static InteractionResult func_187099_a(MultiPlayerGameMode c, LocalPlayer player, Object world, BlockPos p, Direction side, Vec3 hit, InteractionHand hand) {
            return c.useItemOn(player, hand, new BlockHitResult(hit, side, p, false));
        }
        public static InteractionResult func_187101_a(MultiPlayerGameMode c, Player player, Object world, InteractionHand hand) { return c.useItem(player, hand); }
        /** createPlayer */
        public static Object func_192830_a(MultiPlayerGameMode c, ClientLevel world, net.minecraft.stats.StatsCounter stats, net.minecraft.client.ClientRecipeBook book) { return c.createPlayer(world, stats, book); }
        public static Object func_147493_a(MultiPlayerGameMode c, ClientLevel world, net.minecraft.stats.StatsCounter stats) { return c.createPlayer(world, stats, new net.minecraft.client.ClientRecipeBook()); }
        /** 作り方を並べる */
        public static void func_194338_a(MultiPlayerGameMode c, int window, RecipeHolder<?> recipe, boolean all, Player player) { c.handlePlaceRecipe(window, recipe, all); }
        /** 1.7.10: クリックと破壊 */
        public static boolean func_78751_a(MultiPlayerGameMode c, int x, int y, int z, int side) { return c.destroyBlock(pos(x, y, z)); }
        public static void func_78743_b(MultiPlayerGameMode c, int x, int y, int z, int side) { c.startDestroyBlock(pos(x, y, z), side(side)); }
        public static void func_78759_c(MultiPlayerGameMode c, int x, int y, int z, int side) { c.continueDestroyBlock(pos(x, y, z), side(side)); }
        public static boolean func_78760_a(MultiPlayerGameMode c, LocalPlayer player, Object world, ItemStack stack, int x, int y, int z, int side, Vec3 hit) {
            return c.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, side(side), pos(x, y, z), false)).consumesAction();
        }
        public static boolean func_78769_a(MultiPlayerGameMode c, Player player, Object world, ItemStack stack) { return c.useItem(player, InteractionHand.MAIN_HAND).consumesAction(); }
        public static boolean func_78768_b(MultiPlayerGameMode c, Player player, Entity target) { return c.interact(player, target, InteractionHand.MAIN_HAND).consumesAction(); }
        /** windowClick。掴んでいる物を返す */
        public static ItemStack func_78753_a(MultiPlayerGameMode c, int window, int slot, int button, int mode, Player player) {
            c.handleInventoryMouseClick(window, slot, button, ClickType.values()[mode], player);
            return player.containerMenu.getCarried();
        }
    }

    public static final class ControllerStatics {
        /** clickBlockCreative */
        public static void func_178891_a(Object mc, MultiPlayerGameMode c, BlockPos p, Direction side) { c.startDestroyBlock(p, side); }
        public static void func_78744_a(Object mc, MultiPlayerGameMode c, int x, int y, int z, int side) { c.startDestroyBlock(pos(x, y, z), side(side)); }
    }

    public static final class OfConnection {
        @SuppressWarnings("unchecked")
        private static void handle(ClientPacketListener n, Object packet) { ((Packet<ClientGamePacketListener>) packet).handle(n); }

        public static void func_147297_a(ClientPacketListener n, Packet<?> packet) { if (packet != null) n.send(packet); }
        public static void func_147296_c(ClientPacketListener n) { n.clearLevel(); }
        /** currentServerMaxPlayers, playerInfoList */
        public static int field_147304_c(ClientPacketListener n) {
            ServerData data = n.getServerData();
            return data == null || data.players == null ? 20 : data.players.max();
        }
        public static List<PlayerInfo> field_147303_b(ClientPacketListener n) { return new ArrayList<>(n.getOnlinePlayers()); }
        /** 届いた時の処理 */
        public static void func_147292_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147288_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147237_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147238_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147263_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147253_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147251_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147278_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147281_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147271_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147265_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147239_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_175098_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_175093_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_175099_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147256_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147272_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147274_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_184329_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_175095_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147240_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147258_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147248_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147269_a(ClientPacketListener n, Object packet) { handle(n, packet); }
        public static void func_147255_a(ClientPacketListener n, Object packet) { handle(n, packet); }
    }

    public static final class OfPlayerInfo {
        /** 肌とマント */
        public static boolean func_178856_e(PlayerInfo p) { return true; }
        public static String func_178851_f(PlayerInfo p) { return p.getSkin().model().id(); }
        public static ResourceLocation func_178837_g(PlayerInfo p) { return p.getSkin().texture(); }
        public static ResourceLocation func_178861_h(PlayerInfo p) { return p.getSkin().capeTexture(); }
        public static ResourceLocation func_187106_i(PlayerInfo p) { return p.getSkin().elytraTexture(); }
        /** 1.7.10: name, responseTime */
        public static String field_78831_a(PlayerInfo p) { return p.getProfile().getName(); }
        public static int field_78829_b(PlayerInfo p) { return p.getLatency(); }
    }

    public static final class OfServerList {
        public static void func_78851_b(ServerList l, int index) { l.remove(l.get(index)); }
        public static void func_78849_a(ServerList l, ServerData data) { l.add(data, false); }
    }

    public static final class OfServerData {
        /** pinged */
        public static boolean field_78841_f(ServerData d) { return d.state() != ServerData.State.INITIAL; }
        public static void field_78841_f(ServerData d, boolean v) { d.setState(v ? ServerData.State.SUCCESSFUL : ServerData.State.INITIAL); }
        public static String func_147409_e(ServerData d) { return d.getIconBytes() == null ? null : java.util.Base64.getEncoder().encodeToString(d.getIconBytes()); }
        public static void func_147407_a(ServerData d, String icon) { d.setIconBytes(icon == null ? null : java.util.Base64.getDecoder().decode(icon)); }
        public static boolean func_152585_d(ServerData d) { return d.isLan(); }
    }

    public static final class OfChunks {
        /** unloadChunk */
        public static void func_73234_b(ClientChunkCache c, int x, int z) { c.drop(new ChunkPos(x, z)); }
        public static boolean func_73151_a(ClientChunkCache c, boolean all, Object progress) { return true; }
    }

    public static final class OfClientLevel {
        /** addEntityToWorld */
        public static void func_73027_a(ClientLevel w, int id, Entity entity) {
            entity.setId(id);
            w.addEntity(entity);
        }
        public static void func_184156_a(ClientLevel w, BlockPos p, SoundEvent sound, SoundSource source, float volume, float pitch, boolean delay) {
            w.playLocalSound(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, sound, source, volume, pitch, delay);
        }
        /** サーバーから届いたブロック */
        public static boolean func_147492_c(ClientLevel w, int x, int y, int z, Block block, int meta) {
            return w.setBlock(pos(x, y, z), jp.ngt.mccompat.init.Blocks.stateFor(block, meta), 19);
        }
    }

    public static final class OfAdvancements {
        public static Object func_194229_a(ClientAdvancements a) { return a.getTree(); }
        public static void func_194230_a(ClientAdvancements a, net.minecraft.advancements.AdvancementHolder tab, boolean tell) { a.setSelectedTab(tab, tell); }
    }

    public static final class OfTutorial {
        public static Object func_194072_f(Tutorial t) { return Minecraft.getInstance().gameMode == null ? null : Minecraft.getInstance().gameMode.getPlayerMode(); }
    }

    public static final class OfFont {
        /** getColorCode */
        public static int func_175064_b(Font f, char code) {
            ChatFormatting format = ChatFormatting.getByCode(code);
            return format == null || format.getColor() == null ? -1 : format.getColor();
        }
    }

    public static final class FontStatics {
        /** getFormatFromString: 最後に効いている飾り */
        public static String func_78282_e(String text) {
            StringBuilder result = new StringBuilder();
            for (int i = text.indexOf('§'); i >= 0 && i + 1 < text.length(); i = text.indexOf('§', i + 1)) {
                ChatFormatting format = ChatFormatting.getByCode(text.charAt(i + 1));
                if (format == null) continue;
                if (!format.isFormat()) result.setLength(0);
                if (format != ChatFormatting.RESET) result.append(format);
            }
            return result.toString();
        }
    }

    public static final class CreativeStatics {
        /** handleHotbarSnapshots */
        public static void func_192044_a(Minecraft mc, int index, boolean load, boolean save) { CreativeModeInventoryScreen.handleHotbarLoadOrSave(mc, index, load, save); }
    }

    public static final class OfInventoryScreen {
        public static void func_192043_J_(InventoryScreen s) { s.recipesUpdated(); }
        public static Object func_194310_f(InventoryScreen s) { return s.getRecipeBookComponent(); }
    }

    public static final class InventoryScreenStatics {
        /** drawEntityOnScreen */
        public static void func_147046_a(int x, int y, int scale, float mouseX, float mouseY, LivingEntity entity) {
            float yaw = (float) Math.atan(mouseX / 40.0F), pitch = (float) Math.atan(mouseY / 40.0F);
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                float[] old = {entity.yBodyRot, entity.getYRot(), entity.getXRot(), entity.yHeadRotO, entity.yHeadRot};
                entity.yBodyRot = 180.0F + yaw * 20.0F;
                entity.setYRot(180.0F + yaw * 40.0F);
                entity.setXRot(-pitch * 20.0F);
                entity.yHeadRot = entity.yHeadRotO = entity.getYRot();
                var renders = Minecraft.getInstance().getEntityRenderDispatcher();
                pose.pushPose();
                pose.translate(x, y, 50.0F);
                pose.scale(scale, scale, -scale);
                pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
                pose.mulPose(com.mojang.math.Axis.XP.rotation(-pitch * (float) Math.toRadians(20.0D)));
                renders.setRenderShadow(false);
                renders.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, pose, buffer, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
                renders.setRenderShadow(true);
                pose.popPose();
                entity.yBodyRot = old[0];
                entity.setYRot(old[1]);
                entity.setXRot(old[2]);
                entity.yHeadRotO = old[3];
                entity.yHeadRot = old[4];
            });
        }
    }

    public static final class OfOptionsScreen {
        /** getDifficultyText */
        public static String func_175355_a(OptionsScreen s, Difficulty difficulty) { return Component.translatable("options.difficulty").getString() + ": " + difficulty.getDisplayName().getString(); }
    }

    public static final class OfChatScreen {
        /** getSentHistory, submitChatMessage */
        public static void func_146402_a(ChatScreen s, int step) { s.moveInHistory(step); }
        public static void func_146403_a(ChatScreen s, String text) { s.handleChatInput(text, true); }
    }

    public static final class OfTabOverlay {
        public static String func_175243_a(PlayerTabOverlay t, PlayerInfo info) { return t.getNameForDisplay(info).getString(); }
    }

    public static final class OfChat {
        public static void func_146229_b(ChatComponent c, int lines) { c.scrollChat(lines); }
        /** getChatComponent */
        public static Object func_146236_a(ChatComponent c, int x, int y) {
            var window = Minecraft.getInstance().getWindow();
            double scale = window.getGuiScale();
            var style = c.getClickedComponentStyleAt(x / scale, window.getGuiScaledHeight() - y / scale);
            return style == null ? null : Component.empty().withStyle(style);
        }
        public static float func_146244_h(ChatComponent c) { return (float) c.getScale(); }
    }

    public static final class ChatStatics {
        public static int func_146233_a(float v) { return ChatComponent.getWidth(v); }
        public static int func_146243_b(float v) { return ChatComponent.getHeight(v); }
    }

    public static final class OfMessage {
        public static Component func_151461_a(GuiMessage m) { return m.content(); }
        public static int func_74540_b(GuiMessage m) { return m.addedTime(); }
        /** getChatLineID */
        public static int func_74539_c(GuiMessage m) { return LegacyClientMembers.OfChat.id(m); }
    }

    public static final class SystemToastStatics {
        /** addOrUpdate */
        public static void func_193657_a(ToastComponent toasts, Object type, Component title, Component text) {
            SystemToast.addOrUpdate(toasts, SystemToast.SystemToastId.PERIODIC_NOTIFICATION, title, text);
        }
    }

    public static final class RecipeToastStatics {
        public static void func_193665_a(ToastComponent toasts, RecipeHolder<?> recipe) { RecipeToast.addOrUpdate(toasts, recipe); }
    }

    public static final class OfOptions {
        public static void func_151440_a(Options o, net.minecraft.client.KeyMapping key, int code) {
            o.setKey(key, LegacyRenderMembers.KeyStatics.key(code));
            net.minecraft.client.KeyMapping.resetMapping();
        }
        /** setOptionFloatValue, setOptionValue, getOptionFloatValue */
        public static void func_74304_a(Options o, GameOption option, float v) { option.set(v); }
        public static void func_74306_a(Options o, GameOption option, int step) { option.step(step); }
        public static float func_74296_a(Options o, GameOption option) { return option.get(); }
        /** getOptionOrdinalValue, getKeyBinding */
        public static boolean func_74308_b(Options o, GameOption option) { return option.get() != 0.0F; }
        public static String func_74297_c(Options o, GameOption option) { return option.text(); }
        /** setModelPartEnabled, switchModelPartEnabled */
        public static void func_178878_a(Options o, PlayerModelPart part, boolean on) {
            o.toggleModelPart(part, on);
            o.broadcastOptions();
        }
        public static void func_178877_a(Options o, PlayerModelPart part) { func_178878_a(o, part, !o.isModelPartEnabled(part)); }
        public static boolean field_82880_z(Options o) { return o.isModelPartEnabled(PlayerModelPart.CAPE); }
        public static int field_192571_R(Options o) { return o.narrator().get().getId(); }
    }

    public static final class OptionsStatics {
        public static Object field_189990_a() { return com.google.common.base.Splitter.on(':'); }
        public static String[] field_193632_b() { return new String[]{"options.narrator.off", "options.narrator.all", "options.narrator.chat", "options.narrator.system"}; }
    }

    public static final class KeyStatics {
        /** getKeybinds: 分類 */
        public static Set<String> func_151467_c() {
            return Arrays.stream(Minecraft.getInstance().options.keyMappings).map(net.minecraft.client.KeyMapping::getCategory).collect(Collectors.toSet());
        }
    }

    public static final class OfMusic {
        public static void func_181558_a(MusicManager m, net.minecraft.sounds.Music music) { m.startPlaying(music); }
    }

    private static ResourceLocation sound(String name) {
        return name == null || name.isEmpty() ? null : ResourceLocation.tryParse(name);
    }

    public static final class OfEngine {
        public static boolean func_148597_a(SoundEngine e, SoundInstance sound) { return e.isActive(sound); }
        public static void func_189567_a(SoundEngine e, String name, SoundSource source) { e.stop(sound(name), source); }
        public static void func_148601_a(SoundEngine e, SoundSource source, float volume) { e.updateCategoryVolume(source, volume); }
    }

    public static final class OfSoundEvents {
        /** cloneEntry */
        public static Object func_148720_g(WeighedSoundEvents e) { return e.getSound(RandomSource.create()); }
        public static void func_148727_a(WeighedSoundEvents e, net.minecraft.client.sounds.Weighted<net.minecraft.client.resources.sounds.Sound> sound) { e.addSound(sound); }
    }

    public static final class OfSounds {
        public static void func_189520_a(SoundManager m, String name, SoundSource source) { m.stop(sound(name), source); }
        public static Object func_147680_a(SoundManager m, ResourceLocation name) { return m.getSoundEvent(name); }
        public static void func_147684_a(SoundManager m, SoundSource source, float volume) { m.updateSourceVolume(source, volume); }
        /** getRandomSoundFromCategories */
        public static Object func_147686_a(SoundManager m, Object... categories) {
            var names = List.copyOf(m.getAvailableSounds());
            return names.isEmpty() ? null : m.getSoundEvent(names.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(names.size())));
        }
    }

    public static final class SoundStatics {
        /** getRecordSoundRecord */
        public static Object func_184372_a(SoundEvent sound, float x, float y, float z) { return SimpleSoundInstance.forJukeboxSong(sound, new Vec3(x, y, z)); }
        /** 1.7.10: UI, 音楽, レコード */
        public static Object func_147674_a(ResourceLocation name, float pitch) { return SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(name), pitch); }
        public static Object func_147673_a(ResourceLocation name) { return SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(name)); }
        public static Object func_147675_a(ResourceLocation name, float x, float y, float z) { return func_184372_a(SoundEvent.createVariableRangeEvent(name), x, y, z); }
    }

    public static final class OfSoundList {
        public static Object func_148570_a(SoundEventRegistration r) { return r.getSounds(); }
        public static boolean func_148574_b(SoundEventRegistration r) { return r.isReplace(); }
    }

    public static final class OfCategory {
        public static String func_147155_a(SoundSource s) { return s.getName(); }
        public static int func_147156_b(SoundSource s) { return s.ordinal(); }
    }

    public static final class CategoryStatics {
        /** 名前から */
        public static SoundSource func_147154_a(String name) { return Arrays.stream(SoundSource.values()).filter(s -> s.getName().equals(name)).findFirst().orElse(null); }
    }

    public static final class OfLocalPlayer {
        /** timeInPortal, prevTimeInPortal */
        public static float field_71086_bY(LocalPlayer p) { return p.spinningEffectIntensity; }
        public static void field_71086_bY(LocalPlayer p, float v) { p.spinningEffectIntensity = v; }
        public static float field_71080_cy(LocalPlayer p) { return p.oSpinningEffectIntensity; }
        public static void field_71080_cy(LocalPlayer p, float v) { p.oSpinningEffectIntensity = v; }
        /** getServerBrand */
        public static String func_142021_k(LocalPlayer p) { return p.connection.serverBrand(); }
        public static Object func_192035_E(LocalPlayer p) { return p.getRecipeBook(); }
        public static void func_193103_a(LocalPlayer p, RecipeHolder<?> recipe) { p.removeRecipeHighlight(recipe); }
        /** getPermissionLevel */
        public static int func_184840_I(LocalPlayer p) {
            int level = 4;
            while (level > 0 && !p.hasPermissions(level)) level--;
            return level;
        }
        public static float func_71151_f(LocalPlayer p) { return p.getFieldOfViewModifier(); }
        /** closeScreenNoPacket, sendHorseInteraction */
        public static void func_92015_f(LocalPlayer p) { p.clientSideCloseContainer(); }
        public static void func_110322_i(LocalPlayer p) { p.sendOpenInventory(); }
    }

    public static final class OfInput {
        /** updatePlayerMoveState */
        public static void func_78898_a(Input i) { i.tick(false, 0.3F); }
    }

    public static final class OfHotbar {
        public static Object func_192834_a(Hotbar h) { return Hotbar.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, h).result().orElseGet(net.minecraft.nbt.ListTag::new); }
    }

    public static final class HotbarStatics {
        public static int field_192835_a() { return Inventory.getSelectionSize(); }
    }

    public static final class OfMenu {
        public static Object func_174876_a(MenuProvider m, Inventory inventory, Player player) { return m.createMenu(0, inventory, player); }
        public static String func_174875_k(MenuProvider m) { return "minecraft:container"; }
    }

    public static final class OfClientPlayer {
        public static boolean func_152122_n(AbstractClientPlayer p) { return true; }
        public static boolean func_184833_s(AbstractClientPlayer p) { return true; }
        public static boolean func_152123_o(AbstractClientPlayer p) { return true; }
        public static ResourceLocation func_110306_p(AbstractClientPlayer p) { return p.getSkin().texture(); }
        public static ResourceLocation func_110303_q(AbstractClientPlayer p) { return p.getSkin().capeTexture(); }
        public static ResourceLocation func_184834_t(AbstractClientPlayer p) { return p.getSkin().elytraTexture(); }
        public static String func_175154_l(AbstractClientPlayer p) { return p.getSkin().model().id(); }
    }

    public static final class ClientPlayerStatics {
        private static net.minecraft.client.resources.PlayerSkin skin(String name) {
            var connection = Minecraft.getInstance().getConnection();
            PlayerInfo info = connection == null ? null : connection.getPlayerInfo(name);
            return info != null ? info.getSkin() : DefaultPlayerSkin.get(net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name));
        }
        /** getDownloadImageSkin, getLocationSkin */
        public static Object func_110304_a(Object location, String name) { return Minecraft.getInstance().getTextureManager().getTexture(skin(name).texture()); }
        public static ResourceLocation func_110311_f(String name) { return skin(name).texture(); }
        public static ResourceLocation field_110314_b() { return DefaultPlayerSkin.getDefaultTexture(); }
    }
}
