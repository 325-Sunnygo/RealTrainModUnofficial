package com.portofino.realtrainmodunofficial.script.legacy;

/** 自動生成: SRG 名の対応表 (画面側) */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedClient0 {
    private GeneratedClient0() {
    }

    public static final class blaze3d_pipeline_RenderTarget {
        public static int field_147622_a(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.width;}
        public static void field_147622_a(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.width = v;}
        public static int field_147620_b(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.height;}
        public static void field_147620_b(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.height = v;}
        public static int field_147621_c(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.viewWidth;}
        public static void field_147621_c(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.viewWidth = v;}
        public static int field_147618_d(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.viewHeight;}
        public static void field_147618_d(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.viewHeight = v;}
        public static boolean field_147619_e(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.useDepth;}
        public static int field_147616_f(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.frameBufferId;}
        public static void field_147616_f(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.frameBufferId = v;}
        public static int field_147623_j(com.mojang.blaze3d.pipeline.RenderTarget o) {return o.filterMode;}
        public static void field_147623_j(com.mojang.blaze3d.pipeline.RenderTarget o, int v) {o.filterMode = v;}
        public static void func_147608_a(com.mojang.blaze3d.pipeline.RenderTarget o) throws Throwable {o.destroyBuffers();}
        public static void func_147604_a(com.mojang.blaze3d.pipeline.RenderTarget o, float a0, float a1, float a2, float a3) throws Throwable {o.setClearColor(a0, a1, a2, a3);}
        public static void func_147607_a(com.mojang.blaze3d.pipeline.RenderTarget o, int a0) throws Throwable {o.setFilterMode(a0);}
        public static void func_147615_c(com.mojang.blaze3d.pipeline.RenderTarget o, int a0, int a1) throws Throwable {o.blitToScreen(a0, a1);}
        public static void func_147610_a(com.mojang.blaze3d.pipeline.RenderTarget o, boolean a0) throws Throwable {o.bindWrite(a0);}
        public static void func_147611_b(com.mojang.blaze3d.pipeline.RenderTarget o) throws Throwable {o.checkStatus();}
        public static void func_147612_c(com.mojang.blaze3d.pipeline.RenderTarget o) throws Throwable {o.bindRead();}
        public static void func_178038_a(com.mojang.blaze3d.pipeline.RenderTarget o, int a0, int a1, boolean a2) throws Throwable {o.blitToScreen(a0, a1, a2);}
        public static void func_147606_d(com.mojang.blaze3d.pipeline.RenderTarget o) throws Throwable {o.unbindRead();}
        public static void func_147609_e(com.mojang.blaze3d.pipeline.RenderTarget o) throws Throwable {o.unbindWrite();}
    }

    public static final class blaze3d_platform_GlStateManager_LogicOp {
        public static int field_187370_q(com.mojang.blaze3d.platform.GlStateManager.LogicOp o) {return o.value;}
    }

    public static final class blaze3d_shaders_AbstractUniform {
        public static void func_148090_a(com.mojang.blaze3d.shaders.AbstractUniform o, float a0) throws Throwable {o.set(a0);}
        public static void func_148087_a(com.mojang.blaze3d.shaders.AbstractUniform o, float a0, float a1) throws Throwable {o.set(a0, a1);}
        public static void func_148095_a(com.mojang.blaze3d.shaders.AbstractUniform o, float a0, float a1, float a2) throws Throwable {o.set(a0, a1, a2);}
        public static void func_148081_a(com.mojang.blaze3d.shaders.AbstractUniform o, float a0, float a1, float a2, float a3) throws Throwable {o.set(a0, a1, a2, a3);}
        public static void func_148083_a(com.mojang.blaze3d.shaders.AbstractUniform o, int a0, int a1, int a2, int a3) throws Throwable {o.setSafe(a0, a1, a2, a3);}
        public static void func_148097_a(com.mojang.blaze3d.shaders.AbstractUniform o, float[] a0) throws Throwable {o.set(a0);}
        public static void func_148092_b(com.mojang.blaze3d.shaders.AbstractUniform o, float a0, float a1, float a2, float a3) throws Throwable {o.setSafe(a0, a1, a2, a3);}
    }

    public static final class blaze3d_shaders_BlendMode {
        public static void func_148109_a(com.mojang.blaze3d.shaders.BlendMode o) throws Throwable {o.apply();}
        public static boolean func_148111_b(com.mojang.blaze3d.shaders.BlendMode o) throws Throwable {return o.isOpaque();}
    }

    public static final class blaze3d_shaders_BlendMode_S {
        public static int func_148108_a(java.lang.String a0) throws Throwable {return com.mojang.blaze3d.shaders.BlendMode.stringToBlendFunc(a0);}
        public static int func_148107_b(java.lang.String a0) throws Throwable {return com.mojang.blaze3d.shaders.BlendMode.stringToBlendFactor(a0);}
    }

    public static final class blaze3d_shaders_Program {
        public static java.lang.String func_148055_a(com.mojang.blaze3d.shaders.Program o) throws Throwable {return o.getName();}
    }

    public static final class blaze3d_shaders_Program_Type {
        public static java.lang.String func_148062_a(com.mojang.blaze3d.shaders.Program.Type o) throws Throwable {return o.getName();}
        public static java.lang.String func_148063_b(com.mojang.blaze3d.shaders.Program.Type o) throws Throwable {return o.getExtension();}
        public static java.util.Map func_148064_d(com.mojang.blaze3d.shaders.Program.Type o) throws Throwable {return o.getPrograms();}
    }

    public static final class blaze3d_shaders_ProgramManager_S {
        public static int func_148078_c() throws Throwable {return com.mojang.blaze3d.shaders.ProgramManager.createProgram();}
    }

    public static final class blaze3d_shaders_Uniform {
        public static java.lang.String func_148086_a(com.mojang.blaze3d.shaders.Uniform o) throws Throwable {return o.getName();}
        public static void func_148090_a(com.mojang.blaze3d.shaders.Uniform o, float a0) throws Throwable {o.set(a0);}
        public static void func_148087_a(com.mojang.blaze3d.shaders.Uniform o, float a0, float a1) throws Throwable {o.set(a0, a1);}
        public static void func_148095_a(com.mojang.blaze3d.shaders.Uniform o, float a0, float a1, float a2) throws Throwable {o.set(a0, a1, a2);}
        public static void func_148081_a(com.mojang.blaze3d.shaders.Uniform o, float a0, float a1, float a2, float a3) throws Throwable {o.set(a0, a1, a2, a3);}
        public static void func_148084_b(com.mojang.blaze3d.shaders.Uniform o, int a0) throws Throwable {o.setLocation(a0);}
        public static void func_148083_a(com.mojang.blaze3d.shaders.Uniform o, int a0, int a1, int a2, int a3) throws Throwable {o.setSafe(a0, a1, a2, a3);}
        public static void func_148097_a(com.mojang.blaze3d.shaders.Uniform o, float[] a0) throws Throwable {o.set(a0);}
        public static void func_148093_b(com.mojang.blaze3d.shaders.Uniform o) throws Throwable {o.upload();}
        public static void func_148092_b(com.mojang.blaze3d.shaders.Uniform o, float a0, float a1, float a2, float a3) throws Throwable {o.setSafe(a0, a1, a2, a3);}
    }

    public static final class blaze3d_shaders_Uniform_S {
        public static int func_148085_a(java.lang.String a0) throws Throwable {return com.mojang.blaze3d.shaders.Uniform.getTypeFromString(a0);}
    }

    public static final class blaze3d_vertex_DefaultVertexFormat_S {
        public static com.mojang.blaze3d.vertex.VertexFormat field_176600_a() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181704_d() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.PARTICLE;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181705_e() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181706_f() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181707_g() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181709_i() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR;}
        public static com.mojang.blaze3d.vertex.VertexFormat field_181712_l() {return com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL;}
    }

    public static final class blaze3d_vertex_Tesselator_S {
        public static com.mojang.blaze3d.vertex.Tesselator func_178181_a() throws Throwable {return com.mojang.blaze3d.vertex.Tesselator.getInstance();}
    }

    public static final class blaze3d_vertex_VertexBuffer {
        public static void func_177359_a(com.mojang.blaze3d.vertex.VertexBuffer o) throws Throwable {o.bind();}
    }

    public static final class blaze3d_vertex_VertexBuffer_S {
        public static void func_177361_b() throws Throwable {com.mojang.blaze3d.vertex.VertexBuffer.unbind();}
    }

    public static final class blaze3d_vertex_VertexFormat {
        public static int func_177338_f(com.mojang.blaze3d.vertex.VertexFormat o) throws Throwable {return o.getVertexSize();}
    }

    public static final class client_HotbarManager {
        public static void func_192564_b(net.minecraft.client.HotbarManager o) throws Throwable {o.save();}
        public static net.minecraft.client.player.inventory.Hotbar func_192563_a(net.minecraft.client.HotbarManager o, int a0) throws Throwable {return o.get(a0);}
    }

    public static final class client_KeyMapping {
        public static boolean func_151470_d(net.minecraft.client.KeyMapping o) throws Throwable {return o.isDown();}
        public static java.lang.String func_151466_e(net.minecraft.client.KeyMapping o) throws Throwable {return o.getCategory();}
        public static boolean func_151468_f(net.minecraft.client.KeyMapping o) throws Throwable {return o.consumeClick();}
        public static java.lang.String func_151464_g(net.minecraft.client.KeyMapping o) throws Throwable {return o.getName();}
    }

    public static final class client_KeyMapping_S {
        public static void func_186704_a() throws Throwable {net.minecraft.client.KeyMapping.setAll();}
        public static java.util.function.Supplier func_193626_b(java.lang.String a0) throws Throwable {return net.minecraft.client.KeyMapping.createNameSupplier(a0);}
        public static void func_74506_a() throws Throwable {net.minecraft.client.KeyMapping.releaseAll();}
        public static void func_74508_b() throws Throwable {net.minecraft.client.KeyMapping.resetMapping();}
    }

    public static final class client_Minecraft {
        public static net.minecraft.client.renderer.LevelRenderer field_71438_f(net.minecraft.client.Minecraft o) {return o.levelRenderer;}
        public static net.minecraft.client.particle.ParticleEngine field_71452_i(net.minecraft.client.Minecraft o) {return o.particleEngine;}
        public static net.minecraft.client.gui.Font field_71466_p(net.minecraft.client.Minecraft o) {return o.font;}
        public static net.minecraft.client.renderer.GameRenderer field_71460_t(net.minecraft.client.Minecraft o) {return o.gameRenderer;}
        public static net.minecraft.client.renderer.debug.DebugRenderer field_184132_p(net.minecraft.client.Minecraft o) {return o.debugRenderer;}
        public static net.minecraft.client.gui.Gui field_71456_v(net.minecraft.client.Minecraft o) {return o.gui;}
        public static net.minecraft.client.Options field_71474_y(net.minecraft.client.Minecraft o) {return o.options;}
        public static jp.ngt.mccompat.client.MouseHelperCompat field_71417_B(net.minecraft.client.Minecraft o) {return jp.ngt.mccompat.client.MouseHelperCompat.INSTANCE;}
        public static java.io.File field_71412_D(net.minecraft.client.Minecraft o) {return o.gameDirectory;}
        public static net.minecraft.client.multiplayer.MultiPlayerGameMode field_71442_b(net.minecraft.client.Minecraft o) {return o.gameMode;}
        public static void field_71442_b(net.minecraft.client.Minecraft o, net.minecraft.client.multiplayer.MultiPlayerGameMode v) {o.gameMode = v;}
        public static net.minecraft.client.multiplayer.ClientLevel field_71441_e(net.minecraft.client.Minecraft o) {return o.level;}
        public static void field_71441_e(net.minecraft.client.Minecraft o, net.minecraft.client.multiplayer.ClientLevel v) {o.level = v;}
        public static net.minecraft.client.player.LocalPlayer field_71439_g(net.minecraft.client.Minecraft o) {return o.player;}
        public static void field_71439_g(net.minecraft.client.Minecraft o, net.minecraft.client.player.LocalPlayer v) {o.player = v;}
        public static net.minecraft.world.entity.Entity field_175622_Z(net.minecraft.client.Minecraft o) {return o.cameraEntity;}
        public static void field_175622_Z(net.minecraft.client.Minecraft o, net.minecraft.world.entity.Entity v) {o.cameraEntity = v;}
        public static net.minecraft.world.entity.Entity field_147125_j(net.minecraft.client.Minecraft o) {return o.crosshairPickEntity;}
        public static void field_147125_j(net.minecraft.client.Minecraft o, net.minecraft.world.entity.Entity v) {o.crosshairPickEntity = v;}
        public static net.minecraft.world.phys.HitResult field_71476_x(net.minecraft.client.Minecraft o) {return o.hitResult;}
        public static void field_71476_x(net.minecraft.client.Minecraft o, net.minecraft.world.phys.HitResult v) {o.hitResult = v;}
        public static boolean field_71454_w(net.minecraft.client.Minecraft o) {return o.noRender;}
        public static void field_71454_w(net.minecraft.client.Minecraft o, boolean v) {o.noRender = v;}
        public static net.minecraft.client.gui.screens.Screen field_71462_r(net.minecraft.client.Minecraft o) {return o.screen;}
        public static void field_71462_r(net.minecraft.client.Minecraft o, net.minecraft.client.gui.screens.Screen v) {o.screen = v;}
        public static java.lang.String field_71426_K(net.minecraft.client.Minecraft o) {return o.fpsString;}
        public static void field_71426_K(net.minecraft.client.Minecraft o, java.lang.String v) {o.fpsString = v;}
        public static boolean field_175612_E(net.minecraft.client.Minecraft o) {return o.smartCull;}
        public static void field_175612_E(net.minecraft.client.Minecraft o, boolean v) {o.smartCull = v;}
        public static void func_71383_b(net.minecraft.client.Minecraft o, int a0) throws Throwable {o.debugFpsMeterKeyPress(a0);}
        public static void func_175607_a(net.minecraft.client.Minecraft o, net.minecraft.world.entity.Entity a0) throws Throwable {o.setCameraEntity(a0);}
        public static void func_147108_a(net.minecraft.client.Minecraft o, net.minecraft.client.gui.screens.Screen a0) throws Throwable {o.setScreen(a0);}
        public static void func_71404_a(net.minecraft.client.Minecraft o, net.minecraft.CrashReport a0) throws Throwable {o.delayCrash(a0);}
        public static net.minecraft.CrashReport func_71396_d(net.minecraft.client.Minecraft o, net.minecraft.CrashReport a0) throws Throwable {return o.fillReport(a0);}
        public static void func_71385_j(net.minecraft.client.Minecraft o, boolean a0) throws Throwable {o.pauseGame(a0);}
        public static void func_99999_d(net.minecraft.client.Minecraft o) throws Throwable {o.run();}
        public static com.mojang.blaze3d.pipeline.RenderTarget func_147110_a(net.minecraft.client.Minecraft o) throws Throwable {return o.getMainRenderTarget();}
        public static java.lang.String func_175600_c(net.minecraft.client.Minecraft o) throws Throwable {return o.getLaunchedVersion();}
        public static java.lang.String func_184123_d(net.minecraft.client.Minecraft o) throws Throwable {return o.getVersionType();}
        public static net.minecraft.world.level.storage.LevelStorageSource func_71359_d(net.minecraft.client.Minecraft o) throws Throwable {return o.getLevelSource();}
        public static void func_71405_e(net.minecraft.client.Minecraft o) throws Throwable {o.destroy();}
        public static void func_71400_g(net.minecraft.client.Minecraft o) throws Throwable {o.stop();}
        public static net.minecraft.client.sounds.MusicManager func_181535_r(net.minecraft.client.Minecraft o) throws Throwable {return o.getMusicManager();}
        public static void func_71407_l(net.minecraft.client.Minecraft o) throws Throwable {o.tick();}
        public static boolean func_71355_q(net.minecraft.client.Minecraft o) throws Throwable {return o.isDemo();}
        public static net.minecraft.client.multiplayer.ClientPacketListener func_147114_u(net.minecraft.client.Minecraft o) throws Throwable {return o.getConnection();}
        public static net.minecraft.client.multiplayer.ServerData func_147104_D(net.minecraft.client.Minecraft o) throws Throwable {return o.getCurrentServer();}
        public static boolean func_71387_A(net.minecraft.client.Minecraft o) throws Throwable {return o.isLocalServer();}
        public static boolean func_71356_B(net.minecraft.client.Minecraft o) throws Throwable {return o.hasSingleplayerServer();}
        public static net.minecraft.client.server.IntegratedServer func_71401_C(net.minecraft.client.Minecraft o) throws Throwable {return o.getSingleplayerServer();}
        public static net.minecraft.client.User func_110432_I(net.minecraft.client.Minecraft o) throws Throwable {return o.getUser();}
        public static java.net.Proxy func_110437_J(net.minecraft.client.Minecraft o) throws Throwable {return o.getProxy();}
        public static net.minecraft.client.renderer.texture.TextureManager func_110434_K(net.minecraft.client.Minecraft o) throws Throwable {return o.getTextureManager();}
        public static net.minecraft.client.resources.language.LanguageManager func_135016_M(net.minecraft.client.Minecraft o) throws Throwable {return o.getLanguageManager();}
        public static boolean func_147113_T(net.minecraft.client.Minecraft o) throws Throwable {return o.isPaused();}
        public static net.minecraft.client.sounds.SoundManager func_147118_V(net.minecraft.client.Minecraft o) throws Throwable {return o.getSoundManager();}
        public static com.mojang.authlib.minecraft.MinecraftSessionService func_152347_ac(net.minecraft.client.Minecraft o) throws Throwable {return o.getMinecraftSessionService();}
        public static net.minecraft.client.resources.SkinManager func_152342_ad(net.minecraft.client.Minecraft o) throws Throwable {return o.getSkinManager();}
        public static net.minecraft.world.entity.Entity func_175606_aa(net.minecraft.client.Minecraft o) throws Throwable {return o.getCameraEntity();}
        public static net.minecraft.client.renderer.block.BlockRenderDispatcher func_175602_ab(net.minecraft.client.Minecraft o) throws Throwable {return o.getBlockRenderer();}
        public static net.minecraft.client.renderer.entity.EntityRenderDispatcher func_175598_ae(net.minecraft.client.Minecraft o) throws Throwable {return o.getEntityRenderDispatcher();}
        public static net.minecraft.client.renderer.entity.ItemRenderer func_175599_af(net.minecraft.client.Minecraft o) throws Throwable {return o.getItemRenderer();}
        public static com.mojang.datafixers.DataFixer func_184126_aj(net.minecraft.client.Minecraft o) throws Throwable {return o.getFixerUpper();}
        public static net.minecraft.client.color.block.BlockColors func_184125_al(net.minecraft.client.Minecraft o) throws Throwable {return o.getBlockColors();}
        public static boolean func_189648_am(net.minecraft.client.Minecraft o) throws Throwable {return o.showOnlyReducedInfo();}
        public static net.minecraft.client.gui.components.toasts.ToastComponent func_193033_an(net.minecraft.client.Minecraft o) throws Throwable {return o.getToasts();}
        public static net.minecraft.client.tutorial.Tutorial func_193032_ao(net.minecraft.client.Minecraft o) throws Throwable {return o.getTutorial();}
    }

    public static final class client_Minecraft_S {
        public static boolean field_142025_a() {return net.minecraft.client.Minecraft.ON_OSX;}
        public static net.minecraft.resources.ResourceLocation field_71464_q() {return net.minecraft.client.Minecraft.ALT_FONT;}
        public static boolean func_71382_s() throws Throwable {return net.minecraft.client.Minecraft.renderNames();}
        public static boolean func_71375_t() throws Throwable {return net.minecraft.client.Minecraft.useFancyGraphics();}
        public static boolean func_71379_u() throws Throwable {return net.minecraft.client.Minecraft.useAmbientOcclusion();}
        public static net.minecraft.client.Minecraft func_71410_x() throws Throwable {return net.minecraft.client.Minecraft.getInstance();}
    }

    public static final class client_Options {
        public static java.util.List field_151453_l(net.minecraft.client.Options o) {return o.resourcePacks;}
        public static void field_151453_l(net.minecraft.client.Options o, java.util.List v) {o.resourcePacks = v;}
        public static java.util.List field_183018_l(net.minecraft.client.Options o) {return o.incompatibleResourcePacks;}
        public static void field_183018_l(net.minecraft.client.Options o, java.util.List v) {o.incompatibleResourcePacks = v;}
        public static boolean field_80005_w(net.minecraft.client.Options o) {return o.hideServerAddress;}
        public static void field_80005_w(net.minecraft.client.Options o, boolean v) {o.hideServerAddress = v;}
        public static boolean field_82882_x(net.minecraft.client.Options o) {return o.advancedItemTooltips;}
        public static void field_82882_x(net.minecraft.client.Options o, boolean v) {o.advancedItemTooltips = v;}
        public static boolean field_82881_y(net.minecraft.client.Options o) {return o.pauseOnLostFocus;}
        public static void field_82881_y(net.minecraft.client.Options o, boolean v) {o.pauseOnLostFocus = v;}
        public static int field_92118_B(net.minecraft.client.Options o) {return o.overrideWidth;}
        public static void field_92118_B(net.minecraft.client.Options o, int v) {o.overrideWidth = v;}
        public static int field_92119_C(net.minecraft.client.Options o) {return o.overrideHeight;}
        public static void field_92119_C(net.minecraft.client.Options o, int v) {o.overrideHeight = v;}
        public static boolean field_181150_U(net.minecraft.client.Options o) {return o.useNativeTransport;}
        public static void field_181150_U(net.minecraft.client.Options o, boolean v) {o.useNativeTransport = v;}
        public static net.minecraft.client.tutorial.TutorialSteps field_193631_S(net.minecraft.client.Options o) {return o.tutorialStep;}
        public static void field_193631_S(net.minecraft.client.Options o, net.minecraft.client.tutorial.TutorialSteps v) {o.tutorialStep = v;}
        public static net.minecraft.client.KeyMapping field_74351_w(net.minecraft.client.Options o) {return o.keyUp;}
        public static net.minecraft.client.KeyMapping field_74370_x(net.minecraft.client.Options o) {return o.keyLeft;}
        public static net.minecraft.client.KeyMapping field_74368_y(net.minecraft.client.Options o) {return o.keyDown;}
        public static net.minecraft.client.KeyMapping field_74366_z(net.minecraft.client.Options o) {return o.keyRight;}
        public static net.minecraft.client.KeyMapping field_74314_A(net.minecraft.client.Options o) {return o.keyJump;}
        public static net.minecraft.client.KeyMapping field_151444_V(net.minecraft.client.Options o) {return o.keySprint;}
        public static net.minecraft.client.KeyMapping field_151445_Q(net.minecraft.client.Options o) {return o.keyInventory;}
        public static net.minecraft.client.KeyMapping field_186718_X(net.minecraft.client.Options o) {return o.keySwapOffhand;}
        public static net.minecraft.client.KeyMapping field_74316_C(net.minecraft.client.Options o) {return o.keyDrop;}
        public static net.minecraft.client.KeyMapping field_74313_G(net.minecraft.client.Options o) {return o.keyUse;}
        public static net.minecraft.client.KeyMapping field_74312_F(net.minecraft.client.Options o) {return o.keyAttack;}
        public static net.minecraft.client.KeyMapping field_74322_I(net.minecraft.client.Options o) {return o.keyPickItem;}
        public static net.minecraft.client.KeyMapping field_74310_D(net.minecraft.client.Options o) {return o.keyChat;}
        public static net.minecraft.client.KeyMapping field_74321_H(net.minecraft.client.Options o) {return o.keyPlayerList;}
        public static net.minecraft.client.KeyMapping field_74323_J(net.minecraft.client.Options o) {return o.keyCommand;}
        public static net.minecraft.client.KeyMapping field_151447_Z(net.minecraft.client.Options o) {return o.keyScreenshot;}
        public static net.minecraft.client.KeyMapping field_151457_aa(net.minecraft.client.Options o) {return o.keyTogglePerspective;}
        public static net.minecraft.client.KeyMapping field_151458_ab(net.minecraft.client.Options o) {return o.keySmoothCamera;}
        public static net.minecraft.client.KeyMapping field_152395_am(net.minecraft.client.Options o) {return o.keyFullscreen;}
        public static net.minecraft.client.KeyMapping field_178883_an(net.minecraft.client.Options o) {return o.keySpectatorOutlines;}
        public static net.minecraft.client.KeyMapping field_194146_ao(net.minecraft.client.Options o) {return o.keyAdvancements;}
        public static net.minecraft.client.KeyMapping[] field_151456_ac(net.minecraft.client.Options o) {return o.keyHotbarSlots;}
        public static net.minecraft.client.KeyMapping field_193629_ap(net.minecraft.client.Options o) {return o.keySaveHotbarActivator;}
        public static net.minecraft.client.KeyMapping field_193630_aq(net.minecraft.client.Options o) {return o.keyLoadHotbarActivator;}
        public static net.minecraft.client.KeyMapping[] field_74324_K(net.minecraft.client.Options o) {return o.keyMappings;}
        public static boolean field_74319_N(net.minecraft.client.Options o) {return o.hideGui;}
        public static void field_74319_N(net.minecraft.client.Options o, boolean v) {o.hideGui = v;}
        public static java.lang.String field_74332_R(net.minecraft.client.Options o) {return o.lastMpIp;}
        public static void field_74332_R(net.minecraft.client.Options o, java.lang.String v) {o.lastMpIp = v;}
        public static boolean field_74326_T(net.minecraft.client.Options o) {return o.smoothCamera;}
        public static void field_74326_T(net.minecraft.client.Options o, boolean v) {o.smoothCamera = v;}
        public static java.lang.String field_74363_ab(net.minecraft.client.Options o) {return o.languageCode;}
        public static void field_74363_ab(net.minecraft.client.Options o, java.lang.String v) {o.languageCode = v;}
        public static void func_74300_a(net.minecraft.client.Options o) throws Throwable {o.load();}
        public static float func_186711_a(net.minecraft.client.Options o, net.minecraft.sounds.SoundSource a0) throws Throwable {return o.getSoundSourceVolume(a0);}
        public static void func_74303_b(net.minecraft.client.Options o) throws Throwable {o.save();}
        public static void func_82879_c(net.minecraft.client.Options o) throws Throwable {o.broadcastOptions();}
        public static boolean func_181148_f(net.minecraft.client.Options o) throws Throwable {return o.useNativeTransport();}
    }

    public static final class client_User {
        public static java.lang.String func_111286_b(net.minecraft.client.User o) throws Throwable {return o.getSessionId();}
        public static java.lang.String func_111285_a(net.minecraft.client.User o) throws Throwable {return o.getName();}
        public static java.lang.String func_148254_d(net.minecraft.client.User o) throws Throwable {return o.getAccessToken();}
    }

    public static final class client_User_Type_S {
        public static net.minecraft.client.User.Type func_152421_a(java.lang.String a0) throws Throwable {return net.minecraft.client.User.Type.byName(a0);}
    }

    public static final class client_color_block_BlockColors {
        public static int func_189991_a(net.minecraft.client.color.block.BlockColors o, net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2) throws Throwable {return o.getColor(a0, a1, a2);}
        public static void func_186722_a(net.minecraft.client.color.block.BlockColors o, net.minecraft.client.color.block.BlockColor a0, net.minecraft.world.level.block.Block[] a1) throws Throwable {o.register(a0, a1);}
    }

    public static final class client_color_block_BlockColors_S {
        public static net.minecraft.client.color.block.BlockColors func_186723_a() throws Throwable {return net.minecraft.client.color.block.BlockColors.createDefault();}
    }

    public static final class client_color_item_ItemColors {
        public static int func_186728_a(net.minecraft.client.color.item.ItemColors o, net.minecraft.world.item.ItemStack a0, int a1) throws Throwable {return o.getColor(a0, a1);}
    }

    public static final class client_color_item_ItemColors_S {
        public static net.minecraft.client.color.item.ItemColors func_186729_a(net.minecraft.client.color.block.BlockColors a0) throws Throwable {return net.minecraft.client.color.item.ItemColors.createDefault(a0);}
    }

    public static final class client_gui_Font {
        public static int field_78288_b(net.minecraft.client.gui.Font o) {return o.lineHeight;}
        public static net.minecraft.util.RandomSource field_78289_c(net.minecraft.client.gui.Font o) {return o.random;}
        public static boolean func_78260_a(net.minecraft.client.gui.Font o) throws Throwable {return o.isBidirectional();}
        public static java.lang.String func_147647_b(net.minecraft.client.gui.Font o, java.lang.String a0) throws Throwable {return o.bidirectionalShaping(a0);}
        public static int func_78256_a(net.minecraft.client.gui.Font o, java.lang.String a0) throws Throwable {return o.width(a0);}
        public static int func_78267_b(net.minecraft.client.gui.Font o, java.lang.String a0, int a1) throws Throwable {return o.wordWrapHeight(a0, a1);}
    }

    public static final class client_gui_Gui {
        public static float field_73843_a(net.minecraft.client.gui.Gui o) {return o.vignetteBrightness;}
        public static void field_73843_a(net.minecraft.client.gui.Gui o, float v) {o.vignetteBrightness = v;}
        public static void func_175177_a(net.minecraft.client.gui.Gui o) throws Throwable {o.resetTitleTimes();}
        public static void func_175188_a(net.minecraft.client.gui.Gui o, net.minecraft.network.chat.Component a0, boolean a1) throws Throwable {o.setOverlayMessage(a0, a1);}
        public static net.minecraft.client.gui.components.ChatComponent func_146158_b(net.minecraft.client.gui.Gui o) throws Throwable {return o.getChat();}
        public static int func_73834_c(net.minecraft.client.gui.Gui o) throws Throwable {return o.getGuiTicks();}
        public static net.minecraft.client.gui.Font func_175179_f(net.minecraft.client.gui.Gui o) throws Throwable {return o.getFont();}
        public static net.minecraft.client.gui.components.spectator.SpectatorGui func_175187_g(net.minecraft.client.gui.Gui o) throws Throwable {return o.getSpectatorGui();}
        public static net.minecraft.client.gui.components.PlayerTabOverlay func_175181_h(net.minecraft.client.gui.Gui o) throws Throwable {return o.getTabList();}
        public static void func_181029_i(net.minecraft.client.gui.Gui o) throws Throwable {o.onDisconnected();}
        public static net.minecraft.client.gui.components.BossHealthOverlay func_184046_j(net.minecraft.client.gui.Gui o) throws Throwable {return o.getBossOverlay();}
    }

    public static final class client_gui_MapRenderer {
        public static void func_148249_a(net.minecraft.client.gui.MapRenderer o) throws Throwable {o.resetData();}
    }

    public static final class client_gui_components_BossHealthOverlay {
        public static void func_184057_b(net.minecraft.client.gui.components.BossHealthOverlay o) throws Throwable {o.reset();}
        public static void func_184055_a(net.minecraft.client.gui.components.BossHealthOverlay o, net.minecraft.network.protocol.game.ClientboundBossEventPacket a0) throws Throwable {o.update(a0);}
        public static boolean func_184054_d(net.minecraft.client.gui.components.BossHealthOverlay o) throws Throwable {return o.shouldPlayMusic();}
        public static boolean func_184053_e(net.minecraft.client.gui.components.BossHealthOverlay o) throws Throwable {return o.shouldDarkenScreen();}
        public static boolean func_184056_f(net.minecraft.client.gui.components.BossHealthOverlay o) throws Throwable {return o.shouldCreateWorldFog();}
    }

    public static final class client_gui_components_ChatComponent {
        public static void func_146245_b(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {o.rescaleChat();}
        public static void func_146239_a(net.minecraft.client.gui.components.ChatComponent o, java.lang.String a0) throws Throwable {o.addRecentChat(a0);}
        public static void func_146227_a(net.minecraft.client.gui.components.ChatComponent o, net.minecraft.network.chat.Component a0) throws Throwable {o.addMessage(a0);}
        public static void func_146231_a(net.minecraft.client.gui.components.ChatComponent o, boolean a0) throws Throwable {o.clearMessages(a0);}
        public static net.minecraft.util.ArrayListDeque func_146238_c(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {return o.getRecentChat();}
        public static void func_146240_d(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {o.resetChatScroll();}
        public static int func_146228_f(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {return o.getWidth();}
        public static int func_146246_g(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {return o.getHeight();}
        public static int func_146232_i(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {return o.getLinesPerPage();}
        public static boolean func_146241_e(net.minecraft.client.gui.components.ChatComponent o) throws Throwable {return o.isChatFocused();}
    }

    public static final class client_gui_components_EditBox {
        public static void func_146180_a(net.minecraft.client.gui.components.EditBox o, java.lang.String a0) throws Throwable {o.setValue(a0);}
        public static java.lang.String func_146179_b(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.getValue();}
        public static void func_146191_b(net.minecraft.client.gui.components.EditBox o, java.lang.String a0) throws Throwable {o.insertText(a0);}
        public static java.lang.String func_146207_c(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.getHighlighted();}
        public static void func_146177_a(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.deleteWords(a0);}
        public static void func_146175_b(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.deleteChars(a0);}
        public static void func_146185_a(net.minecraft.client.gui.components.EditBox o, boolean a0) throws Throwable {o.setBordered(a0);}
        public static int func_146187_c(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {return o.getWordPosition(a0);}
        public static void func_146184_c(net.minecraft.client.gui.components.EditBox o, boolean a0) throws Throwable {o.setEditable(a0);}
        public static void func_146205_d(net.minecraft.client.gui.components.EditBox o, boolean a0) throws Throwable {o.setCanLoseFocus(a0);}
        public static void func_146189_e(net.minecraft.client.gui.components.EditBox o, boolean a0) throws Throwable {o.setVisible(a0);}
        public static void func_146203_f(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.setMaxLength(a0);}
        public static void func_146193_g(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.setTextColor(a0);}
        public static void func_146204_h(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.setTextColorUneditable(a0);}
        public static int func_146198_h(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.getCursorPosition();}
        public static void func_146199_i(net.minecraft.client.gui.components.EditBox o, int a0) throws Throwable {o.setHighlightPos(a0);}
        public static int func_146200_o(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.getInnerWidth();}
        public static boolean func_146176_q(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.isVisible();}
        public static boolean func_146181_i(net.minecraft.client.gui.components.EditBox o) throws Throwable {return o.isBordered();}
    }

    public static final class client_gui_components_LockIconButton {
        public static boolean func_175230_c(net.minecraft.client.gui.components.LockIconButton o) throws Throwable {return o.isLocked();}
        public static void func_175229_b(net.minecraft.client.gui.components.LockIconButton o, boolean a0) throws Throwable {o.setLocked(a0);}
    }

    public static final class client_gui_components_PlayerTabOverlay {
        public static void func_181030_a(net.minecraft.client.gui.components.PlayerTabOverlay o) throws Throwable {o.reset();}
        public static void func_175248_a(net.minecraft.client.gui.components.PlayerTabOverlay o, net.minecraft.network.chat.Component a0) throws Throwable {o.setFooter(a0);}
        public static void func_175246_a(net.minecraft.client.gui.components.PlayerTabOverlay o, boolean a0) throws Throwable {o.setVisible(a0);}
        public static void func_175244_b(net.minecraft.client.gui.components.PlayerTabOverlay o, net.minecraft.network.chat.Component a0) throws Throwable {o.setHeader(a0);}
    }

    public static final class client_gui_components_StateSwitchingButton {
        public static boolean func_191754_c(net.minecraft.client.gui.components.StateSwitchingButton o) throws Throwable {return o.isStateTriggered();}
        public static void func_191753_b(net.minecraft.client.gui.components.StateSwitchingButton o, boolean a0) throws Throwable {o.setStateTriggered(a0);}
    }

    public static final class client_gui_components_spectator_SpectatorGui {
        public static boolean func_175262_a(net.minecraft.client.gui.components.spectator.SpectatorGui o) throws Throwable {return o.isMenuActive();}
        public static void func_175260_a(net.minecraft.client.gui.components.spectator.SpectatorGui o, int a0) throws Throwable {o.onHotbarSelected(a0);}
        public static void func_175257_a(net.minecraft.client.gui.components.spectator.SpectatorGui o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.onSpectatorMenuClosed(a0);}
        public static void func_175261_b(net.minecraft.client.gui.components.spectator.SpectatorGui o) throws Throwable {o.onMouseMiddleClick();}
    }

    public static final class client_gui_components_toasts_SystemToast {
        public static void func_193656_a(net.minecraft.client.gui.components.toasts.SystemToast o, net.minecraft.network.chat.Component a0, net.minecraft.network.chat.Component a1) throws Throwable {o.reset(a0, a1);}
        public static net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId func_193652_b(net.minecraft.client.gui.components.toasts.SystemToast o) throws Throwable {return o.getToken();}
    }

    public static final class client_gui_components_toasts_Toast {
        public static java.lang.Object func_193652_b(net.minecraft.client.gui.components.toasts.Toast o) throws Throwable {return o.getToken();}
    }

    public static final class client_gui_components_toasts_Toast_S {
        public static java.lang.Object field_193655_b() {return net.minecraft.client.gui.components.toasts.Toast.NO_TOKEN;}
    }

    public static final class client_gui_components_toasts_Toast_Visibility {
        public static void func_194169_a(net.minecraft.client.gui.components.toasts.Toast.Visibility o, net.minecraft.client.sounds.SoundManager a0) throws Throwable {o.playSound(a0);}
    }

    public static final class client_gui_components_toasts_ToastComponent {
        public static void func_191788_b(net.minecraft.client.gui.components.toasts.ToastComponent o) throws Throwable {o.clear();}
        public static void func_192988_a(net.minecraft.client.gui.components.toasts.ToastComponent o, net.minecraft.client.gui.components.toasts.Toast a0) throws Throwable {o.addToast(a0);}
        public static net.minecraft.client.gui.components.toasts.Toast func_192990_a(net.minecraft.client.gui.components.toasts.ToastComponent o, java.lang.Class a0, java.lang.Object a1) throws Throwable {return o.getToast(a0, a1);}
        public static net.minecraft.client.Minecraft func_192989_b(net.minecraft.client.gui.components.toasts.ToastComponent o) throws Throwable {return o.getMinecraft();}
    }

    public static final class client_gui_components_toasts_TutorialToast {
        public static void func_193669_a(net.minecraft.client.gui.components.toasts.TutorialToast o, float a0) throws Throwable {o.updateProgress(a0);}
        public static void func_193670_a(net.minecraft.client.gui.components.toasts.TutorialToast o) throws Throwable {o.hide();}
    }

    public static final class client_gui_spectator_PlayerMenuItem {
        public static void func_178661_a(net.minecraft.client.gui.spectator.PlayerMenuItem o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.selectItem(a0);}
        public static net.minecraft.network.chat.Component func_178664_z_(net.minecraft.client.gui.spectator.PlayerMenuItem o) throws Throwable {return o.getName();}
        public static boolean func_178662_A_(net.minecraft.client.gui.spectator.PlayerMenuItem o) throws Throwable {return o.isEnabled();}
    }

    public static final class client_gui_spectator_RootSpectatorMenuCategory {
        public static java.util.List func_178669_a(net.minecraft.client.gui.spectator.RootSpectatorMenuCategory o) throws Throwable {return o.getItems();}
        public static net.minecraft.network.chat.Component func_178670_b(net.minecraft.client.gui.spectator.RootSpectatorMenuCategory o) throws Throwable {return o.getPrompt();}
    }

    public static final class client_gui_spectator_SpectatorMenu {
        public static java.util.List func_178642_a(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {return o.getItems();}
        public static net.minecraft.client.gui.spectator.SpectatorMenuItem func_178643_a(net.minecraft.client.gui.spectator.SpectatorMenu o, int a0) throws Throwable {return o.getItem(a0);}
        public static void func_178647_a(net.minecraft.client.gui.spectator.SpectatorMenu o, net.minecraft.client.gui.spectator.SpectatorMenuCategory a0) throws Throwable {o.selectCategory(a0);}
        public static net.minecraft.client.gui.spectator.SpectatorMenuItem func_178645_b(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {return o.getSelectedItem();}
        public static void func_178644_b(net.minecraft.client.gui.spectator.SpectatorMenu o, int a0) throws Throwable {o.selectSlot(a0);}
        public static net.minecraft.client.gui.spectator.SpectatorMenuCategory func_178650_c(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {return o.getSelectedCategory();}
        public static void func_178641_d(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {o.exit();}
        public static int func_178648_e(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {return o.getSelectedSlot();}
        public static net.minecraft.client.gui.spectator.categories.SpectatorPage func_178646_f(net.minecraft.client.gui.spectator.SpectatorMenu o) throws Throwable {return o.getCurrentPage();}
    }

    public static final class client_gui_spectator_SpectatorMenu_S {
        public static net.minecraft.client.gui.spectator.SpectatorMenuItem field_178657_a() {return net.minecraft.client.gui.spectator.SpectatorMenu.EMPTY_SLOT;}
    }

    public static final class client_gui_spectator_SpectatorMenuCategory {
        public static java.util.List func_178669_a(net.minecraft.client.gui.spectator.SpectatorMenuCategory o) throws Throwable {return o.getItems();}
        public static net.minecraft.network.chat.Component func_178670_b(net.minecraft.client.gui.spectator.SpectatorMenuCategory o) throws Throwable {return o.getPrompt();}
    }

    public static final class client_gui_spectator_SpectatorMenuItem {
        public static void func_178661_a(net.minecraft.client.gui.spectator.SpectatorMenuItem o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.selectItem(a0);}
        public static net.minecraft.network.chat.Component func_178664_z_(net.minecraft.client.gui.spectator.SpectatorMenuItem o) throws Throwable {return o.getName();}
        public static boolean func_178662_A_(net.minecraft.client.gui.spectator.SpectatorMenuItem o) throws Throwable {return o.isEnabled();}
    }

    public static final class client_gui_spectator_SpectatorMenuListener {
        public static void func_175257_a(net.minecraft.client.gui.spectator.SpectatorMenuListener o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.onSpectatorMenuClosed(a0);}
    }

    public static final class client_gui_spectator_categories_SpectatorPage {
        public static net.minecraft.client.gui.spectator.SpectatorMenuItem func_178680_a(net.minecraft.client.gui.spectator.categories.SpectatorPage o, int a0) throws Throwable {return o.getItem(a0);}
        public static int func_178681_b(net.minecraft.client.gui.spectator.categories.SpectatorPage o) throws Throwable {return o.getSelectedSlot();}
    }

    public static final class client_gui_spectator_categories_TeleportToPlayerMenuCategory {
        public static java.util.List func_178669_a(net.minecraft.client.gui.spectator.categories.TeleportToPlayerMenuCategory o) throws Throwable {return o.getItems();}
        public static void func_178661_a(net.minecraft.client.gui.spectator.categories.TeleportToPlayerMenuCategory o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.selectItem(a0);}
        public static net.minecraft.network.chat.Component func_178670_b(net.minecraft.client.gui.spectator.categories.TeleportToPlayerMenuCategory o) throws Throwable {return o.getPrompt();}
        public static net.minecraft.network.chat.Component func_178664_z_(net.minecraft.client.gui.spectator.categories.TeleportToPlayerMenuCategory o) throws Throwable {return o.getName();}
        public static boolean func_178662_A_(net.minecraft.client.gui.spectator.categories.TeleportToPlayerMenuCategory o) throws Throwable {return o.isEnabled();}
    }

    public static final class client_gui_spectator_categories_TeleportToTeamMenuCategory {
        public static java.util.List func_178669_a(net.minecraft.client.gui.spectator.categories.TeleportToTeamMenuCategory o) throws Throwable {return o.getItems();}
        public static void func_178661_a(net.minecraft.client.gui.spectator.categories.TeleportToTeamMenuCategory o, net.minecraft.client.gui.spectator.SpectatorMenu a0) throws Throwable {o.selectItem(a0);}
        public static net.minecraft.network.chat.Component func_178670_b(net.minecraft.client.gui.spectator.categories.TeleportToTeamMenuCategory o) throws Throwable {return o.getPrompt();}
        public static net.minecraft.network.chat.Component func_178664_z_(net.minecraft.client.gui.spectator.categories.TeleportToTeamMenuCategory o) throws Throwable {return o.getName();}
        public static boolean func_178662_A_(net.minecraft.client.gui.spectator.categories.TeleportToTeamMenuCategory o) throws Throwable {return o.isEnabled();}
    }

    public static final class client_main_GameConfig {
        public static net.minecraft.client.main.GameConfig.UserData field_178745_a(net.minecraft.client.main.GameConfig o) {return o.user;}
        public static com.mojang.blaze3d.platform.DisplayData field_178743_b(net.minecraft.client.main.GameConfig o) {return o.display;}
        public static net.minecraft.client.main.GameConfig.FolderData field_178744_c(net.minecraft.client.main.GameConfig o) {return o.location;}
        public static net.minecraft.client.main.GameConfig.GameData field_178741_d(net.minecraft.client.main.GameConfig o) {return o.game;}
    }

    public static final class client_main_GameConfig_FolderData {
        public static java.io.File field_178760_a(net.minecraft.client.main.GameConfig.FolderData o) {return o.gameDirectory;}
        public static java.io.File field_178758_b(net.minecraft.client.main.GameConfig.FolderData o) {return o.resourcePackDirectory;}
        public static java.io.File field_178759_c(net.minecraft.client.main.GameConfig.FolderData o) {return o.assetDirectory;}
        public static java.lang.String field_178757_d(net.minecraft.client.main.GameConfig.FolderData o) {return o.assetIndex;}
    }

    public static final class client_main_GameConfig_GameData {
        public static boolean field_178756_a(net.minecraft.client.main.GameConfig.GameData o) {return o.demo;}
        public static java.lang.String field_178755_b(net.minecraft.client.main.GameConfig.GameData o) {return o.launchVersion;}
        public static java.lang.String field_187053_c(net.minecraft.client.main.GameConfig.GameData o) {return o.versionType;}
    }

    public static final class client_main_GameConfig_UserData {
        public static net.minecraft.client.User field_178752_a(net.minecraft.client.main.GameConfig.UserData o) {return o.user;}
        public static com.mojang.authlib.properties.PropertyMap field_178750_b(net.minecraft.client.main.GameConfig.UserData o) {return o.userProperties;}
        public static com.mojang.authlib.properties.PropertyMap field_181172_c(net.minecraft.client.main.GameConfig.UserData o) {return o.profileProperties;}
        public static java.net.Proxy field_178751_c(net.minecraft.client.main.GameConfig.UserData o) {return o.proxy;}
    }

    public static final class client_multiplayer_ClientAdvancements {
        public static void func_192798_a(net.minecraft.client.multiplayer.ClientAdvancements o, net.minecraft.client.multiplayer.ClientAdvancements.Listener a0) throws Throwable {o.setListener(a0);}
        public static void func_192799_a(net.minecraft.client.multiplayer.ClientAdvancements o, net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket a0) throws Throwable {o.update(a0);}
    }

    public static final class client_multiplayer_ClientChunkCache {
        public static java.lang.String func_73148_d(net.minecraft.client.multiplayer.ClientChunkCache o) throws Throwable {return o.gatherStats();}
    }

    public static final class client_multiplayer_ClientHandshakePacketListenerImpl {
        public static void func_147390_a(net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl o, net.minecraft.network.protocol.login.ClientboundGameProfilePacket a0) throws Throwable {o.handleGameProfile(a0);}
        public static void func_147389_a(net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl o, net.minecraft.network.protocol.login.ClientboundHelloPacket a0) throws Throwable {o.handleHello(a0);}
        public static void func_180464_a(net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl o, net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket a0) throws Throwable {o.handleCompression(a0);}
        public static void func_147388_a(net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl o, net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket a0) throws Throwable {o.handleDisconnect(a0);}
    }

    public static final class client_multiplayer_ClientLevel {
        public static void func_184134_a(net.minecraft.client.multiplayer.ClientLevel o, double a0, double a1, double a2, net.minecraft.sounds.SoundEvent a3, net.minecraft.sounds.SoundSource a4, float a5, float a6, boolean a7) throws Throwable {o.playLocalSound(a0, a1, a2, a3, a4, a5, a6, a7);}
        public static net.minecraft.world.entity.Entity func_73045_a(net.minecraft.client.multiplayer.ClientLevel o, int a0) throws Throwable {return o.getEntity(a0);}
        public static void func_175715_c(net.minecraft.client.multiplayer.ClientLevel o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.destroyBlockProgress(a0, a1, a2);}
        public static void func_184138_a(net.minecraft.client.multiplayer.ClientLevel o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, net.minecraft.world.level.block.state.BlockState a2, int a3) throws Throwable {o.sendBlockUpdated(a0, a1, a2, a3);}
        public static void func_72835_b(net.minecraft.client.multiplayer.ClientLevel o, java.util.function.BooleanSupplier a0) throws Throwable {o.tick(a0);}
        public static net.minecraft.CrashReportCategory func_72914_a(net.minecraft.client.multiplayer.ClientLevel o, net.minecraft.CrashReport a0) throws Throwable {return o.fillReportDetails(a0);}
        public static void func_184135_a(net.minecraft.client.multiplayer.ClientLevel o, net.minecraft.network.protocol.Packet a0) throws Throwable {o.sendPacketToServer(a0);}
        public static void func_175669_a(net.minecraft.client.multiplayer.ClientLevel o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.globalLevelEvent(a0, a1, a2);}
        public static void func_72877_b(net.minecraft.client.multiplayer.ClientLevel o, long a0) throws Throwable {o.setDayTime(a0);}
        public static void func_73029_E(net.minecraft.client.multiplayer.ClientLevel o, int a0, int a1, int a2) throws Throwable {o.animateTick(a0, a1, a2);}
        public static net.minecraft.client.multiplayer.ClientLevel.ClientLevelData func_72912_H(net.minecraft.client.multiplayer.ClientLevel o) throws Throwable {return o.getLevelData();}
        public static net.minecraft.client.multiplayer.ClientChunkCache func_72863_F(net.minecraft.client.multiplayer.ClientLevel o) throws Throwable {return o.getChunkSource();}
        public static net.minecraft.world.scores.Scoreboard func_96441_U(net.minecraft.client.multiplayer.ClientLevel o) throws Throwable {return o.getScoreboard();}
        public static void func_72882_A(net.minecraft.client.multiplayer.ClientLevel o) throws Throwable {o.disconnect();}
    }

    public static final class client_multiplayer_ClientLevel_ClientLevelData {
        public static void func_176143_a(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o, net.minecraft.core.BlockPos a0, float a1) throws Throwable {o.setSpawn(a0, a1);}
        public static void func_76084_b(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o, boolean a0) throws Throwable {o.setRaining(a0);}
        public static long func_82573_f(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.getGameTime();}
        public static long func_76073_f(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.getDayTime();}
        public static boolean func_76061_m(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.isThundering();}
        public static boolean func_76059_o(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.isRaining();}
        public static boolean func_76093_s(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.isHardcore();}
        public static net.minecraft.world.level.GameRules func_82574_x(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.getGameRules();}
        public static net.minecraft.world.Difficulty func_176130_y(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.getDifficulty();}
        public static boolean func_176123_z(net.minecraft.client.multiplayer.ClientLevel.ClientLevelData o) throws Throwable {return o.isDifficultyLocked();}
    }

    public static final class client_multiplayer_ClientPacketListener {
        public static net.minecraft.network.Connection func_147298_b(net.minecraft.client.multiplayer.ClientPacketListener o) throws Throwable {return o.getConnection();}
        public static net.minecraft.client.multiplayer.PlayerInfo func_175104_a(net.minecraft.client.multiplayer.ClientPacketListener o, java.lang.String a0) throws Throwable {return o.getPlayerInfo(a0);}
        public static net.minecraft.client.multiplayer.PlayerInfo func_175102_a(net.minecraft.client.multiplayer.ClientPacketListener o, java.util.UUID a0) throws Throwable {return o.getPlayerInfo(a0);}
        public static void func_147235_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundAddEntityPacket a0) throws Throwable {o.handleAddEntity(a0);}
        public static void func_147286_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundAddExperienceOrbPacket a0) throws Throwable {o.handleAddExperienceOrb(a0);}
        public static void func_147279_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundAnimatePacket a0) throws Throwable {o.handleAnimate(a0);}
        public static void func_147293_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundAwardStatsPacket a0) throws Throwable {o.handleAwardStats(a0);}
        public static void func_147294_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket a0) throws Throwable {o.handleBlockDestruction(a0);}
        public static void func_147273_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket a0) throws Throwable {o.handleBlockEntityData(a0);}
        public static void func_147261_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundBlockEventPacket a0) throws Throwable {o.handleBlockEvent(a0);}
        public static void func_147234_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket a0) throws Throwable {o.handleBlockUpdate(a0);}
        public static void func_184325_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundBossEventPacket a0) throws Throwable {o.handleBossUpdate(a0);}
        public static void func_175101_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket a0) throws Throwable {o.handleChangeDifficulty(a0);}
        public static void func_147276_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundContainerClosePacket a0) throws Throwable {o.handleContainerClose(a0);}
        public static void func_147241_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket a0) throws Throwable {o.handleContainerContent(a0);}
        public static void func_147245_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket a0) throws Throwable {o.handleContainerSetData(a0);}
        public static void func_147266_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket a0) throws Throwable {o.handleContainerSetSlot(a0);}
        public static void func_184324_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundCooldownPacket a0) throws Throwable {o.handleItemCooldown(a0);}
        public static void func_147236_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundEntityEventPacket a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_147283_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundExplodePacket a0) throws Throwable {o.handleExplosion(a0);}
        public static void func_184326_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket a0) throws Throwable {o.handleForgetLevelChunk(a0);}
        public static void func_147252_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundGameEventPacket a0) throws Throwable {o.handleGameEvent(a0);}
        public static void func_147277_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundLevelEventPacket a0) throws Throwable {o.handleLevelEvent(a0);}
        public static void func_147289_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket a0) throws Throwable {o.handleParticleEvent(a0);}
        public static void func_147282_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundLoginPacket a0) throws Throwable {o.handleLogin(a0);}
        public static void func_147264_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundMapItemDataPacket a0) throws Throwable {o.handleMapItemData(a0);}
        public static void func_147259_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundMoveEntityPacket a0) throws Throwable {o.handleMoveEntity(a0);}
        public static void func_184323_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket a0) throws Throwable {o.handleMoveVehicle(a0);}
        public static void func_147268_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket a0) throws Throwable {o.handleOpenSignEditor(a0);}
        public static void func_194307_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket a0) throws Throwable {o.handlePlaceRecipe(a0);}
        public static void func_147270_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket a0) throws Throwable {o.handlePlayerAbilities(a0);}
        public static void func_184330_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket a0) throws Throwable {o.handleMovePlayer(a0);}
        public static void func_191980_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundRecipePacket a0) throws Throwable {o.handleAddOrRemoveRecipes(a0);}
        public static void func_147262_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket a0) throws Throwable {o.handleRemoveMobEffect(a0);}
        public static void func_147280_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundRespawnPacket a0) throws Throwable {o.handleRespawn(a0);}
        public static void func_147267_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundRotateHeadPacket a0) throws Throwable {o.handleRotateMob(a0);}
        public static void func_147287_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket a0) throws Throwable {o.handleChunkBlocksUpdate(a0);}
        public static void func_194022_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket a0) throws Throwable {o.handleSelectAdvancementsTab(a0);}
        public static void func_175094_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetCameraPacket a0) throws Throwable {o.handleSetCamera(a0);}
        public static void func_147257_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket a0) throws Throwable {o.handleSetCarriedItem(a0);}
        public static void func_147254_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket a0) throws Throwable {o.handleSetDisplayObjective(a0);}
        public static void func_147284_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket a0) throws Throwable {o.handleSetEntityData(a0);}
        public static void func_147243_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket a0) throws Throwable {o.handleEntityLinkPacket(a0);}
        public static void func_147244_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket a0) throws Throwable {o.handleSetEntityMotion(a0);}
        public static void func_147242_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket a0) throws Throwable {o.handleSetEquipment(a0);}
        public static void func_147295_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetExperiencePacket a0) throws Throwable {o.handleSetExperience(a0);}
        public static void func_147249_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetHealthPacket a0) throws Throwable {o.handleSetHealth(a0);}
        public static void func_147291_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetObjectivePacket a0) throws Throwable {o.handleAddObjective(a0);}
        public static void func_184328_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetPassengersPacket a0) throws Throwable {o.handleSetEntityPassengersPacket(a0);}
        public static void func_147247_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket a0) throws Throwable {o.handleSetPlayerTeamPacket(a0);}
        public static void func_147250_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetScorePacket a0) throws Throwable {o.handleSetScore(a0);}
        public static void func_147285_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSetTimePacket a0) throws Throwable {o.handleSetTime(a0);}
        public static void func_184327_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundSoundPacket a0) throws Throwable {o.handleSoundEvent(a0);}
        public static void func_175096_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundTabListPacket a0) throws Throwable {o.handleTabListCustomisation(a0);}
        public static void func_147246_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket a0) throws Throwable {o.handleTakeItemEntity(a0);}
        public static void func_147275_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket a0) throws Throwable {o.handleTeleportEntity(a0);}
        public static void func_191981_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket a0) throws Throwable {o.handleUpdateAdvancementsPacket(a0);}
        public static void func_147290_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket a0) throws Throwable {o.handleUpdateAttributes(a0);}
        public static void func_147260_a(net.minecraft.client.multiplayer.ClientPacketListener o, net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket a0) throws Throwable {o.handleUpdateMobEffect(a0);}
        public static java.util.Collection func_175106_d(net.minecraft.client.multiplayer.ClientPacketListener o) throws Throwable {return o.getOnlinePlayers();}
        public static com.mojang.authlib.GameProfile func_175105_e(net.minecraft.client.multiplayer.ClientPacketListener o) throws Throwable {return o.getLocalGameProfile();}
        public static net.minecraft.client.multiplayer.ClientAdvancements func_191982_f(net.minecraft.client.multiplayer.ClientPacketListener o) throws Throwable {return o.getAdvancements();}
    }

    public static final class client_multiplayer_MultiPlayerGameMode {
        public static boolean func_78755_b(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.canHurtPlayer();}
        public static void func_187100_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, int a0) throws Throwable {o.handlePickItem(a0);}
        public static void func_78756_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, int a0, int a1) throws Throwable {o.handleInventoryButtonClick(a0, a1);}
        public static void func_187098_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, int a0, int a1, int a2, net.minecraft.world.inventory.ClickType a3, net.minecraft.world.entity.player.Player a4) throws Throwable {o.handleInventoryMouseClick(a0, a1, a2, a3, a4);}
        public static void func_78748_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.adjustPlayer(a0);}
        public static void func_78764_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.entity.Entity a1) throws Throwable {o.attack(a0, a1);}
        public static net.minecraft.world.InteractionResult func_187097_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.entity.Entity a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.interact(a0, a1, a2);}
        public static net.minecraft.world.InteractionResult func_187102_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.entity.Entity a1, net.minecraft.world.phys.EntityHitResult a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.interactAt(a0, a1, a2, a3);}
        public static void func_78752_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.handleCreativeModeItemDrop(a0);}
        public static void func_78761_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.item.ItemStack a0, int a1) throws Throwable {o.handleCreativeModeItemAdd(a0, a1);}
        public static boolean func_187103_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.core.BlockPos a0) throws Throwable {return o.destroyBlock(a0);}
        public static boolean func_180511_b(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.core.BlockPos a0, net.minecraft.core.Direction a1) throws Throwable {return o.startDestroyBlock(a0, a1);}
        public static void func_78767_c(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {o.stopDestroyBlock();}
        public static void func_78766_c(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.releaseUsingItem(a0);}
        public static void func_78746_a(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.world.level.GameType a0) throws Throwable {o.setLocalMode(a0);}
        public static boolean func_180512_c(net.minecraft.client.multiplayer.MultiPlayerGameMode o, net.minecraft.core.BlockPos a0, net.minecraft.core.Direction a1) throws Throwable {return o.continueDestroyBlock(a0, a1);}
        public static void func_78765_e(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {o.tick();}
        public static boolean func_78763_f(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.hasExperience();}
        public static boolean func_78762_g(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.hasMissTime();}
        public static boolean func_78758_h(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.hasInfiniteItems();}
        public static boolean func_110738_j(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.isServerControlledInventory();}
        public static boolean func_178887_k(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.isAlwaysFlying();}
        public static net.minecraft.world.level.GameType func_178889_l(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.getPlayerMode();}
        public static boolean func_181040_m(net.minecraft.client.multiplayer.MultiPlayerGameMode o) throws Throwable {return o.isDestroying();}
    }

    public static final class client_multiplayer_PlayerInfo {
        public static com.mojang.authlib.GameProfile func_178845_a(net.minecraft.client.multiplayer.PlayerInfo o) throws Throwable {return o.getProfile();}
        public static void func_178859_a(net.minecraft.client.multiplayer.PlayerInfo o, net.minecraft.network.chat.Component a0) throws Throwable {o.setTabListDisplayName(a0);}
        public static net.minecraft.world.level.GameType func_178848_b(net.minecraft.client.multiplayer.PlayerInfo o) throws Throwable {return o.getGameMode();}
        public static int func_178853_c(net.minecraft.client.multiplayer.PlayerInfo o) throws Throwable {return o.getLatency();}
        public static net.minecraft.world.scores.PlayerTeam func_178850_i(net.minecraft.client.multiplayer.PlayerInfo o) throws Throwable {return o.getTeam();}
        public static net.minecraft.network.chat.Component func_178854_k(net.minecraft.client.multiplayer.PlayerInfo o) throws Throwable {return o.getTabListDisplayName();}
    }

    public static final class client_multiplayer_ServerData {
        public static java.lang.String field_78847_a(net.minecraft.client.multiplayer.ServerData o) {return o.name;}
        public static void field_78847_a(net.minecraft.client.multiplayer.ServerData o, java.lang.String v) {o.name = v;}
        public static java.lang.String field_78845_b(net.minecraft.client.multiplayer.ServerData o) {return o.ip;}
        public static void field_78845_b(net.minecraft.client.multiplayer.ServerData o, java.lang.String v) {o.ip = v;}
        public static net.minecraft.network.chat.Component field_78846_c(net.minecraft.client.multiplayer.ServerData o) {return o.status;}
        public static void field_78846_c(net.minecraft.client.multiplayer.ServerData o, net.minecraft.network.chat.Component v) {o.status = v;}
        public static net.minecraft.network.chat.Component field_78843_d(net.minecraft.client.multiplayer.ServerData o) {return o.motd;}
        public static void field_78843_d(net.minecraft.client.multiplayer.ServerData o, net.minecraft.network.chat.Component v) {o.motd = v;}
        public static long field_78844_e(net.minecraft.client.multiplayer.ServerData o) {return o.ping;}
        public static void field_78844_e(net.minecraft.client.multiplayer.ServerData o, long v) {o.ping = v;}
        public static int field_82821_f(net.minecraft.client.multiplayer.ServerData o) {return o.protocol;}
        public static void field_82821_f(net.minecraft.client.multiplayer.ServerData o, int v) {o.protocol = v;}
        public static net.minecraft.network.chat.Component field_82822_g(net.minecraft.client.multiplayer.ServerData o) {return o.version;}
        public static void field_82822_g(net.minecraft.client.multiplayer.ServerData o, net.minecraft.network.chat.Component v) {o.version = v;}
        public static java.util.List field_147412_i(net.minecraft.client.multiplayer.ServerData o) {return o.playerList;}
        public static void field_147412_i(net.minecraft.client.multiplayer.ServerData o, java.util.List v) {o.playerList = v;}
        public static net.minecraft.nbt.CompoundTag func_78836_a(net.minecraft.client.multiplayer.ServerData o) throws Throwable {return o.write();}
        public static void func_152584_a(net.minecraft.client.multiplayer.ServerData o, net.minecraft.client.multiplayer.ServerData.ServerPackStatus a0) throws Throwable {o.setResourcePackStatus(a0);}
        public static void func_152583_a(net.minecraft.client.multiplayer.ServerData o, net.minecraft.client.multiplayer.ServerData a0) throws Throwable {o.copyFrom(a0);}
        public static net.minecraft.client.multiplayer.ServerData.ServerPackStatus func_152586_b(net.minecraft.client.multiplayer.ServerData o) throws Throwable {return o.getResourcePackStatus();}
        public static boolean func_181041_d(net.minecraft.client.multiplayer.ServerData o) throws Throwable {return o.isLan();}
    }

    public static final class client_multiplayer_ServerData_S {
        public static net.minecraft.client.multiplayer.ServerData func_78837_a(net.minecraft.nbt.CompoundTag a0) throws Throwable {return net.minecraft.client.multiplayer.ServerData.read(a0);}
    }

    public static final class client_multiplayer_ServerData_ServerPackStatus {
        public static net.minecraft.network.chat.Component func_152589_a(net.minecraft.client.multiplayer.ServerData.ServerPackStatus o) throws Throwable {return o.getName();}
    }

    public static final class client_multiplayer_ServerList {
        public static void func_78853_a(net.minecraft.client.multiplayer.ServerList o) throws Throwable {o.load();}
        public static net.minecraft.client.multiplayer.ServerData func_78850_a(net.minecraft.client.multiplayer.ServerList o, int a0) throws Throwable {return o.get(a0);}
        public static void func_78857_a(net.minecraft.client.multiplayer.ServerList o, int a0, int a1) throws Throwable {o.swap(a0, a1);}
        public static void func_147413_a(net.minecraft.client.multiplayer.ServerList o, int a0, net.minecraft.client.multiplayer.ServerData a1) throws Throwable {o.replace(a0, a1);}
        public static void func_78855_b(net.minecraft.client.multiplayer.ServerList o) throws Throwable {o.save();}
        public static int func_78856_c(net.minecraft.client.multiplayer.ServerList o) throws Throwable {return o.size();}
    }

    public static final class client_multiplayer_ServerList_S {
        public static void func_147414_b(net.minecraft.client.multiplayer.ServerData a0) throws Throwable {net.minecraft.client.multiplayer.ServerList.saveSingleServer(a0);}
    }

    public static final class client_multiplayer_ServerStatusPinger {
        public static void func_147223_a(net.minecraft.client.multiplayer.ServerStatusPinger o) throws Throwable {o.tick();}
        public static void func_147226_b(net.minecraft.client.multiplayer.ServerStatusPinger o) throws Throwable {o.removeAll();}
    }

    public static final class client_particle_AttackSweepParticle {
        public static void func_189213_a(net.minecraft.client.particle.AttackSweepParticle o) throws Throwable {o.tick();}
        public static int func_189214_a(net.minecraft.client.particle.AttackSweepParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_BaseAshSmokeParticle {
        public static void func_189213_a(net.minecraft.client.particle.BaseAshSmokeParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_BubbleColumnUpParticle {
        public static void func_189213_a(net.minecraft.client.particle.BubbleColumnUpParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_BubbleParticle {
        public static void func_189213_a(net.minecraft.client.particle.BubbleParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_BubblePopParticle {
        public static void func_189213_a(net.minecraft.client.particle.BubblePopParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_CampfireSmokeParticle {
        public static void func_189213_a(net.minecraft.client.particle.CampfireSmokeParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_CritParticle {
        public static void func_189213_a(net.minecraft.client.particle.CritParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_DragonBreathParticle {
        public static void func_189213_a(net.minecraft.client.particle.DragonBreathParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_DripParticle {
        public static void func_189213_a(net.minecraft.client.particle.DripParticle o) throws Throwable {o.tick();}
        public static int func_189214_a(net.minecraft.client.particle.DripParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_EndRodParticle {
        public static void func_187110_a(net.minecraft.client.particle.EndRodParticle o, double a0, double a1, double a2) throws Throwable {o.move(a0, a1, a2);}
    }

    public static final class client_particle_ExplodeParticle {
        public static void func_189213_a(net.minecraft.client.particle.ExplodeParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_FallingDustParticle {
        public static void func_189213_a(net.minecraft.client.particle.FallingDustParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_FireworkParticles_Starter {
        public static void func_189213_a(net.minecraft.client.particle.FireworkParticles.Starter o) throws Throwable {o.tick();}
    }

    public static final class client_particle_FlameParticle {
        public static void func_187110_a(net.minecraft.client.particle.FlameParticle o, double a0, double a1, double a2) throws Throwable {o.move(a0, a1, a2);}
        public static int func_189214_a(net.minecraft.client.particle.FlameParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_HugeExplosionParticle {
        public static void func_189213_a(net.minecraft.client.particle.HugeExplosionParticle o) throws Throwable {o.tick();}
        public static int func_189214_a(net.minecraft.client.particle.HugeExplosionParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_HugeExplosionSeedParticle {
        public static void func_189213_a(net.minecraft.client.particle.HugeExplosionSeedParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_ItemPickupParticle {
        public static void func_189213_a(net.minecraft.client.particle.ItemPickupParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_LavaParticle {
        public static void func_189213_a(net.minecraft.client.particle.LavaParticle o) throws Throwable {o.tick();}
        public static int func_189214_a(net.minecraft.client.particle.LavaParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_Particle {
        public static void func_189213_a(net.minecraft.client.particle.Particle o) throws Throwable {o.tick();}
        public static void func_187110_a(net.minecraft.client.particle.Particle o, double a0, double a1, double a2) throws Throwable {o.move(a0, a1, a2);}
        public static void func_70538_b(net.minecraft.client.particle.Particle o, float a0, float a1, float a2) throws Throwable {o.setColor(a0, a1, a2);}
        public static void func_187114_a(net.minecraft.client.particle.Particle o, int a0) throws Throwable {o.setLifetime(a0);}
        public static void func_187108_a(net.minecraft.client.particle.Particle o, net.minecraft.world.phys.AABB a0) throws Throwable {o.setBoundingBox(a0);}
        public static void func_187109_b(net.minecraft.client.particle.Particle o, double a0, double a1, double a2) throws Throwable {o.setPos(a0, a1, a2);}
        public static net.minecraft.client.particle.Particle func_70543_e(net.minecraft.client.particle.Particle o, float a0) throws Throwable {return o.setPower(a0);}
        public static net.minecraft.client.particle.Particle func_70541_f(net.minecraft.client.particle.Particle o, float a0) throws Throwable {return o.scale(a0);}
        public static void func_187112_i(net.minecraft.client.particle.Particle o) throws Throwable {o.remove();}
        public static boolean func_187113_k(net.minecraft.client.particle.Particle o) throws Throwable {return o.isAlive();}
        public static net.minecraft.world.phys.AABB func_187116_l(net.minecraft.client.particle.Particle o) throws Throwable {return o.getBoundingBox();}
    }

    public static final class client_particle_ParticleEngine {
        public static void func_78870_a(net.minecraft.client.particle.ParticleEngine o, net.minecraft.client.multiplayer.ClientLevel a0) throws Throwable {o.setLevel(a0);}
        public static void func_78873_a(net.minecraft.client.particle.ParticleEngine o, net.minecraft.client.particle.Particle a0) throws Throwable {o.add(a0);}
        public static void func_180533_a(net.minecraft.client.particle.ParticleEngine o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1) throws Throwable {o.destroy(a0, a1);}
        public static void func_180532_a(net.minecraft.client.particle.ParticleEngine o, net.minecraft.core.BlockPos a0, net.minecraft.core.Direction a1) throws Throwable {o.crack(a0, a1);}
        public static void func_78868_a(net.minecraft.client.particle.ParticleEngine o) throws Throwable {o.tick();}
        public static java.lang.String func_78869_b(net.minecraft.client.particle.ParticleEngine o) throws Throwable {return o.countParticles();}
    }

    public static final class client_particle_PlayerCloudParticle {
        public static void func_189213_a(net.minecraft.client.particle.PlayerCloudParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_PortalParticle {
        public static void func_189213_a(net.minecraft.client.particle.PortalParticle o) throws Throwable {o.tick();}
        public static void func_187110_a(net.minecraft.client.particle.PortalParticle o, double a0, double a1, double a2) throws Throwable {o.move(a0, a1, a2);}
        public static int func_189214_a(net.minecraft.client.particle.PortalParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_ReversePortalParticle {
        public static void func_189213_a(net.minecraft.client.particle.ReversePortalParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_SimpleAnimatedParticle {
        public static void func_189213_a(net.minecraft.client.particle.SimpleAnimatedParticle o) throws Throwable {o.tick();}
        public static int func_189214_a(net.minecraft.client.particle.SimpleAnimatedParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
        public static void func_187146_c(net.minecraft.client.particle.SimpleAnimatedParticle o, int a0) throws Throwable {o.setColor(a0);}
        public static void func_187145_d(net.minecraft.client.particle.SimpleAnimatedParticle o, int a0) throws Throwable {o.setFadeColor(a0);}
    }

    public static final class client_particle_SingleQuadParticle {
        public static net.minecraft.client.particle.Particle func_70541_f(net.minecraft.client.particle.SingleQuadParticle o, float a0) throws Throwable {return o.scale(a0);}
    }

    public static final class client_particle_SoulParticle {
        public static void func_189213_a(net.minecraft.client.particle.SoulParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_SpellParticle {
        public static void func_189213_a(net.minecraft.client.particle.SpellParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_SquidInkParticle {
        public static void func_189213_a(net.minecraft.client.particle.SquidInkParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_SuspendedTownParticle {
        public static void func_189213_a(net.minecraft.client.particle.SuspendedTownParticle o) throws Throwable {o.tick();}
        public static void func_187110_a(net.minecraft.client.particle.SuspendedTownParticle o, double a0, double a1, double a2) throws Throwable {o.move(a0, a1, a2);}
    }

    public static final class client_particle_TerrainParticle {
        public static int func_189214_a(net.minecraft.client.particle.TerrainParticle o, float a0) throws Throwable {return o.getLightColor(a0);}
    }

    public static final class client_particle_TrackingEmitter {
        public static void func_189213_a(net.minecraft.client.particle.TrackingEmitter o) throws Throwable {o.tick();}
    }

    public static final class client_particle_WakeParticle {
        public static void func_189213_a(net.minecraft.client.particle.WakeParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_WaterCurrentDownParticle {
        public static void func_189213_a(net.minecraft.client.particle.WaterCurrentDownParticle o) throws Throwable {o.tick();}
    }

    public static final class client_particle_WaterDropParticle {
        public static void func_189213_a(net.minecraft.client.particle.WaterDropParticle o) throws Throwable {o.tick();}
    }

    public static final class client_player_AbstractClientPlayer {
        public static float field_184835_a(net.minecraft.client.player.AbstractClientPlayer o) {return o.elytraRotX;}
        public static void field_184835_a(net.minecraft.client.player.AbstractClientPlayer o, float v) {o.elytraRotX = v;}
        public static float field_184836_b(net.minecraft.client.player.AbstractClientPlayer o) {return o.elytraRotY;}
        public static void field_184836_b(net.minecraft.client.player.AbstractClientPlayer o, float v) {o.elytraRotY = v;}
        public static float field_184837_c(net.minecraft.client.player.AbstractClientPlayer o) {return o.elytraRotZ;}
        public static void field_184837_c(net.minecraft.client.player.AbstractClientPlayer o, float v) {o.elytraRotZ = v;}
        public static float func_175156_o(net.minecraft.client.player.AbstractClientPlayer o) throws Throwable {return o.getFieldOfViewModifier();}
        public static boolean func_175149_v(net.minecraft.client.player.AbstractClientPlayer o) throws Throwable {return o.isSpectator();}
        public static boolean func_184812_l_(net.minecraft.client.player.AbstractClientPlayer o) throws Throwable {return o.isCreative();}
    }

    public static final class client_player_Input {
        public static float field_78902_a(net.minecraft.client.player.Input o) {return o.leftImpulse;}
        public static void field_78902_a(net.minecraft.client.player.Input o, float v) {o.leftImpulse = v;}
        public static float field_192832_b(net.minecraft.client.player.Input o) {return o.forwardImpulse;}
        public static void field_192832_b(net.minecraft.client.player.Input o, float v) {o.forwardImpulse = v;}
        public static boolean field_187255_c(net.minecraft.client.player.Input o) {return o.up;}
        public static void field_187255_c(net.minecraft.client.player.Input o, boolean v) {o.up = v;}
        public static boolean field_187256_d(net.minecraft.client.player.Input o) {return o.down;}
        public static void field_187256_d(net.minecraft.client.player.Input o, boolean v) {o.down = v;}
        public static boolean field_187257_e(net.minecraft.client.player.Input o) {return o.left;}
        public static void field_187257_e(net.minecraft.client.player.Input o, boolean v) {o.left = v;}
        public static boolean field_187258_f(net.minecraft.client.player.Input o) {return o.right;}
        public static void field_187258_f(net.minecraft.client.player.Input o, boolean v) {o.right = v;}
        public static boolean field_78901_c(net.minecraft.client.player.Input o) {return o.jumping;}
        public static void field_78901_c(net.minecraft.client.player.Input o, boolean v) {o.jumping = v;}
        public static net.minecraft.world.phys.Vec2 func_190020_b(net.minecraft.client.player.Input o) throws Throwable {return o.getMoveVector();}
    }

    public static final class client_player_LocalPlayer {
        public static net.minecraft.client.multiplayer.ClientPacketListener field_71174_a(net.minecraft.client.player.LocalPlayer o) {return o.connection;}
        public static net.minecraft.client.player.Input field_71158_b(net.minecraft.client.player.LocalPlayer o) {return o.input;}
        public static void field_71158_b(net.minecraft.client.player.LocalPlayer o, net.minecraft.client.player.Input v) {o.input = v;}
        public static float field_71154_f(net.minecraft.client.player.LocalPlayer o) {return o.yBob;}
        public static void field_71154_f(net.minecraft.client.player.LocalPlayer o, float v) {o.yBob = v;}
        public static float field_71155_g(net.minecraft.client.player.LocalPlayer o) {return o.xBob;}
        public static void field_71155_g(net.minecraft.client.player.LocalPlayer o, float v) {o.xBob = v;}
        public static float field_71163_h(net.minecraft.client.player.LocalPlayer o) {return o.yBobO;}
        public static void field_71163_h(net.minecraft.client.player.LocalPlayer o, float v) {o.yBobO = v;}
        public static float field_71164_i(net.minecraft.client.player.LocalPlayer o) {return o.xBobO;}
        public static void field_71164_i(net.minecraft.client.player.LocalPlayer o, float v) {o.xBobO = v;}
        public static void func_70103_a(net.minecraft.client.player.LocalPlayer o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_71152_a(net.minecraft.client.player.LocalPlayer o, float a0, int a1, int a2) throws Throwable {o.setExperienceValues(a0, a1, a2);}
        public static void func_184839_n(net.minecraft.client.player.LocalPlayer o, int a0) throws Throwable {o.setPermissionLevel(a0);}
        public static void func_184185_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.sounds.SoundEvent a0, float a1, float a2) throws Throwable {o.playSound(a0, a1, a2);}
        public static void func_184609_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.InteractionHand a0) throws Throwable {o.swing(a0);}
        public static boolean func_70097_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_71009_b(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.crit(a0);}
        public static boolean func_184205_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.entity.Entity a0, boolean a1) throws Throwable {return o.startRiding(a0, a1);}
        public static void func_184814_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.InteractionHand a1) throws Throwable {o.openItemGui(a0, a1);}
        public static void func_184809_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.level.BaseCommandBlock a0) throws Throwable {o.openMinecartCommandBlock(a0);}
        public static void func_184824_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.level.block.entity.CommandBlockEntity a0) throws Throwable {o.openCommandBlock(a0);}
        public static void func_189807_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.level.block.entity.StructureBlockEntity a0) throws Throwable {o.openStructureBlock(a0);}
        public static void func_146105_b(net.minecraft.client.player.LocalPlayer o, net.minecraft.network.chat.Component a0, boolean a1) throws Throwable {o.displayClientMessage(a0, a1);}
        public static void func_184206_a(net.minecraft.client.player.LocalPlayer o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70691_i(net.minecraft.client.player.LocalPlayer o, float a0) throws Throwable {o.heal(a0);}
        public static void func_71047_c(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.magicCrit(a0);}
        public static void func_184598_c(net.minecraft.client.player.LocalPlayer o, net.minecraft.world.InteractionHand a0) throws Throwable {o.startUsingItem(a0);}
        public static void func_70071_h_(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.aiStep();}
        public static void func_71053_j(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.closeContainer();}
        public static void func_71016_p(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.onUpdateAbilities();}
        public static void func_71150_b(net.minecraft.client.player.LocalPlayer o, float a0) throws Throwable {o.hurtTo(a0);}
        public static void func_175159_q(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.clientSideCloseContainer();}
        public static void func_175163_u(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.sendOpenInventory();}
        public static net.minecraft.stats.StatsCounter func_146107_m(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.getStats();}
        public static float func_110319_bJ(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.getJumpRidingScale();}
        public static boolean func_184838_M(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.isHandsBusy();}
        public static boolean func_189809_N(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.isAutoJumpEnabled();}
        public static void func_70098_U(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.rideTick();}
        public static void func_70626_be(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.serverAiStep();}
        public static boolean func_70613_aW(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.isEffectiveAi();}
        public static boolean func_184587_cr(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.isUsingItem();}
        public static net.minecraft.world.InteractionHand func_184600_cs(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.getUsedItemHand();}
        public static void func_184602_cy(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.stopUsingItem();}
        public static void func_71004_bE(net.minecraft.client.player.LocalPlayer o) throws Throwable {o.respawn();}
        public static boolean func_175144_cb(net.minecraft.client.player.LocalPlayer o) throws Throwable {return o.isLocalPlayer();}
    }

    public static final class client_player_RemotePlayer {
        public static boolean func_70112_a(net.minecraft.client.player.RemotePlayer o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static boolean func_70097_a(net.minecraft.client.player.RemotePlayer o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70071_h_(net.minecraft.client.player.RemotePlayer o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.client.player.RemotePlayer o) throws Throwable {o.aiStep();}
    }

    public static final class client_renderer_BiomeColors_S {
        public static net.minecraft.world.level.ColorResolver field_180291_a() {return net.minecraft.client.renderer.BiomeColors.GRASS_COLOR_RESOLVER;}
        public static net.minecraft.world.level.ColorResolver field_180289_b() {return net.minecraft.client.renderer.BiomeColors.FOLIAGE_COLOR_RESOLVER;}
        public static net.minecraft.world.level.ColorResolver field_180290_c() {return net.minecraft.client.renderer.BiomeColors.WATER_COLOR_RESOLVER;}
    }

    public static final class client_renderer_EffectInstance {
        public static int func_147986_h(net.minecraft.client.renderer.EffectInstance o) throws Throwable {return o.getId();}
        public static void func_147985_d(net.minecraft.client.renderer.EffectInstance o) throws Throwable {o.markDirty();}
        public static com.mojang.blaze3d.shaders.Program func_147989_e(net.minecraft.client.renderer.EffectInstance o) throws Throwable {return o.getVertexProgram();}
        public static com.mojang.blaze3d.shaders.Program func_147994_f(net.minecraft.client.renderer.EffectInstance o) throws Throwable {return o.getFragmentProgram();}
    }

    public static final class client_renderer_FaceInfo {
        public static net.minecraft.client.renderer.FaceInfo.VertexInfo func_179025_a(net.minecraft.client.renderer.FaceInfo o, int a0) throws Throwable {return o.getVertexInfo(a0);}
    }

    public static final class client_renderer_FaceInfo_S {
        public static net.minecraft.client.renderer.FaceInfo func_179027_a(net.minecraft.core.Direction a0) throws Throwable {return net.minecraft.client.renderer.FaceInfo.fromFacing(a0);}
    }

    public static final class client_renderer_FaceInfo_Constants_S {
        public static int field_179181_a() {return net.minecraft.client.renderer.FaceInfo.Constants.MAX_Z;}
        public static int field_179179_b() {return net.minecraft.client.renderer.FaceInfo.Constants.MAX_Y;}
        public static int field_179180_c() {return net.minecraft.client.renderer.FaceInfo.Constants.MAX_X;}
        public static int field_179177_d() {return net.minecraft.client.renderer.FaceInfo.Constants.MIN_Z;}
        public static int field_179178_e() {return net.minecraft.client.renderer.FaceInfo.Constants.MIN_Y;}
        public static int field_179176_f() {return net.minecraft.client.renderer.FaceInfo.Constants.MIN_X;}
    }

    public static final class client_renderer_FaceInfo_VertexInfo {
        public static int field_179184_a(net.minecraft.client.renderer.FaceInfo.VertexInfo o) {return o.xFace;}
        public static int field_179182_b(net.minecraft.client.renderer.FaceInfo.VertexInfo o) {return o.yFace;}
        public static int field_179183_c(net.minecraft.client.renderer.FaceInfo.VertexInfo o) {return o.zFace;}
    }

    public static final class client_renderer_GameRenderer {
        public static net.minecraft.client.renderer.ItemInHandRenderer field_78516_c(net.minecraft.client.renderer.GameRenderer o) {return o.itemInHandRenderer;}
        public static void func_181022_b(net.minecraft.client.renderer.GameRenderer o) throws Throwable {o.shutdownEffect();}
        public static void func_78473_a(net.minecraft.client.renderer.GameRenderer o, float a0) throws Throwable {o.pick(a0);}
        public static void func_147704_a(net.minecraft.client.renderer.GameRenderer o, int a0, int a1) throws Throwable {o.resize(a0, a1);}
        public static void func_175066_a(net.minecraft.client.renderer.GameRenderer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.checkEntityPostEffect(a0);}
        public static void func_190565_a(net.minecraft.client.renderer.GameRenderer o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.displayItemActivation(a0);}
        public static void func_175071_c(net.minecraft.client.renderer.GameRenderer o) throws Throwable {o.togglePostEffect();}
        public static void func_78464_a(net.minecraft.client.renderer.GameRenderer o) throws Throwable {o.tick();}
        public static net.minecraft.client.renderer.PostChain func_147706_e(net.minecraft.client.renderer.GameRenderer o) throws Throwable {return o.currentEffect();}
        public static void func_190564_k(net.minecraft.client.renderer.GameRenderer o) throws Throwable {o.resetData();}
        public static net.minecraft.client.gui.MapRenderer func_147701_i(net.minecraft.client.renderer.GameRenderer o) throws Throwable {return o.getMapRenderer();}
    }

    public static final class client_renderer_GameRenderer_S {
        public static float func_180438_a(net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {return net.minecraft.client.renderer.GameRenderer.getNightVisionScale(a0, a1);}
    }

    public static final class client_renderer_ItemInHandRenderer {
        public static void func_78441_a(net.minecraft.client.renderer.ItemInHandRenderer o) throws Throwable {o.tick();}
        public static void func_187460_a(net.minecraft.client.renderer.ItemInHandRenderer o, net.minecraft.world.InteractionHand a0) throws Throwable {o.itemUsed(a0);}
    }

    public static final class client_renderer_ItemModelShaper {
        public static net.minecraft.client.resources.model.ModelManager func_178083_a(net.minecraft.client.renderer.ItemModelShaper o) throws Throwable {return o.getModelManager();}
        public static void func_178085_b(net.minecraft.client.renderer.ItemModelShaper o) throws Throwable {o.rebuildCache();}
        public static net.minecraft.client.resources.model.BakedModel func_178089_a(net.minecraft.client.renderer.ItemModelShaper o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getItemModel(a0);}
    }

    public static final class client_renderer_LevelRenderer {
        public static void func_174966_b(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.initOutline();}
        public static void func_72720_a(net.minecraft.client.renderer.LevelRenderer o, int a0, int a1) throws Throwable {o.resize(a0, a1);}
        public static void func_147585_a(net.minecraft.client.renderer.LevelRenderer o, int a0, int a1, int a2, int a3, int a4, int a5) throws Throwable {o.setBlocksDirty(a0, a1, a2, a3, a4, a5);}
        public static void func_180440_a(net.minecraft.client.renderer.LevelRenderer o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.globalLevelEvent(a0, a1, a2);}
        public static void func_184376_a(net.minecraft.client.renderer.LevelRenderer o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.level.block.state.BlockState a3, int a4) throws Throwable {o.blockChanged(a0, a1, a2, a3, a4);}
        public static void func_72732_a(net.minecraft.client.renderer.LevelRenderer o, net.minecraft.client.multiplayer.ClientLevel a0) throws Throwable {o.setLevel(a0);}
        public static void func_181023_a(net.minecraft.client.renderer.LevelRenderer o, java.util.Collection a0, java.util.Collection a1) throws Throwable {o.updateGlobalBlockEntities(a0, a1);}
        public static void func_174975_c(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.doEntityOutline();}
        public static void func_180441_b(net.minecraft.client.renderer.LevelRenderer o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.destroyBlockProgress(a0, a1, a2);}
        public static void func_72712_a(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.allChanged();}
        public static java.lang.String func_72723_d(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {return o.getEntityStatistics();}
        public static void func_72734_e(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.tick();}
        public static void func_72728_f(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.clear();}
        public static void func_174979_m(net.minecraft.client.renderer.LevelRenderer o) throws Throwable {o.needsUpdate();}
    }

    public static final class client_renderer_PostChain {
        public static java.lang.String func_148022_b(net.minecraft.client.renderer.PostChain o) throws Throwable {return o.getName();}
        public static void func_148018_a(net.minecraft.client.renderer.PostChain o, float a0) throws Throwable {o.process(a0);}
        public static void func_148026_a(net.minecraft.client.renderer.PostChain o, int a0, int a1) throws Throwable {o.resize(a0, a1);}
        public static com.mojang.blaze3d.pipeline.RenderTarget func_177066_a(net.minecraft.client.renderer.PostChain o, java.lang.String a0) throws Throwable {return o.getTempTarget(a0);}
        public static void func_148020_a(net.minecraft.client.renderer.PostChain o, java.lang.String a0, int a1, int a2) throws Throwable {o.addTempTarget(a0, a1, a2);}
    }

    public static final class client_renderer_PostPass {
        public static com.mojang.blaze3d.pipeline.RenderTarget field_148052_a(net.minecraft.client.renderer.PostPass o) {return o.inTarget;}
        public static com.mojang.blaze3d.pipeline.RenderTarget field_148050_b(net.minecraft.client.renderer.PostPass o) {return o.outTarget;}
        public static void func_148042_a(net.minecraft.client.renderer.PostPass o, float a0) throws Throwable {o.process(a0);}
        public static void func_148041_a(net.minecraft.client.renderer.PostPass o, java.lang.String a0, java.util.function.IntSupplier a1, int a2, int a3) throws Throwable {o.addAuxAsset(a0, a1, a2, a3);}
    }

    public static final class client_renderer_ViewArea {
        public static void func_178160_a(net.minecraft.client.renderer.ViewArea o) throws Throwable {o.releaseAllBuffers();}
        public static void func_178163_a(net.minecraft.client.renderer.ViewArea o, double a0, double a1) throws Throwable {o.repositionCamera(a0, a1);}
    }

    public static final class client_renderer_block_BlockModelShaper {
        public static net.minecraft.client.resources.model.ModelManager func_178126_b(net.minecraft.client.renderer.block.BlockModelShaper o) throws Throwable {return o.getModelManager();}
        public static net.minecraft.client.renderer.texture.TextureAtlasSprite func_178122_a(net.minecraft.client.renderer.block.BlockModelShaper o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getParticleIcon(a0);}
        public static net.minecraft.client.resources.model.BakedModel func_178125_b(net.minecraft.client.renderer.block.BlockModelShaper o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getBlockModel(a0);}
    }

    public static final class client_renderer_block_BlockRenderDispatcher {
        public static net.minecraft.client.renderer.block.BlockModelShaper func_175023_a(net.minecraft.client.renderer.block.BlockRenderDispatcher o) throws Throwable {return o.getBlockModelShaper();}
        public static net.minecraft.client.resources.model.BakedModel func_184389_a(net.minecraft.client.renderer.block.BlockRenderDispatcher o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getBlockModel(a0);}
        public static net.minecraft.client.renderer.block.ModelBlockRenderer func_175019_b(net.minecraft.client.renderer.block.BlockRenderDispatcher o) throws Throwable {return o.getModelRenderer();}
    }

    public static final class client_renderer_texture_AbstractTexture {
        public static void func_174937_a(net.minecraft.client.renderer.texture.AbstractTexture o, boolean a0, boolean a1) throws Throwable {o.setFilter(a0, a1);}
        public static int func_110552_b(net.minecraft.client.renderer.texture.AbstractTexture o) throws Throwable {return o.getId();}
        public static void func_147631_c(net.minecraft.client.renderer.texture.AbstractTexture o) throws Throwable {o.releaseId();}
    }

    public static final class client_renderer_texture_DynamicTexture {
        public static void func_110564_a(net.minecraft.client.renderer.texture.DynamicTexture o) throws Throwable {com.portofino.realtrainmodunofficial.client.render.gpu.Images.changed(o);o.upload();}
    }

    public static final class client_renderer_texture_Stitcher {
        public static int func_110935_a(net.minecraft.client.renderer.texture.Stitcher o) throws Throwable {return o.getWidth();}
        public static int func_110936_b(net.minecraft.client.renderer.texture.Stitcher o) throws Throwable {return o.getHeight();}
        public static void func_94305_f(net.minecraft.client.renderer.texture.Stitcher o) throws Throwable {o.stitch();}
    }

    public static final class client_renderer_texture_Stitcher_Region {
        public static int func_94186_b(net.minecraft.client.renderer.texture.Stitcher.Region o) throws Throwable {return o.getX();}
        public static int func_94185_c(net.minecraft.client.renderer.texture.Stitcher.Region o) throws Throwable {return o.getY();}
    }

    public static final class client_renderer_texture_TextureAtlas {
        public static void func_94248_c(net.minecraft.client.renderer.texture.TextureAtlas o) throws Throwable {o.cycleAnimationFrames();}
        public static void func_110550_d(net.minecraft.client.renderer.texture.TextureAtlas o) throws Throwable {o.tick();}
    }

    public static final class client_renderer_texture_TextureAtlas_S {
        public static net.minecraft.resources.ResourceLocation field_110575_b() {return net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS;}
    }

    public static final class client_renderer_texture_TextureAtlasSprite {
        public static float func_188537_a(net.minecraft.client.renderer.texture.TextureAtlasSprite o, float a0) throws Throwable {return o.getUOffset(a0);}
        public static float func_188536_b(net.minecraft.client.renderer.texture.TextureAtlasSprite o, float a0) throws Throwable {return o.getVOffset(a0);}
        public static float func_94209_e(net.minecraft.client.renderer.texture.TextureAtlasSprite o) throws Throwable {return o.getU0();}
        public static float func_94212_f(net.minecraft.client.renderer.texture.TextureAtlasSprite o) throws Throwable {return o.getU1();}
        public static float func_94206_g(net.minecraft.client.renderer.texture.TextureAtlasSprite o) throws Throwable {return o.getV0();}
        public static float func_94210_h(net.minecraft.client.renderer.texture.TextureAtlasSprite o) throws Throwable {return o.getV1();}
    }

    public static final class client_renderer_texture_TextureManager {
        public static net.minecraft.resources.ResourceLocation func_110578_a(net.minecraft.client.renderer.texture.TextureManager o, java.lang.String a0, net.minecraft.client.renderer.texture.DynamicTexture a1) throws Throwable {return o.register(a0, a1);}
        public static void func_147645_c(net.minecraft.client.renderer.texture.TextureManager o, net.minecraft.resources.ResourceLocation a0) throws Throwable {o.release(a0);}
        public static void func_110550_d(net.minecraft.client.renderer.texture.TextureManager o) throws Throwable {o.tick();}
    }

    public static final class client_renderer_texture_TextureManager_S {
        public static net.minecraft.resources.ResourceLocation field_194008_a() {return net.minecraft.client.renderer.texture.TextureManager.INTENTIONAL_MISSING_TEXTURE;}
    }

    public static final class client_renderer_texture_Tickable {
        public static void func_110550_d(net.minecraft.client.renderer.texture.Tickable o) throws Throwable {o.tick();}
    }

    public static final class client_resources_language_I18n_S {
        public static boolean func_188566_a(java.lang.String a0) throws Throwable {return net.minecraft.client.resources.language.I18n.exists(a0);}
        public static java.lang.String func_135052_a(java.lang.String a0, java.lang.Object[] a1) throws Throwable {return net.minecraft.client.resources.language.I18n.get(a0, a1);}
    }

    public static final class client_resources_language_LanguageManager {
        public static net.minecraft.client.resources.language.LanguageInfo func_191960_a(net.minecraft.client.resources.language.LanguageManager o, java.lang.String a0) throws Throwable {return o.getLanguage(a0);}
        public static java.lang.String func_135041_c(net.minecraft.client.resources.language.LanguageManager o) throws Throwable {return o.getSelected();}
        public static java.util.SortedMap func_135040_d(net.minecraft.client.resources.language.LanguageManager o) throws Throwable {return o.getLanguages();}
    }

    public static final class client_resources_metadata_animation_AnimationFrame {
        public static int func_110496_c(net.minecraft.client.resources.metadata.animation.AnimationFrame o) throws Throwable {return o.getIndex();}
    }

    public static final class client_resources_metadata_animation_AnimationMetadataSection {
        public static int func_110469_d(net.minecraft.client.resources.metadata.animation.AnimationMetadataSection o) throws Throwable {return o.getDefaultFrameTime();}
        public static boolean func_177219_e(net.minecraft.client.resources.metadata.animation.AnimationMetadataSection o) throws Throwable {return o.isInterpolatedFrames();}
    }

    public static final class client_resources_metadata_animation_AnimationMetadataSectionSerializer {
        public static java.lang.String func_110483_a(net.minecraft.client.resources.metadata.animation.AnimationMetadataSectionSerializer o) throws Throwable {return o.getMetadataSectionName();}
    }

    public static final class client_resources_metadata_animation_VillagerMetadataSectionSerializer {
        public static java.lang.String func_110483_a(net.minecraft.client.resources.metadata.animation.VillagerMetadataSectionSerializer o) throws Throwable {return o.getMetadataSectionName();}
    }

    public static final class client_resources_metadata_texture_TextureMetadataSection {
        public static boolean func_110479_a(net.minecraft.client.resources.metadata.texture.TextureMetadataSection o) throws Throwable {return o.isBlur();}
        public static boolean func_110480_b(net.minecraft.client.resources.metadata.texture.TextureMetadataSection o) throws Throwable {return o.isClamp();}
    }

    public static final class client_resources_metadata_texture_TextureMetadataSectionSerializer {
        public static java.lang.String func_110483_a(net.minecraft.client.resources.metadata.texture.TextureMetadataSectionSerializer o) throws Throwable {return o.getMetadataSectionName();}
    }

    public static final class client_resources_sounds_AbstractSoundInstance {
        public static net.minecraft.resources.ResourceLocation func_147650_b(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getLocation();}
        public static net.minecraft.client.sounds.WeighedSoundEvents func_184366_a(net.minecraft.client.resources.sounds.AbstractSoundInstance o, net.minecraft.client.sounds.SoundManager a0) throws Throwable {return o.resolve(a0);}
        public static net.minecraft.client.resources.sounds.Sound func_184364_b(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getSound();}
        public static net.minecraft.sounds.SoundSource func_184365_d(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getSource();}
        public static boolean func_147657_c(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.isLooping();}
        public static int func_147652_d(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getDelay();}
        public static float func_147653_e(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getVolume();}
        public static float func_147655_f(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getPitch();}
        public static double func_147649_g(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getX();}
        public static double func_147654_h(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getY();}
        public static double func_147651_i(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getZ();}
        public static net.minecraft.client.resources.sounds.SoundInstance.Attenuation func_147656_j(net.minecraft.client.resources.sounds.AbstractSoundInstance o) throws Throwable {return o.getAttenuation();}
    }

    public static final class client_resources_sounds_AbstractTickableSoundInstance {
        public static boolean func_147667_k(net.minecraft.client.resources.sounds.AbstractTickableSoundInstance o) throws Throwable {return o.isStopped();}
    }

    public static final class client_resources_sounds_BeeSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.BeeSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_BiomeAmbientSoundsHandler_LoopSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler.LoopSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_ElytraOnPlayerSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_EntityBoundSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.EntityBoundSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_GuardianAttackSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.GuardianAttackSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_MinecartSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.MinecartSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_RidingMinecartSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.RidingMinecartSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_SimpleSoundInstance_S {
        public static net.minecraft.client.resources.sounds.SimpleSoundInstance func_184370_a(net.minecraft.sounds.SoundEvent a0) throws Throwable {return net.minecraft.client.resources.sounds.SimpleSoundInstance.forMusic(a0);}
        public static net.minecraft.client.resources.sounds.SimpleSoundInstance func_184371_a(net.minecraft.sounds.SoundEvent a0, float a1) throws Throwable {return net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(a0, a1);}
        public static net.minecraft.client.resources.sounds.SimpleSoundInstance func_194007_a(net.minecraft.sounds.SoundEvent a0, float a1, float a2) throws Throwable {return net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(a0, a1, a2);}
    }

    public static final class client_resources_sounds_Sound {
        public static net.minecraft.resources.ResourceLocation func_188719_a(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getLocation();}
        public static net.minecraft.resources.ResourceLocation func_188721_b(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getPath();}
        public static net.minecraft.util.valueproviders.SampledFloat func_188724_c(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getVolume();}
        public static net.minecraft.util.valueproviders.SampledFloat func_188725_d(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getPitch();}
        public static int func_148721_a(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getWeight();}
        public static net.minecraft.client.resources.sounds.Sound.Type func_188722_g(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.getType();}
        public static boolean func_188723_h(net.minecraft.client.resources.sounds.Sound o) throws Throwable {return o.shouldStream();}
    }

    public static final class client_resources_sounds_Sound_Type_S {
        public static net.minecraft.client.resources.sounds.Sound.Type func_188704_a(java.lang.String a0) throws Throwable {return net.minecraft.client.resources.sounds.Sound.Type.getByName(a0);}
    }

    public static final class client_resources_sounds_SoundEventRegistration {
        public static java.util.List func_188700_a(net.minecraft.client.resources.sounds.SoundEventRegistration o) throws Throwable {return o.getSounds();}
        public static boolean func_148574_b(net.minecraft.client.resources.sounds.SoundEventRegistration o) throws Throwable {return o.isReplace();}
        public static java.lang.String func_188701_c(net.minecraft.client.resources.sounds.SoundEventRegistration o) throws Throwable {return o.getSubtitle();}
    }

    public static final class client_resources_sounds_SoundInstance {
        public static net.minecraft.resources.ResourceLocation func_147650_b(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getLocation();}
        public static net.minecraft.client.sounds.WeighedSoundEvents func_184366_a(net.minecraft.client.resources.sounds.SoundInstance o, net.minecraft.client.sounds.SoundManager a0) throws Throwable {return o.resolve(a0);}
        public static net.minecraft.client.resources.sounds.Sound func_184364_b(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getSound();}
        public static net.minecraft.sounds.SoundSource func_184365_d(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getSource();}
        public static boolean func_147657_c(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.isLooping();}
        public static int func_147652_d(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getDelay();}
        public static float func_147653_e(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getVolume();}
        public static float func_147655_f(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getPitch();}
        public static double func_147649_g(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getX();}
        public static double func_147654_h(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getY();}
        public static double func_147651_i(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getZ();}
        public static net.minecraft.client.resources.sounds.SoundInstance.Attenuation func_147656_j(net.minecraft.client.resources.sounds.SoundInstance o) throws Throwable {return o.getAttenuation();}
    }

    public static final class client_resources_sounds_TickableSoundInstance {
        public static boolean func_147667_k(net.minecraft.client.resources.sounds.TickableSoundInstance o) throws Throwable {return o.isStopped();}
        public static void func_73660_a(net.minecraft.client.resources.sounds.TickableSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_UnderwaterAmbientSoundInstances_SubSound {
        public static void func_73660_a(net.minecraft.client.resources.sounds.UnderwaterAmbientSoundInstances.SubSound o) throws Throwable {o.tick();}
    }

    public static final class client_resources_sounds_UnderwaterAmbientSoundInstances_UnderwaterAmbientSoundInstance {
        public static void func_73660_a(net.minecraft.client.resources.sounds.UnderwaterAmbientSoundInstances.UnderwaterAmbientSoundInstance o) throws Throwable {o.tick();}
    }

    public static final class client_searchtree_SearchTree {
        public static java.util.List func_194038_a(net.minecraft.client.searchtree.SearchTree o, java.lang.String a0) throws Throwable {return o.search(a0);}
    }

    public static final class client_searchtree_SuffixArray {
        public static void func_194058_a(net.minecraft.client.searchtree.SuffixArray o) throws Throwable {o.generate();}
        public static void func_194057_a(net.minecraft.client.searchtree.SuffixArray o, java.lang.Object a0, java.lang.String a1) throws Throwable {o.add(a0, a1);}
        public static java.util.List func_194055_a(net.minecraft.client.searchtree.SuffixArray o, java.lang.String a0) throws Throwable {return o.search(a0);}
    }

    public static final class client_server_IntegratedPlayerList {
        public static net.minecraft.client.server.IntegratedServer func_72365_p(net.minecraft.client.server.IntegratedPlayerList o) throws Throwable {return o.getServer();}
        public static net.minecraft.nbt.CompoundTag func_72378_q(net.minecraft.client.server.IntegratedPlayerList o) throws Throwable {return o.getSingleplayerData();}
    }

    public static final class client_server_IntegratedServer {
        public static void func_71235_a(net.minecraft.client.server.IntegratedServer o, net.minecraft.world.level.GameType a0) throws Throwable {o.setDefaultGameType(a0);}
        public static void func_71217_p(net.minecraft.client.server.IntegratedServer o, java.util.function.BooleanSupplier a0) throws Throwable {o.tickServer(a0);}
        public static void func_71228_a(net.minecraft.client.server.IntegratedServer o, net.minecraft.CrashReport a0) throws Throwable {o.onServerCrash(a0);}
        public static void func_71263_m(net.minecraft.client.server.IntegratedServer o, boolean a0) throws Throwable {o.halt(a0);}
        public static boolean func_71197_b(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.initServer();}
        public static int func_110455_j(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.getOperatorUserPermissionLevel();}
        public static boolean func_71262_S(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.isDedicatedServer();}
        public static boolean func_181035_ah(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.isEpollEnabled();}
        public static boolean func_82356_Z(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.isCommandBlockEnabled();}
        public static boolean func_71344_c(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.isPublished();}
        public static void func_71260_j(net.minecraft.client.server.IntegratedServer o) throws Throwable {o.stopServer();}
        public static java.nio.file.Path func_71238_n(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.getServerDirectory();}
        public static int func_71215_F(net.minecraft.client.server.IntegratedServer o) throws Throwable {return o.getPort();}
    }

    public static final class client_server_LanServer {
        public static java.lang.String func_77487_a(net.minecraft.client.server.LanServer o) throws Throwable {return o.getMotd();}
        public static java.lang.String func_77488_b(net.minecraft.client.server.LanServer o) throws Throwable {return o.getAddress();}
        public static void func_77489_c(net.minecraft.client.server.LanServer o) throws Throwable {o.updatePingTime();}
    }

    public static final class client_server_LanServerDetection_LanServerList {
        public static void func_77551_a(net.minecraft.client.server.LanServerDetection.LanServerList o, java.lang.String a0, java.net.InetAddress a1) throws Throwable {o.addServer(a0, a1);}
    }

    public static final class client_server_LanServerPinger_S {
        public static java.lang.String func_77524_a(java.lang.String a0) throws Throwable {return net.minecraft.client.server.LanServerPinger.parseMotd(a0);}
        public static java.lang.String func_77525_a(java.lang.String a0, java.lang.String a1) throws Throwable {return net.minecraft.client.server.LanServerPinger.createPingString(a0, a1);}
        public static java.lang.String func_77523_b(java.lang.String a0) throws Throwable {return net.minecraft.client.server.LanServerPinger.parseAddress(a0);}
    }

    public static final class client_sounds_MusicManager {
        public static void func_73660_a(net.minecraft.client.sounds.MusicManager o) throws Throwable {o.tick();}
    }

    public static final class client_sounds_SoundEngine {
        public static void func_148596_a(net.minecraft.client.sounds.SoundEngine o) throws Throwable {o.reload();}
        public static void func_188771_a(net.minecraft.client.sounds.SoundEngine o, net.minecraft.sounds.SoundSource a0, float a1) throws Throwable {o.updateCategoryVolume(a0, a1);}
        public static void func_148602_b(net.minecraft.client.sounds.SoundEngine o, net.minecraft.client.resources.sounds.SoundInstance a0) throws Throwable {o.stop(a0);}
        public static void func_148599_a(net.minecraft.client.sounds.SoundEngine o, net.minecraft.client.resources.sounds.SoundInstance a0, int a1) throws Throwable {o.playDelayed(a0, a1);}
        public static void func_188774_a(net.minecraft.client.sounds.SoundEngine o, net.minecraft.client.sounds.SoundEventListener a0) throws Throwable {o.addEventListener(a0);}
        public static void func_148613_b(net.minecraft.client.sounds.SoundEngine o) throws Throwable {o.destroy();}
        public static void func_188773_b(net.minecraft.client.sounds.SoundEngine o, net.minecraft.client.sounds.SoundEventListener a0) throws Throwable {o.removeEventListener(a0);}
        public static void func_148614_c(net.minecraft.client.sounds.SoundEngine o) throws Throwable {o.stopAll();}
        public static void func_148611_c(net.minecraft.client.sounds.SoundEngine o, net.minecraft.client.resources.sounds.SoundInstance a0) throws Throwable {o.play(a0);}
        public static void func_148610_e(net.minecraft.client.sounds.SoundEngine o) throws Throwable {o.pause();}
        public static void func_148604_f(net.minecraft.client.sounds.SoundEngine o) throws Throwable {o.resume();}
    }

    public static final class client_sounds_SoundManager {
        public static void func_184399_a(net.minecraft.client.sounds.SoundManager o, net.minecraft.sounds.SoundSource a0, float a1) throws Throwable {o.updateSourceVolume(a0, a1);}
        public static void func_147682_a(net.minecraft.client.sounds.SoundManager o, net.minecraft.client.resources.sounds.SoundInstance a0) throws Throwable {o.play(a0);}
        public static void func_147681_a(net.minecraft.client.sounds.SoundManager o, net.minecraft.client.resources.sounds.SoundInstance a0, int a1) throws Throwable {o.playDelayed(a0, a1);}
        public static void func_184402_a(net.minecraft.client.sounds.SoundManager o, net.minecraft.client.sounds.SoundEventListener a0) throws Throwable {o.addListener(a0);}
        public static net.minecraft.client.sounds.WeighedSoundEvents func_184398_a(net.minecraft.client.sounds.SoundManager o, net.minecraft.resources.ResourceLocation a0) throws Throwable {return o.getSoundEvent(a0);}
        public static void func_147689_b(net.minecraft.client.sounds.SoundManager o) throws Throwable {o.pause();}
        public static void func_147683_b(net.minecraft.client.sounds.SoundManager o, net.minecraft.client.resources.sounds.SoundInstance a0) throws Throwable {o.stop(a0);}
        public static void func_184400_b(net.minecraft.client.sounds.SoundManager o, net.minecraft.client.sounds.SoundEventListener a0) throws Throwable {o.removeListener(a0);}
        public static void func_147690_c(net.minecraft.client.sounds.SoundManager o) throws Throwable {o.stop();}
        public static void func_147685_d(net.minecraft.client.sounds.SoundManager o) throws Throwable {o.destroy();}
        public static void func_147687_e(net.minecraft.client.sounds.SoundManager o) throws Throwable {o.resume();}
    }

    public static final class client_sounds_SoundManager_S {
        public static net.minecraft.client.resources.sounds.Sound field_147700_a() {return net.minecraft.client.sounds.SoundManager.EMPTY_SOUND;}
    }

    public static final class client_sounds_WeighedSoundEvents {
        public static void func_188715_a(net.minecraft.client.sounds.WeighedSoundEvents o, net.minecraft.client.sounds.Weighted a0) throws Throwable {o.addSound(a0);}
        public static net.minecraft.network.chat.Component func_188712_c(net.minecraft.client.sounds.WeighedSoundEvents o) throws Throwable {return o.getSubtitle();}
        public static int func_148721_a(net.minecraft.client.sounds.WeighedSoundEvents o) throws Throwable {return o.getWeight();}
    }

    public static final class client_sounds_Weighted {
        public static int func_148721_a(net.minecraft.client.sounds.Weighted o) throws Throwable {return o.getWeight();}
    }

    public static final class client_tutorial_CraftPlanksTutorialStep {
        public static void func_193245_a(net.minecraft.client.tutorial.CraftPlanksTutorialStep o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.CraftPlanksTutorialStep o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193248_b(net.minecraft.client.tutorial.CraftPlanksTutorialStep o) throws Throwable {o.clear();}
    }

    public static final class client_tutorial_FindTreeTutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.FindTreeTutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.FindTreeTutorialStepInstance o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193246_a(net.minecraft.client.tutorial.FindTreeTutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.world.phys.HitResult a1) throws Throwable {o.onLookAt(a0, a1);}
        public static void func_193248_b(net.minecraft.client.tutorial.FindTreeTutorialStepInstance o) throws Throwable {o.clear();}
    }

    public static final class client_tutorial_FindTreeTutorialStepInstance_S {
        public static boolean func_194070_a(net.minecraft.client.player.LocalPlayer a0) throws Throwable {return net.minecraft.client.tutorial.FindTreeTutorialStepInstance.hasPunchedTreesPreviously(a0);}
    }

    public static final class client_tutorial_MovementTutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.MovementTutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193247_a(net.minecraft.client.tutorial.MovementTutorialStepInstance o, net.minecraft.client.player.Input a0) throws Throwable {o.onInput(a0);}
        public static void func_193248_b(net.minecraft.client.tutorial.MovementTutorialStepInstance o) throws Throwable {o.clear();}
    }

    public static final class client_tutorial_OpenInventoryTutorialStep {
        public static void func_193245_a(net.minecraft.client.tutorial.OpenInventoryTutorialStep o) throws Throwable {o.tick();}
        public static void func_193248_b(net.minecraft.client.tutorial.OpenInventoryTutorialStep o) throws Throwable {o.clear();}
        public static void func_193251_c(net.minecraft.client.tutorial.OpenInventoryTutorialStep o) throws Throwable {o.onOpenInventory();}
    }

    public static final class client_tutorial_PunchTreeTutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193250_a(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193248_b(net.minecraft.client.tutorial.PunchTreeTutorialStepInstance o) throws Throwable {o.clear();}
    }

    public static final class client_tutorial_Tutorial {
        public static void func_193296_a(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.onOpenInventory();}
        public static void func_193301_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193297_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.world.phys.HitResult a1) throws Throwable {o.onLookAt(a0, a1);}
        public static void func_193294_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193293_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.player.Input a0) throws Throwable {o.onInput(a0);}
        public static void func_193292_a(net.minecraft.client.tutorial.Tutorial o, net.minecraft.client.tutorial.TutorialSteps a0) throws Throwable {o.setStep(a0);}
        public static void func_193300_b(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.stop();}
        public static void func_193302_c(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.start();}
        public static void func_193303_d(net.minecraft.client.tutorial.Tutorial o) throws Throwable {o.tick();}
        public static net.minecraft.client.Minecraft func_193295_e(net.minecraft.client.tutorial.Tutorial o) throws Throwable {return o.getMinecraft();}
    }

    public static final class client_tutorial_Tutorial_S {
        public static net.minecraft.network.chat.Component func_193291_a(java.lang.String a0) throws Throwable {return net.minecraft.client.tutorial.Tutorial.key(a0);}
    }

    public static final class client_tutorial_TutorialStepInstance {
        public static void func_193245_a(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.tick();}
        public static void func_193252_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.onGetItem(a0);}
        public static void func_193246_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.world.phys.HitResult a1) throws Throwable {o.onLookAt(a0, a1);}
        public static void func_193250_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.multiplayer.ClientLevel a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, float a3) throws Throwable {o.onDestroyBlock(a0, a1, a2, a3);}
        public static void func_193247_a(net.minecraft.client.tutorial.TutorialStepInstance o, net.minecraft.client.player.Input a0) throws Throwable {o.onInput(a0);}
        public static void func_193248_b(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.clear();}
        public static void func_193251_c(net.minecraft.client.tutorial.TutorialStepInstance o) throws Throwable {o.onOpenInventory();}
    }

    public static final class client_tutorial_TutorialSteps {
        public static java.lang.String func_193308_a(net.minecraft.client.tutorial.TutorialSteps o) throws Throwable {return o.getName();}
        public static net.minecraft.client.tutorial.TutorialStepInstance func_193309_a(net.minecraft.client.tutorial.TutorialSteps o, net.minecraft.client.tutorial.Tutorial a0) throws Throwable {return o.create(a0);}
    }

    public static final class client_tutorial_TutorialSteps_S {
        public static net.minecraft.client.tutorial.TutorialSteps func_193307_a(java.lang.String a0) throws Throwable {return net.minecraft.client.tutorial.TutorialSteps.getByName(a0);}
    }
}
