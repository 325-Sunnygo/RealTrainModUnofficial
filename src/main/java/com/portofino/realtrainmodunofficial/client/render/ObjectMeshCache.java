package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 設置物・架線の 1 個分を 1 メッシュにまとめる。
 *
 * <p>同じ見た目が続いた物だけを焼く。動いている間は焼かず、部品ごとのメッシュを
 * 行列だけ変えて描く (本家の表示リスト呼び出しと同じ)。
 */
public final class ObjectMeshCache {

    /** 踏切灯の点滅のように往復する状態の分だけ持つ。 */
    private static final int STATES_PER_OBJECT = 8;
    private static final int MAX_VERTICES = 1 << 20;
    private static final int MAX_BAKES_PER_FRAME = 8;
    private static final int SWEEP_INTERVAL = 64;

    private static final class Entry {
        final Object owner;
        final Map<Integer, List<MeshCapture.Section>> states = new LinkedHashMap<>(8, 0.75F, true);
        int candidate;
        int candidateFrame = Integer.MIN_VALUE;
        boolean rejected;

        Entry(Object owner) {
            this.owner = owner;
        }

        void close() {
            this.states.values().forEach(ObjectMeshCache::close);
            this.states.clear();
        }
    }

    private static final Map<Object, Entry> CACHE = new HashMap<>();
    private static int bakesThisFrame;
    private static int frame;
    private static net.minecraft.world.level.Level lastLevel;

    private ObjectMeshCache() {
    }

    /**
     * @param id    描画単位 (設置物なら BlockEntity 自身、架線なら接続)
     * @param owner 取り除かれたらメッシュも捨てる対象
     * @param key   見た目を決める全入力のハッシュ
     * @return メッシュで描いたら true。false なら呼び出し側が直接描く。
     */
    public static boolean draw(Object id, Object owner, PoseStack poseStack, MultiBufferSource buffer, int key,
                               Consumer<MultiBufferSource> baker) {
        if (com.portofino.realtrainmodunofficial.client.ShaderCompat.active()
                && !com.portofino.realtrainmodunofficial.client.ShaderCompat.renderingLevel()) {
            return false;
        }
        Entry entry = CACHE.computeIfAbsent(id, k -> new Entry(owner));
        List<MeshCapture.Section> sections = entry.states.get(key);
        if (sections == null) {
            if (entry.candidate != key || entry.candidateFrame == Integer.MIN_VALUE) {
                entry.candidate = key;
                entry.candidateFrame = frame;
                entry.rejected = false;
                return false;
            }
            if (entry.rejected || entry.candidateFrame == frame || bakesThisFrame >= MAX_BAKES_PER_FRAME) {
                return false;
            }
            bakesThisFrame++;
            sections = bake(baker);
            if (sections == null) {
                entry.rejected = true;
                return false;
            }
            entry.states.put(key, sections);
            if (entry.states.size() > STATES_PER_OBJECT) {
                var eldest = entry.states.entrySet().iterator();
                close(eldest.next().getValue());
                eldest.remove();
            }
        }
        for (MeshCapture.Section section : sections) {
            section.draw(poseStack, buffer);
        }
        return true;
    }

    public static void beginFrame() {
        bakesThisFrame = 0;
        frame++;
        net.minecraft.world.level.Level level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != lastLevel) {
            clear();
            lastLevel = level;
        }
        if (frame % SWEEP_INTERVAL == 0) {
            CACHE.values().removeIf(entry -> {
                if (isRemoved(entry.owner)) {
                    entry.close();
                    return true;
                }
                return false;
            });
        }
    }

    private static boolean isRemoved(Object owner) {
        return owner instanceof BlockEntity block ? block.isRemoved()
            : !(owner instanceof net.minecraft.world.entity.Entity entity) || entity.isRemoved();
    }

    private static List<MeshCapture.Section> bake(Consumer<MultiBufferSource> baker) {
        MeshCapture.Source source = new MeshCapture.Source();
        boolean previous = MqoModelLoader.captureMode;
        MqoModelLoader.captureMode = true;
        try {
            baker.accept(source);
            long vertices = source.totalVertices();
            if (vertices <= 0L || vertices > MAX_VERTICES) {
                return null;
            }
            List<MeshCapture.Section> sections = source.upload();
            return sections.isEmpty() ? null : sections;
        } catch (RuntimeException e) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn("Object mesh bake failed", e);
            return null;
        } finally {
            MqoModelLoader.captureMode = previous;
        }
    }

    private static void close(List<MeshCapture.Section> sections) {
        sections.forEach(MeshCapture.Section::close);
    }

    public static void clear() {
        CACHE.values().forEach(Entry::close);
        CACHE.clear();
    }
}
