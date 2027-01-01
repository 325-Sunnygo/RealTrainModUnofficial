package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** レーザー銃の光線 (AE) */
final class RazerRenderer {
    private static final int SHELLS = 25, LENGTH = 128;

    private RazerRenderer() {
    }

    /** size: 撃った直後が 1 */
    static void draw(LivingEntity entity, float size, float partialTick, Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack pose = new PoseStack();
        if (entity == mc.player && mc.options.getCameraType().isFirstPerson()) {
            pose.mulPose(camera.rotation());
            pose.translate(0.2F, 0.05F, -1.0F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        } else {
            Vec3 pos = entity.getPosition(partialTick).subtract(camera.getPosition());
            pose.translate(pos.x, pos.y, pos.z);
            pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
            pose.translate(0.0F, entity.getEyeHeight(), 0.0F);
            pose.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
            pose.translate(-0.36F, -0.05F, 0.4F);
        }

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < SHELLS; ++i) {
            // 内側ほど白い
            float tone = (i + 1) / (float) SHELLS, scale = (1.0F - (1.0F - tone) * 0.1F) * size;
            pose.scale(scale, scale, 1.0F);
            emit("models/entity/razer_part0.mqo", pose, builder, tone);
            // 長さ 1 の筒を伸ばす
            pose.pushPose();
            pose.translate(0.0F, 0.0F, LENGTH * 0.5F);
            pose.scale(1.0F, 1.0F, LENGTH);
            emit("models/entity/razer_part1.mqo", pose, builder, tone);
            pose.popPose();
        }

        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void emit(String model, PoseStack pose, BufferBuilder out, float tone) {
        for (ModelMesh.Run run : BulletRenderer.mesh(model).find(null)) {
            run.pieces().emit(pose.last(), out, tone, tone, 1.0F, 0.125F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }
}
