package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.MqoModel;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class BogieRenderer {
    static final double BOGIE_VISUAL_LIFT = 0.24D;
    private static final double RTM_BOGIE_RENDER_LIFT = 1.1875D;
    private static final double WORLD_BOGIE_RENDER_LIFT = 0.02D;

    public static void renderStandaloneBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                             VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                             float yaw, float pitch, float partialTicks) {
        renderStandaloneBogie(poseStack, bogieDef, parentDef, buffer, packedLight, yaw, pitch, partialTicks, 0.0D, 0.0D, 0.0D);
    }

    public static void renderWorldBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                        VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                        float yaw, float pitch, float partialTicks) {
        renderWorldBogie(poseStack, bogieDef, parentDef, buffer, packedLight, yaw, pitch, partialTicks, 0.0D, 0.0D, 0.0D);
    }

    public static double getStandaloneRenderLift(VehicleDefinition parentDef) {
        if (parentDef == null) {
            return 0.0D;
        }
        // ★ original bogie modelset ModelConf…
        return RTM_BOGIE_RENDER_LIFT + BOGIE_VISUAL_LIFT;
    }

    public static void renderStandaloneBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                             VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                             float yaw, float pitch, float partialTicks,
                                             double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        renderBogieModel(
            poseStack,
            bogieDef,
            parentDef,
            buffer,
            packedLight,
            yaw,
            pitch,
            partialTicks,
            visualOffsetX,
            visualOffsetY + getStandaloneRenderLift(parentDef),
            visualOffsetZ
        );
    }

    public static void renderWorldBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                        VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                        float yaw, float pitch, float partialTicks,
                                        double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        renderBogieModel(
            poseStack,
            bogieDef,
            parentDef,
            buffer,
            packedLight,
            yaw,
            pitch,
            partialTicks,
            visualOffsetX,
            visualOffsetY + WORLD_BOGIE_RENDER_LIFT,
            visualOffsetZ
        );
    }

    /** 本家 RenderBogie.renderBogie。rendererPath があれば台車自身を引数にスクリプトを実行する。 */
    static void renderEntityBogie(PoseStack poseStack, jp.ngt.rtm.entity.train.EntityBogie bogie, int index,
                                  VehicleDefinition.BogieDefinition bogieDef, VehicleDefinition parentDef,
                                  MultiBufferSource buffer, int packedLight,
                                  float yaw, float pitch, float roll, float partialTicks) {
        MqoModel model = loadBogieModel(bogieDef, parentDef);
        if (model == null) {
            return;
        }
        poseStack.pushPose();
        try {
            poseStack.translate(0.0D, WORLD_BOGIE_RENDER_LIFT, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
            poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
            var scripted = com.portofino.realtrainmodunofficial.client.render.VehicleScriptRenderers
                .getBogie(parentDef, index, bogieDef);
            if (scripted == null || !scripted.render(bogie, partialTicks, poseStack, buffer, packedLight,
                    net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, model)) {
                MqoModelLoader.renderModel(model, poseStack, buffer, packedLight);
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderBogieModel(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                         VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                         float yaw, float pitch, float partialTicks,
                                         double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        MqoModel bogieModel = loadBogieModel(bogieDef, parentDef);
        if (bogieModel == null || parentDef == null) {
            return;
        }

        poseStack.pushPose();
        try {
            float renderYaw = Mth.rotLerp(partialTicks, yaw, yaw);
            poseStack.translate(
                visualOffsetX,
                visualOffsetY,
                visualOffsetZ
            );
            poseStack.mulPose(Axis.YP.rotationDegrees(renderYaw));
            if (Math.abs(pitch) > 0.001F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
            }
            // bogie original (up getStandaloneRenderLift …
            MqoModelLoader.renderModel(bogieModel, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }

    static MqoModel loadBogieModel(VehicleDefinition.BogieDefinition bogieDef, VehicleDefinition parentDef) {
        if (bogieDef == null || bogieDef.modelFile() == null || bogieDef.modelFile().isBlank()) {
            return null;
        }

        return MqoModelLoader.loadModelForVehiclePart(parentDef, bogieDef.modelFile(),
            bogieDef.textureOverrides(), bogieDef.scriptPath());
    }
}
