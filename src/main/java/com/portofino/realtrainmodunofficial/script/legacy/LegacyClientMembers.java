package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.input.Keyboard;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** 画面側だけにあるクラスの func_xxx / field_xxx。サーバーでは読み込まない。 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyClientMembers {
    private LegacyClientMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Minecraft.class, OfMinecraft.class, MinecraftStatics.class);
        registry.add(Options.class, OfOptions.class, null);
        registry.add(KeyMapping.class, OfKey.class, null);
        registry.add(LocalPlayer.class, OfLocalPlayer.class, null);
        registry.add(Input.class, OfInput.class, null);
        registry.add(GameRenderer.class, OfGameRenderer.class, null);
        registry.add(Gui.class, OfGui.class, null);
        registry.add(ChatComponent.class, OfChat.class, null);
        registry.add(SoundManager.class, OfSounds.class, null);
        registry.add(MultiPlayerGameMode.class, OfController.class, null);
        registry.add(EntityRenderDispatcher.class, OfEntityRenderer.class, EntityRendererStatics.class);
        registry.add(BlockEntityRenderDispatcher.class, null, BlockEntityRendererStatics.class);
        registry.add(net.minecraft.server.packs.resources.ResourceManager.class, OfResources.class, null);
        registry.add(LegacyResource.class, OfResource.class, null);
        registry.add(Camera.class, null, CameraStatics.class);
    }

    static Class<?> minecraftType() {
        return Minecraft.class;
    }

    /** 互換クラス Minecraft.xxxCompat の中身のクラス。違えば null */
    static Class<?> actualType(Class<?> type) {
        return type == jp.ngt.mccompat.Minecraft.class ? Minecraft.class
            : type == jp.ngt.mccompat.Minecraft.GameSettingsCompat.class ? Options.class
            : type == jp.ngt.mccompat.Minecraft.FontRendererCompat.class ? Font.class
            : type == jp.ngt.mccompat.Minecraft.EntityRendererCompat.class ? GameRenderer.class
            : type == jp.ngt.mccompat.Minecraft.GuiIngameCompat.class ? Gui.class
            : type == jp.ngt.mccompat.Minecraft.GuiNewChatCompat.class ? ChatComponent.class
            : type == jp.ngt.mccompat.Minecraft.SoundHandlerCompat.class ? SoundManager.class
            : type == jp.ngt.mccompat.Minecraft.TextureManagerCompat.class ? TextureManager.class
            : type == jp.ngt.mccompat.Minecraft.LanguageManagerCompat.class ? LanguageManager.class : null;
    }

    static Object unwrap(Object value) {
        Class<?> type = value.getClass();
        Minecraft mc = Minecraft.getInstance();
        return type == jp.ngt.mccompat.Minecraft.class ? mc
            : type == jp.ngt.mccompat.Minecraft.GameSettingsCompat.class ? mc.options
            : type == jp.ngt.mccompat.Minecraft.FontRendererCompat.class ? mc.font
            : type == jp.ngt.mccompat.Minecraft.EntityRendererCompat.class ? mc.gameRenderer
            : type == jp.ngt.mccompat.Minecraft.GuiIngameCompat.class ? mc.gui
            : type == jp.ngt.mccompat.Minecraft.GuiNewChatCompat.class ? mc.gui.getChat()
            : type == jp.ngt.mccompat.Minecraft.SoundHandlerCompat.class ? mc.getSoundManager()
            : type == jp.ngt.mccompat.Minecraft.TextureManagerCompat.class ? mc.getTextureManager()
            : type == jp.ngt.mccompat.Minecraft.LanguageManagerCompat.class ? mc.getLanguageManager() : value;
    }

    private static float partialTicks() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    static Iterable<Entity> entities(Level level) {
        return level instanceof ClientLevel client ? client.entitiesForRendering() : java.util.List.of();
    }

    static void redraw(int x1, int y1, int z1, int x2, int y2, int z2) {
        Minecraft.getInstance().levelRenderer.setBlocksDirty(x1, y1, z1, x2, y2, z2);
    }

    static float sunBrightness(Level level, float partialTicks) {
        return level instanceof ClientLevel client ? client.getSkyDarken(partialTicks) : 1.0F;
    }

    static float starBrightness(Level level, float partialTicks) {
        return level instanceof ClientLevel client ? client.getStarBrightness(partialTicks) : 0.0F;
    }

    static Vec3 skyColor(Level level, Entity entity, float partialTicks) {
        Vec3 from = entity == null ? Minecraft.getInstance().gameRenderer.getMainCamera().getPosition() : entity.position();
        return level instanceof ClientLevel client ? client.getSkyColor(from, partialTicks) : Vec3.ZERO;
    }

    static Vec3 cloudColor(Level level, float partialTicks) {
        return level instanceof ClientLevel client ? client.getCloudColor(partialTicks) : new Vec3(1.0D, 1.0D, 1.0D);
    }

    static int blockColor(BlockState state, Level level, BlockPos pos) {
        int color = Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
        return color == -1 ? 0xFFFFFF : color;
    }

    static net.minecraft.core.Registry<net.minecraft.world.level.biome.Biome> biomes() {
        return Minecraft.getInstance().level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
    }

    /** net.minecraft.util.Timer */
    public static final class TimerCompat {
        /** renderPartialTicks (1.7.10 / 1.12.2) */
        public float getField_74281_c() { return partialTicks(); }
        public float getField_194147_b() { return partialTicks(); }
        /** elapsedPartialTicks */
        public float getField_74279_e() { return Minecraft.getInstance().getTimer().getRealtimeDeltaTicks(); }
        public float getField_194148_c() { return Minecraft.getInstance().getTimer().getRealtimeDeltaTicks(); }
        /** elapsedTicks / ticksPerSecond / timerSpeed */
        public int getField_74280_b() { return 1; }
        public float getField_74282_a() { return 20.0F; }
        public float getField_74278_d() { return 1.0F; }
    }

    private static final TimerCompat TIMER = new TimerCompat();

    public static final class OfMinecraft {
        /** timer */
        public static Object field_71428_T(Minecraft mc) { return TIMER; }
        /** inGameHasFocus */
        public static boolean field_71415_G(Minecraft mc) { return mc.mouseHandler.isMouseGrabbed(); }
        /** isGamePaused / func_147113_T */
        public static boolean field_71445_n(Minecraft mc) { return mc.isPaused(); }
        /** renderEngine */
        public static Object field_71446_o(Minecraft mc) { return jp.ngt.mccompat.Minecraft.func_71410_x().func_110434_K(); }
        /** session */
        public static Object field_71449_j(Minecraft mc) { return mc.getUser(); }
        /** renderViewEntity */
        public static Entity field_71451_h(Minecraft mc) { return mc.getCameraEntity(); }
        public static void field_71451_h(Minecraft mc, Entity e) { mc.setCameraEntity(e); }
        /** theIntegratedServer */
        public static Object field_71437_Z(Minecraft mc) { return mc.getSingleplayerServer(); }
        /** currentServerData */
        public static Object field_71422_O(Minecraft mc) { return mc.getCurrentServer(); }
        /** mcProfiler */
        public static Object field_71424_I(Minecraft mc) { return mc.getProfiler(); }
        /** debugFPS / getDebugFPS */
        public static int field_71470_ab(Minecraft mc) { return mc.getFps(); }
        /** fullscreen */
        public static boolean field_71431_Q(Minecraft mc) { return mc.getWindow().isFullscreen(); }
        public static boolean func_71372_G(Minecraft mc) { return mc.getWindow().isFullscreen(); }
        public static void func_71352_k(Minecraft mc) { mc.getWindow().toggleFullScreen(); }
        /** running */
        public static boolean field_71425_J(Minecraft mc) { return mc.isRunning(); }
        /** renderManager / renderItem */
        public static Object field_175616_W(Minecraft mc) { return mc.getEntityRenderDispatcher(); }
        public static Object field_175621_X(Minecraft mc) { return mc.getItemRenderer(); }
        /** getResourceManager */
        public static Object func_110442_L(Minecraft mc) { return mc.getResourceManager(); }
        public static Object field_110451_am(Minecraft mc) { return mc.getResourceManager(); }
        /** getTextureMapBlocks */
        public static Object func_147117_R(Minecraft mc) { return mc.getModelManager().getAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS); }
        /** getRenderPartialTicks / getTickLength */
        public static float func_184121_ak(Minecraft mc) { return partialTicks(); }
        public static float func_193989_ak(Minecraft mc) { return mc.getTimer().getRealtimeDeltaTicks(); }
        /** addScheduledTask / isCallingFromMinecraftThread */
        public static Object func_152344_a(Minecraft mc, Runnable task) { mc.execute(task); return null; }
        public static boolean func_152345_ab(Minecraft mc) { return mc.isSameThread(); }
        /** refreshResources */
        public static void func_110436_a(Minecraft mc) { mc.reloadResourcePacks(); }
        /** isUnicode */
        public static boolean func_152349_b(Minecraft mc) { return mc.isEnforceUnicode(); }
        /** setIngameFocus / setIngameNotInFocus */
        public static void func_71381_h(Minecraft mc) { mc.mouseHandler.grabMouse(); }
        public static void func_71364_i(Minecraft mc) { mc.mouseHandler.releaseMouse(); }
        /** getDebugFPS */
        public static int func_175610_ah(Minecraft mc) { return mc.getFps(); }
        /** getLimitFramerate */
        public static int func_90020_K(Minecraft mc) { return mc.options.framerateLimit().get(); }
    }

    public static final class MinecraftStatics {
        /** getMinecraft / getSystemTime */
        public static Object func_71410_x() { return jp.ngt.mccompat.Minecraft.func_71410_x(); }
        public static long func_71386_F() { return System.nanoTime() / 1000000L; }
        /** getDebugFPS / getGLMaximumTextureSize */
        public static int func_175610_ah() { return Minecraft.getInstance().getFps(); }
        public static int func_71369_N() { return com.mojang.blaze3d.systems.RenderSystem.maxSupportedTextureSize(); }
        /** isGuiEnabled / isFancyGraphicsEnabled / isAmbientOcclusionEnabled */
        public static boolean func_71382_s() { return !Minecraft.getInstance().options.hideGui; }
        public static boolean func_71375_t() { return OfOptions.field_74347_j(Minecraft.getInstance().options); }
        public static boolean func_71379_u() { return Minecraft.getInstance().options.ambientOcclusion().get(); }
        /** isJvm64bit */
        public static boolean func_147122_X() { return true; }
    }

    public static final class OfOptions {
        /** renderDistanceChunks */
        public static int field_151451_c(Options o) { return o.renderDistance().get(); }
        public static void field_151451_c(Options o, int v) { o.renderDistance().set(v); }
        /** fancyGraphics */
        public static boolean field_74347_j(Options o) { return o.graphicsMode().get() != GraphicsStatus.FAST; }
        /** ambientOcclusion (0 切 / 2 最大) */
        public static int field_74348_k(Options o) { return o.ambientOcclusion().get() ? 2 : 0; }
        /** gammaSetting / fovSetting / mouseSensitivity / saturation */
        public static float field_74333_Y(Options o) { return o.gamma().get().floatValue(); }
        public static float field_74334_X(Options o) { return o.fov().get(); }
        public static float field_74341_c(Options o) { return o.sensitivity().get().floatValue(); }
        public static float field_151452_as(Options o) { return 0.0F; }
        /** guiScale / particleSetting / limitFramerate / mipmapLevels */
        public static int field_74335_Z(Options o) { return o.guiScale().get(); }
        public static int field_74362_aa(Options o) { return o.particles().get().getId(); }
        public static int field_74350_i(Options o) { return o.framerateLimit().get(); }
        public static int field_151442_I(Options o) { return o.mipmapLevels().get(); }
        /** viewBobbing / enableVsync / fullScreen / invertMouse / touchscreen */
        public static boolean field_74336_f(Options o) { return o.bobView().get(); }
        public static boolean field_74352_v(Options o) { return o.enableVsync().get(); }
        public static boolean field_74353_u(Options o) { return o.fullscreen().get(); }
        public static boolean field_74338_d(Options o) { return o.invertYMouse().get(); }
        public static boolean field_85185_A(Options o) { return o.touchscreen().get(); }
        /** anaglyph / fboEnable / advancedOpengl */
        public static boolean field_74337_g(Options o) { return false; }
        public static boolean field_151448_g(Options o) { return true; }
        public static boolean field_74349_h(Options o) { return false; }
        /** useVbo / entityShadows / forceUnicodeFont / reducedDebugInfo */
        public static boolean field_178881_t(Options o) { return true; }
        public static boolean field_181151_V(Options o) { return o.entityShadows().get(); }
        public static boolean field_151455_aw(Options o) { return o.forceUnicodeFont().get(); }
        public static boolean field_178879_v(Options o) { return o.reducedDebugInfo().get(); }
        /** clouds / shouldRenderClouds */
        public static int func_181147_e(Options o) { return o.getCloudsType().getId(); }
        public static boolean func_74309_c(Options o) { return o.getCloudsType() != net.minecraft.client.CloudStatus.OFF; }
        /** thirdPersonView */
        public static int field_74320_O(Options o) { return o.getCameraType().ordinal(); }
        public static void field_74320_O(Options o, int v) { o.setCameraType(CameraType.values()[Math.floorMod(v, 3)]); }
        /** showDebugInfo */
        public static boolean field_74330_P(Options o) { return Minecraft.getInstance().getDebugOverlay().showDebugScreen(); }
        public static boolean field_74329_Q(Options o) { return false; }
        /** debugCamEnable */
        public static boolean field_74325_U(Options o) { return false; }
        /** difficulty */
        public static Object field_74318_M(Options o) { return Minecraft.getInstance().level == null ? net.minecraft.world.Difficulty.NORMAL : Minecraft.getInstance().level.getDifficulty(); }
        /** chatScale / chatWidth / chatOpacity */
        public static float field_96691_E(Options o) { return o.chatScale().get().floatValue(); }
        public static float field_96692_F(Options o) { return o.chatWidth().get().floatValue(); }
        public static float field_74357_r(Options o) { return o.chatOpacity().get().floatValue(); }
        /** getSoundLevel */
        public static float func_151438_a(Options o, net.minecraft.sounds.SoundSource source) { return o.getSoundSourceVolume(source); }
        public static float func_186711_a(Options o, net.minecraft.sounds.SoundSource source) { return o.getSoundSourceVolume(source); }
        /** language */
        public static String field_74363_ab(Options o) { return o.languageCode; }
    }

    public static final class OfKey {
        /** getKeyCode (LWJGL 2 の番号。マウスは -100 + ボタン) */
        public static int func_151463_i(KeyMapping k) {
            var key = com.mojang.blaze3d.platform.InputConstants.getKey(k.saveString());
            return key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE ? key.getValue() - 100 : Keyboard.fromGlfw(key.getValue());
        }
        /** getKeyDescription / getKeyCategory */
        public static String func_151464_g(KeyMapping k) { return k.getName(); }
        public static String func_151466_e(KeyMapping k) { return k.getCategory(); }
        /** isPressed / getIsKeyPressed */
        public static boolean func_151468_f(KeyMapping k) { return k.consumeClick(); }
        public static boolean func_151470_d(KeyMapping k) { return k.isDown(); }
        /** pressed */
        public static boolean field_74513_e(KeyMapping k) { return k.isDown(); }
        public static void field_74513_e(KeyMapping k, boolean v) { k.setDown(v); }
    }

    public static final class OfLocalPlayer {
        /** movementInput */
        public static Object field_71158_b(LocalPlayer p) { return p.input; }
        /** sendQueue / connection */
        public static Object field_71174_a(LocalPlayer p) { return p.connection; }
        /** sendChatMessage */
        public static void func_71165_d(LocalPlayer p, String text) { if (text.startsWith("/")) p.connection.sendCommand(text.substring(1)); else p.connection.sendChat(text); }
        /** renderArmYaw / renderArmPitch */
        public static float field_71154_f(LocalPlayer p) { return p.yBob; }
        public static float field_71155_g(LocalPlayer p) { return p.xBob; }
        /** isRidingHorse */
        public static boolean func_110317_t(LocalPlayer p) { return p.jumpableVehicle() != null; }
    }

    public static final class OfInput {
        /** moveStrafe / moveForward / jump / sneak */
        public static float field_78902_a(Input i) { return i.leftImpulse; }
        public static float field_78900_b(Input i) { return i.forwardImpulse; }
        public static float field_192832_b(Input i) { return i.forwardImpulse; }
        public static boolean field_78901_c(Input i) { return i.jumping; }
        public static boolean field_78899_d(Input i) { return i.shiftKeyDown; }
        /** forwardKeyDown / backKeyDown / leftKeyDown / rightKeyDown */
        public static boolean field_187255_c(Input i) { return i.up; }
        public static boolean field_187256_d(Input i) { return i.down; }
        public static boolean field_187257_e(Input i) { return i.left; }
        public static boolean field_187258_f(Input i) { return i.right; }
    }

    public static final class OfGameRenderer {
        /** thirdPersonDistance / cameraZoom / camRoll */
        public static float field_78490_B(GameRenderer r) { return 4.0F; }
        public static double field_78503_V(GameRenderer r) { return 1.0D; }
        public static float field_78495_O(GameRenderer r) { return 0.0F; }
        /** getFOVModifier */
        public static float func_78481_a(GameRenderer r, float partialTicks, boolean useSetting) { return Minecraft.getInstance().options.fov().get(); }
        /** disableLightmap / enableLightmap */
        public static void func_175072_h(GameRenderer r) { }
        public static void func_180436_i(GameRenderer r) { jp.ngt.mccompat.Minecraft.func_71410_x().field_71460_t.func_180436_i(); }
    }

    public static final class OfGui {
        /** setRecordPlaying / setOverlayMessage */
        public static void func_110326_a(Gui g, String text, boolean colors) { g.setOverlayMessage(Component.literal(text), colors); }
        public static void func_175188_a(Gui g, Component text, boolean colors) { g.setOverlayMessage(text, colors); }
        /** displayTitle */
        public static void func_175178_a(Gui g, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
            if (fadeIn >= 0 || stay >= 0 || fadeOut >= 0) g.setTimes(fadeIn, stay, fadeOut);
            if (subtitle != null) g.setSubtitle(Component.literal(subtitle));
            if (title != null) g.setTitle(Component.literal(title));
        }
        /** getUpdateCounter */
        public static int func_73834_c(Gui g) { return g.getGuiTicks(); }
        public static int field_73837_f(Gui g) { return g.getGuiTicks(); }
    }

    public static final class OfChat {
        /** printChatMessage */
        public static void func_146227_a(ChatComponent c, Component text) { c.addMessage(text); }
        public static void func_146234_a(ChatComponent c, Component text, int id) { c.addMessage(text); }
        /** clearChatMessages / getSentMessages */
        public static void func_146231_a(ChatComponent c) { c.clearMessages(true); }
        public static Object func_146238_c(ChatComponent c) { return c.getRecentChat(); }
    }

    public static final class OfSounds {
        /** playSound / playDelayedSound / stopSound / isSoundPlaying */
        public static void func_147682_a(SoundManager s, SoundInstance sound) { s.play(sound); }
        public static void func_147681_a(SoundManager s, SoundInstance sound, int delay) { s.playDelayed(sound, delay); }
        public static void func_147683_b(SoundManager s, SoundInstance sound) { s.stop(sound); }
        public static boolean func_147692_c(SoundManager s, SoundInstance sound) { return s.isActive(sound); }
        /** stopSounds / pauseSounds / resumeSounds */
        public static void func_147690_c(SoundManager s) { s.stop(); }
        public static void func_147689_b(SoundManager s) { s.pause(); }
        public static void func_147687_e(SoundManager s) { s.resume(); }
    }

    public static final class OfController {
        /** isInCreativeMode / getBlockReachDistance / getCurrentGameType */
        public static boolean func_78758_h(MultiPlayerGameMode c) { return c.getPlayerMode().isCreative(); }
        public static float func_78757_d(MultiPlayerGameMode c) { return (float) Minecraft.getInstance().player.blockInteractionRange(); }
        public static Object func_178889_l(MultiPlayerGameMode c) { return c.getPlayerMode(); }
        public static boolean func_178887_k(MultiPlayerGameMode c) { return c.getPlayerMode() == net.minecraft.world.level.GameType.SPECTATOR; }
    }

    private static Vec3 camera() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    public static final class OfEntityRenderer {
        /** viewerPosX / Y / Z */
        public static double field_78730_l(EntityRenderDispatcher r) { return camera().x; }
        public static double field_78731_m(EntityRenderDispatcher r) { return camera().y; }
        public static double field_78728_n(EntityRenderDispatcher r) { return camera().z; }
        /** playerViewX / playerViewY */
        public static float field_78732_j(EntityRenderDispatcher r) { return Minecraft.getInstance().gameRenderer.getMainCamera().getXRot(); }
        public static float field_78735_i(EntityRenderDispatcher r) { return Minecraft.getInstance().gameRenderer.getMainCamera().getYRot(); }
        /** options / livingPlayer / worldObj */
        public static Object field_78733_k(EntityRenderDispatcher r) { return Minecraft.getInstance().options; }
        public static Object field_78734_h(EntityRenderDispatcher r) { return Minecraft.getInstance().getCameraEntity(); }
        public static Object field_78722_g(EntityRenderDispatcher r) { return Minecraft.getInstance().level; }
        /** getDistanceToCamera */
        public static double func_78714_a(EntityRenderDispatcher r, double x, double y, double z) { return camera().distanceToSqr(x, y, z); }
        /** getFontRenderer */
        public static Object func_78716_a(EntityRenderDispatcher r) { return jp.ngt.mccompat.Minecraft.func_71410_x().field_71466_p; }
    }

    public static final class EntityRendererStatics {
        /** instance / renderPosX / Y / Z (1.7.10) */
        public static Object field_78727_a() { return Minecraft.getInstance().getEntityRenderDispatcher(); }
        public static double field_78725_b() { return camera().x; }
        public static double field_78726_c() { return camera().y; }
        public static double field_78723_d() { return camera().z; }
    }

    public static final class BlockEntityRendererStatics {
        /** instance / staticPlayerX / Y / Z */
        public static Object field_147556_a() { return Minecraft.getInstance().getBlockEntityRenderDispatcher(); }
        public static double field_147554_b() { return camera().x; }
        public static double field_147555_c() { return camera().y; }
        public static double field_147552_d() { return camera().z; }
    }

    /** ActiveRenderInfo */
    public static final class CameraStatics {
        private static double yaw() { return Math.toRadians(Minecraft.getInstance().gameRenderer.getMainCamera().getYRot()); }
        private static double pitch() { return Math.toRadians(Minecraft.getInstance().gameRenderer.getMainCamera().getXRot()); }
        /** rotationX / XZ / Z / YZ / XY */
        public static float field_74588_d() { return (float) Math.cos(yaw()); }
        public static float field_74589_e() { return (float) Math.cos(pitch()); }
        public static float field_74586_f() { return (float) Math.sin(yaw()); }
        public static float field_74587_g() { return (float) (-Math.sin(yaw()) * Math.sin(pitch())); }
        public static float field_74596_h() { return (float) (Math.cos(yaw()) * Math.sin(pitch())); }
        public static float func_178808_b() { return field_74588_d(); }
        public static float func_178809_c() { return field_74589_e(); }
        public static float func_178803_d() { return field_74586_f(); }
        public static float func_178805_e() { return field_74587_g(); }
        public static float func_178807_f() { return field_74596_h(); }
    }

    /** IResource。パックの中のファイルも読めるように中身を持つ */
    public record LegacyResource(net.minecraft.resources.ResourceLocation location, byte[] data) {
    }

    public static final class OfResources {
        /** getResource */
        public static Object func_110536_a(net.minecraft.server.packs.resources.ResourceManager manager,
                                           net.minecraft.resources.ResourceLocation location) throws java.io.IOException {
            var found = manager.getResource(location);
            try (java.io.InputStream stream = found.isPresent() ? found.get().open()
                    : jp.ngt.ngtlib.io.NGTFileLoader.getInputStream(location)) {
                if (stream == null) {
                    throw new java.io.FileNotFoundException(location.toString());
                }
                return new LegacyResource(location, stream.readAllBytes());
            }
        }
        /** getResourceDomains */
        public static java.util.Set<String> func_135055_a(net.minecraft.server.packs.resources.ResourceManager manager) { return manager.getNamespaces(); }
    }

    public static final class OfResource {
        /** getInputStream / getResourceLocation */
        public static java.io.InputStream func_110527_b(LegacyResource r) { return new java.io.ByteArrayInputStream(r.data()); }
        public static net.minecraft.resources.ResourceLocation func_177241_a(LegacyResource r) { return r.location(); }
    }
}
