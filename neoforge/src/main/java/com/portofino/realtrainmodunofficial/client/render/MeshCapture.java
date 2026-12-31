package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 描いた頂点を集める */
public final class MeshCapture {

    private MeshCapture() {
    }

    public static final class Source implements MultiBufferSource {
        private final Map<RenderType, Sink> sinks = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            return sinks.computeIfAbsent(renderType, t -> new Sink());
        }

        /** 作り直し用の元データだけ残す */
        public List<Section> upload() {
            List<Section> sections = new ArrayList<>();
            for (Map.Entry<RenderType, Sink> entry : sinks.entrySet()) {
                RenderType type = entry.getKey();
                Sink sink = entry.getValue();
                if (sink.count <= 0) {
                    continue;
                }
                sink.trim();
                sections.add(new Section(type, sink));
            }
            return sections;
        }
    }

    public record Section(RenderType renderType, Sink vertices) {
        public void draw(PoseStack poseStack, MultiBufferSource buffer) {
            var surface = LegacyRenderTypes.surface(renderType);
            if (RailwayRenderer.submit(this, surface, renderType.mode() == VertexFormat.Mode.QUADS, new Brush(poseStack, buffer, 0), vertices::copy)) return;
            vertices.emit(poseStack.last(), buffer.getBuffer(renderType));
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
        Sink() { this(4096); }
        Sink(int capacity) {
            data = new float[8 * capacity];
            meta = new int[3 * capacity];
        }
        int count;
        private int cur = -1;

        void trim() {
            this.data = java.util.Arrays.copyOf(this.data, this.count * 8);
            this.meta = java.util.Arrays.copyOf(this.meta, this.count * 3);
        }

        Sink copy() {
            Sink result = new Sink(count);
            result.count = count;
            System.arraycopy(data, 0, result.data, 0, count * 8);
            System.arraycopy(meta, 0, result.meta, 0, count * 3);
            return result;
        }

        private void ensureCapacity() {
            if ((count + 1) * 8 > data.length) {
                float[] nd = new float[data.length * 2];
                System.arraycopy(data, 0, nd, 0, data.length);
                data = nd;
                int[] nm = new int[meta.length * 2];
                System.arraycopy(meta, 0, nm, 0, meta.length);
                meta = nm;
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
            meta[m + 2] = net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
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
