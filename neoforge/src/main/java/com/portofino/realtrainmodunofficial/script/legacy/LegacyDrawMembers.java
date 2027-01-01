package com.portofino.realtrainmodunofficial.script.legacy;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import jp.ngt.mccompat.client.EntityRendererCompat;
import jp.ngt.mccompat.client.TileRendererCompat;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.ngtlib.renderer.LegacyItemRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.block.model.multipart.Selector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** 描く側の残り。生き物・タイル・文字・持ち物・シェーダー */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyDrawMembers {
    private LegacyDrawMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(LegacyClientMembers.LegacyResource.class, OfResource.class, null);
        registry.add(KeyMapping.class, OfKey.class, null);
        registry.add(Minecraft.class, OfMinecraft.class, null);
        registry.add(Options.class, null, OptionStatics.class);
        registry.add(Font.class, OfFont.class, null);
        registry.add(ProgressScreen.class, OfProgress.class, null);
        registry.add(CraftingScreen.class, OfCrafting.class, null);
        registry.add(ClientChunkCache.class, OfChunks.class, null);
        registry.add(SectionRenderDispatcher.RenderSection.class, OfSection.class, null);
        registry.add(GameRenderer.class, OfGame.class, null);
        registry.add(ItemInHandRenderer.class, OfHand.class, null);
        registry.add(LevelRenderer.class, OfLevel.class, null);
        registry.add(LegacyItemRenderer.class, OfItems.class, null);
        registry.add(BeaconRenderer.class, OfBeacon.class, null);
        registry.add(SkullBlockRenderer.class, OfSkull.class, null);
        registry.add(BlockEntityRenderer.class, OfTile.class, null);
        registry.add(BlockEntityRenderDispatcher.class, OfTiles.class, null);
        registry.add(EntityRenderer.class, OfEntity.class, null);
        registry.add(LivingEntityRenderer.class, OfLiving.class, null);
        registry.add(EntityRenderDispatcher.class, OfEntities.class, null);
        registry.add(ProgramManager.class, OfPrograms.class, null);
        registry.add(Uniform.class, OfUniform.class, null);
        registry.add(AbstractTexture.class, OfTexture.class, null);
        registry.add(TextureManager.class, OfTextures.class, null);
        registry.add(ResourceManagerReloadListener.class, OfReload.class, null);
        registry.add(net.minecraft.server.packs.resources.PreparableReloadListener.class, OfReload.class, null);
        registry.add(SoundManager.class, OfSounds.class, null);
        registry.add(Sound.class, OfSound.class, null);
        registry.add(Toast.class, OfToast.class, null);
        registry.add(ClientLanguage.class, OfLanguage.class, null);
        registry.add(BlockRenderDispatcher.class, OfBlocks.class, null);
        registry.add(ItemOverride.class, OfOverride.class, null);
        registry.add(ItemModelGenerator.class, OfGenerator.class, GeneratorStatics.class);
        registry.add(Variant.class, OfVariant.class, null);
        registry.add(Selector.class, OfSelector.class, null);
        registry.add(BlockFaceUV.class, OfUv.class, null);
        registry.add(FaceBakery.class, OfBakery.class, BakeryStatics.class);
        registry.add(VertexFormatElement.class, OfElement.class, null);
        registry.add(VertexFormatElement.Type.class, OfElementType.class, null);
        registry.add(VertexFormat.class, OfFormat.class, null);
        registry.add(VisGraph.class, OfGraph.class, null);
        registry.add(HotbarManager.class, OfHotbars.class, null);
        registry.add(Particle.class, OfParticle.class, null);
        registry.add(Block.class, OfBlock.class, null);
    }

    private static jp.ngt.mccompat.Minecraft.FontRendererCompat font() {
        return jp.ngt.mccompat.Minecraft.func_71410_x().field_71466_p;
    }

    /** 新旧どちらの Vector3f でも */
    private static Vector3f vector(Object value) {
        return value instanceof jp.ngt.mccompat.lwjgl.Vector3f old ? new Vector3f(old.x, old.y, old.z) : (Vector3f) value;
    }

    public static final class OfResource {
        /** getMetadata: 中身の JSON */
        public static Object func_110526_a(LegacyClientMembers.LegacyResource r, String section) throws java.io.IOException {
            var file = Minecraft.getInstance().getResourceManager().getResource(r.location().withSuffix(".mcmeta"));
            if (file.isEmpty()) return null;
            try (var reader = file.get().openAsReader()) {
                return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject().get(section);
            }
        }
    }

    public static final class OfKey {
        /** setKeyCode (LWJGL 2) */
        public static void func_151462_b(KeyMapping k, int code) {
            k.setKey(code < 0 ? InputConstants.Type.MOUSE.getOrCreate(code + 100) : code == 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYSYM.getOrCreate(Keyboard.toGlfw(code)));
        }
    }

    public static final class OfMinecraft {
        public static Object field_71464_q(Minecraft mc) { return font(); }
        public static Object func_175597_ag(Minecraft mc) { return mc.getEntityRenderDispatcher().getItemInHandRenderer(); }
        /** draw: 画面へ四角を 1 枚 */
        public static void func_181536_a(Minecraft mc, int x, int y, int u, int v, int width, int height, int red, int green, int blue, int alpha) {
            NGTTessellator t = NGTTessellator.instance;
            t.startDrawingQuads();
            t.setColorRGBA(red, green, blue, alpha);
            t.addVertexWithUV(x, y + height, 0.0F, u / 256.0F, (v + height) / 256.0F);
            t.addVertexWithUV(x + width, y + height, 0.0F, (u + width) / 256.0F, (v + height) / 256.0F);
            t.addVertexWithUV(x + width, y, 0.0F, (u + width) / 256.0F, v / 256.0F);
            t.addVertexWithUV(x, y, 0.0F, u / 256.0F, v / 256.0F);
            t.draw();
        }
    }

    public static final class OptionStatics {
        /** getKeyDisplayString, isKeyDown */
        public static String func_74298_c(int code) { return code < 0 ? "Button " + (code + 101) : Keyboard.getKeyName(code); }
        public static boolean func_100015_a(KeyMapping key) { return key.isDown(); }
    }

    public static final class OfFont {
        public static int func_78261_a(Font f, String text, float x, float y, int color) { return font().func_175063_a(text, x, y, color); }
        public static int func_78276_b(Font f, String text, float x, float y, int color) { return font().func_175065_a(text, x, y, color, false); }
        public static int func_85187_a(Font f, String text, int x, int y, int color, boolean shadow) { return font().func_175065_a(text, x, y, color, shadow); }
        public static int func_175063_a(Font f, String text, float x, float y, int color) { return font().func_175063_a(text, x, y, color); }
        public static int func_175065_a(Font f, String text, float x, float y, int color, boolean shadow) { return font().func_175065_a(text, x, y, color, shadow); }
        public static int func_78263_a(Font f, char c) { return f.width(String.valueOf(c)); }
        public static String func_78269_a(Font f, String text, int width) { return f.plainSubstrByWidth(text, width); }
        public static String func_78262_a(Font f, String text, int width, boolean reverse) { return f.plainSubstrByWidth(text, width, reverse); }
        public static void func_78279_b(Font f, String text, int x, int y, int width, int color) { font().func_78279_b(text, x, y, width, color); }
        public static boolean func_82883_a(Font f) { return font().func_82883_a(); }
        public static void func_78264_a(Font f, boolean on) { font().func_78264_a(on); }
        public static void func_78275_b(Font f, boolean on) { font().func_78275_b(on); }
        public static List<String> func_78271_c(Font f, String text, int width) { return font().func_78271_c(text, width); }
        public static void func_110549_a(Font f, ResourceManager manager) { }
    }

    public static final class OfProgress {
        public static void func_73720_a(ProgressScreen s, String text) { s.progressStartNoAbort(net.minecraft.network.chat.Component.translatable(text)); }
        public static void func_73721_b(ProgressScreen s, String text) { s.progressStart(net.minecraft.network.chat.Component.translatable(text)); }
        public static void func_73719_c(ProgressScreen s, String text) { s.progressStage(net.minecraft.network.chat.Component.translatable(text)); }
    }

    public static final class OfCrafting {
        public static void func_192043_J_(CraftingScreen s) { s.recipesUpdated(); }
        public static Object func_194310_f(CraftingScreen s) { return s.getRecipeBookComponent(); }
    }

    public static final class OfChunks {
        public static Object func_73158_c(ClientChunkCache c, int x, int z) { return c.getChunk(x, z, true); }
        public static Object func_73154_d(ClientChunkCache c, int x, int z) { return c.getChunk(x, z, true); }
        public static Object func_186025_d(ClientChunkCache c, int x, int z) { return c.getChunk(x, z, true); }
        public static Object func_186026_b(ClientChunkCache c, int x, int z) { return c.getChunkNow(x, z); }
        public static boolean func_191062_e(ClientChunkCache c, int x, int z) { return c.hasChunk(x, z); }
        public static void func_104112_b(ClientChunkCache c) { }
        public static boolean func_73157_c(ClientChunkCache c) { return false; }
        public static int func_73152_e(ClientChunkCache c) { return c.getLoadedChunksCount(); }
    }

    public static final class OfSection {
        public static void func_78914_f(SectionRenderDispatcher.RenderSection s) { s.setDirty(false); }
    }

    public static final class OfGame {
        /** disableLightmap, enableLightmap: 光の面を切る・付ける */
        public static void func_78483_a(GameRenderer r, double partialTicks) { jp.ngt.mccompat.Minecraft.func_71410_x().field_71460_t.func_175072_h(); }
        public static void func_78463_b(GameRenderer r, double partialTicks) { jp.ngt.mccompat.Minecraft.func_71410_x().field_71460_t.func_180436_i(); }
    }

    public static final class OfHand {
        public static void func_78443_a(ItemInHandRenderer r, LivingEntity entity, ItemStack stack, int pass) { LegacyItemRenderer.INSTANCE.renderItem(entity, stack, pass); }
        public static void func_178099_a(ItemInHandRenderer r, LivingEntity entity, ItemStack stack, ItemDisplayContext context) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> r.renderItem(entity, stack, context, false, pose, buffer, light));
        }
    }

    public static final class OfLevel {
        /** renderEntities: 見えている生き物を全部 */
        public static void func_147589_a(LevelRenderer r, Entity viewer, Object camera, float partialTicks) { func_180446_a(r, viewer, camera, partialTicks); }
        public static void func_180446_a(LevelRenderer r, Entity viewer, Object camera, float partialTicks) {
            Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            for (Entity each : Minecraft.getInstance().level.entitiesForRendering()) {
                if (each == viewer || camera instanceof Frustum frustum && !frustum.isVisible(each.getBoundingBoxForCulling())) continue;
                Vec3 at = each.getPosition(partialTicks).subtract(eye);
                EntityRendererCompat.INSTANCE.func_76986_a(each, at.x, at.y, at.z, each.getViewYRot(partialTicks), partialTicks);
            }
        }
    }

    public static final class OfItems {
        /** 1.7.10 の doRender は落ちている物を描く */
        public static void func_76986_a(LegacyItemRenderer r, Entity item, double x, double y, double z, float yaw, float partialTicks) { EntityRendererCompat.INSTANCE.func_76986_a(item, x, y, z, yaw, partialTicks); }
        public static void func_110549_a(LegacyItemRenderer r, ResourceManager manager) { }
    }

    public static final class OfBeacon {
        /** renderBeacon */
        public static void func_188206_a(BeaconRenderer r, double x, double y, double z, double partialTicks, double scale, List<?> segments, double time) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                int from = 0;
                pose.pushPose();
                pose.translate(x, y, z);
                for (Object each : segments) {
                    var segment = (BeaconBlockEntity.BeaconBeamSection) LegacyValues.unwrap(each);
                    BeaconRenderer.renderBeaconBeam(pose, buffer, BeaconRenderer.BEAM_LOCATION, (float) partialTicks, (float) scale, (long) time, from, segment.getHeight(), segment.getColor(), 0.2F, 0.25F);
                    from += segment.getHeight();
                }
                pose.popPose();
            });
        }
    }

    public static final class OfSkull {
        /** renderSkull */
        public static void func_152674_a(SkullBlockRenderer r, float x, float y, float z, int side, float yaw, int type, com.mojang.authlib.GameProfile profile) { new LegacyAssetMembers.SkullDraw().func_188190_a(x, y, z, Direction.from3DDataValue(side), yaw, type, profile, -1, 0.0F); }
        public static void func_188190_a(SkullBlockRenderer r, float x, float y, float z, Direction side, float yaw, int type, com.mojang.authlib.GameProfile profile, int destroyStage, float animation) { new LegacyAssetMembers.SkullDraw().func_188190_a(x, y, z, side, yaw, type, profile, destroyStage, animation); }
    }

    public static final class OfTile {
        /** renderTileEntityAt, render */
        public static void func_147500_a(BlockEntityRenderer<?> r, BlockEntity tile, double x, double y, double z, float partialTicks) { TileRendererCompat.INSTANCE.func_147500_a(tile, x, y, z, partialTicks); }
        public static void func_192841_a(BlockEntityRenderer<?> r, BlockEntity tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) { TileRendererCompat.INSTANCE.func_147500_a(tile, x, y, z, partialTicks); }
        @SuppressWarnings("unchecked")
        public static boolean func_188185_a(BlockEntityRenderer<?> r, BlockEntity tile) { return ((BlockEntityRenderer<BlockEntity>) r).shouldRenderOffScreen(tile); }
        public static void func_147497_a(BlockEntityRenderer<?> r, Object dispatcher) { }
        public static void func_147496_a(BlockEntityRenderer<?> r, Level level) { }
    }

    public static final class OfTiles {
        public static void func_147549_a(BlockEntityRenderDispatcher d, BlockEntity tile, double x, double y, double z, float partialTicks) { TileRendererCompat.INSTANCE.func_147500_a(tile, x, y, z, partialTicks); }
        public static void func_192855_a(BlockEntityRenderDispatcher d, BlockEntity tile, double x, double y, double z, float partialTicks, float alpha) { func_147549_a(d, tile, x, y, z, partialTicks); }
        public static void func_192854_a(BlockEntityRenderDispatcher d, BlockEntity tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) { func_147549_a(d, tile, x, y, z, partialTicks); }
        public static void func_180546_a(BlockEntityRenderDispatcher d, BlockEntity tile, float partialTicks, int destroyStage) {
            Vec3 eye = d.camera.getPosition();
            BlockPos at = tile.getBlockPos();
            func_147549_a(d, tile, at.getX() - eye.x, at.getY() - eye.y, at.getZ() - eye.z, partialTicks);
        }
    }

    public static final class OfEntity {
        /** doRender, shouldRender, bindTexture */
        public static void func_76986_a(EntityRenderer<?> r, Entity entity, double x, double y, double z, float yaw, float partialTicks) { EntityRendererCompat.INSTANCE.func_76986_a(entity, x, y, z, yaw, partialTicks); }
        @SuppressWarnings("unchecked")
        public static boolean func_177071_a(EntityRenderer<?> r, Entity entity, Frustum camera, double x, double y, double z) { return ((EntityRenderer<Entity>) r).shouldRender(entity, camera, x, y, z); }
        public static void func_110776_a(EntityRenderer<?> r, ResourceLocation texture) { bind(texture); }
    }

    private static void bind(ResourceLocation texture) {
        jp.ngt.mccompat.Minecraft.func_71410_x().func_110434_K().func_110577_a(texture);
    }

    public static final class OfLiving {
        public static Object func_177087_b(LivingEntityRenderer<?, ?> r) { return r.getModel(); }
    }

    public static final class OfEntities {
        public static void func_78717_a(EntityRenderDispatcher d, Level level) { d.setLevel(level); }
    }

    public static final class OfPrograms {
        public static int func_148078_c(ProgramManager m) throws java.io.IOException { return ProgramManager.createProgram(); }
    }

    public static final class OfUniform {
        public static void func_148094_a(Uniform u, float a, float b, float c, float d, float e, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o, float p) { u.setMat4x4(a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p); }
        public static void func_148088_a(Uniform u, Object matrix) {
            if (matrix instanceof org.joml.Matrix4f known) u.set(known);
            else u.set(((jp.ngt.mccompat.lwjgl.Matrix4f) matrix).joml());
        }
    }

    public static final class OfTexture {
        /** loadTexture */
        public static void func_110551_a(AbstractTexture t, ResourceManager manager) throws java.io.IOException { t.load(manager); }
    }

    public static final class OfTextures {
        public static void func_110577_a(TextureManager m, ResourceLocation texture) { bind(texture); }
        public static AbstractTexture func_110581_b(TextureManager m, ResourceLocation texture) { return m.getTexture(texture, null); }
    }

    public static final class OfReload {
        /** onResourceManagerReload */
        public static void func_110549_a(net.minecraft.server.packs.resources.PreparableReloadListener l, ResourceManager manager) { if (l instanceof ResourceManagerReloadListener listener) listener.onResourceManagerReload(manager); }
    }

    public static final class OfSounds {
        public static void func_73660_a(SoundManager m) { m.tick(Minecraft.getInstance().isPaused()); }
        public static void func_110549_a(SoundManager m, ResourceManager manager) { m.reload(); }
    }

    public static final class OfSound {
        public static Object func_148720_g(Sound s) { return s; }
    }

    public static final class OfToast {
        /** draw */
        public static Object func_193653_a(Toast t, ToastComponent toasts, long time) {
            GuiGraphics graphics = new GuiGraphics(Minecraft.getInstance(), Minecraft.getInstance().renderBuffers().bufferSource());
            Object result = t.render(graphics, toasts, time);
            graphics.flush();
            return result;
        }
    }

    public static final class OfLanguage {
        public static boolean func_188568_a(ClientLanguage l, String key) { return l.has(key); }
    }

    public static final class OfBlocks {
        /** renderBlock */
        public static boolean func_175018_a(BlockRenderDispatcher d, BlockState state, BlockPos pos, BlockAndTintGetter world, Object target) {
            LegacyPaintMembers.nativeDraw((pose, buffer, light, overlay) -> {
                pose.pushPose();
                pose.translate(pos.getX(), pos.getY(), pos.getZ());
                d.renderBatched(state, pos, world, pose, buffer.getBuffer(net.minecraft.client.renderer.ItemBlockRenderTypes.getRenderType(state, false)), true, net.minecraft.util.RandomSource.create(state.getSeed(pos)));
                pose.popPose();
            });
            return true;
        }
    }

    public static final class OfOverride {
        public static ResourceLocation func_188026_a(ItemOverride o) { return o.getModel(); }
    }

    public static final class OfGenerator {
        public static Object func_178392_a(ItemModelGenerator g, Object atlas, BlockModel model) { return g.generateBlockModel(net.minecraft.client.resources.model.Material::sprite, model); }
    }

    public static final class GeneratorStatics {
        public static Object field_178398_a() { return ItemModelGenerator.LAYERS; }
    }

    public static final class OfVariant {
        public static ResourceLocation func_188046_a(Variant v) { return v.getModelLocation(); }
        public static Object func_188048_b(Variant v) { return v.getRotation(); }
        public static boolean func_188049_c(Variant v) { return v.isUvLocked(); }
        public static int func_188047_d(Variant v) { return v.getWeight(); }
    }

    public static final class OfSelector {
        public static Object func_188165_a(Selector s) { return s.getVariant(); }
        public static Object func_188166_a(Selector s, StateDefinition<Block, BlockState> states) { return s.getPredicate(states); }
    }

    public static final class OfUv {
        public static float[] field_178351_a(BlockFaceUV f) { return f.uvs; }
        public static int field_178350_b(BlockFaceUV f) { return f.rotation; }
        public static float func_178348_a(BlockFaceUV f, int vertex) { return f.getU(vertex); }
        public static float func_178346_b(BlockFaceUV f, int vertex) { return f.getV(vertex); }
        public static int func_178345_c(BlockFaceUV f, int vertex) { return f.getReverseIndex(vertex); }
        public static void func_178349_a(BlockFaceUV f, float[] uvs) { f.setMissingUv(uvs); }
    }

    public static final class OfBakery {
        /** makeBakedQuad */
        public static Object func_178414_a(FaceBakery b, Object from, Object to, BlockElementFace face, TextureAtlasSprite sprite, Direction side, ModelState rotation, BlockElementRotation part, boolean uvLock, boolean shade) {
            return b.bakeQuad(vector(from), vector(to), face, sprite, side, rotation, part, shade);
        }
        /** rotateVertex: 点を回して、向きのずれを返す */
        public static int func_188011_a(FaceBakery b, Object point, Direction side, ModelState rotation) {
            Vector3f turned = vector(point);
            b.applyModelRotation(turned, rotation.getRotation());
            if (point instanceof jp.ngt.mccompat.lwjgl.Vector3f old) { old.x = turned.x; old.y = turned.y; old.z = turned.z; }
            return 0;
        }
    }

    public static final class BakeryStatics {
        public static Direction func_178410_a(int[] vertices) { return FaceBakery.calculateFacing(vertices); }
    }

    public static final class OfElement {
        public static Object func_177367_b(VertexFormatElement e) { return e.type(); }
        public static int func_177369_e(VertexFormatElement e) { return e.index(); }
        public static int func_177368_f(VertexFormatElement e) { return e.byteSize(); }
    }

    public static final class OfElementType {
        public static int func_177395_a(VertexFormatElement.Type t) { return t.size(); }
    }

    public static final class OfFormat {
        /** 今の形式は変えられない */
        public static void func_177339_a(VertexFormat f) { }
    }

    public static final class OfGraph {
        public static void func_178606_a(VisGraph g, BlockPos p) { g.setOpaque(p); }
        public static Object func_178607_a(VisGraph g) { return g.resolve(); }
        /** getVisibleFacings */
        public static Set<Direction> func_178609_b(VisGraph g, BlockPos p) {
            var seen = g.resolve();
            Set<Direction> result = EnumSet.noneOf(Direction.class);
            for (Direction from : Direction.values()) {
                int local = from.getAxis().choose(p.getX(), p.getY(), p.getZ()) & 15;
                if (local == (from.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 15 : 0)) for (Direction to : Direction.values()) if (seen.visibilityBetween(from, to)) result.add(to);
            }
            return result;
        }
    }

    public static final class OfHotbars {
        /** read: 使う時に自分で読む */
        public static void func_192562_a(HotbarManager m) { m.get(0); }
    }

    public static final class OfParticle {
        /** getBrightnessForRender */
        public static int func_189214_a(Particle p, float partialTicks) {
            BlockPos at = BlockPos.containing(p.getBoundingBox().getCenter());
            return Minecraft.getInstance().level.hasChunkAt(at) ? LevelRenderer.getLightColor(Minecraft.getInstance().level, at) : 0;
        }
    }

    public static final class OfBlock {
        public static Object func_149691_a(Block b, int side, int meta) { return jp.ngt.mccompat.client.BlockClientCompat.func_149691_a(b, side, meta); }
    }
}
