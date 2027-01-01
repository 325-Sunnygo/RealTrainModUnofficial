package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes;
import com.portofino.realtrainmodunofficial.client.render.MeshCapture;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.rtm.block.decoration.DecorationModel;
import jp.ngt.rtm.block.decoration.DecorationStore;
import jp.ngt.rtm.block.decoration.Element;
import jp.ngt.rtm.block.decoration.Face;
import jp.ngt.rtm.block.tileentity.TileEntityDecoration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** 装飾ブロック。光を受けず、影は頂点の色だけ (本家) */
public class DecorationRenderer implements BlockEntityRenderer<TileEntityDecoration> {
    private static final LegacyRenderState.Snapshot UNLIT = unlit();

    /** 登録された形は変わらない。編集すると別の物になる */
    private static final Map<DecorationModel, Mesh> MESHES = new WeakHashMap<>();

    private record Mesh(int stamp, List<MeshCapture.Section> sections) {}

    public DecorationRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static LegacyRenderState.Snapshot unlit() {
        var state = new LegacyRenderState();
        state.enable(LegacyRenderState.LIGHTING, false);
        return state.snapshot();
    }

    @Override
    public void render(TileEntityDecoration tile, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        drawModel(DecorationStore.INSTANCE.getModel(tile.getModelName()), poseStack, buffer);
    }

    /** 登録された形 */
    static void drawModel(DecorationModel model, PoseStack poseStack, MultiBufferSource buffer) {
        int stamp = LegacyRenderTypes.stamp();
        Mesh mesh = MESHES.get(model);
        if (mesh == null || mesh.stamp != stamp)
            MESHES.put(model, mesh = new Mesh(stamp, MeshCapture.of(source -> renderModel(model, new PoseStack(), source))));
        for (var section : mesh.sections) section.draw(poseStack, buffer);
    }

    /** 選べるテクスチャの名前 */
    public static List<String> listTextures() {
        List<String> names = new ArrayList<>();
        for (String dir : new String[]{"textures/block", "textures/decoration"}) {
            Minecraft.getInstance().getResourceManager().listResources(dir, loc -> loc.getPath().endsWith(".png")).keySet().forEach(loc ->
                names.add(loc.getNamespace() + ":" + loc.getPath().substring("textures/".length(), loc.getPath().length() - ".png".length())));
        }
        names.sort(null);
        return names;
    }

    public static ResourceLocation toTexture(String texture) {
        if (texture == null || texture.isEmpty()) {
            return ResourceLocation.withDefaultNamespace("textures/block/stone.png");
        }
        String ns = "minecraft";
        String path = texture;
        int colon = texture.indexOf(':');
        if (colon >= 0) {
            ns = texture.substring(0, colon);
            path = texture.substring(colon + 1);
        }
        if (path.startsWith("blocks/")) {
            path = "block/" + path.substring("blocks/".length());
        }
        if (ns.equals("rtm")) {
            ns = "realtrainmodunofficial";
        }
        return ResourceLocation.fromNamespaceAndPath(ns, "textures/" + path + ".png");
    }

    public static void renderModel(DecorationModel model, PoseStack poseStack, MultiBufferSource buffer) {
        if (model == null || model.elements == null) {
            return;
        }
        try (var state = LegacyRenderState.use(UNLIT)) {
            Map<ResourceLocation, VertexConsumer> consumers = new HashMap<>();
            for (Element element : model.elements) {
                if (element == null || element.faces == null) {
                    continue;
                }
                for (Face face : element.faces) {
                    if (face == null || face.vertex == null || face.vertex.length < 4) {
                        continue;
                    }
                    renderFace(face, poseStack.last(), consumers.computeIfAbsent(toTexture(face.texture),
                        texture -> RailwayRenderer.vertices(buffer, texture, VertexFormat.Mode.QUADS)));
                }
            }
        }
    }

    private static void renderFace(Face face, PoseStack.Pose pose, VertexConsumer consumer) {
        float[] a = face.vertex[0], b = face.vertex[1], c = face.vertex[2];
        var normal = new Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]).cross(c[0] - a[0], c[1] - a[1], c[2] - a[2]);
        if (normal.length() > 1.0E-6F) normal.normalize();
        else normal.set(0, 1, 0);
        float shadow = face.shadow;
        for (float[] vertex : face.vertex) {
            consumer.addVertex(pose, vertex[0], vertex[1], vertex[2])
                .setColor(shadow, shadow, shadow, 1.0F)
                .setUv(vertex[3], vertex[4])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, normal.x, normal.y, normal.z);
        }
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
