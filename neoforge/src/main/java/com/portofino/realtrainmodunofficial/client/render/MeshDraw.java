package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** スクリプトを通さずにモデルを描く。状態は LegacyRenderState.use で決める */
public final class MeshDraw {
    private MeshDraw() {}

    /** names が null なら全部。全部の材質を同じ画像で */
    public static void draw(ModelMesh mesh, Set<String> names, ResourceLocation texture, int depth, Brush brush) {
        for (ModelMesh.Run run : mesh.find(names)) {
            if (RailwayRenderer.submit(run.pieces(), run.from(), run.to(), LegacyRenderTypes.surface(texture, brush.alpha), depth, brush)) continue;
            run.pieces().emit(brush.pose.last(), RailwayRenderer.vertices(brush.buffer, texture, VertexFormat.Mode.QUADS),
                brush.red, brush.green, brush.blue, brush.alpha, brush.light, brush.overlay);
        }
    }
}
