package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** object ( / /signal/crossing) cache */
public final class ObjectMeshCache {

    /** keep up old from VBO */
    private static final int MAX_ENTRIES = 1024;
    /** 1 vertexcount large CPU */
    private static final int MAX_VERTICES = 1 << 20;
    /** 1 frame count up (rail Rail… */
    private static final int MAX_BAKES_PER_FRAME = 8;


    private static int bakesThisFrame;
    private static int frameCounter;

    /** 1 keep count */
    private static final int POSES_PER_ENTRY = 1024;

    /** vertex model cache outer */
    private static final int MAX_POSES_VERTICES = 16384;

    /** frame inner */
    private static final int DYNAMIC_AFTER = 4;
    /** check rear to framecount */
    private static final int DYNAMIC_RETRY_FRAMES = 200;

    /** vertexcount */
    private static int vertexCountOf(List<MeshCapture.Section> sections) {
        int n = 0;
        for (MeshCapture.Section s : sections) {
            n += s.vertexCount();
        }
        return n;
    }

    private static final class Entry {
        final Map<Integer, List<MeshCapture.Section>> poses =
            new LinkedHashMap<>(8, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Integer, List<MeshCapture.Section>> eldest) {
                    if (size() > POSES_PER_ENTRY) {
                        for (MeshCapture.Section s : eldest.getValue()) {
                            s.close();
                        }
                        return true;
                    }
                    return false;
                }
            };
        /** mesh ( model) true cache */
        boolean big;
        /** inner count */
        int churn;
        /** check ( ) */
        boolean dynamic;
        /** check unregister frame */
        int retryAtFrame;

        void close() {
            for (List<MeshCapture.Section> sections : poses.values()) {
                for (MeshCapture.Section s : sections) {
                    s.close();
                }
            }
            poses.clear();
        }
    }

    /** te.glLists RTMU blockentity */
    private static final Map<BlockEntity, Entry> CACHE =
        new LinkedHashMap<>(64, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<BlockEntity, Entry> eldest) {
                if (size() > MAX_ENTRIES) {
                    eldest.getValue().close();
                    return true;
                }
                return false;
            }
        };

    private ObjectMeshCache() {
    }

    /** renderRailStatic same */
    public static boolean draw(BlockEntity be, PoseStack poseStack, int key,
                               Consumer<MultiBufferSource> baker) {
        if (be == null || poseStack == null || baker == null) {
            return false;
        }

        // ★ in use VBO
        if (com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            return false;
        }

        Entry entry = CACHE.computeIfAbsent(be, k -> new Entry());

        // check : CPU return
        if (entry.dynamic) {
            if (frameCounter - entry.retryAtFrame < 0) {
                return false;
            }
            entry.dynamic = false;
            entry.churn = 0;
        }

        // ★original : key same
        List<MeshCapture.Section> sections = entry.poses.get(key);
        if (sections == null || !isUsable(sections)) {
            if (bakesThisFrame >= MAX_BAKES_PER_FRAME) {
                return false;
            }
            int poseCap = entry.big ? 1 : POSES_PER_ENTRY;
            if (entry.poses.size() >= poseCap) {
                if (++entry.churn >= DYNAMIC_AFTER) {
                    entry.close();
                    entry.dynamic = true;
                    entry.retryAtFrame = frameCounter + DYNAMIC_RETRY_FRAMES;
                    return false;
                }
            } else {
                entry.churn = 0;
            }
            bakesThisFrame++;
            List<MeshCapture.Section> baked = bake(baker);
            if (baked == null) {
                // (vertex / ) CPU
                entry.dynamic = true;
                entry.retryAtFrame = frameCounter + DYNAMIC_RETRY_FRAMES;
                return false;
            }
            if (vertexCountOf(baked) > MAX_POSES_VERTICES) {
                // model: cache 1
                entry.close();
                entry.big = true;
            }
            entry.poses.put(key, baked);
            sections = baked;
        } else {
            entry.churn = 0;
        }
        // Legacy behavior.
        boolean drewAny = false;
        for (MeshCapture.Section s : sections) {
            if (RailDrawQueue.enqueue(s.vbo(), s.renderType(), poseStack)) {
                drewAny = true;
            }
        }
        return drewAny;
    }

    /** 1 frame reset (renderingstart 1 ) */
    public static void beginFrame() {
        bakesThisFrame = 0;
        frameCounter++;
        // world BlockEntity reference front …
        net.minecraft.world.level.Level level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }
        // every frame
        if ((frameCounter & 63) == 0) {
            CACHE.entrySet().removeIf(e -> {
                if (e.getKey().isRemoved()) {
                    e.getValue().close();
                    return true;
                }
                return false;
            });
        }
    }

    private static net.minecraft.world.level.Level lastLevel;

    /** call rendering RenderType VBO */
    private static List<MeshCapture.Section> bake(Consumer<MultiBufferSource> baker) {
        MeshCapture.Source source = new MeshCapture.Source();
        // ★rail (RailMeshCache.bake) same
        boolean prevCapture = com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.captureMode;
        com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.captureMode = true;
        try {
            baker.accept(source);
        } catch (Throwable t) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                "Object mesh bake failed", t);
            return null;
        } finally {
            com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.captureMode = prevCapture;
        }
        long vertices = source.totalVertices();
        if (vertices <= 0L || vertices > MAX_VERTICES) {
            return null;
        }
        List<MeshCapture.Section> sections = new ArrayList<>(source.upload());
        return sections.isEmpty() ? null : sections;
    }

    private static boolean isUsable(List<MeshCapture.Section> sections) {
        if (sections.isEmpty()) {
            return false;
        }
        for (MeshCapture.Section s : sections) {
            if (s.vbo() == null || s.vbo().isInvalid()) {
                return false;
            }
        }
        return true;
    }

    /** explicit ( /model ) */
    public static void invalidate(BlockEntity be) {
        Entry entry = CACHE.remove(be);
        if (entry != null) {
            entry.close();
        }
    }

    /** etc. */
    public static void clear() {
        for (Entry e : CACHE.values()) {
            e.close();
        }
        CACHE.clear();
    }
}
