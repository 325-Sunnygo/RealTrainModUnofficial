package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.client.model.LegacyModelGeometry;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.WeakHashMap;

/** スクリプトが直接描くモデルの部品 */
final class ScriptGroups {
    private static final class Mesh {
        /** x y z u v nx ny nz */
        float[] flat;
        long tick = Long.MIN_VALUE;

        MeshCapture.Sink build() {
            var sink = new MeshCapture.Sink(flat.length / 8);
            for (int i = 0; i < flat.length; i += 8) {
                sink.addVertex(flat[i], flat[i + 1], flat[i + 2]).setUv(flat[i + 3], flat[i + 4])
                    .setNormal(flat[i + 5], flat[i + 6], flat[i + 7]);
            }
            return sink;
        }
    }

    /** [通常, 滑らか] */
    private static final Map<GroupObject, Mesh[]> cache = new WeakHashMap<>();

    private ScriptGroups() {}

    static void clear() { cache.clear(); }

    static void draw(GroupObject group, boolean smooth, ResourceLocation texture, Brush brush) {
        Mesh mesh = find(group, smooth);
        if (mesh.flat.length == 0) return;
        if (RailwayRenderer.submit(mesh, LegacyRenderTypes.surface(texture, brush.alpha), true, brush, mesh::build)) return;
        mesh.build().emit(brush, RailwayRenderer.vertices(brush.buffer, texture, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS));
    }

    /** 形が変わっていないか 1 tick に 1 回見る */
    private static Mesh find(GroupObject group, boolean smooth) {
        Mesh[] meshes = cache.computeIfAbsent(group, key -> new Mesh[2]);
        int index = smooth ? 1 : 0;
        Mesh mesh = meshes[index];
        long tick = ScriptRecorder.currentTick();
        if (mesh != null && mesh.tick == tick && tick != Long.MIN_VALUE) return mesh;
        if (mesh == null || !LegacyModelGeometry.matches(group, smooth, mesh.flat)) {
            if (mesh != null) RailwayRenderer.retire(mesh);
            meshes[index] = mesh = new Mesh();
            mesh.flat = LegacyModelGeometry.flatten(group, smooth);
        }
        mesh.tick = tick;
        return mesh;
    }
}
