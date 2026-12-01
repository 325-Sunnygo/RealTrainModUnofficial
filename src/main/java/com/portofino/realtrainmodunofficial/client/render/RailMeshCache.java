package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** rail 1 rendering 1 mesh (VBO) */
public final class RailMeshCache {

    /** 1 rail mesh vertexcount up ( rail ) */
    private static final long MAX_MERGED_VERTICES = 4_000_000L;

    /** keep railmeshcount up (VRAM up ) old from */
    private static final int MAX_ENTRIES = 512;

    /** 1 frame new/ rail up */
    private static final int MAX_BAKES_PER_FRAME = 8;

    private static int bakesThisFrame;

    /** rail frameinterval churn */
    private static final int REBAKE_MIN_FRAMES = 8;

    /** every frame +1 renderingframenumber ( interval for detection) */
    private static int frameCounter;

    private static final Map<BlockPos, RailMesh> CACHE = new LinkedHashMap<>(64, 0.75F, true);

    /** frame (#MAX_BAKES_PER_FRAME)… */
    private static final java.util.Set<BlockPos> PENDING_REBAKE = new java.util.HashSet<>();

    private static Level lastLevel;

    /** every frame (RailDrawQueue.flush front) call */
    public static void beginFrame() {
        bakesThisFrame = 0;
        frameCounter++;
    }

    private RailMeshCache() {
    }

    
    private record RailMesh(List<MeshCapture.Section> sections, MqoModelLoader.MqoModel model,
                            int light, long variant, int bakeFrame) {
        void close() {
            for (MeshCapture.Section section : sections) {
                section.close();
            }
        }
    }

    /** mesh 1 */
    public static boolean draw(BlockPos pos, GLRecorder rec, MqoModelLoader.MqoModel model,
                               PoseStack poseStack, int packedLight, int packedOverlay, boolean rebuilt) {
        if (rec == null || model == null || rec.isEmpty()) {
            com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailFallback();
            return false;
        }
        dropIfLevelChanged();

        return drawBaked(pos, 0L, model, poseStack, packedLight, packedOverlay, rebuilt,
            (ps, buffer) -> RailScriptRenderers.replayForCapture(rec, ps, buffer, packedLight, packedOverlay, model));
    }

    /** rendering mesh rear VBO for */
    public static boolean drawBaked(BlockPos pos, long variant, MqoModelLoader.MqoModel model,
                                    PoseStack poseStack, int packedLight, int packedOverlay,
                                    boolean forceRebuild, Baker baker) {
        if (model == null || baker == null) {
            com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailFallback();
            return false;
        }
        // ★ Iris/Oculus ( ) in use mesh (VBO)
        if (com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailFallback();
            return false;
        }
        dropIfLevelChanged();

        RailMesh mesh = CACHE.get(pos);
        // : ( ) model
        boolean mustBake = forceRebuild || PENDING_REBAKE.contains(pos)
                || mesh == null || mesh.model() != model;
        // optional : or (variant= position)
        boolean lightChanged = !mustBake && mesh.light() != packedLight;
        boolean variantChanged = !mustBake && mesh.variant() != variant;
        boolean optionalBake = lightChanged || variantChanged;
        // churn : optional from REBAKE_MIN_FRAMES to …
        boolean needsBake = mustBake || optionalBake;
        if (needsBake) {
            if (bakesThisFrame >= MAX_BAKES_PER_FRAME) {
                // ★ : frame → frame
                if (mustBake) {
                    PENDING_REBAKE.add(pos.immutable());
                }
                if (mesh != null) {
                    // : oldmesh ( / countframeold invisible )
                } else {
                    // : not yet frame (countframe …
                    return true;
                }
            } else {
                RailMesh old = CACHE.remove(pos);
                if (old != null) {
                    old.close();
                }
                com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailBake();
                bakesThisFrame++;
                mesh = bake(baker, model, packedLight, variant);
                if (mesh == null) {
                    // vertexcount up → every frame rendering ( )
                    com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailFallback();
                    return false;
                }
                CACHE.put(pos, mesh);
                PENDING_REBAKE.remove(pos);
                trim();
            }
        }

        for (MeshCapture.Section section : mesh.sections()) {
            // rendering RenderType queue (GL set…
            if (!RailDrawQueue.enqueue(section.vbo(), section.renderType(), poseStack)) {
                // VBO disabled → rail mesh rendering return
                CACHE.remove(pos);
                mesh.close();
                com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailFallback();
                return false;
            }
        }
        com.portofino.realtrainmodunofficial.client.ClientRenderProfiler.countRailMerged();
        return true;
    }

    /** rendering play existing vertex 1 VBO */
    /** mesh rendering PoseStack forbuffer */
    public interface Baker {
        void render(PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffer);
    }

    private static RailMesh bake(Baker baker, MqoModelLoader.MqoModel model, int packedLight, long variant) {
        MeshCapture.Source source = new MeshCapture.Source();
        boolean prevCapture = MqoModelLoader.captureMode;
        MqoModelLoader.captureMode = true;
        try {
            baker.render(new PoseStack(), source);
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Rail mesh bake failed", t);
            return null;
        } finally {
            MqoModelLoader.captureMode = prevCapture;
        }

        long vertices = source.totalVertices();
        if (vertices <= 0L || vertices > MAX_MERGED_VERTICES) {
            return null;
        }
        try {
            List<MeshCapture.Section> sections = source.upload();
            if (sections.isEmpty()) {
                return null;
            }
            return new RailMesh(sections, model, packedLight, variant, frameCounter);
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Rail mesh upload failed", t);
            return null;
        }
    }

    private static void trim() {
        while (CACHE.size() > MAX_ENTRIES) {
            Iterator<Map.Entry<BlockPos, RailMesh>> it = CACHE.entrySet().iterator();
            if (!it.hasNext()) {
                return;
            }
            Map.Entry<BlockPos, RailMesh> eldest = it.next();
            it.remove();
            eldest.getValue().close();
        }
    }

    /** world (VRAM ) */
    private static void dropIfLevelChanged() {
        Level level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }
    }

    public static void clear() {
        for (RailMesh mesh : CACHE.values()) {
            mesh.close();
        }
        CACHE.clear();
        PENDING_REBAKE.clear();
    }

    /** rail / call (VBO ) */
    public static void invalidate(BlockPos pos) {
        RailMesh mesh = CACHE.remove(pos);
        if (mesh != null) {
            mesh.close();
        }
        PENDING_REBAKE.remove(pos);
    }
}
