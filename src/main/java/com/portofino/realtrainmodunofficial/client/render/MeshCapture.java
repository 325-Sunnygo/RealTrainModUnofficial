package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** existing rendering vertex 1 mesh (VBO) */
public final class MeshCapture {

    private MeshCapture() {
    }

    /** vertex RenderType MultiBufferSource */
    public static final class Source implements MultiBufferSource {
        private final Map<RenderType, Sink> sinks = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            return sinks.computeIfAbsent(renderType, t -> new Sink());
        }

        public long totalVertices() {
            long total = 0L;
            for (Sink sink : sinks.values()) {
                total += sink.count;
            }
            return total;
        }

        /** vertex RenderType VBO (rendering call ) */
        public List<Section> upload() {
            List<Section> sections = new ArrayList<>();
            for (Map.Entry<RenderType, Sink> entry : sinks.entrySet()) {
                RenderType type = entry.getKey();
                Sink sink = entry.getValue();
                if (sink.count <= 0) {
                    continue;
                }
                // RenderType format/mode BufferBuilder
                BufferBuilder builder = Tesselator.getInstance().begin(type.mode(), type.format());
                for (int i = 0; i < sink.count; i++) {
                    int f = i * 8;
                    int m = i * 3;
                    int color = sink.meta[m];
                    int light = sink.meta[m + 1];
                    int overlay = sink.meta[m + 2];
                    builder.addVertex(sink.data[f], sink.data[f + 1], sink.data[f + 2])
                        .setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >>> 24) & 0xFF)
                        .setUv(sink.data[f + 3], sink.data[f + 4])
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(sink.data[f + 5], sink.data[f + 6], sink.data[f + 7]);
                }
                MeshData mesh = builder.build();
                if (mesh == null) {
                    continue;
                }
                VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
                vbo.bind();
                vbo.upload(mesh);
                VertexBuffer.unbind();
                boolean opaque = LegacyRenderTypes.isOpaque(type);
                if (!opaque) {
                    sink.trim();
                }
                sections.add(new Section(type, vbo, sink.count, opaque ? null : sink, opaque));
            }
            return sections;
        }
    }

    /** 1 RenderType mesh */
    public record Section(RenderType renderType, VertexBuffer vbo, int vertexCount, Sink vertices, boolean opaque) {
        public void draw(PoseStack poseStack, MultiBufferSource buffer) {
            if (!ShaderCompat.active()) {
                RailDrawQueue.enqueue(this.vbo, this.renderType, poseStack);
            } else if (this.opaque || ShaderCompat.shadowPass()) {
                RailDrawQueue.drawForShaderPack(this.vbo, this.renderType, poseStack);
            } else {
                // 半透明の順番は影 mod が管理するので、頂点のまま渡す。
                this.vertices.emit(poseStack.last(), buffer.getBuffer(this.renderType));
            }
        }

        public void close() {
            if (vbo != null && !vbo.isInvalid()) {
                vbo.close();
            }
        }
    }

    /** VertexConsumer inner array */
    static final class Sink implements VertexConsumer {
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

        // x,y,z,u,v,nx,ny,nz
        private float[] data = new float[8 * 4096];
        // color(ARGB), light, overlay
        private int[] meta = new int[3 * 4096];
        private int count;
        private int cur = -1;

        void trim() {
            this.data = java.util.Arrays.copyOf(this.data, this.count * 8);
            this.meta = java.util.Arrays.copyOf(this.meta, this.count * 3);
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
            // value ( )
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
            // (setOverlay implementation from )
            if (cur >= 0) {
                meta[cur * 3 + 2] = (v << 16) | (u & 0xFFFF);
            }
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            // (setLight implementation from )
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
