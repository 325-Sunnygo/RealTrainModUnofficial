package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.BlockRenderLayer;
import jp.ngt.mccompat.client.LegacySprites;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.User;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.concurrent.Callable;

/** 絵・画面・設定の残り */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyRenderMembers {
    private LegacyRenderMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Minecraft.class, OfMinecraft.class, MinecraftStatics.class);
        registry.add(User.class, OfSession.class, null);
        registry.add(Options.class, OfOptions.class, null);
        registry.add(KeyMapping.class, OfKey.class, KeyStatics.class);
        registry.add(Gui.class, OfGui.class, null);
        registry.add(Screen.class, OfScreen.class, null);
        registry.add(TextureAtlas.class, OfAtlas.class, null);
        registry.add(TextureAtlasSprite.class, OfSprite.class, null);
        registry.add(LevelRenderer.class, OfLevelRenderer.class, null);
        registry.add(GameRenderer.class, OfGameRenderer.class, null);
        registry.add(EntityRenderDispatcher.class, OfEntityRenderer.class, null);
        registry.add(MultiPlayerGameMode.class, OfController.class, null);
        registry.add(ClientLevel.class, OfClientLevel.class, null);
        registry.add(ParticleEngine.class, OfParticles.class, null);
    }

    static BlockRenderLayer layer(Block block) {
        RenderType type = ItemBlockRenderTypes.getChunkRenderType(block.defaultBlockState());
        return type == RenderType.cutoutMipped() ? BlockRenderLayer.CUTOUT_MIPPED : type == RenderType.cutout() ? BlockRenderLayer.CUTOUT
            : type == RenderType.translucent() ? BlockRenderLayer.TRANSLUCENT : BlockRenderLayer.SOLID;
    }

    public static final class OfMinecraft {
        /** addScheduledTask */
        public static Object func_152343_a(Minecraft mc, Callable<?> task) { return mc.submit(() -> LegacyServerMembers.call(task)); }
        public static boolean func_71355_q(Minecraft mc) { return mc.isDemo(); }
        public static boolean field_71455_al(Minecraft mc) { return mc.hasSingleplayerServer(); }
        /** loadWorld。null で抜ける */
        public static void func_71403_a(Minecraft mc, Object world) { if (world == null) mc.disconnect(); }
        public static boolean func_181540_al(Minecraft mc) { return false; }
        public static boolean func_147111_S(Minecraft mc) { return true; }
        public static boolean func_70002_Q(Minecraft mc) { return false; }
        public static boolean func_147107_h(Minecraft mc) { return mc.options.framerateLimit().get() < 260; }
        public static Object func_175603_A(Minecraft mc) { return mc.reloadResourcePacks(); }
        public static Object func_110438_M(Minecraft mc) { return mc.getResourcePackRepository(); }
        public static String func_184123_d(Minecraft mc) { return mc.getVersionType(); }
        public static String field_110447_Z(Minecraft mc) { return mc.getLaunchedVersion(); }
        /** getBlockColors 等 */
        public static Object field_184127_aH(Minecraft mc) { return mc.getBlockColors(); }
        public static Object field_175618_aM(Minecraft mc) { return mc.getBlockRenderer(); }
        public static Object field_175620_Y(Minecraft mc) { return mc.gameRenderer.itemInHandRenderer; }
        public static Object field_147128_au(Minecraft mc) { return LegacyClientMembers.OfMinecraft.func_147117_R(mc); }
        public static Object field_147124_at(Minecraft mc) { return mc.getMainRenderTarget(); }
        public static Object field_152350_aA(Minecraft mc) { return mc.getSkinManager(); }
        public static Object field_193034_aS(Minecraft mc) { return mc.getToasts(); }
        public static Object field_193035_aW(Minecraft mc) { return mc.getTutorial(); }
    }

    public static final class MinecraftStatics {
        public static Object field_71432_P() { return jp.ngt.mccompat.Minecraft.func_71410_x(); }
    }

    public static final class OfSession {
        /** username, playerID */
        public static String field_74286_b(User u) { return u.getName(); }
        public static String field_148257_b(User u) { return u.getProfileId().toString().replace("-", ""); }
        public static String func_148255_b(User u) { return field_148257_b(u); }
        public static Object func_148256_e(User u) { return new com.mojang.authlib.GameProfile(u.getProfileId(), u.getName()); }
    }

    public static final class OfOptions {
        /** setSoundLevel */
        public static void func_151439_a(Options o, SoundSource source, float v) { o.getSoundSourceOptionInstance(source).set((double) v); }
        public static void func_186712_a(Options o, SoundSource source, float v) { func_151439_a(o, source, v); }
        public static String func_74298_c(Options o, int key) { return jp.ngt.mccompat.input.Keyboard.getKeyName(key); }
        public static KeyMapping field_74311_E(Options o) { return o.keyShift; }
        public static int field_74345_l(Options o) { return o.getCloudsType().getId(); }
        public static int field_74343_n(Options o) { return o.chatVisibility().get().getId(); }
        public static boolean field_74344_o(Options o) { return o.chatColors().get(); }
        public static boolean field_74359_p(Options o) { return o.chatLinks().get(); }
        public static boolean field_186717_N(Options o) { return o.showSubtitles().get(); }
        public static boolean field_189989_R(Options o) { return o.autoJump().get(); }
        public static Object field_186715_A(Options o) { return o.mainHand().get(); }
        public static float field_96693_G(Options o) { return o.chatHeightUnfocused().get().floatValue(); }
        public static float field_96694_H(Options o) { return o.chatHeightFocused().get().floatValue(); }
        public static int field_186716_M(Options o) { return o.attackIndicator().get().getId(); }
        public static boolean field_92117_D(Options o) { return true; }
        public static java.util.Set<PlayerModelPart> func_178876_d(Options o) {
            return java.util.Arrays.stream(PlayerModelPart.values()).filter(o::isModelPartEnabled).collect(java.util.stream.Collectors.toSet());
        }
    }

    public static final class OfKey {
        public static int field_74512_d(KeyMapping k) { return LegacyClientMembers.OfKey.func_151463_i(k); }
        public static int func_151469_h(KeyMapping k) { return jp.ngt.mccompat.input.Keyboard.fromGlfw(k.getDefaultKey().getValue()); }
        public static String field_74515_c(KeyMapping k) { return k.getName(); }
        public static String field_151471_f(KeyMapping k) { return k.getCategory(); }
        public static void func_74505_d(KeyMapping k) { k.setDown(false); while (k.consumeClick()) { } }
    }

    public static final class KeyStatics {
        static com.mojang.blaze3d.platform.InputConstants.Key key(int code) {
            return code < 0 ? com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(code + 100)
                : com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(jp.ngt.mccompat.input.Keyboard.toGlfw(code));
        }
        /** setKeyBindState, onTick */
        public static void func_74510_a(int code, boolean down) { KeyMapping.set(key(code), down); }
        public static void func_74507_a(int code) { KeyMapping.click(key(code)); }
        public static void func_74506_a() { KeyMapping.releaseAll(); }
    }

    public static final class OfGui {
        /** setRecordPlayingMessage, addChatMessage */
        public static void func_73833_a(Gui g, String text) { g.setNowPlaying(Component.literal(text)); }
        public static void func_191742_a(Gui g, Object type, Component text) { g.getChat().addMessage(text); }
        public static Object field_73840_e(Gui g) { return g.getChat(); }
    }

    public static final class OfScreen {
        public static int field_146294_l(Screen s) { return s.width; }
        public static int field_146295_m(Screen s) { return s.height; }
        public static Object field_146297_k(Screen s) { return jp.ngt.mccompat.Minecraft.func_71410_x(); }
        public static List<String> func_191927_a(Screen s, ItemStack stack) { return Screen.getTooltipFromItem(Minecraft.getInstance(), stack).stream().map(Component::getString).toList(); }
    }

    public static final class OfAtlas {
        /** getAtlasSprite, registerIcon, getTextureExtry */
        public static TextureAtlasSprite func_110572_b(TextureAtlas a, String name) { return LegacySprites.find(a, name); }
        public static TextureAtlasSprite func_94245_a(TextureAtlas a, String name) { return LegacySprites.find(a, name); }
        public static TextureAtlasSprite getTextureExtry(TextureAtlas a, String name) { return LegacySprites.find(a, name); }
        public static TextureAtlasSprite func_174944_f(TextureAtlas a) { return a.getSprite(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()); }
        public static TextureAtlasSprite func_174942_a(TextureAtlas a, ResourceLocation name) { return LegacySprites.find(a, name.toString()); }
    }

    public static final class OfSprite {
        /** getInterpolatedU: 0～16 */
        public static float func_94214_a(TextureAtlasSprite s, double v) { return s.getU((float) v / 16.0F); }
        public static float func_94207_b(TextureAtlasSprite s, double v) { return s.getV((float) v / 16.0F); }
        public static int func_94211_a(TextureAtlasSprite s) { return s.contents().width(); }
        public static int func_94216_b(TextureAtlasSprite s) { return s.contents().height(); }
        public static int field_130223_c(TextureAtlasSprite s) { return s.contents().width(); }
        public static int field_130224_d(TextureAtlasSprite s) { return s.contents().height(); }
        public static String func_94215_i(TextureAtlasSprite s) { return s.contents().name().toString(); }
        public static int func_130010_a(TextureAtlasSprite s) { return s.getX(); }
        public static int func_110967_i(TextureAtlasSprite s) { return s.getY(); }
        public static int func_110970_k(TextureAtlasSprite s) { return (int) s.contents().getUniqueFrames().count(); }
        public static boolean func_130098_m(TextureAtlasSprite s) { return func_110970_k(s) > 1; }
    }

    public static final class OfLevelRenderer {
        /** markBlocksForUpdate */
        public static void func_184385_a(LevelRenderer r, int x1, int y1, int z1, int x2, int y2, int z2, boolean now) { r.setBlocksDirty(x1, y1, z1, x2, y2, z2); }
        public static String func_72735_c(LevelRenderer r) { return r.getSectionStatistics(); }
        public static int field_72739_F(LevelRenderer r) { return (int) r.getLastViewDistance(); }
        public static int field_72749_I(LevelRenderer r) { return r.countRenderedSections(); }
        public static void func_184377_a(LevelRenderer r, net.minecraft.sounds.SoundEvent sound, BlockPos p) {
            if (sound != null) Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forJukeboxSong(sound, p.getCenter()));
        }
    }

    public static final class OfGameRenderer {
        public static Object field_78516_c(GameRenderer r) { return r.itemInHandRenderer; }
        public static float field_78530_s(GameRenderer r) { return r.getRenderDistance(); }
        /** isShaderActive, loadShader, stopUseShader */
        public static boolean func_147702_a(GameRenderer r) { return r.currentEffect() != null; }
        public static void func_175069_a(GameRenderer r, ResourceLocation effect) { r.loadEffect(effect); }
        public static void func_181022_b(GameRenderer r) { r.shutdownEffect(); }
        public static Entity field_78528_u(GameRenderer r) { return Minecraft.getInstance().crosshairPickEntity; }
    }

    public static final class OfEntityRenderer {
        /** isRenderShadow, isDebugBoundingBox */
        public static boolean func_178627_a(EntityRenderDispatcher r) { return Minecraft.getInstance().options.entityShadows().get(); }
        public static void func_178633_a(EntityRenderDispatcher r, boolean v) { r.setRenderShadow(v); }
        public static boolean func_178634_b(EntityRenderDispatcher r) { return r.shouldRenderHitBoxes(); }
        public static void func_178629_b(EntityRenderDispatcher r, boolean v) { r.setRenderHitBoxes(v); }
        public static Object func_78713_a(EntityRenderDispatcher r, Entity e) { return r.getRenderer(e); }
        public static Entity field_147941_i(EntityRenderDispatcher r) { return Minecraft.getInstance().crosshairPickEntity; }
    }

    public static final class OfController {
        public static Object field_78779_k(MultiPlayerGameMode c) { return c.getPlayerMode(); }
        public static boolean field_78778_j(MultiPlayerGameMode c) { return c.isDestroying(); }
        public static boolean func_78747_a(MultiPlayerGameMode c) { return LegacyClientMembers.OfController.func_178887_k(c); }
        public static boolean func_78749_i(MultiPlayerGameMode c) { return c.getPlayerMode().isCreative(); }
    }

    public static final class OfClientLevel {
        public static Entity func_73028_b(ClientLevel w, int id) { Entity e = w.getEntity(id); if (e != null) w.removeEntity(id, Entity.RemovalReason.DISCARDED); return e; }
        public static boolean func_180503_b(ClientLevel w, BlockPos p, net.minecraft.world.level.block.state.BlockState s) { return w.setBlock(p, s, 19); }
    }

    public static final class OfParticles {
        public static String func_78869_b(ParticleEngine e) { return e.countParticles(); }
    }
}
