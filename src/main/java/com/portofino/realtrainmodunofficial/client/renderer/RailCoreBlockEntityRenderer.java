package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RailCoreBlockEntityRenderer implements BlockEntityRenderer<TileEntityLargeRailCore> {
    private record RailSample(double x, double y, double z, float yaw, float pitch, float roll) {}
    private record RailCacheKey(BlockPos corePos, int mapId, int sampleMax) {}
    private static final Map<RailCacheKey, RailSample[]> SAMPLE_CACHE = new ConcurrentHashMap<>();
    /** RTMoriginal RailPartsRendererBase#createRailPos same le… */
    private static int computeRailSampleMax(RailMap map, double length, RailDefinition definition) {
        // RTMoriginal RailPartsRendererBase#createRailPos same len…
        return Math.max(1,jp.ngt.rtm.render.LegacyRailSampling.split(length,0));
    }

/** only: Baru rail Z-fighting */
    private static float depthJitter(int pos) {
        return 0.0F;
    }


    private enum RenderSwitchLayout {
        NONE,
        BASIC,
        SINGLE_CROSS,
        SCISSORS,
        DIAMOND
    }

    public RailCoreBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    /** packedLight (block/sky 16bit) max */
    private static int maxPackedLight(int a, int b) {
        int blockA = a & 0xFFFF;
        int blockB = b & 0xFFFF;
        int skyA = (a >> 16) & 0xFFFF;
        int skyB = (b >> 16) & 0xFFFF;
        return (Math.max(skyA, skyB) << 16) | Math.max(blockA, blockB);
    }

    @Override
    public void render(TileEntityLargeRailCore be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        try {
            if (!be.isLoaded()) return;
            // packedLight BE blockposition
            if (be.getLevel() != null) {
                int blockL = packedLight & 0xFFFF;
                int skyL = (packedLight >> 16) & 0xFFFF;
                if (blockL <= 16 && skyL <= 16) { // 座標圧縮前で 1 段以下 = 埋没サンプリングとみなす
                    net.minecraft.core.BlockPos bp = be.getBlockPos();
                    int above1 = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), bp.above());
                    int above2 = net.minecraft.client.renderer.LevelRenderer.getLightColor(be.getLevel(), bp.above(2));
                    packedLight = maxPackedLight(packedLight, maxPackedLight(above1, above2));
                }
            }
            RailDefinition def = RailRegistry.getById(be.getRailDefinitionId());
            if (def == null) def = RailRegistry.getSelected();
            if (def == null) return;
            MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForRail(def);
            if (model == null) return;
            RailMap[] maps = be.getAllRailMaps();
            if (maps == null || maps.length == 0) return;

            // rail ( rail): same RailMap up rail model
            if (be.subRails != null && !be.subRails.isEmpty()) {
                renderSubRails(be, maps, partialTick, poseStack, buffer, packedLight, packedOverlay);
            }

            // Legacy behavior.
            com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.Scripted scripted =
                com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.get(def);
            if (scripted != null) {
                if (scripted.render(be, maps, partialTick, poseStack, buffer,
                        packedLight, packedOverlay, model)) {
                    return;
                }
            } else if (com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.renderPlain(
                    be, maps, poseStack, buffer, packedLight, packedOverlay, model)) {
                return;
            }
            // fromdown ( rail)
            long variant = staticRenderKey(be, model);
            RailDefinition bakedDef = def;
            final int bakedLight = packedLight;
            final long bakedVariant = variant;
            boolean forceRebuild = be.shouldRerenderRail;
            boolean drew = com.portofino.realtrainmodunofficial.client.render.RailMeshCache.drawBaked(
                be.getBlockPos(), bakedVariant, model, poseStack, bakedLight, packedOverlay, forceRebuild,
                (ps, buf) -> renderLegacy(be, bakedDef, model, maps, 1.0F, ps, buf,
                    bakedLight, packedOverlay));
            if (drew) {
                be.shouldRerenderRail = false;
                return;
            }
            renderLegacy(be, def, model, maps, partialTick, poseStack, buffer, packedLight, packedOverlay);
        } catch (Throwable t) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn("Skipping rail render at {} after renderer failure", be.getBlockPos(), t);
        }
    }

    /** rail ( rail) all */
    private void renderSubRails(TileEntityLargeRailCore be, RailMap[] maps, float partialTick,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        java.util.List<jp.ngt.rtm.rail.util.RailProperty> subs = be.subRails;
        for (int i = 0; i < subs.size(); i++) {
            jp.ngt.rtm.rail.util.RailProperty sub = subs.get(i);
            if (sub == null || sub.railModel == null || sub.railModel.isBlank()) {
                continue;
            }
            RailDefinition subDef = RailRegistry.getById(sub.railModel);
            if (subDef == null) {
                continue;
            }
            MqoModelLoader.MqoModel subModel = MqoModelLoader.loadModelForRail(subDef);
            if (subModel == null) {
                continue;
            }
            // Legacy behavior.
            com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.renderSubRail(
                    be, maps, partialTick, poseStack, buffer, packedLight, packedOverlay, subDef, subModel, i + 1);
        }
    }

    private static final class CachedStaticKey {
        long lastGameTime;
        int modelHash;
        int key;
    }
    private static final java.util.Map<TileEntityLargeRailCore, CachedStaticKey> STATIC_KEY_CACHE =
        new java.util.WeakHashMap<>();

    /** mesh position */
    /** KaizPatchX createStaticRenderKey */
    private static int staticRenderKey(TileEntityLargeRailCore be,
                                       com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.MqoModel model) {
        try {
            long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
            int modelHash = System.identityHashCode(model);
            CachedStaticKey entry = STATIC_KEY_CACHE.get(be);
            if (entry != null && !be.shouldRerenderRail && entry.modelHash == modelHash
                    && (gameTime - entry.lastGameTime) >= 0L && (gameTime - entry.lastGameTime) < 20L) {
                return entry.key;
            }
            float[][] fa = jp.ngt.rtm.render.RailPartsRenderer.createRailPos(be);
            if (fa == null) {
                return 0;
            }
            int[] brightness = jp.ngt.rtm.render.RailPartsRenderer.getRailBrightness(
                be.getLevel(), be.getBlockPos(), fa);
            int computed = jp.ngt.rtm.render.RailPartsRenderer.createStaticRenderKey(
                fa, brightness, modelHash);
            if (entry == null) {
                entry = new CachedStaticKey();
                STATIC_KEY_CACHE.put(be, entry);
            }
            entry.lastGameTime = gameTime;
            entry.modelHash = modelHash;
            entry.key = computed;
            return computed;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static long switchVariantKey(TileEntityLargeRailCore be) {
        long key = 1L;
        jp.ngt.rtm.rail.util.Point[] points = be.getSwitchPoints();
        if (points != null) {
            for (jp.ngt.rtm.rail.util.Point p : points) {
                // getMovement 8
                int q = p == null ? 0 : Math.round(p.getMovement() * 8.0F);
                key = key * 31L + q;
            }
        }
        // Point ( rendering) for direction
        key = key * 31L + be.getActiveSegmentIndex();
        key = key * 31L + be.getPreviousSegmentIndex();
        return key;
    }


    /** ( ) mesh from rendering from same … */
    private void renderLegacy(TileEntityLargeRailCore be, RailDefinition def,
                              MqoModelLoader.MqoModel model, RailMap[] maps, float partialTick,
                              PoseStack poseStack, MultiBufferSource buffer,
                              int packedLight, int packedOverlay) {
            BlockPos origin = be.getBlockPos();
            double ox = origin.getX();
            double oy = origin.getY();
            double oz = origin.getZ();
            net.minecraft.world.phys.Vec3 mo = def.getModelOffset();
            float scale = def.getModelScale();

            if (maps.length > 1) {
                RenderSwitchLayout layout = detectSwitchLayout(be.getRailPositions());
                int activeIndex = Mth.clamp(be.getActiveSegmentIndex(), 0, maps.length - 1);
                int previousIndex = Mth.clamp(be.getPreviousSegmentIndex(), 0, maps.length - 1);
                float switchProgress = be.getSwitchProgress(partialTick);
                // Legacy behavior.
                jp.ngt.rtm.rail.util.Point[] points = be.getSwitchPoints();
                if (points != null && points.length > 0 && railModelHasSwitchParts(model)) {
                    // base/ballast/sleeper original RailMap rendering
                    for (int mi = 0; mi < maps.length; mi++) {
                        if (maps[mi] != null) {
                            renderMapGroups(be, maps[mi], poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model,
                                def, RailGroup.BASE, mi * 0.01F);
                        }
                    }
                    for (jp.ngt.rtm.rail.util.Point point : points) {
                        if (point != null) {
                            renderSwitchPoint(be, point, partialTick, poseStack, buffer, packedLight, ox, oy, oz, mo, scale,
                                model, def);
                        }
                    }
                    return;
                }
                // (Point info ): original createRailPos R…
                for (int mapIndex = 0; mapIndex < maps.length; mapIndex++) {
                    RailMap map = maps[mapIndex];
                    if (map != null) {
                        renderRailMap(be, map, mapIndex, layout, activeIndex, previousIndex, switchProgress,
                            poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, def,
                            null, false);
                    }
                }
                return;
            }

            int activeIndex = Mth.clamp(be.getActiveSegmentIndex(), 0, maps.length - 1);
            RailMap activeMap = maps[activeIndex];
            if (activeMap != null) {
                renderRailMap(be, activeMap, activeIndex, RenderSwitchLayout.NONE, activeIndex, activeIndex, 1.0F,
                    poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, def, null);
            }
    }

    private void renderRailMap(
        TileEntityLargeRailCore blockEntity,
        RailMap map,
        int mapIndex,
        RenderSwitchLayout layout,
        int activeIndex,
        int previousIndex,
        float switchProgress,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        double ox,
        double oy,
        double oz,
        net.minecraft.world.phys.Vec3 mo,
        float scale,
        MqoModelLoader.MqoModel model,
        RailDefinition definition,
        RailSample[] primarySamples
    ) {
        renderRailMap(blockEntity, map, mapIndex, layout, activeIndex, previousIndex, switchProgress,
            poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, definition,
            primarySamples, false);
    }

    private void renderRailMap(
        TileEntityLargeRailCore blockEntity,
        RailMap map,
        int mapIndex,
        RenderSwitchLayout layout,
        int activeIndex,
        int previousIndex,
        float switchProgress,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        double ox,
        double oy,
        double oz,
        net.minecraft.world.phys.Vec3 mo,
        float scale,
        MqoModelLoader.MqoModel model,
        RailDefinition definition,
        RailSample[] primarySamples,
        boolean trimEnds
    ) {
        double length = map.getLength();
        if (length < 1.0e-4) {
            return;
        }

        int max = computeRailSampleMax(map, length, definition);
        RailSample[] samples = getOrCreateSamples(map, new BlockPos((int) ox, (int) oy, (int) oz), max);
        int stride = 1;
        int[] clip = computeSwitchClip(map, mapIndex, layout, activeIndex, previousIndex, switchProgress, max);
        // : (primarySamples) ( ) …
        int divergenceStart = primarySamples == null ? 0 : computeDivergenceStart(samples, primarySamples, 0.15);
        int startIndex = Math.min(Math.max(0, Math.max(clip[0], divergenceStart)), samples.length - 1);
        int endIndex = Math.max(startIndex, samples.length - 1 - Math.max(0, clip[1]));
        for (int i = startIndex; i <= endIndex; i += stride) {
            RailSample sample = samples[i];
            double[] p = trimmedSamplePos(samples, i, trimEnds);
            renderRailSample(
                blockEntity,
                p[0],
                p[1],
                p[2],
                sample.yaw,
                sample.pitch,
                sample.roll,
                i,
                max,
                poseStack,
                buffer,
                packedLight,
                ox,
                oy,
                oz,
                mo,
                scale,
                model
                );
        }
        if (endIndex > startIndex && (endIndex - startIndex) % stride != 0) {
            RailSample sample = samples[endIndex];
            double[] p = trimmedSamplePos(samples, endIndex, trimEnds);
            renderRailSample(
                blockEntity,
                p[0],
                p[1],
                p[2],
                sample.yaw,
                sample.pitch,
                sample.roll,
                endIndex,
                max,
                poseStack,
                buffer,
                packedLight,
                ox,
                oy,
                oz,
                mo,
                scale,
                model
                );
        }
    }

    /** trimEnds ( / ) (0.25m) inner coordinates … */
    private static double[] trimmedSamplePos(RailSample[] samples, int index, boolean trimEnds) {
        RailSample sample = samples[index];
        double sx = sample.x;
        double sy = sample.y;
        double sz = sample.z;
        if (trimEnds && samples.length >= 2 && (index == 0 || index == samples.length - 1)) {
            RailSample toward = samples[index == 0 ? 1 : samples.length - 2];
            double dx = toward.x - sx;
            double dy = toward.y - sy;
            double dz = toward.z - sz;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len > 1.0e-6) {
                double k = 0.25D / len;
                sx += dx * k;
                sy += dy * k;
                sz += dz * k;
            }
        }
        return new double[]{sx, sy, sz};
    }

    // ===== original RTM rendering (LibRenderRail.js / Render…
    private static final float TONG_MOVE = 0.35F;
    private static final float TONG_POS = 1.0F / 10.0F;
    private static final float HALF_GAUGE = 0.5647F;
    private static final float YAW_RATE = 450.0F;

    /** rail rendering */
    private enum RailGroup { BASE, NON_BRANCH, LEFT, RIGHT, TONG_FL, TONG_BL, TONG_FR, TONG_BR }

    private static boolean railModelHasSwitchParts(MqoModelLoader.MqoModel model) {
        java.util.Set<String> groups = model.getAllNormalizedGroupNames();
        if (groups == null) return false;
        boolean hasTong = false, hasRail = false;
        for (String g : groups) {
            String n = g.toLowerCase(java.util.Locale.ROOT);
            if (n.equals("l0") || n.equals("l1") || n.equals("r0") || n.equals("r1")) hasTong = true;
            if (n.equals("raill") || n.equals("railr")) hasRail = true;
        }
        return hasTong && hasRail;
    }

    private static boolean matchesRailGroup(String groupName, RailGroup group) {
        if (groupName == null) return false;
        String n = groupName.toLowerCase(java.util.Locale.ROOT);
        switch (group) {
            case BASE:
                return n.contains("base") || n.contains("ballast") || n.contains("sleeper") || n.contains("guide");
            case NON_BRANCH: // 両レール+締結装置(分岐なし区間)
                return n.equals("raill") || n.equals("sidel") || n.equals("railr") || n.equals("sider")
                    || n.equals("springl") || n.equals("boltl") || n.equals("springr") || n.equals("boltr");
            case LEFT:
                return n.equals("raill") || n.equals("sidel");
            case RIGHT:
                return n.equals("railr") || n.equals("sider");
            case TONG_FL: return n.equals("l0");
            case TONG_BL: return n.equals("l1");
            case TONG_FR: return n.equals("r0");
            case TONG_BR: return n.equals("r1");
        }
        return false;
    }

    private static float sigmoid2(float x) {
        float d0 = x * 3.5F;
        float d1 = d0 / (float) Math.sqrt(1.0 + d0 * d0);
        return d1 * 0.75F + 0.25F;
    }

    /** model group current poseStack rendering(opaque+translucent) */
    private void renderModelGroup(MqoModelLoader.MqoModel model, PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, net.minecraft.world.phys.Vec3 mo, float scale, RailGroup group) {
        poseStack.pushPose();
        poseStack.translate(mo.x, mo.y, mo.z);
        poseStack.scale(scale, scale, scale);
        MqoModelLoader.GroupPredicate filter = g -> matchesRailGroup(g, group);
        MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight,
            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, false, filter, null);
        if (model.hasTranslucentBatches()) {
            MqoModelLoader.renderModelWithoutScript(model, poseStack, buffer, packedLight,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, true, filter, null);
        }
        poseStack.popPose();
    }

    /** RailMap group(base/ballast ) rendering */
    private void renderMapGroups(TileEntityLargeRailCore be, RailMap map, PoseStack poseStack, MultiBufferSource buffer,
                                 int packedLight, double ox, double oy, double oz, net.minecraft.world.phys.Vec3 mo, float scale,
                                 MqoModelLoader.MqoModel model, RailDefinition def,
                                 RailGroup group, float depthBias) {
        double length = map.getLength();
        if (length < 1.0e-4) return;
        int max = computeRailSampleMax(map, length, def);
        RailSample[] samples = getOrCreateSamples(map, new BlockPos((int) ox, (int) oy, (int) oz), max);
        int stride = 1;
        for (int i = 0; i < samples.length; i += stride) {
            RailSample s = samples[i];
            poseStack.pushPose();
            poseStack.translate(s.x - ox, s.y - oy - 0.0625 + depthJitter(i) + depthBias, s.z - oz);
            poseStack.mulPose(Axis.YP.rotationDegrees(s.yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-s.pitch));
            poseStack.mulPose(Axis.ZP.rotationDegrees(s.roll));
            renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, group);
            poseStack.popPose();
        }
    }

    /** LibRenderRail.renderPoint */
    private void renderSwitchPoint(TileEntityLargeRailCore be, jp.ngt.rtm.rail.util.Point point,
                                   float partialTick,
                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                   double ox, double oy, double oz, net.minecraft.world.phys.Vec3 mo, float scale,
                                   MqoModelLoader.MqoModel model, RailDefinition def) {
        if (point.branchDir == jp.ngt.rtm.rail.util.RailDir.NONE || point.rmBranch == null) {
            // : rmMain (vertex→ ) rail rendering
            renderRailMapDynamic(be, point.rmMain, jp.ngt.rtm.rail.util.RailDir.NONE,
                point.mainDirIsPositive, 0.0F, 0, poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, def, 0.0F);
            return;
        }
        // partialTick frame ( get…
        float movement = point.getMovement(partialTick);
        int tongIndex = (int) Math.floor(point.rmMain.getLength() * 2.0 * TONG_POS);
        float move = movement * TONG_MOVE;
        // rmMain (bias 0) rmBranch position …
        renderRailMapDynamic(be, point.rmMain, point.branchDir, point.mainDirIsPositive, move, tongIndex,
            poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, def, 0.0F);
        move = (1.0F - movement) * TONG_MOVE;
        renderRailMapDynamic(be, point.rmBranch, point.branchDir.invert(), point.branchDirIsPositive, move, tongIndex,
            poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model, def, 0.012F);
    }

    /** LibRenderRail.renderRailMapDynamic */
    private void renderRailMapDynamic(TileEntityLargeRailCore be, RailMap rms,
                                      jp.ngt.rtm.rail.util.RailDir dir, boolean par3, float move, int tongIndex,
                                      PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                      double ox, double oy, double oz, net.minecraft.world.phys.Vec3 mo, float scale,
                                      MqoModelLoader.MqoModel model, RailDefinition def,
                                      float depthBias) {
        jp.ngt.rtm.rail.util.RailDir LEFT = jp.ngt.rtm.rail.util.RailDir.LEFT;
        jp.ngt.rtm.rail.util.RailDir RIGHT = jp.ngt.rtm.rail.util.RailDir.RIGHT;
        double railLength = rms.getLength();
        int max = computeRailSampleMax(rms, railLength, def);
        int halfMax = max / 2;
        // (halfMax) Point rendering z-fight rear …
        int startIndex = par3 ? 0 : halfMax + 1;
        int endIndex = par3 ? halfMax : max;
        RailSample[] samples = getOrCreateSamples(rms, new BlockPos((int) ox, (int) oy, (int) oz), max);
        boolean flip = (par3 && dir == LEFT) || (!par3 && dir == RIGHT);
        float dirFixture = flip ? -1.0F : 1.0F;
        for (int i = startIndex; i <= endIndex && i < samples.length; i++) {
            RailSample s = samples[i];
            poseStack.pushPose();
            // Legacy behavior.
            poseStack.translate(s.x - ox, s.y - oy - 0.0625 + depthJitter(i) + depthBias, s.z - oz);
            poseStack.mulPose(Axis.YP.rotationDegrees(s.yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-s.pitch));
            // rail(startposition leftright )
            renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, flip ? RailGroup.RIGHT : RailGroup.LEFT);
            if (dir != jp.ngt.rtm.rail.util.RailDir.NONE && halfMax > 0) {
                // : (sigmoid) move=0 ( )
                float sep = (float) (par3 ? i : (max - i)) / (float) halfMax;
                sep = (1.0F - sigmoid2(sep)) * move * dirFixture;
                float halfGaugeMove = dirFixture * HALF_GAUGE;
                poseStack.translate(sep - halfGaugeMove, 0.0D, 0.0D);
                float yaw2 = sep * YAW_RATE / (float) railLength * (par3 ? -1.0F : 1.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees(yaw2));
                poseStack.translate(halfGaugeMove, 0.0D, 0.0D);
                // rail/
                if (dir == LEFT) {
                    if (par3) {
                        if (i == tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.TONG_BL);
                        else if (i > tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.LEFT);
                    } else {
                        if (i == max - tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.TONG_FR);
                        else if (i < max - tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.RIGHT);
                    }
                } else { // RIGHT
                    if (par3) {
                        if (i == tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.TONG_BR);
                        else if (i > tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.RIGHT);
                    } else {
                        if (i == max - tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.TONG_FL);
                        else if (i < max - tongIndex) renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, RailGroup.LEFT);
                    }
                }
            } else {
                // : rail rendering( rail)
                renderModelGroup(model, poseStack, buffer, packedLight, mo, scale, flip ? RailGroup.LEFT : RailGroup.RIGHT);
            }
            poseStack.popPose();
        }
    }

    /** RTM compatibility: direction rail from … */
    private static int[] computeSwitchClip(RailMap map, int mapIndex, RenderSwitchLayout layout,
                                           int activeIndex, int previousIndex, float switchProgress, int sampleMax) {
        if (layout == RenderSwitchLayout.NONE || sampleMax <= 0) {
            return new int[]{0, 0};
        }
        // DIAMOND direction enabled
        if (layout == RenderSwitchLayout.DIAMOND) {
            return new int[]{0, 0};
        }

        boolean active = isMapActiveForLayout(mapIndex, activeIndex, layout);
        boolean previouslyActive = isMapActiveForLayout(mapIndex, previousIndex, layout);

        float t = Mth.clamp(switchProgress, 0.0F, 1.0F);
        t = t * t * (3.0F - 2.0F * t); // smoothstep

        float clipRatio;
        if (active && previouslyActive) {
            clipRatio = 0.0F;
        } else if (active) {
            // enabled : 1→0
            clipRatio = 1.0F - t;
        } else if (previouslyActive) {
            // enabled fromdisabled : 0→1
            clipRatio = t;
        } else {
            clipRatio = 1.0F;
        }

        // 70% to
        int maxClip = Math.max(1, sampleMax * 7 / 10);
        int clipStart = Math.round(maxClip * clipRatio);
        return new int[]{clipStart, 0};
    }

    /** samples from primary( ) length( count) … */
    private static int computeDivergenceStart(RailSample[] samples, RailSample[] primary, double threshold) {
        if (samples == null || primary == null || samples.length == 0 || primary.length == 0) {
            return 0;
        }
        double t2 = threshold * threshold;
        for (int i = 0; i < samples.length; i++) {
            RailSample s = samples[i];
            double best = Double.MAX_VALUE;
            for (RailSample p : primary) {
                double dx = s.x - p.x;
                double dy = s.y - p.y;
                double dz = s.z - p.z;
                double d2 = dx * dx + dy * dy + dz * dz;
                if (d2 < best) {
                    best = d2;
                    if (best <= t2) break;
                }
            }
            if (best > t2) {
                return i; // ここから基準ルートと離れる=分岐開始
            }
        }
        // (= / ) rendering avoid
        return samples.length - 1;
    }

    private static boolean isMapActiveForLayout(int mapIndex, int referenceIndex, RenderSwitchLayout layout) {
        if (layout == RenderSwitchLayout.SINGLE_CROSS) {
            // 0,1 = ( ), 2 =
            if (referenceIndex == 2) return mapIndex == 2;
            return mapIndex == 0 || mapIndex == 1;
        }
        if (layout == RenderSwitchLayout.SCISSORS) {
            // signal ON enabled OFF enabled
            return mapIndex == referenceIndex;
        }
        return mapIndex == referenceIndex;
    }

    private static RenderSwitchLayout detectSwitchLayout(RailPosition[] railPositions) {
        if (railPositions == null) {
            return RenderSwitchLayout.NONE;
        }
        int count = railPositions.length;
        int switchCount = 0;
        for (RailPosition rp : railPositions) {
            if (rp == null) {
                return RenderSwitchLayout.NONE;
            }
            if (rp.switchType == 1) {
                switchCount++;
            }
        }
        if (count == 4 && switchCount == 2) {
            return RenderSwitchLayout.BASIC;
        }
        if (count == 6 && switchCount == 4) {
            return RenderSwitchLayout.SINGLE_CROSS;
        }
        if (count == 8 && switchCount == 8) {
            return hasSameDirectionPair(railPositions) ? RenderSwitchLayout.SCISSORS : RenderSwitchLayout.DIAMOND;
        }
        if (count == 4 && switchCount == 4) {
            return RenderSwitchLayout.DIAMOND;
        }
        return RenderSwitchLayout.NONE;
    }

    private static boolean hasSameDirectionPair(RailPosition[] railPositions) {
        for (int i = 0; i < railPositions.length; i++) {
            RailPosition a = railPositions[i];
            if (a == null || a.switchType != 1) {
                continue;
            }
            for (int j = i + 1; j < railPositions.length; j++) {
                RailPosition b = railPositions[j];
                if (b != null && b.switchType == 1 && (a.direction & 7) == (b.direction & 7)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static RailSample[] getOrCreateSamples(RailMap map, BlockPos corePos, int sampleMax) {
        RailCacheKey key = new RailCacheKey(corePos, System.identityHashCode(map), sampleMax);
        return SAMPLE_CACHE.computeIfAbsent(key, unused -> {
            RailSample[] samples = new RailSample[sampleMax + 1];
            for (int i = 0; i <= sampleMax; i++) {
                double[] point = map.getRailPos(sampleMax, i);
                samples[i] = new RailSample(
                    point[1],
                    map.getRailHeight(sampleMax, i),
                    point[0],
                    map.getRailYaw(sampleMax, i),
                    map.getRailPitch(sampleMax, i),
                    map.getCant(sampleMax, i)
                );
            }
            return samples;
        });
    }

    private void renderInterpolatedMap(
        TileEntityLargeRailCore blockEntity,
        RailMap previousMap,
        RailMap activeMap,
        float progress,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        double ox,
        double oy,
        double oz,
        net.minecraft.world.phys.Vec3 mo,
        float scale,
        MqoModelLoader.MqoModel model,
        RailDefinition definition
    ) {
        int previousMax = computeRailSampleMax(previousMap, previousMap.getLength(), definition);
        int activeMax = computeRailSampleMax(activeMap, activeMap.getLength(), definition);
        int max = Math.max(previousMax, activeMax);
        int stride = 1;
        for (int i = 0; i <= max; i += stride) {
            float t = max <= 0 ? 0.0F : i / (float) max;
            int previousIndex = Mth.clamp(Math.round(t * previousMax), 0, previousMax);
            int activeIndex = Mth.clamp(Math.round(t * activeMax), 0, activeMax);
            double[] previousPoint = previousMap.getRailPos(previousMax, previousIndex);
            double[] activePoint = activeMap.getRailPos(activeMax, activeIndex);
            double wx = Mth.lerp(progress, previousPoint[1], activePoint[1]);
            double wy = Mth.lerp(progress, previousMap.getRailHeight(previousMax, previousIndex), activeMap.getRailHeight(activeMax, activeIndex));
            double wz = Mth.lerp(progress, previousPoint[0], activePoint[0]);
            float yaw = Mth.rotLerp(progress, previousMap.getRailYaw(previousMax, previousIndex), activeMap.getRailYaw(activeMax, activeIndex));
            float pitch = Mth.rotLerp(progress, previousMap.getRailPitch(previousMax, previousIndex), activeMap.getRailPitch(activeMax, activeIndex));
            float roll = Mth.rotLerp(progress, previousMap.getCant(previousMax, previousIndex), activeMap.getCant(activeMax, activeIndex));
            renderRailSample(blockEntity, wx, wy, wz, yaw, pitch, roll, i, max, poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model);
        }
        if (max > 0 && max % stride != 0) {
            double[] previousPoint = previousMap.getRailPos(previousMax, previousMax);
            double[] activePoint = activeMap.getRailPos(activeMax, activeMax);
            double wx = Mth.lerp(progress, previousPoint[1], activePoint[1]);
            double wy = Mth.lerp(progress, previousMap.getRailHeight(previousMax, previousMax), activeMap.getRailHeight(activeMax, activeMax));
            double wz = Mth.lerp(progress, previousPoint[0], activePoint[0]);
            float yaw = Mth.rotLerp(progress, previousMap.getRailYaw(previousMax, previousMax), activeMap.getRailYaw(activeMax, activeMax));
            float pitch = Mth.rotLerp(progress, previousMap.getRailPitch(previousMax, previousMax), activeMap.getRailPitch(activeMax, activeMax));
            float roll = Mth.rotLerp(progress, previousMap.getCant(previousMax, previousMax), activeMap.getCant(activeMax, activeMax));
            renderRailSample(blockEntity, wx, wy, wz, yaw, pitch, roll, max, max, poseStack, buffer, packedLight, ox, oy, oz, mo, scale, model);
        }
    }

    private void renderRailSample(
        TileEntityLargeRailCore blockEntity,
        double wx,
        double wy,
        double wz,
        float yaw,
        float pitch,
        float roll,
        int pos,
        int max,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        double ox,
        double oy,
        double oz,
        net.minecraft.world.phys.Vec3 mo,
        float scale,
        MqoModelLoader.MqoModel model
    ) {
        // Legacy behavior.
        if (blockEntity.getLevel() != null) {
            net.minecraft.core.BlockPos sp = net.minecraft.core.BlockPos.containing(wx, wy + 0.25D, wz);
            int segLight = net.minecraft.client.renderer.LevelRenderer.getLightColor(blockEntity.getLevel(), sp);
            if (segLight == 0) {
                segLight = net.minecraft.client.renderer.LevelRenderer.getLightColor(blockEntity.getLevel(), sp.above());
            }
            packedLight = segLight;
        }
        poseStack.pushPose();
        float yBump = depthJitter(pos);
        poseStack.translate(wx - ox, wy - oy - 0.0625 + yBump, wz - oz);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.translate(mo.x, mo.y, mo.z);
        poseStack.scale(scale, scale, scale);
        MqoModelLoader.renderModelWithoutScript(
            model,
            poseStack,
            buffer,
            packedLight,
            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
            false,
            groupName -> shouldRenderObject(blockEntity, groupName, max, pos),
            null
        );
        // ★translucentpath distance true distance group rail …
        if (model.hasTranslucentBatches()) {
            MqoModelLoader.renderModelWithoutScript(
                model,
                poseStack,
                buffer,
                packedLight,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                true,
                groupName -> shouldRenderObject(blockEntity, groupName, max, pos),
                null
            );
        }
        poseStack.popPose();
    }

    private static boolean shouldRenderObject(TileEntityLargeRailCore be, String groupName, int max, int pos) {
        if (groupName == null || groupName.isBlank()) return true;
        if(!jp.ngt.rtm.render.LegacyRailSampling.crossSection(groupName,pos,max+1,be.shouldRenderRailStartCap(),be.shouldRenderRailEndCap())) return false;
        try {
            com.portofino.realtrainmodunofficial.rail.RailDefinition def =
                com.portofino.realtrainmodunofficial.rail.RailRegistry.getById(be.getRailDefinitionId());
            if (def != null) {
                com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.Scripted scripted =
                    com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.get(def);
                if (scripted != null && scripted.renderer() != null) {
                    return scripted.renderer().shouldRenderObject(be, groupName, max+1, pos);
                }
            }
        } catch (Throwable ignored) {
            // script rail (original same true)
        }
        return true;
    }



    @Override
    public @NotNull AABB getRenderBoundingBox(TileEntityLargeRailCore be) {
        return be.getCachedRenderBounds();
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityLargeRailCore blockEntity) {
        // getRenderBoundingBox() がレール全体の AABB を返すため、フラスタムカリングを有効化できる
        return false;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
