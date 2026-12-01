package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import jp.ngt.rtm.entity.train.parts.EntityTie;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Simple box renderer for tie material.
 * Uses lead_knot.png UV for a 14x14x14 box.
 */
public class TieRenderer extends EntityRenderer<EntityTie> {

    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/lead_knot.png");
    private static final float TEX_W = 64f;
    private static final float TEX_H = 32f;
    private static final float H = 0.4375f;
    private static final float S = 0.21875f;

    public TieRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.2f;
    }

    @Override
    public void render(EntityTie entity, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));

        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        // Top (Y+)
        quadY(c, m, light, -S, H, S, S, H, -S, 0, 6, 6, 12, 0, 1, 0);
        // Bottom (Y-)
        quadY(c, m, light, -S, -H, -S, S, -H, S, 6, 6, 12, 12, 0, -1, 0);
        // Front (Z-)
        quadZ(c, m, light, -S, -H, -S, S, H, -S, 6, 0, 12, 6, 0, 0, -1);
        // Back (Z+)
        quadZ(c, m, light, S, -H, S, -S, H, S, 0, 0, 6, 6, 0, 0, 1);
        // Left (X-)
        quadX(c, m, light, -S, -H, S, -S, H, -S, 0, 12, 6, 18, -1, 0, 0);
        // Right (X+)
        quadX(c, m, light, S, -H, -S, S, H, S, 0, 18, 6, 24, 1, 0, 0);

        poseStack.popPose();
    }

    /** Quad on XZ plane. */
    private static void quadY(VertexConsumer c, Matrix4f m, int light,
                              float x0, float y0, float z0, float x1, float y1, float z1,
                              float u0, float v0, float u1, float v1, float nx, float ny, float nz) {
        vert(c, m, light, x0, y0, z0, u0 / TEX_W, v0 / TEX_H, nx, ny, nz);
        vert(c, m, light, x0, y1, z1, u0 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x1, y1, z1, u1 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x1, y0, z0, u1 / TEX_W, v0 / TEX_H, nx, ny, nz);
    }

    /** Quad on XY plane. */
    private static void quadZ(VertexConsumer c, Matrix4f m, int light,
                              float x0, float y0, float z, float x1, float y1, float z2,
                              float u0, float v0, float u1, float v1, float nx, float ny, float nz) {
        vert(c, m, light, x0, y1, z, u0 / TEX_W, v0 / TEX_H, nx, ny, nz);
        vert(c, m, light, x0, y0, z, u0 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x1, y0, z2, u1 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x1, y1, z2, u1 / TEX_W, v0 / TEX_H, nx, ny, nz);
    }

    /** Quad on YZ plane. */
    private static void quadX(VertexConsumer c, Matrix4f m, int light,
                              float x, float y0, float z0, float x2, float y1, float z1,
                              float u0, float v0, float u1, float v1, float nx, float ny, float nz) {
        vert(c, m, light, x, y1, z0, u0 / TEX_W, v0 / TEX_H, nx, ny, nz);
        vert(c, m, light, x, y0, z0, u0 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x2, y0, z1, u1 / TEX_W, v1 / TEX_H, nx, ny, nz);
        vert(c, m, light, x2, y1, z1, u1 / TEX_W, v0 / TEX_H, nx, ny, nz);
    }

    private static void vert(VertexConsumer c, Matrix4f m, int light,
                             float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        c.addVertex(m, x, y, z).setColor(255, 255, 255, 255).setUv(u, v)
            .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(nx, ny, nz);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityTie entity) {
        return TEXTURE;
    }
}
