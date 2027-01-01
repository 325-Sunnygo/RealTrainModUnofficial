package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.blockentity.SpawnerRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.ShulkerRenderer;
import net.minecraft.client.renderer.entity.SpectralArrowRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.Music;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 言語・リソースパック・スキン・モデルの旧メンバー */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyAssetMembers {
    private LegacyAssetMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(ServerAddress.class, OfAddress.class, AddressStatics.class);
        registry.add(Music.class, OfMusic.class, null);
        registry.add(ClientLanguage.class, OfLocale.class, null);
        registry.add(LanguageManager.class, OfLanguages.class, null);
        registry.add(LanguageInfo.class, OfLanguage.class, null);
        registry.add(DefaultPlayerSkin.class, null, SkinStatics.class);
        registry.add(SkinManager.class, OfSkins.class, SkinsStatics.class);
        registry.add(PackRepository.class, OfPacks.class, PacksStatics.class);
        registry.add(Pack.class, OfPack.class, null);
        registry.add(BlockModelRotation.class, OfRotation.class, RotationStatics.class);
        registry.add(ModelManager.class, OfModels.class, null);
        registry.add(SoundInstance.Attenuation.class, OfAttenuation.class, null);
        registry.add(DebugRenderer.class, OfDebug.class, null);
        registry.add(StructureBlockEditScreen.class, null, StructureScreenStatics.class);
        registry.add(CreateWorldScreen.class, null, CreateWorldStatics.class);
        registry.add(SpectatorGui.class, null, SpectatorStatics.class);
        registry.add(Toast.class, null, ToastStatics.class);
        registry.add(net.minecraft.server.packs.VanillaPackResources.class, null, VanillaPackStatics.class);
        registry.add(ClientRecipeBook.class, null, RecipeBookStatics.class);
        registry.add(BoatRenderer.class, OfBoatRenderer.class, null);
        registry.add(ThrownItemRenderer.class, OfThrownItem.class, null);
        registry.add(Frustum.class, OfClipping.class, ClippingStatics.class);
        registry.add(VertexFormatElement.Type.class, OfElementType.class, null);
        registry.add(VertexFormatElement.Usage.class, OfElementUsage.class, null);
        registry.add(RenderTarget.class, OfTargetColor.class, null);
        registry.add(SpawnerRenderer.class, null, SpawnerStatics.class);
        registry.add(SkullBlockRenderer.class, null, SkullStatics.class);
        registry.add(BeaconRenderer.class, null, BeaconStatics.class);
        registry.add(EnderDragonRenderer.class, null, DragonStatics.class);
        registry.add(ParrotRenderer.class, OfParrot.class, ParrotStatics.class);
        registry.add(ArmorStandRenderer.class, null, ArmorStandStatics.class);
        registry.add(TippableArrowRenderer.class, null, ArrowStatics.class);
        registry.add(SpectralArrowRenderer.class, null, ArrowStatics.class);
        registry.add(ShulkerRenderer.class, null, ShulkerStatics.class);
        registry.add(HumanoidMobRenderer.class, null, ArmorStatics.class);
        registry.add(ItemTransform.class, OfTransform.class, TransformStatics.class);
        registry.add(ItemTransforms.class, OfTransforms.class, TransformsStatics.class);
        registry.add(ItemOverrides.class, null, OverrideStatics.class);
        registry.add(ModelBlockRenderer.class, OfBlockModels.class, null);
        registry.add(SectionRenderDispatcher.RenderSection.class, OfSection.class, null);
    }

    public static final class OfAddress {
        public static String func_78861_a(ServerAddress a) { return a.getHost(); }
        public static int func_78864_b(ServerAddress a) { return a.getPort(); }
    }

    public static final class AddressStatics {
        public static ServerAddress func_78860_a(String text) { return ServerAddress.parseString(text); }
    }

    public static final class OfMusic {
        public static Object func_188768_a(Music m) { return m.getEvent().value(); }
        public static ResourceLocation func_148635_a(Music m) { return m.getEvent().value().getLocation(); }
        public static int func_148634_b(Music m) { return m.getMinDelay(); }
        public static int func_148633_c(Music m) { return m.getMaxDelay(); }
    }

    public static final class OfLocale {
        /** formatMessage */
        public static String func_135023_a(ClientLanguage l, String key, Object... values) { return I18n.get(key, values); }
        public static boolean func_135025_a(ClientLanguage l) { return Minecraft.getInstance().options.forceUnicodeFont().get(); }
    }

    public static final class OfLanguages {
        public static boolean func_135042_a(LanguageManager m) { return Minecraft.getInstance().options.forceUnicodeFont().get(); }
        public static boolean func_135044_b(LanguageManager m) { LanguageInfo now = m.getLanguage(m.getSelected()); return now != null && now.bidirectional(); }
        /** setCurrentLanguage */
        public static void func_135045_a(LanguageManager m, LanguageInfo language) {
            m.getLanguages().forEach((code, info) -> { if (info.equals(language)) m.setSelected(code); });
        }
    }

    public static final class OfLanguage {
        public static boolean func_135035_b(LanguageInfo l) { return l.bidirectional(); }
        public static String func_135034_a(LanguageInfo l) {
            return Minecraft.getInstance().getLanguageManager().getLanguages().entrySet().stream().filter(e -> e.getValue().equals(l)).map(Map.Entry::getKey).findFirst().orElse("en_us");
        }
    }

    public static final class SkinStatics {
        public static ResourceLocation func_177335_a() { return DefaultPlayerSkin.getDefaultTexture(); }
        public static ResourceLocation func_177334_a(UUID id) { return DefaultPlayerSkin.get(id).texture(); }
        public static String func_177332_b(UUID id) { return DefaultPlayerSkin.get(id).model().id(); }
    }

    public static final class OfSkins {
        /** loadProfileTextures, loadSkinFromCache */
        public static void func_152790_a(SkinManager m, com.mojang.authlib.GameProfile profile, Object done, boolean secure) { m.getOrLoad(profile); }
        public static Object func_152788_a(SkinManager m, com.mojang.authlib.GameProfile profile) { m.getOrLoad(profile); return Map.of(); }
        public static ResourceLocation func_152792_a(SkinManager m, com.mojang.authlib.minecraft.MinecraftProfileTexture texture, Object type) { return DefaultPlayerSkin.getDefaultTexture(); }
        public static ResourceLocation func_152789_a(SkinManager m, com.mojang.authlib.minecraft.MinecraftProfileTexture texture, Object type, Object done) { return DefaultPlayerSkin.getDefaultTexture(); }
    }

    public static final class SkinsStatics {
        public static ResourceLocation field_152793_a() { return DefaultPlayerSkin.getDefaultTexture(); }
    }

    public static final class OfPacks {
        /** rprDefaultResourcePack */
        public static PackResources field_110620_b(PackRepository r) { return Minecraft.getInstance().getVanillaPackResources(); }
        public static void func_110611_a(PackRepository r) { r.reload(); }
        /** getRepositoryEntriesAll, getRepositoryEntries, setRepositories */
        public static List<Pack> func_110609_b(PackRepository r) { return List.copyOf(r.getAvailablePacks()); }
        public static List<Pack> func_110613_c(PackRepository r) { return List.copyOf(r.getSelectedPacks()); }
        public static void func_148527_a(PackRepository r, Collection<Pack> packs) { r.setSelected(packs.stream().map(Pack::getId).toList()); }
        public static Object func_110612_e(PackRepository r) { return Minecraft.getInstance().getResourcePackDirectory().toFile(); }
    }

    public static final class PacksStatics {
        public static Map<String, String> func_190115_a() {
            var user = Minecraft.getInstance().getUser();
            return Map.of("X-Minecraft-Username", user.getName(), "X-Minecraft-UUID", String.valueOf(user.getProfileId()), "X-Minecraft-Version", net.minecraft.SharedConstants.getCurrentVersion().getName());
        }
    }

    public static final class OfPack {
        public static PackResources func_110514_c(Pack p) { return p.open(); }
        public static String func_110515_d(Pack p) { return p.getTitle().getString(); }
        public static String func_110519_e(Pack p) { return p.getDescription().getString(); }
        public static int func_183027_f(Pack p) { return net.minecraft.SharedConstants.getCurrentVersion().getPackVersion(net.minecraft.server.packs.PackType.CLIENT_RESOURCES); }
    }

    public static final class OfRotation {
        /** matrix, rotateFace, rotateVertex */
        public static Object func_177525_a(BlockModelRotation r) { return r.getRotation().getMatrix(); }
        public static Direction func_177523_a(BlockModelRotation r, Direction side) { return r.actualRotation().rotate(side); }
        public static int func_177520_a(BlockModelRotation r, Direction side, int vertex) { return vertex; }
    }

    public static final class RotationStatics {
        public static Object func_177524_a(int x, int y) { return BlockModelRotation.by(x, y); }
    }

    public static final class OfModels {
        public static BakedModel func_174953_a(ModelManager m, ModelResourceLocation name) { return m.getModel(name); }
        public static BakedModel func_174951_a(ModelManager m) { return m.getMissingModel(); }
        public static Object func_174952_b(ModelManager m) { return m.getAtlas(TextureAtlas.LOCATION_BLOCKS); }
        public static Object func_174954_c(ModelManager m) { return m.getBlockModelShaper(); }
    }

    public static final class OfAttenuation {
        /** getTypeInt: 0 弱まらない, 2 直線 */
        public static int func_148586_a(SoundInstance.Attenuation a) { return a == SoundInstance.Attenuation.NONE ? 0 : 2; }
    }

    public static final class OfDebug {
        public static Object field_188286_a(DebugRenderer r) { return r.pathfindingRenderer; }
        public static Object field_188287_b(DebugRenderer r) { return r.waterDebugRenderer; }
        public static Object field_190077_c(DebugRenderer r) { return r.chunkBorderRenderer; }
        public static Object field_190078_d(DebugRenderer r) { return r.heightMapRenderer; }
        public static Object field_191325_e(DebugRenderer r) { return r.collisionBoxRenderer; }
        public static Object field_191557_f(DebugRenderer r) { return r.neighborsUpdateRenderer; }
        public static Object field_193852_g(DebugRenderer r) { return r.solidFaceRenderer; }
        public static boolean func_190075_b(DebugRenderer r) { return r.switchRenderChunkborder(); }
    }

    public static final class StructureScreenStatics {
        public static int[] field_190302_a() { return new int[]{200, 208, 203, 205, 14, 211, 199, 207}; }
    }

    public static final class CreateWorldStatics {
        /** getUncollidingSaveDirName */
        public static String func_146317_a(net.minecraft.world.level.storage.LevelStorageSource saves, String name) throws java.io.IOException {
            return net.minecraft.FileUtil.findAvailableName(saves.getBaseDir(), name, "");
        }
    }

    public static final class SpectatorStatics {
        public static ResourceLocation field_175269_a() { return ResourceLocation.withDefaultNamespace("textures/gui/spectator_widgets.png"); }
    }

    public static final class ToastStatics {
        public static ResourceLocation field_193654_a() { return ResourceLocation.withDefaultNamespace("textures/gui/toasts.png"); }
    }

    public static final class VanillaPackStatics {
        public static java.util.Set<String> field_110608_a() { return java.util.Set.of("minecraft", "realms"); }
    }

    public static final class RecipeBookStatics {
        private static ClientRecipeBook book() { return Minecraft.getInstance().player.getRecipeBook(); }
        public static Map<?, ?> field_194086_e() {
            return java.util.Arrays.stream(net.minecraft.client.RecipeBookCategories.values()).collect(java.util.stream.Collectors.toMap(each -> each, book()::getCollection));
        }
        public static List<?> field_194087_f() { return book().getCollections(); }
    }

    public static final class OfBoatRenderer {
        /** setupRotation, setupTranslation */
        public static void func_188311_a(BoatRenderer r, Boat boat, float yaw, float partialTicks) {
            GL11Facade.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
            float time = boat.getHurtTime() - partialTicks, damage = Math.max(0.0F, boat.getDamage() - partialTicks);
            if (time > 0.0F) GL11Facade.glRotatef(Mth.sin(time) * time * damage / 10.0F * boat.getHurtDir(), 1.0F, 0.0F, 0.0F);
            GL11Facade.glScalef(-1.0F, -1.0F, 1.0F);
        }
        public static void func_188309_a(BoatRenderer r, double x, double y, double z) { GL11Facade.glTranslatef(x, y + 0.375D, z); }
    }

    public static final class OfThrownItem {
        public static Object func_177082_d(ThrownItemRenderer<?> r, net.minecraft.world.entity.projectile.ThrowableItemProjectile thrown) { return thrown.getItem(); }
    }

    /** ClippingHelper: 今の視錐台 */
    public static final class OfClipping {
        private static float[] matrix(int name) {
            java.nio.FloatBuffer out = java.nio.FloatBuffer.allocate(16);
            GL11Facade.glGetFloat(name, out);
            return out.array();
        }
        public static float[] field_178625_b(Frustum f) { return matrix(GL11Facade.GL_PROJECTION_MATRIX); }
        public static float[] field_178626_c(Frustum f) { return matrix(GL11Facade.GL_MODELVIEW_MATRIX); }
        public static float[] field_78555_b(Frustum f) { return field_178625_b(f); }
        public static float[] field_78556_c(Frustum f) { return field_178626_c(f); }
        public static float[] field_78554_d(Frustum f) {
            return new org.joml.Matrix4f().set(field_178625_b(f)).mul(new org.joml.Matrix4f().set(field_178626_c(f))).get(new float[16]);
        }
        /** 右・左・下・上・奥・手前の面 */
        public static float[][] field_78557_a(Frustum f) {
            org.joml.Matrix4f clip = new org.joml.Matrix4f().set(field_78554_d(f));
            int[] sides = {org.joml.Matrix4fc.PLANE_PX, org.joml.Matrix4fc.PLANE_NX, org.joml.Matrix4fc.PLANE_NY, org.joml.Matrix4fc.PLANE_PY, org.joml.Matrix4fc.PLANE_PZ, org.joml.Matrix4fc.PLANE_NZ};
            float[][] planes = new float[16][16];
            for (int i = 0; i < 6; i++) {
                org.joml.Vector4f plane = clip.frustumPlane(sides[i], new org.joml.Vector4f());
                planes[i] = new float[]{plane.x, plane.y, plane.z, plane.w};
            }
            return planes;
        }
        /** isBoxInFrustum: カメラから見た位置 */
        public static boolean func_78553_b(Frustum f, double x0, double y0, double z0, double x1, double y1, double z1) {
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            f.prepare(camera.x, camera.y, camera.z);
            return f.isVisible(new AABB(x0, y0, z0, x1, y1, z1).move(camera));
        }
        public static void func_78560_b(Frustum f) { }
    }

    public static final class ClippingStatics {
        public static Object func_78558_a() {
            return new Frustum(new org.joml.Matrix4f().set(OfClipping.field_178626_c(null)), new org.joml.Matrix4f().set(OfClipping.field_178625_b(null)));
        }
    }

    public static final class OfElementType {
        public static int func_177397_c(VertexFormatElement.Type t) { return t.glType(); }
        public static String func_177396_b(VertexFormatElement.Type t) { return t.toString(); }
    }

    public static final class OfElementUsage {
        public static String func_177384_a(VertexFormatElement.Usage u) { return u.toString(); }
    }

    public static final class OfTargetColor {
        private static final Map<RenderTarget, float[]> COLORS = new java.util.WeakHashMap<>();
        /** framebufferColor */
        public static float[] field_147625_i(RenderTarget t) { return COLORS.computeIfAbsent(t, each -> new float[]{1.0F, 1.0F, 1.0F, 0.0F}); }
    }

    public static final class SpawnerStatics {
        /** renderMob */
        public static void func_147517_a(BaseSpawner spawner, double x, double y, double z, float partialTicks) {
            var level = Minecraft.getInstance().level;
            Entity mob = level == null ? null : spawner.getOrCreateDisplayEntity(level, BlockPos.ZERO);
            GLRecorder recorder = GLRecorder.active();
            if (mob == null || recorder == null) return;
            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(x, y + 0.4D, z);
            GL11Facade.glRotatef(Mth.lerp(partialTicks, (float) spawner.getoSpin(), (float) spawner.getSpin()) * 10.0F, 0.0F, 1.0F, 0.0F);
            GL11Facade.glTranslatef(0.0F, -0.2F, 0.0F);
            GL11Facade.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GL11Facade.glScalef(0.4375F, 0.4375F, 0.4375F);
            recorder.renderEntity(mob, 0.0F, 0.0F, 0.0F, 0.0F, partialTicks);
            GL11Facade.glPopMatrix();
        }
    }

    public static final class SkullStatics {
        public static Object field_147536_b() { return new SkullDraw(); }
    }

    /** TileEntitySkullRenderer.instance */
    public static final class SkullDraw {
        private static final SkullBlock.Types[] TYPES = {SkullBlock.Types.SKELETON, SkullBlock.Types.WITHER_SKELETON, SkullBlock.Types.ZOMBIE, SkullBlock.Types.PLAYER, SkullBlock.Types.CREEPER, SkullBlock.Types.DRAGON};

        /** renderSkull */
        public void func_188190_a(float x, float y, float z, Direction side, float rotation, int type, com.mojang.authlib.GameProfile profile, int destroy, float animation) {
            SkullBlock.Types kind = TYPES[Math.clamp(type, 0, 5)];
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                var owner = profile == null ? null : new net.minecraft.world.item.component.ResolvableProfile(profile);
                pose.pushPose();
                pose.translate(x, y, z);
                SkullBlockRenderer.renderSkull(side == null || side.getAxis().isVertical() ? null : side, rotation, animation, pose, buffer, light,
                    SkullBlockRenderer.createSkullRenderers(Minecraft.getInstance().getEntityModels()).get(kind), SkullBlockRenderer.getRenderType(kind, owner));
                pose.popPose();
            });
        }

        public void func_152674_a(float x, float y, float z, int side, float rotation, int type, com.mojang.authlib.GameProfile profile) {
            this.func_188190_a(x, y, z, Direction.from3DDataValue(side), rotation, type, profile, -1, 0.0F);
        }
    }

    public static final class BeaconStatics {
        public static ResourceLocation field_147523_b() { return BeaconRenderer.BEAM_LOCATION; }
        /** renderBeacon */
        public static void func_188206_a(double x, double y, double z, double partialTicks, double scale, List<?> parts, double time) {
            int from = 0;
            for (Object each : parts) {
                var part = (net.minecraft.world.level.block.entity.BeaconBlockEntity.BeaconBeamSection) each;
                int color = part.getColor();
                func_188204_a(x, y, z, partialTicks, scale, time, from, part.getHeight(), new float[]{(color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F});
                from += part.getHeight();
            }
        }
        /** renderBeamSegment */
        public static void func_188204_a(double x, double y, double z, double partialTicks, double scale, double time, int from, int height, float[] color) {
            func_188205_a(x, y, z, partialTicks, scale, time, from, height, color, 0.2D, 0.25D);
        }
        public static void func_188205_a(double x, double y, double z, double partialTicks, double scale, double time, int from, int height, float[] color, double core, double glow) {
            double turn = (time + partialTicks) * -1.5D * 0.025D, scroll = Mth.frac(-(time + partialTicks) * 0.2D - Math.floor(-(time + partialTicks) * 0.1D));
            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(x + 0.5D, y + from, z + 0.5D);
            GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
            GL11Facade.glDisable(GL11Facade.GL_CULL_FACE);
            GL11Facade.glDisable(GL11Facade.GL_BLEND);
            double v = -1.0D + scroll;
            beam(core * Math.sqrt(2.0D), turn * 0.5D, height, color, 1.0F, v, height * scale * 0.5D / core + v);
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
            GL11Facade.glDepthMask(false);
            beam(glow * Math.sqrt(2.0D), Math.PI / 4.0D, height, color, 0.125F, v, height * scale + v);
            GL11Facade.glDepthMask(true);
            GL11Facade.glDisable(GL11Facade.GL_BLEND);
            GL11Facade.glEnable(GL11Facade.GL_CULL_FACE);
            GL11Facade.glEnable(GL11Facade.GL_LIGHTING);
            GL11Facade.glPopMatrix();
        }
        /** 四角い筒 */
        private static void beam(double radius, double turn, double height, float[] color, float alpha, double v0, double v1) {
            NGTTessellator t = NGTTessellator.instance;
            t.startDrawingQuads();
            t.setColorRGBA_F(color[0], color[1], color[2], alpha);
            for (int i = 0; i < 4; i++) {
                double a = turn + i * Math.PI / 2.0D, b = a + Math.PI / 2.0D;
                float ax = (float) (Math.cos(a) * radius), az = (float) (Math.sin(a) * radius), bx = (float) (Math.cos(b) * radius), bz = (float) (Math.sin(b) * radius);
                t.addVertexWithUV(ax, (float) height, az, 1.0F, (float) v1);
                t.addVertexWithUV(ax, 0.0F, az, 1.0F, (float) v0);
                t.addVertexWithUV(bx, 0.0F, bz, 0.0F, (float) v0);
                t.addVertexWithUV(bx, (float) height, bz, 0.0F, (float) v1);
            }
            t.draw();
        }
    }

    public static final class DragonStatics {
        public static ResourceLocation field_110843_g() { return EnderDragonRenderer.CRYSTAL_BEAM_LOCATION; }
        /** renderCrystalBeams */
        public static void func_188325_a(double x, double y, double z, float partialTicks, double x0, double y0, double z0, int age, double x1, double y1, double z1) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                pose.pushPose();
                pose.translate(x, y, z);
                EnderDragonRenderer.renderCrystalBeams((float) (x1 - x0), (float) (y1 - y0 - 1.0D), (float) (z1 - z0), partialTicks, age, pose, buffer, light);
                pose.popPose();
            });
        }
    }

    public static final class OfParrot {
        public static float func_77044_a(ParrotRenderer r, net.minecraft.world.entity.animal.Parrot parrot, float partialTicks) { return r.getBob(parrot, partialTicks); }
    }

    public static final class ParrotStatics {
        public static ResourceLocation[] field_192862_a() {
            return java.util.stream.Stream.of("red_blue", "blue", "green", "yellow_blue", "grey").map(name -> LegacyScreenMembers.texture("entity/parrot/parrot_" + name)).toArray(ResourceLocation[]::new);
        }
    }

    public static final class ArmorStandStatics {
        public static ResourceLocation field_177103_a() { return ArmorStandRenderer.DEFAULT_SKIN_LOCATION; }
    }

    public static final class ArrowStatics {
        public static ResourceLocation field_188305_a() { return TippableArrowRenderer.NORMAL_ARROW_LOCATION; }
        public static ResourceLocation field_188306_b() { return TippableArrowRenderer.TIPPED_ARROW_LOCATION; }
        public static ResourceLocation field_188303_a() { return SpectralArrowRenderer.SPECTRAL_ARROW_LOCATION; }
    }

    public static final class ShulkerStatics {
        public static ResourceLocation[] field_188342_a() {
            return java.util.stream.IntStream.range(0, 16).mapToObj(i -> LegacyScreenMembers.texture("entity/shulker/shulker_" + net.minecraft.world.item.DyeColor.byId(i).getName())).toArray(ResourceLocation[]::new);
        }
    }

    public static final class ArmorStatics {
        /** 1.7.10: 防具の絵 */
        public static ResourceLocation func_110857_a(ArmorItem armor, int slot) { return func_110858_a(armor, slot, null); }
        public static ResourceLocation func_110858_a(ArmorItem armor, int slot, String overlay) {
            ResourceLocation material = armor.getMaterial().unwrapKey().orElseThrow().location();
            return material.withPath(name -> "textures/models/armor/" + name + "_layer_" + (slot == 2 ? 2 : 1) + (overlay == null ? "" : "_" + overlay) + ".png");
        }
    }

    public static final class OfTransform {
        public static Vector3f field_178364_b(ItemTransform t) { return t.rotation; }
        public static Vector3f field_178365_c(ItemTransform t) { return t.translation; }
        public static Vector3f field_178363_d(ItemTransform t) { return t.scale; }
    }

    public static final class TransformStatics {
        public static Object field_178366_a() { return ItemTransform.NO_TRANSFORM; }
    }

    public static final class OfTransforms {
        public static Object field_188036_k(ItemTransforms t) { return t.thirdPersonLeftHand; }
        public static Object field_188037_l(ItemTransforms t) { return t.thirdPersonRightHand; }
        public static Object field_188038_m(ItemTransforms t) { return t.firstPersonLeftHand; }
        public static Object field_188039_n(ItemTransforms t) { return t.firstPersonRightHand; }
        public static Object field_178353_d(ItemTransforms t) { return t.head; }
        public static Object field_178354_e(ItemTransforms t) { return t.gui; }
        public static Object field_181699_o(ItemTransforms t) { return t.ground; }
        public static Object field_181700_p(ItemTransforms t) { return t.fixed; }
        /** applyTransform, getTransform, hasCustomTransform */
        public static void func_181689_a(ItemTransforms t, ItemDisplayContext context) { TransformsStatics.func_188034_a(t.getTransform(context), false); }
        public static Object func_181688_b(ItemTransforms t, ItemDisplayContext context) { return t.getTransform(context); }
        public static boolean func_181687_c(ItemTransforms t, ItemDisplayContext context) { return t.hasTransform(context); }
    }

    public static final class TransformsStatics {
        public static Object field_178357_a() { return ItemTransforms.NO_TRANSFORMS; }
        /** applyTransformSide */
        public static void func_188034_a(ItemTransform t, boolean left) {
            if (t == ItemTransform.NO_TRANSFORM) return;
            int side = left ? -1 : 1;
            GL11Facade.glTranslatef(side * t.translation.x(), t.translation.y(), t.translation.z());
            GL11Facade.glRotatef(t.rotation.x(), 1.0F, 0.0F, 0.0F);
            GL11Facade.glRotatef(side * t.rotation.y(), 0.0F, 1.0F, 0.0F);
            GL11Facade.glRotatef(side * t.rotation.z(), 0.0F, 0.0F, 1.0F);
            GL11Facade.glScalef(t.scale.x(), t.scale.y(), t.scale.z());
        }
    }

    public static final class OverrideStatics {
        public static Object field_188022_a() { return ItemOverrides.EMPTY; }
    }

    public static final class OfBlockModels {
        private static boolean quads(BakedModel model, BlockState state, BlockAndTintGetter world, BlockPos pos, boolean cull, long seed, float[] tint) {
            NGTTessellator t = NGTTessellator.instance;
            boolean drawn = false;
            for (int i = 0; i < 7; i++) {
                Direction side = i == 6 ? null : Direction.from3DDataValue(i);
                if (side != null && cull && !net.minecraft.world.level.block.Block.shouldRenderFace(state, world, pos, side, pos.relative(side))) continue;
                for (BakedQuad quad : model.getQuads(state, side, RandomSource.create(seed))) {
                    drawn = true;
                    quad(t, quad, state, world, pos, tint);
                }
            }
            return drawn;
        }
        private static void quad(NGTTessellator t, BakedQuad quad, BlockState state, BlockAndTintGetter world, BlockPos pos, float[] tint) {
            float[] color = tint.clone();
            if (quad.isTinted() && state != null) {
                int rgb = Minecraft.getInstance().getBlockColors().getColor(state, world, pos, quad.getTintIndex());
                color = new float[]{color[0] * (rgb >> 16 & 255) / 255.0F, color[1] * (rgb >> 8 & 255) / 255.0F, color[2] * (rgb & 255) / 255.0F};
            }
            float shade = world == null ? 1.0F : world.getShade(quad.getDirection(), quad.isShade());
            t.setColorOpaque_F(color[0] * shade, color[1] * shade, color[2] * shade);
            var normal = quad.getDirection().getNormal();
            t.setNormal(normal.getX(), normal.getY(), normal.getZ());
            if (world != null) t.setBrightness(net.minecraft.client.renderer.LevelRenderer.getLightColor(world, state, pos.relative(quad.getDirection())));
            int[] data = quad.getVertices();
            int size = data.length / 4, x = pos == null ? 0 : pos.getX(), y = pos == null ? 0 : pos.getY(), z = pos == null ? 0 : pos.getZ();
            for (int i = 0; i < data.length; i += size) {
                t.addVertexWithUV(x + Float.intBitsToFloat(data[i]), y + Float.intBitsToFloat(data[i + 1]), z + Float.intBitsToFloat(data[i + 2]),
                    Float.intBitsToFloat(data[i + 4]), Float.intBitsToFloat(data[i + 5]));
            }
        }
        /** renderModel～: 始めた描画に足す */
        public static boolean func_178267_a(ModelBlockRenderer r, BlockAndTintGetter world, BakedModel model, BlockState state, BlockPos pos, Object buffer, boolean cull) {
            return func_187493_a(r, world, model, state, pos, buffer, cull, state.getSeed(pos));
        }
        public static boolean func_187493_a(ModelBlockRenderer r, BlockAndTintGetter world, BakedModel model, BlockState state, BlockPos pos, Object buffer, boolean cull, long seed) {
            return quads(model, state, world, pos, cull, seed, new float[]{1.0F, 1.0F, 1.0F});
        }
        public static boolean func_187498_b(ModelBlockRenderer r, BlockAndTintGetter world, BakedModel model, BlockState state, BlockPos pos, Object buffer, boolean cull, long seed) {
            return func_187493_a(r, world, model, state, pos, buffer, cull, seed);
        }
        public static boolean func_187497_c(ModelBlockRenderer r, BlockAndTintGetter world, BakedModel model, BlockState state, BlockPos pos, Object buffer, boolean cull, long seed) {
            return func_187493_a(r, world, model, state, pos, buffer, cull, seed);
        }
        /** renderModelBrightness～: 1 個だけ描く */
        public static void func_187495_a(ModelBlockRenderer r, BlockState state, BakedModel model, float brightness, float red, float green, float blue) {
            NGTTessellator.instance.startDrawingQuads();
            quads(model, state, null, null, false, 42L, new float[]{red * brightness, green * brightness, blue * brightness});
            NGTTessellator.instance.draw();
        }
        public static void func_178262_a(ModelBlockRenderer r, BakedModel model, float brightness, float red, float green, float blue) { func_187495_a(r, null, model, brightness, red, green, blue); }
        public static void func_178266_a(ModelBlockRenderer r, BakedModel model, BlockState state, float brightness, boolean glint) { func_187495_a(r, state, model, brightness, 1.0F, 1.0F, 1.0F); }
    }

    public static final class OfSection {
        public static AABB field_178591_c(SectionRenderDispatcher.RenderSection s) { return s.getBoundingBox(); }
        public static AABB field_78938_r(SectionRenderDispatcher.RenderSection s) { return s.getBoundingBox(); }
        public static BlockPos func_178568_j(SectionRenderDispatcher.RenderSection s) { return s.getOrigin(); }
        public static BlockPos func_181701_a(SectionRenderDispatcher.RenderSection s, Direction side) { return s.getRelativeOrigin(side); }
        public static Object func_178571_g(SectionRenderDispatcher.RenderSection s) { return s.getCompiled(); }
        public static void func_189562_a(SectionRenderDispatcher.RenderSection s, int x, int y, int z) { s.setOrigin(x, y, z); }
        /** setNeedsUpdate, clearNeedsUpdate, needsUpdate */
        public static void func_178575_a(SectionRenderDispatcher.RenderSection s, boolean now) { s.setDirty(now); }
        public static void func_188282_m(SectionRenderDispatcher.RenderSection s) { s.setNotDirty(); }
        public static boolean func_178569_m(SectionRenderDispatcher.RenderSection s) { return s.isDirty(); }
        public static boolean func_188281_o(SectionRenderDispatcher.RenderSection s) { return s.isDirtyFromPlayer(); }
        public static Object func_188283_p(SectionRenderDispatcher.RenderSection s) { return Minecraft.getInstance().level; }
        /** WorldRenderer */
        public static List<?> field_147895_x(SectionRenderDispatcher.RenderSection s) { return s.getCompiled().getRenderableBlockEntities(); }
        public static boolean[] field_78928_m(SectionRenderDispatcher.RenderSection s) { return new boolean[]{s.getCompiled().isEmpty(net.minecraft.client.renderer.RenderType.solid()), s.getCompiled().isEmpty(net.minecraft.client.renderer.RenderType.translucent())}; }
        public static Object field_78924_a(SectionRenderDispatcher.RenderSection s) { return Minecraft.getInstance().level; }
        public static int field_78923_c(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getX(); }
        public static int field_78920_d(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getY(); }
        public static int field_78921_e(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getZ(); }
        public static int field_78925_n(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getX() + 8; }
        public static int field_78926_o(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getY() + 8; }
        public static int field_78940_p(SectionRenderDispatcher.RenderSection s) { return s.getOrigin().getZ() + 8; }
        public static boolean field_78939_q(SectionRenderDispatcher.RenderSection s) { return s.isDirty(); }
        public static int field_78937_s(SectionRenderDispatcher.RenderSection s) { return s.index; }
        public static void func_78913_a(SectionRenderDispatcher.RenderSection s, int x, int y, int z) { s.setOrigin(x, y, z); }
        public static float func_78912_a(SectionRenderDispatcher.RenderSection s, Entity entity) { return (float) s.getOrigin().offset(8, 8, 8).distToCenterSqr(entity.position()); }
    }
}
