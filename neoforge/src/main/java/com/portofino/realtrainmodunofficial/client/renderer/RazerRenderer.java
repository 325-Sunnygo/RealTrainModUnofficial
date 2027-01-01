package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import com.portofino.realtrainmodunofficial.client.render.LatePass;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** レーザー銃の光線 (AE) */
final class RazerRenderer {
    private static final int SHELLS = 25, LENGTH = 128;

    private RazerRenderer() {
    }

    /** size: 撃った直後が 1 */
    static void draw(LivingEntity entity, float size, float partialTick, MultiBufferSource buffer, Camera camera) {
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

        LatePass.submit(pose, buffer, (at, target) -> {
            VertexConsumer out = RailwayRenderer.beam(target);
            for (int i = 0; i < SHELLS; ++i) {
                // 内側ほど白い
                float tone = (i + 1) / (float) SHELLS, scale = (1.0F - (1.0F - tone) * 0.1F) * size;
                at.scale(scale, scale, 1.0F);
                emit("models/entity/razer_part0.mqo", at, out, tone);
                // 長さ 1 の筒を伸ばす
                at.pushPose();
                at.translate(0.0F, 0.0F, LENGTH * 0.5F);
                at.scale(1.0F, 1.0F, LENGTH);
                emit("models/entity/razer_part1.mqo", at, out, tone);
                at.popPose();
            }
        });
    }

    private static void emit(String model, PoseStack pose, VertexConsumer out, float tone) {
        for (ModelMesh.Run run : BulletRenderer.mesh(model).find(null)) {
            run.pieces().emit(pose.last(), out, tone, tone, 1.0F, 0.125F, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }
}
