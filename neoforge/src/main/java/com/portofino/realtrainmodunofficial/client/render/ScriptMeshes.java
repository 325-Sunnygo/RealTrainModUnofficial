package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.model.FaceNormals;
import jp.ngt.ngtlib.renderer.GLRecorder.TessDraw;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.WeakHashMap;

/** スクリプトが頂点で描いた形 */
final class ScriptMeshes {
    private static final int MAX_FLOATS = 1_000_000;
    private static final int MAX_ENTRIES = 1024;
    private static final WeakHashMap<TessDraw, Shape> identities = new WeakHashMap<>();
    private static final LinkedHashMap<Shape, Shape> cache = new LinkedHashMap<>(128, .75f, true);
    private static final WeakHashMap<TessDraw, Boolean> seen = new WeakHashMap<>();
    private static int floats;

    private ScriptMeshes() {}

    private static final class Shape {
        final TessDraw draw;
        /** 面ごとに 1 色 */
        final boolean flat;
        final int hash;

        Shape(TessDraw draw, boolean flat) {
            this.draw = draw;
            this.flat = flat;
            hash = 31 * (31 * (31 * draw.mode + Arrays.hashCode(draw.verts)) + Arrays.hashCode(draw.normals)) + Arrays.hashCode(draw.lights) + (flat ? 1 : 0);
        }

        int size() { return draw.verts.length + (draw.normals == null ? 0 : draw.normals.length); }

        MeshCapture.Sink build() {
            var sink = new MeshCapture.Sink(Math.max(4, draw.verts.length / 9));
            emit(draw, flat, new Brush(new PoseStack(), null, 0), sink);
            sink.trim();
            return sink;
        }

        @Override public int hashCode() { return hash; }

        @Override public boolean equals(Object obj) {
            return obj instanceof Shape other && hash == other.hash && flat == other.flat && draw.mode == other.draw.mode
                && Arrays.equals(draw.verts, other.draw.verts) && Arrays.equals(draw.normals, other.draw.normals)
                && Arrays.equals(draw.lights, other.draw.lights);
        }
    }

    static void clear() {
        cache.clear();
        identities.clear();
        seen.clear();
        floats = 0;
    }

    static void draw(TessDraw draw, ResourceLocation texture, Brush brush) {
        // 頂点に明るさがある
        if (draw.lights != null) brush.light = 0;
        switch (draw.mode) {
            case 0 -> emit(draw, false, brush, RailwayRenderer.points(brush.buffer, texture));
            case 1, 2, 3 -> emit(draw, false, brush, RailwayRenderer.vertices(brush.buffer, texture, VertexFormat.Mode.DEBUG_LINES));
            default -> {
                boolean flat = LegacyRenderState.playback().shade() == LegacyRenderState.FLAT;
                if (RailwayRenderer.meshing()) {
                    Shape shape = find(draw, flat);
                    if (shape != null && RailwayRenderer.submit(shape, LegacyRenderTypes.surface(texture, brush.alpha), true, brush, shape::build)) return;
                }
                emit(draw, flat, brush, RailwayRenderer.vertices(brush.buffer, texture, VertexFormat.Mode.QUADS));
            }
        }
    }

    /** null ならそのまま流す */
    private static Shape find(TessDraw draw, boolean flat) {
        if (draw.verts.length < 27) return null;
        Shape shape = identities.get(draw);
        if (shape != null && shape.flat == flat) return shape;
        Shape candidate = new Shape(draw, flat);
        shape = cache.get(candidate);
        if (shape == null) {
            // 1 回きりの形は毎フレーム送る
            if (seen.put(draw, Boolean.TRUE) == null && candidate.size() < 4096) {
                if (candidate.size() + floats <= MAX_FLOATS && cache.size() < MAX_ENTRIES) {
                    cache.put(candidate, candidate);
                    floats += candidate.size();
                }
                return null;
            }
            shape = candidate;
            if (shape.size() <= MAX_FLOATS) {
                cache.put(shape, shape);
                floats += shape.size();
                while (floats > MAX_FLOATS || cache.size() > MAX_ENTRIES) {
                    floats -= cache.pollFirstEntry().getKey().size();
                }
            }
        }
        if (shape.draw != draw) identities.put(draw, shape);
        return shape;
    }

    /** 四角形・線・点の並びで書く */
    static void emit(TessDraw draw, boolean flat, Brush brush, VertexConsumer out) {
        int count = draw.verts.length / 9;
        var pen = new Pen(draw, flat, brush, out);
        switch (draw.mode) {
            case 0 -> {
                for (int i = 0; i < count; i++) for (int c = 0; c < 4; c++) pen.vertex(i, i);
            }
            case 1 -> {
                for (int i = 0; i + 1 < count; i += 2) pen.line(i, i + 1);
            }
            case 2, 3 -> {
                for (int i = 0; i + 1 < count; i++) pen.line(i, i + 1);
                if (draw.mode == 2 && count > 1) pen.line(count - 1, 0);
            }
            case 4 -> {
                for (int i = 0; i + 2 < count; i += 3) pen.face(i, i + 1, i + 2, i + 2, i + 2);
            }
            case 5 -> {
                for (int i = 0; i + 2 < count; i++) pen.face(i + (i & 1), i + 1 - (i & 1), i + 2, i + 2, i + 2);
            }
            case 6, 9 -> {
                for (int i = 1; i + 1 < count; i++) pen.face(0, i, i + 1, i + 1, draw.mode == 9 ? 0 : i + 1);
            }
            case 7 -> {
                for (int i = 0; i + 3 < count; i += 4) pen.face(i, i + 1, i + 2, i + 3, i + 3);
            }
            case 8 -> {
                for (int i = 0; i + 3 < count; i += 2) pen.face(i, i + 1, i + 3, i + 2, i + 3);
            }
            default -> { }
        }
    }

    private static final class Pen {
        final float[] verts, normals;
        final int[] lights;
        final boolean flat;
        final Brush brush;
        final VertexConsumer out;
        final Vector3f face = new Vector3f(0, 0, 1), at = new Vector3f(), normal = new Vector3f();

        Pen(TessDraw draw, boolean flat, Brush brush, VertexConsumer out) {
            verts = draw.verts;
            normals = draw.normals;
            lights = draw.lights;
            this.flat = flat;
            this.brush = brush;
            this.out = out;
        }

        void line(int a, int b) {
            vertex(a, a);
            vertex(b, b);
        }

        /** look: FLAT の時に色を決める頂点 */
        void face(int a, int b, int c, int d, int look) {
            if (normals == null) {
                float[] v = verts;
                int i = a * 9, j = b * 9, k = c * 9;
                at.set(v[j] - v[i], v[j + 1] - v[i + 1], v[j + 2] - v[i + 2])
                    .cross(v[k] - v[i], v[k + 1] - v[i + 1], v[k + 2] - v[i + 2], face);
                FaceNormals.normalize(face);
            }
            vertex(a, flat ? look : a);
            vertex(b, flat ? look : b);
            vertex(c, flat ? look : c);
            vertex(d, flat ? look : d);
        }

        void vertex(int index, int look) {
            int p = index * 9, c = look * 9;
            var pose = brush.pose.last();
            pose.pose().transformPosition(verts[p], verts[p + 1], verts[p + 2], at);
            if (normals == null) normal.set(face);
            else normal.set(normals[look * 3], normals[look * 3 + 1], normals[look * 3 + 2]);
            pose.normal().transform(normal);
            FaceNormals.normalize(normal);
            out.addVertex(at.x, at.y, at.z)
                .setColor(channel(verts[c + 5] * brush.red), channel(verts[c + 6] * brush.green),
                    channel(verts[c + 7] * brush.blue), channel(verts[c + 8] * brush.alpha))
                .setUv(verts[p + 3], verts[p + 4])
                .setOverlay(brush.overlay)
                .setLight(lights == null ? brush.light : lights[index])
                .setNormal(normal.x, normal.y, normal.z);
        }

        private static int channel(float value) { return Math.clamp(Math.round(value * 255F), 0, 255); }
    }
}
