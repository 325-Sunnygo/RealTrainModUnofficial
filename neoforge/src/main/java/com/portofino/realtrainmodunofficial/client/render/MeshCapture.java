package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.render.gpu.Geometry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** 描いた頂点を集める */
public final class MeshCapture {

    private MeshCapture() {
    }

    /** draw が書く頂点をメッシュにする */
    public static List<Section> of(Consumer<MultiBufferSource> draw) {
        return RailwayRenderer.capture(() -> {
            var source = new Source();
            draw.accept(source);
            return source.upload();
        });
    }

    private static final class Source implements MultiBufferSource {
        /** 使い回す置き場の大きさの上限 (頂点の数) */
        private static final int SPARE = 1 << 14;
        /** 書き終わった置き場。描画スレッドだけが使う */
        private static final List<Sink> spare = new ArrayList<>();
        private final Map<RenderType, Sink> sinks = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            return sinks.computeIfAbsent(renderType, t -> spare.isEmpty() ? new Sink(4096) : spare.removeLast().clear());
        }

        /** 集めた分だけ取り出す */
        public List<Section> upload() {
            List<Section> sections = new ArrayList<>();
            for (Map.Entry<RenderType, Sink> entry : sinks.entrySet()) {
                Sink sink = entry.getValue();
                if (sink.count > 0) sections.add(new Section(entry.getKey(), sink.trimmed()));
                if (sink.data.length <= SPARE * 8) spare.add(sink);
            }
            sinks.clear();
            return sections;
        }
    }

    /** 1 種類の描き方の分 */
    public static final class Section {
        private final RenderType renderType;
        /** エンジンの形にしたら捨てる */
        private Sink vertices;
        private Geometry mesh;

        private Section(RenderType renderType, Sink vertices) {
            this.renderType = renderType;
            this.vertices = vertices;
        }

        public void draw(PoseStack poseStack, MultiBufferSource buffer) {
            boolean quads = renderType.mode() == VertexFormat.Mode.QUADS;
            Geometry drawn = RailwayRenderer.submit(this, LegacyRenderTypes.surface(renderType), new Brush(poseStack, buffer, 0),
                () -> vertices == null ? mesh.copy() : RailwayRenderer.convert(vertices, quads));
            if (drawn != null) {
                mesh = drawn;
                vertices = null;
                return;
            }
            var out = RailwayRenderer.open(buffer, renderType);
            if (vertices != null) vertices.emit(poseStack.last(), out);
            else mesh.whole().emit(poseStack.last(), out, 1, 1, 1, 1, 0, OverlayTexture.NO_OVERLAY, quads ? 4 : 3);
        }
    }

    static final class Sink implements VertexConsumer {
        /** 色と明るさは brush を掛ける */
        void emit(Brush brush, VertexConsumer out) {
            var pose = brush.pose.last();
            for (int i = 0; i < this.count; i++) {
                int f = i * 8, m = i * 3, color = this.meta[m], light = this.meta[m + 1];
                out.addVertex(pose, this.data[f], this.data[f + 1], this.data[f + 2])
                    .setColor((int) ((color >> 16 & 255) * brush.red), (int) ((color >> 8 & 255) * brush.green),
                        (int) ((color & 255) * brush.blue), (int) ((color >>> 24) * brush.alpha))
                    .setUv(this.data[f + 3], this.data[f + 4])
                    .setOverlay(brush.overlay).setLight(light == 0 ? brush.light : light)
                    .setNormal(pose, this.data[f + 5], this.data[f + 6], this.data[f + 7]);
            }
        }

        void emit(PoseStack.Pose pose, VertexConsumer out) {
            for (int i = 0; i < this.count; i++) {
                int f = i * 8;
                int m = i * 3;
                out.addVertex(pose, this.data[f], this.data[f + 1], this.data[f + 2])
                    .setColor(this.meta[m])
                    .setUv(this.data[f + 3], this.data[f + 4])
                    .setOverlay(this.meta[m + 2])
                    .setLight(this.meta[m + 1])
                    .setNormal(pose, this.data[f + 5], this.data[f + 6], this.data[f + 7]);
            }
        }

        float[] data;
        int[] meta;
        Sink(int capacity) {
            data = new float[8 * capacity];
            meta = new int[3 * capacity];
        }
        int count;
        private int cur = -1;

        private Sink(float[] data, int[] meta, int count) {
            this.data = data;
            this.meta = meta;
            this.count = count;
        }

        private Sink clear() {
            java.util.Arrays.fill(data, 0, count * 8, 0);
            count = 0;
            cur = -1;
            return this;
        }

        Sink trimmed() {
            return new Sink(java.util.Arrays.copyOf(data, count * 8), java.util.Arrays.copyOf(meta, count * 3), count);
        }

        private void ensureCapacity() {
            if ((count + 1) * 8 > data.length) {
                data = java.util.Arrays.copyOf(data, data.length * 2);
                meta = java.util.Arrays.copyOf(meta, meta.length * 2);
            }
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            ensureCapacity();
            cur = count++;
            int f = cur * 8;
            data[f] = x;
            data[f + 1] = y;
            data[f + 2] = z;
            data[f + 6] = 1F;
            int m = cur * 3;
            meta[m] = 0xFFFFFFFF;
            meta[m + 1] = 0;
            meta[m + 2] = OverlayTexture.NO_OVERLAY;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            if (cur >= 0) {
                meta[cur * 3] = (alpha << 24) | (red << 16) | (green << 8) | blue;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            if (cur >= 0) {
                data[cur * 8 + 3] = u;
                data[cur * 8 + 4] = v;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            if (cur >= 0) {
                meta[cur * 3 + 2] = (v << 16) | (u & 0xFFFF);
            }
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            if (cur >= 0) {
                meta[cur * 3 + 1] = (v << 16) | (u & 0xFFFF);
            }
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            if (cur >= 0) {
                data[cur * 8 + 5] = x;
                data[cur * 8 + 6] = y;
                data[cur * 8 + 7] = z;
            }
            return this;
        }
    }
}
