package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.BlendMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.portofino.realtrainmodunofficial.mixin.ParticleAccessor;
import com.portofino.realtrainmodunofficial.mixin.SpriteParticleAccessor;
import jp.ngt.mccompat.DynamicTexture;
import jp.ngt.mccompat.IconCompat;
import jp.ngt.mccompat.client.BlockClientCompat;
import jp.ngt.mccompat.client.EntityRendererCompat;
import jp.ngt.mccompat.client.LegacyCallbacks;
import jp.ngt.mccompat.client.LegacySprites;
import jp.ngt.mccompat.client.TileRendererCompat;
import jp.ngt.mccompat.forge.MinecraftForgeClient;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.User;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 描画・粒子・テクスチャ・シェーダーの旧メンバー */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyPaintMembers {
    private LegacyPaintMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Camera.class, null, CameraStatics.class);
        registry.add(BlockColors.class, OfBlockColors.class, null);
        registry.add(ItemColors.class, OfItemColors.class, null);
        registry.add(PackResources.class, OfPack.class, null);
        registry.add(ResourceManager.class, OfResources.class, null);
        registry.add(LegacyClientMembers.LegacyResource.class, OfResource.class, null);
        registry.add(BakedModel.class, OfModel.class, null);
        registry.add(BakedQuad.class, OfQuad.class, null);
        registry.add(ModelResourceLocation.class, OfModelLocation.class, null);
        registry.add(BlockEntityRenderDispatcher.class, OfTiles.class, null);
        registry.add(BlockEntityRenderer.class, OfTile.class, null);
        registry.add(ItemModelShaper.class, OfItemModels.class, null);
        registry.add(EntityRenderDispatcher.class, OfEntities.class, EntitiesStatics.class);
        registry.add(EntityRenderer.class, OfEntity.class, EntityStatics.class);
        registry.add(LivingEntityRenderer.class, OfLiving.class, null);
        registry.add(PlayerRenderer.class, OfPlayer.class, null);
        registry.add(TextureManager.class, OfTextures.class, null);
        registry.add(AbstractTexture.class, OfTexture.class, null);
        registry.add(TextureAtlasSprite.class, OfSprite.class, null);
        registry.add(Frustum.class, OfFrustum.class, null);
        registry.add(ViewArea.class, OfViewArea.class, null);
        registry.add(PostChain.class, OfChain.class, null);
        registry.add(PostPass.class, OfPass.class, null);
        registry.add(BlendMode.class, null, BlendStatics.class);
        registry.add(EffectInstance.class, OfEffect.class, null);
        registry.add(RenderTarget.class, OfTarget.class, null);
        registry.add(BlockRenderDispatcher.class, OfBlocks.class, null);
        registry.add(LiquidBlockRenderer.class, OfLiquid.class, null);
        registry.add(LevelRenderer.class, OfLevel.class, LevelStatics.class);
        registry.add(GameRenderer.class, OfGame.class, GameStatics.class);
        registry.add(ItemInHandRenderer.class, OfHand.class, HandStatics.class);
        registry.add(VertexFormatElement.class, OfElement.class, null);
        registry.add(VertexFormat.class, OfFormat.class, null);
        registry.add(DefaultVertexFormat.class, null, FormatStatics.class);
        registry.add(TerrainParticle.class, OfDigging.class, null);
        registry.add(Particle.class, OfParticle.class, ParticleStatics.class);
        registry.add(ParticleEngine.class, OfParticles.class, null);
        registry.add(StackedContents.class, OfContents.class, null);
        registry.add(BlockDestructionProgress.class, OfProgress.class, null);
        registry.add(BiomeColors.class, null, BiomeStatics.class);
        registry.add(Screenshot.class, null, ScreenshotStatics.class);
        registry.add(User.class, OfSession.class, null);
        registry.add(Block.class, OfBlockIcons.class, BlockIconStatics.class);
        registry.add(Item.class, OfItemIcons.class, ItemIconStatics.class);
        registry.add(jp.ngt.mccompat.LegacyVariant.class, OfFish.class, null);
        registry.add(ItemStack.class, OfStackIcons.class, null);
        registry.add(LivingEntity.class, OfLivingIcons.class, null);
        registry.add(Slot.class, OfSlotIcons.class, null);
    }

    private static final Map<Integer, LegacyCallbacks.ParticleMaker> PARTICLES = new ConcurrentHashMap<>();

    static void nativeDraw(GLRecorder.NativeDraw draw) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder != null) recorder.nativeDraw(draw);
    }

    private static Vec3 camera() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
    }

    private static Object font() {
        return jp.ngt.mccompat.Minecraft.func_71410_x().field_71466_p;
    }

    private static IconCompat icon(TextureAtlasSprite s) {
        return new IconCompat(s.getU0(), s.getV0(), s.getU1(), s.getV1());
    }

    private static IconCompat icon(String name) {
        return icon(LegacySprites.find(Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS), name));
    }

    /** 箱の線。1 本 2 点 */
    private static void lines(double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b, float a) {
        NGTTessellator t = NGTTessellator.instance;
        t.startDrawing(1);
        t.setColorRGBA_F(r, g, b, a);
        double[] x = {x0, x1}, y = {y0, y1}, z = {z0, z1};
        for (int i = 0; i < 4; i++) {
            int p = i & 1, q = i >> 1;
            t.addVertex(x0, y[p], z[q]);
            t.addVertex(x1, y[p], z[q]);
            t.addVertex(x[p], y0, z[q]);
            t.addVertex(x[p], y1, z[q]);
            t.addVertex(x[p], y[q], z0);
            t.addVertex(x[p], y[q], z1);
        }
        t.draw();
    }

    /** 箱の面 {法線, 4 つの角 (0: 小さい方, 1: 大きい方)} */
    private static final int[][] FACES = {{0, 0, -1, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0, 0}, {0, 0, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1}, {0, -1, 0, 0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1},
        {0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0}, {-1, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0}, {1, 0, 0, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1}};

    private static void faces(double x0, double y0, double z0, double x1, double y1, double z1, float[] color) {
        NGTTessellator t = NGTTessellator.instance;
        t.startDrawingQuads();
        if (color != null) t.setColorRGBA_F(color[0], color[1], color[2], color[3]);
        for (int[] face : FACES) {
            t.setNormal(face[0], face[1], face[2]);
            for (int i = 3; i < 15; i += 3) t.addVertex(face[i] == 0 ? x0 : x1, face[i + 1] == 0 ? y0 : y1, face[i + 2] == 0 ? z0 : z1);
        }
        t.draw();
    }

    public static final class CameraStatics {
        /** projectViewFromEntity */
        public static Vec3 func_178806_a(Entity entity, double partialTicks) { return camera(); }
        public static Vec3 func_74585_b(Entity entity, double partialTicks) { return camera(); }
        /** 目の中のブロック */
        public static BlockState func_186703_a(Level world, Entity entity, float partialTicks) { return world.getBlockState(BlockPos.containing(camera())); }
        public static Block func_151460_a(Level world, Entity entity, float partialTicks) { return func_186703_a(world, entity, partialTicks).getBlock(); }
        /** objectX・Y・Z: 視点から見た体 */
        private static Vec3 offset() {
            Entity entity = Minecraft.getInstance().getCameraEntity();
            return entity == null ? Vec3.ZERO : camera().subtract(entity.getPosition(Minecraft.getInstance().gameRenderer.getMainCamera().getPartialTickTime()));
        }
        public static float field_74592_a() { return (float) offset().x; }
        public static float field_74590_b() { return (float) offset().y; }
        public static float field_74591_c() { return (float) offset().z; }
    }

    public static final class OfBlockColors {
        public static int func_186724_a(BlockColors c, BlockState state, BlockAndTintGetter world, BlockPos pos, int tint) { return c.getColor(state, world, pos, tint); }
        /** registerBlockColorHandler */
        public static void func_186722_a(BlockColors c, LegacyCallbacks.BlockTint color, Block... blocks) {
            c.register((state, world, pos, tint) -> color.func_186720_a(LegacyValues.wrap(state), LegacyValues.wrap(world), LegacyValues.wrap(pos), tint), blocks);
        }
    }

    public static final class OfItemColors {
        /** registerItemColorHandler */
        public static void func_186731_a(ItemColors c, LegacyCallbacks.ItemTint color, Block... blocks) { register(c, color, blocks); }
        public static void func_186730_a(ItemColors c, LegacyCallbacks.ItemTint color, Item... items) { register(c, color, items); }
        private static void register(ItemColors c, LegacyCallbacks.ItemTint color, net.minecraft.world.level.ItemLike[] items) {
            // 昔は不透明度を見ない
            c.register((stack, tint) -> 0xFF000000 | color.func_186726_a(LegacyValues.wrap(stack), tint), items);
        }
    }

    public static final class OfPack {
        /** getInputStream, resourceExists, getResourceDomains */
        public static java.io.InputStream func_110590_a(PackResources p, ResourceLocation name) throws java.io.IOException {
            var found = p.getResource(PackType.CLIENT_RESOURCES, name);
            if (found == null) throw new java.io.FileNotFoundException(name.toString());
            return found.get();
        }
        public static boolean func_110589_b(PackResources p, ResourceLocation name) { return p.getResource(PackType.CLIENT_RESOURCES, name) != null; }
        public static Set<String> func_110587_b(PackResources p) { return p.getNamespaces(PackType.CLIENT_RESOURCES); }
        /** getPackImage, getPackName */
        public static Object func_110586_a(PackResources p) throws java.io.IOException {
            var found = p.getRootResource("pack.png");
            if (found == null) return null;
            try (var stream = found.get()) {
                return javax.imageio.ImageIO.read(stream);
            }
        }
        public static String func_130077_b(PackResources p) { return p.packId(); }
    }

    public static final class OfResources {
        /** getAllResources */
        public static List<Object> func_135056_b(ResourceManager m, ResourceLocation name) throws java.io.IOException {
            List<Object> result = new java.util.ArrayList<>();
            for (var found : m.getResourceStack(name)) {
                try (var stream = found.open()) {
                    result.add(new LegacyClientMembers.LegacyResource(name, stream.readAllBytes()));
                }
            }
            return result;
        }
        /** reloadResources, registerReloadListener */
        public static void func_110541_a(ResourceManager m, Object packs) { Minecraft.getInstance().reloadResourcePacks(); }
        public static void func_110542_a(ResourceManager m, LegacyCallbacks.Reload listener) {
            listener.func_110549_a(m);
            if (m instanceof net.minecraft.server.packs.resources.ReloadableResourceManager reloadable) {
                reloadable.registerReloadListener((ResourceManagerReloadListener) listener::func_110549_a);
            }
        }
    }

    public static final class OfResource {
        public static boolean func_110528_c(LegacyClientMembers.LegacyResource r) { return false; }
        public static String func_177240_d(LegacyClientMembers.LegacyResource r) { return r.location().getNamespace(); }
    }

    public static final class OfModel {
        /** getQuads */
        public static List<BakedQuad> func_188616_a(BakedModel m, BlockState state, Direction side, long seed) { return m.getQuads(state, side, RandomSource.create(seed)); }
        public static boolean func_177555_b(BakedModel m) { return m.useAmbientOcclusion(); }
        public static boolean func_177556_c(BakedModel m) { return m.isGui3d(); }
        public static boolean func_188618_c(BakedModel m) { return m.isCustomRenderer(); }
        public static TextureAtlasSprite func_177554_e(BakedModel m) { return m.getParticleIcon(); }
        public static Object func_177552_f(BakedModel m) { return m.getTransforms(); }
        public static Object func_188617_f(BakedModel m) { return m.getOverrides(); }
    }

    public static final class OfQuad {
        public static TextureAtlasSprite func_187508_a(BakedQuad q) { return q.getSprite(); }
        public static int[] func_178209_a(BakedQuad q) { return q.getVertices(); }
        public static boolean func_178212_b(BakedQuad q) { return q.isTinted(); }
        public static int func_178211_c(BakedQuad q) { return q.getTintIndex(); }
        public static Direction func_178210_d(BakedQuad q) { return q.getDirection(); }
    }

    public static final class OfModelLocation {
        public static String func_177518_c(ModelResourceLocation l) { return l.getVariant(); }
    }

    public static final class OfTiles {
        public static Object field_147553_e(BlockEntityRenderDispatcher d) { return jp.ngt.mccompat.Minecraft.func_71410_x().func_110434_K(); }
        /** world, entity, entityYaw, entityPitch, cameraHitResult */
        public static Level field_147550_f(BlockEntityRenderDispatcher d) { return d.level; }
        public static Entity field_147551_g(BlockEntityRenderDispatcher d) { return d.camera.getEntity(); }
        public static float field_147562_h(BlockEntityRenderDispatcher d) { return d.camera.getYRot(); }
        public static float field_147563_i(BlockEntityRenderDispatcher d) { return d.camera.getXRot(); }
        public static HitResult field_190057_j(BlockEntityRenderDispatcher d) { return d.cameraHitResult; }
        public static double field_147560_j(BlockEntityRenderDispatcher d) { return camera().x; }
        public static double field_147561_k(BlockEntityRenderDispatcher d) { return camera().y; }
        public static double field_147558_l(BlockEntityRenderDispatcher d) { return camera().z; }
        /** getRenderer, hasSpecialRenderer */
        public static Object func_147546_a(BlockEntityRenderDispatcher d, Object type) { return TileRendererCompat.INSTANCE; }
        public static Object func_147547_b(BlockEntityRenderDispatcher d, BlockEntity tile) { return func_147545_a(d, tile) ? TileRendererCompat.INSTANCE : null; }
        public static boolean func_147545_a(BlockEntityRenderDispatcher d, BlockEntity tile) { return tile != null && d.getRenderer(tile) != null; }
        public static Object func_147548_a(BlockEntityRenderDispatcher d) { return font(); }
        /** renderTileEntity */
        public static void func_147544_a(BlockEntityRenderDispatcher d, BlockEntity tile, float partialTicks) {
            Vec3 at = Vec3.atLowerCornerOf(tile.getBlockPos()).subtract(camera());
            NGTRenderer.renderTileEntityByRenderer(tile, at.x, at.y, at.z, partialTicks, MinecraftForgeClient.getRenderPass());
        }
    }

    public static final class OfTile {
        public static Object func_147498_b(BlockEntityRenderer<?> r) { return font(); }
    }

    public static final class OfItemModels {
        /** getParticleIcon, register */
        public static TextureAtlasSprite func_178082_a(ItemModelShaper s, Item item) { return s.getItemModel(item).getParticleIcon(); }
        public static TextureAtlasSprite func_178087_a(ItemModelShaper s, Item item, int meta) { return s.getItemModel(item).getParticleIcon(); }
        public static void func_178086_a(ItemModelShaper s, Item item, int meta, ModelResourceLocation model) { s.register(item, model); }
        public static void func_178080_a(ItemModelShaper s, Item item, LegacyCallbacks.MeshDefinition mesh) {
            if (mesh.func_178113_a(LegacyValues.wrap(new ItemStack(item))) instanceof ModelResourceLocation model) s.register(item, model);
        }
    }

    public static final class OfEntities {
        public static Object field_78724_e(EntityRenderDispatcher r) { return jp.ngt.mccompat.Minecraft.func_71410_x().func_110434_K(); }
        public static Object field_78721_f(EntityRenderDispatcher r) { return r.getItemInHandRenderer(); }
        public static Object func_78715_a(EntityRenderDispatcher r, Object type) { return EntityRendererCompat.INSTANCE; }
        public static boolean func_178635_a(EntityRenderDispatcher r, Entity entity, Frustum camera, double x, double y, double z) { return r.shouldRender(entity, camera, x, y, z); }
        /** renderEntity～ */
        public static void func_188391_a(EntityRenderDispatcher r, Entity entity, double x, double y, double z, float yaw, float partialTicks, boolean box) {
            EntityRendererCompat.INSTANCE.func_76986_a(entity, x, y, z, yaw, partialTicks);
        }
        public static void func_188388_a(EntityRenderDispatcher r, Entity entity, float partialTicks, boolean box) {
            Vec3 at = entity.getPosition(partialTicks).subtract(camera());
            func_188391_a(r, entity, at.x, at.y, at.z, entity.getViewYRot(partialTicks), partialTicks, box);
        }
        public static boolean func_147937_a(EntityRenderDispatcher r, Entity entity, float partialTicks) { return func_147936_a(r, entity, partialTicks, false); }
        public static boolean func_147936_a(EntityRenderDispatcher r, Entity entity, float partialTicks, boolean box) {
            func_188388_a(r, entity, partialTicks, box);
            return true;
        }
        public static boolean func_147940_a(EntityRenderDispatcher r, Entity entity, double x, double y, double z, float yaw, float partialTicks) {
            return func_147939_a(r, entity, x, y, z, yaw, partialTicks, false);
        }
        public static boolean func_147939_a(EntityRenderDispatcher r, Entity entity, double x, double y, double z, float yaw, float partialTicks, boolean box) {
            func_188391_a(r, entity, x, y, z, yaw, partialTicks, box);
            return true;
        }
    }

    public static final class EntitiesStatics {
        public static boolean field_85095_o() { return Minecraft.getInstance().getEntityRenderDispatcher().shouldRenderHitBoxes(); }
        public static void field_85095_o(boolean v) { Minecraft.getInstance().getEntityRenderDispatcher().setRenderHitBoxes(v); }
    }

    public static final class OfEntity {
        public static Object func_76983_a(EntityRenderer<?> r) { return font(); }
        public static Object func_177068_d(EntityRenderer<?> r) { return Minecraft.getInstance().getEntityRenderDispatcher(); }
    }

    public static final class EntityStatics {
        /** renderOffsetAABB, renderAABB: 白い箱 */
        public static void func_76978_a(AABB box, double x, double y, double z) {
            GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
            faces(box.minX + x, box.minY + y, box.minZ + z, box.maxX + x, box.maxY + y, box.maxZ + z, new float[]{1.0F, 1.0F, 1.0F, 1.0F});
            GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        }
        public static void func_76980_a(AABB box) { faces(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, null); }
    }

    public static final class OfLiving {
        /** prepareScale */
        public static float func_188322_c(LivingEntityRenderer<?, ?> r, LivingEntity entity, float partialTicks) {
            GL11Facade.glScalef(-entity.getScale(), -entity.getScale(), entity.getScale());
            GL11Facade.glTranslatef(0.0F, -1.501F, 0.0F);
            return 0.0625F;
        }
    }

    public static final class OfPlayer {
        public static Object func_177087_b(PlayerRenderer r) { return r.getModel(); }
        public static ResourceLocation func_110775_a(PlayerRenderer r, AbstractClientPlayer player) { return r.getTextureLocation(player); }
        /** 腕だけ */
        public static void func_177138_b(PlayerRenderer r, AbstractClientPlayer player) { nativeDraw((pose, buffer, light, overlay) -> r.renderRightHand(pose, buffer, light, player)); }
        public static void func_177139_c(PlayerRenderer r, AbstractClientPlayer player) { nativeDraw((pose, buffer, light, overlay) -> r.renderLeftHand(pose, buffer, light, player)); }
        public static void func_82441_a(PlayerRenderer r, AbstractClientPlayer player) { func_177138_b(r, player); }
    }

    public static final class OfTextures {
        /** loadTexture, loadTickableTexture */
        public static boolean func_110579_a(TextureManager m, ResourceLocation name, Object texture) {
            if (texture instanceof DynamicTexture dynamic) dynamic.location();
            AbstractTexture real = texture instanceof DynamicTexture dynamic ? jp.ngt.mccompat.TextureUtil.nativeTexture(dynamic.func_110552_b()) : texture instanceof AbstractTexture t ? t : null;
            if (real != null) m.register(name, real);
            return real != null;
        }
        public static boolean func_110580_a(TextureManager m, ResourceLocation name, Object texture) { return func_110579_a(m, name, texture); }
        public static boolean func_130088_a(TextureManager m, ResourceLocation name, Object texture) { return func_110579_a(m, name, texture); }
        public static ResourceLocation func_130087_a(TextureManager m, int type) { return TextureAtlas.LOCATION_BLOCKS; }
    }

    public static final class OfTexture {
        /** setBlurMipmap */
        public static void func_174936_b(AbstractTexture t, boolean blur, boolean mipmap) { t.setFilter(blur, mipmap); }
        public static void func_174935_a(AbstractTexture t) { t.setFilter(false, false); }
    }

    public static final class OfSprite {
        /** getFrameTextureData */
        public static int[][] func_147965_a(TextureAtlasSprite s, int frame) throws java.io.IOException {
            ResourceLocation file = s.contents().name().withPath(path -> "textures/" + path + ".png");
            int size = s.contents().width() * s.contents().height();
            int[] all = jp.ngt.mccompat.TextureUtil.func_110986_a(Minecraft.getInstance().getResourceManager(), file);
            int from = Math.min(frame * size, all.length - size);
            return new int[][]{java.util.Arrays.copyOfRange(all, from, from + size)};
        }
    }

    public static final class OfFrustum {
        public static void func_78547_a(Frustum f, double x, double y, double z) { f.prepare(x, y, z); }
        public static boolean func_78548_b(Frustum f, double x0, double y0, double z0, double x1, double y1, double z1) { return f.isVisible(new AABB(x0, y0, z0, x1, y1, z1)); }
        public static boolean func_78546_a(Frustum f, AABB box) { return f.isVisible(box); }
    }

    public static final class OfViewArea {
        public static Object field_178164_f(ViewArea v) { return v.sections; }
        /** markBlocksForUpdate */
        public static void func_187474_a(ViewArea v, int x0, int y0, int z0, int x1, int y1, int z1, boolean now) {
            for (int x = SectionPos.blockToSectionCoord(x0); x <= SectionPos.blockToSectionCoord(x1); x++) {
                for (int y = SectionPos.blockToSectionCoord(y0); y <= SectionPos.blockToSectionCoord(y1); y++) {
                    for (int z = SectionPos.blockToSectionCoord(z0); z <= SectionPos.blockToSectionCoord(z1); z++) v.setDirty(x, y, z, now);
                }
            }
        }
    }

    public static final class OfChain {
        public static void func_148021_a(PostChain c) { c.close(); }
        public static Object func_148023_a(PostChain c, String name, RenderTarget from, RenderTarget to) throws java.io.IOException { return c.addPass(name, from, to, false); }
    }

    public static final class OfPass {
        public static void func_148044_b(PostPass p) { p.close(); }
        public static void func_148045_a(PostPass p, org.joml.Matrix4f projection) { p.setOrthoMatrix(projection); }
        public static Object func_148043_c(PostPass p) { return p.getEffect(); }
    }

    public static final class BlendStatics {
        public static Object func_148110_a(com.google.gson.JsonObject json) { return EffectInstance.parseBlendNode(json); }
    }

    public static final class OfEffect {
        /** deleteShader, endShader, useShader */
        public static void func_147988_a(EffectInstance e) { e.close(); }
        public static void func_147993_b(EffectInstance e) { e.clear(); }
        public static void func_147995_c(EffectInstance e) { e.apply(); }
        public static Object func_147991_a(EffectInstance e, String name) { return e.getUniform(name); }
        public static Object func_147984_b(EffectInstance e, String name) { return e.safeGetUniform(name); }
        /** addSamplerTexture */
        public static void func_147992_a(EffectInstance e, String name, Object texture) {
            e.setSampler(name, () -> switch (texture) {
                case RenderTarget target -> target.getColorTextureId();
                case AbstractTexture real -> real.getId();
                case Number id -> id.intValue();
                case null, default -> 0;
            });
        }
    }

    public static final class OfTarget {
        /** framebufferTexture, depthBuffer */
        public static int field_147617_g(RenderTarget t) { return t.getColorTextureId(); }
        public static int field_147624_h(RenderTarget t) { return t.getDepthTextureId(); }
        public static void func_147613_a(RenderTarget t, int width, int height) { t.resize(width, height, Minecraft.ON_OSX); }
        public static void func_147605_b(RenderTarget t, int width, int height) { t.createBuffers(width, height, Minecraft.ON_OSX); }
        public static void func_147614_f(RenderTarget t) { t.clear(Minecraft.ON_OSX); }
    }

    public static final class OfBlocks {
        /** renderBlockDamage */
        public static void func_175020_a(BlockRenderDispatcher d, BlockState state, BlockPos pos, TextureAtlasSprite crack, BlockAndTintGetter world) {
            String name = crack.contents().name().getPath();
            int stage = Math.clamp(name.charAt(name.length() - 1) - '0', 0, 9);
            nativeDraw((pose, buffer, light, overlay) -> d.renderBreakingTexture(state, pos, world, pose, new com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator(
                buffer.getBuffer(net.minecraft.client.resources.model.ModelBakery.DESTROY_TYPES.get(stage)), pose.last(), 1.0F)));
        }
        /** renderBlockBrightness */
        public static void func_175016_a(BlockRenderDispatcher d, BlockState state, float brightness) {
            GLRecorder recorder = GLRecorder.active();
            if (recorder != null) recorder.renderBlock(state, 0.0F, 0.0F, 0.0F);
        }
    }

    public static final class OfLiquid {
        /** renderFluid: 世界の座標で置く */
        public static boolean func_178270_a(LiquidBlockRenderer r, BlockAndTintGetter world, BlockState state, BlockPos pos, Object target) {
            nativeDraw((pose, buffer, light, overlay) -> {
                var out = buffer.getBuffer(net.minecraft.client.renderer.ItemBlockRenderTypes.getRenderLayer(state.getFluidState()));
                pose.pushPose();
                pose.translate(pos.getX() & ~15, pos.getY() & ~15, pos.getZ() & ~15);
                r.tesselate(world, pos, new PosedConsumer(out, pose.last().copy()), state, state.getFluidState());
                pose.popPose();
            });
            return !state.getFluidState().isEmpty();
        }
    }

    /** 姿勢を掛けてから渡す */
    private record PosedConsumer(com.mojang.blaze3d.vertex.VertexConsumer out, com.mojang.blaze3d.vertex.PoseStack.Pose pose) implements com.mojang.blaze3d.vertex.VertexConsumer {
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) { this.out.addVertex(this.pose, x, y, z); return this; }
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) { this.out.setColor(r, g, b, a); return this; }
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) { this.out.setUv(u, v); return this; }
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { this.out.setUv1(u, v); return this; }
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) { this.out.setUv2(u, v); return this; }
        @Override
        public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) { this.out.setNormal(this.pose, x, y, z); return this; }
    }

    private static Level level() {
        return Minecraft.getInstance().level;
    }

    public static final class OfLevel {
        /** tileEntities */
        public static Object field_147598_a(LevelRenderer r) { return jp.ngt.mccompat.WorldCompat.of(level()).field_147482_g; }
        public static boolean func_184384_n(LevelRenderer r) { return r.hasRenderedAllSections(); }
        /** drawSelectionBox */
        public static void func_72731_b(LevelRenderer r, Player player, HitResult hit, int pass, float partialTicks) {
            if (pass != 0 || !(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK) return;
            Vec3 at = Vec3.atLowerCornerOf(block.getBlockPos()).subtract(camera());
            var shape = level().getBlockState(block.getBlockPos()).getShape(level(), block.getBlockPos());
            if (shape.isEmpty()) return;
            GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
            LevelStatics.func_189697_a(shape.bounds().inflate(0.002D).move(at), 0.0F, 0.0F, 0.0F, 0.4F);
            GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        }
        /** 音 */
        public static void func_184375_a(LevelRenderer r, Player player, SoundEvent sound, SoundSource source, double x, double y, double z, float volume, float pitch) {
            level().playLocalSound(x, y, z, sound, source, volume, pitch, false);
        }
        public static void func_72704_a(LevelRenderer r, String sound, double x, double y, double z, float volume, float pitch) {
            SoundEvent event = jp.ngt.mccompat.LegacySounds.find(sound);
            if (event != null) level().playLocalSound(x, y, z, event, SoundSource.NEUTRAL, volume, pitch, false);
        }
        public static void func_85102_a(LevelRenderer r, Player player, String sound, double x, double y, double z, float volume, float pitch) { func_72704_a(r, sound, x, y, z, volume, pitch); }
        public static void func_72702_a(LevelRenderer r, String record, int x, int y, int z) {
            SoundEvent event = record == null ? null : jp.ngt.mccompat.LegacySounds.find("records." + record);
            LegacyRenderMembers.OfLevelRenderer.func_184377_a(r, event, new BlockPos(x, y, z));
        }
        /** 粒子 */
        public static void func_180442_a(LevelRenderer r, int id, boolean far, double x, double y, double z, double vx, double vy, double vz, int... data) {
            OfParticles.func_178927_a(Minecraft.getInstance().particleEngine, id, x, y, z, vx, vy, vz, data);
        }
        public static void func_190570_a(LevelRenderer r, int id, boolean far, boolean minimal, double x, double y, double z, double vx, double vy, double vz, int... data) {
            func_180442_a(r, id, far, x, y, z, vx, vy, vz, data);
        }
        public static void func_72708_a(LevelRenderer r, String name, double x, double y, double z, double vx, double vy, double vz) {
            jp.ngt.mccompat.WorldCompat.of(level()).func_72869_a(name, x, y, z, vx, vy, vz);
        }
        public static Object func_72726_b(LevelRenderer r, String name, double x, double y, double z, double vx, double vy, double vz) {
            func_72708_a(r, name, x, y, z, vx, vy, vz);
            return null;
        }
        /** playEvent, broadcastSound */
        public static void func_180439_a(LevelRenderer r, Player player, int type, BlockPos pos, int data) { LegacyEvents.of(type, data).play(Minecraft.getInstance().level, null, pos); }
        public static void func_72706_a(LevelRenderer r, Player player, int type, int x, int y, int z, int data) { LegacyEvents.old(type, data).play(Minecraft.getInstance().level, null, new BlockPos(x, y, z)); }
        public static void func_82746_a(LevelRenderer r, int type, int x, int y, int z, int data) { LegacyEvents.old(type, data).playAll(Minecraft.getInstance().level, new BlockPos(x, y, z)); }
        /** destroyBlockPartially */
        public static void func_147587_b(LevelRenderer r, int id, int x, int y, int z, int progress) { r.destroyBlockProgress(id, new BlockPos(x, y, z), progress); }
        /** mark～ForUpdate */
        public static void func_72725_b(LevelRenderer r, int x0, int y0, int z0, int x1, int y1, int z1) { r.setBlocksDirty(x0, y0, z0, x1, y1, z1); }
        public static void func_147586_a(LevelRenderer r, int x, int y, int z) { r.setBlocksDirty(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1); }
        public static void func_147588_b(LevelRenderer r, int x, int y, int z) { func_147586_a(r, x, y, z); }
        public static void func_174959_b(LevelRenderer r, BlockPos p) { func_147586_a(r, p.getX(), p.getY(), p.getZ()); }
    }

    public static final class LevelStatics {
        /** drawSelectionBoundingBox, drawBoundingBox */
        public static void func_189697_a(AABB b, float red, float green, float blue, float alpha) { lines(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, red, green, blue, alpha); }
        public static void func_189694_a(double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b, float a) { lines(x0, y0, z0, x1, y1, z1, r, g, b, a); }
        /** buffer へ 1 本の線で */
        public static void func_189698_a(jp.ngt.mccompat.client.BufferBuilderCompat out, double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b, float a) {
            int[] path = {0, 1, 5, 4, 0, 2, 3, 7, 6, 2, 6, 4, 5, 7, 3, 1};
            for (int i = 0; i < path.length; i++) {
                int p = path[i];
                out.func_181662_b((p & 1) == 0 ? x0 : x1, (p & 2) == 0 ? y0 : y1, (p & 4) == 0 ? z0 : z1).func_181666_a(r, g, b, i == 0 ? 0.0F : a).func_181675_d();
            }
        }
        /** renderFilledBox */
        public static void func_189696_b(AABB b, float red, float green, float blue, float alpha) { func_189695_b(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, red, green, blue, alpha); }
        public static void func_189695_b(double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b, float a) { faces(x0, y0, z0, x1, y1, z1, new float[]{r, g, b, a}); }
        /** addChainedFilledBoxVertices: 帯 */
        public static void func_189693_b(jp.ngt.mccompat.client.BufferBuilderCompat out, double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b, float a) {
            for (int p : new int[]{0, 0, 0, 4, 2, 6, 6, 4, 7, 5, 5, 4, 1, 0, 3, 2, 2, 3, 6, 7, 7, 3, 5, 1, 1, 1}) {
                out.func_181662_b((p & 1) == 0 ? x0 : x1, (p & 2) == 0 ? y0 : y1, (p & 4) == 0 ? z0 : z1).func_181666_a(r, g, b, a).func_181675_d();
            }
        }
        /** drawOutlinedBoundingBox */
        public static void func_147590_a(AABB b, int color) {
            boolean plain = color == -1;
            float[] now = jp.ngt.ngtlib.renderer.LegacyRenderState.current().currentColor();
            lines(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, plain ? now[0] : (color >> 16 & 255) / 255.0F, plain ? now[1] : (color >> 8 & 255) / 255.0F,
                plain ? now[2] : (color & 255) / 255.0F, plain ? now[3] : 1.0F);
        }
    }

    public static final class OfGame {
        /** theShaderGroup, deactivateShader, activateNextShader */
        public static Object field_147707_d(GameRenderer r) { return r.currentEffect(); }
        public static void func_147703_b(GameRenderer r) { r.shutdownEffect(); }
        public static void func_147705_c(GameRenderer r) { r.togglePostEffect(); }
    }

    public static final class GameStatics {
        /** drawNameplate */
        public static void func_189692_a(Object font, String text, float x, float y, float z, int shift, float yaw, float pitch, boolean front, boolean sneaking) {
            var f = jp.ngt.mccompat.Minecraft.func_71410_x().field_71466_p;
            int half = f.func_78256_a(text) / 2;
            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(x, y, z);
            GL11Facade.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11Facade.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
            GL11Facade.glRotatef((front ? -1 : 1) * pitch, 1.0F, 0.0F, 0.0F);
            GL11Facade.glScalef(-0.025F, -0.025F, 0.025F);
            GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
            GL11Facade.glDepthMask(false);
            if (!sneaking) GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
            GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
            NGTTessellator t = NGTTessellator.instance;
            t.startDrawingQuads();
            t.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
            t.addVertex(-half - 1, -1 + shift, 0.0D);
            t.addVertex(-half - 1, 8 + shift, 0.0D);
            t.addVertex(half + 1, 8 + shift, 0.0D);
            t.addVertex(half + 1, -1 + shift, 0.0D);
            t.draw();
            GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
            if (!sneaking) {
                f.func_78276_b(text, -half, shift, 0x20FFFFFF);
                GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
            }
            GL11Facade.glDepthMask(true);
            f.func_78276_b(text, -half, shift, sneaking ? 0x20FFFFFF : -1);
            GL11Facade.glEnable(GL11Facade.GL_LIGHTING);
            GL11Facade.glDisable(GL11Facade.GL_BLEND);
            GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11Facade.glPopMatrix();
        }
    }

    public static final class OfHand {
        /** renderItemSide */
        public static void func_187462_a(ItemInHandRenderer r, LivingEntity entity, ItemStack stack, ItemDisplayContext context, boolean left) {
            nativeDraw((pose, buffer, light, overlay) -> r.renderItem(entity, stack, context, left, pose, buffer, light));
        }
        /** renderItemInFirstPerson: 持っている物を今の位置に */
        public static void func_187457_a(ItemInHandRenderer r, AbstractClientPlayer player, float partialTicks, float pitch, net.minecraft.world.InteractionHand hand, float swing, ItemStack stack, float equip) {
            boolean left = (hand == net.minecraft.world.InteractionHand.MAIN_HAND) == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT);
            func_187462_a(r, player, stack, left ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, left);
        }
        /** resetEquippedProgress */
        public static void func_78444_b(ItemInHandRenderer r) { r.itemUsed(net.minecraft.world.InteractionHand.MAIN_HAND); }
        public static void func_78445_c(ItemInHandRenderer r) { r.itemUsed(net.minecraft.world.InteractionHand.MAIN_HAND); }
    }

    public static final class HandStatics {
        /** renderItemIn2D: 画像に厚みを付ける */
        public static void func_78439_a(Object tessellator, float u0, float v0, float u1, float v1, int width, int height, float depth) {
            NGTTessellator t = NGTTessellator.instance;
            t.startDrawingQuads();
            t.setNormal(0.0F, 0.0F, 1.0F);
            quad(t, new float[][]{{0, 0, 0, u0, v1}, {1, 0, 0, u1, v1}, {1, 1, 0, u1, v0}, {0, 1, 0, u0, v0}});
            t.setNormal(0.0F, 0.0F, -1.0F);
            quad(t, new float[][]{{0, 1, -depth, u0, v0}, {1, 1, -depth, u1, v0}, {1, 0, -depth, u1, v1}, {0, 0, -depth, u0, v1}});
            float halfU = 0.5F * (u0 - u1) / width, halfV = 0.5F * (v1 - v0) / height;
            for (int i = 0; i < width; i++) {
                float x = (float) i / width, u = u0 + (u1 - u0) * x - halfU, next = x + 1.0F / width;
                t.setNormal(-1.0F, 0.0F, 0.0F);
                quad(t, new float[][]{{x, 0, -depth, u, v1}, {x, 0, 0, u, v1}, {x, 1, 0, u, v0}, {x, 1, -depth, u, v0}});
                t.setNormal(1.0F, 0.0F, 0.0F);
                quad(t, new float[][]{{next, 1, -depth, u, v0}, {next, 1, 0, u, v0}, {next, 0, 0, u, v1}, {next, 0, -depth, u, v1}});
            }
            for (int i = 0; i < height; i++) {
                float y = (float) i / height, v = v1 + (v0 - v1) * y - halfV, next = y + 1.0F / height;
                t.setNormal(0.0F, 1.0F, 0.0F);
                quad(t, new float[][]{{0, next, 0, u0, v}, {1, next, 0, u1, v}, {1, next, -depth, u1, v}, {0, next, -depth, u0, v}});
                t.setNormal(0.0F, -1.0F, 0.0F);
                quad(t, new float[][]{{1, y, 0, u1, v}, {0, y, 0, u0, v}, {0, y, -depth, u0, v}, {1, y, -depth, u1, v}});
            }
            t.draw();
        }
        private static void quad(NGTTessellator t, float[][] corners) {
            for (float[] c : corners) t.addVertexWithUV(c[0], c[1], c[2], c[3], c[4]);
        }
    }

    public static final class OfElement {
        public static Object func_177375_c(VertexFormatElement e) { return e.usage(); }
        public static int func_177370_d(VertexFormatElement e) { return e.count(); }
        public static boolean func_177374_g(VertexFormatElement e) { return e.usage() == VertexFormatElement.Usage.POSITION; }
    }

    public static final class OfFormat {
        private static final VertexFormatElement[] UVS = {VertexFormatElement.UV0, VertexFormatElement.UV2, VertexFormatElement.UV1};

        private static int offset(VertexFormat f, VertexFormatElement e) { return f.contains(e) ? f.getOffset(e) : -1; }
        public static boolean func_177350_b(VertexFormat f) { return f.contains(VertexFormatElement.NORMAL); }
        public static int func_177342_c(VertexFormat f) { return offset(f, VertexFormatElement.NORMAL); }
        public static boolean func_177346_d(VertexFormat f) { return f.contains(VertexFormatElement.COLOR); }
        public static int func_177340_e(VertexFormat f) { return offset(f, VertexFormatElement.COLOR); }
        public static boolean func_177347_a(VertexFormat f, int id) { return f.contains(UVS[id]); }
        public static int func_177344_b(VertexFormat f, int id) { return offset(f, UVS[id]); }
        /** getIntegerSize */
        public static int func_181719_f(VertexFormat f) { return f.getVertexSize() / 4; }
        public static List<VertexFormatElement> func_177343_g(VertexFormat f) { return f.getElements(); }
        public static int func_177345_h(VertexFormat f) { return f.getElements().size(); }
        public static VertexFormatElement func_177348_c(VertexFormat f, int index) { return f.getElements().get(index); }
        public static int func_181720_d(VertexFormat f, int index) { return f.getOffset(f.getElements().get(index)); }
    }

    public static final class FormatStatics {
        public static VertexFormat field_176599_b() { return DefaultVertexFormat.NEW_ENTITY; }
        public static VertexFormat field_181703_c() { return DefaultVertexFormat.NEW_ENTITY; }
        public static VertexFormat field_181708_h() { return DefaultVertexFormat.POSITION_COLOR_NORMAL; }
        public static VertexFormat field_181710_j() { return DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL; }
        public static VertexFormat field_181711_k() { return DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR; }
        public static VertexFormatElement field_181713_m() { return VertexFormatElement.POSITION; }
        public static VertexFormatElement field_181714_n() { return VertexFormatElement.COLOR; }
        public static VertexFormatElement field_181715_o() { return VertexFormatElement.UV0; }
        public static VertexFormatElement field_181716_p() { return VertexFormatElement.UV2; }
        public static VertexFormatElement field_181717_q() { return VertexFormatElement.NORMAL; }
    }

    public static final class OfDigging {
        /** setBlockPos, init */
        public static Particle func_174846_a(TerrainParticle p, BlockPos pos) { return p; }
        public static Particle func_174845_l(TerrainParticle p) { return p; }
    }

    public static final class OfParticle {
        public static void func_82338_g(Particle p, float alpha) { ((ParticleAccessor) p).rtmu$alpha(alpha); }
        public static float func_70534_d(Particle p) { return ((ParticleAccessor) p).rtmu$red(); }
        public static float func_70542_f(Particle p) { return ((ParticleAccessor) p).rtmu$green(); }
        public static float func_70535_g(Particle p) { return ((ParticleAccessor) p).rtmu$blue(); }
        public static boolean func_187111_c(Particle p) { return false; }
        /** getFXLayer: 1 ならブロックの絵 */
        public static int func_70537_b(Particle p) { return p instanceof TerrainParticle ? 1 : 0; }
        /** setParticleTexture, setParticleIcon */
        public static void func_187117_a(Particle p, TextureAtlasSprite sprite) { if (p instanceof SpriteParticleAccessor sheet) sheet.rtmu$sprite(sprite); }
        public static void func_110125_a(Particle p, Object icon) { if (icon instanceof TextureAtlasSprite sprite) func_187117_a(p, sprite); }
    }

    public static final class ParticleStatics {
        /** interpPosX・Y・Z, cameraViewDir */
        public static double field_70556_an() { return camera().x; }
        public static double field_70554_ao() { return camera().y; }
        public static double field_70555_ap() { return camera().z; }
        public static Vec3 field_190016_K() { return new Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector()); }
    }

    public static final class OfParticles {
        /** registerParticle */
        public static void func_178929_a(ParticleEngine e, int id, LegacyCallbacks.ParticleMaker maker) { PARTICLES.put(id, maker); }
        /** spawnEffectParticle */
        public static Object func_178927_a(ParticleEngine e, int id, double x, double y, double z, double vx, double vy, double vz, int... data) {
            LegacyCallbacks.ParticleMaker maker = PARTICLES.get(id);
            if (maker == null) {
                LegacyServerMembers.OfLevel.func_175720_a(level(), id, true, x, y, z, vx, vy, vz, data);
                return null;
            }
            if (!(maker.func_178902_a(id, LegacyValues.wrap(level()), x, y, z, vx, vy, vz, data) instanceof Particle made)) return null;
            e.add(made);
            return made;
        }
        /** emitParticleAtEntity */
        public static void func_178926_a(ParticleEngine e, Entity entity, jp.ngt.mccompat.EnumParticleTypes type) { func_191271_a(e, entity, type, 3); }
        public static void func_191271_a(ParticleEngine e, Entity entity, jp.ngt.mccompat.EnumParticleTypes type, int life) {
            if (type.particle != null) e.createTrackingEmitter(entity, type.particle, life);
        }
        /** addBlockDestroyEffects, addBlockHitEffects */
        public static void func_147215_a(ParticleEngine e, int x, int y, int z, Block block, int meta) { e.destroy(new BlockPos(x, y, z), jp.ngt.mccompat.init.Blocks.stateFor(block, meta)); }
        public static void func_78867_a(ParticleEngine e, int x, int y, int z, int side) { e.crack(new BlockPos(x, y, z), Direction.from3DDataValue(side)); }
    }

    public static final class OfContents {
        /** containsItem, tryTake, getBiggestCraftableStack */
        public static boolean func_194120_a(StackedContents c, int item) { return c.contents.get(item) > 0; }
        public static int func_194122_a(StackedContents c, int item, int count) {
            int have = c.contents.get(item);
            if (have < count) return 0;
            c.contents.put(item, have - count);
            return item;
        }
        public static int func_194114_b(StackedContents c, net.minecraft.world.item.crafting.RecipeHolder<?> recipe, it.unimi.dsi.fastutil.ints.IntList out) { return c.getBiggestCraftableStack(recipe, out); }
        public static int func_194121_a(StackedContents c, net.minecraft.world.item.crafting.RecipeHolder<?> recipe, int max, it.unimi.dsi.fastutil.ints.IntList out) { return c.getBiggestCraftableStack(recipe, max, out); }
    }

    public static final class OfProgress {
        public static int func_73110_b(BlockDestructionProgress p) { return p.getPos().getX(); }
        public static int func_73109_c(BlockDestructionProgress p) { return p.getPos().getY(); }
        public static int func_73108_d(BlockDestructionProgress p) { return p.getPos().getZ(); }
    }

    public static final class BiomeStatics {
        public static int func_180286_a(BlockAndTintGetter world, BlockPos pos) { return BiomeColors.getAverageGrassColor(world, pos); }
        public static int func_180287_b(BlockAndTintGetter world, BlockPos pos) { return BiomeColors.getAverageFoliageColor(world, pos); }
        public static int func_180288_c(BlockAndTintGetter world, BlockPos pos) { return BiomeColors.getAverageWaterColor(world, pos); }
    }

    public static final class ScreenshotStatics {
        /** saveScreenshot */
        public static Object func_148260_a(File folder, int width, int height, RenderTarget target) { return func_148259_a(folder, null, width, height, target); }
        public static Object func_148259_a(File folder, String name, int width, int height, RenderTarget target) {
            Screenshot.grab(folder, name, target, text -> Minecraft.getInstance().gui.getChat().addMessage(text));
            return Component.empty();
        }
        /** createScreenshot */
        public static Object func_186719_a(int width, int height, RenderTarget target) throws java.io.IOException {
            try (var image = Screenshot.takeScreenshot(target)) {
                return javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(image.asByteArray()));
            }
        }
    }

    public static final class OfSession {
        public static Object func_152428_f(User u) { return u.getType(); }
    }

    /** 1.7.10 の IIcon */
    public static final class OfBlockIcons {
        public static IconCompat func_149673_e(Block b, Level world, int x, int y, int z, int side) {
            return BlockClientCompat.func_149691_a(b, side, jp.ngt.mccompat.init.Blocks.metaOf(world.getBlockState(new BlockPos(x, y, z))));
        }
        public static IconCompat func_149733_h(Block b, int side) { return BlockClientCompat.func_149691_a(b, side, 0); }
        public static IconCompat func_149735_b(Block b, int side, int meta) { return BlockClientCompat.func_149691_a(b, side, meta); }
        public static IconCompat func_149959_e(Block b) { return icon("brewing_stand_base"); }
        public static IconCompat func_149988_b(Block b, int stage) { return icon("cocoa_stage" + Math.clamp(stage, 0, 2)); }
        /** 背の高い草花: 上か下か */
        public static IconCompat func_149888_a(Block b, boolean top, int meta) {
            String[] names = {"sunflower", "lilac", "tall_grass", "large_fern", "rose_bush", "peony"};
            return icon(names[Math.floorMod(meta, 6)] + (top ? "_top" : "_bottom"));
        }
        public static IconCompat[] field_149891_b(Block b) { return new IconCompat[]{icon("sunflower_front"), icon("sunflower_back")}; }
        public static IconCompat func_150021_e(Block b) { return icon("end_portal_frame_eye"); }
        public static IconCompat func_149840_c(Block b, int layer) { return icon("fire_" + Math.clamp(layer, 0, 1)); }
        public static IconCompat func_150104_b(Block b, int meta) { return icon(net.minecraft.world.item.DyeColor.byId(meta).getName() + "_stained_glass_pane_top"); }
        public static IconCompat func_149872_i(Block b) { return icon(b == net.minecraft.world.level.block.Blocks.MELON_STEM ? "attached_melon_stem" : "attached_pumpkin_stem"); }
        public static IconCompat func_150097_e(Block b) { return icon(b == net.minecraft.world.level.block.Blocks.IRON_BARS ? "iron_bars" : "glass_pane_top"); }
    }

    public static final class BlockIconStatics {
        /** 名前で選ぶ部品の絵 */
        public static IconCompat func_150026_e(String name) { return icon("cauldron_" + name); }
        public static IconCompat func_149916_e(String name) { return icon(name); }
        public static IconCompat func_150074_e(String name) { return icon(name); }
        public static IconCompat func_149803_e(String name) { return icon(name); }
        public static IconCompat func_149990_e() { return icon("grass_side_overlay"); }
        public static IconCompat func_150173_e(String name) { return icon(name.startsWith("cross") ? "redstone_dust_dot" : "redstone_dust_line0"); }
    }

    private static IconCompat itemIcon(Item item) {
        return icon(Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(item).getParticleIcon());
    }

    public static final class OfFish {
        public static IconCompat func_150971_g(jp.ngt.mccompat.LegacyVariant v) { return itemIcon(v.fish(false).getItem()); }
        public static IconCompat func_150979_h(jp.ngt.mccompat.LegacyVariant v) { return v.func_150973_i() ? itemIcon(v.fish(true).getItem()) : null; }
    }

    public static final class OfItemIcons {
        public static IconCompat func_77617_a(Item i, int damage) { return itemIcon(i); }
        public static IconCompat func_77618_c(Item i, int damage, int pass) { return itemIcon(i); }
        public static IconCompat func_77650_f(Item i, ItemStack stack) { return itemIcon(i); }
        /** 引いた弓と、投げた釣り竿 */
        public static IconCompat func_94599_c(Item i, int stage) { return icon("items/bow_pulling_" + Math.clamp(stage, 0, 2)); }
        public static IconCompat func_94597_g(Item i) { return icon("items/fishing_rod_cast"); }
    }

    public static final class ItemIconStatics {
        /** 空の防具の枠 */
        public static IconCompat func_94602_b(int type) { return icon("items/empty_armor_slot_" + new String[]{"helmet", "chestplate", "leggings", "boots"}[type]); }
        public static IconCompat func_94589_d(String name) { return icon("items/" + (name.equals("overlay") ? "potion_overlay" : name.equals("bottle_splash") ? "splash_potion" : "potion")); }
    }

    public static final class OfStackIcons {
        public static IconCompat func_77954_c(ItemStack s) { return itemIcon(s.getItem()); }
    }

    public static final class OfLivingIcons {
        public static IconCompat func_70620_b(LivingEntity e, ItemStack stack, int pass) { return itemIcon(stack.getItem()); }
    }

    public static final class OfSlotIcons {
        public static IconCompat func_75212_b(Slot s) {
            var empty = s.getNoItemIcon();
            return empty == null ? null : icon(Minecraft.getInstance().getTextureAtlas(empty.getFirst()).apply(empty.getSecond()));
        }
    }
}
